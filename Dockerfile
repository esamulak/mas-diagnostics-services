FROM eclipse-temurin:25-jre-alpine
RUN addgroup -S mas && adduser -S mas -G mas
USER mas
WORKDIR /app
COPY project/infrastructure/build/libs/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
