FROM maven:3.10.0-amazoncorretto-21-debian AS build
LABEL authors="abdelaziz"

WORKDIR /student-app-build

COPY config ./config

COPY pom.xml .

RUN mvn dependency:go-offline

COPY src ./src

RUN mvn package -DskipTests


FROM amazoncorretto:21

RUN dnf install -y nano && dnf clean all

WORKDIR /student-app

COPY --from=build student-app-build/target/*.war /student-app/wars/app.war

VOLUME ["/student-app/wars"]

EXPOSE 8080

CMD ["java", "-jar", "/student-app/wars/app.war"]