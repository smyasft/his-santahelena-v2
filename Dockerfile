# Imagen para desplegar el HIS en Render (o cualquier servicio que acepte Docker).
# Etapa 1: compila el proyecto con Maven.
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src ./src
RUN mvn -q -B clean package -DskipTests

# Etapa 2: imagen liviana solo con Java para ejecutar.
FROM eclipse-temurin:17-jre
WORKDIR /app
ENV TZ=America/Bogota
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
# Render entrega el puerto en la variable PORT; la aplicación la lee en application.properties.
ENTRYPOINT ["java", "-Xmx384m", "-jar", "app.jar"]
