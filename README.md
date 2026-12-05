# ScamShield AI — Pause. Check. Stay Protected.

**An AI-powered early-warning assistant that helps people identify suspicious digital communications before they click, pay or share sensitive information.**

Live application: https://scam-shield-ai-nine-rho.vercel.app/

GitHub: https://github.com/adityabachu/ScamShield-AI

## 1. Chosen Challenge Vertical

**Stage 1 — Scam Approach / Hook Detection**

ScamShield AI focuses on the initial approach used by scammers through SMS, WhatsApp messages, emails and suspicious URLs.

It is designed for everyday users, including students, job seekers, elderly people and non-technical users who may find it difficult to recognize social-engineering tactics.

## 2. Problem

Many scams begin with a message that creates urgency, impersonates a trusted organization, promises an attractive reward or asks for money or sensitive information.

Victims may lose money or personal information before realizing the communication was fraudulent.

ScamShield AI provides an early warning and explains the signals that deserve attention.

## 3. Solution and Approach

ScamShield combines two detection approaches:

### AI-powered contextual analysis

- Uses Google's Gemini API to analyze the submitted content.
- Identifies potential phishing, OTP fraud, KYC fraud, fake job offers, investment scams, impersonation and other suspicious approaches.
- Produces a risk score, category, explanation, suspicious phrases and safety recommendations.
- Treats submitted content as untrusted data and instructs the model not to follow instructions embedded in it.

### Rule-based fallback

If the Gemini API is unavailable or returns an invalid response, a local detection service checks for known warning patterns, including:

- Requests for OTPs, PINs and passwords.
- Urgency and threatening language.
- Payment and advance-fee requests.
- Common impersonation signals.
- Unusual URL patterns.

The fallback helps preserve basic analysis availability when the AI service cannot respond.

## 4. How It Works

1. The user pastes an SMS, email, WhatsApp message or URL.
2. The React frontend sends the content to the Spring Boot REST API.
3. The backend attempts contextual analysis using Gemini.
4. If AI analysis fails, the rule-based detection service is used.
5. The application returns a structured safety report.
6. The user sees the risk score, category, warning signs and recommended actions.

## 5. Technology Stack

| Layer              | Technology                 |
| ------------------ | -------------------------- |
| Frontend           | React, Vite, CSS           |
| Backend            | Java 17, Spring Boot       |
| AI                 | Google Gemini API          |
| Detection fallback | Java-based heuristic rules |
| API communication  | REST, JSON                 |
| Backend hosting    | Render                     |
| Frontend hosting   | Vercel                     |
| Source control     | Git, GitHub                |

## 6. Architecture

```text
User
  |
  v
React + Vite Frontend
  |
  | POST /api/analyze
  v
Spring Boot REST API
  |
  v
Gemini Service
  |
  +---- Successful analysis ----> Structured AI report
  |
  +---- Failure ----------------> Rule-based Detection Service
                                      |
                                      v
                              Structured fallback report
  |
  v
Frontend Safety Report
```

## 7. API

### Analyze content

`POST /api/analyze`

Example local request:

```json
{
  "content": "Your bank KYC will expire today. Share your OTP immediately."
}
```

Example response structure:

```json
{
  "riskScore": 95,
  "verdict": "Critical Risk",
  "category": "Phishing",
  "summary": "The message contains multiple suspicious signals.",
  "indicators": ["Urgent account threat", "Request for OTP"],
  "suspiciousPhrases": ["Share your OTP immediately"],
  "recommendations": [
    "Do not share your OTP.",
    "Verify through your bank's official channel."
  ],
  "disclaimer": "This is an AI-assisted assessment, not a guarantee."
}
```

Health endpoint:

`GET /api/health`

## 8. Run Locally

### Backend

Requirements: Java 17 and Maven.

```bash
cd backend
```

Set the Gemini API key as an environment variable.

PowerShell:

```powershell
$env:GEMINI_API_KEY = "YOUR_API_KEY"
```

Start the backend:

```bash
mvn spring-boot:run
```

Local backend: `http://localhost:8080`

### Frontend

Requirements: Node.js and npm.

```bash
cd frontend
npm install
npm run dev
```

Open the Vite URL, normally `http://localhost:5173`.

Create a local `.env` file if required:

```env
VITE_API_URL=http://localhost:8080
```

Never commit `.env` or API keys.

## 9. Security and Responsible Use

- Gemini API credentials are configured through server-side environment variables.
- The frontend does not require users to provide passwords, OTPs or account credentials.
- Submitted content is treated as untrusted input.
- URLs are analyzed as text; the prototype does not visit or execute submitted links.
- A low risk score does not establish that a message or URL is legitimate.
- Users are advised to verify suspicious requests using independently obtained official contact details.

## 10. Assumptions and Limitations

- The system analyzes the content supplied by the user; it does not independently authenticate the sender.
- URL pattern detection is heuristic and is not a live reputation or malware scan.
- AI-generated risk scores are estimates, not verified probabilities of fraud.
- The fallback detection engine uses known text patterns and may produce false positives or miss unfamiliar scams.
- Network availability and Gemini API limits can affect AI analysis.

## 11. Future Improvements

- Live URL reputation and domain intelligence integrations.
- More multilingual scam detection.
- Larger evaluation datasets and automated regression tests.
- More transparent evidence-based risk scoring.
- Additional reporting guidance for different scam categories.

## 12. Disclaimer

ScamShield AI is a hackathon prototype intended to improve awareness of suspicious communications. It does not guarantee fraud detection and should not replace independent verification or official financial and cybersecurity guidance.
