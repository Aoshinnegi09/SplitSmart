FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /src
COPY pom.xml .
COPY src src
RUN --mount=type=cache,target=/root/.m2 MAVEN_OPTS="-Xmx192m -XX:ActiveProcessorCount=2" mvn -B -ntp package
FROM eclipse-temurin:21-jre
COPY --from=build /src/target/splitsmart-1.0.0.jar /app.jar
USER 10001
ENTRYPOINT ["java","-Xmx208m","-XX:ActiveProcessorCount=2","-jar","/app.jar"]