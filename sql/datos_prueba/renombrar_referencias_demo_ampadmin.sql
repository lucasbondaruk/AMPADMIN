-- Propuesta COR-05. Revisión solamente. Requiere autorización para aplicar o revertir.
-- Los nombres nuevos son ficticios. No se modifican códigos, CUIT, usuarios ni operaciones.
-- PREVISUALIZAR: solo SELECT sobre tablas operativas. APLICAR y REVERTIR: cambios transaccionales.
SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME() <> N'AMPADMIN_FINAL'
    THROW 51001, N'Base incorrecta. Seleccione AMPADMIN_FINAL.', 1;

DECLARE @Modo varchar(15) = 'PREVISUALIZAR';
IF @Modo NOT IN ('PREVISUALIZAR', 'APLICAR', 'REVERTIR')
    THROW 51002, N'Modo inválido.', 1;

DECLARE @Cambios TABLE (
    entidad varchar(20) NOT NULL,
    id int NOT NULL,
    anterior nvarchar(200) NOT NULL,
    propuesto nvarchar(200) NOT NULL,
    PRIMARY KEY (entidad, id)
);

INSERT INTO @Cambios (entidad, id, anterior, propuesto) VALUES
    ('Producto', 11, N'TEC02-261201-195951-a24bf-OK', N'Taladro percutor de 650 W'),
    ('Producto', 12, N'TEC02-261201-195951-a24bf-R1', N'Atornillador inalámbrico de 12 V'),
    ('Producto', 13, N'TEC02-261201-195951-a24bf-R2', N'Amoladora angular de 115 mm'),
    ('Producto', 14, N'TEC02-261201-195951-a24bf-INS', N'Sierra caladora de 550 W'),
    ('Producto', 15, N'TEC02-261201-195951-a24bf-AC1', N'Rotomartillo SDS Plus de 800 W'),
    ('Producto', 16, N'TEC02-261201-195951-a24bf-AC2', N'Pistola de calor de 1800 W'),
    ('Producto', 17, N'TEC02-261201-195951-a24bf-CU', N'Lijadora orbital de 240 W'),
    ('Producto', 18, N'TEC02-261201-195951-a24bf-CD', N'Multiherramienta oscilante de 300 W'),
    ('Producto', 19, N'TEC03M-261202-230014-85644-OK', N'Taladro percutor de 750 W'),
    ('Producto', 20, N'TEC03M-261202-230014-85644-R1', N'Atornillador inalámbrico de 18 V'),
    ('Producto', 21, N'TEC03M-261202-230014-85644-R2', N'Amoladora angular de 125 mm'),
    ('Producto', 22, N'TEC03M-261202-230014-85644-INS', N'Sierra circular de 185 mm'),
    ('Producto', 23, N'TEC03M-261202-230014-85644-AC1', N'Rotomartillo SDS Plus de 1050 W'),
    ('Producto', 24, N'TEC03M-261202-230014-85644-AC2', N'Soldador eléctrico de punta fina 60 W'),
    ('Producto', 25, N'TEC03M-261202-230014-85644-CU', N'Lijadora de banda de 900 W'),
    ('Producto', 26, N'TEC03M-261202-230014-85644-CD', N'Mini torno eléctrico de 160 W'),
    ('Producto', 27, N'TEC03M-261203-170558-a5c73-OK', N'Taladro de banco de 350 W'),
    ('Producto', 28, N'TEC03M-261203-170558-a5c73-R1', N'Llave de impacto inalámbrica de 20 V'),
    ('Producto', 29, N'TEC03M-261203-170558-a5c73-R2', N'Amoladora recta de 500 W'),
    ('Producto', 30, N'TEC03M-261203-170558-a5c73-INS', N'Sierra sable de 900 W'),
    ('Producto', 31, N'TEC03M-261203-170558-a5c73-AC1', N'Martillo demoledor de 1200 W'),
    ('Producto', 32, N'TEC03M-261203-170558-a5c73-AC2', N'Cortadora eléctrica de canaletas'),
    ('Producto', 33, N'TEC03M-261203-170558-a5c73-CU', N'Lijadora roto orbital de 320 W'),
    ('Producto', 34, N'TEC03M-261203-170558-a5c73-CD', N'Pistola encoladora eléctrica de 80 W'),
    ('Cliente', 3006, N'TEC02-261201-195951-a24bf', N'Instalaciones Eléctricas Brújula Austral'),
    ('Cliente', 3007, N'TEC03M-261202-230014-85644', N'Montajes Lumen de Prueba'),
    ('Cliente', 3008, N'TEC03M-261203-170558-a5c73', N'Obras Eléctricas Delta de Prueba'),
    ('Cliente', 3012, N'Prueba TEC08', N'Mantenimiento Tableros Horizonte'),
    ('Cliente', 3014, N'Prueba TEC08 Ventas', N'Electricidad Taller Circuito Sur'),
    ('MovimientoCaja', 1014, N'Prueba TEC-03 3B - Ingreso manual', N'Ingreso por reintegro de viáticos de instalación'),
    ('MovimientoCaja', 1015, N'Prueba TEC-03 3B - Egreso manual', N'Egreso por flete de materiales eléctricos');

IF @Modo = 'PREVISUALIZAR'
BEGIN
    SELECT m.entidad, m.id, m.anterior, m.propuesto,
           CASE WHEN x.texto COLLATE Latin1_General_100_BIN2 = m.anterior THEN 'LISTO'
                WHEN x.texto COLLATE Latin1_General_100_BIN2 = m.propuesto THEN 'YA APLICADO'
                ELSE 'REVISAR' END AS estado
    FROM @Cambios m
    LEFT JOIN (
        SELECT 'Producto' entidad, idProducto id, CONVERT(nvarchar(200), descripcion) texto FROM dbo.Producto
        UNION ALL SELECT 'Cliente', idCliente, razonSocial FROM dbo.Cliente
        UNION ALL SELECT 'MovimientoCaja', idMovimientoCaja, motivo FROM dbo.MovimientoCaja
    ) x ON x.entidad = m.entidad AND x.id = m.id
    ORDER BY m.entidad, m.id;
    RETURN;
END;

IF @Modo = 'REVERTIR'
    UPDATE @Cambios SET anterior = propuesto, propuesto = anterior;

DECLARE @Filas int = 0;
BEGIN TRY
    BEGIN TRANSACTION;

    UPDATE p SET descripcion = m.propuesto
    FROM dbo.Producto p JOIN @Cambios m ON m.entidad = 'Producto' AND m.id = p.idProducto
    WHERE p.descripcion COLLATE Latin1_General_100_BIN2 = m.anterior;
    SET @Filas += @@ROWCOUNT;

    UPDATE c SET razonSocial = m.propuesto
    FROM dbo.Cliente c JOIN @Cambios m ON m.entidad = 'Cliente' AND m.id = c.idCliente
    WHERE c.razonSocial COLLATE Latin1_General_100_BIN2 = m.anterior;
    SET @Filas += @@ROWCOUNT;

    UPDATE c SET motivo = m.propuesto
    FROM dbo.MovimientoCaja c JOIN @Cambios m ON m.entidad = 'MovimientoCaja' AND m.id = c.idMovimientoCaja
    WHERE c.motivo COLLATE Latin1_General_100_BIN2 = m.anterior;
    SET @Filas += @@ROWCOUNT;

    IF @Filas <> (SELECT COUNT(*) FROM @Cambios)
        THROW 51003, N'Hay registros ausentes o cambiados. Se revierte la operación completa.', 1;

    COMMIT TRANSACTION;
    SELECT @Modo AS modo, @Filas AS filas;
END TRY
BEGIN CATCH
    IF XACT_STATE() <> 0
        ROLLBACK TRANSACTION;
    THROW;
END CATCH;
