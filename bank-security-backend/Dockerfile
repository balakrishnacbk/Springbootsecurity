FROM eclipse-temurin:21-jre

WORKDIR /app

RUN addgroup --system bankapp && adduser --system --ingroup bankapp bankapp

COPY target/bank-security-backend-0.0.1-SNAPSHOT.jar app.jar

USER bankapp

EXPOSE 8080

ENV JAVA_OPTS=""
ENV SPRING_PROFILES_ACTIVE=docker

HEALTHCHECK --interval=30s --timeout=5s --start-period=40s --retries=3 \
  CMD ["java", "-cp", "app.jar", "-Dloader.main=com.enterprisebank.api.HealthCheck", "org.springframework.boot.loader.launch.PropertiesLauncher"]

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
