# PBL1 · S5.2 · La tienda del campus con DAO

Repo base del taller **"Tienda con repositorio base"** (semana 5, sesión 2) de *Arquitectura e
Ingeniería de Software para Sistemas Transaccionales (PBL)*, Universidad Icesi. La guía del
taller está en DocuPBL, en la pestaña **Taller** de la sesión.

## Qué trae

- `sql/tienda.sql`: el esquema y los datos de la tienda del campus (`cliente`, `producto` y
  `pedido`).
- `TiendaApp.java`: el programa de consola que vas a separar en capas. Todo vive en `main`:
  el menú, las reglas de la venta y el SQL. **No lo modifiques**: se queda para comparar.
- `dao/DataAccessException.java`: la misma excepción de la S3.2, ahora en el paquete `dao`.

Lo demás lo escribes tú siguiendo el paso a paso: las entidades (`modelo/`), los contratos y
sus implementaciones (`dao/`, `dao/jdbc/` y `dao/memoria/`), el servicio (`servicio/`), `Main`
y las pruebas.

## Lo que necesitas

- Java 21 y Maven.
- PostgreSQL 17, con Docker o instalado.

## Preparar la base

Con Docker:

```bash
docker run --name pbl-tienda -e POSTGRES_USER=pbl -e POSTGRES_PASSWORD=pbl -e POSTGRES_DB=tienda -p 5432:5432 -d postgres:17
docker exec pbl-tienda createdb -U pbl tienda_test
docker exec -i pbl-tienda psql -U pbl -d tienda < sql/tienda.sql
docker exec -i pbl-tienda psql -U pbl -d tienda_test < sql/tienda.sql
```

Si ya tienes el contenedor `pbl-tienda` de la S3.2, basta con iniciarlo
(`docker start pbl-tienda`) y volver a cargar `sql/tienda.sql` en las dos bases.

Con PostgreSQL instalado:

```bash
psql -U postgres -c "CREATE USER pbl WITH PASSWORD 'pbl'"
psql -U postgres -c "CREATE DATABASE tienda OWNER pbl"
psql -U postgres -c "CREATE DATABASE tienda_test OWNER pbl"
psql -U pbl -h localhost -d tienda -f sql/tienda.sql
psql -U pbl -h localhost -d tienda_test -f sql/tienda.sql
```

## Correr

```bash
mvn -q compile exec:java -Dexec.mainClass=co.edu.icesi.pbl.tienda.TiendaApp
```

En PowerShell, pon el parámetro entre comillas:
`mvn -q compile exec:java "-Dexec.mainClass=co.edu.icesi.pbl.tienda.TiendaApp"`.
