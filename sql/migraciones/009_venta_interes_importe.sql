SET ANSI_NULLS ON;
SET QUOTED_IDENTIFIER ON;
SET XACT_ABORT ON;

IF OBJECT_ID(N'dbo.Venta', N'U') IS NULL OR COL_LENGTH(N'dbo.Venta', N'interes') IS NULL
    THROW 50090, N'Falta la tabla Venta o su columna interes. Seleccione la base correcta.', 1;

IF EXISTS (SELECT 1 FROM sys.columns
           WHERE object_id = OBJECT_ID(N'dbo.Venta') AND name = N'interes' AND precision >= 18)
BEGIN
    PRINT N'Venta.interes ya admite importes grandes. No hay nada que cambiar.';
    RETURN;
END

BEGIN TRY
    BEGIN TRANSACTION;

    DECLARE @restriccion SYSNAME = (
        SELECT dc.name FROM sys.default_constraints dc
        JOIN sys.columns c ON c.object_id = dc.parent_object_id AND c.column_id = dc.parent_column_id
        WHERE dc.parent_object_id = OBJECT_ID(N'dbo.Venta') AND c.name = N'interes');
    IF @restriccion IS NOT NULL
    BEGIN
        DECLARE @sql NVARCHAR(400) = N'ALTER TABLE dbo.Venta DROP CONSTRAINT ' + QUOTENAME(@restriccion);
        EXEC sys.sp_executesql @sql;
    END

    ALTER TABLE dbo.Venta ALTER COLUMN interes DECIMAL(18, 2) NOT NULL;
    ALTER TABLE dbo.Venta ADD CONSTRAINT DF_Venta_Interes DEFAULT (0) FOR interes;

    COMMIT TRANSACTION;
    PRINT N'Venta.interes ahora es DECIMAL(18,2): guarda el importe del interés de cualquier venta en cuotas.';
END TRY
BEGIN CATCH
    IF @@TRANCOUNT > 0
        ROLLBACK TRANSACTION;
    THROW;
END CATCH;
