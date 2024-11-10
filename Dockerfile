FROM openjdk:8
EXPOSE 8083
ADD ./target/ski.jar ski.jar
ENTRYPOINT ["java","-jar","/ski.jar"]
