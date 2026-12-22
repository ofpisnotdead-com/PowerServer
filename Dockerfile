FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /build
COPY src ./src
RUN mkdir classes \
 && find src/main/java -name '*.java' > sources.txt \
 && javac -nowarn -d classes @sources.txt \
 && jar --create --file PowerServer.jar --main-class de.poweruser.powerserver.main.Main -C classes .

FROM eclipse-temurin:21-jre-alpine
RUN adduser -D -H -u 1000 powerserver \
 && mkdir /data \
 && chown powerserver /data
COPY --from=build /build/PowerServer.jar /app/PowerServer.jar
COPY --chown=powerserver settings.cfg /data/settings.cfg
USER 1000:1000
WORKDIR /data
EXPOSE 27900/udp 28900/tcp
CMD ["java", "-Djava.awt.headless=true", "-jar", "/app/PowerServer.jar", "-nogui"]
