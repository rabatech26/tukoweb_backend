# Tuko AI backend

Spring Boot API (Java 21) and Flyway migrations. Deploy this folder as its own GitHub repository to Railway. Set the Railway service root directory to `.`; Railway detects this folder's Dockerfile.

## Railway settings

- Healthcheck path: `/api/health`
- Add a Railway PostgreSQL service and set the following variables on the API service. Change `Postgres` in the reference if your Railway database service has another name.

  ```text
  DB_URL=jdbc:postgresql://${{Postgres.PGHOST}}:${{Postgres.PGPORT}}/${{Postgres.PGDATABASE}}
  DB_USER=${{Postgres.PGUSER}}
  DB_PASSWORD=${{Postgres.PGPASSWORD}}
  ADMIN_API_KEY=<private random value>
  CORS_ALLOWED_ORIGINS=https://<your-vercel-domain>,https://*.vercel.app
  PRODUCT_IMAGE_DIR=/data/product-images
  POLICY_VERSION=2026-12
  ```

- Attach a Railway volume mounted at `/data/product-images` so uploaded product images survive deployments.
- To enable waitlist email, set `MAIL_ENABLED=true`, `SMTP_HOST`, `SMTP_PORT`, `SMTP_USERNAME`, `SMTP_PASSWORD`, `MAIL_FROM`, and `WAITLIST_OWNER_EMAIL`.

Keep all credentials in Railway Variables. Never commit real `.env` values. Flyway applies pending migrations on startup. Railway supplies `PORT`; Spring Boot listens on it.

## Local development

```sh
docker compose up -d
mvn spring-boot:run
```

The local API uses PostgreSQL at `localhost:5433` by default.
