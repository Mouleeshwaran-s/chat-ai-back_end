# ChatAI Local Embedding

A comprehensive reactive chat application with AI-powered conversational capabilities, document processing, and semantic search functionality. Built with Spring Boot WebFlux and integrated with multiple AI services including Ollama, Vertex AI, and Qdrant vector database.

## 🚀 Features

### Core Features
- **Real-time Chat**: Reactive WebFlux-based chat system with streaming responses
- **AI Integration**: Multiple AI model support (Ollama, Vertex AI)
- **Document Processing**: Upload and process PDF/DOCX files with RAG (Retrieval-Augmented Generation)
- **Semantic Search**: Vector-based document search using embeddings
- **User Authentication**: JWT-based secure authentication with refresh tokens
- **Chat History**: Persistent chat sessions with timestamp ordering

### AI & ML Features
- **Ollama Integration**: Local LLM support with Llama 3.2:3b model
- **Vertex AI Embeddings**: Google Cloud text embeddings for semantic search
- **Vector Database**: Qdrant cloud integration for similarity search
- **Document Chunking**: Smart text chunking with structured and simple strategies
- **RAG Implementation**: Context-aware document retrieval for enhanced responses

### Technical Features
- **Reactive Architecture**: Built on Spring WebFlux for non-blocking I/O
- **PostgreSQL**: R2DBC reactive database connectivity
- **Security**: Spring Security with JWT authentication
- **File Upload**: Multipart file handling for documents
- **CORS Support**: Cross-origin resource sharing enabled

## 🛠️ Technology Stack

- **Backend**: Spring Boot 3.4.8, Spring WebFlux
- **Database**: PostgreSQL with R2DBC
- **AI/ML**: Spring AI 1.0.0, Ollama, Vertex AI
- **Vector DB**: Qdrant Cloud
- **Security**: Spring Security, JWT (JJWT 0.12.6)
- **Document Processing**: Apache POI, PDFBox
- **Build**: Maven
- **Java**: JDK 21

## 📋 Prerequisites

Before running the application, ensure you have:

1. **Java 21** or higher
2. **PostgreSQL** database server
3. **Ollama** installed and running (http://localhost:11434)
4. **Google Cloud** account with Vertex AI API enabled
5. **Qdrant Cloud** account and cluster

## ⚙️ Configuration

### 1. Database Setup

Create a PostgreSQL database:
```sql
CREATE DATABASE chatai_local;
CREATE USER chatai WITH PASSWORD 'admin';
GRANT ALL PRIVILEGES ON DATABASE chatai_local TO chatai;
```

### 2. Environment Variables

Set up the following configuration in `application.yml`:

```yaml
spring:
  r2dbc:
    url: r2dbc:postgresql://localhost:5432/chatai_local
    username: chatai
    password: admin

  ai:
    vertex:
      embedding:
        project-id: YOUR_GOOGLE_CLOUD_PROJECT_ID
        location: us-central1
    
    vectorstore:
      qdrant:
        host: YOUR_QDRANT_CLUSTER_URL
        api-key: YOUR_QDRANT_API_KEY
        collection-name: vector-db
```

### 3. Google Cloud Credentials

Place your Google Cloud service account key file at:
```
src/main/resources/credentials.json
```

### 4. Ollama Setup

Install and start Ollama with Llama 3.2:
```bash
# Install Ollama
curl -fsSL https://ollama.ai/install.sh | sh

# Pull and run Llama 3.2
ollama pull llama3.2:3b
ollama serve
```

## 🚀 Installation & Running

1. **Clone the repository**:
   ```bash
   git clone <repository-url>
   cd chatAI-local-emb
   ```

2. **Build the application**:
   ```bash
   ./mvnw clean package
   ```

3. **Run the application**:
   ```bash
   ./mvnw spring-boot:run
   ```

4. **Access the application**:
   - Base URL: `http://localhost:8082`
   - API Documentation: Available through the API endpoints below

## 📡 API Endpoints

### Authentication
- `POST /api/auth/register` - User registration
- `POST /api/auth/login` - User login
- `POST /api/auth/refresh-token` - Refresh JWT token

### User Management
- `GET /api/users` - Get all users (authenticated)
- `GET /api/users/me` - Get current user info
- `GET /api/users/getName` - Get current username

### Chat & AI
- `POST /api/chat/ai` - Send chat message to AI
- `GET /api/chat/data/ai/embedding` - Get text embeddings

### Document Processing & RAG
- `POST /api/doc/upload` - Upload PDF/DOCX documents
- `GET /api/doc/search` - Search document chunks by query
- `GET /api/doc/search/summary` - Get summarized search results

### Chat History
- `GET /api/chat/history/{uuid}` - Get chat history by user UUID

## 📝 Usage Examples

### 1. User Registration & Login

```bash
# Register
curl -X POST http://localhost:8082/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "user1",
    "email": "user1@example.com",
    "password": "Password123!"
  }'

# Login
curl -X POST http://localhost:8082/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user1@example.com",
    "password": "Password123!"
  }'
```

### 2. Document Upload & Search

```bash
# Upload document
curl -X POST http://localhost:8082/api/doc/upload \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -F "file=@document.pdf"

# Search documents
curl "http://localhost:8082/api/doc/search?query=installation&topK=5" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### 3. Chat with AI

```bash
curl -X POST http://localhost:8082/api/chat/ai \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "message": "Hello, how can you help me?"
  }'
```

## 🗂️ Project Structure

```
src/
├── main/
│   ├── java/com/ai/v1/chatAI/
│   │   ├── config/          # Configuration classes
│   │   ├── controller/      # REST controllers
│   │   ├── DAO/            # Data access objects
│   │   ├── DTO/            # Data transfer objects
│   │   ├── exception/      # Exception handlers
│   │   ├── repo/           # Repository interfaces
│   │   ├── security/       # Security configuration
│   │   ├── service/        # Business logic services
│   │   └── util/           # Utility classes
│   └── resources/
│       ├── application.yml # Application configuration
│       ├── credentials.json # Google Cloud credentials
│       ├── schema.sql      # Database schema
│       └── doc/           # Document storage
└── test/                  # Test classes
```

## 🔧 Configuration Options

### AI Models
- **Ollama**: Local LLM for chat responses
- **Vertex AI**: Google Cloud embeddings for semantic search
- **Temperature**: 0.7 (controls response creativity)
- **Top-p**: 0.9 (nucleus sampling parameter)

### Document Processing
- **Supported Formats**: PDF, DOCX
- **Max File Size**: 10MB
- **Chunk Size**: 100-500 words (configurable)
- **Structured Chunking**: Heading-based document parsing

### Security
- **JWT Expiration**: Configurable token lifetime
- **Refresh Tokens**: Automatic token renewal
- **CORS**: Enabled for cross-origin requests

## 🐛 Troubleshooting

### Common Issues

1. **Qdrant Connection Error**:
   - Ensure Qdrant Cloud cluster is running
   - Verify API key and cluster URL
   - Check network connectivity

2. **Vertex AI Authentication Error**:
   - Verify Google Cloud credentials file
   - Check project ID and location settings
   - Ensure Vertex AI API is enabled

3. **Ollama Connection Error**:
   - Start Ollama service: `ollama serve`
   - Verify model is downloaded: `ollama list`
   - Check port 11434 availability

4. **Database Connection Error**:
   - Ensure PostgreSQL is running
   - Verify database credentials
   - Check database exists and user permissions

### Debug Mode

Enable debug logging:
```yaml
logging:
  level:
    com.ai.v1.chatAI: DEBUG
    org.springframework.ai: DEBUG
```

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch: `git checkout -b feature-name`
3. Commit changes: `git commit -am 'Add feature'`
4. Push to branch: `git push origin feature-name`
5. Submit a pull request

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 🔗 Links

- [Spring AI Documentation](https://docs.spring.io/spring-ai/reference/)
- [Ollama](https://ollama.ai/)
- [Qdrant](https://qdrant.tech/)
- [Vertex AI](https://cloud.google.com/vertex-ai)

## 📞 Support

For support and questions:
- Create an issue on GitHub
- Contact the development team
- Check the troubleshooting section above

---

**Version**: 0.0.1-SNAPSHOT  
**Last Updated**: October 2025