# AICLOPS — Project Plan and Checklist

**Project:** AICLOPS — AI-Assisted Application Log Analyzer
**Course:** CENG 459 — Cloud Technologies (Term Project Topic 8)
**Team:** Mohammed Abdulrab, Khaled Baidan (student IDs are kept out of the public repository)
**Project folder:** `E:\cloud project\AICLOPS`
**Spec:** `E:\cloud project\AICLOPS_Claude_Code_Project_Brief.md`

Status legend: `[x]` done and verified · `[ ]` not done · **PENDING** = waiting on a real action

---

## Required workflow (Topic 8) — the main grading path

1. [x] Simple Java program written
2. [x] Program pushed to GitHub
3. [x] Program cloned from GitHub
4. [x] Program run in a local Virtual Machine
5. [ ] Program carried to an AWS VM — skipped (no payment method)
6. [ ] Program run on the AWS VM — skipped

The AI feature is a small optional add-on. The program must work fully without an API key.

---

## Phase 1 — Inspect and plan (inspection done 2026-12-07)

### Environment found on the Windows host

| Item | Found | Notes |
|---|---|---|
| OS | Windows 10 Pro 22H2 (build 19045), 64-bit | |
| CPU / RAM | Intel i7-4600M, 2 cores / 4 threads, 15.8 GB RAM | ~5 GB free at inspection time |
| Disk C: | **only ~2 GB free** | Too small for VM disks or big installs |
| Disk E: | ~79 GB free | Project, VM disk and ISO will go here |
| Java | JDK **16.0.1** (Oracle) | Brief asks for Java 21 → install Temurin JDK 21 |
| Maven | **not installed** | Not on winget → download official Apache Maven zip to `E:\tools` |
| Git | 2.56.0 | `user.name` / `user.email` **not set** |
| GitHub CLI (`gh`) | not installed | Not needed: use github.com in the browser + Git Credential Manager |
| SSH client | Windows OpenSSH | Used for AWS |
| AWS CLI | not installed | Not needed: AWS Console in the browser is simpler and gives clear screenshots |
| VirtualBox | **6.1.18** installed | Old (end-of-life) release. Hyper-V/WSL2 is active on this PC, which can make VirtualBox slow or fail to start VMs |
| Existing VM "ubuntu" | 1 GB RAM, 1 CPU, 10 GB disk on C: | Disk file is 0 GB → Ubuntu was never installed. Will be left untouched |
| WSL2 | enabled (distro "OpenStack") | Reason Hyper-V is present |
| OBS Studio | 30.0.2 installed | For the screen-only recording |
| Python 3.12 | installed (matplotlib, Pillow, PyMuPDF present) | Needs `reportlab` + `python-pptx` for the PDF/PPTX |
| FFmpeg | installed | Can verify the recording file |

### Phase 1 checklist
- [x] Confirm project folder: `E:\cloud project`
- [x] Inspect Windows, Java, Maven, Git, VM, recording and doc tools
- [x] Create this `PROJECT_PLAN.md`
- [x] Team approved this plan with changes (2026-12-07)
- [x] Missing prerequisites installed on E: (verified 2026-12-07)
  - Temurin JDK 21.0.13.1 → `E:\tools\jdk-21` (official Adoptium zip, SHA-256 verified)
  - Apache Maven 3.9.16 → `E:\tools\apache-maven-3.9.16` (SHA-512 verified), local repo `E:\tools\m2repo`
  - Python venv `E:\tools\aiclops-venv` (reportlab 5.1.3, python-pptx 1.0.2, matplotlib, PyMuPDF)
  - Session setup: `. E:\tools\aiclops-env.ps1` (PowerShell) or `E:\tools\aiclops-env.cmd` (cmd). System Java 16 untouched.
  - Screenshot helper: `E:\tools\capture-screen.ps1 <name>` (run by the user only)

### Approved decisions (approved by the team on 2026-12-07, with changes)

General rule (R0): keep all project files, VM files, downloads, build outputs and documentation on **E:** wherever possible.

| # | Decision | Approved version |
|---|---|---|
| D1 | Java version | Eclipse Temurin JDK 21 installed on **E:** (`E:\tools\jdk-21`), not on C:. Build target: Java 21. Used via `JAVA_HOME` (no change to the system-wide Java 16). |
| D2 | Build tool | Maven 3.9.x, official zip from maven.apache.org, SHA-512 checksum verified, unpacked to `E:\tools`. Maven local repository on E: (`E:\tools\m2repo`). |
| D3 | Dependencies | Only JUnit 5 for tests. AI calls use Java's built-in `java.net.http` — no extra libraries. Output a single runnable JAR. |
| D4 | AI provider | **Optional and provider-configurable** (`AICLOPS_AI_PROVIDER`, `AICLOPS_AI_API_KEY`, `AICLOPS_AI_MODEL`). The application works completely without an API key. No paid API usage is required, and **no real API call is made without the team's approval**. Tests use no network. |
| D5 | GitHub repo | **Public** repository `AICLOPS`, on condition that no credentials, API keys, private files or secrets are committed (checked before every push). Push uses Git Credential Manager (browser sign-in, no token in chat). |
| D6 | Local VM | Keep the existing VirtualBox 6.1.18 and test it first. Upgrade is recommended **only if an actual compatibility problem occurs**. New VM `AICLOPS-VM` stored on E:, Ubuntu Server 24.04 LTS, 2 GB RAM, 2 vCPU, 20 GB dynamic disk, NAT. ISO downloaded to E:. |
| D7 | AWS VM | AWS Console (browser). Ubuntu 24.04 EC2, smallest suitable type (eligibility/pricing checked at that time, not assumed free), SSH only from your IP, key pair saved on E:. **No AWS resource is created and no charge incurred without explicit approval.** Stop/terminate after evidence is captured. |
| D8 | Screenshots | Genuine full-screen captures only, taken when you say the correct window is on screen. Saved to `evidence/`. |
| D9 | Recording | You run OBS (screen only, webcam off), output folder on E:. I give the settings checklist and tell you when to start/stop. |
| D10 | Docs tooling | `reportlab` and `python-pptx` installed inside a Python virtual environment on **E:** (`E:\tools\aiclops-venv`). |

The assistant stops and asks whenever an account login, payment, credential or manual action is required.

---

## Phase 2 — Implement (Windows host)
- [x] Maven project (`pom.xml`, `src/main/java`, `tests/java`, `samples/`)
- [x] Log input: file path or pasted text (`--paste`, ends with `END`)
- [x] Rule-based detector: 16 rules (out of memory, disk full, database, timeout, port in use, connection, permission, auth, file not found, null pointer, missing class, fatal, other exception, ERROR level, warning)
- [x] Output: severity/category, matching lines with line numbers, explanation, safe checks (never executed); secrets masked on screen
- [x] Optional AI mode (`--ai`): only flagged lines (max 30, masked), shows them and asks `[y/N]` before sending; output labelled `[AI-GENERATED ...]`; providers: anthropic (default) / OpenAI-compatible
- [x] Verified: with no key → "not configured, nothing was sent"; with a fake key and answer `n` → "Cancelled. Nothing was sent." **No real API call has been made.**
- [x] Unit tests: 43 JUnit 5 tests, no network calls
- [x] `README.md`, `.gitignore`, `.env.example`
- [x] `mvn clean package` → BUILD SUCCESS, Tests run: 43, Failures: 0, Errors: 0 (saved in `docs/build_and_test_output_windows.txt`)
- [x] App run on Windows with all 3 sample logs, paste mode, `--ai` without key, missing file (exit code 1)
- [x] Launchers: `run.cmd` (Windows menu / direct) and `run.sh` (Linux menu / direct). No web UI on purpose (brief: no dashboard).
- [x] Evidence: `01_java_version.png`, `02_application_running_windows.png` — real captures of a real PowerShell window (2026-12-07), window-only capture via `E:\tools\evidence-window.ps1`

## Phase 3 — GitHub (done 2026-12-07)
- [x] Repo-local Git identity = GitHub account `engcryptoacademy-hue` with its GitHub no-reply e-mail
- [x] `git init`, final secret/privacy scan (only fake test fixtures; no student IDs, no e-mail, no keys)
- [x] `gh repo create AICLOPS --public --push` -> https://github.com/engcryptoacademy-hue/AICLOPS (verified PUBLIC, anonymous HTTP 200, remote HEAD = local HEAD)
- [x] Cloned into a clean folder `E:\cloud project\clone-test` and built there: Tests run: 43, Failures 0, BUILD SUCCESS (`docs/build_and_test_output_clone.txt`)
- [x] Evidence: `03_github_repository.png` (signed-out InPrivate view), `04_clone_from_github.png`

## Phase 4 — Local VM
- [x] Ubuntu Server 24.04 cloud image OVA downloaded to E: (SHA-256 verified)
- [x] VM `AICLOPS-VM` created in `E:\VMs` (2 GB, 2 vCPU, 20 GB VDI, NAT + SSH forward 127.0.0.1:2222, cloud-init seed ISO)
- [x] **Compatibility problem found (2026-12-07):** VirtualBox 6.1.18 runs through Hyper-V ("NEM" mode, VT-x held by Hyper-V/WSL2). The Ubuntu 24.04 kernel panicked during boot (stack guard page / IO-APIC timer), also with 1 vCPU. → Upgrade recommended.
- [x] VirtualBox 7.2.22 installer downloaded to `E:\tools\downloads\virtualbox` (SHA-256 + Oracle signature verified)
- [x] VirtualBox 7.2.22 installed (2026-12-07) and retested: still runs through Hyper-V (NEM, "VT-x is not available"). Ubuntu 24.04 still does not boot: hangs in the initramfs (timer ticks stop, RAID6 benchmark never finishes) with 2 vCPU; with 1 vCPU kernel panic "IO-APIC + timer doesn't work". Also tried: SATA instead of SCSI, paravirt minimal/none, HPET on, 1 vCPU.
- [x] Team approved; applied via UAC on 2026-12-07 (restart done; VirtualBox log now shows "VT-x w/ nested paging"): turn the Windows hypervisor off (`bcdedit /set hypervisorlaunchtype off`) so VirtualBox gets VT-x directly. Undo after the project with `bcdedit /set hypervisorlaunchtype auto` + restart (WSL2 needs it).
- [x] VM boots (Ubuntu 24.04.5 LTS, host name aiclops-vm), cloud-init done, SSH via 127.0.0.1:2222 with key
- [x] `sudo apt install git openjdk-21-jdk-headless maven` (git 2.43.0, OpenJDK 21.0.13.1, Maven 3.8.7)
- [x] `git clone` from GitHub → `mvn -B clean package`: Tests run: 43, Failures 0, BUILD SUCCESS → app run, exit 0 (`docs/vm_build_and_test_output.txt`)
- [x] Evidence: `05_local_vm_running.png` (VirtualBox Manager), `06_application_running_local_vm.png` (VM console)

## Phase 5 — AWS VM — **SKIPPED (team decision 2026-12-07)**
An AWS account needs a payment method and the team decided not to provide one, so no AWS sign-in,
no resources and no charges. Documented honestly in README, DEPLOYMENT, report and slides; the
prepared EC2 procedure stays in `docs/DEPLOYMENT.md`. Items below are **not performed**.
- [ ] Cost explanation + current pricing/eligibility check
- [ ] You sign in to AWS (MFA etc. done by you)
- [ ] Approval → launch EC2 instance, SSH restricted to your IP
- [ ] SSH in, install Git + JDK 21 + Maven, clone, build, run
- [ ] Evidence: `07_aws_instance_console.png`, `08_ssh_connection.png`, `09_application_running_aws_vm.png`
- [ ] Stop/terminate instance; confirm no leftover EBS volumes / Elastic IPs

## Phase 6 — Evidence and recording (done 2026-12-07)
- [x] Evidence checklist below kept up to date (01-06 real window captures; 07-09 not performed)
- [x] OBS 30.0.2 profile/scene "AICLOPS": display capture only, no webcam source; 1920x1080, 30 fps
- [x] `recordings/Demonstration.mp4` recorded while the real workflow ran (Windows build + run, public GitHub page, fresh clone + build, Ubuntu VM clone + build + run, AWS "not performed" note, results slide); verified with ffprobe (h264 1920x1080, 284.8 s) and by checking frames. Not pushed to GitHub (git-ignored).

## Phase 7 — Final documentation (done 2026-12-07)
- [x] `docs/Architecture.png` (AWS shown as not deployed)
- [x] `docs/Final_Report.pdf` (13 pages, the 16 sections, real results only) — **kept local** (contains student IDs); generator `E:\tools\docgen\report.py`
- [x] `docs/Presentation.pptx` + `docs/Presentation.pdf` (11 slides, same layout; PowerPoint is not installed, so the PDF is drawn from the same slide definition) + `docs/Speaker_Notes.md` (slides 1-5 and 11 Mohammed, 6-10 Khaled); generator `E:\tools\docgen\slides.py`
- [x] Final verification and submission checklist

---

## Evidence checklist

| File | Status |
|---|---|
| `evidence/01_java_version.png` | DONE (verified) |
| `evidence/02_application_running_windows.png` | DONE (verified) |
| `evidence/03_github_repository.png` | DONE (verified) |
| `evidence/04_clone_from_github.png` | DONE (verified) |
| `evidence/05_local_vm_running.png` | DONE (verified) |
| `evidence/06_application_running_local_vm.png` | DONE (verified) |
| `evidence/07_aws_instance_console.png` | NOT PERFORMED (AWS skipped) |
| `evidence/08_ssh_connection.png` | NOT PERFORMED (AWS skipped) |
| `evidence/09_application_running_aws_vm.png` | NOT PERFORMED (AWS skipped) |
| `recordings/Demonstration.mp4` | DONE (verified, 4 min 45 s) |

## Open items
- Khaled Baidan's student ID: set `KHALED_ID` in `E:\tools\docgen\report.py` and run it again (only the report shows IDs)
- Instructor name (only if required): `INSTRUCTOR` in the same file
- After the project: `bcdedit /set hypervisorlaunchtype auto` (as administrator) + restart to turn WSL2/Hyper-V back on
