# Scripts de rendimiento

1. Arranque PostgreSQL y el backend.
2. Genere los 5000 giros:

```powershell
cd "D:\Jhojan Peinado\Downloads\Reto_Jhojan_Peinado\solucion"
powershell -File .\scripts\generar-5000-giros.ps1
```

3. Mida p95 de `GET /api/v1/giros` con 50 usuarios simultáneos:

```powershell
powershell -File .\scripts\medir-p95.ps1
```
