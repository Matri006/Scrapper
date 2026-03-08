FROM openjdk:25-slim
LABEL authors="Maria"
WORKDIR /app
COPY target/scrapper-0.0.1.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
