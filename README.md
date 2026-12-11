# CampusSphere

CampusSphere is a student academic workspace and course-collaboration platform prototype.

## Quick preview

- Windows: double-click `START-CAMPUSSPHERE.bat`.
- Or open `frontend/index.html` directly in a modern browser.

## GitHub Pages preview

See [`docs/GITHUB-SETUP.md`](docs/GITHUB-SETUP.md). The included GitHub Actions workflow deploys the static frontend from `frontend/`. GitHub Pages does not run the Java backend.

## Project structure

- `frontend/` — browser application (HTML, CSS, JavaScript)
- `backend/` — Java Spring Boot backend starter source
- `docs/` — architecture, data model, database reference, and setup notes
- `.github/workflows/` — GitHub Pages deployment workflow

## Important

The browser application is a demonstration prototype. Demo role switching and browser-local demo data are not production authentication or shared cloud persistence. Do not use it for real student records until the backend, authentication, hosted database, storage, and authorization policies are deployed and tested.
