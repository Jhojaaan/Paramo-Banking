# Incidente 18 de diciembre

## Línea de tiempo

- 30-nov 08:30: portal 3.1.4, ingresos 5/s, 1500 sesiones, GET /giros 6/s, p95=240 ms.
- 11-dic 21:00: portal 3.2.0; la lista se actualiza sola cada 6 s. giros-api sigue en 1.8.2.
- 14-dic 17:00: 1249 sesiones, 1204 sin interacción 5 min; GET /giros 208/s, p95=245 ms, core 42/60.
- 18-dic 07:00: lote de 4200 giros.
- 18-dic 08:05: ingresos 5/s, 1500 sesiones; GET /giros 255/s, core 51/60.
- 18-dic 08:09: 1800 sesiones, 300 sin interacción; 305/s, p95=900 ms, core 60/60.
- 18-dic 08:12: GET /giros origen=temporizador, sesión renovada.
- 18-dic 08:17–08:33: 405–605/s, 504 hasta 52 %, core al tope; réplicas 3→6 y límite 60→90 no bajan el tráfico.
- 18-dic 08:40: portal vuelve a 3.1.4.
- 18-dic 08:50: cierre forzado de sesiones. 08:52: 9/s, p95=235 ms.

## Hipótesis descartadas

- Más clientes que la quincena anterior: 08:00–08:50 hubo 15000 ingresos el 18-dic y también el 30-nov.
- Event loop de la API: retraso_max=5 ms, cpu=31 %, heap=48 %.
- Red api-core: latencia 0,6 ms, pérdida 0 %.
- Fuente 404: no explica 255–605 GET /giros por segundo.
- Bloqueos del core: bloqueos=0.

## Causa raíz con cifras

El portal 3.2.0 consulta la lista cada 6 s y cada GET renueva la sesión. Las sesiones inactivas no vencen. 1500 sesiones × 10 consultas/min ≈ 250/s, cerca de los 255/s de las 08:05. El 30-nov, sin temporizador, eran 6/s. El core pasa de holgura a 60/60 y aparecen 504. El 99 % de las peticiones de las 08:46 vienen de 3.2.0.

## Respuesta a Operaciones

No faltó capacidad de ingreso: hubo los mismos 15000 ingresos. Duplicar réplicas y subir el límite del core solo desplazó el cuello; el tráfico siguió en 517–605/s. Hay que quitar el polling y no renovar la sesión con el temporizador.

## Contención

Volver el portal a 3.1.4 y cerrar sesiones. A las 08:52 el API volvió a 9/s y p95=235 ms.

## Corrección permanente

La lista se carga por acción del cliente, sin `setInterval`. Esta entrega no implementa polling ni vencimiento de sesión, como pide el enunciado. El acceso a datos es R2DBC para no bloquear el event loop.
