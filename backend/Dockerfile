# =============================================================
#  Image Docker du BACKEND (Spring Boot)
#  Le .jar est construit AVANT par Jenkins (./mvnw package)
#  Construction manuelle :
#     cd backend && ./mvnw clean package -DskipTests
#     docker build -t <user>/gestion-projets-backend:latest .
# =============================================================
FROM eclipse-temurin:17-jre

LABEL maintainer="Groupe DevOps 4SSA13" \
      description="API REST GestionDeProjet (Spring Boot)"

WORKDIR /app

# Utilisateur non-root (bonne pratique sécurité)
RUN groupadd --system spring && useradd --system --gid spring spring

COPY target/gestion-projets-backend.jar app.jar
RUN chown spring:spring app.jar
USER spring

EXPOSE 8080

# Options JVM adaptées aux conteneurs
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75.0"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
