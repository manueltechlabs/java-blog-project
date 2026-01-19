FROM maven:3.9.8-eclipse-temurin-21 AS build
# Receive build argument
ARG MYSQL_HOST
ARG PASSWORD_TOKEN_RESET_TIMEOUT_MINUTES
ARG SERVER_PORT
ARG MYSQL_PORT
ARG SITE_DOMAIN
# Make it available in build
ENV MYSQL_HOST=$MYSQL_HOST
ENV PASSWORD_TOKEN_RESET_TIMEOUT_MINUTES=$PASSWORD_TOKEN_RESET_TIMEOUT_MINUTES
ENV SERVER_PORT=$SERVER_PORT
ENV MYSQL_PORT=$MYSQL_PORT
ENV SITE_DOMAIN=$SITE_DOMAIN
COPY . .
RUN --mount=type=secret,id=mysql_user \
    --mount=type=secret,id=mysql_password \
    --mount=type=secret,id=mysql_database \
    --mount=type=secret,id=mysql_root_password \
    --mount=type=secret,id=mail_user \
    --mount=type=secret,id=mail_password \
    MYSQL_USER=$(cat /run/secrets/mysql_user) \
    MYSQL_PASSWORD=$(cat /run/secrets/mysql_password) \
    MYSQL_DATABASE=$(cat /run/secrets/mysql_database) \
    MYSQL_ROOT_PASSWORD=$(cat /run/secrets/mysql_root_password) \
    MAIL_USER=$(cat /run/secrets/mail_user) \
    MAIL_PASSWORD=$(cat /run/secrets/mail_password)\
    mvn clean package && \
    mv target/*.jar target/app.jar

FROM eclipse-temurin:21-jdk
COPY --from=build target/app.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]