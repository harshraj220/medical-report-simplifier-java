# Medical Report Simplifier (Java + Spring Boot)

## Overview
This project is a backend service that processes medical reports (typed or OCR-extracted)
and produces patient-friendly explanations.

It follows a strict, safe AI pipeline:

OCR/Text → Test Extraction → Normalization → Plain-Language Explanation  
with strong guardrails to prevent hallucinated or inferred medical results.

This project implements **Problem Statement 3: AI-Powered Medical Report Simplifier**.

---

## Tech Stack
- Java 17 (compatible with newer JDKs)
- Spring Boot
- Maven (via Maven Wrapper)
- Regex-based parsing (no hallucinations)
- Rule-based normalization & explanations

---

## Architecture

Input (Text / OCR)
↓
Extraction Service
↓
Normalization Service
↓
Explanation Service
↓
Guardrails
↓
Final JSON Response

---


Each stage is isolated and validated independently.

---

## API Endpoint

### POST `/simplify`

#### Request
```json
    {
    "text": "CBC: Hemglobin 10.2 g/dL (Low), WBC 11200 /uL (Hgh)"
    }
#### Response
Successfull Resposnse

    {
    "summary": "low hemoglobin and high white blood cell count.",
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
        "value": 11200,
        "unit": "/uL",
        "status": "high",
        "ref_range": { "low": 4000, "high": 11000 }
        }
    ],
    "status": "ok"
    }

    Guardrail Response (Invalid / Hallucinated Input)

    {
    "status": "unprocessed",
    "reason": "hallucinated tests not present in input"
    }

Guardrails (Very Important)

The system never infers or adds tests.

Guardrails trigger when:

No recognizable medical tests are found

A normalization step would add new tests

Any pipeline stage attempts to hallucinate results

This ensures medical safety and assignment compliance.

How to Run Locally
Prerequisites

Java 17+

Git

Steps:

        git clone <repo-url>
        cd medical-report-simplifier-java
        ./mvnw spring-boot:run

        http://localhost:8080


Testing with curl

    curl -X POST http://localhost:8080/simplify \
    -H "Content-Type: application/json" \
    -d '{"text":"CBC: Hemglobin 10.2 g/dL (Low), WBC 11200 /uL (Hgh)"}'


Notes on Stack Choice

The assignment does not mandate a specific backend framework.
Spring Boot was chosen for clean layering, safety, and production readiness.

The same architecture can be implemented in Node.js or other stacks if required.

Author

Harsh Raj

    
