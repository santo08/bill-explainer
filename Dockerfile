FROM eclipse-temurin:17-jdk AS build
WORKDIR /src
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -B -q dependency:go-offline
COPY src src
RUN ./mvnw -B -q package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
RUN useradd --system app
USER app
COPY --from=build /src/target/*.jar app.jar
EXPOSE 8083
# Pass the key at run time: docker run -e ANTHROPIC_API_KEY ...
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
