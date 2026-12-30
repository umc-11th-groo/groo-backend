# 그루(GROO) 백엔드

병원 영수증을 모아 두고, 실비(실손의료보험)로 돌려받을 돈을 찾아주는 **병원비 영수증 지갑**의 백엔드입니다.

- 일반 개인 실비 2~5세대를 다룹니다.
- 청구는 그루 밖에서 하고, 그루는 '청구했어요' 표시만 저장합니다.
- 찾은 돈은 예상 금액입니다. 실제 지급액은 보험사 심사로 정해집니다.

## 기술 스택

| 영역 | 기술 | 상태 |
|---|---|---|
| 언어 · 프레임워크 | Java 21, Spring Boot 4.1.4 | 적용 |
| 빌드 | Gradle (Wrapper 포함) | 적용 |
| DB | PostgreSQL + pgvector, Spring Data JPA, Flyway | 예정 |
| 큐 · 캐시 | RabbitMQ, Redis | 예정 |
| AI 서버 | Python, FastAPI | 예정 |

## 시작하기

JDK 21이 필요합니다. 지금은 Docker 없이 실행됩니다.

```bash
git clone https://github.com/umc-11th-groo/groo-backend.git
cd groo-backend/api
./gradlew bootRun
```

Windows PowerShell에서는 `./gradlew` 대신 `.\gradlew.bat`을 씁니다.

서버가 뜨면 http://localhost:8080/actuator/health 에서 `"status":"UP"`을 확인합니다.

## 자주 쓰는 명령어

`api` 폴더에서 실행합니다.

| 명령어 | 하는 일 |
|---|---|
| `./gradlew bootRun` | 서버 실행 |
| `./gradlew build` | 빌드와 전체 테스트 |
| `./gradlew test --tests '*클래스이름*'` | 테스트 하나만 실행 |

## 코드 구조

`api/src/main/java/com/groo` 아래를 도메인으로 나눕니다. 빈 폴더에는 `.gitkeep`이 있고, 첫 파일을 넣을 때 지웁니다.

| 패키지 | 하는 일 | 파트 |
|---|---|---|
| `global` | 공통 응답, 예외, 설정, 보안 | 공통 |
| `insurance` | 보험 등록 대화, 세대, 옵션 | A |
| `calculation` | 규칙표, 규칙 엔진, 다시 계산 | A |
| `receipt` | 영수증, 상세 영수증, 증권, OCR, 사진 | B |
| `visit` | 진료 나누기, 치료 답 | B |
| `user` | 로그인, 동의, 마이, 탈퇴 | C |
| `expense` | 홈, 월별 합계, 청구 표시 | C |
| `tree` | 나무, 나무 도감 | C |
| `chat` | 플로팅 그루 | C |
| `notification` | 알림, SSE | C |
| `ai` | 모델 게이트웨이, 마스킹, AI 실행 기록, 응답 검증 | B + C |

### 공통: `global`

여러 도메인이 함께 쓰는 코드만 둡니다. 특정 도메인의 규칙은 넣지 않습니다.

```
global/
├── response/
│   └── ApiResponse.java              # 공통 응답 형식
├── exception/
│   ├── ErrorCode.java                # 에러 코드와 HTTP 상태
│   ├── BusinessException.java        # 도메인에서 던지는 예외
│   └── GlobalExceptionHandler.java   # 예외를 공통 응답으로 변환
├── config/
│   ├── ClockConfig.java              # Asia/Seoul 기준 Clock
│   └── SwaggerConfig.java            # API 문서 설정
└── security/
    └── SecurityConfig.java           # 인증, 인가 설정
```

### 도메인: `tree`

```
tree/
├── controller/
│   └── TreeController.java           # GET /trees?year=2026 (나무 도감)
├── service/
│   └── TreeService.java              # 진료 정보를 받아 나무 상태를 모음
├── domain/
│   ├── TreeState.java                # 새싹, 나무, 완료했어요
│   ├── TreeStatePolicy.java          # 진료일, 청구 여부로 상태 계산
│   └── TreeSpecies.java              # 진료한 달별 나무 종류
└── dto/
    └── TreeCollectionResponse.java   # 나무 도감 응답
```

나무 상태는 DB에 저장하지 않고 조회할 때 계산하므로 `tree`에는 `entity`와 `repository`가 없습니다. 테이블이 있는 도메인은 두 폴더를 더합니다.

| 폴더 | 두는 것 |
|---|---|
| `controller` | 요청을 받고 응답을 돌려줌 |
| `service` | 기능 흐름, 트랜잭션 |
| `domain` | 상태값과 계산 규칙. DB와 외부 API를 쓰지 않음 |
| `entity` | JPA 엔티티 |
| `repository` | DB 조회와 저장 |
| `dto` | 요청과 응답 형식 |

다른 도메인의 `repository`는 직접 쓰지 않고, 그 도메인의 `service`나 이벤트를 거칩니다.

## 협업

- 작업 브랜치는 `dev`에서 만들고, PR도 `dev`로 보냅니다.
- 이슈 템플릿: [.github/ISSUE_TEMPLATE](.github/ISSUE_TEMPLATE)
- PR 템플릿: [.github/PULL_REQUEST_TEMPLATE.md](.github/PULL_REQUEST_TEMPLATE.md)
- `.env`, API 키, 실제 영수증과 개인정보는 커밋하지 않습니다.
