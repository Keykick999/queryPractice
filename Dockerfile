# 1. Java 17 베이스 이미지
FROM openjdk:17-jdk-alpine

# 2. 컨테이너 내부 작업 디렉토리
WORKDIR /app

# 3. 빌드된 jar 파일 복사
COPY build/libs/queryDslPractice-0.0.1-SNAPSHOT.jar app.jar

# 4. 컨테이너 외부로 포트 개방
EXPOSE 8081

# 5. 컨테이너 시작 시 실행 명령
ENTRYPOINT ["java","-jar","app.jar"]