# Use an official Maven image as the base image
FROM eclipse-temurin:21-jdk  AS build
# Set the working directory in the container
WORKDIR /app
# Copy the pom.xml and the project files to the container
COPY pom.xml .
COPY mvnw ./mvnw
COPY mvnw.cmd ./mvnw.cmd
COPY .mvn ./.mvn
COPY .git ./.git
COPY src ./src

# clean up the file (depend of system)
RUN sed -i 's/\r$//' ./mvnw

# Build the application using Maven
RUN chmod +x ./mvnw
RUN ./mvnw package -DskipTests

# Use an official OpenJDK image as the base image
FROM eclipse-temurin:21-jre

COPY --from=build /app/target/*.jar /muse-chat.jar

ENTRYPOINT ["java", "-jar", "/muse-chat.jar"]