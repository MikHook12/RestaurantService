FROM bellsoft/liberica-runtime-container:jre-21-glibc

WORKDIR /app

COPY target/waiter-service-0.0.1-SNAPSHOT.jar waiter-service-app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "waiter-service-app.jar"]