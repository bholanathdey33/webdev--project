FROM maven:3.10-eclipse-temurin-25 AS build
WORKDIR /app
COPY pom.xml .
COPY database ./database
COPY src ./src
RUN mvn clean package -DskipTests

FROM tomcat:10.1-jre25-temurin
COPY server.xml /usr/local/tomcat/conf/server.xml
COPY docker-entrypoint.sh /usr/local/tomcat/bin/render-entrypoint.sh
COPY --from=build /app/target/hotel-booking.war /usr/local/tomcat/webapps/ROOT.war
EXPOSE 10000
CMD ["sh", "/usr/local/tomcat/bin/render-entrypoint.sh"]
