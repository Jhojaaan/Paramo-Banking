# Banco Páramo — giros

Corte vertical para consultar giros y abonarlos a una cuenta. Servidor Java 21 + Spring WebFlux + R2DBC. Cliente Angular. Base PostgreSQL local.

Docker no está disponible en este equipo. No se usa H2.

## Requisitos

- Java 21 (`JAVA_HOME` de usuario: `C:\Users\Jhojan Peinado\scoop\apps\temurin21-jdk\current`)
- Maven
- Node y npm
- PostgreSQL local en el puerto 5432

Si `java` o `mvn` no se reconocen, cierre y abra la terminal.

## PostgreSQL

Arrancar el servidor local (Scoop):

```powershell
pg_ctl -D "$env:USERPROFILE\scoop\apps\postgresql\current\data" start
```

La base ya creada para esta prueba:

- base: `giros`
- usuario: `giros`
- clave: `giros`
- host: `localhost:5432`

Si hiciera falta recrearla:

```powershell
psql -U postgres -c "CREATE ROLE giros LOGIN PASSWORD 'giros';"
psql -U postgres -c "CREATE DATABASE giros OWNER giros;"
```

Al iniciar, el backend crea el esquema y carga los datos de la sección 4.1.

## Backend

```powershell
cd "D:\Jhojan Peinado\Downloads\Reto_Jhojan_Peinado\solucion\backend"
mvn spring-boot:run
```

Salud: http://localhost:8080/api/v1/health

Identidad simulada: encabezado `X-Cliente-Id` con `CL-01` o `CL-02`.

Reloj de la prueba: `2026-12-22T10:00:00-05:00` en `America/Bogota`. Se cambia en `backend/src/main/resources/application.properties` (`app.clock.fixed-instant`, `app.clock.zone`).

### API

`GET /api/v1/giros?page=0&size=10`

- Solo giros del cliente autenticado, del más reciente al más antiguo.
- Cada ítem trae giro, origen, USD, fechas, estado, si se puede abonar hoy, último día y pesos. No incluye remitente.

`POST /api/v1/giros/{giroId}/abono`

```json
{
  "cuentaDestino": "AH-1001",
  "remitente": "Nombre de quien envió el giro",
  "concepto": "REMESA_FAMILIAR"
}
```

Errores:

```json
{ "codigo": "REMITENTE_NO_COINCIDE", "mensaje": "El nombre escrito no coincide con el del giro." }
```

| HTTP | codigo | Cuándo |
|---|---|---|
| 400 | VALIDACION | Cuerpo o longitudes inválidas |
| 400 | CUENTA_NO_PERMITIDA | La cuenta no es del cliente |
| 400 | REMITENTE_NO_COINCIDE | El nombre no coincide; el registrado no se revela |
| 401 | NO_AUTENTICADO | Falta o no es válido `X-Cliente-Id` |
| 404 | GIRO_NO_ENCONTRADO | El giro no existe o es de otro cliente |
| 409 | GIRO_YA_ABONADO | Ya estaba abonado o ganó otra solicitud simultánea |
| 422 | GIRO_NO_DISPONIBLE | Aún no es fecha valor o vencieron los 60 días |

## Frontend

```powershell
cd "D:\Jhojan Peinado\Downloads\Reto_Jhojan_Peinado\solucion\frontend"
npm start
```

Abra http://localhost:4200. El proxy envía `/api` a `http://localhost:8080`.

## Pruebas

Un solo comando para el servidor (PostgreSQL debe estar encendido):

```powershell
cd "D:\Jhojan Peinado\Downloads\Reto_Jhojan_Peinado\solucion\backend"
mvn test
```

Cliente:

```powershell
cd "D:\Jhojan Peinado\Downloads\Reto_Jhojan_Peinado\solucion\frontend"
npx ng test --watch=false
```

Rendimiento: `scripts/README.md`.
