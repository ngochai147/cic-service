# ─── Tầng build ───────────────────────────────────────────────────────────────
FROM eclipse-temurin:21-jdk AS build

WORKDIR /app

# Copy phần khai báo phụ thuộc trước để Docker cache được lớp tải thư viện: sửa mã
# nguồn thì không phải tải lại toàn bộ dependency.
COPY gradle gradle
COPY gradlew settings.gradle build.gradle ./
RUN chmod +x gradlew && ./gradlew --no-daemon dependencies --quiet || true

COPY src src
RUN ./gradlew --no-daemon bootJar -x test

# ─── Tầng runtime ─────────────────────────────────────────────────────────────
FROM eclipse-temurin:21-jre

WORKDIR /app

# Không chạy bằng root
RUN useradd --create-home --shell /bin/false cic
USER cic

COPY --from=build --chown=cic:cic /app/build/libs/*.jar app.jar

EXPOSE 8082

ENV JAVA_OPTS="-XX:MaxRAMPercentage=75"

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
