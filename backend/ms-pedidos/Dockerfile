# Imagen de ms-pedidos: usa el .jar que genera "mvnw clean package"
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/*.jar app.jar
EXPOSE 9004
ENTRYPOINT ["java", "-jar", "app.jar"]
