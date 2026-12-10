# JPA module: persistent PostgreSQL data

## Problem and change

Student and address records live in PostgreSQL, outside the Java application
container. Replacing a database container without reusing its storage can leave
the application with an empty database.

`compose.yaml` builds the application using `Dockerfile` and mounts the named
volume `postgres-data` at `/var/lib/postgresql/data` in PostgreSQL 16.14. Compose
reuses this volume when containers are removed and created again, preserving
student records, addresses, and Liquibase migration history. It also waits for
PostgreSQL's health check before starting the application.

The database volume belongs on the PostgreSQL container. A `VOLUME` instruction
in the application's Dockerfile would not persist data stored in PostgreSQL.
See the [Docker volume documentation](https://docs.docker.com/engine/storage/volumes/)
and the [PostgreSQL image's storage guidance](https://hub.docker.com/_/postgres).

## Run with Docker Compose

Run these commands from the repository root with Docker and Docker Compose
available:

```bash
docker compose -f jpa/compose.yaml up --build -d
docker compose -f jpa/compose.yaml logs -f jpa
```

After the application starts, its student endpoint is available at
`http://localhost:8080/jpa/student/findAll`.

The database uses the existing local defaults (`totydb`, `toty`, `toty123`).
You can set `DB_USERNAME` and `DB_PASSWORD` before the first startup to override
the credentials for both services. PostgreSQL initializes credentials only when
the volume is empty; changing these variables later does not change credentials
already stored in the database.

## Run with docker run

The final runtime stage of `Dockerfile` defines these environment defaults:

| Variable | Default |
| --- | --- |
| `DB_URL` | `jdbc:postgresql://postgres-container:5432/totydb` |
| `DB_USERNAME` | `toty` |
| `DB_PASSWORD` | `toty123` |

`application.properties` reads these variables through its `${DB_URL:...}`,
`${DB_USERNAME:...}`, and `${DB_PASSWORD:...}` placeholders. The values after
the colons remain fallbacks for running the application outside Docker.

Build the image from the repository root:

```bash
docker build -t jpa-app ./jpa
```

Pass `-e NAME=value` before the image name to override a default at runtime,
without rebuilding the image:

```bash
docker run --rm --name jpa \
  --network jpa-network \
  -p 8080:8080 \
  -e DB_URL=jdbc:postgresql://my-postgres:5432/mydb \
  -e DB_USERNAME=myuser \
  -e DB_PASSWORD=mypassword \
  jpa-app
```

This example assumes an existing Docker network named `jpa-network`, with
PostgreSQL reachable as `my-postgres`, a database named `mydb`, and matching
credentials. Use your database's actual connection details. The default URL
requires PostgreSQL to be reachable as `postgres-container` on the same Docker
network. Any variable omitted from `docker run` keeps its Dockerfile default.
See Docker's [environment variable override documentation](https://docs.docker.com/reference/cli/docker/container/run/#set-environment-variables--e---env---env-file).

## Verify persistence

1. Register a student using `POST /jpa/auth/signup` and confirm it appears in
   `GET /jpa/student/findAll`.
2. Remove both containers, keeping the named volume:

   ```bash
   docker compose -f jpa/compose.yaml down
   ```

3. Create both containers again using the same Compose project:

   ```bash
   docker compose -f jpa/compose.yaml up -d
   ```

4. After the application starts, request `GET /jpa/student/findAll` again. The
   registered student should still appear, and Liquibase should report that
   its existing migrations have already run.

Compose normally names the volume `jpa_postgres-data`. A different project name
(`-p`) selects a different volume; use the same project name to reuse your data.

To deliberately reset this local database, use
`docker compose -f jpa/compose.yaml down --volumes`. This deletes its stored data.
