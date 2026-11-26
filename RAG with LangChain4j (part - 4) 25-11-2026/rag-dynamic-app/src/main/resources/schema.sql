CREATE EXTENSION IF NOT EXISTS vector;
CREATE TABLE IF NOT EXISTS rag_documents (
  document_id VARCHAR(36) PRIMARY KEY,
  filename TEXT NOT NULL,
  checksum CHAR(64) NOT NULL UNIQUE,
  status VARCHAR(16) NOT NULL DEFAULT 'PROCESSING',
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE TABLE IF NOT EXISTS rag_document_vectors (
  document_id VARCHAR(36) NOT NULL REFERENCES rag_documents(document_id),
  vector_id TEXT NOT NULL PRIMARY KEY
);
