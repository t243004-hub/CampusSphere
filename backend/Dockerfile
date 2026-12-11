# Build the Spring Boot API with Java 26 and Maven.
FROM eclipse-temurin:26-jdk-noble AS build
WORKDIR /workspace

RUN apt-get update \
    && apt-get install -y --no-install-recommends maven \
    && rm -rf /var/lib/apt/lists/*

COPY pom.xml ./
COPY src ./src
RUN mvn -B -ntp -DskipTests package

# Run with a smaller Java 26 runtime image.
FROM eclipse-temurin:26-jre-noble AS runtime
WORKDIR /app

ENV JAVA_TOOL_OPTIONS="-XX:+UseSerialGC -XX:ActiveProcessorCount=1 -XX:MaxRAMPercentage=60.0 -XX:MaxMetaspaceSize=128m"
COPY --from=build --chown=10001:10001 /workspace/target/campussphere-api-0.2.0-SNAPSHOT.jar /app/campussphere.jar

USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/campussphere.jar"]
