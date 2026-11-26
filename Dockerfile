FROM maven:3.9.8-eclipse-temurin-21 AS build

COPY . .
RUN mvn clean package -DskipTests && \
# RUN mvn clean package && \
    mv target/*.jar target/app.jar

FROM eclipse-temurin:21-jdk
COPY --from=build target/app.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]