# 📄 DocForge AI Assistant

**Intelligent Document Q&A System** — Upload PDFs, ask natural questions, and get AI-powered answers with source citations using semantic search and Retrieval-Augmented Generation (RAG).

![Java](https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.3-green?logo=spring)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-17-336791?logo=postgresql)
![OpenAI](https://img.shields.io/badge/OpenAI-API-412991)
![LangChain4j](https://img.shields.io/badge/LangChain4j-1.12.2-orange)

---

## 🎯 Overview

DocForge AI Assistant is a full-stack **Retrieval-Augmented Generation (RAG)** system that demonstrates modern AI integration, vector similarity search, and intelligent information retrieval. The system enables users to upload documents and ask natural language questions, receiving contextually relevant answers with proper source attribution.

**Perfect for**: Portfolio projects, production RAG systems, enterprise document processing, interview demonstrations.

---

## ✨ Key Features

### 📤 Smart Document Upload
- Support for **PDF and text files**
- **Automatic duplicate detection** using SHA-256 checksums
- Multi-file batch processing support
- Real-time document list updates

### 🧩 Intelligent Text Processing
- **Context-aware chunking** (1200 chars with 200-char overlap)
- **Whitespace-awareness** to avoid splitting mid-sentence
- Automatic paragraph boundary detection
- Efficient batch embedding

### 🔍 Semantic Search
- **OpenAI embeddings** (text-embedding-3-small, 1536 dimensions)
- **Cosine similarity** for relevance ranking
- **Configurable retrieval** (top-K selection)
- Relevance score display (percentage-based)

### 🤖 AI-Powered Q&A
- **GPT-4o-mini** for context-aware answers
- Temperature-tuned for consistency (0.2)
- **Multi-source context** retrieval and synthesis
- Meaningful source attribution with chunk previews

### 🎨 Modern Web Interface
- **Responsive three-panel design**
- Drag-and-drop file upload
- Real-time chat-style interface
- Markdown rendering for formatted responses
- Mobile-friendly layout

### ⚙️ Production-Ready API
- Clean **RESTful endpoints**
- Comprehensive error handling
- Request validation
- Structured response DTOs
- CORS-enabled for frontend access

---

## � User Interface

The application provides an intuitive three-panel interface:

1. **Document Panel** (Left) - Upload and manage documents
   - Drag-and-drop file upload support
   - List of processed documents with chunk counts
   - File type validation (PDF, TXT, MD)

2. **Chat Panel** (Center) - Interactive Q&A interface
   - Real-time question input with markdown rendering
   - Chat-style conversation history
   - Formatted responses with proper typography
   - Error messages with helpful feedback

3. **Results Panel** (Right) - Source attribution and context
   - Retrieved document chunks with relevance scores
   - Chunk previews showing document excerpts
   - Percentage-based similarity matching
   - Direct document source references

**Access at:** http://localhost:8080

---
## 📚 Documentation

For detailed information, see:

| Document | Purpose |
|----------|---------|
| [ARCHITECTURE.md](docs/ARCHITECTURE.md) | System design, workflows, and component overview |
| [SETUP.md](docs/SETUP.md) | Installation and configuration guide |
| [API.md](docs/API.md) | REST API endpoint documentation |
| [CONTRIBUTING.md](CONTRIBUTING.md) | Guidelines for contributing to the project |

---
## �🏗️ Architecture

The system follows a classic three-tier architecture:

- **Presentation Layer**: HTML5 + CSS3 Grid + Vanilla JavaScript frontend
- **Business Logic Layer**: Spring Boot services with RAG pipeline
- **Data Layer**: PostgreSQL database with vector embeddings

**Key Components:**
1. **Document Ingestion Pipeline** - Extract → Chunk → Embed → Store
2. **Semantic Search Engine** - Query embedding → Cosine similarity → Ranking
3. **RAG Pipeline** - Context retrieval → Prompt building → LLM generation
4. **REST Controllers** - HTTP API endpoints
5. **Web UI** - Responsive three-panel interface

---

## 🛠️ Tech Stack

| Component | Technology | Why Chosen |
|-----------|-----------|-----------|
| **Language** | Java 17 | Type-safe, modern, long-term support |
| **Framework** | Spring Boot 3.4.3 | REST APIs, configuration, DI |
| **Database** | PostgreSQL 17 | Reliable, vector extension support |
| **ORM** | Spring Data JPA | Object-relational mapping |
| **Vector Search** | LangChain4j 1.12.2 | AI model abstraction layer |
| **Embeddings** | text-embedding-3-small | 1536-dim, fast, accurate |
| **Chat Model** | GPT-4o-mini | Cost-effective, high quality |
| **PDF Processing** | Apache PDFBox 3.0.3 | Reliable text extraction |
| **Migrations** | Flyway | Schema versioning |
| **Build** | Apache Maven 3.9.6 | Dependency management |
| **Frontend** | HTML5, CSS3, JS | No build step, transparent |

---

## 📊 How It Works

### 1️⃣ Document Upload Pipeline
`
Upload File → Validate → Extract Text → Create Chunks → 
Generate Embeddings → Dedup Check (SHA-256) → Store in DB
`

**Implementation Details:**
- PDFBox extracts text from PDFs while preserving structure
- Smart chunking creates 1200-character chunks with 200-character overlap
- Embedding generation via LangChain4j OpenAI integration (1536 dimensions)
- SHA-256 checksums prevent re-processing identical documents
- EntityManager.flush() ensures transactional integrity

### 2️⃣ Question Answering Flow
`
Question → Embed → Semantic Search → Retrieve Top-K → 
Build RAG Prompt → LLM Generation → Answer + Sources
`

**What Happens:**
1. User question is embedded using same model as documents
2. Cosine similarity search finds most relevant chunks
3. Top-5 chunks retrieved with relevance scores
4. RAG prompt constructed: system instructions + document context + question
5. GPT-4o-mini generates answer based on context
6. Response includes answer + chunk previews + relevance percentages

### 3️⃣ Semantic Search Algorithm
`
Query Vector → Cosine Similarity → Sort by Score → Return Top-K Results
`

**Mathematical Formula:**
`
similarity(A, B) = (A·B) / (||A|| × ||B||)
Result range: 0.0 (no similarity) to 1.0 (identical vectors)
`

---

## 🚀 Getting Started

### Prerequisites
- Java 17+ (OpenJDK Microsoft or similar)
- PostgreSQL 17 running
- Maven 3.9.6+
- OpenAI API Key (get from https://platform.openai.com)

### Quick Start (5 minutes)

#### 1. Database Setup
`sql
-- Create database as postgres user
CREATE DATABASE docforge;
CREATE USER docforge WITH PASSWORD 'docforge';
ALTER ROLE docforge WITH SUPERUSER CREATEDB CREATEROLE;
`

#### 2. Configure Application
Create .env file in project root:
`nv
OPENAI_API_KEY=sk-proj-your-actual-key-here
`

Edit src/main/resources/application.yml:
`yaml
assistant:
  ai:
    openai:
      api-key: {OPENAI_API_KEY}
      chat-model: gpt-4o-mini
      embedding-model: text-embedding-3-small

spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/docforge
    username: docforge
    password: docforge
`

#### 3. Build & Run
`ash
# Build (skips tests for speed)
mvn clean package -DskipTests

# Run
java -jar target/docforge-ai-assistant-0.0.1-SNAPSHOT.jar

# Access at http://localhost:8080
`

### Docker Setup (Alternative)
`ash
docker-compose up --build
`

Application will be available at http://localhost:8080

---

## 📡 REST API Endpoints

### Document Management

**Upload Document**
`
POST /api/documents/upload
Content-Type: multipart/form-data

Response: 201 Created
{
  "id": "uuid",
  "fileName": "policy.pdf",
  "chunkCount": 12,
  "createdAt": "2024-01-15T10:30:00Z"
}
`

**List Documents**
`
GET /api/documents

Response: 200 OK
[
  { "id": "uuid", "fileName": "policy.pdf", "chunkCount": 12 },
  ...
]
`

### Question Answering

**Ask Question**
`
POST /api/questions/ask
Content-Type: application/json

Request:
{
  "question": "What are the eligibility criteria?",
  "topK": 5
}

Response: 200 OK
{
  "question": "What are the eligibility criteria?",
  "answer": "Based on the policy documents, the eligibility criteria include...",
  "retrievedContext": [
    {
      "documentName": "policy.pdf",
      "chunkSummary": "Eligibility: Must have 2+ years of service...",
      "score": 0.87,
      "chunkIndex": 2
    },
    ...
  ]
}
`

### Semantic Search

**Search Documents**
`
POST /api/search
Content-Type: application/json

Request:
{
  "query": "maternity leave benefits",
  "topK": 5
}

Response: 200 OK
[
  {
    "documentName": "policy.pdf",
    "chunkText": "Maternity leave is provided for...",
    "score": 0.92
  },
  ...
]
`

---

## 📁 Project Structure

```
docforge-ai-assistant/
│
├── 📂 src/main/java/com/docforge/assistant/
│   ├── 📂 config/                    # Spring beans & configuration
│   │   ├── AiConfiguration.java
│   │   ├── AiProperties.java
│   │   └── WebConfiguration.java
│   │
│   ├── 📂 controller/                # REST endpoints
│   │   ├── DocumentController.java
│   │   ├── QuestionController.java
│   │   └── SearchController.java
│   │
│   ├── 📂 service/                   # Business logic
│   │   ├── DocumentIngestionService.java
│   │   ├── TextExtractionService.java
│   │   ├── TextChunkingService.java
│   │   ├── EmbeddingService.java
│   │   ├── SemanticSearchService.java
│   │   ├── QuestionAnsweringService.java
│   │   └── 📂 impl/                  # Service implementations
│   │       ├── DocumentIngestionServiceImpl.java
│   │       ├── TextExtractionServiceImpl.java
│   │       ├── TextChunkingServiceImpl.java
│   │       ├── EmbeddingServiceImpl.java
│   │       ├── SemanticSearchServiceImpl.java
│   │       └── QuestionAnsweringServiceImpl.java
│   │
│   ├── 📂 repository/                # Data access layer
│   │   ├── DocumentRepository.java
│   │   ├── DocumentChunkVectorRepository.java
│   │   └── ChunkEmbeddingPayload.java
│   │
│   ├── 📂 entity/                    # JPA entities
│   │   ├── DocumentEntity.java
│   │   └── SourceType.java
│   │
│   ├── 📂 dto/                       # Data transfer objects
│   │   ├── DocumentResponse.java
│   │   ├── QuestionRequest.java
│   │   ├── QuestionResponse.java
│   │   ├── RetrievedChunkResponse.java
│   │   ├── SearchRequest.java
│   │   └── SearchResponse.java
│   │
│   ├── 📂 exception/                 # Error handling
│   │   ├── ApiExceptionHandler.java
│   │   └── DocumentProcessingException.java
│   │
│   └── DocforgeAiAssistantApplication.java
│
├── 📂 src/main/resources/
│   ├── application.yml
│   ├── 📂 db/migration/
│   │   └── V1__init_pgvector.sql
│   └── 📂 static/                    # Web UI
│       ├── index.html
│       ├── 📂 css/
│       │   └── style.css
│       └── 📂 js/
│           └── app.js
│
├── 📂 docs/                          # Documentation
│   ├── ARCHITECTURE.md               # System design & workflows
│   ├── SETUP.md                      # Installation & configuration
│   └── API.md                        # REST API documentation
│
├── 📂 sample-data/                   # Sample documents for testing
│   └── README.md
│
├── 📂 scripts/                       # Utility scripts
│   ├── build.sh                      # Unix/macOS build
│   ├── build.bat                     # Windows build
│   ├── run.sh                        # Unix/macOS run
│   └── run.bat                       # Windows run
│
├── pom.xml                           # Maven dependencies
├── Dockerfile                        # Container image definition
├── docker-compose.yml                # Multi-container setup
├── .env.example                      # Environment template
├── .gitignore                        # Git ignore rules
├── CONTRIBUTING.md                   # Contribution guidelines
└── README.md                         # This file
```

---

## 🔑 Configuration Guide

Key settings in pplication.yml:

`yaml
assistant:
  ai:
    openai:
      api-key:                   # ⚠️ Keep secret!
      chat-model: gpt-4o-mini                     # LLM for answers
      embedding-model: text-embedding-3-small    # Embedding model
      temperature: 0.2                            # Consistency over creativity

  chunking:
    size: 1200                    # Characters per chunk
    overlap: 200                  # Character overlap between chunks
    top-k: 5                      # Default top-K for retrieval

spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/docforge
    username: docforge
    password: docforge
  
  jpa:
    show-sql: false
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQL17Dialect

  flyway:
    baseline-on-migrate: true
`

---

## 🔐 Security Notes

⚠️ **Important Security Considerations:**

1. **API Keys** - Never commit API keys to version control
   - Use environment variables (.env)
   - .env is git-ignored
   
2. **Production Deployment**
   - Use secrets management (HashiCorp Vault, AWS Secrets Manager)
   - Implement authentication (JWT, OAuth2)
   - Add rate limiting for API endpoints
   - Use HTTPS only

3. **File Uploads**
   - Validate file types and sizes
   - Scan files for malware (optional)
   - Limit upload to authenticated users

4. **Database**
   - Use strong passwords (not "docforge")
   - Restrict PostgreSQL access to application network
   - Enable SSL for database connections

---

## 🧪 Testing Endpoints

### Using curl

`ash
# Upload document
curl -X POST http://localhost:8080/api/documents/upload \
  -F "file=@document.pdf"

# Ask question
curl -X POST http://localhost:8080/api/questions/ask \
  -H "Content-Type: application/json" \
  -d '{"question":"What are the key points?","topK":5}'

# Search
curl -X POST http://localhost:8080/api/search \
  -H "Content-Type: application/json" \
  -d '{"query":"important information","topK":3}'
`

### Using PowerShell

`powershell
# Upload
Invoke-WebRequest -Uri http://localhost:8080/api/documents/upload 
  -Method Post -Form @{ file = Get-Item ./document.pdf }

# Ask question
 = @{ question = "What's the answer?"; topK = 5 } | ConvertTo-Json
Invoke-WebRequest -Uri http://localhost:8080/api/questions/ask 
  -Method Post -Headers @{ "Content-Type" = "application/json" } 
  -Body 
`

---

## 📈 Performance Insights

**Current Implementation:**
- Embedding generation: ~200ms per document (via OpenAI)
- Vector similarity search: ~50-100ms for 1000+ chunks
- LLM response generation: ~2-5 seconds (GPT-4o-mini)
- Chunk size: 1200 characters (optimized for context window)
- Top-K default: 5 chunks (balance between speed and relevance)

**Optimization Opportunities:**
- Cache frequent embeddings for common queries
- Implement query-to-embedding caching
- Use connection pooling for database
- Add API response caching with Redis
- Batch process multiple documents

---

## 🐳 Docker Deployment

**Using Docker Compose (Recommended):**
`ash
docker-compose up -d
docker-compose logs -f app
docker-compose down
`

**Build Custom Image:**
`ash
docker build -t docforge:latest .
docker run -p 8080:8080 \
  -e OPENAI_API_KEY=sk-proj-xxx \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/docforge \
  docforge:latest
`

---

## 🤝 Key Design Decisions

1. **PostgreSQL + Plain JDBC** instead of specialized vector databases
   - Single database for metadata and vectors simplifies operations
   - Reduces infrastructure complexity
   - Excellent for small to medium deployments

2. **Cosine Similarity** for vector search  
   - Industry-standard metric for embeddings
   - Works well with OpenAI embeddings
   - Simple to implement and understand

3. **Spring Boot** as framework
   - Rapid development and deployment
   - Mature ecosystem
   - Excellent production track record

4. **LangChain4j** for LLM integration
   - Abstraction layer for model providers
   - Easy to swap providers (OpenAI → Anthropic, etc.)
   - Built-in support for RAG patterns

5. **Vanilla JavaScript** for frontend
   - No build step required
   - Educational transparency
   - Low dependencies

---

## 💡 Ideas for Extensions

- **Authentication**: Add Spring Security + JWT tokens
- **File Type Support**: Add DOCX, XLSX, PPTX via extractors
- **Conversation History**: Track and learn from conversation context
- **Document Metadata**: Tags, categories, custom indexing
- **Streaming Responses**: Server-sent events for long-form answers
- **Admin Dashboard**: Document management, analytics, usage stats
- **Multiple LLMs**: Switch between GPT-4, Claude, Llama, etc.
- **Reranking**: Add cross-encoder for result re-ranking
- **Fallback Search**: Add PostgreSQL full-text search fallback
- **Cost Optimization**: Implement caching and batch processing

---

## 🎓 What This Project Demonstrates

✅ Full-stack development (Java backend + JavaScript frontend)
✅ REST API design and implementation  
✅ Database design with vector extensions
✅ AI/ML integration (embeddings + LLM)
✅ Vector similarity search implementation
✅ Professional error handling and logging
✅ Docker containerization
✅ Production-ready code structure
✅ Configuration management
✅ Transaction handling and data integrity

**Perfect for:** Technical interviews, job applications, building production RAG systems, learning modern AI integration patterns.

---

## 📄 License

MIT License - Feel free to use this project for personal or commercial purposes.

---

## 🙏 Questions?

This is a portfolio/educational project. Feel free to:
- Fork and experiment
- Adapt for your use case
- Submit improvements
- Use as learning material

---

**Built with ❤️ using Spring Boot, PostgreSQL, and OpenAI API**
