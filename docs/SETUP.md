# DocForge AI Assistant - Setup Guide

## Prerequisites

- **Java 17+** (OpenJDK Microsoft or similar)
- **PostgreSQL 17**
- **Maven 3.9.6+**
- **OpenAI API Key** (get from https://platform.openai.com)

## Local Development Setup

### 1. Database Setup

```sql
-- Connect as postgres user
psql -U postgres

-- Create database
CREATE DATABASE docforge;

-- Create user
CREATE USER docforge WITH PASSWORD 'docforge';

-- Grant privileges
ALTER ROLE docforge WITH SUPERUSER CREATEDB CREATEROLE;

-- Connect to database
\c docforge

-- Exit
\q
```

### 2. Environment Configuration

Copy `.env.example` to `.env`:
```bash
cp .env.example .env
```

Edit `.env` with your values:
```env
OPENAI_API_KEY=sk-proj-your-actual-api-key
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/docforge
SPRING_DATASOURCE_USERNAME=docforge
SPRING_DATASOURCE_PASSWORD=docforge
```

### 3. Build Project

```bash
# Clean and build
mvn clean package -DskipTests

# Build with tests
mvn clean package
```

### 4. Run Application

#### Option A: Direct Java Command
```bash
java -jar target/docforge-ai-assistant-0.0.1-SNAPSHOT.jar
```

#### Option B: Maven
```bash
mvn spring-boot:run
```

#### Option C: IDE
Open project in IntelliJ IDEA or Eclipse and run `DocforgeAiAssistantApplication.java`

### 5. Access Application

- **Web UI**: http://localhost:8080
- **API Docs**: http://localhost:8080/api/

## Docker Setup (Alternative)

### Using Docker Compose

1. Ensure `.env` file exists with API key configured

2. Build and start:
```bash
docker-compose up --build
```

3. Access at http://localhost:8080

4. Stop:
```bash
docker-compose down
```

### Using Individual Docker Commands

```bash
# Build image
docker build -t docforge:latest .

# Run with environment variables
docker run -p 8080:8080 \
  -e OPENAI_API_KEY=sk-proj-xxx \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5432/docforge \
  docforge:latest
```

## Troubleshooting

### PostgreSQL Connection Fails
```
Error: connect to server at "localhost" (127.0.0.1), port 5432 failed
```
**Solution**: Ensure PostgreSQL is running:
```bash
# Windows
net start PostgreSQL-x64-17

# macOS
brew services start postgresql

# Linux
sudo systemctl start postgresql
```

### OpenAI API Key Not Working
```
Error: 401 Unauthorized
```
**Solution**: 
- Verify API key in `.env` file
- Check that API key is valid at https://platform.openai.com/api-keys
- Ensure no extra spaces in key

### Port 8080 Already in Use
```
Error: Address already in use
```
**Solution**:
```bash
# Kill process on port 8080
lsof -ti:8080 | xargs kill -9  # macOS/Linux
netstat -ano | findstr :8080   # Windows
```

### Database Migration Failed
```
Error: Flyway migration failed
```
**Solution**: 
```bash
# Drop and recreate database
psql -U postgres
DROP DATABASE docforge;
CREATE DATABASE docforge;
\q

# Rebuild project
mvn clean package -DskipTests
```

## First Test

1. Open http://localhost:8080 in browser
2. Create a test PDF or text file
3. Upload the file
4. Ask a question about the document
5. Verify you get an answer with sources

## Project Structure

```
docforge-ai-assistant/
├── src/
│   ├── main/
│   │   ├── java/com/docforge/assistant/  # Source code
│   │   └── resources/
│   │       ├── application.yml           # Configuration
│   │       ├── db/migration/             # Database migrations
│   │       └── static/                   # Web UI files
│   └── test/                             # Tests
├── docs/                                 # Documentation
├── sample-data/                          # Sample documents for testing
├── scripts/                              # Utility scripts
├── pom.xml                              # Maven configuration
├── Dockerfile                            # Container image definition
├── docker-compose.yml                    # Multi-container setup
├── .env.example                          # Environment template
└── README.md                             # Main documentation
```

## Development Tips

### Running Tests
```bash
mvn test
mvn test -Dtest=QuestionAnsweringServiceImplTest
```

### Debugging
```bash
# Start with debug port
mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Xdebug -Xrunjdwp:transport=dt_socket,server=y,suspend=n,address=5005"
```

### Database Inspection
```bash
psql -U docforge -d docforge

# List tables
\dt

# View documents
SELECT id, file_name, chunk_count FROM documents;

# View chunks for a document
SELECT chunk_index, chunk_text FROM document_chunks WHERE document_id = 'uuid-here';

# Exit
\q
```

### Log Levels
Edit `application.yml` to change logging:
```yaml
logging:
  level:
    com.docforge.assistant: DEBUG    # More detailed logs
    org.springframework: INFO
```

## Next Steps

- Review [ARCHITECTURE.md](ARCHITECTURE.md) for system design
- Check [API.md](API.md) for endpoint documentation
- See [CONFIGURATION.md](CONFIGURATION.md) for advanced settings
