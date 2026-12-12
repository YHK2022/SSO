# Build stage
FROM dev.registry.go.tz/eclipse-temurin:25-jdk-noble AS build
WORKDIR /build
COPY . .
RUN ./mvnw clean package -B -DskipTests


# Maven settings (Artifactory repo for private deps, e.g. govesb, internal-packages, etc)
COPY .m2/settings.xml /root/.m2/settings.xml

# Cache dependencies first
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN ./mvnw -B -s /root/.m2/settings.xml dependency:go-offline

# Build the application
COPY src/ src/
RUN ./mvnw -B -s /root/.m2/settings.xml clean package -DskipTests

# Runtime stage
FROM dev.registry.go.tz/eclipse-temurin:25-jre-noble

WORKDIR /app

# Change Time-Zone
RUN DEBIAN_FRONTEND=noninteractive TZ=Africa/Dar_es_Salaam apt-get -y install tzdata
# Clean APK cache
RUN rm -rf /var/cache/apk/*

#Application
#COPY --from=build /build/target/*.jar app.jar
ADD target/*.jar app.jar

ENTRYPOINT [ "sh", "-c", "java -jar /app/app.jar" ]
