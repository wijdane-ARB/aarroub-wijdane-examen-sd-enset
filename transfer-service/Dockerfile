FROM eclipse-temurin:21-jre

WORKDIR /app

COPY transfer-service/target/transfer-service-1.0.0.jar app.jar

ENTRYPOINT ["java", "-jar", "/app/app.jar"]