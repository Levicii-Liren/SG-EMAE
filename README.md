# Smart Grid Energy Management & Audit Engine (SG-EMAE) | CS 491

Group members: Liren Hu and Xuli Tang

[![SQA Pipeline](https://github.com/Levicii-Liren/SG-EMAE/actions/workflows/sqa-pipeline.yml/badge.svg?branch=main)](https://github.com/Levicii-Liren/SG-EMAE/actions/workflows/sqa-pipeline.yml)

SG-EMAE is a Java application that validates records, stores them in ascending ID order, calculates their aggregate value, and generates an audit report. The original project includes 18 JUnit 5 tests covering unit, integration, and system behavior.

## Requirements

- JDK 21
- Maven 3.9 or IntelliJ IDEA with its bundled Maven
- JUnit 5 and JaCoCo (managed by Maven)

## Build and run locally

Open the folder containing `pom.xml` as a Maven project in IntelliJ IDEA. Set the project SDK to Java 21 and allow Maven to load the dependencies.

From the project root:

```sh
mvn clean compile
java -cp target/classes Main
```

The application generates `System_Execution_Report.txt` in the working directory. The demo uses three accepted records and two rejected records (duplicate ID and invalid ID), with an aggregate total of $425.75 when using US number formatting. Warnings for invalid inputs are expected.

## Run the complete test suite

```sh
mvn clean verify
```

Alternatively, run Maven's `clean` and then `verify` goals in IntelliJ IDEA. This compiles the project, runs all tests, and generates the JaCoCo report.

| Test class | Test level | Cases |
| --- | --- | ---: |
| CustomSortedListUnitTest | Unit | 6 |
| ProcessingIntegrationTest | Integration | 6 |
| SystemEndToEndTest | System | 6 |
| Total | | 18 |

U01-U06 check insertion, ordering, duplicates, null records, indices, and defensive copying. I01-I06 check validation, insertion, and totals through the service. S01-S06 check formatted reports and end-to-end execution.

The S06 test runs Main in a temporary folder and copies the verified report to `target/System_Execution_Report.txt` for CI artifact collection. It uses a separate JVM, so that subprocess is not measured by the parent JaCoCo agent. The coverage report therefore does not necessarily count every line exercised during S06.

## Continuous integration

The workflow is defined in `.github/workflows/sqa-pipeline.yml`. It runs on pushes, pull requests targeting main, and manual dispatches. The workflow:

1. Checks out the repository and sets up Java 21 and Maven.
2. Compiles the application.
3. Executes all three JUnit test classes.
4. Generates a JaCoCo coverage report, including after a test failure when data are available.
5. Uploads available test, coverage, and system execution reports even if a test fails.

A failed test makes the workflow fail. The intentional failure demonstration belongs in the separate `ci-failure-demo` branch; the correct assertions must be restored afterward.

## Test and coverage reports

After running the tests locally:

- JUnit reports: `target/surefire-reports/`
- JaCoCo HTML report: `target/site/jacoco/index.html`
- System test report: `target/System_Execution_Report.txt`

On GitHub, open Actions, select an SQA Pipeline run, and download its artifacts from the run summary: `junit-reports`, `jacoco-report`, and `system-execution-report`. Extract the coverage artifact and open `index.html` in a browser. Review line and branch coverage and inspect class-level details for uncovered code.

## Source notes

The original code handout had a stray letter before the package declaration and raw List declarations in CustomSortedList. As in the original SQA submission, these were corrected to allow Java to compile. The application logic remains unchanged.
