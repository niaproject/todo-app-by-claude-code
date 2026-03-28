# TODO アプリ

ユーザー認証付きのTODO管理アプリケーション。バックエンド (Spring Boot) とフロントエンド (Vue 3) で構成されています。

## 技術スタック

| レイヤー | 技術 |
|---|---|
| バックエンド | Spring Boot 3.2 / Spring Security / Spring Data JPA |
| データベース | H2 (開発) |
| DBマイグレーション | Flyway |
| フロントエンド | Vue 3 + TypeScript + Vite |
| UIフレームワーク | Tailwind CSS + shadcn/ui |
| 認証 | JWT (アクセストークン + リフレッシュトークン) |

## 必要な環境

- Java 21
- Node.js 18+
- Gradle (Wrapper 同梱)

## 起動方法

### バックエンド

```bash
./gradlew bootRun --args='--spring.profiles.active=dev'
```

起動後: http://localhost:8080

### フロントエンド

```bash
cd frontend
npm install
npm run dev
```

起動後: http://localhost:5173

## APIエンドポイント

| メソッド | パス | 説明 |
|---|---|---|
| `POST` | `/api/auth/register` | ユーザー登録 |
| `POST` | `/api/auth/login` | ログイン・JWT発行 |
| `POST` | `/api/auth/refresh` | アクセストークン再発行 |
| `POST` | `/api/auth/logout` | ログアウト |
| `GET` | `/api/todos` | TODO一覧取得 |
| `POST` | `/api/todos` | TODO作成 |
| `GET` | `/api/todos/{id}` | TODO詳細取得 |
| `PUT` | `/api/todos/{id}` | TODO更新 |
| `DELETE` | `/api/todos/{id}` | TODO削除 |
| `PATCH` | `/api/todos/{id}/complete` | 完了状態トグル |

## プロジェクト構成

```
.
├── src/                        # バックエンド (Spring Boot)
│   ├── main/java/com/example/app/
│   │   ├── controller/         # REST コントローラー
│   │   ├── service/            # ビジネスロジック
│   │   ├── repository/         # データアクセス
│   │   ├── entity/             # JPA エンティティ
│   │   ├── dto/                # リクエスト・レスポンス DTO
│   │   ├── config/             # 設定クラス (Security, JWT)
│   │   └── exception/          # 例外ハンドリング
│   └── main/resources/
│       ├── application.yml     # 共通設定
│       ├── application-dev.yml # 開発環境設定
│       └── db/migration/       # Flyway マイグレーション
├── frontend/                   # フロントエンド (Vue 3)
│   └── src/
│       ├── views/              # ページコンポーネント
│       ├── components/         # 共通コンポーネント
│       ├── stores/             # Pinia ストア
│       ├── api/                # APIクライアント
│       └── router/             # ルーティング
├── build.gradle
├── settings.gradle
└── REQUIREMENTS.md
```

## 主なコマンド

```bash
# テスト実行
./gradlew test

# ビルド
./gradlew clean build

# DBマイグレーション状態確認
./gradlew flywayInfo

# H2コンソール (開発時)
# http://localhost:8080/h2-console
# JDBC URL: jdbc:h2:mem:tododb
```
