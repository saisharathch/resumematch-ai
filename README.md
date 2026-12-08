# ResumeMatch AI — Java edition
Free local-first resume scanner and editor using Java 21, Spring Boot, Maven, vanilla HTML/CSS/JS, PDFBox, Apache POI, SQLite JDBC and optional Ollama.

## Run
Install JDK 21 and Maven 3.9+, then open a terminal in this project:
    mvn test
    mvn spring-boot:run
Open http://127.0.0.1:8000 in your browser. No API key, domain or cloud hosting needed. The server binds to loopback only. Do not expose it publicly without authentication and security review.

## Optional local AI
Install Ollama and download a model compatible with your computer, e.g. run:
    ollama pull qwen2.5:3b
Keep Ollama running; select the installed model in the website. The server communicates only with localhost:11434. Review AI-generated claims before exporting. The deterministic scanner works without Ollama.

## Architecture
Browser UI -> Spring REST controller -> Matcher / PDFBox + POI / local Ollama HTTP client / SQLite / POI DOCX export.
The backend stores scan timestamps and aggregate scores only. The keyword engine uses case-insensitive phrase boundaries and curated aliases; add extra terms for other domains. Hard and other terms weight 3; selected soft terms weight 1. Score = 100 x matched weights / detected weights. Repetition does not increase it. No detected terms = N/A. It is not Jobscan's proprietary score or a hiring probability. Text checks are not complete ATS layout validation. Qualification and eligibility cues require human confirmation.
The draft editor supports manual editing, optional model-generated drafts, rescanning and approved DOCX exports. PDF extraction supports text PDFs, not image-only scans. DOCX parser reads paragraphs and tables; the export uses an original simple single-column format.

## Future technical increments
Separate document, scan, AI and history services; add a dynamic requirement extraction stage with structured evidence per criterion; add local semantic embeddings and claim verification; add document layout validation, rich resume editing, version history, PDF export, auth and deployment hardening. React/TypeScript may replace the static frontend when the product expands.

## Tests
Matcher unit tests: mvn test.
This environment has the Java 21 runtime but no Java compiler or Maven; the Spring Boot build and Java tests have not been executed. Full Spring Boot dependency resolution and integration run must be performed on your computer.

## Improvement library (v2)
After scanning, record eligibility as Unknown, Confirmed or Not met. Add confirmed evidence, generate or manually edit a draft, audit changed lines, rescan, and approve before saving a named revision. Restore a revision to reuse the original resume, JD, draft, evidence, extra terms and eligibility answers. Restoring requires fresh approval before exporting. The audit flags new/modified lines, including legitimate paraphrases, and cannot verify the truth of a claim. Eligibility answers are separate from keyword scoring. Never interpret the score as an employer's screening decision.

Revision snapshots are saved explicitly in local `improvements.db` (unencrypted, contains personal information); scan history remains in `history.db`. Do not commit these databases or expose the loopback application to the internet. Delete individual snapshots from the UI when no longer needed.

API: POST /api/improvements/audit, POST /api/improvements, GET /api/improvements, GET /api/improvements/{id}, DELETE /api/improvements/{id}.

Run `mvn test` before launch to exercise matching and audit logic. For future releases, maintain a regression suite using synthetic resumes and JDs, version the scoring rules, and review score changes against known evidence rather than optimizing for a high score alone.
