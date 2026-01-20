# Medical Report Simplifier (Java + Spring Boot)

## 🩺 Overview
A robust, AI-powered backend service designed to process medical reports (both typed text and scanned images) and convert them into **patient-friendly explanations**.

This project implements a **Safety-First Pipeline**:
`OCR (Image Processing)` → `Text Extraction` → `Normalization (Knowledge Base)` → `Strict Guardrails` → `Simplified Explanation`

It is specifically designed to prevent **hallucinations**—if a medical test result cannot be strictly verified against the internal knowledge base, it is rejected.

---

## 🚀 Key Features
- **Robust OCR**: Handles scanned/noisy images using pre-processing (Grayscale + Adaptive Scaling) before Tesseract recognition.
- **Dynamic Knowledge Base**: All medical rules (Test Names, Aliases, Reference Ranges, Explanations) are configured in `medical_tests.json`, allowing updates without code changes.
- **Fuzzy Matching**: Uses **Levenshtein Distance** to identify tests accurately even with OCR typos (e.g., `Hmglobin` → `Hemoglobin`).
- **Conversational Extraction**: Intelligently parses natural language phrases like "hemoglobin levels of 11.5" or "count is elevated at 13500".
- **Strict Guardrails**: 
  - Zero Hallucination Policy: Only extracts data explicitly found in the input.
  - Verification: Cross-references extracted values against valid ranges.

---

## 🛠 Tech Stack
- **Language**: Java 17
- **Framework**: Spring Boot 3
- **Build Tool**: Maven
- **OCR Engine**: Tesseract (via Tess4J)
- **JSON Processing**: Jackson

---

## ⚙️ Prerequisites
Before running the application, ensure you have the following installed:

1. **Java 17+**
   ```bash
   java -version
   ```
2. **Tesseract OCR** (Critical for Image Endpoint)
   - **macOS** (Homebrew):
     ```bash
     brew install tesseract
     ```
   - **Ubuntu/Debian**:
     ```bash
     sudo apt-get install tesseract-ocr
     ```
   - **Windows**: [Download Installer](https://github.com/UB-Mannheim/tesseract/wiki)

---

## 🏃‍♂️ How to Run

### Method 1: Using Command Line (CLI)
1. **Clone the repository**:
   ```bash
   git clone <your-repo-url>
   cd medical-report-api
   ```
2. **Run the application** (Maven Wrapper included):
   ```bash
   ./mvnw spring-boot:run
   ```
   *The server will start at `http://localhost:8080`*

### Method 2: Using an IDE (IntelliJ / Eclipse / VS Code)
1. **Open** the `medical-report-api` folder in your IDE.
2. Let Maven **import dependencies**.
3. Locate `src/main/java/com/harshraj/medical_report_api/MedicalReportApiApplication.java`.
4. Right-click and select **Run**.

---

## 🔌 API Documentation

### 1. Simplify Text Report
Analyzes a raw text string for medical results.

- **Endpoint**: `POST /simplify`
- **Content-Type**: `application/json`

**Request:**
```json
{
  "text": "Pt shows Hb 10.2 g/dL (Low), WBC 14000. Cholesterol is 240."
}
```

**Response (Success):**
```json
{
  "status": "ok",
  "summary": "low hemoglobin and high wbc and high cholesterol.",
  "detailed_explanations": [
    "Low hemoglobin may relate to anemia.",
    "High white blood cell count can occur with infections or inflammation.",
    "High cholesterol increases risk of heart disease."
  ],
  "tests": [
    {
      "name": "Hemoglobin",
      "value": 10.2,
      "unit": "g/dL",
      "status": "low",
      "ref_range": { "low": 12.0, "high": 15.0 }
    },
    {
      "name": "WBC",
      "value": 14000.0,
      "unit": "/uL",
      "status": "high",
      "ref_range": { "low": 4000.0, "high": 11000.0 }
    },
    {
      "name": "Cholesterol",
      "value": 240.0,
      "unit": "mg/dL",
      "status": "high",
      "ref_range": { "low": 0.0, "high": 200.0 }
    }
  ]
}
```

### 2. Simplify Image Report (OCR)
Uploads an image file (PNG/JPG) for processing.

- **Endpoint**: `POST /simplify/image`
- **Content-Type**: `multipart/form-data`

**Request (cURL):**
```bash
# Ensure you are in the project directory
curl -X POST http://localhost:8080/simplify/image \
  -F "file=@sample-report.jpeg"
```

---

## 📂 Demo Script
A `demo_tests.sh` script is provided to quickly verify the system with 4 diverse scenarios:
1. **Healthy Patient**: All normal values.
2. **Infection & Anemia**: Detects high/low values.
3. **Conversational**: Handles natural language ("levels of", "is high at").
4. **Image Upload**: Tests the OCR capability.

**To run the demo:**
```bash
chmod +x demo_tests.sh
./demo_tests.sh
```

---

## 📂 Configuration
You can add new medical tests by editing `src/main/resources/medical_tests.json`:

```json
{
  "name": "Platelets",
  "aliases": ["plt", "platelet count"],
  "unit": "x10^3/uL",
  "refRange": { "low": 150, "high": 450 },
  "explanations": {
    "low": "Low platelet count (thrombocytopenia) may increase bleeding risk.",
    "high": "High platelet count (thrombocytosis) can occur in inflammation."
  }
}
```
*No Java code changes are required to support new tests.*

---

## 🧪 Testing
Run the included integration tests to verify the pipeline:
```bash
./mvnw test
```
