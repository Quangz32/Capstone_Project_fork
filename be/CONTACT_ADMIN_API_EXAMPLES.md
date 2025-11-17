# Contact Admin API - CURL Examples

This document contains CURL commands to test all Contact Admin API endpoints.

## Configuration

```bash
# Base URL
BASE_URL="http://localhost:8080/Digital_Study_Resource"

# Admin JWT Token (replace with actual token after login)
ADMIN_TOKEN="eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."

# User JWT Token (optional, for authenticated user endpoints)
USER_TOKEN="eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
```

---

## 1. PUBLIC ENDPOINTS

### 1.1. Create Contact Ticket (Public - No Auth Required)

**Create a new support ticket**

```bash
curl -X POST "${BASE_URL}/api/contact-admin" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Nguyễn Văn A",
    "email": "test@example.com",
    "category": "TECHNICAL",
    "urgency": "HIGH",
    "subject": "Không thể đăng nhập vào hệ thống",
    "message": "Tôi đã thử đăng nhập nhiều lần nhưng hệ thống báo lỗi. Vui lòng kiểm tra và hỗ trợ."
  }'
```

**Expected Response (201 Created):**
```json
{
  "success": true,
  "data": {
    "ticketId": "123e4567-e89b-12d3-a456-426614174000",
    "ticketCode": "TCK-1700123456-A1B2C",
    "status": "NEW",
    "message": "Your message has been received. We will get back to you soon."
  },
  "timestamp": "2025-11-17T10:30:00Z"
}
```

### 1.2. Create Ticket with OTHER Category

```bash
curl -X POST "${BASE_URL}/api/contact-admin" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Trần Thị B",
    "email": "user2@example.com",
    "category": "OTHER",
    "otherCategory": "Đề xuất tính năng mới",
    "urgency": "NORMAL",
    "subject": "Đề xuất thêm tính năng dark mode",
    "message": "Tôi mong muốn hệ thống có dark mode để dễ đọc vào ban đêm."
  }'
```

### 1.3. Create Ticket - Payment Issue (HIGH Urgency)

```bash
curl -X POST "${BASE_URL}/api/contact-admin" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Lê Văn C",
    "email": "levanc@gmail.com",
    "category": "PAYMENT",
    "urgency": "HIGH",
    "subject": "Thanh toán bị trừ tiền nhưng chưa nhận được dịch vụ",
    "message": "Tôi đã thanh toán 500,000 VND nhưng tài khoản chưa được nâng cấp. Mã GD: TXN123456"
  }'
```

### 1.4. Validation Error Example

```bash
# Missing required fields
curl -X POST "${BASE_URL}/api/contact-admin" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "AB",
    "email": "invalid-email",
    "category": "TECHNICAL"
  }'
```

**Expected Response (422 Unprocessable Entity):**
```json
{
  "success": false,
  "message": "Validation failed",
  "data": {
    "name": "Name must be between 2 and 100 characters",
    "email": "Email must be valid",
    "subject": "Subject is required",
    "message": "Message is required",
    "urgency": "Urgency is required"
  },
  "timestamp": "2025-11-17T10:30:00Z"
}
```

---

## 2. USER ENDPOINTS

### 2.1. Get Ticket by Code

**Get ticket details using ticket code (No auth required)**

```bash
# Replace TCK-1700123456-A1B2C with actual ticket code
curl -X GET "${BASE_URL}/api/v1/contact-tickets/code/TCK-1700123456-A1B2C" \
  -H "Content-Type: application/json"
```

**Expected Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "ticketId": "123e4567-e89b-12d3-a456-426614174000",
    "ticketCode": "TCK-1700123456-A1B2C",
    "status": "NEW",
    "name": "Nguyễn Văn A",
    "email": "test@example.com",
    "category": "TECHNICAL",
    "urgency": "HIGH",
    "subject": "Không thể đăng nhập vào hệ thống",
    "ticketMessage": "Tôi đã thử đăng nhập nhiều lần...",
    "ipAddress": "192.168.1.100",
    "createdAt": "2025-11-17T10:30:00Z",
    "updatedAt": "2025-11-17T10:30:00Z"
  },
  "timestamp": "2025-11-17T10:35:00Z"
}
```

### 2.2. Get Tickets by Email

**Get all tickets submitted by a specific email**

```bash
curl -X GET "${BASE_URL}/api/v1/contact-tickets/email?email=test@example.com&page=0&size=10" \
  -H "Content-Type: application/json"
```

**Expected Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "content": [
      {
        "ticketId": "123e4567-e89b-12d3-a456-426614174000",
        "ticketCode": "TCK-1700123456-A1B2C",
        "status": "NEW",
        "name": "Nguyễn Văn A",
        "email": "test@example.com",
        "category": "TECHNICAL",
        "urgency": "HIGH",
        "subject": "Không thể đăng nhập...",
        "createdAt": "2025-11-17T10:30:00Z"
      }
    ],
    "pageInfo": {
      "page": 0,
      "size": 10,
      "totalElements": 1,
      "totalPages": 1
    }
  },
  "timestamp": "2025-11-17T10:35:00Z"
}
```

---

## 3. ADMIN ENDPOINTS (Requires ADMIN Role)

### 3.1. Get All Tickets (with Pagination)

```bash
curl -X GET "${BASE_URL}/api/v1/admin/contact-tickets?page=0&size=20&sort=createdAt,desc" \
  -H "Authorization: Bearer ${ADMIN_TOKEN}" \
  -H "Content-Type: application/json"
```

**Expected Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "content": [
      {
        "ticketId": "...",
        "ticketCode": "TCK-...",
        "status": "NEW",
        "name": "...",
        "email": "...",
        "category": "TECHNICAL",
        "urgency": "HIGH",
        "subject": "...",
        "createdAt": "..."
      }
    ],
    "pageInfo": {
      "page": 0,
      "size": 20,
      "totalElements": 50,
      "totalPages": 3
    }
  },
  "timestamp": "2025-11-17T10:35:00Z"
}
```

### 3.2. Get Ticket by ID

```bash
# Replace UUID with actual ticket ID
TICKET_ID="123e4567-e89b-12d3-a456-426614174000"

curl -X GET "${BASE_URL}/api/v1/admin/contact-tickets/${TICKET_ID}" \
  -H "Authorization: Bearer ${ADMIN_TOKEN}" \
  -H "Content-Type: application/json"
```

### 3.3. Filter Tickets by Status

**Get NEW tickets**
```bash
curl -X GET "${BASE_URL}/api/v1/admin/contact-tickets/status/NEW?page=0&size=20" \
  -H "Authorization: Bearer ${ADMIN_TOKEN}" \
  -H "Content-Type: application/json"
```

**Get IN_PROGRESS tickets**
```bash
curl -X GET "${BASE_URL}/api/v1/admin/contact-tickets/status/IN_PROGRESS?page=0&size=20" \
  -H "Authorization: Bearer ${ADMIN_TOKEN}" \
  -H "Content-Type: application/json"
```

**Get RESOLVED tickets**
```bash
curl -X GET "${BASE_URL}/api/v1/admin/contact-tickets/status/RESOLVED?page=0&size=20" \
  -H "Authorization: Bearer ${ADMIN_TOKEN}" \
  -H "Content-Type: application/json"
```

### 3.4. Update Ticket Status

**Mark as READ**
```bash
TICKET_ID="123e4567-e89b-12d3-a456-426614174000"

curl -X PATCH "${BASE_URL}/api/v1/admin/contact-tickets/${TICKET_ID}/status?status=READ" \
  -H "Authorization: Bearer ${ADMIN_TOKEN}" \
  -H "Content-Type: application/json"
```

**Mark as IN_PROGRESS**
```bash
curl -X PATCH "${BASE_URL}/api/v1/admin/contact-tickets/${TICKET_ID}/status?status=IN_PROGRESS" \
  -H "Authorization: Bearer ${ADMIN_TOKEN}" \
  -H "Content-Type: application/json"
```

**Mark as REPLIED**
```bash
curl -X PATCH "${BASE_URL}/api/v1/admin/contact-tickets/${TICKET_ID}/status?status=REPLIED" \
  -H "Authorization: Bearer ${ADMIN_TOKEN}" \
  -H "Content-Type: application/json"
```

**Mark as RESOLVED**
```bash
curl -X PATCH "${BASE_URL}/api/v1/admin/contact-tickets/${TICKET_ID}/status?status=RESOLVED" \
  -H "Authorization: Bearer ${ADMIN_TOKEN}" \
  -H "Content-Type: application/json"
```

**Mark as CLOSED**
```bash
curl -X PATCH "${BASE_URL}/api/v1/admin/contact-tickets/${TICKET_ID}/status?status=CLOSED" \
  -H "Authorization: Bearer ${ADMIN_TOKEN}" \
  -H "Content-Type: application/json"
```

**Expected Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "ticketId": "123e4567-e89b-12d3-a456-426614174000",
    "ticketCode": "TCK-1700123456-A1B2C",
    "status": "RESOLVED",
    "name": "Nguyễn Văn A",
    "email": "test@example.com",
    "category": "TECHNICAL",
    "urgency": "HIGH",
    "subject": "Không thể đăng nhập vào hệ thống",
    "ticketMessage": "Tôi đã thử đăng nhập nhiều lần...",
    "adminNotes": "Đã hướng dẫn user reset password",
    "createdAt": "2025-11-17T10:30:00Z",
    "updatedAt": "2025-11-17T11:00:00Z"
  },
  "timestamp": "2025-11-17T11:00:00Z"
}
```

### 3.5. Add Admin Notes

```bash
TICKET_ID="123e4567-e89b-12d3-a456-426614174000"

curl -X PATCH "${BASE_URL}/api/v1/admin/contact-tickets/${TICKET_ID}/notes" \
  -H "Authorization: Bearer ${ADMIN_TOKEN}" \
  -H "Content-Type: application/json" \
  -d '"Đã liên hệ với user qua email. User xác nhận đã giải quyết được vấn đề sau khi reset password."'
```

**Expected Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "ticketId": "123e4567-e89b-12d3-a456-426614174000",
    "ticketCode": "TCK-1700123456-A1B2C",
    "status": "RESOLVED",
    "adminNotes": "Đã liên hệ với user qua email. User xác nhận đã giải quyết được vấn đề sau khi reset password.",
    "updatedAt": "2025-11-17T11:05:00Z"
  },
  "timestamp": "2025-11-17T11:05:00Z"
}
```

### 3.6. Delete Ticket

```bash
TICKET_ID="123e4567-e89b-12d3-a456-426614174000"

curl -X DELETE "${BASE_URL}/api/v1/admin/contact-tickets/${TICKET_ID}" \
  -H "Authorization: Bearer ${ADMIN_TOKEN}" \
  -H "Content-Type: application/json"
```

**Expected Response (204 No Content)**

---

## 4. ERROR RESPONSES

### 4.1. Unauthorized (No Token)

```bash
curl -X GET "${BASE_URL}/api/v1/admin/contact-tickets" \
  -H "Content-Type: application/json"
```

**Expected Response (401 Unauthorized):**
```json
{
  "success": false,
  "message": "Authentication failed",
  "timestamp": "2025-11-17T10:35:00Z"
}
```

### 4.2. Forbidden (Not Admin)

```bash
curl -X GET "${BASE_URL}/api/v1/admin/contact-tickets" \
  -H "Authorization: Bearer ${USER_TOKEN}" \
  -H "Content-Type: application/json"
```

**Expected Response (403 Forbidden):**
```json
{
  "success": false,
  "message": "You don't have permission to access this resource",
  "timestamp": "2025-11-17T10:35:00Z"
}
```

### 4.3. Not Found

```bash
curl -X GET "${BASE_URL}/api/v1/contact-tickets/code/INVALID-CODE" \
  -H "Content-Type: application/json"
```

**Expected Response (404 Not Found):**
```json
{
  "success": false,
  "message": "Ticket not found with code: INVALID-CODE",
  "data": {
    "errorCode": "RESOURCE_NOT_FOUND"
  },
  "timestamp": "2025-11-17T10:35:00Z"
}
```

---

## 5. TESTING WORKFLOW

### Complete Admin Workflow Example

```bash
# 1. Create a new ticket (as user)
RESPONSE=$(curl -s -X POST "${BASE_URL}/api/contact-admin" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Test User",
    "email": "testuser@example.com",
    "category": "TECHNICAL",
    "urgency": "HIGH",
    "subject": "Test ticket",
    "message": "This is a test ticket for workflow testing"
  }')

# Extract ticket ID and code from response
TICKET_ID=$(echo $RESPONSE | jq -r '.data.ticketId')
TICKET_CODE=$(echo $RESPONSE | jq -r '.data.ticketCode')

echo "Created ticket: $TICKET_CODE (ID: $TICKET_ID)"

# 2. Admin: Get ticket by code
curl -X GET "${BASE_URL}/api/v1/contact-tickets/code/${TICKET_CODE}"

# 3. Admin: Mark as READ
curl -X PATCH "${BASE_URL}/api/v1/admin/contact-tickets/${TICKET_ID}/status?status=READ" \
  -H "Authorization: Bearer ${ADMIN_TOKEN}"

# 4. Admin: Add notes
curl -X PATCH "${BASE_URL}/api/v1/admin/contact-tickets/${TICKET_ID}/notes" \
  -H "Authorization: Bearer ${ADMIN_TOKEN}" \
  -H "Content-Type: application/json" \
  -d '"Đang xử lý ticket"'

# 5. Admin: Mark as IN_PROGRESS
curl -X PATCH "${BASE_URL}/api/v1/admin/contact-tickets/${TICKET_ID}/status?status=IN_PROGRESS" \
  -H "Authorization: Bearer ${ADMIN_TOKEN}"

# 6. Admin: Mark as REPLIED
curl -X PATCH "${BASE_URL}/api/v1/admin/contact-tickets/${TICKET_ID}/status?status=REPLIED" \
  -H "Authorization: Bearer ${ADMIN_TOKEN}"

# 7. Admin: Update notes with resolution
curl -X PATCH "${BASE_URL}/api/v1/admin/contact-tickets/${TICKET_ID}/notes" \
  -H "Authorization: Bearer ${ADMIN_TOKEN}" \
  -H "Content-Type: application/json" \
  -d '"Đã giải quyết xong và phản hồi user qua email"'

# 8. Admin: Mark as RESOLVED
curl -X PATCH "${BASE_URL}/api/v1/admin/contact-tickets/${TICKET_ID}/status?status=RESOLVED" \
  -H "Authorization: Bearer ${ADMIN_TOKEN}"

# 9. Get ticket history by email
curl -X GET "${BASE_URL}/api/v1/contact-tickets/email?email=testuser@example.com"

echo "Workflow completed!"
```

---

## 6. CATEGORIES & URGENCY REFERENCE

### Available Categories:
- `PAYMENT` - Payment and billing issues
- `ACCESS` - Access and permission problems
- `CONTENT` - Content quality and suggestions
- `TECHNICAL` - Technical issues and bugs
- `ACCOUNT` - Account management
- `OTHER` - Other issues (requires `otherCategory` field)

### Available Urgency Levels:
- `LOW` - Low priority
- `NORMAL` - Normal priority
- `HIGH` - High priority, needs quick attention

### Available Statuses:
- `NEW` - New ticket, not yet reviewed
- `READ` - Admin has read the ticket
- `IN_PROGRESS` - Admin is working on the ticket
- `REPLIED` - Admin has replied to the user
- `RESOLVED` - Issue has been resolved
- `CLOSED` - Ticket is closed

---

## 7. NOTES

1. Replace `${ADMIN_TOKEN}` with actual JWT token obtained from login endpoint
2. Replace UUIDs and ticket codes with actual values from your test data
3. Use `jq` tool for JSON parsing in bash scripts
4. For Windows, use PowerShell or Git Bash for CURL commands
5. Enable dev profile to use seed data: `spring.profiles.active=dev`

---

## 8. GET ADMIN TOKEN

```bash
# Login as admin to get JWT token
curl -X POST "${BASE_URL}/api/v1/auth/login" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@capstone.com",
    "password": "aa123123"
  }'

# Extract token from response
# Example response:
# {
#   "success": true,
#   "data": {
#     "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
#     "userId": "...",
#     "role": "SYSTEM_ADMIN"
#   }
# }
```

Save the token and use it in subsequent requests as `Authorization: Bearer <token>`
