# NEXUS Backend Deployment Guide

## 📋 Overview

This guide provides comprehensive instructions for deploying NEXUS backend services across different environments - development, staging, and production. The deployment supports both traditional server deployments and modern containerized deployments using Podman.

## 🏗️ Deployment Architecture

### Environment Types

| Environment | Purpose | Infrastructure | Database | Security Level |
|-------------|---------|----------------|----------|----------------|
| Development | Local development and testing | Local/Docker | PostgreSQL (local) | Basic |
| Staging | Pre-production testing | Cloud/On-premise | PostgreSQL (shared) | Enhanced |
| Production | Live production system | Cloud/On-premise | PostgreSQL (HA) | Maximum |

### Service Deployment Overview

```
Load Balancer (nginx/HAProxy)
          ↓
    API Gateway (Spring Cloud Gateway)
          ↓
    ┌─────────────────────────────────────┐
    │         Microservices               │
    ├─────────────────────────────────────┤
    │ Employee Service (Port 8081)        │
    │ Attendance Service (Port 8082)      │
    │ Leave Service (Port 8083)           │
    │ Payroll Service (Port 8084)         │
    │ Admin Service (Port 8085)           │
    │ Notification Service (Port 8086)    │
    │ Reporting Service (Port 8087)       │
    └─────────────────────────────────────┘
          ↓
    PostgreSQL Database Cluster
```

## 🐳 Containerized Deployment (Recommended)

### Prerequisites

**Software Requirements**:
```bash
# Install Podman (preferred over Docker)
# On RHEL/CentOS/Fedora
sudo dnf install podman podman-compose

# On Ubuntu/Debian
sudo apt install podman podman-compose

# On macOS
brew install podman podman-compose

# Verify installation
podman --version
podman-compose --version
```

**System Requirements**:
- **CPU**: 4+ cores (8+ cores for production)
- **Memory**: 8GB minimum (16GB+ for production)
- **Storage**: 50GB minimum (100GB+ for production)
- **Network**: Reliable internet connection

### Container Registry Setup

**Building and Pushing Images**:
```bash
# Build all service images
mvn clean package -Pprod
mvn spring-boot:build-image -Pprod

# Tag images for registry
podman tag nexus-gateway:latest registry.company.com/nexus/gateway:1.0.0
podman tag nexus-employee-service:latest registry.company.com/nexus/employee-service:1.0.0
podman tag nexus-attendance-service:latest registry.company.com/nexus/attendance-service:1.0.0

# Push to registry
podman push registry.company.com/nexus/gateway:1.0.0
podman push registry.company.com/nexus/employee-service:1.0.0
podman push registry.company.com/nexus/attendance-service:1.0.0
```

### Podman Compose Deployment

**docker-compose.prod.yml**:
```yaml
version: '3.8'

services:
  # Database
  postgres:
    image: postgres:15-alpine
    container_name: nexus-postgres
    environment:
      POSTGRES_DB: nexus_hrms
      POSTGRES_USER: ${DB_USERNAME}
      POSTGRES_PASSWORD: ${DB_PASSWORD}
      POSTGRES_INITDB_ARGS: "--encoding=UTF-8"
    volumes:
      - postgres_data:/var/lib/postgresql/data
      - ./init-scripts:/docker-entrypoint-initdb.d
    ports:
      - "5432:5432"
    networks:
      - nexus-network
    deploy:
      resources:
        limits:
          memory: 2G
        reservations:
          memory: 1G
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U ${DB_USERNAME} -d nexus_hrms"]
      interval: 30s
      timeout: 10s
      retries: 3
    restart: unless-stopped

  # Redis Cache
  redis:
    image: redis:7-alpine
    container_name: nexus-redis
    command: redis-server --requirepass ${REDIS_PASSWORD}
    ports:
      - "6379:6379"
    volumes:
      - redis_data:/data
    networks:
      - nexus-network
    deploy:
      resources:
        limits:
          memory: 512M
    healthcheck:
      test: ["CMD", "redis-cli", "ping"]
      interval: 30s
      timeout: 10s
      retries: 3
    restart: unless-stopped

  # API Gateway
  nexus-gateway:
    image: registry.company.com/nexus/gateway:${VERSION}
    container_name: nexus-gateway
    environment:
      SPRING_PROFILES_ACTIVE: prod
      SERVER_PORT: 8080
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/nexus_hrms
      SPRING_DATASOURCE_USERNAME: ${DB_USERNAME}
      SPRING_DATASOURCE_PASSWORD: ${DB_PASSWORD}
      SPRING_REDIS_HOST: redis
      SPRING_REDIS_PASSWORD: ${REDIS_PASSWORD}
      JWT_SECRET: ${JWT_SECRET}
      LOGGING_LEVEL_ROOT: INFO
    ports:
      - "8080:8080"
    depends_on:
      postgres:
        condition: service_healthy
      redis:
        condition: service_healthy
    networks:
      - nexus-network
    deploy:
      resources:
        limits:
          memory: 1G
        reservations:
          memory: 512M
    healthcheck:
      test: ["CMD", "curl", "-f", "http://localhost:8080/actuator/health"]
      interval: 30s
      timeout: 10s
      retries: 3
      start_period: 60s
    restart: unless-stopped

  # Employee Service
  nexus-employee-service:
    image: registry.company.com/nexus/employee-service:${VERSION}
    container_name: nexus-employee-service
    environment:
      SPRING_PROFILES_ACTIVE: prod
      SERVER_PORT: 8081
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/nexus_hrms
      SPRING_DATASOURCE_USERNAME: ${DB_USERNAME}
      SPRING_DATASOURCE_PASSWORD: ${DB_PASSWORD}
      SPRING_REDIS_HOST: redis
      SPRING_REDIS_PASSWORD: ${REDIS_PASSWORD}
      JWT_SECRET: ${JWT_SECRET}
      LOGGING_LEVEL_ROOT: INFO
    ports:
      - "8081:8081"
    depends_on:
      postgres:
        condition: service_healthy
      redis:
        condition: service_healthy
    networks:
      - nexus-network
    deploy:
      replicas: 2
      resources:
        limits:
          memory: 1G
        reservations:
          memory: 512M
    healthcheck:
      test: ["CMD", "curl", "-f", "http://localhost:8081/actuator/health"]
      interval: 30s
      timeout: 10s
      retries: 3
      start_period: 60s
    restart: unless-stopped

  # Attendance Service
  nexus-attendance-service:
    image: registry.company.com/nexus/attendance-service:${VERSION}
    container_name: nexus-attendance-service
    environment:
      SPRING_PROFILES_ACTIVE: prod
      SERVER_PORT: 8082
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/nexus_hrms
      SPRING_DATASOURCE_USERNAME: ${DB_USERNAME}
      SPRING_DATASOURCE_PASSWORD: ${DB_PASSWORD}
      SPRING_REDIS_HOST: redis
      SPRING_REDIS_PASSWORD: ${REDIS_PASSWORD}
      JWT_SECRET: ${JWT_SECRET}
      BIOMETRIC_DEVICE_ENDPOINT: ${BIOMETRIC_DEVICE_ENDPOINT}
      LOGGING_LEVEL_ROOT: INFO
    ports:
      - "8082:8082"
    depends_on:
      postgres:
        condition: service_healthy
      redis:
        condition: service_healthy
    networks:
      - nexus-network
    deploy:
      resources:
        limits:
          memory: 1G
        reservations:
          memory: 512M
    healthcheck:
      test: ["CMD", "curl", "-f", "http://localhost:8082/actuator/health"]
      interval: 30s
      timeout: 10s
      retries: 3
      start_period: 60s
    restart: unless-stopped

  # Leave Service
  nexus-leave-service:
    image: registry.company.com/nexus/leave-service:${VERSION}
    container_name: nexus-leave-service
    environment:
      SPRING_PROFILES_ACTIVE: prod
      SERVER_PORT: 8083
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/nexus_hrms
      SPRING_DATASOURCE_USERNAME: ${DB_USERNAME}
      SPRING_DATASOURCE_PASSWORD: ${DB_PASSWORD}
      SPRING_REDIS_HOST: redis
      SPRING_REDIS_PASSWORD: ${REDIS_PASSWORD}
      JWT_SECRET: ${JWT_SECRET}
      EMAIL_SERVICE_URL: ${EMAIL_SERVICE_URL}
      LOGGING_LEVEL_ROOT: INFO
    ports:
      - "8083:8083"
    depends_on:
      postgres:
        condition: service_healthy
      redis:
        condition: service_healthy
    networks:
      - nexus-network
    deploy:
      resources:
        limits:
          memory: 1G
        reservations:
          memory: 512M
    healthcheck:
      test: ["CMD", "curl", "-f", "http://localhost:8083/actuator/health"]
      interval: 30s
      timeout: 10s
      retries: 3
      start_period: 60s
    restart: unless-stopped

  # Payroll Service
  nexus-payroll-service:
    image: registry.company.com/nexus/payroll-service:${VERSION}
    container_name: nexus-payroll-service
    environment:
      SPRING_PROFILES_ACTIVE: prod
      SERVER_PORT: 8084
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/nexus_hrms
      SPRING_DATASOURCE_USERNAME: ${DB_USERNAME}
      SPRING_DATASOURCE_PASSWORD: ${DB_PASSWORD}
      SPRING_REDIS_HOST: redis
      SPRING_REDIS_PASSWORD: ${REDIS_PASSWORD}
      JWT_SECRET: ${JWT_SECRET}
      BANKING_API_URL: ${BANKING_API_URL}
      LOGGING_LEVEL_ROOT: INFO
    ports:
      - "8084:8084"
    depends_on:
      postgres:
        condition: service_healthy
      redis:
        condition: service_healthy
    networks:
      - nexus-network
    deploy:
      resources:
        limits:
          memory: 1.5G
        reservations:
          memory: 768M
    healthcheck:
      test: ["CMD", "curl", "-f", "http://localhost:8084/actuator/health"]
      interval: 30s
      timeout: 10s
      retries: 3
      start_period: 60s
    restart: unless-stopped

  # Admin Service
  nexus-admin-service:
    image: registry.company.com/nexus/admin-service:${VERSION}
    container_name: nexus-admin-service
    environment:
      SPRING_PROFILES_ACTIVE: prod
      SERVER_PORT: 8085
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/nexus_hrms
      SPRING_DATASOURCE_USERNAME: ${DB_USERNAME}
      SPRING_DATASOURCE_PASSWORD: ${DB_PASSWORD}
      SPRING_REDIS_HOST: redis
      SPRING_REDIS_PASSWORD: ${REDIS_PASSWORD}
      JWT_SECRET: ${JWT_SECRET}
      KEYCLOAK_AUTH_SERVER_URL: ${KEYCLOAK_AUTH_SERVER_URL}
      LOGGING_LEVEL_ROOT: INFO
    ports:
      - "8085:8085"
    depends_on:
      postgres:
        condition: service_healthy
      redis:
        condition: service_healthy
    networks:
      - nexus-network
    deploy:
      resources:
        limits:
          memory: 1G
        reservations:
          memory: 512M
    healthcheck:
      test: ["CMD", "curl", "-f", "http://localhost:8085/actuator/health"]
      interval: 30s
      timeout: 10s
      retries: 3
      start_period: 60s
    restart: unless-stopped

  # Notification Service
  nexus-notification-service:
    image: registry.company.com/nexus/notification-service:${VERSION}
    container_name: nexus-notification-service
    environment:
      SPRING_PROFILES_ACTIVE: prod
      SERVER_PORT: 8086
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/nexus_hrms
      SPRING_DATASOURCE_USERNAME: ${DB_USERNAME}
      SPRING_DATASOURCE_PASSWORD: ${DB_PASSWORD}
      SPRING_REDIS_HOST: redis
      SPRING_REDIS_PASSWORD: ${REDIS_PASSWORD}
      JWT_SECRET: ${JWT_SECRET}
      EMAIL_SMTP_HOST: ${EMAIL_SMTP_HOST}
      EMAIL_SMTP_PORT: ${EMAIL_SMTP_PORT}
      EMAIL_SMTP_USERNAME: ${EMAIL_SMTP_USERNAME}
      EMAIL_SMTP_PASSWORD: ${EMAIL_SMTP_PASSWORD}
      SMS_PROVIDER_URL: ${SMS_PROVIDER_URL}
      SMS_PROVIDER_API_KEY: ${SMS_PROVIDER_API_KEY}
      LOGGING_LEVEL_ROOT: INFO
    ports:
      - "8086:8086"
    depends_on:
      postgres:
        condition: service_healthy
      redis:
        condition: service_healthy
    networks:
      - nexus-network
    deploy:
      resources:
        limits:
          memory: 768M
        reservations:
          memory: 384M
    healthcheck:
      test: ["CMD", "curl", "-f", "http://localhost:8086/actuator/health"]
      interval: 30s
      timeout: 10s
      retries: 3
      start_period: 60s
    restart: unless-stopped

  # Reporting Service
  nexus-reporting-service:
    image: registry.company.com/nexus/reporting-service:${VERSION}
    container_name: nexus-reporting-service
    environment:
      SPRING_PROFILES_ACTIVE: prod
      SERVER_PORT: 8087
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/nexus_hrms
      SPRING_DATASOURCE_USERNAME: ${DB_USERNAME}
      SPRING_DATASOURCE_PASSWORD: ${DB_PASSWORD}
      SPRING_REDIS_HOST: redis
      SPRING_REDIS_PASSWORD: ${REDIS_PASSWORD}
      JWT_SECRET: ${JWT_SECRET}
      REPORT_STORAGE_PATH: /app/reports
      LOGGING_LEVEL_ROOT: INFO
    ports:
      - "8087:8087"
    volumes:
      - report_data:/app/reports
    depends_on:
      postgres:
        condition: service_healthy
      redis:
        condition: service_healthy
    networks:
      - nexus-network
    deploy:
      resources:
        limits:
          memory: 1.5G
        reservations:
          memory: 768M
    healthcheck:
      test: ["CMD", "curl", "-f", "http://localhost:8087/actuator/health"]
      interval: 30s
      timeout: 10s
      retries: 3
      start_period: 60s
    restart: unless-stopped

  # Nginx Load Balancer
  nginx:
    image: nginx:alpine
    container_name: nexus-nginx
    ports:
      - "80:80"
      - "443:443"
    volumes:
      - ./nginx.conf:/etc/nginx/nginx.conf:ro
      - ./ssl:/etc/nginx/ssl:ro
      - ./logs:/var/log/nginx
    depends_on:
      - nexus-gateway
    networks:
      - nexus-network
    deploy:
      resources:
        limits:
          memory: 256M
    healthcheck:
      test: ["CMD", "curl", "-f", "http://localhost/health"]
      interval: 30s
      timeout: 10s
      retries: 3
    restart: unless-stopped

volumes:
  postgres_data:
    driver: local
  redis_data:
    driver: local
  report_data:
    driver: local

networks:
  nexus-network:
    driver: bridge
    ipam:
      config:
        - subnet: 172.20.0.0/16
```

### Environment Configuration

**.env.prod**:
```bash
# Version
VERSION=1.0.0

# Database Configuration
DB_USERNAME=nexus_prod_user
DB_PASSWORD=secure_password_123!
DB_HOST=postgres
DB_PORT=5432
DB_NAME=nexus_hrms

# Redis Configuration
REDIS_PASSWORD=redis_secure_password_456!

# Security Configuration
JWT_SECRET=very_long_and_secure_jwt_secret_key_789!
ENCRYPTION_KEY=32_character_encryption_key_012!

# External Services
KEYCLOAK_AUTH_SERVER_URL=https://auth.company.com/auth
EMAIL_SMTP_HOST=smtp.company.com
EMAIL_SMTP_PORT=587
EMAIL_SMTP_USERNAME=noreply@company.com
EMAIL_SMTP_PASSWORD=email_password_345!
SMS_PROVIDER_URL=https://api.sms-provider.com
SMS_PROVIDER_API_KEY=sms_api_key_678!
BIOMETRIC_DEVICE_ENDPOINT=https://biometric.company.com/api
BANKING_API_URL=https://banking.company.com/api

# File Storage
REPORT_STORAGE_PATH=/app/reports
FILE_UPLOAD_PATH=/app/uploads
MAX_FILE_SIZE=10MB

# Monitoring
PROMETHEUS_ENDPOINT=http://prometheus:9090
JAEGER_ENDPOINT=http://jaeger:14268/api/traces

# Logging
LOGGING_LEVEL_ROOT=INFO
LOGGING_LEVEL_COM_SYSTECH_NEXUS=DEBUG
```

### Nginx Configuration

**nginx.conf**:
```nginx
user nginx;
worker_processes auto;
error_log /var/log/nginx/error.log warn;
pid /var/run/nginx.pid;

events {
    worker_connections 1024;
    use epoll;
    multi_accept on;
}

http {
    include /etc/nginx/mime.types;
    default_type application/octet-stream;

    # Logging format
    log_format main '$remote_addr - $remote_user [$time_local] "$request" '
                    '$status $body_bytes_sent "$http_referer" '
                    '"$http_user_agent" "$http_x_forwarded_for"';

    access_log /var/log/nginx/access.log main;

    # Basic settings
    sendfile on;
    tcp_nopush on;
    tcp_nodelay on;
    keepalive_timeout 65;
    types_hash_max_size 2048;
    client_max_body_size 10M;

    # Gzip compression
    gzip on;
    gzip_vary on;
    gzip_min_length 1024;
    gzip_types text/plain text/css text/xml text/javascript 
               application/x-javascript application/xml+rss 
               application/javascript application/json;

    # Rate limiting
    limit_req_zone $binary_remote_addr zone=api:10m rate=10r/s;
    limit_req_zone $binary_remote_addr zone=auth:10m rate=5r/s;

    # Upstream backend servers
    upstream nexus_backend {
        least_conn;
        server nexus-gateway:8080 max_fails=3 fail_timeout=30s;
        keepalive 32;
    }

    # HTTPS redirect
    server {
        listen 80;
        server_name nexus.company.com;
        return 301 https://$server_name$request_uri;
    }

    # Main server block
    server {
        listen 443 ssl http2;
        server_name nexus.company.com;

        # SSL configuration
        ssl_certificate /etc/nginx/ssl/nexus.crt;
        ssl_certificate_key /etc/nginx/ssl/nexus.key;
        ssl_session_cache shared:SSL:1m;
        ssl_session_timeout 10m;
        ssl_ciphers HIGH:!aNULL:!MD5;
        ssl_prefer_server_ciphers on;

        # Security headers
        add_header X-Frame-Options DENY;
        add_header X-Content-Type-Options nosniff;
        add_header X-XSS-Protection "1; mode=block";
        add_header Strict-Transport-Security "max-age=31536000; includeSubDomains";

        # API routes
        location /api/ {
            limit_req zone=api burst=20 nodelay;
            
            proxy_pass http://nexus_backend;
            proxy_http_version 1.1;
            proxy_set_header Upgrade $http_upgrade;
            proxy_set_header Connection 'upgrade';
            proxy_set_header Host $host;
            proxy_set_header X-Real-IP $remote_addr;
            proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
            proxy_set_header X-Forwarded-Proto $scheme;
            proxy_cache_bypass $http_upgrade;
            
            # Timeouts
            proxy_connect_timeout 60s;
            proxy_send_timeout 60s;
            proxy_read_timeout 60s;
        }

        # GraphQL endpoint
        location /graphql {
            limit_req zone=api burst=20 nodelay;
            
            proxy_pass http://nexus_backend;
            proxy_http_version 1.1;
            proxy_set_header Host $host;
            proxy_set_header X-Real-IP $remote_addr;
            proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
            proxy_set_header X-Forwarded-Proto $scheme;
            
            # CORS headers for GraphQL
            add_header Access-Control-Allow-Origin *;
            add_header Access-Control-Allow-Methods "GET, POST, OPTIONS";
            add_header Access-Control-Allow-Headers "Authorization, Content-Type";
            
            if ($request_method = 'OPTIONS') {
                return 204;
            }
        }

        # Authentication endpoints
        location /auth/ {
            limit_req zone=auth burst=5 nodelay;
            
            proxy_pass http://nexus_backend;
            proxy_set_header Host $host;
            proxy_set_header X-Real-IP $remote_addr;
            proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
            proxy_set_header X-Forwarded-Proto $scheme;
        }

        # Health check endpoint
        location /health {
            access_log off;
            return 200 "healthy\n";
            add_header Content-Type text/plain;
        }

        # Static files (if any)
        location /static/ {
            root /usr/share/nginx/html;
            expires 1y;
            add_header Cache-Control "public, immutable";
        }

        # Default location
        location / {
            return 404;
        }
    }
}
```

### Deployment Commands

**Initial Deployment**:
```bash
# Create environment file
cp .env.example .env.prod
# Edit .env.prod with production values

# Create necessary directories
mkdir -p logs ssl reports uploads

# Deploy with Podman Compose
podman-compose --env-file .env.prod -f docker-compose.prod.yml up -d

# Verify deployment
podman-compose ps
podman-compose logs nexus-gateway
```

**Health Check**:
```bash
# Check all services
curl -f http://localhost:8080/actuator/health

# Check individual services
curl -f http://localhost:8081/actuator/health  # Employee Service
curl -f http://localhost:8082/actuator/health  # Attendance Service
curl -f http://localhost:8083/actuator/health  # Leave Service
```

**Scaling Services**:
```bash
# Scale employee service to 3 instances
podman-compose --env-file .env.prod -f docker-compose.prod.yml up -d --scale nexus-employee-service=3

# Scale attendance service to 2 instances
podman-compose --env-file .env.prod -f docker-compose.prod.yml up -d --scale nexus-attendance-service=2
```

## 🖥️ Traditional Server Deployment

### Prerequisites

**System Requirements**:
```bash
# Install Java 17
sudo yum install java-17-openjdk java-17-openjdk-devel

# Install PostgreSQL 15
sudo yum install postgresql15-server postgresql15-contrib
sudo postgresql-15-setup initdb
sudo systemctl enable postgresql-15
sudo systemctl start postgresql-15

# Install Nginx
sudo yum install nginx
sudo systemctl enable nginx
sudo systemctl start nginx

# Install Redis
sudo yum install redis
sudo systemctl enable redis
sudo systemctl start redis
```

### Service Installation

**Create Service User**:
```bash
sudo useradd -r -s /bin/false nexus
sudo mkdir -p /opt/nexus/{apps,logs,config,data}
sudo chown -R nexus:nexus /opt/nexus
```

**Deploy Services**:
```bash
# Copy built JAR files
sudo cp nexus-gateway/target/nexus-gateway-1.0.0.jar /opt/nexus/apps/
sudo cp nexus-employee-service/target/nexus-employee-service-1.0.0.jar /opt/nexus/apps/
sudo cp nexus-attendance-service/target/nexus-attendance-service-1.0.0.jar /opt/nexus/apps/

# Copy configuration files
sudo cp application-prod.yml /opt/nexus/config/
sudo chown nexus:nexus /opt/nexus/apps/*.jar
sudo chown nexus:nexus /opt/nexus/config/*.yml
```

**Systemd Service Files**:
```bash
# /etc/systemd/system/nexus-gateway.service
[Unit]
Description=NEXUS API Gateway
After=network.target postgresql-15.service redis.service

[Service]
Type=simple
User=nexus
Group=nexus
ExecStart=/usr/bin/java -Xmx1g -Xms512m -jar /opt/nexus/apps/nexus-gateway-1.0.0.jar --spring.config.location=/opt/nexus/config/application-prod.yml
Restart=always
RestartSec=10
StandardOutput=syslog
StandardError=syslog
SyslogIdentifier=nexus-gateway
Environment=JAVA_HOME=/usr/lib/jvm/java-17-openjdk

[Install]
WantedBy=multi-user.target
```

**Enable and Start Services**:
```bash
sudo systemctl daemon-reload
sudo systemctl enable nexus-gateway
sudo systemctl start nexus-gateway
sudo systemctl status nexus-gateway
```

## 🔒 Security Configuration

### SSL Certificate Setup

**Generate Self-Signed Certificate (Development)**:
```bash
sudo mkdir -p /etc/nginx/ssl
sudo openssl req -x509 -nodes -days 365 -newkey rsa:2048 \
    -keyout /etc/nginx/ssl/nexus.key \
    -out /etc/nginx/ssl/nexus.crt \
    -subj "/C=US/ST=State/L=City/O=Company/CN=nexus.company.com"
```

**Production Certificate (Let's Encrypt)**:
```bash
sudo yum install certbot python3-certbot-nginx
sudo certbot --nginx -d nexus.company.com
sudo systemctl enable certbot-renew.timer
```

### Firewall Configuration

```bash
# Open required ports
sudo firewall-cmd --permanent --add-port=80/tcp
sudo firewall-cmd --permanent --add-port=443/tcp
sudo firewall-cmd --permanent --add-port=8080/tcp
sudo firewall-cmd --reload

# Restrict database access
sudo firewall-cmd --permanent --add-rich-rule="rule family='ipv4' source address='10.0.0.0/8' port protocol='tcp' port='5432' accept"
```

### Database Security

**PostgreSQL Configuration**:
```sql
-- Create production database and user
CREATE DATABASE nexus_hrms;
CREATE USER nexus_prod_user WITH ENCRYPTED PASSWORD 'secure_password_123!';
GRANT ALL PRIVILEGES ON DATABASE nexus_hrms TO nexus_prod_user;

-- Enable SSL
ALTER SYSTEM SET ssl = on;
ALTER SYSTEM SET ssl_cert_file = '/etc/ssl/certs/server.crt';
ALTER SYSTEM SET ssl_key_file = '/etc/ssl/private/server.key';
SELECT pg_reload_conf();
```

**Connection Security**:
```bash
# Edit pg_hba.conf for SSL-only connections
echo "hostssl nexus_hrms nexus_prod_user 0.0.0.0/0 md5" >> /var/lib/pgsql/15/data/pg_hba.conf
sudo systemctl restart postgresql-15
```

## 📊 Monitoring and Observability

### Prometheus Configuration

**prometheus.yml**:
```yaml
global:
  scrape_interval: 15s
  evaluation_interval: 15s

rule_files:
  - "nexus_rules.yml"

scrape_configs:
  - job_name: 'nexus-services'
    static_configs:
      - targets: 
        - 'nexus-gateway:8080'
        - 'nexus-employee-service:8081'
        - 'nexus-attendance-service:8082'
        - 'nexus-leave-service:8083'
        - 'nexus-payroll-service:8084'
    metrics_path: '/actuator/prometheus'
    scrape_interval: 10s

  - job_name: 'postgres'
    static_configs:
      - targets: ['postgres-exporter:9187']

  - job_name: 'nginx'
    static_configs:
      - targets: ['nginx-exporter:9113']

alerting:
  alertmanagers:
    - static_configs:
        - targets:
          - alertmanager:9093
```

### Grafana Dashboards

**Service Health Dashboard**:
```json
{
  "dashboard": {
    "title": "NEXUS Services Health",
    "panels": [
      {
        "title": "Service Uptime",
        "type": "stat",
        "targets": [
          {
            "expr": "up{job=\"nexus-services\"}",
            "refId": "A"
          }
        ]
      },
      {
        "title": "Response Time",
        "type": "graph",
        "targets": [
          {
            "expr": "http_server_requests_seconds{job=\"nexus-services\"}",
            "refId": "A"
          }
        ]
      },
      {
        "title": "Error Rate",
        "type": "graph",
        "targets": [
          {
            "expr": "rate(http_server_requests_seconds_count{status=~\"5..\"}[5m])",
            "refId": "A"
          }
        ]
      }
    ]
  }
}
```

### Application Logging

**Logback Configuration (logback-spring.xml)**:
```xml
<?xml version="1.0" encoding="UTF-8"?>
<configuration>
    <springProfile name="prod">
        <appender name="FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
            <file>/opt/nexus/logs/application.log</file>
            <rollingPolicy class="ch.qos.logback.core.rolling.SizeAndTimeBasedRollingPolicy">
                <fileNamePattern>/opt/nexus/logs/application.%d{yyyy-MM-dd}.%i.log.gz</fileNamePattern>
                <maxFileSize>100MB</maxFileSize>
                <maxHistory>30</maxHistory>
                <totalSizeCap>3GB</totalSizeCap>
            </rollingPolicy>
            <encoder>
                <pattern>%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n</pattern>
            </encoder>
        </appender>

        <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
            <encoder>
                <pattern>%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n</pattern>
            </encoder>
        </appender>

        <logger name="com.systech.nexus" level="INFO"/>
        <logger name="org.springframework.security" level="DEBUG"/>
        <logger name="org.springframework.web" level="INFO"/>

        <root level="INFO">
            <appender-ref ref="FILE"/>
            <appender-ref ref="CONSOLE"/>
        </root>
    </springProfile>
</configuration>
```

## 🔄 Backup and Recovery

### Database Backup

**Automated Backup Script**:
```bash
#!/bin/bash
# /opt/nexus/scripts/backup-db.sh

BACKUP_DIR="/opt/nexus/backups"
DATE=$(date +"%Y%m%d_%H%M%S")
DB_NAME="nexus_hrms"
DB_USER="nexus_prod_user"

# Create backup directory
mkdir -p $BACKUP_DIR

# Create database backup
pg_dump -h localhost -U $DB_USER -d $DB_NAME \
    --format=custom --compress=9 \
    --file="$BACKUP_DIR/nexus_hrms_$DATE.backup"

# Remove backups older than 30 days
find $BACKUP_DIR -name "*.backup" -mtime +30 -delete

# Upload to cloud storage (optional)
# aws s3 cp "$BACKUP_DIR/nexus_hrms_$DATE.backup" s3://nexus-backups/database/
```

**Cron Job Setup**:
```bash
# Add to crontab
0 2 * * * /opt/nexus/scripts/backup-db.sh >> /opt/nexus/logs/backup.log 2>&1
```

### Application Data Backup

```bash
#!/bin/bash
# /opt/nexus/scripts/backup-files.sh

BACKUP_DIR="/opt/nexus/backups"
DATE=$(date +"%Y%m%d_%H%M%S")

# Backup uploaded files
tar -czf "$BACKUP_DIR/files_$DATE.tar.gz" /opt/nexus/data/uploads/

# Backup reports
tar -czf "$BACKUP_DIR/reports_$DATE.tar.gz" /opt/nexus/data/reports/

# Backup configuration
tar -czf "$BACKUP_DIR/config_$DATE.tar.gz" /opt/nexus/config/
```

### Disaster Recovery

**Database Restoration**:
```bash
# Stop all services
sudo systemctl stop nexus-*

# Restore database
pg_restore -h localhost -U nexus_prod_user -d nexus_hrms \
    --clean --if-exists /opt/nexus/backups/nexus_hrms_20240101_020000.backup

# Start services
sudo systemctl start nexus-*
```

## 🔄 CI/CD Pipeline

### GitLab CI Configuration

**.gitlab-ci.yml**:
```yaml
stages:
  - test
  - build
  - deploy-staging
  - deploy-production

variables:
  MAVEN_OPTS: "-Dmaven.repo.local=$CI_PROJECT_DIR/.m2/repository"
  REGISTRY: registry.company.com/nexus

cache:
  paths:
    - .m2/repository/

test:
  stage: test
  image: openjdk:17-slim
  script:
    - ./mvnw clean test
  artifacts:
    reports:
      junit:
        - "*/target/surefire-reports/TEST-*.xml"
    paths:
      - target/

build:
  stage: build
  image: openjdk:17-slim
  script:
    - ./mvnw clean package -DskipTests
    - ./mvnw spring-boot:build-image -DskipTests
  artifacts:
    paths:
      - "*/target/*.jar"
  only:
    - main
    - develop

deploy-staging:
  stage: deploy-staging
  image: docker:latest
  services:
    - docker:dind
  script:
    - docker login -u $CI_REGISTRY_USER -p $CI_REGISTRY_PASSWORD $REGISTRY
    - docker-compose -f docker-compose.staging.yml up -d
  environment:
    name: staging
    url: https://nexus-staging.company.com
  only:
    - develop

deploy-production:
  stage: deploy-production
  image: docker:latest
  services:
    - docker:dind
  script:
    - docker login -u $CI_REGISTRY_USER -p $CI_REGISTRY_PASSWORD $REGISTRY
    - docker-compose -f docker-compose.prod.yml up -d
  environment:
    name: production
    url: https://nexus.company.com
  when: manual
  only:
    - main
```

## 🔧 Troubleshooting

### Common Issues

**Service Won't Start**:
```bash
# Check logs
journalctl -u nexus-gateway.service -f

# Check port conflicts
sudo netstat -tlnp | grep :8080

# Check Java process
ps aux | grep java
```

**Database Connection Issues**:
```bash
# Test database connection
psql -h localhost -U nexus_prod_user -d nexus_hrms

# Check PostgreSQL logs
sudo tail -f /var/lib/pgsql/15/data/log/postgresql-*.log

# Verify network connectivity
telnet localhost 5432
```

**Memory Issues**:
```bash
# Check memory usage
free -h
top -p $(pgrep java)

# Adjust JVM settings
sudo systemctl edit nexus-gateway.service
# Add: Environment="JAVA_OPTS=-Xmx2g -Xms1g"
```

### Performance Tuning

**JVM Tuning**:
```bash
# Production JVM settings
JAVA_OPTS="-Xmx2g -Xms1g -XX:+UseG1GC -XX:MaxGCPauseMillis=200 -XX:+UnlockExperimentalVMOptions -XX:+UseCGroupMemoryLimitForHeap"
```

**Database Tuning**:
```sql
-- PostgreSQL configuration
ALTER SYSTEM SET shared_buffers = '256MB';
ALTER SYSTEM SET effective_cache_size = '1GB';
ALTER SYSTEM SET maintenance_work_mem = '64MB';
ALTER SYSTEM SET checkpoint_completion_target = 0.9;
ALTER SYSTEM SET wal_buffers = '16MB';
ALTER SYSTEM SET default_statistics_target = 100;
SELECT pg_reload_conf();
```

---

This comprehensive deployment guide provides all the necessary information for successfully deploying NEXUS backend services in any environment, from development to production, with proper security, monitoring, and maintenance procedures.