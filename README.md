# Decision Models Demo

A Spring Boot demo of Spring AI decision models. It classifies messages using decision questions and returns the model's answers and response metadata.

## Requirements

- Java 21
- A Typesafe API key for the configured Spring AI SystemOne model

## Configuration

The application reads the API key from the `TYPESAFE_API_KEY` environment variable via `src/main/resources/application.yaml`.

In PowerShell, set it for the current terminal session:

```powershell
$env:TYPESAFE_API_KEY = "your-api-key"
```

## Run

From the project directory:

```powershell
.\mvnw.cmd spring-boot:run
```

The application starts on `http://localhost:8080`.

## Endpoints

### `POST /moderate`

Submits a message for moderation. The model evaluates whether it is spam, its tone, and its topic. Send the message as plain text:

```powershell
curl.exe -X POST http://localhost:8080/moderate `
  -H "Content-Type: text/plain" `
  --data "I have been waiting two weeks for my order."
```

The response contains the decision answers keyed by question name and the model response metadata:

```json
{
  "answers": {
    "spam": {},
    "tone": {},
    "topic": {}
  },
  "metadata": {}
}
```

The answer objects and metadata fields depend on the Spring AI decision response.

### `GET /test`

Runs a sample prompt with yes/no, choice, and score questions about a defective pair of headphones.

### `GET /test2`

Runs a sample topic-classification prompt about a delayed order.
