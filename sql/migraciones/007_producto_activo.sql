SET ANSI_NULLS ON;
SET QUOTED_IDENTIFIER ON;
SET XACT_ABORT ON;

IF OBJECT_ID(N'dbo.Producto', N'U') IS NULL
    THROW 50070, N'No existe la tabla dbo.Producto en esta base de datos. Seleccione la base correcta.', 1;

BEGIN TRY
    BEGIN TRANSACTION;

    IF COL_LENGTH(N'dbo.Producto', N'activo') IS NULL
    BEGIN
        ALTER TABLE dbo.Producto
            ADD activo BIT NOT NULL
                CONSTRAINT DF_Producto_activo DEFAULT (1) WITH VALUES;
        PRINT N'Columna Producto.activo creada: todos los productos existentes quedan activos.';
    END
    ELSE
        PRINT N'La columna Producto.activo ya existe. No se hicieron cambios.';

    COMMIT TRANSACTION;
END TRY
BEGIN CATCH
    IF XACT_STATE() <> 0
        ROLLBACK TRANSACTION;
    THROW;
END CATCH;
