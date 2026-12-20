SET NOCOUNT ON;
SET XACT_ABORT ON;

DECLARE @Confirmar BIT = 0;
DECLARE @ReponerStock BIT = 1;

DECLARE @Numeros TABLE (numVenta INT PRIMARY KEY);
INSERT INTO @Numeros (numVenta) VALUES (1040), (2739);

DECLARE @Ventas TABLE (idVenta INT PRIMARY KEY);
INSERT INTO @Ventas (idVenta)
SELECT v.idVenta FROM dbo.Venta v INNER JOIN @Numeros n ON n.numVenta = v.numVenta;

PRINT N'--- Ventas que se van a borrar ---';
SELECT v.idVenta, v.numVenta, v.fecha, v.total, v.interes, v.cuotas, v.estado, v.modalidad,
       c.razonSocial AS cliente, u.usuario AS vendedor
FROM dbo.Venta v
INNER JOIN @Ventas x ON x.idVenta = v.idVenta
LEFT JOIN dbo.Cliente c ON c.idCliente = v.idCliente
LEFT JOIN dbo.Usuario u ON u.id = v.idVendedor;

PRINT N'--- Productos de esas ventas (stock a reponer) ---';
SELECT d.idVenta, d.idProducto, p.descripcion, d.cantidad,
       ISNULL(dev.repuesto, 0) AS yaRepuestoPorDevolucion,
       d.cantidad - ISNULL(dev.repuesto, 0) AS aReponer
FROM dbo.DetalleVenta d
INNER JOIN @Ventas x ON x.idVenta = d.idVenta
LEFT JOIN dbo.Producto p ON p.idProducto = d.idProducto
OUTER APPLY (SELECT SUM(dd.cantidad) AS repuesto
             FROM dbo.DetalleDevolucion dd
             INNER JOIN dbo.Devolucion dv ON dv.idDevolucion = dd.idDevolucion
             WHERE dd.idDetalleVenta = d.idDetalleVenta AND dv.reponeStock = 1) dev;

PRINT N'--- Movimientos de caja y devoluciones asociados ---';
SELECT 'MovimientoCaja' AS tabla, m.idMovimientoCaja AS id, m.idVenta, m.tipoMovimiento, m.monto, m.fecha
FROM dbo.MovimientoCaja m INNER JOIN @Ventas x ON x.idVenta = m.idVenta
UNION ALL
SELECT 'Devolucion', dv.idDevolucion, dv.idVenta, dv.modalidadCompensacion, NULL, dv.fechaRegistro
FROM dbo.Devolucion dv INNER JOIN @Ventas x ON x.idVenta = dv.idVenta;

IF (SELECT COUNT(*) FROM @Ventas) <> (SELECT COUNT(*) FROM @Numeros)
    PRINT N'ATENCIÓN: no se encontraron todas las ventas pedidas. Revisá los números.';

IF @Confirmar = 0
BEGIN
    PRINT N'Solo vista previa: no se borró nada. Si los datos son correctos, poné @Confirmar = 1 y ejecutá de nuevo.';
    RETURN;
END

BEGIN TRY
    BEGIN TRANSACTION;

    IF @ReponerStock = 1
    BEGIN
        UPDATE s SET s.stockAct = s.stockAct + r.aReponer
        FROM dbo.StockProducto s
        INNER JOIN (
            SELECT p.idStockProducto, SUM(d.cantidad - ISNULL(dev.repuesto, 0)) AS aReponer
            FROM dbo.DetalleVenta d
            INNER JOIN @Ventas x ON x.idVenta = d.idVenta
            INNER JOIN dbo.Producto p ON p.idProducto = d.idProducto
            OUTER APPLY (SELECT SUM(dd.cantidad) AS repuesto
                         FROM dbo.DetalleDevolucion dd
                         INNER JOIN dbo.Devolucion dv ON dv.idDevolucion = dd.idDevolucion
                         WHERE dd.idDetalleVenta = d.idDetalleVenta AND dv.reponeStock = 1) dev
            GROUP BY p.idStockProducto
        ) r ON r.idStockProducto = s.idStockProducto
        WHERE r.aReponer > 0;
        PRINT CONCAT(N'Filas de stock repuestas: ', @@ROWCOUNT);
    END

    DECLARE @MovDevoluciones TABLE (idMovimientoCaja INT PRIMARY KEY);
    INSERT INTO @MovDevoluciones (idMovimientoCaja)
    SELECT DISTINCT dv.idMovimientoCaja FROM dbo.Devolucion dv
    INNER JOIN @Ventas x ON x.idVenta = dv.idVenta
    WHERE dv.idMovimientoCaja IS NOT NULL;

    DELETE dd FROM dbo.DetalleDevolucion dd
    INNER JOIN dbo.Devolucion dv ON dv.idDevolucion = dd.idDevolucion
    INNER JOIN @Ventas x ON x.idVenta = dv.idVenta;

    DELETE dv FROM dbo.Devolucion dv INNER JOIN @Ventas x ON x.idVenta = dv.idVenta;
    PRINT CONCAT(N'Devoluciones borradas: ', @@ROWCOUNT);

    DELETE m FROM dbo.MovimientoCaja m
    WHERE m.idVenta IN (SELECT idVenta FROM @Ventas)
       OR m.idMovimientoCaja IN (SELECT idMovimientoCaja FROM @MovDevoluciones);
    PRINT CONCAT(N'Movimientos de caja borrados: ', @@ROWCOUNT);

    DELETE d FROM dbo.DetalleVenta d INNER JOIN @Ventas x ON x.idVenta = d.idVenta;
    PRINT CONCAT(N'Renglones de venta borrados: ', @@ROWCOUNT);

    DELETE v FROM dbo.Venta v INNER JOIN @Ventas x ON x.idVenta = v.idVenta;
    PRINT CONCAT(N'Ventas borradas: ', @@ROWCOUNT);

    COMMIT TRANSACTION;
    PRINT N'Listo.';
END TRY
BEGIN CATCH
    IF @@TRANCOUNT > 0
        ROLLBACK TRANSACTION;
    PRINT N'No se borró nada: ' + ERROR_MESSAGE();
    THROW;
END CATCH;
