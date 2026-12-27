FROM eclipse-temurin:17-jdk As build
WORKDIR /app
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN sed -i 's/\r$//' mvnw && chmod +x mvnw
RUN ./mvnw -B dependency:go-offline
COPY src ./src
RUN ./mvnw -B package -DskipTests

#Stage 2: run the jar on small Java image

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/interview-coach-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java","-jar", "app.jar"]

