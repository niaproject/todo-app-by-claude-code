# REQUIREMENTS.md

## 機能概要

編集可能なTODOリスト管理アプリケーション。ユーザー認証を備え、TODO の作成・編集・削除・完了管理を行う。

---

## 技術スタック

| レイヤー | 技術 |
|---|---|
| バックエンド | Spring Boot / Spring Security / Spring Data JPA |
| データベース | H2 (開発) |
| DBマイグレーション | Flyway |
| フロントエンド | Vue 3 + TypeScript + Vite |
| UIフレームワーク | Tailwind CSS + shadcn/ui |
| 認証 | JWT (アクセストークン + リフレッシュトークン) |

---

## 機能要件

### 認証

- ユーザー登録（メールアドレス + パスワード）
- ログイン / ログアウト
- JWT認証
  - アクセストークン有効期限: 60分
  - リフレッシュトークン有効期限: 7〜14日
  - リフレッシュトークンによるアクセストークン再発行
- 認証済みユーザーのみ自分のTODOにアクセス可能

### TODO管理

| 操作 | 内容 |
|---|---|
| 作成 | タイトル・説明・カテゴリ・優先度・期限・タグを指定して作成 |
| 編集 | 全属性を後から変更可能 |
| 削除 | TODO を完全削除 |
| 完了 | 完了状態のトグル（完了 / 未完了） |

### TODOの属性

| 属性 | 型 | 詳細 |
|---|---|---|
| タイトル | 文字列 | 必須 |
| 説明 | テキスト | 任意 |
| 完了フラグ | boolean | デフォルト: false |
| カテゴリ | enum | 定義済み選択肢（仕事 / 個人 / 買い物 / その他） |
| 優先度 | enum | `HIGH` / `MEDIUM` / `LOW` |
| 期限 | 日付 | 任意 |
| タグ | 別テーブル（多対多） | 任意・複数設定可 |

### TODO一覧

- ページネーション: 1ページ20件
- フィルタリング: カテゴリ・優先度・タグ・完了状態
- デフォルトソート順: 未完了優先 → 期限順 → 優先度順 → 作成日降順

### UI

- TODO一覧表示（フィルタリング・ページネーション対応）
- TODO詳細表示・インライン編集
- 期限切れTODOの視覚的ハイライト
- 言語: 日本語のみ

---

## 非機能要件

- 他ユーザーのTODOへのアクセスは禁止（認可チェック必須）
- APIは REST で設計し、フロントエンドと分離する

---

## APIエンドポイント

| メソッド | パス | 説明 |
|---|---|---|
| `POST` | `/api/auth/register` | ユーザー登録 |
| `POST` | `/api/auth/login` | ログイン・JWT発行 |
| `POST` | `/api/auth/refresh` | アクセストークン再発行 |
| `POST` | `/api/auth/logout` | ログアウト・リフレッシュトークン無効化 |
| `GET` | `/api/todos` | TODO一覧取得（フィルタ・ページネーション対応） |
| `POST` | `/api/todos` | TODO作成 |
| `GET` | `/api/todos/{id}` | TODO詳細取得 |
| `PUT` | `/api/todos/{id}` | TODO更新 |
| `DELETE` | `/api/todos/{id}` | TODO削除 |
| `PATCH` | `/api/todos/{id}/complete` | 完了状態トグル |

---

## データモデル

### User
| フィールド | 型 | 備考 |
|---|---|---|
| id | Long | PK |
| email | String | UNIQUE |
| password | String | ハッシュ済み |
| createdAt | LocalDateTime | |

### Todo
| フィールド | 型 | 備考 |
|---|---|---|
| id | Long | PK |
| userId | Long | FK → User |
| title | String | 必須 |
| description | String | 任意 |
| completed | boolean | デフォルト: false |
| category | enum | WORK / PERSONAL / SHOPPING / OTHER |
| priority | enum | HIGH / MEDIUM / LOW |
| dueDate | LocalDate | 任意 |
| createdAt | LocalDateTime | |
| updatedAt | LocalDateTime | |

### Tag
| フィールド | 型 | 備考 |
|---|---|---|
| id | Long | PK |
| name | String | |
| userId | Long | FK → User |

### TodoTag（中間テーブル）
| フィールド | 型 | 備考 |
|---|---|---|
| todoId | Long | FK → Todo |
| tagId | Long | FK → Tag |

### RefreshToken
| フィールド | 型 | 備考 |
|---|---|---|
| id | Long | PK |
| userId | Long | FK → User |
| token | String | ハッシュ済み |
| expiresAt | LocalDateTime | |
| createdAt | LocalDateTime | |
