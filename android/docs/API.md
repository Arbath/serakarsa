# Android API integration

## Sources and scope

Use this guide to locate a contract. The Postman collection documents backend behavior. Android source shows what the client actually sends and consumes. Index entries do not imply Android support.

Local collection: `D:\code\project\kotlin-jetpack\postman\Serakarsa.postman_collection.json`. This machine-specific file stays outside Git. If unavailable, request access or the selected definition before relying on undocumented details.

## Transport and shared conventions

Postman uses `{{baseUrl}}` plus the full paths below. No version segment is present. Android reads `BuildConfig.BASE_URL` from the network module, configured via `API_BASE_URL` in local.properties. Retrofit paths are relative to the API base. Avoid doubling `/api/`. Health is outside that prefix.

- Requests use GET, POST, PATCH and DELETE. Body examples use raw JSON with `Content-Type: application/json` and usually snake_case keys. No shared pagination, filtering, sorting or multipart convention was found.
- Collection requests set `Accept: application/json`. For the two streams, descriptions specify `text/event-stream`. Use the Android EventSource implementations. Sensor replay uses `Last-Event-ID`. Chat uses `message_id` and optionally `last_event_id`. Some Postman parameters are disabled by default.
- Typical JSON envelopes carry `success`, `status`, `code`, `message`, `path`, `timestamp`, `errors`, `meta` and `data`. Check both HTTP status and operation outcome. Health has its own shape. HTTP 204 has no body.
- Examples include 200/201 for success, 202 for accepted or pending work, 400 for invalid requests, 401/403 for authentication or permission failures, 404 for missing resources, 409 for conflicts and 422 for validation. Check each request for specific codes and error details.
- Check date formats, timezone and nullability per field. Schedule creation specifies UTC. Examples alone do not establish required fields or a universal null policy.

## Authentication and sessions

The collection inherits Bearer auth except for explicit public requests. Use `Authorization: Bearer <access_token>` on protected calls. Both stream descriptions also allow a token query parameter. Android uses the authenticated client. Bearer auth does not confer admin permissions.

Registration returns 202 and requires OTP verification using `registration_id` and `otp`. Login uses `identifier` and `password`. Android distinguishes active login (200) from pending registration (202). Follow AuthRepositoryImpl for verification and credential persistence. Do not start an active session from 202.

AuthInterceptor attaches credentials. On an authenticated 401, TokenAuthenticator checks session identity and uses a separate client for refresh with `refresh_token`. A successful refresh can retry the original request. Missing refresh credentials or refresh rejection (401/403) can invalidate the session. Network failures alone do not. Logout uses Bearer auth and the refresh token. See SessionCleanupManager for device cleanup and local invalidation.

## Endpoint index

Each heading matches a Postman folder. Preserve colon parameters when looking up templates. Android may use different placeholder names.

### Health

| Method | Path | Auth | Postman request / purpose |
|---|---|---|---|
| GET | `/health` | Public | Health check |

### Auth

| Method | Path | Auth | Postman request / purpose |
|---|---|---|---|
| POST | `/api/auth/register` | Public | Register a new user |
| POST | `/api/auth/register/verify` | Public | Verify registration OTP |
| POST | `/api/auth/login` | Public | Login |
| POST | `/api/auth/logout` | Bearer | Logout |
| POST | `/api/auth/refresh` | Public | Refresh tokens |
| POST | `/api/auth/reset-password/verify` | Public | Reset password with OTP |
| POST | `/api/auth/otp` | Public | Request an OTP |
| POST | `/api/auth/otp/verify` | Public | Verify an OTP |

### Notification

| Method | Path | Auth | Postman request / purpose |
|---|---|---|---|
| GET | `/api/user/notifications` | Bearer | List the current user's notifications |
| POST | `/api/user/notifications` | Bearer | Broadcast a notification to an FCM topic (admin only) |
| PATCH | `/api/user/notifications/read-all` | Bearer | Mark all notifications as read |
| GET | `/api/user/notification/:notif_id` | Bearer | Get a notification |
| DELETE | `/api/user/notification/:notif_id` | Bearer | Delete a notification (owner only) |
| PATCH | `/api/user/notification/:notif_id/read` | Bearer | Mark a notification as read |
| POST | `/api/user/:user_id/notification` | Bearer | Create a notification for a user (admin only) |

### Device

| Method | Path | Auth | Postman request / purpose |
|---|---|---|---|
| GET | `/api/user/devices` | Bearer | List the current user's devices |
| POST | `/api/user/devices` | Bearer | Register a device |
| GET | `/api/user/device/:device_id` | Bearer | Get a device |
| DELETE | `/api/user/device/:device_id` | Bearer | Delete a device |

### User

| Method | Path | Auth | Postman request / purpose |
|---|---|---|---|
| GET | `/api/user/me` | Bearer | Get the current user's profile |
| PATCH | `/api/user/me` | Bearer | Update the current user's profile |
| GET | `/api/user` | Bearer | List all users (admin only) |
| POST | `/api/user` | Bearer | Create a user (admin only) |
| GET | `/api/user/:user_id` | Bearer | Get a user by ID (admin only) |
| PATCH | `/api/user/:user_id` | Bearer | Update a user (admin only) |
| DELETE | `/api/user/:user_id` | Bearer | Delete a user (admin only) |
| POST | `/api/user/:user_id/reset-password` | Bearer | Reset a user's password (admin only) |

### IoT Device Features

| Method | Path | Auth | Postman request / purpose |
|---|---|---|---|
| GET | `/api/iot/admin/device/feature` | Bearer | List all IoT device features (admin only) |
| POST | `/api/iot/admin/device/feature` | Bearer | Create an IoT device feature (admin only) |
| GET | `/api/iot/admin/device/feature/:feature_id` | Bearer | Get an IoT device feature by ID (admin only) |
| PATCH | `/api/iot/admin/device/feature/:feature_id` | Bearer | Update an IoT device feature (admin only) |
| DELETE | `/api/iot/admin/device/feature/:feature_id` | Bearer | Delete an IoT device feature (admin only) |

### IoT Devices

| Method | Path | Auth | Postman request / purpose |
|---|---|---|---|
| GET | `/api/iot/admin/device` | Bearer | List all IoT devices (admin only) |
| POST | `/api/iot/admin/device` | Bearer | Register a new IoT device (admin only) |
| DELETE | `/api/iot/admin/device/:device_id` | Bearer | Permanently delete an IoT device (admin only) |
| GET | `/api/iot/device` | Bearer | List IoT devices owned by the current user |
| GET | `/api/iot/device/:device_id` | Bearer | Get detail of an IoT device |
| PATCH | `/api/iot/device/:device_id` | Bearer | Update an IoT device |
| DELETE | `/api/iot/device/:device_id` | Bearer | Unbind the current user from an IoT device |

### IoT Sensors

| Method | Path | Auth | Postman request / purpose |
|---|---|---|---|
| POST | `/api/iot/admin/device/:device_id/sensor` | Bearer | Add a sensor to an IoT device (admin only) |
| GET | `/api/iot/admin/device/:device_id/sensor` | Bearer | List all sensors of an IoT device (admin only) |
| DELETE | `/api/iot/admin/device/sensor/:sensor_id` | Bearer | Delete a sensor (admin only) |
| GET | `/api/iot/device/:device_id/sensor` | Bearer | List sensors attached to a device |
| PATCH | `/api/iot/device/:device_id/sensor/:sensor_id` | Bearer | Update a sensor on an IoT device |

### IoT Relays

| Method | Path | Auth | Postman request / purpose |
|---|---|---|---|
| POST | `/api/iot/admin/device/:device_id/relay` | Bearer | Add a relay to an IoT device (admin only) |
| DELETE | `/api/iot/admin/device/relay/:relay_id` | Bearer | Delete a relay (admin only) |
| GET | `/api/iot/device/:device_id/relay` | Bearer | List relays attached to a device |
| POST | `/api/iot/device/:device_id/relay/command` | Bearer | Send a live MQTT command to one or more relays |
| GET | `/api/iot/device/:device_id/relay/:relay_id` | Bearer | Get a relay by ID |
| PATCH | `/api/iot/device/:device_id/relay/:relay_id` | Bearer | Update a relay on an IoT device |

### IoT Relay Schedules

| Method | Path | Auth | Postman request / purpose |
|---|---|---|---|
| GET | `/api/iot/device/:device_id/relay/schedule` | Bearer | List relay schedules for a device |
| POST | `/api/iot/device/:device_id/relay/schedule` | Bearer | Create a DB-synced relay schedule (UTC) |
| GET | `/api/iot/device/:device_id/relay/schedule/:scheduler_id` | Bearer | Get a relay schedule by ID |
| PATCH | `/api/iot/device/:device_id/relay/schedule/:scheduler_id` | Bearer | Update a relay schedule |
| DELETE | `/api/iot/device/:device_id/relay/schedule/:scheduler_id` | Bearer | Delete a relay schedule |

### IoT Streaming

| Method | Path | Auth | Postman request / purpose |
|---|---|---|---|
| GET | `/api/iot/stream/device/:device_id/sensor/:sensor_id` | Bearer | Stream real-time sensor telemetry via Server-Sent Events (SSE) |

### Agent

| Method | Path | Auth | Postman request / purpose |
|---|---|---|---|
| POST | `/api/agent/chat` | Bearer | Send a chat message to Sera AI Agent |
| DELETE | `/api/agent/chat` | Bearer | Clear the authenticated user's chat history and pending approvals |
| GET | `/api/agent/chat/response` | Bearer | Stream Sera AI Agent events over Server-Sent Events (SSE) |
| GET | `/api/agent/chat/history` | Bearer | Get the authenticated user's chat history with Sera |
| GET | `/api/agent/chat/approvals` | Bearer | List pending Human-in-the-Loop approvals proposed by Sera |
| POST | `/api/agent/chat/approval/:approval_id` | Bearer | Approve or reject a pending Sera HITL action |

## Android integration map

Paths below start at `<module>/src/main/java/com/teknohole/serakarsa/<module>/`, replacing both occurrences with the directory in the middle column.

| Responsibility | Module | Relative path |
|---|---|---|
| Clients and injection | core/network | `di/NetworkModule.kt` |
| Credentials and refresh | core/network | `AuthInterceptor.kt`, `TokenAuthenticator.kt`, `source/remote/RefreshApiService.kt` |
| Envelope | core/network | `model/BaseResponse.kt` |
| HTTP error mapping | core/common | `utils/SaveApiCall.kt` (safeApiCall) |
| Shared service and binding | core/data | `source/remote/api/GlobalIotApiService.kt`, `di/ApiModule.kt` |
| Relay response and mapping | core/data | `source/remote/dto/iot/RelayResponseDto.kt`, `mapper/IotRelayMapper.kt` |
| Shared repository | core/data | `repository/GlobalIotRepositoryImpl.kt` |
| Authentication | feature/auth | `data/source/remote/api/AuthApiService.kt`, `data/repository/AuthRepositoryImpl.kt` |
| Agent HTTP and SSE | feature/aichat | `data/source/remote/api/AiChatApiService.kt`, `data/source/remote/api/AiChatStreamingApiImpl.kt` |

## Integration workflow

1. Match the folder, method and path. Check auth inheritance, request description and relevant examples.
2. Trace a neighboring call through its injected client, service, DTOs, data source, mapper and repository. Extend the owning components and connect the consumer as needed.
3. Test successful and failed responses with fixtures. See RelayApiTest.kt or AiChatContractTest.kt. Consult [architecture](ARCHITECTURE.md) for boundary changes and [conventions](CONVENTIONS.md) for unfamiliar patterns.

## Contract limits

- Postman examples use object-shaped `errors`. Android BaseResponse declares a nullable string and omits `meta`. Verify actual decoding before relying on these fields.
- SSE success examples contain empty objects. They cannot establish event payload schemas. Some client calls use Unit and discard documented response fields.
- Several action scripts check `confirm_action` before sending. This is a Postman safeguard, not a backend permission. Approval can execute a real action.

## Context and maintenance

For API tasks only, read the relevant sections. Parse collection JSON recursively outside model context and select just the matching request. Inspect parent auth, scripts affecting that call and examples only as needed. Never dump the collection, execute scripts during lookup or resolve secrets. Check client code before introducing patterns. Expand only to resolve dependencies. Report missing or conflicting evidence without guessing.

Update the index for added, renamed or removed requests. Revise shared rules and paths when contracts or entry points change. Keep UI-only changes and temporary coverage reports out of this guide.
