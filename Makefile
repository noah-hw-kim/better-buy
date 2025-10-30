.PHONY: run-backend run-frontend test fmt

# Backend
run-backend:
	cd Backend && mvn spring-boot:run

test:
	cd Backend && mvn -q -DskipITs=true verify

# Simple static hosting for Frontend without extra tooling
# Requires Python 3 installed
run-frontend:
	python3 -m http.server 5173 --directory Frontend

fmt:
	cd Backend && mvn -q fmt:format || true
