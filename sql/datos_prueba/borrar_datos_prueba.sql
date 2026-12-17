SET NOCOUNT ON;
SET XACT_ABORT ON;

DECLARE @BaseEsperada sysname = N'AMPADMIN';

IF DB_NAME() <> @BaseEsperada
    THROW 50110, N'Base incorrecta: este script borra datos de prueba solo en la base indicada en @BaseEsperada.', 1;

BEGIN TRY
    BEGIN TRANSACTION;

    DECLARE @Productos TABLE (idProducto INT PRIMARY KEY, idStockProducto INT NULL);
    INSERT INTO @Productos (idProducto, idStockProducto)
    SELECT idProducto, idStockProducto FROM dbo.Producto WHERE codigo BETWEEN 70001 AND 70100;

    DECLARE @Ventas TABLE (idVenta INT PRIMARY KEY);
    INSERT INTO @Ventas (idVenta)
    SELECT v.idVenta
    FROM dbo.Venta v
    WHERE v.fecha < '2026-12-01'
      AND EXISTS (SELECT 1 FROM dbo.DetalleVenta dv WHERE dv.idVenta = v.idVenta)
      AND NOT EXISTS (SELECT 1 FROM dbo.DetalleVenta dv WHERE dv.idVenta = v.idVenta
                      AND dv.idProducto NOT IN (SELECT idProducto FROM @Productos));

    DELETE dv FROM dbo.DetalleVenta dv WHERE dv.idVenta IN (SELECT idVenta FROM @Ventas);
    DELETE v FROM dbo.Venta v WHERE v.idVenta IN (SELECT idVenta FROM @Ventas);

    DELETE p FROM dbo.Producto p
    WHERE p.idProducto IN (SELECT idProducto FROM @Productos)
      AND NOT EXISTS (SELECT 1 FROM dbo.DetalleVenta dv WHERE dv.idProducto = p.idProducto);

    DELETE s FROM dbo.StockProducto s
    WHERE s.idStockProducto IN (SELECT idStockProducto FROM @Productos)
      AND NOT EXISTS (SELECT 1 FROM dbo.Producto p WHERE p.idStockProducto = s.idStockProducto);

    DELETE pr FROM dbo.Proveedor pr
    WHERE pr.mail LIKE N'%@proveedor.com.ar'
      AND NOT EXISTS (SELECT 1 FROM dbo.Producto p WHERE p.idProveedor = pr.idProveedor);

    COMMIT TRANSACTION;

    SELECT (SELECT COUNT(*) FROM @Ventas) AS ventasBorradas,
           (SELECT COUNT(*) FROM dbo.Producto WHERE codigo BETWEEN 70001 AND 70100) AS productosQueQuedan;
    PRINT N'Datos de prueba borrados. Si quedaron productos, es porque se usaron en ventas reales o en ofertas.';
END TRY
BEGIN CATCH
    IF XACT_STATE() <> 0
        ROLLBACK TRANSACTION;
    THROW;
END CATCH;
