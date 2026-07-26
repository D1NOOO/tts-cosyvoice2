# Security Policy

## Supported Versions

Only the latest release on `main` receives security fixes.

## Reporting a Vulnerability

Please report security vulnerabilities **privately** via
[GitHub Security Advisories](https://github.com/D1NOOO/tts-cosyvoice2/security/advisories/new)
rather than opening a public issue.

Include:

- A description of the vulnerability and its impact
- Steps to reproduce
- Any suggested fix, if you have one

You should receive an initial response within 7 days.

## Deployment Security Notes

- **Never commit `.env`** — it contains your upstream API token. The repository's `.gitignore` excludes it; keep it that way.
- Set `TTS_WEB_SECRET` in any internet-facing deployment. Without it, all gateway endpoints (OpenAI-compatible and Azure-compatible) are unauthenticated.
- The gateway forwards text to a third-party TTS provider (SiliconFlow). Do not send confidential content unless that is acceptable for your use case.
