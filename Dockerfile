# Stage 1: Build
FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /app

# Copia os arquivos do projeto
COPY . .

# Da permissão de execução ao gradlew e gera o JAR
RUN chmod +x gradlew && ./gradlew bootJar --no-daemon -x test

# Stage 2: Runtime
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Copia o JAR gerado no Stage 1
COPY --from=build /app/build/libs/*.jar app.jar

# Define a porta padrão
EXPOSE 8080
ENV PORT=8080

CMD ["java", "-jar", "app.jar"]
