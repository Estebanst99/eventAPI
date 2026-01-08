APP_NAME := fever-challenge
IMAGE_NAME := fever-challenge:latest
CONTAINER_NAME := fever-challenge

MVN := mvn

.PHONY: help build test run clean docker-build docker-run docker-stop docker-logs compose-up compose-down

help:
	@echo ""
	@echo "Comandos disponibles:"
	@echo "  make build         -> mvn clean package -DskipTests"
	@echo "  make test          -> mvn test"
	@echo "  make run           -> mvn spring-boot:run"
	@echo "  make clean         -> mvn clean"
	@echo "  make docker-build  -> docker build -t $(IMAGE_NAME) ."
	@echo "  make docker-run    -> docker run -p 8080:8080 ..."
	@echo "  make docker-stop   -> docker stop $(CONTAINER_NAME)"
	@echo "  make docker-logs   -> docker logs -f $(CONTAINER_NAME)"
	@echo "  make compose-up    -> docker compose up --build"
	@echo "  make compose-down  -> docker compose down"
	@echo ""

build:
	$(MVN) clean package -DskipTests

test:
	$(MVN) test

run:
	$(MVN) spring-boot:run

clean:
	$(MVN) clean

docker-build:
	docker build -t $(IMAGE_NAME) .

docker-run:
	docker run --rm \
		-p 8080:8080 \
		-e SPRING_PROFILES_ACTIVE=default \
		-e DB_HOST=localhost \
		-e DB_PORT=5432 \
		-e DB_NAME=feverdb \
		-e DB_USER=fever_user \
		-e DB_PASSWORD=fever_pass \
		--name $(CONTAINER_NAME) \
		$(IMAGE_NAME)

docker-stop:
	docker stop $(CONTAINER_NAME) || true

docker-logs:
	docker logs -f $(CONTAINER_NAME)

compose-up:
	docker compose up --build

compose-down:
	docker compose down
