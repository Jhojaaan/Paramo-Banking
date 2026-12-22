# Guía de extensión — concepto ARRENDAMIENTO

Para un desarrollador junior. El concepto nuevo exige número de contrato.

## Qué cambia en el negocio

Hoy el abono acepta `REMESA_FAMILIAR`, `SERVICIOS` o `DONACION`. Hay que agregar `ARRENDAMIENTO`. Si el concepto es `ARRENDAMIENTO`, el cuerpo debe traer `numeroContrato` no vacío. El resto de reglas no cambia: dueño, cuenta propia, remitente, un solo abono, pesos y plazo.

## Servidor: archivos a tocar

1. `backend/src/main/resources/schema.sql`  
   Agregar `numero_contrato VARCHAR(40)` nullable en `abono`. En una base ya creada, ejecutar también `ALTER TABLE abono ADD COLUMN IF NOT EXISTS numero_contrato VARCHAR(40);` desde `CargaDatosIniciales` o a mano.

2. `backend/src/main/java/com/bancoparamo/giros/AbonoRequest.java`  
   Agregar el campo `numeroContrato`.

3. `backend/src/main/java/com/bancoparamo/giros/GiroService.java`  
   Incluir `ARRENDAMIENTO` en `CONCEPTOS`. Si el concepto es `ARRENDAMIENTO` y `numeroContrato` está vacío, lanzar `ApiException.validacion(...)`. Guardar el número en el `INSERT` de `insertarAbono`.

4. `backend/src/main/java/com/bancoparamo/giros/Abono.java` y `AbonoResponse.java`  
   Exponer `numeroContrato` solo si el producto lo pide. No agregar remitente.

5. `backend/src/test/java/com/bancoparamo/giros/GirosApiTest.java`  
   Casos nuevos: arrendamiento sin contrato → 400; con contrato → 201.

No hace falta tocar `RemitenteMatcher`, `CalculadoraPesos` ni `DisponibilidadAbono`.

## Cliente: archivos a tocar

1. `frontend/src/app/app.ts`  
   Agregar `ARRENDAMIENTO` a `conceptos`. Señal `numeroContrato`. En `validar()`, si el concepto es `ARRENDAMIENTO`, exigir contrato. Enviarlo en el POST.

2. `frontend/src/app/app.html`  
   Mostrar el campo `numeroContrato` solo cuando el concepto sea `ARRENDAMIENTO`. Label asociado, error en `role="alert"`.

3. `frontend/src/app/app.spec.ts`  
   Probar que sin contrato no se llama al API y que el valor escrito se conserva si el servidor rechaza.

## Pruebas a agregar

- Servidor: `ARRENDAMIENTO` sin contrato; con contrato; contrato en otro concepto se ignora o se rechaza, según se documente en DECISIONES.md.
- Cliente: el campo aparece solo para arrendamiento; validación alineada con el servidor.

Correr `mvn test` en `backend` y `npx ng test --watch=false` en `frontend`.

## Errores frecuentes

- Olvidar el `ALTER` en una base ya inicializada: el `INSERT` falla porque no existe `numero_contrato`.
- Validar el contrato solo en Angular: el servidor debe rechazarlo igual.
- Devolver el remitente en el error de contrato.
- Romper el `UNIQUE (giro_id)` al cambiar el `INSERT`.
- Recargar la lista con un temporizador; este corte no usa polling.
