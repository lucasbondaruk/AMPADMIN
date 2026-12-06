-- Aplicar únicamente a AMPADMIN_TEST. No clasifica ventas existentes.
IF DB_NAME() <> N'AMPADMIN_TEST'
    THROW 50001, N'Destino incorrecto para la migración TEC-03.', 1;

SET XACT_ABORT ON;
BEGIN TRY
    BEGIN TRANSACTION;

    ALTER TABLE dbo.Venta ADD modalidad varchar(15) NULL;

    -- Compilar esta sentencia cuando la nueva columna ya exista.
    EXEC sys.sp_executesql N'ALTER TABLE dbo.Venta WITH CHECK ADD CONSTRAINT CHK_Venta_Modalidad
        CHECK (
            modalidad IS NULL
            OR (modalidad COLLATE Latin1_General_100_BIN2 = ''Directa'' AND DATALENGTH(modalidad) = 7)
            OR (modalidad COLLATE Latin1_General_100_BIN2 = ''CuentaCorriente'' AND DATALENGTH(modalidad) = 15)
        );';

    COMMIT TRANSACTION;
END TRY
BEGIN CATCH
    IF XACT_STATE() <> 0
        ROLLBACK TRANSACTION;
    THROW;
END CATCH;
