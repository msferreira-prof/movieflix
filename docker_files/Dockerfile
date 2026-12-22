FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
COPY src ./src
RUN set -eu; \
    for attempt in 1 2 3; do \
      log_file="$(mktemp)"; \
      if mvn -q -B -U package -DskipTests >"$log_file" 2>&1; then \
        cat "$log_file"; \
        rm -f "$log_file"; \
        exit 0; \
      fi; \
      cat "$log_file" >&2; \
      if ! grep -q 'status code: 429' "$log_file"; then \
        rm -f "$log_file"; \
        exit 1; \
      fi; \
      rm -f "$log_file"; \
      if [ "$attempt" -eq 3 ]; then \
        echo "Maven Central returned HTTP 429 after 3 attempts." >&2; \
        exit 1; \
      fi; \
      delay=$((attempt * 30)); \
      echo "Maven Central rate limited dependency downloads; retrying in ${delay}s (attempt $((attempt + 1))/3)." >&2; \
      sleep "$delay"; \
    done

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /workspace/target/movieflix-0.0.1-SNAPSHOT.jar movieflix.jar
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "movieflix.jar"]
