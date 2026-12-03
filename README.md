# Tienda KatEye

Tienda online de cosméticos con frontend React, backend Spring Boot, base de datos MySQL y ejecución con Docker Compose.

## Estructura

| Carpeta | Contenido |
|---|---|
| `KatEye-Front/` | Aplicación React + Vite, servida con Nginx |
| `KatEye-Back/` | API Spring Boot + Flyway |
| `KatEye-DB/` | Configuración de MySQL |
| `docs/` | Manual de usuario |
| `KatEye-Back/docs/evaluacion/` | Anexos de la Evaluación Parcial 3 |

## Requisitos

- Docker Engine 24+ y Docker Compose v2.
- Node.js 20.19+ o 22.12+ para las pruebas del frontend.
- Java 21 y Maven 3.8+ para las pruebas del backend.

## Configuración

Crear el archivo de entorno a partir de la plantilla:

```bash
cp .env.example .env
```

Editar `.env` y definir como mínimo `SPRING_DATASOURCE_PASSWORD`, `MYSQL_ROOT_PASSWORD` y `JWT_SECRET`. El archivo `.env` no se versiona.

## Levantar la aplicación

```bash
make up
make ps
```

Servicios disponibles:

- Tienda: <http://localhost>
- API: <http://localhost/api/v1>
- Salud del backend: <http://localhost:8080/actuator/health>
- Swagger UI: <http://localhost:8080/swagger-ui/index.html>

Para revisar logs y detener el entorno:

```bash
make logs
make down
```

Si el puerto 80 está ocupado, definir `FRONTEND_PORT` en `.env`.

## Pruebas

Instalar dependencias del frontend:

```bash
make install
```

Ejecutar las suites de frontend y backend:

```bash
make test
```

También se pueden ejecutar por separado:

```bash
make test-front
make test-back
```

Para generar cobertura del frontend:

```bash
cd KatEye-Front && npm run test:coverage
```

## Documentación

- Manual de usuario: [`docs/manual-usuario.md`](docs/manual-usuario.md)
- Anexos de evaluación: [`KatEye-Back/docs/evaluacion/`](KatEye-Back/docs/evaluacion/)
