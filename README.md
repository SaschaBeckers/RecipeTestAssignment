# Test Strategy & Implementation - Recipe Management System

## Overview

This document describes the testing strategy for the Recipe Management System, a microservices-based application consisting of:
- **recipe-service** (Port 8080): CRUD API + Web UI for recipe management
- **price-calculator** (Port 8082): Stateless service for ingredient price calculations

All tests follow **BDD (Behavior-Driven Development)** principles with Given-When-Then structure for human-readable test scenarios.

---

## Prerequisites

- **Java 25+**
- **Maven 3.9+**
- **Docker & Docker Compose**
- **Chrome/Chromium browser** (for UI tests)

---

## Running Tests

### Quick Start

```bash
# Build both services
./local-build.sh

# Start all services
docker compose up -d

# Run API tests only
cd recipe-service
mvn test -Dtest=CucumberAPIRunnerTest

# Run UI tests only (starts browser, Selenium)
mvn test -Dtest=CucumberUIRunnerTest

# Run unit tests
cd ../price-calculator
mvn test

# Run all tests
cd ../recipe-service
mvn verify
```

---

## Test Strategy Overview

### Architecture

```
┌─────────────────────────────────────────────┐
│         CUCUMBER BDD (Gherkin)              │
│  ┌─────────────────────────────────────┐   │
│  │ Feature Files (.feature)            │   │
│  │ - recipe_api.feature (@api)         │   │
│  │ - price_integration.feature (@api)  │   │
│  │ - recipe_ui.feature (@ui)           │   │
│  └──────────────────┬──────────────────┘   │
└─────────────────────┼──────────────────────┘
                      │
        ┌─────────────┼─────────────┐
        │             │             │
        ▼             ▼             ▼
   ┌─────────────┐  ┌────────────┐  ┌─────────────────┐
   │API Tests    │  │Integration │  │UI Tests         │
   │             │  │Tests       │  │(Selenium)       │
   │─────────────│  │────────────│  │─────────────────│
   │RestAssured  │  │Recipe Svc+ │  │RecipeUITestHelper
   │No Browser   │  │Price Calc  │  │WebDriver        │
   │             │  │+ Database  │  │Lazy-loaded      │
   │             │  │            │  │WebElements      │
   └─────────────┘  └────────────┘  └─────────────────┘
```

### Test Coverage

#### 1. **API Tests** (CucumberAPIRunnerTest)
- **Recipe CRUD**: Create, Read, Update, Delete, validation, error handling
- **Price Integration**: Multi-service interaction, calculations
- **Strategy**: Direct REST calls via RestAssured, real database, real services
- **Advantages**: Fast, no browser overhead, covers business logic thoroughly

Recipe API Tests (from recipe_api.feature): 11 scenarios
- Create a new recipe with valid data
- Create a recipe with duplicate title should fail
- Create a recipe with invalid data should fail
- Retrieve all recipes
- Retrieve a specific recipe by ID
- Retrieve a non-existing recipe should return 404
- Update a recipe with valid data
- Update recipe with duplicate title should fail
- Update non-existing recipe should fail
- Delete a recipe
- Delete non-existing recipe should fail

Price Integration Tests (from price_integration.feature): 3 scenarios
- Calculate price for a recipe with multiple ingredients 
- Handle price calculator unavailable gracefully 
- Calculate price with invalid recipe ID 

#### 2. **UI Tests** (CucumberUIRunnerTest)
- **Recipe Management UI**: Create (@create), View (@view), Delete (@delete) workflows
- **Strategy**: Selenium WebDriver with lazy-loaded getters, human-readable BDD scenarios
- **Advantages**: End-to-end flow validation, user perspective testing

The scenarios in recipe_ui.feature are:
- Create a new recipe and verify it appears in the list
- View recipe details including price information
- Delete a recipe from the details page

#### 3. **Unit Tests** (price-calculator)
- **PriceCalculationTest**: Ingredient pricing logic, multi-item calculations, precision
- **Strategy**: Real application code (no mocks), isolated mathematical testing
- **Advantages**: Fast, focused on business rules accuracy

Unit tests: 5 scenarios
- Given: ingredients with unit prices, When: calculating total price, Then: result is correct
- Given: single ingredient, When: calculating, Then: ingredient price breakdown is correct
- Given: large numbers, When: calculating, Then: precision is maintained
- Given: minimum priced item, When: calculating, Then: precision maintained
- Given: multiple ingredients with various prices, When: calculating, Then: all prices sum correctly

### Key Design Decisions

1. **No Test Duplication**: Removed redundant JUnit tests in favor of unified Cucumber BDD layer
2. **Lazy-Loaded WebElements**: Prevents stale element exceptions in multi-row forms
3. **Tag-Based Filtering**: `@api`, `@ui` tags enable selective test execution
4. **Separate Test Runners**: 
   - API tests don't start browser (faster)
   - UI tests run independently with conditional WebDriver initialization
5. **Real Service Testing**: Integration tests call actual services
6. **Timestamped Unique IDs**: Tests append timestamps to ensure data isolation

---

## Test Execution Summary

**Current Coverage**:
- ✅ CRUD operations (Create, Read, Update, Delete)
- ✅ Validation error scenarios (400, 409)
- ✅ Not-found scenarios (404)
- ✅ Price calculation integration
- ✅ Service unavailability handling (503 via mock wrapper classes)
- ✅ End-to-end UI workflows
- ✅ Unit test coverage for calculation logic

---

## Future Improvements & Priorities

- WireMock for Service Isolation
- Performance & Load Testing: Apache JMeter for load testing recipe-service and price-calculator
- Advanced Error Scenarios:
  - Network timeouts and retries
  - Partial failures (half-completed transactions)
  - Database connection pool exhaustion
  - Memory/resource limits
- Contract Testing: API contract verification between recipe-service and price-calculator
- UI Test Expansion:
  - Long-form recipes with many ingredients (100+)
  - Browser compatibility (Firefox, Safari, Edge)
- Data Validation & Security Tests: SQL injection prevention, XSS protection, Character encoding edge cases etc.
- Test Reporting: Visual HTML reports with Cucumber plugin
- CI/CD Integration: GitHub Actions
