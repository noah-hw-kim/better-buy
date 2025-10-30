# ---------- Build stage ----------
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
# Build a fat jar without running tests
RUN mvn -q -DskipTests package

# ---------- Runtime stage ----------
FROM eclipse-temurin:21-jre
WORKDIR /app
# Copy the built jar (wildcard avoids hardcoding jar name)
COPY --from=build /app/target/*.jar app.jar

# Your app listens on 8081 (per application.yml)
EXPOSE 8081

# Let Spring read env vars like MONGODB_URI
ENV JAVA_OPTS=""

CMD ["sh","-c","java $JAVA_OPTS -jar app.jar"]