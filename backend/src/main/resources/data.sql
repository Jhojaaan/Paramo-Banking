INSERT INTO cliente (cliente_id) VALUES ('CL-01'), ('CL-02')
ON CONFLICT (cliente_id) DO NOTHING;

INSERT INTO cuenta (cuenta_id, cliente_id) VALUES
    ('AH-1001', 'CL-01'),
    ('CC-1002', 'CL-01'),
    ('AH-2001', 'CL-02')
ON CONFLICT (cuenta_id) DO NOTHING;

INSERT INTO tasa_compra (fecha, pesos_por_dolar) VALUES
    ('2026-10-15', 3905.10),
    ('2026-10-23', 3912.40),
    ('2026-12-07', 3874.15),
    ('2026-12-09', 3861.70),
    ('2026-12-18', 3815.90),
    ('2026-12-21', 3842.60),
    ('2026-12-22', 3850.25)
ON CONFLICT (fecha) DO NOTHING;

INSERT INTO giro (giro_id, cliente_id, valor_usd, pais_origen, remitente, fecha_mensaje, fecha_valor, estado) VALUES
    ('G-301', 'CL-01', 250.00, 'España', 'JOSE IGNACIO MUNOZ PENA', '2026-12-04', '2026-12-08', 'RECIBIDO'),
    ('G-302', 'CL-01', 485.00, 'Estados Unidos', 'MARIA FERNANDA DE LOS ANGELES CASTA', '2026-12-17', '2026-12-18', 'RECIBIDO'),
    ('G-303', 'CL-01', 1200.00, 'Chile', 'ANDRES GOMEZ LARA', '2026-12-21', '2026-12-23', 'RECIBIDO'),
    ('G-304', 'CL-01', 90.00, 'Estados Unidos', 'LUCIA IBANEZ ROJAS', '2026-10-22', '2026-10-23', 'RECIBIDO'),
    ('G-305', 'CL-01', 300.00, 'Canadá', 'PEDRO NUNEZ DIAZ', '2026-10-14', '2026-10-15', 'RECIBIDO'),
    ('G-306', 'CL-01', 650.00, 'España', 'JOSE IGNACIO MUNOZ PENA', '2026-12-07', '2026-12-09', 'ABONADO'),
    ('G-307', 'CL-02', 175.50, 'Italia', 'CHIARA ROSSI', '2026-12-18', '2026-12-21', 'RECIBIDO')
ON CONFLICT (giro_id) DO NOTHING;

INSERT INTO abono (abono_id, giro_id, cuenta_destino, concepto, valor_cop, fecha) VALUES
    ('A-1', 'G-306', 'AH-1001', 'REMESA_FAMILIAR', 2482532, '2026-12-10')
ON CONFLICT (abono_id) DO NOTHING;
