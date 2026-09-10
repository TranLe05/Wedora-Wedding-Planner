# API Documentation

## 1. Overview

Wedora exposes a REST API for the Vue.js frontend and supported clients.

### Base URL

```text
http://localhost:8080/api
```

> The current backend uses `/api` without `/v1`.

### Authentication

Protected endpoints use:

```http
Authorization: Bearer <accessToken>
```

### Content Types

JSON:

```http
Content-Type: application/json
```

File uploads:

```http
Content-Type: multipart/form-data
```

---

# 2. Authentication

| Method | Endpoint | Auth | Purpose |
|---|---|---|---|
| POST | `/api/auth/register` | No | Register |
| POST | `/api/auth/login` | No | Login |
| POST | `/api/auth/refresh` | No | Refresh token |

### Register

```http
POST /api/auth/register
```

Example:

```json
{
  "fullName": "Nguyen Van A",
  "email": "user@example.com",
  "password": "Password123",
  "confirmPassword": "Password123"
}
```

Response: `201 Created`

### Login

```http
POST /api/auth/login
```

```json
{
  "email": "user@example.com",
  "password": "Password123"
}
```

Response: `200 OK`

Returns an access token and refresh token.

### Refresh

```http
POST /api/auth/refresh
```

```json
{
  "refreshToken": "..."
}
```

Response: `200 OK`

---

# 3. User

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/users/me` | Get current user |
| PUT | `/api/users/me/avatar` | Update avatar |
| DELETE | `/api/users/me/avatar` | Delete avatar |

Avatar update uses `multipart/form-data` with the `avatar` part.

---

# 4. Wedding

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/weddings` | Create wedding |
| GET | `/api/weddings` | List accessible weddings |
| GET | `/api/weddings/{weddingId}` | Get wedding |
| GET | `/api/weddings/{weddingId}/dashboard` | Get dashboard |
| PUT | `/api/weddings/{weddingId}` | Update wedding |
| PUT | `/api/weddings/{weddingId}/couple-avatar` | Update couple avatar |
| DELETE | `/api/weddings/{weddingId}/couple-avatar` | Delete couple avatar |
| DELETE | `/api/weddings/{weddingId}` | Delete wedding |

### Create Wedding

```http
POST /api/weddings
```

```json
{
  "weddingName": "Wedding of A & B",
  "weddingDate": "2026-12-20",
  "weddingTime": "18:00:00",
  "location": "Ho Chi Minh City",
  "style": "Romantic",
  "totalBudget": 100000000,
  "guestCountEst": 200
}
```

Response: `201 Created`.

The creator becomes the `OWNER` of the wedding.

---

# 5. Membership and Invitations

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/weddings/{weddingId}/members` | List members |
| GET | `/api/weddings/{weddingId}/invitations` | List invitations |
| POST | `/api/weddings/{weddingId}/invitations` | Invite member |
| PATCH | `/api/weddings/{weddingId}/members/{memberId}/role` | Change role |
| DELETE | `/api/weddings/{weddingId}/members/{memberId}` | Remove member |
| DELETE | `/api/weddings/{weddingId}/invitations/{invitationId}` | Revoke invitation |
| GET | `/api/member-invitations` | Get current user's invitations |
| POST | `/api/member-invitations/{id}/accept` | Accept invitation |
| POST | `/api/member-invitations/{id}/reject` | Reject invitation |
| POST | `/api/member-invitations/by-token/{token}/accept` | Accept by token |
| POST | `/api/member-invitations/by-token/{token}/reject` | Reject by token |

Wedding roles:

```text
OWNER
PARTNER
VIEWER
```

Example invite request:

```json
{
  "email": "partner@example.com",
  "role": "PARTNER"
}
```

---

# 6. Checklist

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/weddings/{weddingId}/tasks` | List tasks |
| GET | `/api/weddings/{weddingId}/tasks/summary` | Get task summary |
| GET | `/api/weddings/{weddingId}/tasks/{taskId}` | Get task |
| POST | `/api/weddings/{weddingId}/tasks` | Create task |
| PUT | `/api/weddings/{weddingId}/tasks/{taskId}` | Update task |
| PATCH | `/api/weddings/{weddingId}/tasks/{taskId}/status` | Update status |
| DELETE | `/api/weddings/{weddingId}/tasks/{taskId}` | Delete task |

### Create Task

```json
{
  "title": "Prepare wedding invitation",
  "category": "Invitation",
  "priority": "HIGH",
  "assignedMemberId": 10,
  "deadline": "2026-10-01",
  "status": "TODO",
  "note": "Prepare first draft"
}
```

`assignedMemberId` is optional.

The backend verifies that the assigned member belongs to the requested wedding.

---

# 7. Budget

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/weddings/{weddingId}/budget` | Get budget overview |
| PATCH | `/api/weddings/{weddingId}/budget/total` | Update total budget |
| GET | `/api/weddings/{weddingId}/budget/items/{itemId}` | Get budget item |
| POST | `/api/weddings/{weddingId}/budget/items` | Create budget item |
| PUT | `/api/weddings/{weddingId}/budget/items/{itemId}` | Update budget item |
| PATCH | `/api/weddings/{weddingId}/budget/items/{itemId}/payment-status` | Update payment status |
| DELETE | `/api/weddings/{weddingId}/budget/items/{itemId}` | Delete budget item |

Example:

```json
{
  "category": "Venue",
  "itemName": "Wedding Hall",
  "estimatedCost": 50000000,
  "actualCost": 20000000,
  "paymentStatus": "DEPOSITED",
  "paidAt": null
}
```

---

# 8. Guest Management

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/weddings/{weddingId}/guest-groups` | List groups |
| POST | `/api/weddings/{weddingId}/guest-groups` | Create group |
| GET | `/api/weddings/{weddingId}/guests` | List guests |
| POST | `/api/weddings/{weddingId}/guests` | Create guest |
| PUT | `/api/weddings/{weddingId}/guests/{guestId}` | Update guest |
| DELETE | `/api/weddings/{weddingId}/guests/{guestId}` | Delete guest |

### Create Guest Group

```json
{
  "name": "Groom's Family",
  "description": "Guests from the groom's family"
}
```

### Create Guest

```json
{
  "fullName": "Nguyen Van A",
  "phone": "0900000000",
  "side": "GROOM",
  "groupId": 1,
  "tableId": 2,
  "note": "Close friend",
  "isInvitationSent": false
}
```

`groupId` and `tableId` are optional.

> RSVP attendance tracking is not part of the current MVP API.

---

# 9. Wedding Tables

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/weddings/{weddingId}/tables` | List tables |
| POST | `/api/weddings/{weddingId}/tables` | Create table |
| PUT | `/api/weddings/{weddingId}/tables/{tableId}` | Update table |
| DELETE | `/api/weddings/{weddingId}/tables/{tableId}` | Delete table |
| POST | `/api/weddings/{weddingId}/tables/generate` | Generate tables |
| PUT | `/api/weddings/{weddingId}/tables/layout` | Update layout |

Example table:

```json
{
  "name": "Table 01"
}
```

Layout update:

```json
[
  {
    "id": 1,
    "positionX": 120.0,
    "positionY": 240.0,
    "version": 0
  }
]
```

---

# 10. Guest Excel Import / Export

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/weddings/{weddingId}/guests/template` | Download Excel template |
| POST | `/api/weddings/{weddingId}/guests/import` | Import guests |
| GET | `/api/weddings/{weddingId}/guests/export` | Export guests |

The import endpoint uses `multipart/form-data` with the `file` part.

---

# 11. Online Invitations

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/weddings/{weddingId}/invitation` | Get invitation |
| PUT | `/api/weddings/{weddingId}/invitation` | Update invitation |
| POST | `/api/weddings/{weddingId}/invitation/publish` | Publish invitation |
| POST | `/api/weddings/{weddingId}/invitation/unpublish` | Unpublish invitation |
| GET | `/api/public/invitation/{slug}` | Get public invitation |
| PUT | `/api/weddings/{weddingId}/invitation/cover-image` | Update cover image |
| DELETE | `/api/weddings/{weddingId}/invitation/cover-image` | Delete cover image |

The public invitation endpoint does not require authentication.

Example invitation update:

```json
{
  "title": "Wedding Invitation",
  "message": "You are warmly invited...",
  "displayDate": "2026-12-20",
  "displayTime": "18:00:00",
  "displayLocation": "Ho Chi Minh City",
  "templateKey": "template-01",
  "customData": "{}",
  "version": 0
}
```

---

# 12. AI Assistant

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/weddings/{weddingId}/assistant/chat` | Send chat message |
| GET | `/api/weddings/{weddingId}/assistant/history` | Get chat history |

Example:

```json
{
  "message": "What should I prepare before the wedding?"
}
```

---

# 13. Admin

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/admin/stats` | Dashboard statistics |
| GET | `/api/admin/users` | List users |
| PATCH | `/api/admin/users/{id}/status` | Update user status |
| GET | `/api/admin/weddings` | List weddings |

Admin APIs require:

```text
systemRole = ADMIN
```

Supported user status values:

```text
ACTIVE
INACTIVE
```

---

# 14. Authorization Model

System roles:

```text
USER
ADMIN
```

Wedding roles:

```text
OWNER
PARTNER
VIEWER
```

Authorization follows:

```text
JWT
  ↓
Authenticated User
  ↓
Wedding Membership
  ↓
Wedding Role
  ↓
Permission Check
  ↓
Business Operation
```

The backend is the security boundary. Frontend role checks must not be treated as authorization.

---

# 15. HTTP Status Codes

| Status | Meaning |
|---:|---|
| `200 OK` | Successful request |
| `201 Created` | Resource created |
| `204 No Content` | Successful operation without body |
| `400 Bad Request` | Invalid request or validation failure |
| `401 Unauthorized` | Missing or invalid authentication |
| `403 Forbidden` | Authenticated but not authorized |
| `404 Not Found` | Resource not found |
| `409 Conflict` | Duplicate or business conflict |
| `500 Internal Server Error` | Unexpected server error |

---

# 16. File Upload Flow

```text
Vue.js
   |
   | multipart/form-data
   v
Spring Boot
   |
   v
Cloudinary
   |
   | secure_url + public_id
   v
MySQL
```

Supported upload scenarios include:

- User avatar
- Couple avatar
- Invitation cover image
- Guest Excel import

Secrets remain on the backend.

---

# 17. API Testing

Recommended Postman test scope:

| ID | Test |
|---|---|
| API-01 | Register |
| API-02 | Login |
| API-03 | Get current user |
| API-04 | Create wedding |
| API-05 | List wedding members |
| API-06 | Create task with assigned member |
| API-07 | Create guest group |
| API-08 | Create guest with group |
| API-09 | Unauthenticated request |

Postman scripts should verify status codes and important response fields rather than relying only on manual inspection.
