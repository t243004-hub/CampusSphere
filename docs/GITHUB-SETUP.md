# Publish the CampusSphere frontend preview on GitHub Pages

This repository includes a GitHub Actions workflow at `.github/workflows/deploy-pages.yml`.
It publishes **only the static frontend** from the `frontend/` directory. The Java backend is source code in `backend/`; GitHub Pages does not run Java/Spring Boot.

## Upload the project

1. Create a **public** GitHub repository (for example, `CampusSphere`). GitHub Free requires a public repository for GitHub Pages.
2. Extract `CampusSphere-Updated-MVP.zip` on your computer.
3. Open the extracted `CampusSphere` folder.
4. Upload the **contents inside that folder** to the repository root. Do not upload the ZIP as a single file, and do not put an extra `CampusSphere/` folder around the contents.
5. Make sure `.github/workflows/deploy-pages.yml` is included. If using GitHub's browser upload, hidden files may not be included automatically; verify the `.github` folder appears in the repository after upload.
6. Commit the uploaded files to the `main` branch.

## Enable GitHub Pages

1. In the repository, open **Settings → Pages**.
2. Under **Build and deployment → Source**, choose **GitHub Actions**.
3. Open the **Actions** tab and wait for **Deploy CampusSphere Preview to GitHub Pages** to finish successfully.
4. Open **Settings → Pages** to find the published site URL.

The workflow deploys `frontend/` only. The `backend/`, `docs/`, and other project files remain in the repository but are not executed by GitHub Pages.

## Important security and functionality notes

- The GitHub Pages deployment is a browser-side demonstration/prototype. Demo role switching is not secure authentication.
- Do not place passwords, API keys, OAuth secrets, database credentials, service-role keys, Telegram bot tokens, or real student records in the frontend or a public repository.
- A real multi-user platform needs the Spring Boot backend deployed separately, a hosted database, and private file storage. GitHub Pages cannot run the Java backend.
- `.env.example` is a template only. Never upload a real `.env` file containing secrets.
