---
name: code-review
description: Code review checklist and workflow for the intelligent marketing platform. Review code changes for quality, security, and best practices across Spring Boot and Vue 3.
---

# Code Review Guide

## Review Workflow

1. Check `git diff` or `git log` to understand the scope of changes
2. Review backend changes (Java/Spring Boot)
3. Review frontend changes (Vue 3/TypeScript)
4. Check for security issues, performance regressions, and breaking changes
5. Verify test coverage for changed paths

## Backend Review Checklist (Spring Boot / Java)

### API & Controller
- [ ] REST endpoints follow RESTful conventions
- [ ] Request validation (`@Valid`, `@NotBlank`, etc.) is present on all user input
- [ ] Error responses use consistent format
- [ ] No sensitive data leaked in error messages or logs
- [ ] Pagination is applied to list endpoints

### Service Layer
- [ ] Transaction boundaries (`@Transactional`) are correct
- [ ] No N+1 query issues
- [ ] Business logic is in services, not controllers
- [ ] Proper exception handling (no bare `catch (Exception e)`)

### Security
- [ ] SQL injection prevention (parameterized queries / JPA)
- [ ] XSS prevention for user-generated content
- [ ] Authentication checks on all protected endpoints
- [ ] Authorization/role checks before sensitive operations
- [ ] No hardcoded secrets, keys, or credentials
- [ ] File upload paths are validated and restricted

### Database
- [ ] Migration scripts are idempotent
- [ ] New columns have appropriate defaults for existing rows
- [ ] Indexes added for new query patterns
- [ ] No sensitive data stored in plaintext

## Frontend Review Checklist (Vue 3 / TypeScript)

### Components
- [ ] Composition API used consistently (`<script setup lang="ts">`)
- [ ] Props and emits are properly typed
- [ ] Component has clear single responsibility
- [ ] Loading, empty, and error states are handled
- [ ] No direct DOM manipulation (use Vue refs/template refs)

### State Management
- [ ] Pinia stores are used for shared state
- [ ] Store actions handle errors and set loading states
- [ ] No storing sensitive data in localStorage/pinia-persist without consideration

### Security
- [ ] User input is sanitized before rendering (XSS)
- [ ] Auth tokens are handled securely
- [ ] No client-side access control bypass (server must enforce permissions)
- [ ] `v-permission` directive used for conditional rendering based on roles

### Performance
- [ ] Large lists use virtual scrolling or pagination
- [ ] Heavy computations use `computed` with proper caching
- [ ] No unnecessary watchers or re-renders
- [ ] Lazy loading for route-level code splitting

### TypeScript
- [ ] No `any` types without good reason
- [ ] Shared types are in appropriate shared module
- [ ] API response types match actual backend responses

## General Checks

- [ ] No commented-out code left in (use git history instead)
- [ ] No `console.log` debug statements left in
- [ ] No unused imports or variables
- [ ] README/docs updated if API surface changed
- [ ] Breaking changes are communicated / versioned
