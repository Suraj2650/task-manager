# Task Manager Service

A plain Java 17, in-memory task manager. It exposes REST-like Java methods rather than HTTP endpoints: every `TaskApi` operation returns an `ApiResponse` holding a status code and JSON body. No framework, JSON library, or test library is used.

## Requirements and scope

The project supports validated CRUD, subtasks, AI/rule-based task creation, task breakdown, idempotent creation, filtering, search, sorting, pagination, and task events. Data is intentionally in memory, so restarting the program clears tasks.

## Package structure

```text
src/
  api/         ApiResponse, TaskApi, JSON/error response helpers
  app/         Main demonstration and JDK-only TestRunner
  event/       Observer interface and listeners
  exception/   API exception hierarchy and field validation issues
  model/       Immutable Task, request/query models, Priority enum
  parser/      TaskParser strategies, LLM boundary, parser factory
  repository/  TaskRepository interface and singleton in-memory implementation
  service/     Business rules, filters, sorting, idempotency, breakdown strategies
```

## Build and run

Install a JDK 17 or later and make sure `javac` and `java` are available on your PATH.

From the project folder:

```powershell
New-Item -ItemType Directory -Force out | Out-Null
javac -d out (Get-ChildItem -Recurse -File src -Filter *.java | ForEach-Object FullName)
java -cp out app.Main
java -cp out app.TestRunner
```

`Main` is an offline demo, so it deliberately uses `RuleBasedTaskParser` and `RuleBasedBreakdownStrategy`. `TestRunner` prints `PASS` for each assertion and requires no network connection.

## LLM configuration

The instructor-provided production implementation of `LlmClient` should be supplied where an LLM parser/strategy is constructed. Set the API key only in your shell session; do not put it in source code or commit it.

```powershell
$env:LLM_API_KEY = "your-key-for-this-terminal-only"
```

If an LLM operation is attempted without the variable, the API returns `503 SERVICE_UNAVAILABLE`. Model failures, timeouts, malformed replies, or invalid parsed model values return `502 BAD_GATEWAY`; no task is saved. The offline strategies remain available for local demos.

## TaskApi operations

| Operation | Success | Error statuses | Notes |
|---|---:|---:|---|
| `createTask(TaskRequest, key)` | 201 | 400, 422 | Saves a validated task; key is optional |
| `getTask(id)` | 200 | 404 | Gets one task |
| `listTasks(TaskQuery)` | 200 | 400 | Filter/search/sort/page together |
| `listByPriority(level)` | 200 | 400 | Priority must be LOW, MEDIUM, or HIGH |
| `updateTask(id, TaskRequest)` | 200 | 400, 404 | Revalidates all input |
| `deleteTask(id)` | 200 | 404 | Also deletes descendant subtasks |
| `createSubtask(parentId, TaskRequest)` | 201 | 400, 404 | A subtask cannot have subtasks |
| `listSubtasks(parentId)` | 200 | 404 | Lists direct children |
| `createTaskFromText(text, key)` | 201 | 400, 422, 502, 503 | Parsed data follows normal validation |
| `breakDownTask(id, key)` | 201 | 400, 404, 422, 502, 503 | Produces and saves subtasks atomically |

Examples are printed by `Main`; the contract and exact error shape are in [API_CONTRACT.md](API_CONTRACT.md).

## Example calls and printed responses

`Main` prints each response in the following `HTTP <status>` plus JSON format. These are abbreviated bodies; live values such as `id` and `createdAt` vary.

| Operation | Example call | Printed response |
|---|---|---|
| Create | `api.createTask(request, "create-1")` | `HTTP 201` + created task JSON |
| Get | `api.getTask(1)` | `HTTP 200` + task JSON |
| List | `api.listTasks(new TaskQuery.Builder().search("resume").build())` | `HTTP 200` + task array JSON |
| List by priority | `api.listByPriority("HIGH")` | `HTTP 200` + HIGH-priority task array |
| Update | `api.updateTask(1, request)` | `HTTP 200` + updated task JSON |
| Delete | `api.deleteTask(1)` | `HTTP 200` + `{"message":"Task deleted"}` |
| Create subtask | `api.createSubtask(1, request)` | `HTTP 201` + child task JSON with `parentId: 1` |
| List subtasks | `api.listSubtasks(1)` | `HTTP 200` + child-task array JSON |
| Create from text | `api.createTaskFromText("Remind me to call recruiter tomorrow", "text-1")` | `HTTP 201` + validated task JSON |
| Break down | `api.breakDownTask(1, "break-1")` | `HTTP 201` + created-subtask array JSON |
| Validation failure | `api.createTask(new TaskRequest("", "", "yes", "2026-02-30", "URGENT"), null)` | `HTTP 400` + the validation error JSON shown below |

```text
HTTP 400
{"error":{"code":"VALIDATION_ERROR","message":"Validation failed","details":[{"field":"title","issue":"must not be empty"}]}}
```

## Design choices and patterns

| Pattern / principle | Where it appears |
|---|---|
| Builder | Immutable `Task` and optional `TaskQuery` |
| Singleton | `InMemoryTaskRepository` and `IdempotencyStore` |
| Factory | `ParserFactory` selects LLM or offline parser |
| Strategy | Parsers, breakdown strategies, task filters, sorting strategies |
| Observer | `TaskEventListener`, `ConsoleLogListener`, `AuditTrailListener` |
| Dependency inversion | `TaskService` receives `TaskRepository` interface |
| Single responsibility | API formatting, business rules, storage, parsing, and events are separate |

### In-memory singleton and thread safety

`InMemoryTaskRepository` and `IdempotencyStore` are eager singletons with private constructors and `getInstance()` accessors. Their state-changing/check-and-save methods are synchronized: task ID assignment and storage are protected in the repository, while idempotency replay/action/response recording is atomic in the idempotency store. This is sufficient for the assignment's single-process in-memory service; persistent multi-process storage would require a database-level approach.

## LLM prompts and safety

`TaskParser` has the documented strategy signature `parse(String text, String today)`. Task creation supplies today’s ISO date and requests only a small JSON object with `title`, `description`, `dueDate`, and optional `recurrence`. The core `Task` model in the brief has no recurrence field, so recurrence is retained by `ParsedTask` during parsing while a created task receives the specified defaults of `completed=false` and `priority=MEDIUM`. The breakdown prompt requests exactly one `title|description` subtask per line. Fixed formats make JDK-only parsing reliable.

Neither parser trusts model output: it becomes a `TaskRequest` and passes through the same service validation as manual creation. A malformed breakdown is rejected before any child is saved.

## AI-test hardening performed

The included `TestRunner` checks core CRUD, multiple field errors, unknown IDs, idempotent replay/conflicts, subtask rules, priority filtering, case-insensitive search, out-of-range pagination, event notifications, offline parsing, fake-LLM timeouts, malformed model JSON, malformed breakdown output, and verifies that an idempotent AI retry does not call the fake client twice. Its test-only parser/strategy constructors bypass the key check solely so these tests remain offline.

## Submission checklist

1. Replace only the `LlmClient` boundary with the instructor’s supplied implementation, preserving the rest of the project.
2. Run `Main` and `TestRunner` from a clean Java 17 build.
3. Verify that no `.env`, API key, `out/`, or IDE folder is tracked.
4. Create/push the GitHub repository, then submit its URL.
