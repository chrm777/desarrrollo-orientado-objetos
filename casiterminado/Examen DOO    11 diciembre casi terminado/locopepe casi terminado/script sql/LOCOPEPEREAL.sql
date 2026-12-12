DROP DATABASE IF EXISTS locopepe;
CREATE DATABASE locopepe CHARACTER SET utf8mb4;
USE locopepe;

CREATE TABLE cliente (
    rut     VARCHAR(10) PRIMARY KEY,
    nombre  VARCHAR(50) NOT NULL
);

CREATE TABLE pedido (
    codigo         VARCHAR(7)  PRIMARY KEY,
    tipo           VARCHAR(12) NOT NULL,
    rut_cliente    VARCHAR(10) NOT NULL,
    estado         VARCHAR(20) NOT NULL,
    cantidad       INT         NOT NULL,
    tamano         VARCHAR(2)  NULL,
    topping        VARCHAR(20) NULL,
    volumen_ml     INT         NULL,
    con_hielo      BOOLEAN     NULL,
    nombre_promo   VARCHAR(20) NULL,
    descuento_pct  INT         NULL,
    FOREIGN KEY (rut_cliente) REFERENCES cliente (rut)

);