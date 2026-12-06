-- Etapa 1 de AFG-8, AFG-9 y AFG-10. Destino exclusivo: AMPADMIN_TEST.
IF DB_NAME() COLLATE Latin1_General_100_BIN2 <> N'AMPADMIN_TEST'
    THROW 50001, N'Destino incorrecto para la migración 004. Seleccione AMPADMIN_TEST.', 1;

IF @@TRANCOUNT <> 0
    THROW 50002, N'Ejecute la migración 004 en una sesión sin una transacción abierta.', 1;

SET XACT_ABORT ON;
-- Opciones requeridas por el índice filtrado.
SET ANSI_NULLS ON;
SET ANSI_PADDING ON;
SET ANSI_WARNINGS ON;
SET ARITHABORT ON;
SET CONCAT_NULL_YIELDS_NULL ON;
SET QUOTED_IDENTIFIER ON;
SET NUMERIC_ROUNDABORT OFF;

BEGIN TRY
    BEGIN TRANSACTION;

    -- Exigir las claves primarias simples INT del esquema aprobado.
    IF EXISTS (
        SELECT 1
        FROM (VALUES
            (N'dbo.Venta', N'idVenta'),
            (N'dbo.Usuario', N'id'),
            (N'dbo.MovimientoCaja', N'idMovimientoCaja'),
            (N'dbo.DetalleVenta', N'idDetalleVenta')
        ) AS dependencia(tabla, columna)
        WHERE NOT EXISTS (
            SELECT 1
            FROM sys.key_constraints AS pk
            JOIN sys.index_columns AS ic
                ON ic.object_id = pk.parent_object_id
                AND ic.index_id = pk.unique_index_id
                AND ic.key_ordinal = 1
            JOIN sys.columns AS c
                ON c.object_id = ic.object_id AND c.column_id = ic.column_id
            WHERE pk.type = 'PK'
                AND pk.parent_object_id = OBJECT_ID(dependencia.tabla, 'U')
                AND c.name = dependencia.columna
                AND c.user_type_id = TYPE_ID(N'int')
                AND c.is_nullable = 0
                AND NOT EXISTS (
                    SELECT 1
                    FROM sys.index_columns AS otra
                    WHERE otra.object_id = ic.object_id AND otra.index_id = ic.index_id
                        AND otra.key_ordinal > 1
                )
        )
    )
        THROW 50003, N'Una clave requerida de Venta, Usuario, MovimientoCaja o DetalleVenta falta o no es una PK simple INT.', 1;

    -- Ante objetos existentes, detenerse en vez de asumir que sus definiciones coinciden.
    IF OBJECT_ID(N'dbo.Devolucion') IS NOT NULL
        OR OBJECT_ID(N'dbo.DetalleDevolucion') IS NOT NULL
        OR COL_LENGTH(N'dbo.DetalleVenta', N'importeConImpuestos') IS NOT NULL
        THROW 50004, N'Ya existen objetos de la migración 004. Verifique si está aplicada o si existe una instalación parcial o incompatible.', 1;

    CREATE TABLE dbo.Devolucion (
        idDevolucion INT IDENTITY(1,1) NOT NULL,
        idVenta INT NOT NULL,
        modalidadCompensacion VARCHAR(6) NOT NULL,
        motivo VARCHAR(250) NULL,
        reponeStock BIT NOT NULL,
        fechaRegistro DATETIME NOT NULL CONSTRAINT DF_Devolucion_FechaRegistro DEFAULT (GETDATE()),
        idUsuarioRegistro INT NOT NULL,
        estado VARCHAR(15) NOT NULL CONSTRAINT DF_Devolucion_Estado DEFAULT ('Confirmada'),
        idMovimientoCaja INT NULL,

        CONSTRAINT PK_Devolucion PRIMARY KEY (idDevolucion),
        CONSTRAINT FK_Devolucion_Venta FOREIGN KEY (idVenta) REFERENCES dbo.Venta(idVenta),
        CONSTRAINT FK_Devolucion_UsuarioRegistro FOREIGN KEY (idUsuarioRegistro) REFERENCES dbo.Usuario(id),
        CONSTRAINT FK_Devolucion_MovimientoCaja FOREIGN KEY (idMovimientoCaja)
            REFERENCES dbo.MovimientoCaja(idMovimientoCaja),
        CONSTRAINT CK_Devolucion_Compensacion CHECK (
            (modalidadCompensacion COLLATE Latin1_General_100_BIN2 = 'Vale'
                AND DATALENGTH(modalidadCompensacion) = 4 AND idMovimientoCaja IS NULL)
            OR (modalidadCompensacion COLLATE Latin1_General_100_BIN2 = 'Dinero'
                AND DATALENGTH(modalidadCompensacion) = 6 AND idMovimientoCaja IS NOT NULL)
        ),
        CONSTRAINT CK_Devolucion_Estado CHECK (
            estado COLLATE Latin1_General_100_BIN2 = 'Confirmada' AND DATALENGTH(estado) = 10
        )
    );

    CREATE UNIQUE INDEX UQ_Devolucion_MovimientoCaja
        ON dbo.Devolucion (idMovimientoCaja) WHERE idMovimientoCaja IS NOT NULL;

    CREATE TABLE dbo.DetalleDevolucion (
        idDevolucion INT NOT NULL,
        idDetalleVenta INT NOT NULL,
        cantidad INT NOT NULL,
        importeNetoDevuelto DECIMAL(18,2) NOT NULL,
        importeDevuelto DECIMAL(18,2) NOT NULL,

        CONSTRAINT PK_DetalleDevolucion PRIMARY KEY (idDevolucion, idDetalleVenta),
        CONSTRAINT FK_DetalleDevolucion_Devolucion FOREIGN KEY (idDevolucion)
            REFERENCES dbo.Devolucion(idDevolucion),
        CONSTRAINT FK_DetalleDevolucion_DetalleVenta FOREIGN KEY (idDetalleVenta)
            REFERENCES dbo.DetalleVenta(idDetalleVenta),
        CONSTRAINT CK_DetalleDevolucion_Cantidad CHECK (cantidad > 0),
        CONSTRAINT CK_DetalleDevolucion_ImporteNeto CHECK (importeNetoDevuelto >= 0),
        CONSTRAINT CK_DetalleDevolucion_Importe CHECK (importeDevuelto >= 0)
    );

    CREATE INDEX IX_DetalleDevolucion_DetalleVenta ON dbo.DetalleDevolucion (idDetalleVenta);

    ALTER TABLE dbo.DetalleVenta ADD importeConImpuestos DECIMAL(18,2) NULL;

    COMMIT TRANSACTION;
END TRY
BEGIN CATCH
    IF XACT_STATE() <> 0
        ROLLBACK TRANSACTION;
    THROW;
END CATCH;
