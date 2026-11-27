# API Contract

## Response envelope

Every public operation returns `ApiResponse`:

```text
status: HTTP-like integer status
body: JSON string
```

Successful task bodies are a task object or an array of task objects. A task contains `id`, `title`, `description`, `completed`, `dueDate`, `priority`, `parentId`, and `createdAt`.

Every error uses this same shape:

```json
{
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Validation failed",
    "details": [
      { "field": "title", "issue": "must not be empty" }
    ]
  }
}
```

`code` and `message` are always JSON strings. `details` is an empty array for errors that are not field-validation errors.

## Operations

| Method | Parameters | Success | Errors |
|---|---|---:|---|
| `createTask` | `TaskRequest request`, optional idempotency key | 201, created task | 400, 422 |
| `getTask` | task ID | 200, task | 404 |
| `listTasks` | optional `TaskQuery` | 200, task array | 400 |
| `listByPriority` | priority level string | 200, task array | 400 |
| `updateTask` | task ID, `TaskRequest` | 200, updated task | 400, 404 |
| `deleteTask` | task ID | 200, message | 404 |
| `createSubtask` | parent ID, `TaskRequest` | 201, child task | 400, 404 |
| `listSubtasks` | parent ID | 200, task array | 404 |
| `createTaskFromText` | text, optional idempotency key | 201, task | 400, 422, 502, 503 |
| `breakDownTask` | task ID, optional idempotency key | 201, child-task array | 400, 404, 422, 502, 503 |

## Validation rules

- `title` and `description` cannot be blank.
- `completed` is required and must be `"true"` or `"false"`.
- `dueDate`, if supplied, must be a real ISO `YYYY-MM-DD` date.
- `priority`, if supplied, must be `LOW`, `MEDIUM`, or `HIGH`; omitted priority defaults to `MEDIUM`.
- A missing task ID returns 404.
- A subtask cannot be given subtasks or be broken down.
- Page and page size must be positive. The defaults are page 1 and size 10. A page beyond the last task returns `[]` with status 200.
- `sortBy` is `createdAt` or `dueDate`; `order` is `asc` or `desc` and requires `sortBy`.

## Error codes

| Status | Code | Meaning |
|---:|---|---|
| 400 | `VALIDATION_ERROR` | Request input or query parameter is invalid |
| 404 | `NOT_FOUND` | Requested task does not exist |
| 422 | `IDEMPOTENCY_CONFLICT` | Existing idempotency key has different request content |
| 502 | `BAD_GATEWAY` | Model call failed, timed out, or returned malformed/invalid output |
| 503 | `SERVICE_UNAVAILABLE` | Required `LLM_API_KEY` is missing |
| 500 | `INTERNAL_ERROR` | Unhandled failure at the API boundary |

## Idempotency

`createTask`, `createTaskFromText`, and `breakDownTask` accept an optional idempotency key.

- First successful request for a key executes and is stored.
- Same key with the same request fingerprint returns the stored response without creating or parsing again.
- Same key with a different fingerprint returns 422.
- Failed responses are not stored, so the caller may retry with the same key.

## Query behavior

`TaskQuery` may combine:

- `completed`
- `priority`
- `search` (case-insensitive title or description match)
- `sortBy` + `order`
- `page` + `pageSize`

Filters run first, followed by sorting and then pagination.
