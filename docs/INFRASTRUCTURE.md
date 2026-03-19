# Infrastructure Setup Guide

## Overview

This document describes how to set up and run the development environment for the Production-Grade RAG System.

## Prerequisites

- Docker and Docker Compose installed
- Java 21
- Maven 3.6+

## Quick Start

### 1. Start All Services
```bash
docker-compose up -d
```

Services will start:
- Weaviate (Vector DB) on http://localhost:8080
- Elasticsearch (BM25) on http://localhost:9200
- Ollama (Free LLM) on http://localhost:11434

### 2. Download Ollama Models (First Time Only)
```bash
# Download Mistral LLM
docker exec rag-ollama ollama pull mistral

# Optional: Download embedding model
docker exec rag-ollama ollama pull nomic-embed-text
```

### 3. Start Spring Boot App
```bash
mvn spring-boot:run
```

App runs on http://localhost:8000

## Service Details

### Weaviate (Vector Database)
- **Port:** 8080
- **Purpose:** Store and search embeddings
- **Health Check:** `curl http://localhost:8080/v1/.well-known/ready`
- **Data Persistence:** `docker_weaviate_data` volume

### Elasticsearch (BM25 Search)
- **Port:** 9200
- **Purpose:** Keyword-based document search
- **Health Check:** `curl http://localhost:9200`
- **Data Persistence:** `docker_elasticsearch_data` volume

### Ollama (Free LLM)
- **Port:** 11434
- **Purpose:** Local embeddings and text generation
- **Health Check:** `curl http://localhost:11434/api/tags`
- **Data Persistence:** `docker_ollama_data` volume
- **Models:** Mistral (4 GB), nomic-embed-text (274 MB)

## Common Commands

### Check Service Status
```bash
docker-compose ps
```

### View Logs
```bash
# All services
docker-compose logs

# Specific service
docker-compose logs weaviate
docker-compose logs elasticsearch
docker-compose logs ollama
```

### Stop Services (Preserves Data)
```bash
docker-compose stop
```

### Start Services Again
```bash
docker-compose start
```

### Complete Cleanup (Removes Everything)
```bash
docker-compose down -v
```

## Troubleshooting

### Services Won't Start

Check if ports are in use:
```bash
lsof -i :8080   # Weaviate
lsof -i :9200   # Elasticsearch
lsof -i :11434  # Ollama
```

### Health Check Failed

Wait 30-60 seconds, then check again:
```bash
docker-compose ps
```

### Ollama Model Download Hangs

Check internet connection and disk space:
```bash
df -h
ping google.com
```

## Configuration

### Development Profile (Default)
- Uses Ollama for LLM
- Services on localhost
- Logging level: DEBUG
- H2 in-memory database

### Test Profile
```bash
mvn test
```
- Uses TestContainers
- Minimal logging
- In-memory database

### Production Profile
- Uses Claude API
- Cloud services
- Minimal logging

## Volumes

Your data is persisted in Docker volumes:
```bash
docker volume ls | grep docker_

# View volume details
docker volume inspect docker_ollama_data
docker volume inspect docker_elasticsearch_data
docker volume inspect docker_weaviate_data
```

## Next Steps

1. All services running ✅
2. Models downloaded ✅
3. Spring Boot connected ✅

Ready to start implementing services! See Day 3.

---

Last Updated: $(date)