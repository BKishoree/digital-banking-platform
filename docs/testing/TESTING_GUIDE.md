# Testing Guide

## Overview

This project includes comprehensive testing at multiple levels:

| Level | Type | Purpose | Tools |
|-------|------|---------|-------|
| Unit | Component testing | Test individual classes | JUnit 5, Mockito |
| Integration | Service testing | Test with real dependencies | Testcontainers, H2 |
| Contract | API testing | Verify API contracts | Pact |
| E2E | System testing | Test complete flows | RestAssured, Selenium |
| Performance | Load testing | Test under load | Gatling |

---

## Test Structure

```
src/test/java/com/bank/
├── unit/                           # Unit Tests
│   ├── service/
│   │   ├── AccountServiceTest.java
│   │   └── PaymentServiceTest.java
│   ├── aggregate/
│   │   └── AccountAggregateTest.java
│   └── resolver/
│       └── AccountResolverTest.java
│
├── integration/                    # Integration Tests
│   ├── AccountServiceIntegrationTest.java
│   ├── PaymentSagaIntegrationTest.java
│   ├── KafkaIntegrationTest.java
│   └── GraphQLIntegrationTest.java
│
├── contract/                       # Contract Tests
│   ├── AccountServiceProviderTest.java
│   └── AccountServiceConsumerTest.java
│
├── e2e/                            # End-to-End Tests
│   ├── PaymentFlowE2ETest.java
│   └── AccountCreationE2ETest.java
│
├── performance/                    # Performance Tests
│   └── PaymentLoadTest.java
│
└── util/                           # Test Utilities
    ├── TestDataBuilder.java
    ├── TestContainersConfig.java
    └── MockDataGenerator.java
```

---

## Running Tests

```bash
# Run all tests
mvn test

# Run only unit tests
mvn test -Dtest="*Test"

# Run only integration tests
mvn test -Dtest="*IntegrationTest"

# Run specific test class
mvn test -Dtest=AccountServiceTest

# Run with coverage
mvn test jacoco:report

# Run contract tests
mvn test -Dtest="*ProviderTest,*ConsumerTest"

# Run E2E tests (requires running services)
mvn test -Dtest="*E2ETest" -Dskip.unit.tests=true
```

---

## Test Configuration

### application-test.yml

```yaml
spring:
  datasource:
    url: jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1
    driver-class-name: org.h2.Driver
  jpa:
    hibernate:
      ddl-auto: create-drop
  kafka:
    bootstrap-servers: localhost:9092
  redis:
    host: localhost
  cloud:
    discovery:
      enabled: false

logging:
  level:
    com.bank: DEBUG
    org.springframework.test: DEBUG
```

---

## Test Categories

### 1. Unit Tests (Fast, No Dependencies)

```java
@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private AccountService accountService;

    @Test
    void shouldCreateAccount() {
        // Given
        CreateAccountRequest request = new CreateAccountRequest("ACC-001", "user-123", BigDecimal.valueOf(1000));
        when(accountRepository.save(any())).thenReturn(createTestAccount());

        // When
        Account result = accountService.createAccount(request);

        // Then
        assertNotNull(result);
        assertEquals("ACC-001", result.getAccountNumber());
        verify(accountRepository).save(any());
    }
}
```

### 2. Integration Tests (Real Dependencies)

```java
@SpringBootTest
@Testcontainers
@ActiveProfiles("test")
class AccountServiceIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15")
            .withDatabaseName("test")
            .withUsername("test")
            .withPassword("test");

    @Container
    static KafkaContainer kafka = new KafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:7.4.0"));

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
    }

    @Autowired
    private AccountService accountService;

    @Test
    void shouldCreateAndRetrieveAccount() {
        // Given
        CreateAccountRequest request = new CreateAccountRequest("ACC-001", "user-123", BigDecimal.valueOf(1000));

        // When
        Account created = accountService.createAccount(request);
        Account retrieved = accountService.getAccount(created.getId());

        // Then
        assertNotNull(retrieved);
        assertEquals(created.getId(), retrieved.getId());
    }
}
```

### 3. Contract Tests (API Verification)

```java
@Provider("account-service")
@PactFolder("pacts")
class AccountServiceProviderTest {

    @Mock
    private AccountService accountService;

    @BeforeEach
    void setUp() {
        // Setup mocks
    }

    @State("account exists")
    void accountExists() {
        when(accountService.getAccount("acc-123")).thenReturn(createTestAccount());
    }

    @TestTemplate
    @ExtendWith(PactVerificationInvocationContextProvider.class)
    void verifyPact(PactVerificationContext context) {
        context.verifyInteraction();
    }
}
```

---

## Test Data Builders

```java
public class TestDataBuilder {

    public static Account.AccountBuilder anAccount() {
        return Account.builder()
                .id(UUID.randomUUID())
                .accountNumber("ACC-" + RandomStringUtils.randomNumeric(6))
                .ownerId("user-" + RandomStringUtils.randomAlphabetic(8))
                .balance(BigDecimal.valueOf(1000))
                .currency("USD")
                .status(AccountStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now());
    }

    public static Payment.PaymentBuilder aPayment() {
        return Payment.builder()
                .id(UUID.randomUUID())
                .fromAccountId(UUID.randomUUID())
                .toAccountId(UUID.randomUUID())
                .amount(BigDecimal.valueOf(500))
                .currency("USD")
                .status(PaymentStatus.INITIATED)
                .initiatedAt(LocalDateTime.now());
    }

    public static CreateAccountRequest aCreateAccountRequest() {
        return new CreateAccountRequest(
                "ACC-" + RandomStringUtils.randomNumeric(6),
                "user-" + RandomStringUtils.randomAlphabetic(8),
                BigDecimal.valueOf(1000)
        );
    }
}
```

---

## Test Coverage

### Target Coverage

| Component | Minimum Coverage |
|-----------|-----------------|
| Services | 80% |
| Controllers | 70% |
| Aggregates | 90% |
| Event Handlers | 85% |
| Overall | 75% |

### Check Coverage

```bash
# Generate report
mvn test jacoco:report

# Open report
open target/site/jacoco/index.html
```

---

## CI/CD Integration

```yaml
# .github/workflows/test.yml
name: Tests

on: [push, pull_request]

jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      
      - name: Set up JDK 21
        uses: actions/setup-java@v3
        with:
          java-version: '21'
          
      - name: Run Unit Tests
        run: mvn test -Dtest="*Test"
        
      - name: Run Integration Tests
        run: mvn test -Dtest="*IntegrationTest"
        
      - name: Generate Coverage Report
        run: mvn test jacoco:report
        
      - name: Upload Coverage
        uses: codecov/codecov-action@v3
```

---

## Best Practices

1. **Test Independence**: Tests should not depend on each other
2. **Test Data**: Use builders, not hardcoded values
3. **Naming Convention**: `should_<expected>_when_<condition>`
4. **Arrange-Act-Assert**: Clear test structure
5. **Mock External Services**: Don't call real APIs in tests
6. **Use Testcontainers**: For real database testing
7. **Test Error Cases**: Not just happy path
8. **Keep Tests Fast**: Slow tests won't be run
