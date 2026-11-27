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

-- Store searchable text for each uploaded chunk.
CREATE TABLE IF NOT EXISTS rag_document_chunks (

    vector_id TEXT PRIMARY KEY,

    document_id VARCHAR(36) NOT NULL
        REFERENCES rag_documents(document_id)
        ON DELETE CASCADE,

    chunk_text TEXT NOT NULL
);

-- Speed up PostgreSQL full-text search.
CREATE INDEX IF NOT EXISTS idx_rag_chunks_fts
ON rag_document_chunks
USING GIN (
    to_tsvector('english', chunk_text)
);
