# Docker Setup for SCore Application

This document provides instructions for running the SCore application using Docker and Docker Compose.

## Prerequisites

- Docker installed on your system
- Docker Compose installed on your system
- At least 4GB of RAM available

## Quick Start

### 1. Build and Run with Docker Compose

```bash
# Clone and navigate to the project directory
cd SCore

# Build and start all services
docker-compose up --build

# To run in detached mode
docker-compose up --build -d
```

This will start:
- **PostgreSQL database** on port `5432`
- **Redis cache** on port `6379`
- **Spring Boot application** on port `8080`
- **pgAdmin** (database management UI) on port `5050`

### 2. Access the Services

- **Spring Boot Application**: http://localhost:8080
- **pgAdmin**: http://localhost:5050
  - Email: admin@score.com
  - Password: admin

## Services Configuration

### PostgreSQL Database
- **Database**: score_db
- **Username**: postgres
- **Password**: password
- **Port**: 5432

### Redis Cache
- **Port**: 6379
- **Persistence**: Enabled (AOF)
- **Data Volume**: redis_data

### Spring Boot Application
- **Port**: 8080
- **Health Check**: http://localhost:8080/actuator/health
- **API Base URL**: http://localhost:8080/api

### pgAdmin (Optional)
- **Port**: 5050
- **Default Credentials**: admin@score.com / admin

## Docker Compose Commands

```bash
# Start all services
docker-compose up -d

# Stop all services
docker-compose down

# Stop and remove volumes (WARNING: This will delete all data)
docker-compose down -v

# View logs
docker-compose logs -f

# View logs for specific service
docker-compose logs -f app
docker-compose logs -f postgres

# Rebuild and start services
docker-compose up --build

# Scale the application
docker-compose up --scale app=2
```

## Development Workflow

### 1. Making Changes to the Application

After making changes to your Java code:

```bash
# Rebuild and restart the application
docker-compose up --build app

# Or rebuild everything
docker-compose up --build
```

### 2. Database Management

The PostgreSQL data is persisted in a Docker volume named `postgres_data`. 

To connect to the database directly:
```bash
docker exec -it score-postgres psql -U postgres -d score_db
```

To connect to Redis directly:
```bash
docker exec -it score-redis redis-cli
```

### 3. Environment Variables

You can override the default configuration by creating a `.env` file:

```env
POSTGRES_DB=score_db
POSTGRES_USER=postgres
POSTGRES_PASSWORD=your_secure_password
SPRING_PROFILES_ACTIVE=prod
```

## Production Considerations

For production deployment, consider:

1. **Security**: Change default passwords and use secrets management
2. **Resource Limits**: Add memory and CPU limits to docker-compose.yml
3. **Backup Strategy**: Implement regular database backups
4. **Monitoring**: Add monitoring and logging solutions
5. **SSL/TLS**: Configure HTTPS for the application

## Troubleshooting

### Common Issues

1. **Port Conflicts**: If ports 5432, 8080, or 5050 are already in use, modify the port mappings in docker-compose.yml

2. **Database Connection Issues**: 
   - Ensure PostgreSQL is healthy before the application starts
   - Check the application logs: `docker-compose logs app`

3. **Build Issues**:
   - Clear Docker cache: `docker system prune -a`
   - Rebuild without cache: `docker-compose build --no-cache`

4. **Memory Issues**:
   - Increase Docker memory allocation to at least 4GB
   - Check available system resources

### Health Checks

Both services include health checks:

```bash
# Check service health
docker-compose ps

# Check application health
curl http://localhost:8080/actuator/health

# Check database health
docker exec score-postgres pg_isready -U postgres
```

## Volumes

- `postgres_data`: Persistent PostgreSQL data
- `pgadmin_data`: pgAdmin configuration and data
- `app_logs`: Application logs

These volumes ensure data persistence across container restarts.
