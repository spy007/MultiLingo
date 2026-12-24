---
name: multilingo-unit-tests
description: Generate deterministic JVM unit tests for MultiLingo ViewModels, UseCases, and Repositories. Use when writing or updating unit tests in app/src/test/.
---

# MultiLingo Unit Testing Guidelines

## Stack & Libraries
- **Framework**: JUnit 4 (`org.junit.Test`, `org.junit.Before`, `org.junit.After`, `org.junit.Assert.*`)
- **Coroutines**: `kotlinx.coroutines.test.*` (`runTest`, `StandardTestDispatcher`, `Dispatchers.setMain`, `Dispatchers.resetMain`)
- **Mocking**: MockK (`io.mockk.mockk`, `coEvery`, `every`, `coVerify`, `verify`) or lightweight fakes if preferred.
- **StateFlow / Flow**: `app.cash.turbine.test` (if Turbine is present) or direct `.value` assertions after `advanceUntilIdle()`.

## Mandatory Rules for ViewModel Tests
1. **Main Dispatcher Rule**: Always replace `Dispatchers.Main` with a `TestDispatcher` (`StandardTestDispatcher` or `UnconfinedTestDispatcher`) in `@Before` and reset it with `Dispatchers.resetMain()` in `@After`.
2. **No Android Framework Calls**: Tests run on local JVM (`./gradlew testDebugUnitTest`). Never rely on `Context`, `Looper.getMainLooper()`, or real ML Kit / Room instances. Mock repository and translator interfaces.
3. **MVI / State Verification**:
   - Verify initial `uiState.value` immediately after ViewModel instantiation.
   - Trigger user intents/events, call `advanceUntilIdle()`, and assert the resulting state transitions (loading -> success, loading -> error).
4. **Naming Convention**: Use backtick descriptive names: `` `when input text changes then state updates sourceText`() ``.
5. **Verification**: Always run `./gradlew testDebugUnitTest` after creating or modifying tests to verify compilation and execution.
