#!/bin/bash

# Helper function to pretty-print JSON response
print_response() {
    echo "Response:"
    if command -v jq &> /dev/null; then
        # If jq is installed, use it for colorized output
        jq .
    elif command -v python3 &> /dev/null; then
        # Fallback to python3
        python3 -m json.tool
    else
        # Raw output if nothing else available
        cat
        echo ""
    fi
    echo "---------------------------------------------------"
    echo ""
}

echo "==================================================="
echo "   MEDICAL REPORT API - DEMO SCENARIOS"
echo "==================================================="
echo "Ensure server is running at http://localhost:8080"
echo ""

# TEST CASE 1: Standard Healthy Report
echo "▶ TEST CASE 1: Healthy Patient (All Normal)"
echo "Input: 'Hemoglobin 14.5, WBC 7000, Cholesterol 185'"
curl -s -X POST http://localhost:8080/simplify \
     -H "Content-Type: application/json" \
     -d '{ "text": "Hemoglobin 14.5, WBC 7000, Cholesterol 185" }' | print_response

# TEST CASE 2: Abnormal Findings (High/Low)
echo "▶ TEST CASE 2: Infection & Anemia"
echo "Input: 'Patient showing signs of infection. White blood cell count is elevated at 13500. Hemoglobin is low at 10.0 g/dL.'"
curl -s -X POST http://localhost:8080/simplify \
     -H "Content-Type: application/json" \
     -d '{ "text": "Patient showing signs of infection. White blood cell count is elevated at 13500. Hemoglobin is low at 10.0 g/dL." }' | print_response

# TEST CASE 3: Conversational / Complex (The verified fix)
echo "▶ TEST CASE 3: Conversational Phrasing & Mixed Results"
echo "Input: 'Patient shows hemoglobin levels of 11.5 ... Cholesterol is high at 240 ... WBC is 4500'"
curl -s -X POST http://localhost:8080/simplify \
     -H "Content-Type: application/json" \
     -d '{ "text": "Patient shows hemoglobin levels of 11.5 g/dL, which is slightly low. White blood cell count is 4500. Cholesterol is high at 240 mg/dL." }' | print_response

# TEST CASE 4: Image Upload (OCR)
echo "▶ TEST CASE 4: Image Upload (OCR)"
echo "Input: content of 'sample-report.jpeg'"
curl -s -X POST http://localhost:8080/simplify/image      -F "file=@sample-report.jpeg" | print_response
