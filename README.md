# bank-api-practice

금융 백엔드 학습용 은행 시스템 실습. 계층을 하나씩 직접 구현하며 원리를 익힌다.

## 은행 시스템 구성과 진행 순서

| 순서 | 구분 | 하는 일 | 만들 것 |
|---|---|---|---|
| 1 | 계정계 | 돈이 실제로 움직이는 핵심 | 계좌, 복식부기 원장, 입출금·이체, 동시성 제어, 중복 요청 방지 |
| 2 | 채널계 | 고객 요청을 받는 입구 | 인터넷뱅킹 REST API, 인증, 요청 검증 |
| 3 | 대외계 | 다른 은행·결제망과 연결 | 가짜 결제망 서버, 고정길이 전문 TCP 송수신, 지연·재시도 |
| 4 | 배치 | 하루 마감 처리 | 이자 계산(COBOL 또는 Pro*C 맛보기), 정산 |
| 5 | 정보계 | 분석·보고용 데이터 | 거래 이벤트 수집, 일별 통계, 원장·잔액 대사 |

## 기술 스택

- Java 21, Spring Boot 4.1.2, Gradle 멀티모듈
- PostgreSQL 17(docker compose), Flyway, JPA(`ddl-auto=validate`)

## 실행

```
docker compose up -d
./gradlew :core-account:bootRun
```

## 과제 1: 계좌 개설과 조회

### 만들 것

1. `core-account/src/main/resources/db/migration/V1__init.sql` — `account` 테이블(id, 계좌번호, 예금주, 잔액, 상태, 생성시각)
2. `Account` 엔티티와 `AccountRepository`
3. API
   - `POST /api/v1/accounts` — 계좌 개설(예금주 이름) → 201, 계좌번호
   - `GET /api/v1/accounts/{accountNumber}` — 계좌 조회(잔액·상태)

### 코드 쓰기 전에 답해 볼 질문

- 금액을 `double`로 두면 왜 안 될까? `long`과 `BigDecimal` 중엔 무엇을 고를까?
- 잔액이 음수가 되면 안 된다는 규칙을 코드에서만 막으면 충분할까, DB에서도 막아야 할까?
- 계좌번호를 그대로 PK로 쓰지 않고 따로 id를 두는 이유는?
- 테이블을 JPA 자동 생성(`ddl-auto=create`) 대신 Flyway로 직접 쓰는 이유는?

### 다음 과제 미리보기

- 과제 2: 입금·출금과 복식부기 원장(거래 하나 = 차변 합계와 대변 합계가 같음)
- 과제 3: 이체와 동시성(같은 계좌에 동시 요청, 락 순서와 교착)
- 과제 4: 중복 요청 방지(`Idempotency-Key`)
