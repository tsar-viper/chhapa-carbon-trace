FROM eclipse-temurin:25-jdk AS builder
WORKDIR /app

COPY pom.xml .
COPY src ./src
COPY mvnw* .mvn* ./

RUN apt-get update && apt-get install -y --no-install-recommends maven && rm -rf /var/lib/apt/lists/*
RUN if [ -f ./mvnw ]; then sed -i 's/\r$//' mvnw && chmod +x mvnw && ./mvnw clean package -DskipTests; else mvn clean package -DskipTests; fi

FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=builder /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=65.0", "-jar", "app.jar"]