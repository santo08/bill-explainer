# Bill Explainer

[![CI](https://github.com/santo08/bill-explainer/actions/workflows/ci.yml/badge.svg)](https://github.com/santo08/bill-explainer/actions/workflows/ci.yml)
![Java 17](https://img.shields.io/badge/Java-17-blue)
![Spring Boot 4](https://img.shields.io/badge/Spring%20Boot-4-6DB33F)
![Claude API](https://img.shields.io/badge/Claude-Opus%205.5-D97757)

A Spring Boot service that turns a utility bill into a plain-language explanation a customer can read in thirty seconds, using the Claude API with **structured output**.

"Why is my bill higher this month?" is one of the most common reasons customers call a utility. This service answers it before they pick up the phone, without letting a language model anywhere near the numbers.

## How it keeps the numbers honest

| Concern | What the code does |
|---|---|
| The model could invent or miscalculate a figure | Usage per day and the percentage changes are computed in Java (`BillFacts`). The prompt tells Claude to use only the figures given. |
| A charge could be dropped or made up | The response is built by walking the bill's own charges. Claude only supplies the sentence for each one; an extra label from the model is ignored. |
| Free-text answers are hard to parse | The SDK derives a JSON schema from the `BillExplanation` record and the API constrains the reply to it, so the result arrives as a typed Java object. |
| A bill that doesn't add up | Rejected with `422` before any API call is made, so no tokens are spent on bad input. |
| The API is down or declines a request | Server-side fallbacks retry a declined request on another model. If it still fails, the API returns `503` with a calm message; the bill itself is unaffected. |
| Cost | Effort is set to `low` (short, routine writing) and the system prompt never changes, so it can be cached. |

```mermaid
sequenceDiagram
    participant C as Client
    participant S as ExplainService
    participant F as BillFacts (Java)
    participant A as Claude API
    C->>S: POST /api/explanations (bill JSON)
    S->>S: validate: charges add up to total
    S->>F: days, kWh per day, % change
    S->>A: system prompt + bill + derived facts, output schema
    A-->>S: BillExplanation (typed)
    S-->>C: amounts from the bill + wording from Claude
```

## Run it

You need Java 17 and Claude API credentials: sign in with `ant auth login`, or set `ANTHROPIC_API_KEY`.

```bash
./mvnw spring-boot:run
curl -s -X POST localhost:8083/api/explanations \
  -H 'Content-Type: application/json' -d @examples/bill.json
```

The response looks like this (the wording varies from run to run):

```json
{
  "accountNumber": "ACC-1001",
  "total": 102.03,
  "dueDate": "2026-12-21",
  "facts": { "billingDays": 30, "averageDailyKwh": 20.8, "changeVsPreviousPercent": 25.0, "changeVsLastYearPercent": -10.7 },
  "summary": "Hi Maria, your bill is $102.03 and is due December 21. ...",
  "charges": [
    { "label": "Energy charge", "amount": 71.25, "explanation": "..." }
  ],
  "usageInsight": "...",
  "savingTips": ["..."]
}
```

Settings are in `application.properties`: `explainer.model` (default `claude-opus-5-5`), `explainer.effort` and `explainer.max-tokens`.

## Tests

```bash
./mvnw verify
```

The 11 tests cover the derived figures, the prompt contents, the consistency check and the full HTTP layer. The Claude call is replaced by a mock, so the tests need no key and make no network calls.

## Tech

Java 17, Spring Boot 4, the official Anthropic Java SDK (`com.anthropic:anthropic-java`), Bean Validation, RFC 9457 problem details, JUnit 5, Mockito, Docker, GitHub Actions.

## Related

The bills come from [utility-billing-platform](https://github.com/santo08/utility-billing-platform); the sample in `examples/bill.json` matches its demo data.
