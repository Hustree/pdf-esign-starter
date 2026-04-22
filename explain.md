# PDF E‑Signature POC – How it Works (Beginner Friendly)

This file explains, in plain language, how the app works end‑to‑end, what files do what, and which libraries we use. It covers the backend (Quarkus) and frontend (React), and connects the ideas in `initial.md` and the run steps in `README.md` to the actual code.

---

## What this app does
- You pick a signature image (PNG/JPEG) and a PDF.
- You enter your name.
- The app sends these to the backend.
- The backend stamps your signature and some text onto the last page of the PDF and returns the new, signed PDF for download.

---

## Tech stack at a glance
- Backend (API): Quarkus 3 (Java 17)
  - REST: RESTEasy Reactive (Jakarta REST)
  - PDF editing: Apache PDFBox 3
  - Logging: JBoss Logging
  - Build: Maven (via `mvnw` wrapper)
- Frontend (UI): React (Create React App)
  - File uploads and `fetch`
  - Build/Dev: `react-scripts`

---

## End‑to‑end flow
1) In the browser (React):
   - You choose a signature image and a PDF, and type your name.
   - When you click “Sign PDF”, the app builds a multipart form (`FormData`) with `signatureFile`, `pdfFile`, and `userName`, and sends it to the backend.

2) In the backend (Quarkus):
   - The endpoint `/pdf/sign` receives the multipart form.
   - It hands the uploaded files and your name to a service that edits the PDF using PDFBox.
   - The service places the image and text (name, timestamp, unique code) on the last page and returns the bytes of the new PDF.
   - The endpoint returns those bytes as `application/pdf` so your browser can download them.

3) Back in the browser:
   - The response becomes a Blob and is auto‑downloaded as `signed_<original-name>.pdf`.

---

## Where things live (important files)
- Backend: `backend/src/main/java/com/example/`
  - `PdfSignResource.java` – the HTTP endpoint (`POST /pdf/sign`).
  - `SignRequest.java` – maps multipart form fields to typed values.
  - `PdfSignService.java` – uses Apache PDFBox to stamp the PDF.
- Frontend: `frontend/src/`
  - `App.js` – UI plus the upload/sign/download logic.
- Config:
  - `backend/src/main/resources/application.properties` – dev settings like CORS and port.
- Docs:
  - `initial.md` – product idea and requirements.
  - `README.md` – setup and run instructions.

---

## Backend: what each class does
- `PdfSignResource` (the API):
  - Annotated with `@Path("/pdf")` and has a `@POST @Path("/sign")` method.
  - Consumes `multipart/form-data` and produces `application/pdf`.
  - Accepts a `SignRequest`, calls the service, and streams back the signed PDF.

- `SignRequest` (the form model):
  - Fields: `pdfFile`, `signatureFile` (both `FileUpload`), and `userName` (String).
  - Uses `@FormParam` and `@PartType` to parse multipart fields.

- `PdfSignService` (the PDF logic):
  - Reads uploaded files to byte arrays.
  - Loads the PDF with PDFBox (`Loader.loadPDF(byte[])`).
  - Creates a `PDImageXObject` from the signature bytes.
  - Appends the image and text on the last page via `PDPageContentStream`.
  - Generates timestamp and UUID, saves, and returns the signed PDF bytes.

---

## Frontend: what the UI does (`App.js`)
- Keeps state for your name, selected image, and PDF.
- Validates file types (PNG/JPEG for signatures, PDF for document).
- Shows a small signature preview.
- On “Sign PDF”:
  - Builds `FormData` with `signatureFile`, `pdfFile`, `userName`.
  - Sends it via `fetch` to the backend.
  - On success, downloads the returned PDF.

---

## Libraries we use (and why)
- Quarkus 3: fast Java framework with live reload and modern REST.
- RESTEasy Reactive: the REST layer for Quarkus endpoints.
- Apache PDFBox 3: to open/edit/save PDFs and draw images/text.
- JBoss Logging: to log info/debug messages in the service.
- React (CRA): simple, modern UI with hot reload.

---

## Running the app locally
- Backend (dev mode, default port 8080):
  ```bash
  cd backend
  ./mvnw quarkus:dev
  ```
- Frontend (default port 3000):
  ```bash
  cd frontend
  npm install
  npm start
  ```
- CORS is enabled for `http://localhost:3000` in `application.properties`.

Note: If the frontend calls `http://localhost:8081`, either update the URL in `frontend/src/App.js` or set `quarkus.http.port=8081` in `application.properties` and restart the backend.

---

## Quick glossary
- Multipart form: a way to send files + text fields in one HTTP request.
- Endpoint: a backend URL that does work (here: `/pdf/sign`).
- Blob: a binary object the browser can download as a file.
- UUID: a random unique identifier string.

---

## Troubleshooting tips
- Maven wrapper broken: re‑download `backend/mvnw` and `chmod +x mvnw`, or use local Maven (`mvn quarkus:dev`).
- PDFBox API: with PDFBox 3 use `Loader.loadPDF(...)` (not `PDDocument.load(...)`).
- CORS/browser errors: make sure ports match and CORS origin is allowed.
- 404/connection errors: confirm the fetch URL matches the backend port.
