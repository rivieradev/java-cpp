.PHONY: help build up down logs test clean restart status

help:
	@echo "Booking API - Available Commands"
	@echo "================================="
	@echo "make build    - Build all Docker images"
	@echo "make up       - Start all services"
	@echo "make down     - Stop all services"
	@echo "make restart  - Restart all services"
	@echo "make logs     - View logs from all services"
	@echo "make test     - Run API tests"
	@echo "make status   - Show status of all containers"
	@echo "make clean    - Remove all containers and volumes"
	@echo ""

build:
	@echo "Building Docker images..."
	docker-compose build

up:
	@echo "Starting all services..."
	docker-compose up -d
	@echo "Waiting for services to be ready..."
	@sleep 10
	@echo "Services are up! API available at http://localhost:8080"

down:
	@echo "Stopping all services..."
	docker-compose down

restart: down up
	@echo "Services restarted!"

logs:
	docker-compose logs -f

logs-api:
	docker-compose logs -f booking-api

logs-db:
	docker-compose logs -f mysql

logs-cpp:
	docker-compose logs -f cpp-service

test:
	@echo "Running API tests..."
	@./test-api.sh

status:
	@echo "Container Status:"
	@docker-compose ps

clean:
	@echo "Cleaning up all containers and volumes..."
	docker-compose down -v
	@echo "Cleanup complete!"

db-shell:
	@echo "Connecting to MySQL database..."
	docker exec -it booking-mysql mysql -u bookinguser -pbookingpass booking_db

api-shell:
	@echo "Connecting to API container..."
	docker exec -it booking-api /bin/bash
