-- Crear la base de datos
IF NOT EXISTS (SELECT * FROM sys.databases WHERE name = 'tienda_abarrotes')
BEGIN
    CREATE DATABASE tienda_abarrotes;
    PRINT '✅ Base de datos tienda_abarrotes creada';
END
GO

USE tienda_abarrotes;
GO

-- Tabla CATEGORIAS
CREATE TABLE CATEGORIAS (
    id_categoria INT IDENTITY(1,1) NOT NULL,
    nombre_categoria VARCHAR(100) NOT NULL UNIQUE,
    descripcion TEXT,
    CONSTRAINT PK_CATEGORIAS PRIMARY KEY (id_categoria)
);
GO

-- Tabla PROVEEDORES
CREATE TABLE PROVEEDORES (
    id_proveedor INT IDENTITY(1,1) NOT NULL,
    nombre_empresa VARCHAR(200) NOT NULL,
    contacto_nombre VARCHAR(150),
    telefono VARCHAR(20),
    email VARCHAR(100),
    direccion VARCHAR(255),
    rfc VARCHAR(13) UNIQUE,
    CONSTRAINT PK_PROVEEDORES PRIMARY KEY (id_proveedor)
);
GO

-- Tabla PRODUCTOS
CREATE TABLE PRODUCTOS (
    id_producto INT IDENTITY(1,1) NOT NULL,
    nombre_producto VARCHAR(200) NOT NULL,
    codigo_barras VARCHAR(50) NOT NULL UNIQUE,
    descripcion TEXT,
    id_categoria INT,
    id_proveedor INT,
    precio_compra DECIMAL(10,2) NOT NULL,
    precio_venta DECIMAL(10,2) NOT NULL,
    stock_actual INT NOT NULL DEFAULT 0,
    stock_minimo INT NOT NULL DEFAULT 5,
    fecha_caducidad DATE,
    requiere_refrigeracion BIT DEFAULT 0,
    activo BIT DEFAULT 1,
    CONSTRAINT PK_PRODUCTOS PRIMARY KEY (id_producto),
    CONSTRAINT FK_PRODUCTOS_CATEGORIA FOREIGN KEY (id_categoria) REFERENCES CATEGORIAS(id_categoria),
    CONSTRAINT FK_PRODUCTOS_PROVEEDOR FOREIGN KEY (id_proveedor) REFERENCES PROVEEDORES(id_proveedor),
    CONSTRAINT CHK_PRODUCTOS_PRECIO CHECK (precio_venta > precio_compra),
    CONSTRAINT CHK_PRODUCTOS_PRECIO_COMPRA CHECK (precio_compra > 0),
    CONSTRAINT CHK_PRODUCTOS_STOCK CHECK (stock_actual >= 0)
);
GO

-- Insertar categoría por defecto
INSERT INTO CATEGORIAS (nombre_categoria, descripcion) 
VALUES ('General', 'Categoría general');
GO

-- Tabla USUARIOS
CREATE TABLE USUARIOS (
    id_usuario INT IDENTITY(1,1) NOT NULL,
    nombre_usuario VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    nombre_completo VARCHAR(200) NOT NULL,
    tipo_usuario VARCHAR(20) NOT NULL,
    activo BIT DEFAULT 1,
    fecha_creacion DATETIME DEFAULT GETDATE(),
    CONSTRAINT PK_USUARIOS PRIMARY KEY (id_usuario),
    CONSTRAINT CHK_USUARIOS_TIPO CHECK (tipo_usuario IN ('dueno', 'cajero'))
);
GO

-- Insertar usuarios por defecto
INSERT INTO USUARIOS (nombre_usuario, password, nombre_completo, tipo_usuario) 
VALUES 
('admin', 'admin123', 'Administrador', 'dueno'),
('cajero1', 'cajero123', 'Cajero Principal', 'cajero');
GO

PRINT '╔════════════════════════════════════════╗';
PRINT '║   ✅ BASE DE DATOS CONFIGURADA ✅     ║';
PRINT '╚════════════════════════════════════════╝';
GO