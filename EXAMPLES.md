# Примеры использования зависимостей

## 1. Spring Data MongoDB Reactive (`spring-boot-starter-data-mongodb-reactive`)

### Модель
```kotlin
@Document(collection = "users")
data class User(
    @Id val id: String? = null,
    val username: String,
    val email: String,
    val tags: List<String> = emptyList()
)
```

### Репозиторий
```kotlin
interface UserRepository : ReactiveMongoRepository<User, String> {
    fun findByUsername(username: String): Flux<User>
    fun findByTagsContaining(tag: String): Flux<User>
}
```

### Использование
```kotlin
fun getUsersByTag(tag: String): Flux<UserDto> {
    return userRepository.findByTagsContaining(tag)
        .map { it.toDto() }
}
```

---

## 2. Spring Data R2DBC (`spring-boot-starter-data-r2dbc`)

### Модель
```kotlin
@Table("orders")
data class Order(
    @Id val id: Long? = null,
    val userId: String,
    val productName: String,
    val price: BigDecimal
)
```

### Репозиторий с кастомными запросами
```kotlin
interface OrderRepository : ReactiveCrudRepository<Order, Long> {
    fun findByUserId(userId: String): Flux<Order>
    
    @Query("SELECT * FROM orders WHERE price > :minPrice")
    fun findExpensiveOrders(minPrice: BigDecimal): Flux<Order>
}
```

### Использование
```kotlin
fun getExpensiveOrders(minPrice: BigDecimal): Flow<OrderDto> {
    return orderRepository.findExpensiveOrders(minPrice)
        .asFlow()
        .map { it.toDto() }
}
```

---

## 3. Spring WebFlux (`spring-boot-starter-webflux`)

### REST контроллер с различными подходами

#### Suspend функции (корутины)
```kotlin
@PostMapping
suspend fun createUser(@RequestBody request: CreateUserRequest): ResponseEntity<UserDto> {
    val user = userService.createUser(request)
    return ResponseEntity.status(HttpStatus.CREATED).body(user)
}

@GetMapping("/{id}")
suspend fun getUserById(@PathVariable id: String): ResponseEntity<UserDto> {
    val user = userService.getUserById(id)
    return if (user != null) {
        ResponseEntity.ok(user)
    } else {
        ResponseEntity.notFound().build()
    }
}
```

#### Flow (реактивный поток Kotlin)
```kotlin
@GetMapping
fun getAllUsers(): Flow<UserDto> {
    return userService.getAllUsers()
}
```

#### Flux (Project Reactor)
```kotlin
@GetMapping("/by-tag/{tag}")
fun getUsersByTag(@PathVariable tag: String): Flux<UserDto> {
    return userService.getUsersByTag(tag)
}
```

#### Mono (Project Reactor)
```kotlin
@GetMapping("/older-than/{age}")
fun getUsersOlderThan(@PathVariable age: Int): Mono<List<UserDto>> {
    return userService.getUsersOlderThan(age)
}
```

---

## 4. Jackson Kotlin Module (`jackson-module-kotlin`)

### Конфигурация
```kotlin
@Configuration
class WebFluxConfig : WebFluxConfigurer {
    override fun configureHttpMessageCodecs(configurer: ServerCodecConfigurer) {
        val objectMapper = ObjectMapper().registerModule(KotlinModule.Builder().build())
        configurer.defaultCodecs().jackson2JsonEncoder(Jackson2JsonEncoder(objectMapper))
        configurer.defaultCodecs().jackson2JsonDecoder(Jackson2JsonDecoder(objectMapper))
    }
}
```

### Data классы автоматически сериализуются
```kotlin
data class UserDto(
    val id: String?,
    val username: String,
    val email: String,
    val tags: List<String> = emptyList()  // значения по умолчанию работают
)
```

---

## 5. Reactor Kotlin Extensions (`reactor-kotlin-extensions`)

### switchIfEmpty с lambda
```kotlin
fun getOrdersByUserId(userId: String): Flux<OrderDto> {
    return orderRepository.findByUserId(userId)
        .map { it.toDto() }
        .switchIfEmpty { Flux.empty() }  // Kotlin-friendly синтаксис
}
```

### toFlux() расширение
```kotlin
private fun <T> Flow<T>.asFlux(): Flux<T> = this.toFlux()
```

---

## 6. Kotlin Reflect (`kotlin-reflect`)

Используется автоматически:
- Spring для создания бинов
- Jackson для сериализации data классов
- Получение метаданных классов

```kotlin
@Service
class UserService(private val userRepository: UserRepository)  // inject работает благодаря рефлексии
```

---

## 7. Kotlinx Coroutines Reactor (`kotlinx-coroutines-reactor`)

### Конвертация Mono/Flux в корутины

#### awaitFirst() - получить первый элемент
```kotlin
suspend fun createUser(request: CreateUserRequest): UserDto {
    val user = User(...)
    return userRepository.save(user).awaitFirst().toDto()
}
```

#### awaitFirstOrNull() - может вернуть null
```kotlin
suspend fun getUserById(id: String): UserDto? {
    return userRepository.findById(id).awaitFirstOrNull()?.toDto()
}
```

#### asFlow() - конвертация Flux в Flow
```kotlin
fun getAllUsers(): Flow<UserDto> {
    return userRepository.findAll()
        .asFlow()
        .map { it.toDto() }
}
```

#### Обработка исключений
```kotlin
suspend fun deleteUser(id: String): Boolean {
    return try {
        userRepository.deleteById(id).awaitFirstOrNull()
        true
    } catch (e: Exception) {
        false
    }
}
```

---

## 8. Configuration Processor (`spring-boot-configuration-processor`)

### Создание типизированных properties
```kotlin
@ConfigurationProperties(prefix = "app.database")
data class DatabaseProperties(
    val poolSize: Int = 10,
    val connectionTimeout: Long = 3000
)
```

### В application.yaml
```yaml
app:
  database:
    pool-size: 20
    connection-timeout: 5000
```

---

## 9. Reactor Test (`reactor-test`)

### StepVerifier для тестирования Flux
```kotlin
@Test
fun `getUsersByTag should return users with tag`() {
    val users = listOf(
        User(id = "1", username = "user1", tags = listOf("kotlin")),
        User(id = "2", username = "user2", tags = listOf("kotlin"))
    )

    whenever(userRepository.findByTagsContaining("kotlin"))
        .thenReturn(Flux.fromIterable(users))

    val result = userService.getUsersByTag("kotlin")

    StepVerifier.create(result)
        .expectNextMatches { it.username == "user1" }
        .expectNextMatches { it.username == "user2" }
        .verifyComplete()
}
```

### Тестирование Mono
```kotlin
@Test
fun `getUsersOlderThan should return list`() {
    whenever(userRepository.findByAgeGreaterThan(25))
        .thenReturn(Flux.fromIterable(users))

    val result = userService.getUsersOlderThan(25)

    StepVerifier.create(result)
        .expectNextMatches { it.size == 2 }
        .verifyComplete()
}
```

---

## 10. Kotlinx Coroutines Test (`kotlinx-coroutines-test`)

### runTest для suspend функций
```kotlin
@Test
fun `createUser should save and return user`() = runTest {
    val request = CreateUserRequest(
        username = "testuser",
        email = "test@example.com",
        age = 25
    )
    
    val savedUser = User(id = "123", ...)
    whenever(userRepository.save(any())).thenReturn(Mono.just(savedUser))

    val result = userService.createUser(request)

    assertNotNull(result)
    assertEquals("123", result.id)
}
```

---

## 11. Комплексный пример: агрегация данных из MongoDB + PostgreSQL

### Сервис
```kotlin
@Service
class AggregateService(
    private val userService: UserService,
    private val orderService: OrderService
) {
    data class UserWithOrders(
        val user: UserDto,
        val orders: List<OrderDto>
    )

    suspend fun getUsersWithOrders(): List<UserWithOrders> {
        val users = userService.getAllUsers().toList()
        return users.map { user ->
            val orders = orderService.getOrdersByUserId(user.id!!)
                .collectList()
                .awaitFirstOrNull() ?: emptyList()
            UserWithOrders(user, orders)
        }
    }

    suspend fun getUserWithOrdersById(userId: String): UserWithOrders? {
        val user = userService.getUserById(userId) ?: return null
        val orders = orderService.getOrdersByUserId(userId)
            .collectList()
            .awaitFirstOrNull() ?: emptyList()
        return UserWithOrders(user, orders)
    }
}
```

### Контроллер
```kotlin
@RestController
@RequestMapping("/api/aggregate")
class AggregateController(private val aggregateService: AggregateService) {

    @GetMapping("/users-with-orders")
    suspend fun getUsersWithOrders(): List<UserWithOrders> {
        return aggregateService.getUsersWithOrders()
    }

    @GetMapping("/users-with-orders/{userId}")
    suspend fun getUserWithOrdersById(@PathVariable userId: String): ResponseEntity<UserWithOrders> {
        val result = aggregateService.getUserWithOrdersById(userId)
        return if (result != null) {
            ResponseEntity.ok(result)
        } else {
            ResponseEntity.notFound().build()
        }
    }
}
```

---

## Сравнение подходов

### Suspend (корутины)
✅ Читаемый императивный код  
✅ Легкая обработка ошибок  
✅ Лучше для линейной бизнес-логики  

```kotlin
suspend fun process() {
    val user = userRepository.findById(id).awaitFirst()
    val order = orderRepository.save(order).awaitFirst()
    return result
}
```

### Flow (Kotlin)
✅ Идиоматично для Kotlin  
✅ Холодные потоки  
✅ Поддержка backpressure  

```kotlin
fun getAll(): Flow<User> {
    return repository.findAll().asFlow()
}
```

### Flux/Mono (Reactor)
✅ Богатая библиотека операторов  
✅ Продвинутая композиция потоков  
✅ Лучше для сложных реактивных пайплайнов  

```kotlin
fun complex(): Flux<Result> {
    return flux1.zipWith(flux2)
        .flatMap { ... }
        .retry(3)
}
```

---

## Запуск и тестирование

### Установка зависимостей
```bash
./gradlew build
```

### Запуск приложения
```bash
./gradlew bootRun
```

### Запуск тестов
```bash
./gradlew test
```

### Запуск с профилем
```bash
./gradlew bootRun --args='--spring.profiles.active=dev'
```

