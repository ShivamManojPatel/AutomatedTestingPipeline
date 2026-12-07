# StudentRegDemo — Automated Testing Pipeline

## 1. Project Overview

StudentRegDemo is a student registration system built using
Spring Boot, React, TypeScript, and an H2 in-memory database.
The application manages students, courses, and course rosters.

This project implements an automated testing pipeline using
GitHub Actions. The pipeline integrates multiple testing
levels to provide continuous feedback about application
quality and identify failures throughout development.

The pipeline includes:

- Backend unit testing using JUnit and Mockito.
- Frontend unit testing using Vitest.
- Backend code coverage using JaCoCo.
- Automated code coverage threshold checks.
- API testing using Postman and Newman.
- UI and End-to-End testing using Selenium.
- Automated test result summaries and downloadable reports.

## 2. Technologies Used

| Component | Technology |
|---|---|
| Backend | Spring Boot, Java 17 |
| Frontend | React, TypeScript, Vite |
| Database | H2 |
| Backend Unit Testing | JUnit 5, Mockito |
| Frontend Unit Testing | Vitest |
| Code Coverage | JaCoCo |
| API Testing | Postman, Newman |
| UI Testing | Selenium |
| Build Tool | Maven |
| Pipeline Automation | GitHub Actions |
| Results Reporting | Python, GitHub Actions Job Summary |

## 3. Prerequisites

For local execution, install:

- Java JDK 17 or newer
- Apache Maven
- Node.js 24 and npm
- Google Chrome
- Python 3
- Git
- Newman 6.2.3

Install Newman using:

```bash
npm install -g newman@6.2.3
```

GitHub Actions automatically configures the required
environment for automated pipeline execution.

## 4. Project Setup

Clone the repository:

```bash
git clone https://github.com/ShivamManojPatel/AutomatedTestingPipeline.git
cd AutomatedTestingPipeline
```

Install frontend dependencies:

```bash
cd frontend
npm ci
cd ..
```

Start the application:

```bash
mvn spring-boot:run
```

The application is ready when the console displays
`Started StudentRegDemo`.

### Application Endpoints

| Resource | URL |
|---|---|
| Web UI | http://localhost:8080 |
| API | http://localhost:8080/api |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| OpenAPI JSON | http://localhost:8080/v3/api-docs |
| OpenAPI YAML | http://localhost:8080/v3/api-docs.yaml |
| H2 Console | http://localhost:8080/h2-console |

The application uses an in-memory database. Restarting the
application clears existing test data.

## 5. Project Structure

```text
AutomatedTestingPipeline/
├── .github/
│   └── workflows/
│       └── testing-pipeline.yml
├── contract/
│   ├── openapi.json
│   └── openapi.yaml
├── frontend/
│   ├── src/
│   │   ├── components/
│   │   ├── services/
│   │   └── types/
│   ├── package.json
│   └── package-lock.json
├── postman/
│   └── student-reg-tests.postman_collection.json
├── scripts/
│   └── test_summary.py
├── src/
│   ├── main/
│   └── test/
├── .gitignore
├── pom.xml
└── README.md
```

## 6. Testing Pipeline Architecture

The testing pipeline is implemented using GitHub Actions.

The workflow configuration is located at:

`.github/workflows/testing-pipeline.yml`

The pipeline contains four independent jobs:

```mermaid
flowchart TD
    A[GitHub Actions Trigger] --> B[Backend Unit Tests]
    A --> C[Frontend Unit Tests]
    A --> D[API Tests]
    A --> E[Selenium UI Tests]
    B --> F[JaCoCo Coverage Checks]
    F --> G[Test Result Summaries]
    C --> G
    D --> G
    E --> G
    G --> H[Downloadable Test Reports]
```

Each job runs independently in an isolated environment.
A failure in one testing job does not prevent other
eligible testing jobs from executing.

This design provides developers with results from multiple
testing levels during the same pipeline execution.

## 7. Backend Unit Testing

Backend unit tests are implemented using JUnit and Mockito.

Mockito isolates service classes from their repository
dependencies, allowing business logic to be tested without
requiring a running database or application server.

The backend unit test suite contains:

| Test Class | Number of Tests |
|---|---:|
| CourseSizeValidatorTest | 7 |
| CourseServiceTest | 15 |
| StudentServiceTest | 13 |
| Total | 35 |

The tests cover:

- Course capacity validation.
- Course creation, retrieval, updating, and deletion.
- Student enrollment and removal.
- Student creation, retrieval, updating, and deletion.
- Exception handling.
- Student CSV export.

### Run Backend Unit Tests

From the project root:

```bash
mvn clean test
```

This command also generates JaCoCo coverage reports and
executes the configured coverage threshold checks.

Backend test reports are generated in:

`target/surefire-reports/`

## 8. Code Coverage and Threshold Checks

JaCoCo measures backend code coverage during unit testing.

The following minimum thresholds are configured in
`pom.xml`:

| Coverage Metric | Minimum Threshold | Local Baseline |
|---|---:|---:|
| Instruction Coverage | 55% | 57.70% |
| Branch Coverage | 60% | 64.29% |
| Line Coverage | 55% | 59.38% |

The thresholds were selected based on the measured baseline
coverage of the existing unit test suite.

The objective is to prevent coverage regression while
maintaining achievable quality requirements for the
current application.

The unit tests primarily target service and validation
logic. Controllers and configuration classes are not
comprehensively covered by these unit tests.

If any coverage metric falls below its minimum threshold,
the Maven build fails and GitHub Actions reports the
backend testing job as failed.

### View Coverage Report

Run:

```bash
mvn clean test
```

Open the following file in a web browser:

`target/site/jacoco/index.html`

The XML coverage report is available at:

`target/site/jacoco/jacoco.xml`

## 9. Frontend Unit Testing

Frontend unit tests are implemented using Vitest.

The tests isolate frontend service functions by mocking
the HTTP request function. This allows request construction,
response handling, and error handling to be verified without
starting the backend application.

| Test File | Number of Tests |
|---|---:|
| CourseService.test.ts | 11 |
| StudentService.test.ts | 6 |
| Total | 17 |

### Run Frontend Unit Tests

```bash
cd frontend
npm ci
npm test
```

To generate a structured XML report:

```bash
mkdir reports
npm test -- --reporter=default --reporter=junit --outputFile=reports/frontend-results.xml
```

The frontend unit tests focus on service-layer functionality
rather than comprehensive React component testing.

## 10. API Testing

API testing is implemented using the Postman collection
developed during the previous API testing lab.

Newman executes the collection automatically without
requiring the Postman graphical interface.

The API collection includes:

- Student CRUD operations.
- Course CRUD operations.
- API contract validation.
- HTTP status code validation.
- Response schema validation.
- Enrollment workflows.
- Boundary value testing.
- Invalid input and error handling scenarios.
- Dynamic test data and cleanup operations.

### Run API Tests Locally

Start the application in one terminal:

```bash
mvn spring-boot:run
```

Open another terminal in the project root:

```bash
mkdir reports
```

Execute:

```bash
newman run postman/student-reg-tests.postman_collection.json --env-var "baseUrl=http://localhost:8080" -r cli,json,junit --reporter-json-export reports/api-results.json --reporter-junit-export reports/api-results.xml
```

Newman automatically generates JSON and JUnit XML reports.

Within GitHub Actions, the application is started
automatically before Newman executes the collection.

The pipeline checks application readiness before starting
the API tests.

Failed assertions cause the API testing job to fail.

## 11. Selenium UI and End-to-End Testing

Selenium is used to automate browser-based testing of the
Student Registration application.

The existing Selenium tests from the previous UI testing
lab are reused.

The tests cover:

- Student management.
- Course management.
- Student and course input validation.
- Student enrollment.
- Course input preservation.
- Basic application navigation.

### Run Selenium Baseline Tests

Stop any manually running application before executing:

```bash
mvn clean verify "-Dui.excludedGroups=examples,defect"
```

Maven automatically:

1. Builds the frontend application.
2. Runs backend unit tests.
3. Generates code coverage reports.
4. Checks coverage thresholds.
5. Starts the Spring Boot application.
6. Executes Selenium integration tests.
7. Stops the application.

The automated baseline suite contains 28 UI tests.

The pipeline excludes intentionally unreliable examples
and previously identified defect-tagged tests.

To include defect-tagged tests, while still excluding
anti-pattern examples, run:

```bash
mvn clean verify "-Dui.excludedGroups=examples"
```

To display the browser during local execution:

```bash
mvn verify -Dheadless=false
```

Selenium test reports are generated in:

`target/failsafe-reports/`

## 12. Automated Testing Cadence

The pipeline uses different execution frequencies based
on the cost and purpose of each testing level.

| Testing Level | Push | Pull Request | Nightly | Manual |
|---|---|---|---|---|
| Backend Unit Tests | Yes | Yes | Yes | Yes |
| Frontend Unit Tests | Yes | Yes | Yes | Yes |
| JaCoCo Coverage | Yes | Yes | Yes | Yes |
| Coverage Threshold Checks | Yes | Yes | Yes | Yes |
| API Tests | No | Yes | Yes | Yes |
| Selenium UI Tests | No | No | Yes | Yes |

The nightly schedule is configured for 07:30 UTC.

This corresponds to 1:30 AM Central Standard Time or
2:30 AM Central Daylight Time.

Scheduled workflows run from the repository's default branch.

### Backend and Frontend Unit Testing

Unit tests are executed on every push and pull request
because they provide relatively fast feedback.

Running them frequently allows developers to identify
business logic and frontend service regressions early.

They also execute during nightly and manual runs.

### Code Coverage

Coverage reports and threshold checks execute alongside
backend unit tests.

Frequent execution helps identify reductions in testing
coverage before changes progress further through development.

### API Testing

API tests execute on pull requests, nightly schedules,
and manual workflow executions.

These tests require a running application and involve
multiple HTTP requests and sequential workflows.

Running them on pull requests provides integration-level
feedback before changes are merged, without requiring
API testing on every individual development push.

Nightly execution provides additional regression testing.

### Selenium UI Testing

Selenium tests execute nightly and on manual requests.

Browser-based testing requires more resources and execution
time than isolated unit testing.

Running the complete baseline UI suite nightly reduces
developer waiting time during routine development.

Manual execution allows developers to verify UI changes
before merging or releasing important changes.

This approach balances testing completeness and thoroughness
against execution time and developer frustration.

One limitation is that UI regressions may not be detected
immediately after every push. Developers can address this
by manually triggering the complete pipeline when needed.

## 13. Running the Automated Pipeline

### Automatic Execution

GitHub Actions automatically triggers the appropriate jobs
when:

- Changes are pushed to the repository.
- Pull requests are created or updated.
- The nightly scheduled execution occurs.

Jobs that are not applicable to a particular trigger are
displayed as skipped.

### Manual Execution

To execute all testing levels:

1. Open the GitHub repository.
2. Select the Actions tab.
3. Select Automated Testing Pipeline.
4. Click Run workflow.
5. Select the main branch.
6. Click Run workflow again.

Manual execution triggers all four testing jobs.

### Pipeline Link

https://github.com/ShivamManojPatel/AutomatedTestingPipeline/actions

## 14. Test Results Display

The pipeline provides structured test summaries through
the GitHub Actions Summary page.

A Python reporting script is located at:

`scripts/test_summary.py`

The script parses the XML reports generated by JUnit,
Vitest, Newman, Selenium, and JaCoCo.

The summaries display:

- Total tests or assertions.
- Passed tests.
- Failed tests.
- Skipped tests.
- Pass percentage.
- Testing status.
- Individual failing test names.
- Actual coverage percentages.
- Required coverage thresholds.
- Coverage pass or fail status.

The reporting steps execute even when the corresponding
testing job fails.

This allows developers to inspect failures without manually
searching through lengthy command-line logs.

The GitHub Actions interface also displays the execution
status of each independent testing job.

A successful test runner does not automatically mean
that all application tests passed.

### Viewing Results

1. Navigate to the Actions tab.
2. Select a workflow execution.
3. Open the Summary page.
4. Review the results of each testing level.
5. Review the failing test names, if applicable.

### Downloadable Reports

The pipeline uploads detailed reports as workflow artifacts.

| Artifact | Contents |
|---|---|
| backend-test-reports | JUnit reports and JaCoCo coverage reports |
| frontend-test-reports | Vitest XML reports |
| api-test-reports | Newman JSON and XML reports and application log |
| selenium-test-reports | Selenium integration test reports and available screenshots |

The artifacts can be downloaded from the workflow
execution page.

For detailed backend coverage analysis, download the
backend reports and open the JaCoCo HTML report.

### Generate Summaries Locally

After executing the corresponding test suites and
generating their reports, run the following commands
from the project root:

```bash
python scripts/test_summary.py backend
python scripts/test_summary.py frontend
python scripts/test_summary.py api
python scripts/test_summary.py selenium
```

Outside GitHub Actions, the summaries are displayed
in the terminal as formatted Markdown.

## 15. Local Baseline Test Results

The following results were recorded during local
verification of the testing components.

| Testing Level | Total | Passed | Failed | Pass Rate |
|---|---:|---:|---:|---:|
| Backend Unit Tests | 35 | 35 | 0 | 100% |
| Frontend Unit Tests | 17 | 17 | 0 | 100% |
| API Assertions | 257 | 184 | 73 | 71.60% |
| Selenium Baseline Tests | 28 | 28 | 0 | 100% |

All three JaCoCo coverage thresholds were satisfied.

The API collection executed 77 HTTP requests without
request-level execution failures. However, 73 of its
257 assertions failed.

These results represent local baseline execution.
Current automated results are available in the
GitHub Actions workflow history.

## 16. Known Failures and Limitations

The API test suite contains unresolved assertion failures
in areas such as:

- HTTP status code expectations.
- Response schema validation.
- Missing student handling.
- Course capacity validation.
- Duplicate student enrollment.
- Student removal and enrollment counts.

Some failures may represent genuine application defects,
while others may result from differences between the
previous API contract and the current implementation,
incorrect test expectations, or cascading failures.

The API assertions have not been modified merely to
produce passing results.

Newman's failure status is preserved in the automated
pipeline so that failed assertions remain visible.

The Selenium baseline suite excludes tests tagged as
`examples` and `defect`. These tests remain in the
repository and can be executed separately.

The original application implementation has not been
modified to eliminate existing defects.

The focus of this project is pipeline functionality,
testing cadence, and effective reporting rather than
correcting every existing application defect.

## 17. Conclusion

The automated testing pipeline integrates backend unit
testing, frontend unit testing, code coverage measurement,
API testing, and Selenium UI testing.

Different execution cadences balance thorough testing
with developer productivity.

Independent testing jobs, structured result summaries,
coverage threshold checks, and downloadable reports
provide a clear and accessible view of application quality.

GitHub Actions provides a centralized automation
environment that allows the testing pipeline to execute
through repository events, scheduled runs, and manual
execution.