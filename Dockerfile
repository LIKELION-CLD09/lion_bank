# 1. React 빌드
FROM node:22-bookworm-slim AS frontend-build

WORKDIR /frontend

COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci

COPY frontend/ ./
RUN npm run build


# 2. Spring Boot 빌드
FROM eclipse-temurin:21-jdk-noble AS backend-build

WORKDIR /app

COPY gradlew build.gradle settings.gradle ./
COPY gradle/ ./gradle/
COPY src/ ./src/

# React 빌드 결과를 Gradle이 참조하는 위치에 배치
COPY --from=frontend-build /frontend/build/ ./frontend/build/

# Windows 줄바꿈을 Linux 줄바꿈으로 변환
RUN sed -i 's/\r$//' gradlew

# React는 앞 단계에서 빌드했으므로 Gradle의 npm 실행은 제외
RUN sh ./gradlew --no-daemon bootJar \
    -x buildReact \
    -x installReact

# 실행할 JAR의 이름을 고정
RUN cp build/libs/*.jar /app/app.jar


# 3. 최종 실행 이미지
FROM eclipse-temurin:21-jre-noble

WORKDIR /app

# 일반 사용자로 앱 실행
RUN groupadd --system app \
    && useradd --system --gid app app

COPY --from=backend-build --chown=app:app /app/app.jar ./app.jar

USER app

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]