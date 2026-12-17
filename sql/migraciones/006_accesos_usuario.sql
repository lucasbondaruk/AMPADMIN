-- Permisos individuales de empleados. Destino exclusivo: AMPADMIN_FINAL.
IF DB_NAME() COLLATE Latin1_General_100_BIN2 <> N'AMPADMIN_FINAL'
    THROW 50006, N'Destino incorrecto para la migración 006. Seleccione AMPADMIN_FINAL.', 1;

SET ANSI_NULLS ON;
SET QUOTED_IDENTIFIER ON;
SET XACT_ABORT ON;

BEGIN TRY
    BEGIN TRANSACTION;

    IF OBJECT_ID(N'dbo.AccesosUsuario') IS NOT NULL
        THROW 50007, N'AccesosUsuario ya existe. Verifique su estructura antes de continuar.', 1;

    CREATE TABLE [dbo].[AccesosUsuario] (
        [idAccesoUsuario] INT IDENTITY(1,1) NOT NULL,
        [descripcion] VARCHAR(100) NOT NULL,
        [idUsuario] INT NOT NULL,
        CONSTRAINT [PK_AccesosUsuario]
            PRIMARY KEY CLUSTERED ([idAccesoUsuario] ASC),
        CONSTRAINT [UQ_AccesosUsuario_idUsuario]
            UNIQUE NONCLUSTERED ([idUsuario] ASC)
    ) ON [PRIMARY];

    ALTER TABLE [dbo].[AccesosUsuario] WITH CHECK
        ADD CONSTRAINT [FK_AccesosUsuario_Usuario]
        FOREIGN KEY ([idUsuario]) REFERENCES [dbo].[Usuario] ([id])
        ON DELETE CASCADE;

    ALTER TABLE [dbo].[AccesosUsuario]
        CHECK CONSTRAINT [FK_AccesosUsuario_Usuario];

    COMMIT TRANSACTION;
END TRY
BEGIN CATCH
    IF XACT_STATE() <> 0
        ROLLBACK TRANSACTION;
    THROW;
END CATCH;
