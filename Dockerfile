FROM eclipse-temurin:21-jdk
WORKDIR /app

COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw
COPY src ./src

RUN ./mvnw -DskipTests package

CMD ["sh", "-c", "java -Dserver.port=$PORT -jar target/*.jar"]
