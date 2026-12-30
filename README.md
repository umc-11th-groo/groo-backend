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

## 협업

- 작업 브랜치는 `dev`에서 만들고, PR도 `dev`로 보냅니다.
- 이슈 템플릿: [.github/ISSUE_TEMPLATE](.github/ISSUE_TEMPLATE)
- PR 템플릿: [.github/PULL_REQUEST_TEMPLATE.md](.github/PULL_REQUEST_TEMPLATE.md)
- `.env`, API 키, 실제 영수증과 개인정보는 커밋하지 않습니다.
