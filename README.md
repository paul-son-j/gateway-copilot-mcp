# gateway-copilot

An MCP server that lets an AI assistant answer questions about an API gateway: which APIs exist, what each one requires, and why a request was rejected.

Built with Java 21, Spring Boot 4 and Spring AI 2.

## The problem

When an API call fails with a 401, 403 or 429, the status code rarely tells the whole story. Someone has to find the request in the logs, look up the API's policies and compare the two by hand.

gateway-copilot does that comparison and gives the assistant the answer. You ask:

> Why did request req-005 fail, and what do I need to fix it?

The assistant calls `explain_rejection` and gets:

```json
{
  "requestId": "req-005",
  "apiName": "Profiles API",
  "status": 403,
  "policy": "SCOPE",
  "reason": "The token is missing: profiles.write",
  "howToFix": "Request a new token that includes the missing scopes."
}
```

## Tools

| Tool | Input | What it does |
|---|---|---|
| `list_apis` | `team`, `nameContains` (both optional) | Searches the API catalogue |
| `get_api_policies` | `apiId` | Returns auth type, required scopes, subscription rule and rate limit |
| `explain_rejection` | `requestId` | Says which policy blocked a request, why, and how to fix it |
| `ping` | none | Checks that the server is running |

The assistant can chain them. "What do I need to call the Orders API?" uses `list_apis` to find the API, then `get_api_policies` to read its rules.

## How it works

```mermaid
flowchart LR
    U[User] --> H[Claude Desktop]
    H <-->|JSON-RPC over stdio| S[gateway-copilot]
    S --> T[MCP tools]
    T --> V[Services]
    V --> R[Repositories]
    R --> D[(JSON mock data)]
```

Claude Desktop starts the server once as a child process and keeps it running. The model chooses a tool, Claude Desktop sends the call over stdin, and the server replies over stdout.

## How a rejection is explained

The reason is not stored in the request log. The server works it out by comparing the request with the API's policy.

| Status | Check | Result |
|---|---|---|
| 401 | A subscription is required and no key was sent | `SUBSCRIPTION` |
| 401 | The API uses OAuth and the token is missing or expired | `AUTHENTICATION` |
| 403 | The token lacks a required scope | `SCOPE` |
| 429 | Requests in the last minute are over the limit | `RATE_LIMIT` |
| 5xx | Not a policy rejection | `UNKNOWN`, with advice to check the backend |
| Other | Nothing in the log explains it | `UNKNOWN` |

## Design decisions

- **It says "unknown" instead of guessing.** A confident wrong answer costs more time than an honest gap.
- **An empty search is not an error.** `list_apis` returns `[]` when nothing matches. A lookup with a wrong API id returns an error that tells the assistant to use `list_apis`.
- **Each fact lives in one place.** Auth type and rate limit are stored only with the API, and scopes and subscription rules only with the policy, so the two files can't disagree.
- **Bad data stops the server at startup**, not in the middle of a conversation.
- **Logs go to a file.** With the stdio transport, stdout carries the protocol messages, so a stray print would break the connection.

## Run it

You need Java 21 and Claude Desktop. These steps are for macOS.

1. Build the jar:

   ```bash
   git clone https://github.com/paul-son-j/gateway-copilot-mcp.git
   cd gateway-copilot-mcp
   ./mvnw clean package
   ```

2. Add the server to `~/Library/Application Support/Claude/claude_desktop_config.json`, using absolute paths:

   ```json
   {
     "mcpServers": {
       "gateway-copilot": {
         "command": "/absolute/path/to/java",
         "args": ["-jar", "/absolute/path/to/gateway-copilot-mcp/target/gateway-copilot-mcp-0.0.1-SNAPSHOT.jar"]
       }
     }
   }
   ```

   To find your Java path, run `echo "$(/usr/libexec/java_home -v 21)/bin/java"`.

3. Quit Claude Desktop completely, reopen it, and ask: "What do I need to call the Orders API?"

## Tests

```bash
./mvnw test
```

## Limits

- All data is invented. The server reads JSON files and does not connect to a real gateway.
- It runs locally over stdio for one user.

## Next steps

- Unit tests for each rejection rule
- An adapter for a real gateway's logs and policies