# 🚀 Quick Start Guide

## 5-Minute Setup

### Prerequisites
- Java 21+ (for Virtual Threads)
- Maven 3.9+
- Docker & Docker Compose (optional but recommended)
- Git

### Option 1: Run with Docker Compose (Easiest)

```bash
# Clone the repository
git clone https://github.com/NMSP19/enterprise-ai-gateway.git
cd enterprise-ai-gateway

# Set API keys (optional for demo)
export OPENAI_API_KEY=your-key-here
export ANTHROPIC_API_KEY=your-key-here
export GOOGLE_API_KEY=your-key-here

# Start all services
docker-compose up -d

# Wait for services to be healthy (~30 seconds)
docker-compose ps

# View logs
docker-compose logs -f app
```

**Access Points:**
- 🤖 API: http://localhost:8080
- 📊 Prometheus: http://localhost:9090
- 📈 Grafana: http://localhost:3000 (admin/admin123)
- 🔍 Zipkin: http://localhost:9411
- 🐘 PostgreSQL: localhost:5432

---

### Option 2: Run Locally with Maven

```bash
# Clone repository
git clone https://github.com/NMSP19/enterprise-ai-gateway.git
cd enterprise-ai-gateway

# Build project
mvn clean install

# Run application
mvn spring-boot:run

# Application starts at http://localhost:8080
```

*Note: You'll need PostgreSQL and Redis running locally*

---

## 🧪 Test the API

### 1. Health Check
```bash
curl http://localhost:8080/api/v1/health
```

### 2. Execute AI Prompt (with Mock Token)

```bash
curl -X POST http://localhost:8080/api/v1/ai/prompt \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer demo-token-for-testing" \
  -d '{
    "prompt": "Analyze this data and provide insights",
    "model": "gpt-4",
    "provider": "openai",
    "temperature": 0.7,
    "maxTokens": 2000
  }'
```

**Expected Response:**
```json
{
  "requestId": "req-xyz-789",
  "status": "success",
  "response": "Analysis of the provided data...",
  "tokensUsed": 250,
  "estimatedCost": 0.0075,
  "executionTimeMs": 1200,
  "cached": false,
  "timestamp": "2026-03-11T19:45:30Z"
}
```

### 3. Check Rate Limits

```bash
curl http://localhost:8080/api/v1/ratelimit/status \
  -H "Authorization: Bearer demo-token-for-testing"
```

---

## 📁 Project Structure

```
enterprise-ai-gateway/
├── src/main/java/com/aigateway/
│   ├── EnterpriseAiGatewayApplication.java    # Main application
│   ├── controller/                             # REST endpoints
│   ├── service/                                # Business logic
│   │   ├── AiOrchestrationService.java        # Core AI logic
│   │   ├── RateLimitService.java              # Rate limiting
│   │   └── AuditLogService.java               # Compliance logging
│   ├── dto/                                    # Data transfer objects
│   ├── config/                                 # Spring configuration
│   ├── security/                               # Security config
│   ├── exception/                              # Custom exceptions
│   └── utility/                                # Utilities
├── src/main/resources/
│   └── application.yml                         # Configuration
├── pom.xml                                     # Maven dependencies
├── Dockerfile                                  # Container image
├── docker-compose.yml                          # Full stack
├── README.md                                   # Full documentation
├── LICENSE                                     # MIT License
└── .gitignore                                  # Git ignore rules
```

---

## 🛠️ Development

### Running Tests

```bash
# Run all tests
mvn test

# Run specific test
mvn test -Dtest=AiOrchestrationServiceTest

# Run with coverage
mvn test jacoco:report
```

### Building Docker Image

```bash
# Build image
docker build -t enterprise-ai-gateway:1.0.0 .

# Run container
docker run -p 8080:8080 enterprise-ai-gateway:1.0.0
```

### Database Migrations

```bash
# The application uses Hibernate JPA
# On first run, it automatically creates the schema
# For updates: `ddl-auto: validate` in application.yml
```

---

## 🔐 Security Setup

### Configure OAuth2/JWT

Update `application.yml`:
```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: https://your-auth-provider.com
          jwk-set-uri: https://your-auth-provider.com/.well-known/jwks.json
```

### API Key Authentication (Service-to-Service)

Coming in next release! 🚀

---

## 📊 Monitoring

### Prometheus Metrics

Access: http://localhost:9090

**Key Metrics:**
- `ai_gateway_requests_total` - Total requests
- `ai_gateway_request_duration_seconds` - Response time
- `ai_gateway_ratelimit_requests_remaining` - Quota remaining
- `ai_gateway_cache_hit_rate` - Cache effectiveness

### Grafana Dashboards

Access: http://localhost:3000 (admin/admin123)

**Included Dashboards:**
- Request Throughput & Latency
- Cost Analysis & Budget Tracking
- Security & Audit Logs
- System Health & Dependencies

### Distributed Tracing (Zipkin)

Access: http://localhost:9411

Trace all requests across services

---

## 🚀 Deploy to Production

### Kubernetes

```bash
# Create namespace
kubectl create namespace aigateway

# Deploy
kubectl apply -f k8s/deployment.yaml
kubectl apply -f k8s/service.yaml

# Check status
kubectl get pods -n aigateway
```

### AWS ECS

```bash
# Push image to ECR
aws ecr create-repository --repository-name enterprise-ai-gateway
aws ecr get-login-password | docker login --username AWS --password-stdin <ecr-uri>
docker tag enterprise-ai-gateway:1.0.0 <ecr-uri>/enterprise-ai-gateway:1.0.0
docker push <ecr-uri>/enterprise-ai-gateway:1.0.0

# Deploy task definition
aws ecs register-task-definition --cli-input-json file://task-definition.json
aws ecs create-service --cluster my-cluster --service-name aigateway --task-definition aigateway:1
```

---

## 🐛 Troubleshooting

### Services won't start

```bash
# Check Docker logs
docker-compose logs postgres
docker-compose logs redis

# Check connectivity
docker-compose exec app curl http://postgres:5432
docker-compose exec app curl http://redis:6379
```

### Out of Memory

Increase Java heap in Docker or docker-compose:
```dockerfile
ENV JAVA_OPTS="-Xms1g -Xmx4g"
```

### Database connection errors

Verify PostgreSQL is healthy:
```bash
docker-compose exec postgres psql -U postgres -d aigateway -c "SELECT 1"
```

---

## 📚 Documentation

- **README.md** - Full documentation & architecture
- **API Documentation** - Swagger/OpenAPI at `/swagger-ui.html`
- **Architecture Docs** - in `/docs` folder

---

## 🤝 Contributing

1. Fork the repository
2. Create feature branch: `git checkout -b feature/amazing-feature`
3. Commit: `git commit -m 'Add amazing feature'`
4. Push: `git push origin feature/amazing-feature`
5. Open Pull Request

---

## 📞 Support

- 📧 Email: nmsaipraneetha@gmail.com
- 💬 GitHub Issues: https://github.com/NMSP19/enterprise-ai-gateway/issues
- 🔗 LinkedIn: https://www.linkedin.com/in/sai-praneetha-nissankar/

---

## 📄 License

MIT License - See [LICENSE](LICENSE) file

---

**Happy Building!** 🚀
