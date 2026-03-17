# DocForge AI Assistant - Architecture

## System Overview

DocForge is a Retrieval-Augmented Generation (RAG) system that combines document processing, semantic search, and AI-powered Q&A.

## Architecture Diagram

```
┌─────────────────────────────────────────────────┐
│              Web UI Layer                        │
│  HTML5 + CSS3 Grid + Vanilla JavaScript          │
│ (index.html, style.css, app.js)                 │
└──────────────────┬──────────────────────────────┘
                   │ HTTP/REST
┌──────────────────▼──────────────────────────────┐
│         REST API Layer (Spring Boot)             │
│                                                  │
│  • DocumentController                           │
│  • QuestionController                           │
│  • SearchController                             │
└──────────────────┬──────────────────────────────┘
                   │
┌──────────────────▼──────────────────────────────┐
│      Business Logic Layer (Services)             │
│                                                  │
│  • DocumentIngestionService                    │
│  • TextExtractionService                       │
│  • TextChunkingService                         │
│  • EmbeddingService (OpenAI)                   │
│  • SemanticSearchService                       │
│  • QuestionAnsweringService                    │
└──────────────────┬──────────────────────────────┘
                   │
┌──────────────────▼──────────────────────────────┐
│     Data Access Layer (Repositories)             │
│                                                  │
│  • DocumentRepository (JPA)                    │
│  • DocumentChunkVectorRepository (JDBC)        │
└──────────────────┬──────────────────────────────┘
                   │
        ┌──────────┴──────────┐
        │                     │
   ┌────▼──────┐     ┌────────▼──────┐
   │PostgreSQL │     │ OpenAI API    │
   │Database   │     │               │
   │           │     │ • Embeddings  │
   │ documents │     │ • Chat Model  │
   │ chunks    │     └───────────────┘
   └───────────┘
```

## Key Workflows

### 1. Document Upload Pipeline
```
User Upload
    ↓
DocumentController.uploadDocument()
    ↓
DocumentIngestionService.ingestDocument()
    ├─ Validate file type
    ├─ Calculate SHA-256 checksum
    ├─ Check for duplicates
    ├─ TextExtractionService.extractText()
    ├─ TextChunkingService.chunkText()
    ├─ EmbeddingService.embedChunks()
    └─ DocumentChunkVectorRepository.saveChunks()
    ↓
Return document metadata with chunk count
```

### 2. Question Answering Pipeline
```
User Question
    ↓
QuestionController.askQuestion()
    ↓
QuestionAnsweringService.answer()
    ├─ EmbeddingService.embedQuery()
    ├─ SemanticSearchService.search()
    │   └─ DocumentChunkVectorRepository.semanticSearch()
    │       ├─ Parse chunk embeddings
    │       ├─ Calculate cosine similarity
    │       └─ Return top-K results
    ├─ Build RAG prompt with retrieved context
    ├─ ChatModel.generate() (GPT-4o-mini)
    └─ Return answer + sources
    ↓
Display to user with markdown rendering
```

### 3. Semantic Search Algorithm
```
Query Text
    ↓
Embed query using text-embedding-3-small
    ↓
For each stored chunk:
  A · B = dot product of vectors
  ||A|| = magnitude of query vector
  ||B|| = magnitude of chunk vector
    ↓
similarity = (A · B) / (||A|| × ||B||)
    ↓
Sort by similarity (descending)
    ↓
Return top-K chunks with relevance scores
```

## Technology Stack

| Component | Technology | Version |
|-----------|-----------|---------|
| Language | Java | 17 |
| Framework | Spring Boot | 3.4.3 |
| Database | PostgreSQL | 17 |
| ORM | Spring Data JPA | - |
| Vector Search | LangChain4j | 1.12.2 |
| Embeddings | OpenAI (text-embedding-3-small) | - |
| Chat Model | OpenAI (GPT-4o-mini) | - |
| PDF Processing | Apache PDFBox | 3.0.3 |
| Build Tool | Maven | 3.9.6 |
| Migrations | Flyway | - |

## Package Structure

```
com.docforge.assistant/
├── config/              # Configuration & beans
│   ├── AiConfiguration.java
│   ├── AiProperties.java
│   └── WebConfiguration.java
├── controller/          # REST endpoints
│   ├── DocumentController.java
│   ├── QuestionController.java
│   └── SearchController.java
├── service/             # Business logic
│   ├── DocumentIngestionService.java
│   ├── TextExtractionService.java
│   ├── TextChunkingService.java
│   ├── EmbeddingService.java
│   ├── SemanticSearchService.java
│   ├── QuestionAnsweringService.java
│   └── impl/           # Implementations
├── repository/          # Data access
│   ├── DocumentRepository.java
│   ├── DocumentChunkVectorRepository.java
│   └── ChunkEmbeddingPayload.java
├── entity/              # JPA entities
│   ├── DocumentEntity.java
│   └── SourceType.java
├── dto/                 # Data transfer objects
│   ├── DocumentResponse.java
│   ├── QuestionRequest.java
│   ├── QuestionResponse.java
│   ├── RetrievedChunkResponse.java
│   ├── SearchRequest.java
│   └── SearchResponse.java
└── exception/           # Error handling
    ├── ApiExceptionHandler.java
    └── DocumentProcessingException.java
```

## Database Schema

### documents table
- `id` (UUID, PK)
- `file_name` (VARCHAR)
- `content_type` (VARCHAR)
- `checksum` (VARCHAR, UNIQUE) - SHA-256 for deduplication
- `source_type` (VARCHAR) - PDF, TEXT, etc.
- `chunk_count` (INTEGER)
- `created_at` (TIMESTAMP)

### document_chunks table
- `id` (UUID, PK)
- `document_id` (UUID, FK)
- `chunk_index` (INTEGER)
- `chunk_text` (TEXT)
- `embedding` (TEXT) - CSV-formatted vector
- `created_at` (TIMESTAMP)
- UNIQUE(document_id, chunk_index)

## API Endpoints

### Document Management
- `POST /api/documents/upload` - Upload document
- `GET /api/documents` - List all documents

### Question Answering
- `POST /api/questions/ask` - Ask question with context

### Search
- `POST /api/search` - Semantic search

## Configuration

Key settings in `application.yml`:
- `assistant.ai.openai.api-key` - OpenAI API key
- `assistant.ai.openai.chat-model` - LLM model (gpt-4o-mini)
- `assistant.ai.openai.embedding-model` - Embedding model (text-embedding-3-small)
- `assistant.ingestion.chunk-size` - Chunk size (1200 chars)
- `assistant.ingestion.chunk-overlap` - Overlap between chunks (200 chars)
- `assistant.ingestion.default-top-k` - Default top-K results (5)

## Design Patterns

1. **Service Layer Pattern** - Business logic separated from controllers
2. **Repository Pattern** - Data access abstraction
3. **Dependency Injection** - Spring IoC for loose coupling
4. **Factory Pattern** - Service implementations via Spring beans
5. **Strategy Pattern** - Different extraction strategies for file types
6. **Observer Pattern** - Entity lifecycle management via Spring Data JPA

## Security Considerations

- API keys stored in environment variables
- `.env` file git-ignored
- File type validation for uploads
- Transaction management for data integrity
- Input validation in all controllers
- Global exception handler for error responses

## Performance Optimizations

- Chunk size: 1200 characters (optimized for context)
- Embedding caching via LangChain4j
- Connection pooling for database
- Top-K default: 5 (balance between speed and relevance)
- Batch processing for multiple documents

## Future Enhancements

- Query result caching with Redis
- Embedding model options (support multiple providers)
- Document metadata indexing
- Conversation history tracking
- Admin dashboard for analytics
- API rate limiting
- Authentication & authorization
