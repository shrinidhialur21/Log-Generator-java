FROM eclipse-temurin:17-jdk-alpine

WORKDIR /app
COPY LogGenerator.java .

RUN javac LogGenerator.java

EXPOSE 8080
CMD ["java", "LogGenerator"]`