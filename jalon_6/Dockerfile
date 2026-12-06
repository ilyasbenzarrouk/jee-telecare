FROM eclipse-temurin:17-jre-jammy
WORKDIR /opt/telecare
ARG MODULE
COPY ${MODULE}/target/*.jar /opt/telecare/service.jar
ENV JAVA_TOOL_OPTIONS="-XX:ActiveProcessorCount=2 -Xms48m -Xmx240m"
ENTRYPOINT ["java","-jar","/opt/telecare/service.jar"]
