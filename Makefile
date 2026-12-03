SHELL := /bin/bash

.PHONY: up down logs ps install test test-front test-back

up:
	docker compose up --build -d

down:
	docker compose down --remove-orphans

logs:
	docker compose logs -f

ps:
	docker compose ps

install:
	cd KatEye-Front && npm ci

test: test-front test-back

test-front:
	cd KatEye-Front && npm run test:run

test-back:
	mvn test -f KatEye-Back/katEye/pom.xml
