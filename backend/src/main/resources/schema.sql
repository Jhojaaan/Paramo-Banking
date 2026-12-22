CREATE TABLE IF NOT EXISTS cliente (
    cliente_id VARCHAR(16) PRIMARY KEY
);

CREATE TABLE IF NOT EXISTS cuenta (
    cuenta_id VARCHAR(16) PRIMARY KEY,
    cliente_id VARCHAR(16) NOT NULL REFERENCES cliente (cliente_id)
);

CREATE TABLE IF NOT EXISTS tasa_compra (
    fecha DATE PRIMARY KEY,
    pesos_por_dolar NUMERIC(12, 2) NOT NULL
);

CREATE TABLE IF NOT EXISTS giro (
    giro_id VARCHAR(32) PRIMARY KEY,
    cliente_id VARCHAR(16) NOT NULL REFERENCES cliente (cliente_id),
    valor_usd NUMERIC(12, 2) NOT NULL,
    pais_origen VARCHAR(80) NOT NULL,
    remitente VARCHAR(35) NOT NULL,
    fecha_mensaje DATE NOT NULL,
    fecha_valor DATE NOT NULL,
    estado VARCHAR(16) NOT NULL,
    CONSTRAINT giro_estado_chk CHECK (estado IN ('RECIBIDO', 'ABONADO'))
);

CREATE TABLE IF NOT EXISTS abono (
    abono_id VARCHAR(40) PRIMARY KEY,
    giro_id VARCHAR(32) NOT NULL UNIQUE REFERENCES giro (giro_id),
    cuenta_destino VARCHAR(16) NOT NULL REFERENCES cuenta (cuenta_id),
    concepto VARCHAR(32) NOT NULL,
    valor_cop BIGINT NOT NULL,
    fecha DATE NOT NULL
);

CREATE INDEX IF NOT EXISTS giro_cliente_fecha_idx
    ON giro (cliente_id, fecha_mensaje DESC, giro_id DESC);

ALTER TABLE abono ALTER COLUMN abono_id TYPE VARCHAR(40);
