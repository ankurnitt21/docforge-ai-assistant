# DocForge API Documentation

Base URL: `http://localhost:8080/api`

## Document Management

### Upload Document

**Endpoint:** `POST /api/documents/upload`

**Content-Type:** `multipart/form-data`

**Request:**
```http
POST /api/documents/upload HTTP/1.1
Host: localhost:8080
Content-Type: multipart/form-data; boundary=----WebKitFormBoundary

------WebKitFormBoundary
Content-Disposition: form-data; name="file"; filename="document.pdf"
Content-Type: application/pdf

[binary file content]
------WebKitFormBoundary--
```

**Response (201 Created):**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "fileName": "document.pdf",
  "contentType": "application/pdf",
  "chunkCount": 12,
  "createdAt": "2024-01-15T10:30:00Z"
}
```

**Curl Example:**
```bash
curl -X POST http://localhost:8080/api/documents/upload \
  -F "file=@document.pdf"
```

**PowerShell Example:**
```powershell
Invoke-WebRequest -Uri http://localhost:8080/api/documents/upload `
  -Method Post `
  -Form @{ file = Get-Item ./document.pdf }
```

---

### List Documents

**Endpoint:** `GET /api/documents`

**Response (200 OK):**
```json
[
  {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "fileName": "policy.pdf",
    "contentType": "application/pdf",
    "chunkCount": 12,
    "createdAt": "2024-01-15T10:30:00Z"
  },
  {
    "id": "550e8400-e29b-41d4-a716-446655440001",
    "fileName": "guidelines.txt",
    "contentType": "text/plain",
    "chunkCount": 5,
    "createdAt": "2024-01-15T10:45:00Z"
  }
]
```

**Curl Example:**
```bash
curl http://localhost:8080/api/documents
```

---

## Question Answering

### Ask Question

**Endpoint:** `POST /api/questions/ask`

**Content-Type:** `application/json`

**Request:**
```json
{
  "question": "What are the eligibility criteria?",
  "topK": 5
}
```

**Response (200 OK):**
```json
{
  "question": "What are the eligibility criteria?",
  "answer": "Based on the policy documents, the eligibility criteria include:\n\n- At least 2 years of service\n- All benefits accrued as per policy guidelines\n- No pending disciplinary actions\n- Proper documentation submission",
  "retrievedContext": [
    {
      "documentId": "550e8400-e29b-41d4-a716-446655440000",
      "documentName": "policy.pdf",
      "chunkIndex": 2,
      "chunkText": "Eligibility: Must have 2 years of service, all benefits accrued according to policy guidelines, no pending disciplinary actions.",
      "chunkSummary": "Eligibility: Must have 2 years of service, all benefits...",
      "score": 0.92
    },
    {
      "documentId": "550e8400-e29b-41d4-a716-446655440000",
      "documentName": "policy.pdf",
      "chunkIndex": 5,
      "chunkText": "Documentation Requirements: Submit proof of service, employment letter, and bank details.",
      "chunkSummary": "Documentation Requirements: Submit proof of service, employ...",
      "score": 0.87
    }
  ]
}
```

**Curl Example:**
```bash
curl -X POST http://localhost:8080/api/questions/ask \
  -H "Content-Type: application/json" \
  -d '{
    "question": "What are the eligibility criteria?",
    "topK": 5
  }'
```

**PowerShell Example:**
```powershell
$body = @{
  question = "What are the eligibility criteria?"
  topK = 5
} | ConvertTo-Json

Invoke-WebRequest -Uri http://localhost:8080/api/questions/ask `
  -Method Post `
  -ContentType "application/json" `
  -Body $body
```

---

## Semantic Search

### Search Documents

**Endpoint:** `POST /api/search`

**Content-Type:** `application/json`

**Request:**
```json
{
  "query": "maternity leave benefits",
  "topK": 3
}
```

**Response (200 OK):**
```json
[
  {
    "documentId": "550e8400-e29b-41d4-a716-446655440000",
    "documentName": "policy.pdf",
    "chunkIndex": 3,
    "chunkText": "Maternity Leave: Eligible female employees are entitled to 26 weeks of paid maternity leave...",
    "chunkSummary": "Maternity Leave: Eligible female employees are entitled to 26...",
    "score": 0.95
  },
  {
    "documentId": "550e8400-e29b-41d4-a716-446655440000",
    "documentName": "policy.pdf",
    "chunkIndex": 4,
    "chunkText": "Benefits During Maternity Leave: Full salary continuation, health insurance...",
    "chunkSummary": "Benefits During Maternity Leave: Full salary continuation, heal...",
    "score": 0.89
  }
]
```

**Curl Example:**
```bash
curl -X POST http://localhost:8080/api/search \
  -H "Content-Type: application/json" \
  -d '{
    "query": "maternity leave benefits",
    "topK": 3
  }'
```

---

## Response Fields Explained

### DocumentResponse
- **id** - Unique identifier for the document (UUID)
- **fileName** - Original filename
- **contentType** - MIME type (application/pdf, text/plain, etc.)
- **chunkCount** - Number of text chunks created from document
- **createdAt** - ISO 8601 timestamp of upload

### RetrievedChunkResponse
- **documentId** - Reference to source document
- **documentName** - Filename for display
- **chunkIndex** - Position of chunk in document (0-based)
- **chunkText** - Full chunk content (up to 1200 characters)
- **chunkSummary** - Preview of chunk (first 60 characters)
- **score** - Relevance score (0.0 to 1.0, where 1.0 is perfect match)

### QuestionResponse
- **question** - The question asked
- **answer** - AI-generated answer from LLM
- **retrievedContext** - List of source chunks with relevance scores

---

## Error Responses

### 400 Bad Request
```json
{
  "timestamp": "2024-01-15T10:30:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Invalid request: question cannot be empty"
}
```

### 404 Not Found
```json
{
  "timestamp": "2024-01-15T10:30:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Document not found: invalid-uuid"
}
```

### 500 Internal Server Error
```json
{
  "timestamp": "2024-01-15T10:30:00Z",
  "status": 500,
  "error": "Internal Server Error",
  "message": "Failed to process document: OpenAI API error"
}
```

---

## Rate Limiting

Currently not implemented. Consider adding for production:
- 100 requests per minute per IP
- 10 document uploads per hour per IP

---

## Authentication

Currently not implemented. For production, add:
- JWT Bearer tokens
- API keys
- OAuth2 integration

---

## Testing Endpoints

### Using Postman

1. Create new request
2. Method: POST
3. URL: `http://localhost:8080/api/questions/ask`
4. Headers: 
   - `Content-Type: application/json`
5. Body (raw, JSON):
```json
{
  "question": "Your question here?",
  "topK": 5
}
```
6. Click Send

### Using VS Code REST Client

Create file `.http` with:
```http
### List documents
GET http://localhost:8080/api/documents

### Upload document
POST http://localhost:8080/api/documents/upload
Content-Type: multipart/form-data; boundary=----WebKitFormBoundary

------WebKitFormBoundary
Content-Disposition: form-data; name="file"; filename="test.pdf"
Content-Type: application/pdf

### Ask question
POST http://localhost:8080/api/questions/ask
Content-Type: application/json

{
  "question": "Your question?",
  "topK": 5
}
```

---

## Performance Metrics

**Typical Response Times:**
- Document upload (1 MB PDF): 2-5 seconds
- Semantic search: 50-200 ms
- LLM answer generation: 1-3 seconds
- Total Q&A: 1.5-5 seconds

**Limits:**
- Max file upload: 25 MB
- Max body size: 25 MB
- Top-K max: 50 (recommended: 3-10)
