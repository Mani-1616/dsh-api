# Organisation & User Management API

This document describes the Organisation and User Management API endpoints for managing organisations and users in the system.

## Base URL
```
/api/orgs
```

## Authentication
All endpoints require a valid `X-User-ID` header to identify the requesting user. The header value should contain the user ID.

## Endpoints

### 1. Get All Organisations
**GET** `/api/orgs`

Returns all organisations where the user is part of. Portal super admin & portal admin are considered as part of all organisations.

**Headers:**
- `X-User-ID` (required): The ID of the user requesting organisations

**Response:**
- **200 OK**: List of organisations
- **400 Bad Request**: Invalid request or user not found

**Example:**
```bash
GET /api/orgs
X-User-ID: 12345
```

### 2. Get Organisation by ID
**GET** `/api/orgs/{orgId}`

Returns a specific organisation by ID.

**Path Parameters:**
- `orgId` (required): The ID of the organisation to retrieve

**Response:**
- **200 OK**: Organisation details
- **404 Not Found**: Organisation not found

**Example:**
```bash
GET /api/orgs/67890
```

### 3. Create Organisation
**POST** `/api/orgs`

Creates a new organisation.

**Headers:**
- `X-User-ID` (required): The ID of the user creating the organisation

**Request Body:**
```json
{
  "name": "org-name",
  "displayName": "Organisation Display Name",
  "status": "active"
}
```

**Validation Rules:**
- `name`: Required, alphanumeric with hyphens and underscores only
- `displayName`: Required
- `status`: Optional, defaults to "active", must be "active" or "inactive"

**Response:**
- **201 Created**: Organisation created successfully
- **400 Bad Request**: Validation error or organisation name already exists

**Example:**
```bash
POST /api/orgs
X-User-ID: 12345
Content-Type: application/json

{
  "name": "my-org",
  "displayName": "My Organisation",
  "status": "active"
}
```

### 4. Update Organisation
**PUT** `/api/orgs/{orgId}`

Updates an existing organisation.

**Path Parameters:**
- `orgId` (required): The ID of the organisation to update

**Headers:**
- `X-User-ID` (required): The ID of the user updating the organisation

**Request Body:**
```json
{
  "name": "new-org-name",
  "displayName": "New Display Name",
  "status": "inactive"
}
```

**Validation Rules:**
- All fields are optional
- `name`: Alphanumeric with hyphens and underscores only
- `status`: Must be "active" or "inactive"

**Response:**
- **200 OK**: Organisation updated successfully
- **400 Bad Request**: Validation error or organisation name already exists
- **404 Not Found**: Organisation not found

**Example:**
```bash
PUT /api/orgs/67890
X-User-ID: 12345
Content-Type: application/json

{
  "displayName": "Updated Organisation Name",
  "status": "inactive"
}
```

### 5. Delete Organisation
**DELETE** `/api/orgs/{orgId}`

Deletes an organisation and all associated user mappings.

**Path Parameters:**
- `orgId` (required): The ID of the organisation to delete

**Headers:**
- `X-User-ID` (required): The ID of the user deleting the organisation

**Response:**
- **204 No Content**: Organisation deleted successfully
- **404 Not Found**: Organisation not found

**Example:**
```bash
DELETE /api/orgs/67890
X-User-ID: 12345
```

## Data Models

### Organisation Entity
```java
{
  "id": "string",
  "name": "string",
  "displayName": "string",
  "status": "active|inactive",
  "createdAt": "datetime",
  "updatedAt": "datetime",
  "createdBy": "string",
  "updatedBy": "string"
}
```

### Error Response
```java
{
  "message": "string",
  "error": "string",
  "status": "number",
  "timestamp": "datetime"
}
```

## Business Rules

1. **Authentication:**
   - All requests must include `X-User-ID` header
   - Missing or invalid header results in 401 Unauthorized response

2. **User Access Control:**
   - Portal super admins and portal admins can access all organisations
   - Regular users can only access organisations they are members of

3. **Organisation Naming:**
   - Organisation names must be unique (case-insensitive)
   - Names can only contain letters, numbers, hyphens, and underscores

4. **Status Management:**
   - Organisations can be either "active" or "inactive"
   - Default status is "active"

5. **Audit Trail:**
   - All organisations track who created them (`createdBy`)
   - All updates track who made the change (`updatedBy`)
   - Timestamps are automatically set for creation and updates

6. **Cascade Deletion:**
   - When an organisation is deleted, all user-organization mappings are also deleted

## User Management

### Base URL
```
/api/orgs/{orgId}/users
```

### Endpoints

#### 1. Get All Users in Organisation
**GET** `/api/orgs/{orgId}/users`

Returns all users who are members of the specified organisation.

**Path Parameters:**
- `orgId` (required): The ID of the organisation

**Response:**
- **200 OK**: List of users in the organisation

**Example:**
```bash
GET /api/orgs/67890/users
```

#### 2. Add User to Organisation
**POST** `/api/orgs/{orgId}/users`

Adds a user to the organisation. If the user already exists (by email), they are added to the org. Otherwise, a new user is created and added.

**Path Parameters:**
- `orgId` (required): The ID of the organisation

**Headers:**
- `X-User-ID` (required): The ID of the user performing the action

**Request Body:**
```json
{
  "username": "johndoe",
  "email": "john@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "admin": false,
  "superAdmin": false
}
```

**Validation Rules:**
- `username`: Required, 3-20 characters, alphanumeric with underscores only
- `email`: Required, valid email format
- `firstName`: Required, 2-50 characters, letters and spaces only
- `lastName`: Required, 2-50 characters, letters and spaces only
- `admin`: Optional, defaults to false
- `superAdmin`: Optional, defaults to false

**Response:**
- **201 Created**: User added to organisation successfully
- **400 Bad Request**: Validation error or user already in organisation

**Example:**
```bash
POST /api/orgs/67890/users
X-User-ID: 12345
Content-Type: application/json

{
  "username": "johndoe",
  "email": "john@example.com",
  "firstName": "John",
  "lastName": "Doe"
}
```

#### 3. Remove User from Organisation
**DELETE** `/api/orgs/{orgId}/users/{userId}`

Removes a user from the specified organisation. The user entity itself is not deleted.

**Path Parameters:**
- `orgId` (required): The ID of the organisation
- `userId` (required): The ID of the user to remove

**Headers:**
- `X-User-ID` (required): The ID of the user performing the action

**Response:**
- **204 No Content**: User removed from organisation successfully
- **404 Not Found**: User or organisation not found

**Example:**
```bash
DELETE /api/orgs/67890/users/abc123
X-User-ID: 12345
```

#### 4. Update User in Organisation
**PUT** `/api/orgs/{orgId}/users/{userId}`

Updates user details within the organisation. Only provided fields will be updated.

**Path Parameters:**
- `orgId` (required): The ID of the organisation
- `userId` (required): The ID of the user to update

**Headers:**
- `X-User-ID` (required): The ID of the user performing the action

**Request Body:**
```json
{
  "firstName": "Updated First Name",
  "lastName": "Updated Last Name",
  "admin": true
}
```

**Response:**
- **200 OK**: User updated successfully
- **404 Not Found**: User or organisation not found

**Example:**
```bash
PUT /api/orgs/67890/users/abc123
X-User-ID: 12345
Content-Type: application/json

{
  "firstName": "Updated First Name",
  "admin": true
}
```

#### 5. Get User Membership
**GET** `/api/orgs/{orgId}/users/{userId}/membership`

Retrieves the membership information of a specific user within the organisation.

**Path Parameters:**
- `orgId` (required): The ID of the organisation
- `userId` (required): The ID of the user

**Response:**
- **200 OK**: User membership details
- **404 Not Found**: User or organisation not found

**Example:**
```bash
GET /api/orgs/67890/users/abc123/membership
```

### User Data Models

#### User Response
```json
{
  "id": "string",
  "username": "string",
  "email": "string",
  "firstName": "string",
  "lastName": "string",
  "admin": "boolean",
  "superAdmin": "boolean",
  "createdAt": "datetime",
  "updatedAt": "datetime",
  "createdBy": "string",
  "updatedBy": "string"
}
```

#### User Membership Response
```json
{
  "userId": "string",
  "orgId": "string",
  "joinedAt": "datetime",
  "invitedBy": "string",
  "isActive": "boolean"
}
```

## Notes

- All timestamps are in ISO 8601 format
- The API supports CORS for cross-origin requests
- Input validation is performed on all endpoints
- Error responses include detailed error messages and timestamps
- User management operations require the user to be authenticated via X-User-ID header
- When adding users to organisations, existing users are identified by email address
- User removal from organisations only affects the membership, not the user entity
