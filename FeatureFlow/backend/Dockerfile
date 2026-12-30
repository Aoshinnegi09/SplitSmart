FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /src
COPY .mvn .mvn
COPY mvnw pom.xml ./
COPY src src
ENV MAVEN_OPTS="-Xmx160m -XX:ActiveProcessorCount=2"
RUN sh mvnw -B -DskipTests package
FROM eclipse-temurin:21-jre-alpine
RUN apk --no-cache upgrade
WORKDIR /app
COPY --from=build /src/target/featureflow-1.0.0.jar app.jar
USER 10001
ENV SERVER_ADDRESS=0.0.0.0
ENTRYPOINT ["java","-XX:MaxRAMPercentage=55","-jar","app.jar"]

