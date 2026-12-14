/* =====================================================================
   005 - Integración con MercadoLibre (pestaña "Mercado" de Informes)
   Crea las tablas que usa AMPADMIN para guardar la cuenta vinculada
   y la información del mercado del día. Es IDEMPOTENTE: se puede correr
   varias veces sin duplicar nada ni borrar datos.

   Tablas:
     MLCuenta         Una sola fila: tokens de acceso a MercadoLibre. Es compartida
                      por todas las PCs, porque cada renovación del token invalida
                      el anterior.
     MLCategoria      Categorías de MercadoLibre que se siguen (editables).
     MLActualizacion  Resultado de la última consulta por día y categoría.
     MLTendencia      Búsquedas en tendencia del día, por categoría.
     MLMasVendido     Productos más vendidos del día, por categoría.

   ANTES DE EJECUTAR: elegí tu base de AMPADMIN en el desplegable de SSMS
   (AMPADMIN, AMPADMIN_FINAL o la que uses). Si quedó en "master", el script
   se detiene sin crear nada.
   ===================================================================== */
IF DB_NAME() IN ('master', 'model', 'msdb', 'tempdb')
BEGIN
    RAISERROR('Elegí la base de datos de AMPADMIN antes de ejecutar este script. No se creó nada.', 16, 1);
    SET NOEXEC ON;
END
GO

IF OBJECT_ID('dbo.MLCuenta', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.MLCuenta (
        idMLCuenta    INT           NOT NULL CONSTRAINT PK_MLCuenta PRIMARY KEY
                                    CONSTRAINT CK_MLCuenta_Unica CHECK (idMLCuenta = 1),
        userIdML      BIGINT        NULL,
        nickname      VARCHAR(100)  NULL,
        accessToken   VARCHAR(500)  NULL,
        refreshToken  VARCHAR(500)  NULL,
        venceAccess   DATETIME2(0)  NULL,
        actualizado   DATETIME2(0)  NOT NULL CONSTRAINT DF_MLCuenta_actualizado DEFAULT SYSDATETIME()
    );
    PRINT 'Tabla MLCuenta creada.';
END
GO

-- Fila única (vacía) desde el inicio: así el bloqueo de fila evita que dos PCs pidan tokens a la vez
IF NOT EXISTS (SELECT 1 FROM dbo.MLCuenta WHERE idMLCuenta = 1)
    INSERT INTO dbo.MLCuenta (idMLCuenta) VALUES (1);
GO

IF OBJECT_ID('dbo.MLCategoria', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.MLCategoria (
        idCategoriaML VARCHAR(20)   NOT NULL CONSTRAINT PK_MLCategoria PRIMARY KEY,
        nombre        NVARCHAR(100) NOT NULL,
        activa        BIT           NOT NULL CONSTRAINT DF_MLCategoria_activa DEFAULT 1,
        orden         INT           NOT NULL CONSTRAINT DF_MLCategoria_orden DEFAULT 0
    );
    PRINT 'Tabla MLCategoria creada.';
END
GO

-- Categorías iniciales del rubro (solo se agregan si no existen)
INSERT INTO dbo.MLCategoria (idCategoriaML, nombre, activa, orden)
SELECT v.id, v.nombre, 1, v.orden
FROM (VALUES ('MLA2467', N'Electricidad', 1),
             ('MLA5228', N'Herramientas Eléctricas', 2),
             ('MLA5976', N'Testers y Equipos de Medición', 3)) AS v(id, nombre, orden)
WHERE NOT EXISTS (SELECT 1 FROM dbo.MLCategoria c WHERE c.idCategoriaML = v.id);
GO

IF OBJECT_ID('dbo.MLActualizacion', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.MLActualizacion (
        fecha             DATE          NOT NULL,
        idCategoriaML     VARCHAR(20)   NOT NULL,
        tendenciasOk      BIT           NOT NULL,
        masVendidosOk     BIT           NOT NULL,
        detalle           NVARCHAR(400) NULL,
        actualizado       DATETIME2(0)  NOT NULL CONSTRAINT DF_MLActualizacion_actualizado DEFAULT SYSDATETIME(),
        CONSTRAINT PK_MLActualizacion PRIMARY KEY (fecha, idCategoriaML)
    );
    PRINT 'Tabla MLActualizacion creada.';
END
GO

IF OBJECT_ID('dbo.MLTendencia', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.MLTendencia (
        idMLTendencia INT IDENTITY(1,1) NOT NULL CONSTRAINT PK_MLTendencia PRIMARY KEY,
        fecha         DATE          NOT NULL,
        idCategoriaML VARCHAR(20)   NOT NULL,
        posicion      INT           NOT NULL,
        keyword       NVARCHAR(200) NOT NULL,
        url           VARCHAR(500)  NULL
    );
    CREATE INDEX IX_MLTendencia_fecha ON dbo.MLTendencia (fecha, idCategoriaML, posicion);
    PRINT 'Tabla MLTendencia creada.';
END
GO

IF OBJECT_ID('dbo.MLMasVendido', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.MLMasVendido (
        idMLMasVendido INT IDENTITY(1,1) NOT NULL CONSTRAINT PK_MLMasVendido PRIMARY KEY,
        fecha          DATE          NOT NULL,
        idCategoriaML  VARCHAR(20)   NOT NULL,
        posicion       INT           NOT NULL,
        idML           VARCHAR(40)   NOT NULL,
        tipo           VARCHAR(20)   NULL,
        titulo         NVARCHAR(300) NULL,
        precio         DECIMAL(18,2) NULL,
        url            VARCHAR(500)  NULL
    );
    CREATE INDEX IX_MLMasVendido_fecha ON dbo.MLMasVendido (fecha, idCategoriaML, posicion);
    PRINT 'Tabla MLMasVendido creada.';
END
GO

/* ---------------- VERIFICACIÓN ----------------
   Tienen que aparecer las 5 tablas y las 3 categorías. */
SELECT name AS tabla FROM sys.tables
WHERE name IN ('MLCuenta', 'MLCategoria', 'MLActualizacion', 'MLTendencia', 'MLMasVendido')
ORDER BY name;

SELECT idCategoriaML, nombre, activa, orden FROM dbo.MLCategoria ORDER BY orden;
GO

SET NOEXEC OFF;
GO
