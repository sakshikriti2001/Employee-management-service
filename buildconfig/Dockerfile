FROM maven:3.8.4-openjdk-11 as build
RUN mkdir -p /opt/application/

COPY pom.xml /opt/application/
#COPY src /opt/application/src
COPY core-service /opt/application/core-service
COPY employee-service /opt/application/employee-service

RUN mvn -f /opt/application/pom.xml clean install

FROM 618187721717.dkr.ecr.us-east-1.amazonaws.com/baseline-repository:openjdk-11-golden-image

#Deploy code
RUN mkdir -p /opt/application/
#COPY --from=build /opt/application/target/*.jar /opt/application/employee-service.jar
COPY --from=build /opt/application/employee-service/target/*.jar /opt/application/employee-service.jar

#Enter code directory
WORKDIR /opt/application/

#Start service
ENTRYPOINT ["java","-jar","employee-service.jar"]
#CMD java -jar employee-service.jar"