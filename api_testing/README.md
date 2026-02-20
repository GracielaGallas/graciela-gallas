# Petstore API Automation Suite

This project provides a robust automated testing suite for the **Swagger Petstore API**. It is designed to verify API resilience, contract compliance, and data integrity through comprehensive lifecycle testing, boundary value analysis, and negative scenario exploration.

## Technical Stack
* **Java 25 (OpenJDK)**: Leveraging the latest language features and performance enhancements.
* **RestAssured**: For fluent HTTP request management and assertions.
* **JUnit 5**: Test orchestration and lifecycle management.
* **Gradle**: Build automation and dependency management.
* **Allure Report**: Visual execution reporting and evidence collection.
* **Jackson**: High-performance JSON serialization and deserialization.

## Getting Started

### Prerequisites
* Java JDK 25.
* Gradle (executable via the included `./gradlew` wrapper).

### Installation
1. Clone the repository to your local environment.
2. Verify that `src/test/resources/config.json` contains the correct `baseUrl` for the target environment.

### Execution
To execute the complete test suite and clear previous build artifacts:

```bash
./gradlew clean test
```

### Reporting
This project utilizes **Allure** for professional reporting. To generate and view the report in a browser:

```bash
./gradlew allureServe
```
### Test Strategy
The suite consists of 30+ test cases categorized as follows:

* **Positive Flows**: Validation of full CRUD (Create, Read, Update, Delete) operations.
* **Boundary Value Analysis**: Stress testing with maximum `int64` identifiers and extreme string lengths.
* **Negative Scenarios**: Malformed JSON payloads, data type mismatches, and structural deviations.
* **Security Integration**: Validation of input sanitization against common SQL Injection patterns.

### Technical Findings and Observations
During development, several behaviors were identified that deviate from standard RESTful API best practices, including lack of strict typing and permissive business logic.

A detailed breakdown of these findings, including risk assessments and observed versus expected behaviors, is available in the formal report:

**[Technical Analysis: API Schema Inconsistencies](api_testing/src/test/documents/Inconsistencies.pdf)**

---

### Project Structure
* `src/test/java/PetTests.java`: Primary test suite implementation.
* `src/test/resources/config.json`: Global environment configuration.
* `src/test/documents/inconsistencies.pdf`: Formal documentation of identified API inconsistencies.
* `build.gradle`: Project dependencies and Java 25 toolchain configuration.
