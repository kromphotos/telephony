FROM eclipse-temurin:8-jdk-jammy AS build

RUN apt-get update \
    && apt-get install -y --no-install-recommends ant \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /app
COPY build.xml .
COPY lib ./lib
COPY src ./src
COPY resource/mybatis-config.xml ./resource/
COPY resource/mapper ./resource/mapper
COPY resource/WEB-INF ./resource/WEB-INF
COPY resource/Telephony.html ./resource/
COPY resource/db-docker.properties ./resource/db.properties

RUN ant war

FROM tomcat:9.0-jdk17-temurin-jammy
COPY --from=build /app/Telephony.war /usr/local/tomcat/webapps/ROOT.war