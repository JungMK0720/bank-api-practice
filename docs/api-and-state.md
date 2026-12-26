# API 설계 및 주문 상태 머신

## 1. 엔드포인트 목록

### 원장·계좌 (`core-account`)
| 메서드·경로 | 하는 일 |
|---|---|
| `POST /api/v1/accounts` | 계좌 개설 |
| `GET /api/v1/accounts/{no}` | 계좌 조회 (예수금, 주문가능금액, 상태) |
| `POST /api/v1/accounts/{no}/deposits` | 입금 |
| `POST /api/v1/accounts/{no}/withdrawals` | 출금 |
| `GET /api/v1/accounts/{no}/entries` | 복식부기 원장 내역 조회 |

### 주문·운영 (`order`, `trader`)
| 메서드·경로 | 하는 일 |
|---|---|
| `POST /api/v1/orders` | 주문 요청 (`Idempotency-Key` 헤더 필수) |
| `GET /api/v1/orders/{id}` | 주문 상태 및 체결 내역 조회 |
| `POST /api/v1/orders/{id}/cancel` | 주문 취소 요청 |
| `POST /api/v1/trading/halt` | 매매 긴급 정지 |
| `GET /api/v1/reconciliations/{date}` | 일 마감 계좌 대사 결과 조회 |

## 2. 주문 상태 머신

```text
CREATED -> SENT -> ACCEPTED -> PARTIALLY_FILLED -> FILLED
             │         └-> CANCELED
             ├-> REJECTED
             └-> UNKNOWN -> (증권사 원주문 조회) -> ACCEPTED 또는 REJECTED
```

- **허용된 전이만 통과**: 이미 종결 상태(`FILLED`, `CANCELED`, `REJECTED`)에 도달한 주문은 다시 취소하거나 체결 수량을 덮어쓸 수 없습니다.
- **`UNKNOWN` 복구 원칙**: 증권사 요청 중 타임아웃·연결 끊김이 발생하면 실패로 간주하고 재주문하지 않습니다. `UNKNOWN` 상태로 저장한 뒤 증권사 주문 조회 API로 실제 접수 여부를 확인해 상태를 확정합니다.

## 3. 구현 전 확정할 API 결정 4가지

1. `POST /api/v1/orders`의 정상 접수 응답 코드는 `201 Created`인가, 비동기 처리 성격상 `202 Accepted`인가?
2. 같은 `Idempotency-Key`로 요청 본문(종목·수량·가격)이 다른 요청이 오면 어떤 상태 코드(`409 Conflict` vs `422`)와 에러 포맷을 반환할 것인가?
3. 취소 요청과 체결 통보가 동시에 도착했을 때 최종 상태와 예수금 정산을 어떻게 직렬화할 것인가?
4. 잔액 부족(도메인 규칙 위반)과 증권사 장애(외부 연동 실패)의 HTTP 상태 코드와 오류 응답 구분 기준은 무엇인가?
