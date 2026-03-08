FROM openjdk:25-slim
LABEL authors="Maria"
WORKDIR /app
COPY target/bot-0.0.1.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
