# CardDemo Cloud

AWS CardDemo(COBOL / CICS / VSAM のクレジットカード基幹アプリ)を、**Spring Boot 3 + Aurora PostgreSQL** の AWS クラウドネイティブ構成へモダナイズした一式です。オンライン(CICS BMS)機能とバッチ(JCL)機能の双方を、単一の Spring Boot サービスとして再実装しています。

---

## アーキテクチャ

```
                      ┌─────────────────────────────────────────────┐
   Client / SPA ──►   │  ALB  ─►  ECS/Fargate (Spring Boot 3)        │
   (JWT Bearer)       │            ├─ REST API (online = CICS相当)   │
                      │            ├─ Spring Batch (batch = JCL相当)  │
                      │            └─ Flyway (起動時スキーマ適用)      │
                      └───────────────┬─────────────────────────────┘
                                      │ JDBC (HikariCP)
                              ┌───────▼────────┐
                              │ Aurora         │   VSAM 各ファイル →
                              │ PostgreSQL     │   リレーショナルテーブル
                              └────────────────┘
   Secrets Manager / SSM ──► (DB資格情報・JWT秘密鍵を環境変数で注入)
```

| レイヤ | 採用技術 | 旧資産との対応 |
|---|---|---|
| API | Spring MVC (REST) | CICS オンライン(BMS マップ) |
| 認証 | Spring Security + JWT (HS256) | COSGN00C サインオン + 擬似会話 |
| 永続化 | Spring Data JPA / Hibernate | VSAM KSDS / レコード I/O |
| スキーマ管理 | Flyway | IDCAMS DEFINE / DDL |
| バッチ | Spring Batch (Tasklet) | JCL + COBOL バッチ |
| 採番 | PostgreSQL シーケンス | 順番キー採番 |
| ドキュメント | springdoc-openapi (Swagger UI) | — |

---

## 旧 COBOL プログラム → エンドポイント対応

### オンライン(CICS)

| COBOL | 機能 | エンドポイント |
|---|---|---|
| COSGN00C | サインオン | `POST /api/auth/login` |
| COACTVWC | 口座照会 | `GET /api/accounts/{acctId}` |
| COACTUPC | 口座更新 | `PUT /api/accounts/{acctId}` |
| COCRDLIC | カード一覧 | `GET /api/cards?acctId=` |
| COCRDSLC | カード照会 | `GET /api/cards/{cardNum}` |
| COCRDUPC | カード更新 | `PUT /api/cards/{cardNum}` |
| COTRN00C | 取引一覧 | `GET /api/transactions?cardNum=` |
| COTRN01C | 取引照会 | `GET /api/transactions/{tranId}` |
| COTRN02C | 取引追加 | `POST /api/transactions` |
| COBIL00C | 料金支払 | `POST /api/accounts/{acctId}/bill-payment` |
| CORPT00C | 取引レポート | `GET /api/reports/transactions?from=&to=` |
| COUSR00-03C | ユーザ管理(管理者) | `GET/POST/PUT/DELETE /api/users` |

### バッチ(JCL)

| COBOL | 機能 | エンドポイント | サービス実装 |
|---|---|---|---|
| CBACT04C | 利息計算 | `POST /api/batch/interest-calculation` | `InterestCalculationService` |
| CBTRN02C | 取引転記 | `POST /api/batch/transaction-posting` | `TransactionPostingService` |

---

## ⭐ CBACT04C 利息計算 — コントロールブレイク欠陥の修正

本実装の `InterestCalculationService` は、AWS CardDemo の `CBACT04C` を忠実に再現しつつ、
**Claude Fable 5 による検証で検出した潜在不具合を修正済み**です。

- **欠陥**:オリジナルの `CBACT04C` では、口座ブレイク時の利息転記が EOF 到達時に
  到達不能となる `ELSE` 分岐に置かれており、**最終口座の累計利息が転記されない**。
- **修正**:読み込みループ終了後に最終口座を明示的にフラッシュ(`flushAccount`)し、
  すべての口座が漏れなく一度ずつ転記されることを保証。

シードデータでの期待値(`balance × rate ÷ 1200`, HALF_UP 2桁):

| 口座 | グループ | 計算 | 月次利息 |
|---|---|---|---|
| 10000000011 | GOLD | 1000×12/1200 + 500×15/1200 | **16.25** |
| 10000000012 | DEFAULT | 2000×19.99/1200 | **33.32** |
| 10000000013 | GOLD(**最終口座**) | 3000×12/1200 | **30.00** |

最終口座 `…013` の **30.00** が正しく転記される点が、旧バグとの差分です。
この不変条件は `InterestCalculationServiceTest` で固定化しています。

---

## ローカル実行

### 方法 A:Docker Compose(最も簡単)

```bash
docker compose up --build
```

- PostgreSQL と アプリを起動し、Flyway が起動時にスキーマ + シードを適用します。
- Swagger UI: http://localhost:8080/swagger-ui.html

### 方法 B:Maven(別途 PostgreSQL を用意)

```bash
createdb carddemo            # DB_URL/DB_USER/DB_PASSWORD は環境変数で上書き可
mvn spring-boot:run
```

> 注意:本リポジトリは Maven Central へのアクセスが必要なため、生成環境では
> コンパイル検証を行えていません。ローカルでの初回ビルド時に依存解決が走ります。

---

## デモ手順

```bash
# 1) サインオン(管理者)
TOKEN=$(curl -s -X POST localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"userId":"ADMIN001","password":"Admin123"}' | jq -r .token)

# 2) 口座照会
curl -s localhost:8080/api/accounts/10000000011 -H "Authorization: Bearer $TOKEN" | jq

# 3) 利息計算バッチ(CBACT04C)
curl -s -X POST localhost:8080/api/batch/interest-calculation \
  -H "Authorization: Bearer $TOKEN" | jq
#   => summary に accountsProcessed=3, interestTransactionsPosted=3 が返る

# 4) 取引転記バッチ(CBTRN02C)— 未転記の1件が転記される
curl -s -X POST localhost:8080/api/batch/transaction-posting \
  -H "Authorization: Bearer $TOKEN" | jq
```

### デモ用ログイン

| ユーザID | パスワード | 種別 |
|---|---|---|
| `ADMIN001` | `Admin123` | 管理者(A) |
| `USER0001` | `User1234` | 一般(U) |

> 一般ユーザは `/api/users/**` と `/api/batch/**` にアクセスできません(管理者のみ)。

---

## テスト

```bash
mvn test
```

`InterestCalculationServiceTest` が、最終口座を含む全口座への利息転記
(コントロールブレイク修正)を検証します。

---

## AWS への展開メモ

- **コンテナ**:`Dockerfile`(マルチステージ)で `eclipse-temurin:17-jre` の実行イメージを生成 → ECR push → **ECS/Fargate**。
- **DB**:**Aurora PostgreSQL**。ライタエンドポイントを `DB_URL` に設定。
- **シークレット**:`DB_USER` / `DB_PASSWORD` / `JWT_SECRET` を **Secrets Manager / SSM** からタスク定義の環境変数として注入(`application-aws.yml`、`SPRING_PROFILES_ACTIVE=aws`)。
- **ヘルスチェック**:ALB ターゲットグループに `/actuator/health/readiness`、コンテナに `/actuator/health/liveness`。
- **スキーマ**:Flyway がアプリ起動時に適用。マイグレーションは `src/main/resources/db/migration`。
- **スケール時の注意**:複数タスクで同一バッチを多重起動しないよう、`/api/batch/**` は管理操作として制御するか、EventBridge Scheduler + 単一実行制御(ジョブ多重起動防止)を推奨。

---

## ディレクトリ構成

```
carddemo-cloud/
├── pom.xml
├── Dockerfile / docker-compose.yml
├── src/main/java/com/accenture/carddemo/
│   ├── domain/        … エンティティ(VSAM/コピーブック対応)
│   ├── repository/    … Spring Data JPA
│   ├── dto/           … API入出力(record)
│   ├── service/       … 業務ロジック(オンライン)
│   ├── batch/         … 利息計算/取引転記(CBACT04C/CBTRN02C)
│   ├── controller/    … REST + バッチ起動
│   ├── security/      … JWT 認証
│   ├── config/        … Security / OpenAPI / Batch
│   └── exception/     … 例外ハンドリング
├── src/main/resources/
│   ├── application.yml / application-aws.yml
│   └── db/migration/  … Flyway(V1 schema / V2 seed)
└── src/test/java/…    … 利息計算の検証テスト
```
