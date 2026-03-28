# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## コマンド集

### 起動
```bash
./gradlew bootRun                                              # デフォルト起動
./gradlew bootRun --args='--spring.profiles.active=dev'       # 開発環境で起動
./gradlew bootRun --args='--spring.profiles.active=stg'       # ステージング環境で起動
java -jar build/libs/app.jar --spring.profiles.active=prod    # JARから本番起動
```

### ビルド
```bash
./gradlew clean build                 # クリーン + JARビルド
./gradlew clean build -x test         # テストをスキップしてビルド
./gradlew compileJava                 # コンパイルのみ
```

### テスト
```bash
./gradlew test                                          # 全テスト実行
./gradlew test --tests "*.UserServiceTest"              # 単一テストクラス実行
./gradlew test --tests "*.UserServiceTest.getUser"      # 単一テストメソッド実行
./gradlew test -Dspring.profiles.active=dev             # プロファイル指定でテスト実行
```

### コード品質
```bash
./gradlew checkstyleMain              # Checkstyle 静的解析
./gradlew spotbugsMain                # SpotBugs 静的解析
./gradlew jacocoTestReport            # カバレッジレポート生成 (build/reports/jacoco/)
```

### 依存関係
```bash
./gradlew dependencies                # 依存ツリー表示
./gradlew dependencyUpdates           # アップデート可能な依存の確認 (versions plugin)
```

### DBマイグレーション (Flyway)
```bash
./gradlew flywayInfo                  # マイグレーション状態確認
./gradlew flywayMigrate               # マイグレーション実行
./gradlew flywayRepair                # 失敗したマイグレーションの修復
```

## Java コーディング規約

### 命名規則
- **クラス名**: `UpperCamelCase` (例: `UserService`, `OrderRepository`)
- **メソッド名・変数名**: `lowerCamelCase` (例: `getUserById`, `orderCount`)
- **定数**: `UPPER_SNAKE_CASE` (例: `MAX_RETRY_COUNT`)
- **パッケージ名**: 小文字のみ、ドット区切り (例: `com.example.service`)
- **インターフェース名**: 形容詞または名詞 (例: `Serializable`, `UserRepository`)

### コードスタイル
- インデント: スペース4つ
- 1行の最大文字数: 120文字
- 開き波括弧 `{` は同じ行に記述 (K&Rスタイル)
- `else`/`catch`/`finally` は閉じ波括弧 `}` と同じ行に記述

### クラス設計
- 1クラス1ファイル、ファイル名はクラス名と一致させる
- フィールドは `private` を基本とし、getter/setter を通じてアクセスする
- フィールドはクラスの先頭に宣言する (static → instance の順)
- 定数は `static final` で宣言する

### メソッド設計
- メソッドは単一責任の原則に従い、1つのことだけを行う
- 引数は最大4つまでを目安とする (超える場合はオブジェクトにまとめる)
- `null` を返すメソッドは避け、`Optional<T>` を使用する
- 戻り値のないメソッドには `void` を明示する

### 例外処理
- チェック例外は呼び出し元で処理するか、適切にラップして再スロー
- `catch (Exception e)` のような広すぎるキャッチは避ける
- finally ブロックよりも try-with-resources を優先する
- 例外メッセージは原因が特定できる内容にする

### コメント
- Javadoc は public なクラス・メソッドに記述する
- インラインコメントは「何を」ではなく「なぜ」を説明する
- TODO コメントは `// TODO: 説明` の形式で記述する

### インポート
- ワイルドカードインポート (`import java.util.*`) は使用しない
- 未使用のインポートは削除する
- 順序: java → javax → 外部ライブラリ → 自プロジェクト (各グループ間は空行)

## プロジェクト構成

```
.
├── src/
│   ├── main/
│   │   ├── java/com/example/app/
│   │   │   ├── Application.java          # エントリーポイント (@SpringBootApplication)
│   │   │   ├── controller/               # REST コントローラー
│   │   │   ├── service/                  # ビジネスロジック (interface + impl/)
│   │   │   ├── repository/               # Spring Data JPA リポジトリ
│   │   │   ├── entity/                   # JPA エンティティ
│   │   │   ├── dto/                      # リクエスト・レスポンス DTO
│   │   │   ├── config/                   # 設定クラス
│   │   │   └── exception/                # カスタム例外・ControllerAdvice
│   │   └── resources/
│   │       ├── application.yml           # 共通設定
│   │       ├── application-dev.yml       # 開発環境設定
│   │       ├── application-stg.yml       # ステージング環境設定
│   │       ├── application-prod.yml      # 本番環境設定
│   │       └── db/migration/             # Flyway マイグレーションスクリプト
│   └── test/
│       └── java/com/example/app/
│           ├── controller/               # API 結合テスト (@SpringBootTest)
│           ├── service/                  # サービス単体テスト (Mockito)
│           └── repository/               # リポジトリテスト (@DataJpaTest)
├── build.gradle                          # 依存関係・ビルド設定
├── settings.gradle                       # プロジェクト名・マルチプロジェクト設定
├── gradle/wrapper/gradle-wrapper.properties  # Gradle バージョン管理
└── CLAUDE.md
```

### 主要依存ライブラリ (build.gradle)
- `spring-boot-starter-web` — REST API
- `spring-boot-starter-data-jpa` — データアクセス
- `spring-boot-starter-validation` — 入力バリデーション
- `spring-boot-starter-test` — テスト (JUnit5 + Mockito)
- `flyway-core` — DBマイグレーション

### ビルド・起動コマンド
→ 後述の「コマンド集」を参照


## フロントエンド構成

- **フレームワーク**: Vue 3 + TypeScript + Vite
- **UIフレームワーク**: Tailwind CSS + shadcn/ui
- フロントエンドとバックエンドは分離し、REST API で通信する

## Spring Boot 規約

### レイヤー構成
```
controller/   # HTTPリクエストの受付・レスポンス返却のみ。ビジネスロジックは書かない
service/      # ビジネスロジック。インターフェースと実装クラスに分ける
repository/   # データアクセス。Spring Data JPA の Repository インターフェースを使用
entity/       # DBテーブルに対応するエンティティクラス (@Entity)
dto/          # レイヤー間のデータ転送オブジェクト (RequestDTO / ResponseDTO)
config/       # 設定クラス (@Configuration)
exception/    # カスタム例外クラスと @ControllerAdvice による一元ハンドリング
```

### アノテーション使用方針
- Controller は `@RestController` を使用 (REST API の場合)
- DI は `@Autowired` フィールドインジェクションではなくコンストラクタインジェクションを使用
- Service の実装クラスには `@Service`、Repository には `@Repository` を付与
- トランザクション管理は Service レイヤーで `@Transactional` を使用

### REST API 設計
- URLは名詞・複数形のリソース名で表現する (例: `/api/users`, `/api/orders/{id}`)
- HTTPメソッドを適切に使い分ける: `GET`=取得, `POST`=作成, `PUT`=更新, `DELETE`=削除
- レスポンスは `ResponseEntity<T>` で返し、HTTPステータスを明示する
- リクエスト/レスポンスのボディには Entity を直接使わず DTO を使用する

### 設定管理
- 環境依存の設定値は `application.properties` / `application.yml` に記述する
- 環境別設定は `application-{profile}.yml` で管理する (dev / stg / prod)
- 設定値のインジェクションは `@Value` より `@ConfigurationProperties` を優先する

### 例外ハンドリング
- `@ControllerAdvice` + `@ExceptionHandler` でアプリ全体の例外を一元管理する
- ビジネス例外は `RuntimeException` を継承したカスタム例外クラスを定義する
- バリデーションエラーは `@Valid` + `BindingResult` または `@ExceptionHandler(MethodArgumentNotValidException.class)` で処理する

### テスト
- 単体テスト: `@ExtendWith(MockitoExtension.class)` + Mockito でサービス層をテスト
- 結合テスト: `@SpringBootTest` + `@AutoConfigureMockMvc` でAPIエンドポイントをテスト
- Repository テスト: `@DataJpaTest` でDBアクセスをテスト
- テストクラス名: `{対象クラス名}Test`
