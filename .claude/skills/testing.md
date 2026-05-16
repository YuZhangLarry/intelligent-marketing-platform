---
name: testing
description: Testing guide for the intelligent marketing platform. Write and run unit tests, integration tests for both Spring Boot backend and Vue 3 frontend.
---

# Testing Guide

## Backend Testing (Spring Boot / JUnit)

### Run Tests

```bash
# All backend tests
mvn test

# Specific test class
mvn test -Dtest=YourTestClass

# Specific test method
mvn test -Dtest=YourTestClass#testMethod

# With specific profile
mvn test -Dspring.profiles.active=test
```

### Test Structure

Test files mirror the main source structure under `src/test/java/`.

Standard Spring Boot test annotations:
```java
@SpringBootTest
@AutoConfigureMockMvc
@WebMvcTest(YourController.class)
@DataJpaTest
@MockBean / @Mock / @InjectMocks
```

### Writing Tests

- **Unit tests**: Use JUnit 5 + Mockito. Mock external dependencies.
- **Integration tests**: Use `@SpringBootTest` for full context, or slice annotations (`@WebMvcTest`, `@DataJpaTest`) for targeted testing.
- **API tests**: Use `MockMvc` for controller layer testing without starting a full HTTP server.

## Frontend Testing (Vue 3 + Vitest)

```bash
cd src/ai-market-front

# Run tests
npx vitest

# Run with UI
npx vitest --ui

# Run with coverage
npx vitest --coverage
```

### Writing Frontend Tests

- Use `@vue/test-utils` for component testing
- Use `vitest` as the test runner (compatible with Vite)
- Mock Pinia stores with `createTestingPinia()`
- Mock Vue Router with `createRouter` / `createWebHistory`
- Mock Axios calls using `vi.mock()` or `msw`

## Testing Checklist

- [ ] New features have corresponding tests
- [ ] Edge cases are covered (empty state, error state, loading state)
- [ ] API mocks match actual response shapes
- [ ] Permission-dependent components test both authorized and unauthorized states
- [ ] Run full test suite before pushing commits
