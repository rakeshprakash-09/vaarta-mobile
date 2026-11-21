# Project rules

- `vaarta.md` is the app summary. Keep it current.
- After every change to the app, update `vaarta.md` in the same change.
- A change means code, build config, tests, tools, or docs that affect the app.
- Update the sections that the change affects: modules, data flow, status, open problems, next steps.
- Remove an open problem or next step when the change closes it.
- Do not put secrets or API keys in `vaarta.md`.
- A git pre-commit hook (`tools/git-hooks/pre-commit`) also updates `vaarta.md` from the staged diff. Enable it once per clone: `git config core.hooksPath tools/git-hooks`.
- Skip it once with `SKIP_VAARTA_MD=1 git commit`.
