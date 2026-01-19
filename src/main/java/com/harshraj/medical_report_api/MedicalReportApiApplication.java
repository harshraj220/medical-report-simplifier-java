package com.harshraj.medical_report_api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MedicalReportApiApplication {

	public static void main(String[] args) {
		// Ensure JNA can find Tesseract on Mac (Apple Silicon)
		System.setProperty("jna.library.path", "/opt/homebrew/lib");
		SpringApplication.run(MedicalReportApiApplication.class, args);
	}

}
