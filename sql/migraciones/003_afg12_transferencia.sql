-- Etapa 1 de AFG-12, AFG-13 y AFG-57. Aplicar únicamente a AMPADMIN_TEST.
IF DB_NAME() <> N'AMPADMIN_TEST'
    THROW 50001, N'Destino incorrecto para la migración de Transferencias.', 1;

SET XACT_ABORT ON;
-- Opciones requeridas para indexar una columna calculada.
SET ANSI_NULLS ON;
SET ANSI_PADDING ON;
SET ANSI_WARNINGS ON;
SET ARITHABORT ON;
SET CONCAT_NULL_YIELDS_NULL ON;
SET QUOTED_IDENTIFIER ON;
SET NUMERIC_ROUNDABORT OFF;

BEGIN TRY
    BEGIN TRANSACTION;

    CREATE TABLE dbo.Transferencia (
        idTransferencia INT IDENTITY(1,1) NOT NULL,
        -- Se deriva de la identidad sin truncar números de más de seis dígitos.
        numeroComprobante AS CONVERT(VARCHAR(30), 'TRF-' +
            CASE WHEN idTransferencia < 1000000
                THEN RIGHT('000000' + CONVERT(VARCHAR(10), idTransferencia), 6)
                ELSE CONVERT(VARCHAR(10), idTransferencia)
            END) PERSISTED NOT NULL,
        tipo VARCHAR(10) NOT NULL,
        monto DECIMAL(18,2) NOT NULL,
        motivo VARCHAR(250) NOT NULL,
        referenciaBancaria VARCHAR(100) NULL,
        estado VARCHAR(15) NOT NULL CONSTRAINT DF_Transferencia_Estado DEFAULT ('Confirmada'),
        fechaRegistro DATETIME NOT NULL CONSTRAINT DF_Transferencia_FechaRegistro DEFAULT (GETDATE()),
        idUsuarioRegistro INT NOT NULL,
        fechaModificacion DATETIME NULL,
        idUsuarioModificacion INT NULL,
        fechaCierre DATETIME NULL,
        idUsuarioCierre INT NULL,

        CONSTRAINT PK_Transferencia PRIMARY KEY (idTransferencia),
        CONSTRAINT UQ_Transferencia_NumeroComprobante UNIQUE (numeroComprobante),
        CONSTRAINT CK_Transferencia_Tipo CHECK (
            tipo COLLATE Latin1_General_100_BIN2 IN ('Ingreso', 'Egreso')
            AND LEN(tipo) = DATALENGTH(tipo)
        ),
        CONSTRAINT CK_Transferencia_Monto CHECK (monto > 0),
        CONSTRAINT CK_Transferencia_Motivo CHECK (
            LEN(REPLACE(REPLACE(REPLACE(motivo, CHAR(9), ''), CHAR(10), ''), CHAR(13), '')) > 0
        ),
        CONSTRAINT CK_Transferencia_Estado CHECK (
            estado COLLATE Latin1_General_100_BIN2 IN ('Confirmada', 'Cerrada')
            AND LEN(estado) = DATALENGTH(estado)
        ),
        CONSTRAINT CK_Transferencia_Modificacion CHECK (
            (fechaModificacion IS NULL AND idUsuarioModificacion IS NULL)
            OR (fechaModificacion IS NOT NULL AND idUsuarioModificacion IS NOT NULL
                AND fechaModificacion >= fechaRegistro)
        ),
        CONSTRAINT CK_Transferencia_Cierre CHECK (
            (estado = 'Confirmada' AND fechaCierre IS NULL AND idUsuarioCierre IS NULL)
            OR (estado = 'Cerrada' AND fechaCierre IS NOT NULL AND idUsuarioCierre IS NOT NULL
                AND fechaCierre >= fechaRegistro
                AND (fechaModificacion IS NULL OR fechaCierre >= fechaModificacion))
        ),
        CONSTRAINT FK_Transferencia_UsuarioRegistro FOREIGN KEY (idUsuarioRegistro) REFERENCES dbo.Usuario(id),
        CONSTRAINT FK_Transferencia_UsuarioModificacion FOREIGN KEY (idUsuarioModificacion) REFERENCES dbo.Usuario(id),
        CONSTRAINT FK_Transferencia_UsuarioCierre FOREIGN KEY (idUsuarioCierre) REFERENCES dbo.Usuario(id)
    );

    COMMIT TRANSACTION;
END TRY
BEGIN CATCH
    IF XACT_STATE() <> 0
        ROLLBACK TRANSACTION;
    THROW;
END CATCH;
