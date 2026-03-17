#!/bin/bash
# DocForge Run Script

set -e

echo "=== DocForge Run Script ==="
echo ""

# Check environment variables
if [ -z "$OPENAI_API_KEY" ]; then
    echo "Warning: OPENAI_API_KEY is not set"
    echo "Set it with: export OPENAI_API_KEY=sk-proj-..."
fi

if [ -z "$SPRING_DATASOURCE_URL" ]; then
    export SPRING_DATASOURCE_URL="jdbc:postgresql://localhost:5432/docforge"
    echo "Using default PostgreSQL URL: $SPRING_DATASOURCE_URL"
fi

# Check if JAR exists
if [ ! -f "target/docforge-ai-assistant-0.0.1-SNAPSHOT.jar" ]; then
    echo "Error: JAR file not found. Run ./scripts/build.sh first"
    exit 1
fi

echo "🚀 Starting DocForge AI Assistant..."
echo ""

java -jar target/docforge-ai-assistant-0.0.1-SNAPSHOT.jar

echo ""
echo "Application stopped"
