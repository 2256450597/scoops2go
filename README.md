# Software Testing & Quality Assurance CW2 - Scoops2Go

[![CI](https://github.com/2256450597/scoops2go/actions/workflows/maven.yml/badge.svg)](https://github.com/2256450597/scoops2go/actions)

Welcome! This repository contains the complete Software Quality Assurance (SQA) deliverables for the Scoops2Go system, including the test case design specification, automated test implementation, and a comprehensive defect report.

## Your details

Name: **Liu Kairui**
Student ID: **21904458**

## Summary of work

This repository contains a robust and comprehensive test suite designed to meet high academic and industry standards. Below is the navigation guide for the key deliverables:

### 1. Core Deliverables & Locations
- **Test Case Design Specification:** Located in the root directory as `CA test case design specification.xlsx`. It includes 33 rigorously designed test cases applying Equivalence Class Partitioning (ECP), Boundary Value Analysis (BVA), and Error Guessing.
- **Implemented Unit Tests:** Located at `src/test/java/Scoops2Go/scoops2goapi/service/`. The suite utilizes **JUnit 5** and **Mockito** (Mocking OrderRepository, ProductRepository, etc.) to execute service-layer logic.
- **Defect Report:** Located in the root directory as `CW2_Defect_Report.doc`. It meticulously logs 12 functional defects and security vulnerabilities identified via **Snyk**.

### 2. 🚀 Continuous Integration (GitHub Actions)
A fully automated Continuous Integration (CI) pipeline has been implemented for this repository using **GitHub Actions**, as required by the module summary.

- **Workflow Configuration:** The CI pipeline is defined in `.github/workflows/maven.yml`.
- **Trigger Rules:** The workflow runs on every `push` and on each `pull_request` targeting the `main` branch.
- **Automation Details:** The workflow uses `ubuntu-latest`, provisions **Temurin JDK 21** (project Java version), and runs `./mvnw test` from the `api` module to execute all backend unit tests (including `BasketAndCheckoutTest`, `OffersAndPromotionsTest`, `OrderTrackingTest`, and `TreatCreationTest`).
- **Visibility:** It generates a detailed test execution summary. You can verify the automated runs and latest build status by checking the **"Actions"** tab at the top of this repository or clicking the CI badge above.

### 3. 🌟 Value-Added Testing (Non-Functional & Integration)
Going beyond the core functional requirements, this project incorporates extensive non-functional and exploratory integration testing to ensure system resilience and compliance, as recommended in the module guidelines:

- **Security Testing (SAST & SCA):** Utilized **Snyk** to scan for vulnerabilities, identifying 13 open-source dependency issues in `pom.xml` and 2 code security risks in `OrderController.java`.
- **Accessibility Testing (a11y):** Evaluated the frontend using **WAVE** and **Google Lighthouse**. Discovered critical WCAG violations including missing language tags and severe contrast errors.
- **Performance Testing:** Lighthouse performance auditing revealed significant rendering bottlenecks (Performance Score: 35, FCP: 16.3s).
- **API Integration Testing:** Conducted direct endpoint testing via **Thunder Client / Postman**, uncovering a critical `500 Internal Server Error` on the `/api/products` routing.

*Note: All findings from these value-added tests have been formally documented in the Defect Report with complete recreation steps and evidence.*
