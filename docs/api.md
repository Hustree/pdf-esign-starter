# API Reference

All responses are JSON with the envelope `{data, error}` unless noted. Binary responses (signed PDFs) are returned as `application/pdf` bytes with a `Content-Disposition: attachment; filename="..."` header.

Base URL in development: `http://localhost:8081`

## `GET /api/config`

Returns the public-safe subset of backend configuration. Used by the frontend at boot to gate UI.

**Request**

```http
GET /api/config HTTP/1.1
```

**Response — 200**

```json
{
  "data": {
    "features": {
      "manualPlot": true,
      "auditPersist": false,
      "watermark": false,
      "border": true
    },
    "limits": {
      "pdfMaxSizeMb": 10,
      "signatureImageMaxSizeMb": 2
    },
    "signatureSizes": {
      "small":  { "width": 80,  "height": 40 },
      "medium": { "width": 120, "height": 60 },
      "large":  { "width": 180, "height": 90 }
    }
  },
  "error": null
}
```

Never includes CORS origins, audit paths, or other internal knobs.

## `POST /api/sign`

Sign a PDF. Returns the signed PDF as binary bytes.

**Request** — `multipart/form-data`

| Field | Required | Type | Notes |
|---|---|---|---|
| `pdfFile` | yes | file | Must begin with `%PDF-` magic bytes |
| `signatureFile` | yes | file | PNG (`0x89 P N G`) or JPEG (`0xFF 0xD8 0xFF`) magic bytes |
| `userName` | yes | string | 1-200 chars |
| `mode` | yes | enum | `AUTO` or `MANUAL` |
| `position` | required if `mode=AUTO` | enum | `LEFT` or `RIGHT` |
| `size` | yes | enum | `SMALL` / `MEDIUM` / `LARGE` |
| `page` | required if `mode=MANUAL` | int >= 0 | Zero-indexed |
| `x` | required if `mode=MANUAL` | float 0..1 | Horizontal, from left |
| `y` | required if `mode=MANUAL` | float 0..1 | Vertical, from bottom (PDFBox convention) |
| `specificPages` | optional | csv | Comma-separated page indices; overrides `page` |

**Response — 200**

Binary PDF. Headers:
```
Content-Type: application/pdf
Content-Disposition: attachment; filename="signed-<uuid>.pdf"
```

**Response — 400 `INVALID_PDF`** (file is not a PDF)

```json
{ "data": null, "error": { "code": "INVALID_PDF", "message": "..." } }
```

**Response — 400 `INVALID_SIGNATURE_IMAGE`**

```json
{ "data": null, "error": { "code": "INVALID_SIGNATURE_IMAGE", "message": "..." } }
```

**Response — 400 `OUT_OF_BOUNDS`** (target page exceeds document length, or coordinates invalid)

**Response — 400 `VALIDATION_FAILED`** (missing `userName`, oversize upload, etc.)

**Response — 403 `FEATURE_DISABLED`** (e.g., `mode=MANUAL` when flag is off)

**Response — 500 `INTERNAL_ERROR`** (stack traces never leak to client)

## Example requests

### Auto mode (curl)

```bash
curl -X POST http://localhost:8081/api/sign \
  -F "pdfFile=@examples/sample-document.pdf" \
  -F "signatureFile=@examples/sample-signature.png" \
  -F "userName=Jane Doe" \
  -F "mode=AUTO" \
  -F "position=RIGHT" \
  -F "size=MEDIUM" \
  -o signed.pdf
```

### Manual mode (curl)

```bash
curl -X POST http://localhost:8081/api/sign \
  -F "pdfFile=@examples/sample-document.pdf" \
  -F "signatureFile=@examples/sample-signature.png" \
  -F "userName=Jane Doe" \
  -F "mode=MANUAL" \
  -F "size=MEDIUM" \
  -F "page=0" \
  -F "x=0.1" \
  -F "y=0.1" \
  -o signed.pdf
```

### `GET /api/config` (curl)

```bash
curl -s http://localhost:8081/api/config | jq .
```
