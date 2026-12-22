# Scaffold local — Banco Páramo (giros)

Este repositorio es solo el esqueleto para la prueba DS-FS-20261222-nspb.
La lógica de negocio **no** está implementada: no hay `GET /api/v1/giros`, ni abono, ni datos semilla, ni reglas de tasas, plazos o remitente.

## Entorno verificado

- Java: Temurin 21.0.13.1 (`JAVA_HOME` de usuario apunta a `C:\Users\Jhojan Peinado\scoop\apps\temurin21-jdk\current`)
- Maven: 3.10.3
- Node: 26.13.1
- npm: 12.2.3
- Angular CLI: 22.3.2

Si `java` o `mvn` no se reconocen, cierra la terminal y abre una nueva. El PATH de usuario ya incluye el JDK y Maven.

## Estructura

- `backend/`: Spring Boot 4.2.1 + WebFlux. Solo expone `GET /api/v1/health`.
- `frontend/`: Angular 22. Solo muestra si el health responde.
- Persistencia: no elegida a propósito. El enunciado deja la base de datos a tu criterio y exige que el acceso a datos no bloquee el event loop.

## Arrancar

Terminal 1, backend:

```powershell
cd "D:\Jhojan Peinado\Downloads\Reto_Jhojan_Peinado\solucion\backend"
mvn spring-boot:run
```

Comprueba: http://localhost:8080/api/v1/health

Terminal 2, frontend:

```powershell
cd "D:\Jhojan Peinado\Downloads\Reto_Jhojan_Peinado\solucion\frontend"
npm start
```

Abre la URL que imprima Angular, normalmente http://localhost:4200. El proxy reenvía `/api` a `http://localhost:8080`.

## Pruebas

Backend:

```powershell
cd "D:\Jhojan Peinado\Downloads\Reto_Jhojan_Peinado\solucion\backend"
mvn test
```

Frontend:

```powershell
cd "D:\Jhojan Peinado\Downloads\Reto_Jhojan_Peinado\solucion\frontend"
npx ng test --watch=false
```

Cuando implementes la prueba, deja en este README **un solo comando** que ejecute las pruebas de la entrega, como pide el enunciado.

## Qué falta a propósito

- Parte 1: entidades, endpoints, reglas, datos de la sección 4.1 y pruebas de negocio.
- Parte 2: pantalla de giros, formulario, validación y accesibilidad de esa pantalla.
- Parte 3: `INCIDENTE.md`, `RIESGOS.md` y `GUIA-EXTENSION.md` con contenido real.
- `DECISIONES.md` con tus decisiones.
- Script de 5.000 giros y medición de p95, después de definir esquema, paginación e identidad simulada.
