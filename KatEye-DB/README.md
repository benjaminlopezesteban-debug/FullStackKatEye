# KatEye-DB

Base de datos MySQL 8.4 del entorno unificado. **Flyway es el dueño del esquema**: las migraciones viven en `KatEye-Back/katEye/src/main/resources/db/migration/` y se aplican al arrancar el backend.

## Levantar solo la base de datos

```bash
docker compose --env-file .env -f KatEye-DB/docker-compose.yml up -d
docker compose --env-file .env -f KatEye-DB/docker-compose.yml ps
```

Detén el stack raíz antes de usar este compose: los `container_name` son fijos y no pueden convivir dos instancias de `kateye-db`.

El compose del módulo no carga el `.env` de la raíz por sí solo; por eso los comandos usan `--env-file .env`. Docker puede advertir que el volumen pertenece al proyecto `tiendakateye`; es esperado y no impide su uso.

## Consultar datos

```bash
# Consola interactiva
docker compose --env-file .env -f KatEye-DB/docker-compose.yml exec db \
  sh -c 'MYSQL_PWD="$MYSQL_PASSWORD" mysql -u"$MYSQL_USER" "$MYSQL_DATABASE"'

# Consulta puntual
docker compose --env-file .env -f KatEye-DB/docker-compose.yml exec -T db \
  sh -c 'MYSQL_PWD="$MYSQL_PASSWORD" mysql -u"$MYSQL_USER" "$MYSQL_DATABASE" \
  -e "SELECT id, nombre, correo FROM usuario ORDER BY id DESC LIMIT 10;"'
```

`MYSQL_PWD` evita exponer la contraseña en la lista de procesos. Las credenciales se toman de las variables del contenedor, no del host.

## Estructura

```text
KatEye-DB/
├── README.md              # este documento
├── docker-compose.yml     # servicio db, volumen y healthcheck
├── config/
│   └── my.cnf             # charset utf8mb4 y zona horaria UTC
└── init/                  # opcional; no crear tablas ni datos que ya cubre Flyway
```

- El volumen `kateye_mysqldata` tiene nombre explícito (`tiendakateye_kateye_mysqldata`) para compartir datos entre el stack raíz y este módulo.
- `docker compose down -v` elimina el volumen y todos los datos. Úsalo solo para reiniciar desde cero.
- El contenedor no publica el puerto 3306 al host. Para una GUI, publica temporalmente `3307:3306` en `docker-compose.yml` o usa un Adminer efímero en la red `kateye-net`.
- `config/my.cnf` se monta en `/etc/mysql/conf.d/kateye.cnf` en modo lectura.
