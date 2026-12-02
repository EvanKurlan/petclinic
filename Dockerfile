FROM eclipse-temurin:11-jre-jammy

WORKDIR /app

COPY target/spring-petclinic-rest-2.1.5.jar petclinic.jar

EXPOSE 9966

ENTRYPOINT ["java", "-jar", "petclinic.jar"]