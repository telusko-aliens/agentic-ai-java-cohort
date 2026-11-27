-- Runs once when the pgvector container is created (mounted by docker-compose.yml).
-- The app's schema.sql creates the tables at startup.
CREATE EXTENSION IF NOT EXISTS vector;
