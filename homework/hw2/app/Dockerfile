FROM maven:3.9-eclipse-temurin-21 AS compile
WORKDIR /workspace
COPY pom.xml ./
RUN mvn -B dependency:go-offline
COPY src ./src
RUN mvn -B clean package -DskipTests

FROM eclipse-temurin:21-jre
ARG VERSION=dev
ENV APP_VERSION=${VERSION}
WORKDIR /opt/service
COPY --from=compile /workspace/target/greeting-service.jar ./service.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/opt/service/service.jar"]
