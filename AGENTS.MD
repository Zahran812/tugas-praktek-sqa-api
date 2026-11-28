# AGENTS.md — API Automation Testing Framework

## 1. Project Overview

This project is a professional REST API Automation Testing Framework built using:

- Java 17+
- Maven
- Rest Assured
- TestNG
- Allure Report
- Jackson
- JSON Schema Validator
- AssertJ
- SLF4J + Logback

Primary objective: Build a maintainable, reusable, scalable, and CI/CD-ready API automation framework.

## 2. General Agent Rules

- Always inspect the existing project structure before modifying files.
- Understand existing implementations before creating new abstractions.
- Prefer simple, maintainable, and reusable solutions.
- Follow SOLID principles and clean code practices.
- Avoid unnecessary dependencies and overengineering.
- Never create placeholder implementations when functional code is required.
- Never claim a test passed without actually executing it.
- Never fabricate API responses, test results, or execution evidence.
- Do not overwrite or delete existing files without understanding their purpose.
- Execute relevant tests after every significant implementation.

## 3. Architecture & Package Conventions

Organize source code into the following responsibilities:

- `config/`: Environment and framework configuration.
- `clients/`: Reusable HTTP request clients.
- `endpoints/`: Centralized API endpoint definitions.
- `specifications/`: Request and response specifications.
- `models/requests/`: Request POJOs.
- `models/responses/`: Response POJOs.
- `tests/`: Test classes organized by feature.
- `assertions/`: Reusable assertion utilities.
- `filters/`: Request/response logging and filtering.
- `utils/`: Shared helper utilities.
- `constants/`: Shared constants.

Resources:
- `config/`
- `testdata/`
- `schemas/`

Keep test logic separate from HTTP implementation and configuration.

## 4. Java Coding Standards

- Use meaningful class, method, and variable names.
- Follow Java naming conventions.
- Prefer constructor injection and explicit dependencies where appropriate.
- Keep methods focused on a single responsibility.
- Avoid duplicated request specifications and assertions.
- Avoid unnecessary static mutable state.
- Use appropriate exception handling.
- Use POJOs for complex request and response payloads.
- Use enums or constants for shared values.
- Avoid hardcoded environment-specific values.

## 5. API Testing Standards

Every API test should validate relevant aspects of the HTTP contract:

- HTTP status code.
- Response body.
- Response headers.
- JSON structure.
- Response schema where applicable.
- Authentication and authorization.
- Business rules.
- Response time when explicitly required.

Test categories:

- Positive testing.
- Negative testing.
- Boundary value testing.
- Authentication testing.
- Authorization testing.
- Data validation testing.
- CRUD testing.
- API chaining.

Use TestNG DataProvider for appropriate data-driven scenarios.

Do not assume all endpoints return the same status code or response structure.

## 6. Rest Assured Standards

- Use reusable RequestSpecification.
- Centralize base URI and common headers.
- Centralize endpoint definitions.
- Use reusable authentication handling.
- Support Bearer Token, Basic Auth, and API Key where required.
- Use Jackson for serialization/deserialization.
- Use JSON Schema validation where applicable.
- Keep request and response logging configurable.
- Avoid repeating `given()`, common headers, and configuration unnecessarily.

## 7. Security & Configuration

- Never hardcode passwords, API keys, tokens, or secrets.
- Use environment variables for sensitive configuration.
- Provide separate configurations for dev, staging, and production.
- Mask sensitive headers and payload fields in logs and Allure attachments.
- Never execute destructive operations against production.
- Do not expose sensitive information in test reports.

## 8. TestNG Standards

- Organize tests by business feature or API domain.
- Use descriptive test method names.
- Use appropriate TestNG annotations.
- Implement setup and teardown responsibly.
- Support test grouping and selective execution.
- Ensure parallel tests are thread-safe.
- Avoid dependencies between independent test cases.
- Make test data isolated and predictable.

## 9. Allure Reporting Standards

Allure must provide:

- Test descriptions.
- Epic, Feature, and Story.
- Severity.
- Test execution status.
- Execution duration.
- Request and response attachments.
- Failure details and stack traces.
- Environment information.

Use meaningful test descriptions and readable attachment names.

Ensure attachments are sanitized before being added to reports.

## 10. Build & Validation Rules

Before completing an implementation:

1. Run Maven compilation.
2. Run relevant TestNG tests.
3. Execute the full test suite when appropriate.
4. Inspect test failures.
5. Fix compilation and runtime errors.
6. Verify Allure result generation.
7. Generate HTML report when required.

Common commands:

- `mvn clean compile`
- `mvn clean test`
- `mvn allure:report`
- `mvn allure:serve`

Never report successful validation without actual execution evidence.

## 11. Git & Documentation

- Follow Conventional Commits.
- Use descriptive branch names.
- Keep `.gitignore` appropriate for Maven and Java.
- Update README when project setup or execution changes.
- Keep documentation consistent with actual implementation.
- Do not commit generated reports, build artifacts, or secrets.

## 12. Agent Execution Workflow

For every task:

1. Inspect relevant files and existing implementations.
2. Understand the requirements and dependencies.
3. Prepare a concise implementation plan.
4. Implement changes incrementally.
5. Execute relevant validation.
6. Review changed files for quality and consistency.
7. Summarize completed work, modified files, and actual test results.

Use available MCP servers, tools, and subagents only when they materially improve the task. Prefer direct local tools for routine coding, Maven execution, and file inspection.

## 13. Definition of Done

A task is complete only when:

- Implementation meets the requested requirements.
- Code follows project conventions.
- No unnecessary duplication is introduced.
- Relevant tests have been executed.
- Results are reported honestly.
- Documentation is updated when necessary.

**Core principle:** Prioritize correctness, maintainability, test reliability, and clear reporting over unnecessary complexity.