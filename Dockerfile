# A Dockerfile is a recipe for an IMAGE (a frozen filesystem + start command).
# Each instruction makes a cached layer; Docker rebuilds from the first changed line.
# JS analogy: build in one image, ship only the "dist/" output.

# ---------- Stage 1: build the jar ----------

# Start from an image with JDK 21 (compiler + tools). "AS build" names the stage
# so stage 2 can copy files out of it.
FROM eclipse-temurin:21-jdk AS build

# Like `cd /app` (creates the folder if missing).
WORKDIR /app

# Copy the Maven wrapper and pom from your machine into the image.
COPY .mvn .mvn
COPY mvnw pom.xml ./

# sed strips Windows \r line endings (otherwise "bad interpreter" on Linux);
# chmod makes the script executable.
RUN sed -i 's/\r$//' mvnw && chmod +x mvnw

# Cache trick: only pom.xml is copied so far, so this slow download layer is
# reused until the pom changes (like copying package.json before `npm ci`).
# -B = batch mode, cleaner logs.
RUN ./mvnw -B dependency:go-offline

# Now copy the source and build target/*.jar.
# Tests are skipped because they would try to reach the database.
COPY src src
RUN ./mvnw -B clean package -DskipTests

# ---------- Stage 2: the runtime image ----------

# Fresh start with a JRE only (smaller, no compiler). Everything from stage 1 is
# thrown away except what we copy over below.
FROM eclipse-temurin:21-jre
WORKDIR /app

# Run as a non-root user so a compromised app doesn't get root in the container.
RUN useradd --system --no-create-home appuser

# Copy only the finished jar out of the "build" stage.
COPY --from=build /app/target/*.jar app.jar
USER appuser

# Documentation only: the app listens on 8080. It does not publish the port;
# that happens with `-p` at run time (or Render does it).
EXPOSE 8080

# Command run when the container starts (JSON form = Java is the main process,
# so it receives stop signals and shuts down gracefully).
# MaxRAMPercentage=70 lets the JVM use up to 70% of the container's memory limit
# (Render free = 512 MB), leaving room for threads and metaspace.
# Secrets (DB_URL, DB_PASSWORD, JWT_SECRET) are NOT here: they arrive as
# environment variables at run time.
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=70", "-jar", "app.jar"]
