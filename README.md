# EarlPeek_BE

얼픽 백엔드 서버

## 개발 환경

- Java 21
- Spring Boot 4.2.1
- Gradle (Groovy DSL, Wrapper)
- Spring Web MVC / Validation
- Spring Data JPA / Flyway
- Swagger (springdoc-openapi)
- Spotless (Google Java Style)

## 로컬 실행

JDK 21 설치 후 프로젝트 루트에서 실행합니다.

```bash
./gradlew bootRun --args='--spring.profiles.active=local'
```

- 서버 상태 확인: http://localhost:8080/api/v1/health
- Swagger UI: http://localhost:8080/swagger-ui/index.html
- API 문서: http://localhost:8080/v3/api-docs

Swagger는 `local` 프로필에서만 활성화합니다. 운영 환경에서는 기본적으로 비활성화됩니다.

Flyway 마이그레이션은 `src/main/resources/db/migration/`에 관리합니다.
스키마 변경은 마이그레이션으로 적용하고, Hibernate는 스키마 검증만 수행합니다.

## 빌드 및 코드 포맷

```bash
./gradlew test
./gradlew spotlessApply
./gradlew spotlessCheck
./gradlew build
```

Windows에서는 `gradlew.bat`을 사용합니다.

## 패키지 구조

```text
com.eolpeek
├── EarlPeekApplication.java
├── global
│   ├── config
│   ├── security
│   ├── exception
│   ├── response
│   └── health
│       └── HealthController.java
└── domain
```

## 협업

- 일반 작업은 develop에서 분기, PR은 develop을 대상으로 생성
- 브랜치: `<type>/<이슈번호>-<작업명>`
- 커밋: `<type>: 변경 내용` (이슈 번호를 붙이지 않음)
- PR: `[TYPE] 작업명 (#이슈번호)`

## 코드 컨벤션

- Request / Response DTO를 분리하고 Entity를 직접 반환하지 않습니다.
- DTO는 record를 사용하고, 필요한 경우 mapper로 변환합니다.
- 예외 처리와 응답 구조는 UMC 워크북 기준으로 통일합니다.
- 시간은 UTC로 저장하고 표시 시 시간대를 변환합니다.
- REST API는 복수형 URI와 `/api/v1` prefix를 사용합니다.
- FE에 영향을 주는 API 변경은 사전에 공유합니다.

## 공통 응답 및 예외 처리

워크북 6주차 형식을 사용합니다.

- 성공: `ApiResponse.ok(message, result)`, `ApiResponse.created(message, result)`
- 실패: `isSuccess: false`, `code`, `message`, `result: null`
- HTTP 204는 응답 본문 없이 반환합니다.
- 도메인별 에러 코드는 `ErrorCode`를 구현하고 `BusinessException`으로 전달합니다.
- 입력 검증 및 데이터 제약 위반, 일반 HTTP 오류, 예상하지 못한 서버 오류는 전역 핸들러에서 처리합니다.
- 알 수 없는 예외의 상세 메시지는 클라이언트에 노출하지 않습니다.
