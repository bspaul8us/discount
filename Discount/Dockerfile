FROM eclipse-temurin:21-jdk-jammy
ARG APP_VERSION=1.1.0
# Use this version in the container
LABEL version=${APP_VERSION}
EXPOSE 8089
WORKDIR /app
ARG JAR_FILE="target/discount-0.0.1-SNAPSHOT.jar"
#COPY "C:/BackUpFromHP/OnlyDDrive/DH/tracfone-data-helper/target/docker-data-helper.jar" /app/docker-data-helper.jar
COPY $JAR_FILE /app
#ENTRYPOINT ["java", "-javaagent:/app/discount-0.0.1-SNAPSHOT.jar","-jar","/app/discount-0.0.1-SNAPSHOT.jar"]
ENTRYPOINT ["java", "-jar","/app/discount-0.0.1-SNAPSHOT.jar"]

# build docker image
#mvn clean package
#docker build -t bspaul/discount_app:latest .
#docker build -t discount_app:1.0.0 .
#docker tag discount_app:1.0.0 discount_app:latest
#docker build -t discount_app .
#docker images
#docker ps
#docker stop <container-id>
#docker build --build-arg APP_VERSION=1.1.0 -t discount_app:1.1.0 .
#docker build -t discount_app:1.1.0 .
#docker run -p 8089:8089 my-spring-boot-app:1.1.0







