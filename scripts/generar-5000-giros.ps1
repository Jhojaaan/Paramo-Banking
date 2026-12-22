# Inserta giros de carga para CL-01 hasta completar al menos 5000.
# Requiere PostgreSQL local: base giros, usuario giros, clave giros.

$ErrorActionPreference = 'Stop'
$psql = Join-Path $env:USERPROFILE 'scoop\apps\postgresql\current\bin\psql.exe'
if (-not (Test-Path $psql)) {
    throw 'No se encontró psql. Instale PostgreSQL local y deje psql en scoop.'
}

$env:PGPASSWORD = 'giros'
$env:PGCLIENTENCODING = 'UTF8'
$sqlFile = Join-Path $env:TEMP 'generar-5000-giros.sql'
@'
INSERT INTO giro (giro_id, cliente_id, valor_usd, pais_origen, remitente, fecha_mensaje, fecha_valor, estado)
SELECT
    'G-P-' || lpad(gs::text, 4, '0'),
    'CL-01',
    100.00,
    'Espana',
    'REMITENTE CARGA PRUEBA',
    DATE '2026-12-01',
    DATE '2026-12-07',
    'RECIBIDO'
FROM generate_series(1, 5000) AS gs
ON CONFLICT (giro_id) DO NOTHING;

SELECT COUNT(*) AS giros_cl01 FROM giro WHERE cliente_id = 'CL-01';
'@ | Set-Content -Path $sqlFile -Encoding ascii

& $psql -U giros -d giros -h 127.0.0.1 -v ON_ERROR_STOP=1 -f $sqlFile
Remove-Item Env:PGPASSWORD
