#!/bin/bash
# DocForge Build Script

set -e

echo "=== DocForge Build Script ==="
echo ""

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
    echo "Error: Maven is not installed. Please install Maven 3.9.6+"
    exit 1
fi

echo "📦 Building DocForge AI Assistant..."
mvn clean package -DskipTests

echo ""
echo "✅ Build complete!"
echo ""
echo "Next steps:"
echo "1. Start PostgreSQL database"
echo "2. Set OPENAI_API_KEY environment variable"
echo "3. Run: java -jar target/docforge-ai-assistant-0.0.1-SNAPSHOT.jar"
echo ""
echo "Access at http://localhost:8080"
