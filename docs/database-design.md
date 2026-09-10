# Database Design

## 1. Overview

Wedora uses **MySQL** as its relational database.

The database is shared by the modules of the Modular Monolith backend. Business logic is separated by module while related data is stored in the same database.

Main data domains:

- Users
- Weddings and memberships
- Member invitations
- Checklist tasks
- Budget items
- Guest management
- Wedding tables
- Online invitations
- AI conversations

## 2. Entity Relationship Overview

![ERD Diagram](assets/erd.png)

## 3. Common Conventions

### Primary Keys

```sql
id BIGINT NOT NULL AUTO_INCREMENT
```

### Audit Fields

Most entities use:

```text
created_at
updated_at
```

### Optimistic Locking

Entities that support concurrent editing use:

```text
version BIGINT
```

### Soft Delete

`budget_items` supports soft deletion through:

```text
deleted_at DATETIME(6)
```

### Character Set

The database uses:

```text
InnoDB
utf8mb4
utf8mb4_unicode_ci
```

## 4. Tables

### `users`

| Column | Type | Null | Description |
|---|---|---:|---|
| `id` | BIGINT | NO | Primary key |
| `created_at` | DATETIME(6) | NO | Creation timestamp |
| `updated_at` | DATETIME(6) | NO | Update timestamp |
| `email` | VARCHAR(100) | NO | Unique login email |
| `password` | VARCHAR(100) | NO | Hashed password |
| `full_name` | VARCHAR(100) | NO | User name |
| `avatar_url` | TEXT | YES | Cloudinary URL |
| `avatar_public_id` | VARCHAR(255) | YES | Cloudinary public ID |
| `system_role` | VARCHAR(20) | NO | `USER`, `ADMIN` |
| `status` | VARCHAR(20) | NO | `ACTIVE`, `INACTIVE` |

### `weddings`

| Column | Type | Null | Description |
|---|---|---:|---|
| `id` | BIGINT | NO | Primary key |
| `created_at` | DATETIME(6) | NO | Creation timestamp |
| `updated_at` | DATETIME(6) | NO | Update timestamp |
| `version` | BIGINT | NO | Optimistic locking |
| `created_by` | BIGINT | NO | FK → `users.id` |
| `wedding_date` | DATE | NO | Wedding date |
| `wedding_time` | TIME(6) | YES | Wedding time |
| `wedding_name` | VARCHAR(150) | NO | Wedding name |
| `location` | VARCHAR(255) | YES | Location |
| `style` | VARCHAR(100) | YES | Wedding style |
| `total_budget` | DECIMAL(15,2) | NO | Total budget |
| `guest_count_est` | INT | NO | Estimated guest count |
| `couple_avatar_url` | TEXT | YES | Couple image URL |
| `couple_avatar_public_id` | VARCHAR(255) | YES | Cloudinary public ID |

### `wedding_members`

| Column | Type | Null | Description |
|---|---|---:|---|
| `id` | BIGINT | NO | Primary key |
| `created_at` | DATETIME(6) | NO | Creation timestamp |
| `updated_at` | DATETIME(6) | NO | Update timestamp |
| `wedding_id` | BIGINT | NO | FK → `weddings.id` |
| `user_id` | BIGINT | NO | FK → `users.id` |
| `role` | VARCHAR(20) | NO | `OWNER`, `PARTNER`, `VIEWER` |
| `joined_at` | DATETIME(6) | NO | Joining timestamp |

Constraint:

```text
UNIQUE (wedding_id, user_id)
```

### `member_invitations`

| Column | Type | Null | Description |
|---|---|---:|---|
| `id` | BIGINT | NO | Primary key |
| `created_at` | DATETIME(6) | NO | Creation timestamp |
| `updated_at` | DATETIME(6) | NO | Update timestamp |
| `wedding_id` | BIGINT | NO | FK → `weddings.id` |
| `invited_by` | BIGINT | NO | FK → `users.id` |
| `invitee_email` | VARCHAR(255) | NO | Invitee email |
| `role` | VARCHAR(20) | NO | Invited role |
| `token_hash` | VARCHAR(64) | NO | Hashed token |
| `status` | VARCHAR(20) | NO | Invitation status |
| `expires_at` | DATETIME(6) | NO | Expiration |

Supported states include:

```text
PENDING
ACCEPTED
REJECTED
EXPIRED
REVOKED
```

### `tasks`

| Column | Type | Null | Description |
|---|---|---:|---|
| `id` | BIGINT | NO | Primary key |
| `created_at` | DATETIME(6) | NO | Creation timestamp |
| `updated_at` | DATETIME(6) | NO | Update timestamp |
| `version` | BIGINT | NO | Optimistic locking |
| `wedding_id` | BIGINT | NO | FK → `weddings.id` |
| `title` | VARCHAR(200) | NO | Task title |
| `category` | VARCHAR(50) | NO | Category |
| `priority` | VARCHAR(20) | NO | Priority |
| `assigned_member_id` | BIGINT | YES | FK → `wedding_members.id` |
| `deadline` | DATE | YES | Deadline |
| `status` | VARCHAR(20) | NO | Task status |
| `note` | TEXT | YES | Note |

`assigned_member_id` is nullable and uses `ON DELETE SET NULL`.

### `budget_items`

| Column | Type | Null | Description |
|---|---|---:|---|
| `id` | BIGINT | NO | Primary key |
| `created_at` | DATETIME(6) | NO | Creation timestamp |
| `updated_at` | DATETIME(6) | NO | Update timestamp |
| `version` | BIGINT | NO | Optimistic locking |
| `wedding_id` | BIGINT | NO | FK → `weddings.id` |
| `category` | VARCHAR(50) | NO | Budget category |
| `item_name` | VARCHAR(150) | NO | Expense name |
| `estimated_cost` | DECIMAL(15,2) | NO | Estimated cost |
| `actual_cost` | DECIMAL(15,2) | YES | Actual cost |
| `payment_status` | VARCHAR(20) | NO | Payment status |
| `paid_at` | DATE | YES | Payment date |
| `deleted_at` | DATETIME(6) | YES | Soft-delete timestamp |

### `guest_groups`

| Column | Type | Null | Description |
|---|---|---:|---|
| `id` | BIGINT | NO | Primary key |
| `created_at` | DATETIME(6) | NO | Creation timestamp |
| `updated_at` | DATETIME(6) | NO | Update timestamp |
| `version` | BIGINT | NO | Optimistic locking |
| `wedding_id` | BIGINT | NO | FK → `weddings.id` |
| `name` | VARCHAR(100) | NO | Group name |
| `description` | TEXT | YES | Description |

Constraint:

```text
UNIQUE (wedding_id, name)
```

### `wedding_tables`

| Column | Type | Null | Description |
|---|---|---:|---|
| `id` | BIGINT | NO | Primary key |
| `created_at` | DATETIME(6) | NO | Creation timestamp |
| `updated_at` | DATETIME(6) | NO | Update timestamp |
| `version` | BIGINT | NO | Optimistic locking |
| `wedding_id` | BIGINT | NO | FK → `weddings.id` |
| `name` | VARCHAR(100) | NO | Table name |
| `capacity` | INT | NO | Table capacity |
| `position_x` | DOUBLE | NO | X coordinate |
| `position_y` | DOUBLE | NO | Y coordinate |

### `guests`

| Column | Type | Null | Description |
|---|---|---:|---|
| `id` | BIGINT | NO | Primary key |
| `created_at` | DATETIME(6) | NO | Creation timestamp |
| `updated_at` | DATETIME(6) | NO | Update timestamp |
| `version` | BIGINT | NO | Optimistic locking |
| `wedding_id` | BIGINT | NO | FK → `weddings.id` |
| `group_id` | BIGINT | YES | FK → `guest_groups.id` |
| `table_id` | BIGINT | YES | FK → `wedding_tables.id` |
| `full_name` | VARCHAR(100) | NO | Guest name |
| `phone` | VARCHAR(20) | YES | Phone |
| `side` | VARCHAR(20) | NO | `COMMON`, `BRIDE`, `GROOM` |
| `note` | TEXT | YES | Note |
| `is_invitation_sent` | TINYINT(1) | NO | Invitation sent flag |

`group_id` and `table_id` are nullable and use `ON DELETE SET NULL`.

> RSVP attendance status is intentionally not stored in the current MVP schema.

### `online_invitations`

| Column | Type | Null | Description |
|---|---|---:|---|
| `id` | BIGINT | NO | Primary key |
| `created_at` | DATETIME(6) | NO | Creation timestamp |
| `updated_at` | DATETIME(6) | NO | Update timestamp |
| `version` | BIGINT | NO | Optimistic locking |
| `wedding_id` | BIGINT | NO | Unique FK → `weddings.id` |
| `template_key` | VARCHAR(50) | NO | Template identifier |
| `title` | VARCHAR(200) | NO | Invitation title |
| `message` | TEXT | NO | Invitation message |
| `cover_image_url` | TEXT | YES | Cover image URL |
| `cover_image_public_id` | VARCHAR(255) | YES | Cloudinary public ID |
| `date` | DATE | YES | Display date |
| `time` | TIME(6) | YES | Display time |
| `location` | VARCHAR(255) | YES | Display location |
| `custom_data` | TEXT | YES | Custom invitation data |
| `public_slug` | VARCHAR(100) | NO | Public slug |
| `status` | VARCHAR(20) | NO | Invitation status |
| `published_at` | DATETIME(6) | YES | Publication time |

Constraints:

```text
UNIQUE (wedding_id)
UNIQUE (public_slug)
```

### `conversations`

| Column | Type | Null | Description |
|---|---|---:|---|
| `id` | BIGINT | NO | Primary key |
| `created_at` | DATETIME(6) | NO | Creation timestamp |
| `updated_at` | DATETIME(6) | NO | Update timestamp |
| `wedding_id` | BIGINT | NO | FK → `weddings.id` |
| `user_id` | BIGINT | NO | FK → `users.id` |

### `chat_messages`

| Column | Type | Null | Description |
|---|---|---:|---|
| `id` | BIGINT | NO | Primary key |
| `created_at` | DATETIME(6) | NO | Creation timestamp |
| `updated_at` | DATETIME(6) | NO | Update timestamp |
| `conversation_id` | BIGINT | NO | FK → `conversations.id` |
| `role` | VARCHAR(20) | NO | Message role |
| `content` | TEXT | NO | Message content |
| `tokens_used` | INT | YES | Token usage |

### `conversation_summaries`

| Column | Type | Null | Description |
|---|---|---:|---|
| `id` | BIGINT | NO | Primary key |
| `created_at` | DATETIME(6) | NO | Creation timestamp |
| `updated_at` | DATETIME(6) | NO | Update timestamp |
| `conversation_id` | BIGINT | NO | Unique FK |
| `summary_text` | TEXT | YES | Summary |
| `summarized_up_to_message_id` | BIGINT | YES | Last summarized message |

## 5. Cascade Rules

| Parent | Child | Delete Rule |
|---|---|---|
| `weddings` | `wedding_members` | CASCADE |
| `weddings` | `member_invitations` | CASCADE |
| `weddings` | `tasks` | CASCADE |
| `weddings` | `budget_items` | CASCADE |
| `weddings` | `guest_groups` | CASCADE |
| `weddings` | `wedding_tables` | CASCADE |
| `weddings` | `guests` | CASCADE |
| `weddings` | `online_invitations` | CASCADE |
| `wedding_members` | `tasks.assigned_member_id` | SET NULL |
| `guest_groups` | `guests.group_id` | SET NULL |
| `wedding_tables` | `guests.table_id` | SET NULL |
| `conversations` | `chat_messages` | CASCADE |
| `conversations` | `conversation_summaries` | CASCADE |

## 6. Important Constraints

```text
users.email UNIQUE
wedding_members(wedding_id, user_id) UNIQUE
member_invitations.token_hash UNIQUE
guest_groups(wedding_id, name) UNIQUE
online_invitations.wedding_id UNIQUE
online_invitations.public_slug UNIQUE
conversation_summaries.conversation_id UNIQUE
```

## 7. Cloudinary Integration

Images are stored externally in Cloudinary. MySQL stores the returned URL and public ID.

```text
User
 ├── avatar_url
 └── avatar_public_id

Wedding
 ├── couple_avatar_url
 └── couple_avatar_public_id

Online Invitation
 ├── cover_image_url
 └── cover_image_public_id
```

## 8. Flyway Migrations

Current migration files:

```text
backend/src/main/resources/db/migration/
├── V1__create_initial_schema.sql
└── V2__add_cascades.sql
```

`V1` creates the schema and `V2` adds the required cascade behavior.
