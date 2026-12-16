# Build stage
FROM maven:3.9.6-eclipse-temurin-17-alpine AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn clean package -DskipTests -B

# Run stage
FROM eclipse-temurin:17-jre-alpine
RUN addgroup -S hrank && adduser -S hrank -G hrank
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
RUN mkdir data && chown hrank:hrank data
USER hrank
# Inside the container the app listens on all interfaces; what is reachable is decided by the published port.
ENV HRANK_BIND_ADDRESS=0.0.0.0
VOLUME /app/data
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
