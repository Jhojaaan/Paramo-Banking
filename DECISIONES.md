# Registro de decisiones — DS-FS-20261222-nspb
Inicio: 16:20 · Fin de la Parte 1: 17:17 · Fin: 17:29

## Supuestos
| # | Supuesto | Por qué lo asumí | Qué cambiaría si es falso |
|---|---|---|---|
| S-01 | El día 60 cuenta: se puede abonar si `hoy <= fechaValor + 60 días calendario`. El 22-dic-2026 G-304 (fecha valor 2026-10-23) todavía se puede abonar; G-305 (fecha valor 2026-10-15, último día 2026-12-14) ya no. | El enunciado dice que el cliente tiene 60 días calendario desde la fecha valor para abonar; después se devuelve. El candidato confirmó que el día 60 es inclusivo. | Si el plazo fuera exclusivo, G-304 ya no se podría abonar el 22-dic-2026 y el último día sería `fechaValor + 59`. |
| S-02 | La tasa del giro es la última publicación con fecha `<= fechaValor`. Una tasa rige hasta la siguiente publicación. G-301 (fecha valor 2026-12-08) usa la tasa del 2026-12-07. | El glosario dice que la tasa rige hasta la siguiente publicación y que a cada giro le corresponde la de su fecha valor, sin importar cuándo se abone. | Si hiciera falta tasa exacta del día, G-301 no tendría tasa el 2026-12-08. |
| S-03 | Los pesos se redondean con HALF_UP a 0 decimales. G-306 debe dar 2.482.532 COP. | El abono es en pesos enteros. HALF_UP reproduce el abono A-1. | Si HALF_UP no diera 2.482.532, habría que detenerse y revisar la fórmula. |
| S-04 | Si no hay ninguna tasa publicada en o antes de `fechaValor`, el cálculo no puede continuar. | La sección 4.1 solo entrega un extracto de tasas. | Habría que definir interpolación o tasa futura con el negocio. |
| S-05 | “Hoy” es la fecha calendario del reloj configurable en zona `America/Bogota`. Por defecto `2026-12-22T10:00:00-05:00`. | El enunciado fija la fecha del sistema y exige que sea configurable. | El día de corte podría cambiar cerca de medianoche. |
| S-06 | Abonar significa acreditar pesos en la cuenta del cliente y pasar el giro de RECIBIDO a ABONADO. | Glosario y aclaración del candidato. | El estado y el plazo no coincidirían con el portal. |
| S-07 | La comisión es 6,00 USD más IVA del 19 % (7,14 USD) y se resta en dólares antes de convertir. | Está escrito en el glosario. | G-306 no daría 2.482.532. |
| S-08 | Un giro ajeno o inexistente responde 404, sin distinguir ambos casos. | Evita filtrar si el giro existe para otro cliente. | Un 403 revelaría existencia. |

## Decisiones
### D-01 Hora de inicio registrada
- **Tema:** stack | arquitectura | patrón | diseño | datos | seguridad | rendimiento | pruebas | operación | proceso | otro — elegido: proceso
- **Contexto:** El enunciado exige registrar la hora de inicio, la de fin de la Parte 1 y la de fin.
- **Alternativas consideradas:** (1) Usar la hora en que arrancó un corte posterior. (2) Dejar el placeholder hasta el cierre. (3) Registrar 16:20, cuando el candidato abrió el enunciado a las 4:20 p. m. America/Bogota el 2026-12-22.
- **Decisión:** Inicio = 16:20. El candidato confirmó esa hora de apertura.
- **Por qué:** Esa es la hora real de apertura del enunciado. No se inventa otra hora de inicio.
- **Consecuencias y trade-offs:** El reloj de la prueba corre desde 16:20.
- **Dónde se ve:** encabezado de este archivo.

### D-02 PostgreSQL local, sin Docker
- **Tema:** stack | arquitectura | patrón | diseño | datos | seguridad | rendimiento | pruebas | operación | proceso | otro — elegido: datos
- **Contexto:** Hay que persistir giros, abonos, tasas, clientes y cuentas. Docker no está en el PATH.
- **Alternativas consideradas:** (1) Docker + PostgreSQL: más reproducible, pero Docker no está disponible. (2) H2 en memoria: arranca sin instalar nada, pero no es el almacén elegido. (3) PostgreSQL instalado en local.
- **Decisión:** PostgreSQL local. Base `giros`, usuario `giros`, contraseña `giros`, puerto 5432. No se cambia a H2.
- **Por qué:** El candidato eligió PostgreSQL. Sin Docker, la instalación local es la vía que queda.
- **Consecuencias y trade-offs:** `mvn test` exige PostgreSQL encendido. No hay Testcontainers.
- **Dónde se ve:** `application.properties`, README.md.

### D-03 Acceso con R2DBC, no JDBC/JPA bloqueante
- **Tema:** stack | arquitectura | patrón | diseño | datos | seguridad | rendimiento | pruebas | operación | proceso | otro — elegido: stack
- **Contexto:** Spring WebFlux no puede bloquear el event loop. El incidente del 18 de diciembre ya saturó el core.
- **Alternativas consideradas:** (1) JPA/JDBC: familiar, pero bloquea. (2) H2 con JDBC: simple y bloqueante. (3) R2DBC sobre PostgreSQL.
- **Decisión:** Spring Data R2DBC.
- **Por qué:** Cumple el acceso no bloqueante con la base elegida.
- **Consecuencias y trade-offs:** El mapeo es más explícito que en JPA.
- **Dónde se ve:** `backend/pom.xml`, repositorios R2DBC.

### D-04 Reloj configurable
- **Tema:** stack | arquitectura | patrón | diseño | datos | seguridad | rendimiento | pruebas | operación | proceso | otro — elegido: diseño
- **Contexto:** La prueba fija el 22-dic-2026 10:00 America/Bogota y pide fecha configurable.
- **Alternativas consideradas:** (1) Reloj del sistema operativo. (2) Pasar la fecha en cada método. (3) Bean `Clock` leído de configuración.
- **Decisión:** `Clock` configurable con los valores de la prueba por defecto.
- **Por qué:** Un solo reloj inyectable fija “hoy” para plazo y abono.
- **Consecuencias y trade-offs:** En un entorno real habría que vaciar el instante fijo.
- **Dónde se ve:** `ClockConfig`, `application.properties`.

### D-05 Fórmula de pesos y redondeo HALF_UP
- **Tema:** stack | arquitectura | patrón | diseño | datos | seguridad | rendimiento | pruebas | operación | proceso | otro — elegido: diseño
- **Contexto:** Hubo 52 reclamos por pesos distintos. A-1 de G-306 es 2.482.532 COP.
- **Alternativas consideradas:** (1) Convertir primero y restar comisión en pesos. (2) Restar solo 6,00 USD. (3) Restar 7,14 USD, convertir y redondear HALF_UP. (4) HALF_EVEN o truncar.
- **Decisión:** `HALF_UP((valorUSD - 7,14) * tasa, 0)` con `BigDecimal`. G-306 = 2.482.532.
- **Por qué:** El glosario manda descontar comisión con IVA en dólares antes de convertir.
- **Consecuencias y trade-offs:** Otro orden rompería la conciliación con A-1.
- **Dónde se ve:** `CalculadoraPesos`, prueba de G-306.

### D-06 Tasa vigente en la fecha valor
- **Tema:** stack | arquitectura | patrón | diseño | datos | seguridad | rendimiento | pruebas | operación | proceso | otro — elegido: diseño
- **Contexto:** G-301 tiene fecha valor 2026-12-08 y ese día no hay publicación.
- **Alternativas consideradas:** (1) Tasa exacta del día. (2) Tasa del día del abono. (3) Última publicación en o antes de `fechaValor`.
- **Decisión:** Última tasa con fecha `<= fechaValor`. G-301 usa 2026-12-07.
- **Por qué:** La tasa rige hasta la siguiente publicación y corresponde a la fecha valor.
- **Consecuencias y trade-offs:** Si no hay tasa previa, el cálculo falla con `TASA_NO_DISPONIBLE`.
- **Dónde se ve:** `TasaCatalogo`, prueba de G-301.

### D-07 Día 60 inclusivo y significado de abonar
- **Tema:** stack | arquitectura | patrón | diseño | datos | seguridad | rendimiento | pruebas | operación | proceso | otro — elegido: diseño
- **Contexto:** Hay que decidir si el día 60 todavía permite abonar y qué significa abonar.
- **Alternativas consideradas:** (1) Día 60 exclusivo. (2) Día 60 inclusivo. (3) 60 días hábiles. Abonar: pago del exterior vs crédito en cuenta.
- **Decisión:** El día 60 cuenta. Abonar acredita pesos y pasa RECIBIDO → ABONADO.
- **Por qué:** El candidato confirmó el día 60 inclusivo. G-304 sigue disponible el 22-dic-2026.
- **Consecuencias y trade-offs:** Un día de diferencia cambia G-304.
- **Dónde se ve:** `DisponibilidadAbono`, pruebas de G-303, G-304 y G-305.

### D-08 No implementar vencimiento de sesión ni polling de la lista
- **Tema:** stack | arquitectura | patrón | diseño | datos | seguridad | rendimiento | pruebas | operación | proceso | otro — elegido: seguridad
- **Contexto:** El enunciado prohíbe implementar el timeout de 5 minutos. El incidente vino del refresco cada 6 s.
- **Alternativas consideradas:** (1) Implementar timeout. (2) Polling de la lista. (3) No implementar ninguna de las dos.
- **Decisión:** No hay timeout ni polling.
- **Por qué:** El enunciado lo prohíbe y el polling fue la causa del incidente.
- **Consecuencias y trade-offs:** La lista solo se recarga por acción del cliente o tras un abono.
- **Dónde se ve:** frontend `app.ts`; este archivo.

### D-09 Identidad simulada con X-Cliente-Id
- **Tema:** stack | arquitectura | patrón | diseño | datos | seguridad | rendimiento | pruebas | operación | proceso | otro — elegido: seguridad
- **Contexto:** La autenticación es simulada para CL-01 y CL-02. Un cliente solo ve lo suyo.
- **Alternativas consideradas:** (1) Query param `clienteId`: queda en historial y logs de URL. (2) HTTP Basic inventado: más ceremonia sin proveedor real. (3) Encabezado `X-Cliente-Id`.
- **Decisión:** Encabezado `X-Cliente-Id` con `CL-01` o `CL-02`. Si falta o no es válido: 401.
- **Por qué:** Es explícito, no viaja en la URL y el frontend puede enviarlo en cada petición.
- **Consecuencias y trade-offs:** No es autenticación real; está registrado como riesgo.
- **Dónde se ve:** `ClienteAutenticado`, `GiroController`, frontend.

### D-10 Coincidencia de remitente sin revelarlo
- **Tema:** stack | arquitectura | patrón | diseño | datos | seguridad | rendimiento | pruebas | operación | proceso | otro — elegido: seguridad
- **Contexto:** El cliente escribe tildes y eñes; la red guarda A-Z y corta a 35. El nombre registrado no puede salir del servidor. Hubo 9 cobros de giros ajenos.
- **Alternativas consideradas:** (1) Igualdad exacta: rechaza tildes y nombres completos. (2) Distancia de edición laxa: puede aceptar un remitente distinto. (3) Normalizar (sin tildes ni ñ, mayúsculas) y, si lo guardado tiene 35 caracteres, aceptar prefijo.
- **Decisión:** Normalizar y comparar. Prefijo solo si el registrado mide 35. Errores y respuestas no incluyen el nombre guardado.
- **Por qué:** Cubre el caso G-302 y la escritura con tildes, sin relajar el control del inciso de cobros ajenos.
- **Consecuencias y trade-offs:** Un prefijo de 35 puede aceptar un apellido más largo; es el corte de la red.
- **Dónde se ve:** `RemitenteMatcher`, pruebas de tildes y 35 caracteres.

### D-11 Giro ajeno o inexistente responde 404
- **Tema:** stack | arquitectura | patrón | diseño | datos | seguridad | rendimiento | pruebas | operación | proceso | otro — elegido: seguridad
- **Contexto:** Un cliente no debe operar giros de otro. Distinguir 403 y 404 revelaría existencia.
- **Alternativas consideradas:** (1) 403 si existe y es ajeno. (2) 404 en ambos casos. (3) 400 genérico.
- **Decisión:** 404 `GIRO_NO_ENCONTRADO` si el giro no existe o no es del cliente autenticado.
- **Por qué:** No filtra giros ajenos y coincide con la decisión ya tomada para este corte.
- **Consecuencias y trade-offs:** El dueño de un id inexistente y un tercero ven el mismo código.
- **Dónde se ve:** `GiroService.giroDelCliente`, prueba de giro ajeno.

### D-12 Paginación page y size
- **Tema:** stack | arquitectura | patrón | diseño | datos | seguridad | rendimiento | pruebas | operación | proceso | otro — elegido: diseño
- **Contexto:** `GET /api/v1/giros` debe paginar, del más reciente al más antiguo. El enunciado deja definir los parámetros. Hay medición con 5.000 giros.
- **Alternativas consideradas:** (1) Cursor por fecha: eficiente, más difícil de explicar en la pantalla. (2) `offset`/`limit`. (3) `page` y `size`, default page=0 size=10.
- **Decisión:** `page` y `size`, default 0 y 10, orden `fechaMensaje DESC`, `giroId DESC`.
- **Por qué:** Encaja con una lista simple y con la medición p95.
- **Consecuencias y trade-offs:** Páginas profundas con offset cuestan más; para 5.000 giros y size 10 es aceptable.
- **Dónde se ve:** `GiroController`, `GiroService.listar`, frontend.

### D-13 Caché en memoria de tasas publicadas
- **Tema:** stack | arquitectura | patrón | diseño | datos | seguridad | rendimiento | pruebas | operación | proceso | otro — elegido: rendimiento
- **Contexto:** La primera medición con 50 concurrentes no bajó de 300 ms porque cada giro de la página consultaba la tasa en base.
- **Alternativas consideradas:** (1) Dejar N consultas de tasa por página. (2) JOIN en SQL. (3) Catálogo de tasas en memoria, cargado al arrancar.
- **Decisión:** `TasaCatalogo` en memoria. Las tasas de la prueba son datos de referencia.
- **Por qué:** El extracto es pequeño y no cambia durante la petición. Tras el cambio, p95 = 79,5 ms con 5.006 giros de CL-01 y 50 concurrentes.
- **Consecuencias y trade-offs:** Si se publicara una tasa nueva habría que recargar el catálogo.
- **Dónde se ve:** `TasaCatalogo`, `scripts/medir-p95.ps1`.

### D-14 Commits partidos por tema al final
- **Tema:** stack | arquitectura | patrón | diseño | datos | seguridad | rendimiento | pruebas | operación | proceso | otro — elegido: proceso
- **Contexto:** El enunciado pide commits pequeños y descriptivos, y sugiere tiempos por parte. La historia de commits se revisa. El candidato quería un commit al cerrar la Parte 1, otro a los ~20 min de la Parte 2 y otro de la Parte 3.
- **Alternativas consideradas:** (1) Un solo commit final con todo el corte. (2) Reescribir fechas para simular el ritmo 30/25/20. (3) Dejar commits reales por tema, hechos al final, y declarar que no se cerró cada parte con su propio commit a tiempo.
- **Decisión:** Se dejaron commits por tema (`persistir/calcular`, `listar`, `abonar`, pantalla, docs). No se reescribieron fechas. Se registra que esos commits se hicieron juntos al final, no al cierre de cada parte.
- **Por qué:** La historia debe poder defenderse. Inventar `GIT_AUTHOR_DATE` no cumpliría la sustentación. Los tiempos del enunciado son sugeridos; lo obligatorio es commits pequeños y horas reales en este archivo.
- **Consecuencias y trade-offs:** La historia no muestra pausas entre partes. A cambio, cada commit sigue siendo revisable y las horas 16:20 / 17:17 / 17:29 coinciden con el trabajo real.
- **Dónde se ve:** `git log` y esta entrada.

(Una entrada por cada decisión: no solo las grandes. Incluye lo que decidiste no hacer.)

## Lo que dejé fuera y por qué

- Autenticación real: el enunciado pide identidad simulada.
- Vencimiento de sesión y polling: prohibidos o causantes del incidente.
- Testcontainers: Docker no está disponible; las pruebas usan PostgreSQL local.
- Más endpoints que los dos pedidos, salvo `GET /api/v1/health` del scaffold.
- Commits al cierre de cada parte con pausas de 20–30 min: el corte se implementó en una pasada y los commits se partieron por tema al final.

## Qué se probó y qué no

Probado:
- `mvn test`: 24 pruebas, BUILD SUCCESS. Incluye G-306 = 2482532, tasa de G-301, plazos, autenticación, paginación, dueño, cuenta, remitente, no filtrar remitente y doble abono concurrente.
- `npx ng test --watch=false`: 4 pruebas de lista, vacío, error y formulario.
- axe-core 4.10.2 sobre http://localhost:4200: 0 violaciones, 35 reglas pasadas, 0 incompletas. `@axe-core/cli` no pudo arrancar ChromeDriver en este entorno; la revisión se ejecutó con axe inyectado en el navegador.
- p95 de `GET /api/v1/giros`: 79,5 ms, promedio 41,4 ms, 1000 peticiones ok, 50 concurrentes, CL-01 con 5006 giros.
- Navegador: lista de CL-01, abono de G-301 con tildes, la lista pasó a ABONADO.

No probado:
- Lectores de pantalla reales ni contraste medido con herramienta aparte de axe.
- Carga con más de 50 concurrentes.
- Publicación de una tasa nueva en caliente.

## Si tuviera más tiempo

Sustituir `X-Cliente-Id` por una sesión de verdad, recargar el catálogo cuando cambien las tasas y medir contraste WCAG con una herramienta dedicada.
