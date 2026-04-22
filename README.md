# PDF E-Signature POC

A simple electronic signature solution for PDF files using React frontend and Quarkus backend.

## Features

- Upload signature images (PNG/JPEG)
- Upload PDF files for signing
- Automatic timestamp and unique verification code generation
- Download signed PDFs with embedded signatures

## Project Structure

```
pdf-esig-poc/
├── frontend/          # React application
├── backend/           # Quarkus API server
├── initial.md         # Product Requirements Document
└── README.md          # This file
```

## Setup Instructions

### Prerequisites

- Node.js (v16 or higher)
- Java 17+
- Maven 3.8+

### Frontend (React)

```bash
cd frontend
npm install
npm start
```

The React app will run on http://localhost:3000

### Backend (Quarkus)

```bash
cd backend
./mvnw compile quarkus:dev
```

The API server will run on http://localhost:8080

## Usage

1. Start both frontend and backend servers
2. Open http://localhost:3000 in your browser
3. Enter your name
4. Upload a signature image (PNG or JPEG)
5. Upload a PDF file to sign
6. Click "Sign PDF" to process and download the signed document

## API Endpoints

- `POST /pdf/sign` - Sign a PDF with the provided signature and user information

## Technology Stack

- **Frontend**: React, CSS3
- **Backend**: Java 17, Quarkus
- **PDF Processing**: Apache PDFBox
- **Build Tools**: Maven, npm

## Security Features

- Auto-generated timestamps (UTC)
- Unique verification codes (UUID)
- Server-side processing to prevent tampering
- CORS configuration for secure cross-origin requests