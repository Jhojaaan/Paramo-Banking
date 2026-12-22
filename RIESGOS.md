# Riesgos de la solución

## Riesgo 1 — Identidad simulada por encabezado
- Probabilidad: alta en un ambiente expuesto; baja en la prueba local.
- Impacto: cualquiera puede enviar `X-Cliente-Id: CL-01` y ver o abonar giros ajenos.
- Mitigación: dejar explícito que es autenticación de prueba; en un paso siguiente, sesión real y autorización en servidor.
- Señal de alerta: peticiones a `/api/v1/giros` sin el encabezado o con un cliente distinto al de la sesión del portal.

## Riesgo 2 — Reloj fijo de la prueba
- Probabilidad: media si alguien despliega este corte sin cambiar `application.properties`.
- Impacto: el plazo de 60 días y “hoy” quedarían congelados el 22-dic-2026; G-303 nunca se habilitaría.
- Mitigación: el reloj es configurable; en un entorno real se deja `app.clock.fixed-instant` vacío para usar la hora de `America/Bogota`.
- Señal de alerta: la fecha de los abonos nuevos sigue siendo 2026-12-22 días después.

## Riesgo 3 — Extracto incompleto de tasas
- Probabilidad: media cuando entren giros con fecha valor fuera de la sección 4.1.
- Impacto: si no hay publicación en o antes de la fecha valor, el cálculo falla con `TASA_NO_DISPONIBLE` y el cliente no ve pesos.
- Mitigación: la búsqueda usa la última tasa `<= fechaValor`; falta un proceso que cargue cada publicación hábil.
- Señal de alerta: errores `TASA_NO_DISPONIBLE` o giros RECIBIDO sin poder calcular pesos.
