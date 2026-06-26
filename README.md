# 📧 Smart Email Reply Assistant

> **AI-powered email replies in seconds** — powered by Google Gemini, delivered through a Spring Boot REST API, React Web App, and a Chrome Extension that lives right inside Gmail.

<p align="center">
  <img src="https://img.shields.io/badge/Java-17-orange?style=for-the-badge&logo=java" />
  <img src="https://img.shields.io/badge/Spring%20Boot-4.1-brightgreen?style=for-the-badge&logo=springboot" />
  <img src="https://img.shields.io/badge/React-19-61DAFB?style=for-the-badge&logo=react" />
  <img src="https://img.shields.io/badge/Gemini%20API-AI-blueviolet?style=for-the-badge&logo=google" />
  <img src="https://img.shields.io/badge/Chrome%20Extension-Manifest%20V3-yellow?style=for-the-badge&logo=googlechrome" />
  <img src="https://img.shields.io/badge/Status-Active-success?style=for-the-badge" />
</p>

---

## 🎬 Demo Videos

> The demo videos are hosted on Google Drive. Click the links below to watch the live demonstrations.

| 🌐 React Web App Demo | 🔌 Chrome Extension + Gmail Demo |
|:---:|:---:|
| [![Frontend Demo](email-writer-sb/docs/postman-api-demo.png)](https://drive.google.com/file/d/1N5ffp1gJ1kFeUd_xZJagz_Qzf7kXXPMx/view?usp=sharing) | [![Gmail Extension Demo](email-writer-sb/docs/chrome-extension-installed.png)](https://drive.google.com/file/d/18v32xda3BjOnvdqsa9cb4uD5obTgLJLO/view?usp=sharing) |
| **[▶ Watch React Web App Demo](https://drive.google.com/file/d/1N5ffp1gJ1kFeUd_xZJagz_Qzf7kXXPMx/view?usp=sharing)** | **[▶ Watch Chrome Extension Demo](https://drive.google.com/file/d/18v32xda3BjOnvdqsa9cb4uD5obTgLJLO/view?usp=sharing)** |
| Full UI walkthrough — paste email, pick tone, get AI reply | AI Reply button injected directly into Gmail compose toolbar |

---

## 📸 Application Previews

### 📡 API Verification (Postman Client)

> The REST API generates fully formatted replies based on the input text and tone parameter.

![Postman API Test — 200 OK Response](email-writer-sb/docs/postman-api-demo.png)

**Endpoint Details:**
- **Host:** Running locally at `http://localhost:8080`
- **Integration:** Directly connected to Google Gemini model
- **Payload Format:** JSON request/response
- **Performance:** Response received with `200 OK` (includes complete generation content)

**Request Payload:**
```json
{
  "emailContent": "Hello, thank you for reaching out to us.",
  "tone": "friendly"
}
```

**Response Payload:**
```
Hi [Name or Team Name],

Thank you for the quick response!

I appreciate you getting back to me. Just to follow up on my previous message,
I am reaching out regarding [briefly state your query or project, e.g., the
status of my application / a question about your services / our upcoming meeting].

Please let me know if you need any additional information or details from my end
to help with this.

Looking forward to hearing from you!

Warm regards,
[Your Name]
[Your Contact Information]
```

---

### 🔌 Chrome Extension Environment

> The Chrome Extension (`Email Writer Assistant v1.0.0`) is configured and running under Manifest V3 specifications.

![Chrome Extension Installed — Developer Mode](email-writer-sb/docs/chrome-extension-installed.png)

**Extension Specifications:**
- **API Spec:** Manifest V3 compliant architecture
- **Scope:** Injected dynamically into Gmail composer contexts
- **Deployment Status:** Loaded as an active unpacked extension in Developer Mode
- **Internal ID:** `gejkojcclmnknmmihpkampgohbnheeog`

---

## 🏗️ Architecture

```
┌─────────────────────────┐        ┌──────────────────────┐
│   Chrome Extension      │        │   React Web App      │
│   (Gmail Compose UI)    │        │   (Vite + MUI)       │
└──────────┬──────────────┘        └──────────┬───────────┘
           │  HTTP POST                        │  HTTP POST
           └──────────────┬────────────────────┘
                          ▼
             ┌────────────────────────┐
             │  Spring Boot REST API  │
             │  (WebFlux WebClient)   │
             └────────────┬───────────┘
                          │  REST API Call
                          ▼
             ┌────────────────────────┐
             │   Google Gemini API    │
             └────────────────────────┘
```

---

## ✨ Key Features

| Feature | Description |
|---|---|
| 🤖 **AI-Powered Replies** | Uses Google Gemini to generate context-aware, professional email replies |
| 🎭 **Tone Control** | Choose from `Professional`, `Friendly`, or `Casual` tone |
| 🌐 **Three Interfaces** | REST API (Postman-tested) + React Web App + Chrome Extension |
| 📨 **Gmail Integration** | Injects an "AI Reply" button directly into Gmail's compose toolbar using `MutationObserver` |
| 🔐 **Secure API Key** | API key loaded from `.env` — never hardcoded, never committed |
| 🧪 **Unit Tested** | Service layer tested with JUnit 5 + Mockito (happy path, empty tone, bad API response) |
| ⚡ **Reactive Backend** | Built with Spring WebFlux `WebClient` for non-blocking Gemini API calls |

---

## 🛠️ Tech Stack

| Layer          | Technology                              |
|----------------|-----------------------------------------|
| Backend        | Spring Boot 4.1, Java 17, WebFlux       |
| AI Integration | Google Gemini API (via WebClient REST)  |
| Frontend       | React 19, Vite 8, Material UI v9, Axios |
| Extension      | Chrome Manifest V3, Vanilla JS          |
| Testing        | JUnit 5, Mockito                        |
| Build Tool     | Maven                                   |

---

## 🚀 Getting Started

### Prerequisites
- Java 17+
- Maven (or use the included `mvnw` wrapper)
- Node.js 18+ and npm
- Google Gemini API Key → [Get one here](https://aistudio.google.com/)
- Google Chrome (for the extension)

---

### 1. Clone the Repository

```bash
git clone https://github.com/jasneet05/email-assistant-website-extension.git
cd email-assistant-website-extension
```

---

### 2. Configure the Backend

Create a `.env` file inside the `email-writer-sb/` folder:

```
GEMINI_API_KEY=your_actual_gemini_api_key_here
```

> ⚠️ Never commit this file. It is already listed in `.gitignore`.

---

### 3. Run the Backend (Spring Boot)

```bash
cd email-writer-sb
./mvnw spring-boot:run
```

The API will start at: **http://localhost:8080**

---

### 4. Run the React Web App

```bash
cd email-writer-react
npm install
npm run dev
```

The web app will open at: **http://localhost:5173**

---

### 5. Load the Chrome Extension (Gmail)

1. Open Chrome and go to `chrome://extensions`
2. Enable **Developer Mode** (top right toggle)
3. Click **"Load Unpacked"**
4. Select the `email-writer-extension/` folder

Once loaded, open **Gmail**, compose or reply to any email, and you'll see an **"AI Reply"** button next to the Send button.

---

## 📡 API Reference

### `POST /api/email/generate`

Generates an AI-powered email reply based on the provided email content and optional tone.

**Request Body:**
```json
{
  "emailContent": "Can you please send me the project report by Friday?",
  "tone": "Professional"
}
```

| Field          | Type   | Required | Values                              |
|----------------|--------|----------|-------------------------------------|
| `emailContent` | String | ✅ Yes   | The original email text             |
| `tone`         | String | ❌ No    | `Professional`, `Friendly`, `Casual` |

**Response:** `200 OK`
```
Dear [Name], Thank you for your message. I will ensure the report is sent to you by Friday...
```

---

## 🧪 Running Tests

```bash
cd email-writer-sb
./mvnw test
```

**Test Coverage:**

| Test Class                      | Tests | What It Covers                           |
|---------------------------------|-------|------------------------------------------|
| `EmailGeneratorServiceTest`     | 3     | Happy path, empty tone, bad API response |
| `EmailWriterSbApplicationTests` | 1     | Spring context loads successfully        |

---

## 📁 Project Structure

```
email/
├── email-writer-sb/              # Spring Boot Backend
│   ├── docs/                     # 📸 Screenshots & 🎬 Demo Videos
│   │   ├── postman-api-demo.png            # API test proof (Postman)
│   │   └── chrome-extension-installed.png  # Extension install proof
│   └── src/main/java/com/email/writer/
│       ├── controller/           # REST Controllers
│       ├── service/              # Business Logic + Gemini API calls
│       ├── model/                # Request/Response models
│       └── EmailWriterSbApplication.java
│
├── email-writer-react/           # React Frontend (Vite)
│   └── src/
│       └── App.jsx               # Main UI component
│
└── email-writer-extension/       # Chrome Extension (Manifest V3)
    ├── manifest.json             # Extension configuration
    ├── content.js                # Gmail DOM injection script
    └── content.css               # Injected button styles
```

---

## 🔒 Security Notes

- The Gemini API key is stored in a `.env` file and loaded via `application.properties`
- The `.env` file is listed in `.gitignore` — it will **never** be committed
- CORS is configured to allow only trusted origins

---

## 👨‍💻 Author

Built with ❤️ using Spring Boot + Google Gemini API + React + Chrome Extension API.

> ⭐ If this project helped you, consider giving it a star on GitHub!

---

## 📄 License

This project is open-source and available under the [MIT License](LICENSE).
