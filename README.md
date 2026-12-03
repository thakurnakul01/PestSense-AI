
# PestSense AI – AI-Based Pest Detection System

PestSense AI is a Java Spring Boot based web application that uses Google's Gemini AI to analyze pest images and generate detailed AI reports.

## Features

- Upload pest images
- AI-based pest image analysis using Gemini
- Detailed pest analysis reports
- Detection history
- MySQL database integration
- Web-based user interface

## Technologies Used

- Java 21
- Spring Boot
- Maven
- MySQL 8
- Spring Data JPA
- HTML, CSS, JavaScript
- Google Gemini API

## Requirements

Install the following before running the project:

1. Java JDK 21
2. MySQL Server 8
3. Git (optional)
4. Internet connection for Gemini AI

## Database Setup

Open MySQL and execute:

    CREATE DATABASE pestsense_ai;

## Configuration

Open `src/main/resources/application.properties`.

The application uses environment variables:

- DB_URL
- DB_USERNAME
- DB_PASSWORD
- GEMINI_API_KEY
- PORT

Default local database URL:

    jdbc:mysql://localhost:3306/pestsense_ai

## Set Environment Variables (Windows PowerShell)

Replace the example values with your own credentials:

    $env:DB_URL="jdbc:mysql://localhost:3306/pestsense_ai"
    $env:DB_USERNAME="root"
    $env:DB_PASSWORD="your_mysql_password"
    $env:GEMINI_API_KEY="your_gemini_api_key"

Do not upload real passwords or API keys to GitHub.

## Run the Project

Clone the repository:

    git clone https://github.com/thakurnakul01/PestSense-AI.git

Open the project directory:

    cd PestSense-AI

Run the application:

    .\mvnw.cmd spring-boot:run

Open in your browser:

    http://localhost:8080

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | /api/detections/upload | Upload pest image |
| GET | /api/detections/history | View detection history |
| GET | /api/detections/{id}/report | Retrieve saved AI report |
| POST | /api/detections/analyze | Analyze pest image |

## Important Notes

- A valid Gemini API key is required for AI analysis.
- MySQL must be running before starting the application.
- Each user must configure their own database and Gemini API key.
- Uploaded images are stored locally in the uploads directory.
- Detection history is stored in MySQL.

## Developer

**Nakul**

MCA Minor Project

**Project:** PestSense AI – AI-Based Pest Detection System
