# AICLOPS — AI-Assisted Application Log Analyzer

Small Java command-line tool that reads an application log, finds common error patterns,
and explains them with suggested troubleshooting checks.

Course project for **CENG 459 — Cloud Technologies** (Term Project Topic 8).
Team: Mohammed Abdulrab, Khaled Baidan.

## What the project demonstrates (Topic 8 workflow)

1. A simple program written in **Java**
2. The program is put on **GitHub**
3. The program is cloned from GitHub
4. It is built and run in a **local Virtual Machine** (VirtualBox + Ubuntu Server)
5. The same project is carried to an **AWS EC2 virtual machine**
6. It is built and run there

> **Steps 5–6 were not performed.** An AWS account needs a payment method, and we chose not to
> provide one. The prepared EC2 procedure is in [docs/DEPLOYMENT.md](docs/DEPLOYMENT.md); it uses
> the same commands as the local Ubuntu VM.

## What the program does

Input: a log file, or log text pasted into the terminal.

For each problem it finds, it prints:

- the **severity** and **category** (for example `CRITICAL | Out of memory`)
- the **matching log lines** with line numbers
- a short **explanation**
- **suggested checks** — shown only, never executed

It has two modes:

| Mode | Needs an API key? | How it works |
|---|---|---|
| Rule-based analysis (default) | No | Transparent regular-expression rules, run locally |
| AI-assisted analysis (`--ai`, optional) | Yes | Sends only the flagged lines (secrets masked) to a configurable AI provider, after asking you |

AI output is always labelled `[AI-GENERATED ...]`. Rule-based output is labelled
`RULE-BASED ANALYSIS (local rules, no AI)`. The two are never mixed.

## Requirements

- Java 21 (JDK)
- Maven 3.9+
- Git

## Build

```bash
mvn clean package
```

This compiles the code, runs the unit tests, and creates `target/aiclops.jar`.

## Run

```bash
# Analyse a log file
java -jar target/aiclops.jar samples/app-errors.log

# Show fewer example lines per issue
java -jar target/aiclops.jar samples/server-issues.log --max-lines 2

# Paste log text, then type END on its own line
java -jar target/aiclops.jar --paste

# Help / version
java -jar target/aiclops.jar --help
java -jar target/aiclops.jar --version
```

Sample logs are in `samples/`:

| File | Contents |
|---|---|
| `app-errors.log` | Java service log: out of memory, connection refused, timeout, permission denied, null pointer, failed login, fatal error, warnings |
| `server-issues.log` | Server log: port in use, disk full, missing file, database error, missing class |
| `clean.log` | Healthy log, no issues expected |

## Detection rules

Each line is checked against the rules in order, and the first matching rule wins,
so specific problems are reported before generic ones.

| Category | Severity | Example patterns |
|---|---|---|
| Out of memory | CRITICAL | `OutOfMemoryError`, `Java heap space` |
| Disk full | CRITICAL | `No space left on device` |
| Stack overflow | HIGH | `StackOverflowError` |
| Database error | HIGH | `SQLException`, `Too many connections`, `deadlock` |
| Timeout | MEDIUM | `timed out`, `SocketTimeoutException` |
| Port already in use | HIGH | `Address already in use`, `BindException` |
| Connection failure | HIGH | `Connection refused`, `UnknownHostException` |
| Permission denied | HIGH | `Permission denied`, `AccessDeniedException` |
| Authentication failure | MEDIUM | `authentication failed`, `Unauthorized` |
| File not found | MEDIUM | `FileNotFoundException`, `No such file or directory` |
| Null pointer | HIGH | `NullPointerException` |
| Missing class / library | HIGH | `ClassNotFoundException`, `NoClassDefFoundError` |
| Fatal error | CRITICAL | `FATAL`, `SEVERE` |
| Other exception | MEDIUM | any `...Exception` / `...Error` class name |
| Error message | MEDIUM | `ERROR` log level |
| Warning | LOW | `WARN`, `WARNING` |

The rules are defined in
[`src/main/java/com/aiclops/analysis/RuleSet.java`](src/main/java/com/aiclops/analysis/RuleSet.java).

## Optional AI mode

The project does **not** need an API key. AI mode is an optional extra.

1. Copy `.env.example` to `.env` (or set environment variables) and fill in your own key:

   ```bash
   AICLOPS_AI_PROVIDER=anthropic        # or openai (any OpenAI-compatible endpoint)
   AICLOPS_AI_API_KEY=<your key>
   AICLOPS_AI_MODEL=                    # optional for anthropic (default claude-opus-5-5)
   ```

2. Run with `--ai`:

   ```bash
   java -jar target/aiclops.jar samples/app-errors.log --ai
   ```

3. The program shows exactly which lines would be sent and asks
   `Send these lines to the AI provider? [y/N]`. Nothing is sent unless you type `y`.

Privacy and safety:

- Only lines already flagged by the rules are sent (at most 5 per category, 30 in total,
  300 characters each) — never the whole log.
- Passwords, tokens, API keys, AWS access keys and e-mail addresses are masked before sending
  (and on screen).
- The API key is sent only in the HTTP header, never printed or logged.
- AI suggestions are displayed only. The program never runs any command.
- API usage may cost money with your provider. Check their pricing first.
- `.env` is in `.gitignore`. Never commit or share your key.

The AI clients use Java's built-in `java.net.http` (no extra libraries). The Anthropic client calls
the Messages API (`POST /v1/messages`); the `openai` provider works with any OpenAI-compatible
`/chat/completions` endpoint (set `AICLOPS_AI_BASE_URL` and `AICLOPS_AI_MODEL`).

## Tests

```bash
mvn test
```

The unit tests (JUnit 5) are in `tests/java` and cover the rules, the log loader, secret
masking, the AI prompt builder (only flagged lines, limits), AI configuration, JSON handling,
AI response parsing, and the command line. The tests make **no network calls**.

## Verified results

| Environment | Java / Maven | Result |
|---|---|---|
| Windows 10 laptop | Temurin 21.0.13.1 / Maven 3.9.16 | 43 tests passed, BUILD SUCCESS ([log](docs/build_and_test_output_windows.txt)) |
| Fresh clone from GitHub (Windows) | Temurin 21.0.13.1 / Maven 3.9.16 | 43 tests passed, BUILD SUCCESS ([log](docs/build_and_test_output_clone.txt)) |
| Local VM: Ubuntu Server 24.04.5 in VirtualBox 7.2 | OpenJDK 21.0.13.1 / Maven 3.8.7 | 43 tests passed, BUILD SUCCESS, program run ([log](docs/vm_build_and_test_output.txt)) |
| AWS EC2 | - | **not performed** (an AWS account needs a payment method) |

Real screenshots of each step are in [`evidence/`](evidence) (01-06). The slides are in
[`docs/Presentation.pdf`](docs/Presentation.pdf) / `.pptx`, with [speaker notes](docs/Speaker_Notes.md).
The final report PDF contains student ID numbers, so it is submitted separately and not stored in
this public repository.

## Running on Ubuntu (local VM or AWS EC2)

```bash
sudo apt update
sudo apt install -y git openjdk-21-jdk-headless maven
git clone https://github.com/engcryptoacademy-hue/AICLOPS.git
cd AICLOPS
mvn clean package
java -jar target/aiclops.jar samples/app-errors.log
```

## Project structure

```text
AICLOPS/
├── src/main/java/com/aiclops/
│   ├── Main.java, Options.java        command line
│   ├── analysis/                      log loading, rules, analyzer
│   ├── report/                        terminal output
│   └── ai/                            optional AI mode (config, masking, HTTP clients)
├── tests/java/                        JUnit 5 tests
├── samples/                           example logs
├── docs/                              report, presentation, diagram, test output
├── evidence/                          real screenshots of each workflow step
├── recordings/                        demonstration video (not pushed to GitHub)
├── PROJECT_PLAN.md                    phase checklist
├── pom.xml
├── .gitignore
└── .env.example
```

## Exit codes

- `0` — analysis completed (also when problems were found in the log)
- `1` — usage error, or the log file could not be read
