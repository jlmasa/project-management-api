FROM eclipse-temurin:21-jdk AS build
WORKDIR /build
COPY pom.xml .
COPY .mvn/ .mvn/
COPY mvnw .
RUN chmod +x mvnw && ./mvnw -q dependency:go-offline
COPY src/ src/
RUN ./mvnw -q -DskipTests clean package

FROM eclipse-temurin:21-jre AS runtime

RUN useradd --no-create-home --shell /usr/sbin/nologin pmsapp
WORKDIR /app
COPY --from=build /build/target/*.jar app.jar
RUN mkdir -p /data/uploads && chown -R pmsapp:pmsapp /app /data
USER pmsapp
EXPOSE 8080
HEALTHCHECK --interval=15s --timeout=3s --start-period=30s --retries=5 \
CMD wget -qO- http://localhost:8080/actuator/health | grep -q '"status":"UP"' || exit 1
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
