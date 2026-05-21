# Test Execution Guide

## Running Tests

### Run All Tests
```powershell
mvn test
```

### Run Specific Test Class
```powershell
mvn test -Dtest=TransactionServiceTest
```

### Run Tests with Coverage
```powershell
mvn test jacoco:report
```

The coverage report will be generated at: `target/site/jacoco/index.html`

### Run Integration Tests Only
```powershell
mvn test -Dtest=**/*IntegrationTest
```

### Run Unit Tests Only
```powershell
mvn test -Dtest=**/*Test -Dtest=!**/*IntegrationTest
```

## Test Structure

### Unit Tests (`src/test/java/com/finance/service/`)
- **TransactionServiceTest** - Tests transaction business logic
- **AICategorizationServiceTest** - Tests AI categorization algorithm
- **BudgetServiceTest** - Tests budget management logic
- **AIInvestmentAdvisorServiceTest** - Tests investment advisory logic

### Integration Tests (`src/test/java/com/finance/`)
- **TransactionControllerIntegrationTest** - Tests REST API endpoints
- **TransactionRepositoryIntegrationTest** - Tests database queries
- **FinanceApplicationIntegrationTest** - Tests application context

## Test Coverage Goals

- **Unit Tests**: 80%+ coverage
- **Integration Tests**: All critical endpoints
- **Service Layer**: 90%+ coverage
- **Controller Layer**: 85%+ coverage
- **Repository Layer**: 75%+ coverage

## Mock vs Real Database

- **Unit Tests**: Use Mockito for mocking dependencies
- **Integration Tests**: Use H2 in-memory database
- **Repository Tests**: Use @DataJpaTest with TestEntityManager

## Best Practices

1. **Arrange-Act-Assert**: Follow AAA pattern in all tests
2. **Meaningful Names**: Test names should describe what they test
3. **Single Responsibility**: Each test should test one thing
4. **Independent Tests**: Tests should not depend on each other
5. **Clean Up**: Use @BeforeEach and @AfterEach appropriately

## Common Issues

### Issue: Tests fail with database connection error
**Solution**: Ensure H2 database dependency is in test scope

### Issue: Application context fails to load
**Solution**: Check that all required beans are properly configured

### Issue: Tests pass individually but fail together
**Solution**: Ensure proper test isolation and cleanup

## CI/CD Integration

These tests are designed to run in CI/CD pipelines:

```yaml
# Example GitHub Actions workflow
- name: Run Tests
  run: mvn clean test

- name: Generate Coverage Report
  run: mvn jacoco:report

- name: Upload Coverage
  uses: codecov/codecov-action@v3
```

## Performance Testing

For load testing, consider:
- JMeter for REST API load tests
- Gatling for performance scenarios
- K6 for stress testing

## Additional Test Dependencies

Ensure these are in your `pom.xml`:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-test</artifactId>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>org.mockito</groupId>
    <artifactId>mockito-core</artifactId>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>com.h2database</groupId>
    <artifactId>h2</artifactId>
    <scope>test</scope>
</dependency>
```
