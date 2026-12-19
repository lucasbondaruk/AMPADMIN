SET ANSI_NULLS ON;
SET QUOTED_IDENTIFIER ON;
SET XACT_ABORT ON;

IF OBJECT_ID(N'dbo.Oferta', N'U') IS NULL OR OBJECT_ID(N'dbo.Promocion', N'U') IS NULL
   OR OBJECT_ID(N'dbo.Producto', N'U') IS NULL OR OBJECT_ID(N'dbo.MetodoPago', N'U') IS NULL
    THROW 50080, N'Faltan las tablas Oferta, Promocion, Producto o MetodoPago. Seleccione la base correcta.', 1;

BEGIN TRY
    BEGIN TRANSACTION;

    IF COL_LENGTH(N'dbo.Oferta', N'Nombre') IS NULL
    BEGIN
        ALTER TABLE dbo.Oferta ADD Nombre VARCHAR(100) NULL;
        PRINT N'Columna Oferta.Nombre creada.';
    END

    IF EXISTS (SELECT 1 FROM sys.columns
               WHERE object_id = OBJECT_ID(N'dbo.Oferta') AND name = N'IdProducto' AND is_nullable = 0)
    BEGIN
        IF EXISTS (SELECT 1 FROM sys.index_columns ic
                   JOIN sys.columns c ON c.object_id = ic.object_id AND c.column_id = ic.column_id
                   WHERE ic.object_id = OBJECT_ID(N'dbo.Oferta') AND c.name = N'IdProducto')
            THROW 50081, N'Oferta.IdProducto tiene un índice. Quítelo y vuelva a correr la migración.', 1;

        DECLARE @tipo NVARCHAR(30) = (SELECT t.name FROM sys.columns c
                                      JOIN sys.types t ON t.user_type_id = c.user_type_id
                                      WHERE c.object_id = OBJECT_ID(N'dbo.Oferta') AND c.name = N'IdProducto');
        IF @tipo NOT IN (N'int', N'bigint', N'smallint')
            THROW 50082, N'Oferta.IdProducto no es numérico. Revise la tabla antes de continuar.', 1;

        DECLARE @claves TABLE (nombre SYSNAME, crear NVARCHAR(MAX));
        INSERT INTO @claves (nombre, crear)
        SELECT fk.name,
               N'ALTER TABLE dbo.Oferta WITH CHECK ADD CONSTRAINT ' + QUOTENAME(fk.name)
               + N' FOREIGN KEY (IdProducto) REFERENCES ' + QUOTENAME(OBJECT_SCHEMA_NAME(fk.referenced_object_id))
               + N'.' + QUOTENAME(OBJECT_NAME(fk.referenced_object_id))
               + N' (' + QUOTENAME(rc.name) + N');'
        FROM sys.foreign_keys fk
        JOIN sys.foreign_key_columns fkc ON fkc.constraint_object_id = fk.object_id
        JOIN sys.columns pc ON pc.object_id = fkc.parent_object_id AND pc.column_id = fkc.parent_column_id
        JOIN sys.columns rc ON rc.object_id = fkc.referenced_object_id AND rc.column_id = fkc.referenced_column_id
        WHERE fk.parent_object_id = OBJECT_ID(N'dbo.Oferta') AND pc.name = N'IdProducto';

        DECLARE @sql NVARCHAR(MAX) = N'';
        SELECT @sql = @sql + N'ALTER TABLE dbo.Oferta DROP CONSTRAINT ' + QUOTENAME(nombre) + N';' FROM @claves;
        EXEC sys.sp_executesql @sql;

        SET @sql = N'ALTER TABLE dbo.Oferta ALTER COLUMN IdProducto ' + UPPER(@tipo) + N' NULL;';
        EXEC sys.sp_executesql @sql;

        SET @sql = N'';
        SELECT @sql = @sql + crear FROM @claves;
        EXEC sys.sp_executesql @sql;
        PRINT N'Oferta.IdProducto ahora admite ofertas sin producto (los productos van en OfertaProducto).';
    END

    IF OBJECT_ID(N'dbo.OfertaProducto', N'U') IS NULL
    BEGIN
        CREATE TABLE dbo.OfertaProducto (
            IdOferta INT NOT NULL,
            IdProducto INT NOT NULL,
            CONSTRAINT PK_OfertaProducto PRIMARY KEY CLUSTERED (IdOferta, IdProducto),
            CONSTRAINT FK_OfertaProducto_Oferta FOREIGN KEY (IdOferta)
                REFERENCES dbo.Oferta (IdOferta) ON DELETE CASCADE,
            CONSTRAINT FK_OfertaProducto_Producto FOREIGN KEY (IdProducto)
                REFERENCES dbo.Producto (idProducto)
        );
        EXEC sys.sp_executesql N'
            INSERT INTO dbo.OfertaProducto (IdOferta, IdProducto)
            SELECT o.IdOferta, o.IdProducto FROM dbo.Oferta o
            WHERE o.IdProducto IS NOT NULL
              AND EXISTS (SELECT 1 FROM dbo.Producto p WHERE p.idProducto = o.IdProducto);
            UPDATE o SET Nombre = LEFT(N''Oferta '' + p.descripcion, 100), Estado = 1
            FROM dbo.Oferta o JOIN dbo.Producto p ON p.idProducto = o.IdProducto
            WHERE o.Nombre IS NULL;';
        PRINT N'Tabla OfertaProducto creada con los productos de las ofertas existentes.';
    END

    IF OBJECT_ID(N'dbo.OfertaMetodoPago', N'U') IS NULL
    BEGIN
        CREATE TABLE dbo.OfertaMetodoPago (
            IdOferta INT NOT NULL,
            IdMetodoPago INT NOT NULL,
            CONSTRAINT PK_OfertaMetodoPago PRIMARY KEY CLUSTERED (IdOferta, IdMetodoPago),
            CONSTRAINT FK_OfertaMetodoPago_Oferta FOREIGN KEY (IdOferta)
                REFERENCES dbo.Oferta (IdOferta) ON DELETE CASCADE,
            CONSTRAINT FK_OfertaMetodoPago_MetodoPago FOREIGN KEY (IdMetodoPago)
                REFERENCES dbo.MetodoPago (idMetodoPago)
        );
        PRINT N'Tabla OfertaMetodoPago creada.';
    END

    IF COL_LENGTH(N'dbo.Promocion', N'Precio') IS NULL
    BEGIN
        ALTER TABLE dbo.Promocion ADD Precio DECIMAL(18, 2) NULL;
        EXEC sys.sp_executesql N'UPDATE dbo.Promocion SET Estado = 0;';
        PRINT N'Columna Promocion.Precio creada. Las promociones anteriores quedan inactivas porque no tienen productos.';
    END
    IF COL_LENGTH(N'dbo.Promocion', N'FechaInicio') IS NULL
        ALTER TABLE dbo.Promocion ADD FechaInicio DATE NULL;
    IF COL_LENGTH(N'dbo.Promocion', N'FechaFin') IS NULL
        ALTER TABLE dbo.Promocion ADD FechaFin DATE NULL;

    IF OBJECT_ID(N'dbo.PromocionProducto', N'U') IS NULL
    BEGIN
        CREATE TABLE dbo.PromocionProducto (
            IdPromocion INT NOT NULL,
            IdProducto INT NOT NULL,
            Cantidad INT NOT NULL CONSTRAINT CK_PromocionProducto_Cantidad CHECK (Cantidad > 0),
            CONSTRAINT PK_PromocionProducto PRIMARY KEY CLUSTERED (IdPromocion, IdProducto),
            CONSTRAINT FK_PromocionProducto_Promocion FOREIGN KEY (IdPromocion)
                REFERENCES dbo.Promocion (IdPromocion) ON DELETE CASCADE,
            CONSTRAINT FK_PromocionProducto_Producto FOREIGN KEY (IdProducto)
                REFERENCES dbo.Producto (idProducto)
        );
        PRINT N'Tabla PromocionProducto creada.';
    END

    EXEC sys.sp_executesql N'
        IF NOT EXISTS (SELECT 1 FROM dbo.Oferta WHERE Nombre = N''Efectivo / Transferencia 10 %'')
        BEGIN
            INSERT INTO dbo.Oferta (Nombre, IdProducto, DescuentoPorcentaje, PrecioPromocional, FechaInicio, FechaFin, Estado)
            VALUES (N''Efectivo / Transferencia 10 %'', NULL, 10, 0, CAST(GETDATE() AS DATE), ''20991231'', 1);
            DECLARE @id INT = CAST(SCOPE_IDENTITY() AS INT);
            INSERT INTO dbo.OfertaMetodoPago (IdOferta, IdMetodoPago)
            SELECT @id, m.idMetodoPago FROM dbo.MetodoPago m
            WHERE m.descripcion IN (N''Efectivo'', N''Transferencia'');
            PRINT N''Oferta "Efectivo / Transferencia 10 %" creada (reemplaza el 10 % fijo del código).'';
        END';

    COMMIT TRANSACTION;
END TRY
BEGIN CATCH
    IF XACT_STATE() <> 0
        ROLLBACK TRANSACTION;
    THROW;
END CATCH;
