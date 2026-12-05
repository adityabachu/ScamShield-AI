# ScamShield AI

An MVP for detecting suspicious messages and URLs before users lose money or personal data.

## Stack
- React + Vite frontend
- Java 17 + Spring Boot 3.3 backend
- Explainable heuristic detection (no paid API key required)

## Run locally

### 1. Backend
```bash
cd backend
mvn spring-boot:run
```
API runs at `https://scamshield-api-bowc.onrender.com`.

### 2. Frontend
In another terminal:
```bash
cd frontend
npm install
npm run dev
```
Open the URL printed by Vite (normally `http://localhost:5173`).

## API
`POST https://scamshield-api-bowc.onrender.com`

```json
{
  "content": "Your bank KYC will expire today. Click http://example.com and verify immediately."
}
```

The response includes a risk score, verdict, detected scam indicators, highlighted phrases, and safety recommendations.

## Important
This is a hackathon prototype, not a certified fraud-prevention service. A low risk score does not prove that a message or URL is safe. Do not enter real credentials, OTPs, card details, or personal information into suspicious links.
