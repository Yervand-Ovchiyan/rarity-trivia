# Stage one: build the jar with the full JDK.
FROM eclipse-temurin:25-jdk AS build
WORKDIR /app
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw
COPY src/ src/
RUN ./mvnw -B package -DskipTests

# Stage two: run the jar on a smaller image that only has the JRE.
FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /app/target/rarity-trivia-*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
