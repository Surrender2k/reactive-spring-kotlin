# Демонстрация Spring Boot Reactive с Kotlin

Этот проект демонстрирует использование всех зависимостей из build.gradle.kts в реальном приложении.

## Используемые технологии и зависимости

### 1. **spring-boot-starter-data-mongodb-reactive**
- Реактивная работа с MongoDB
- Используется в `User` модели и `UserRepository`
- Поддержка реактивных операций через `Flux` и `Mono`

### 2. **spring-boot-starter-data-r2dbc**
- Реактивная работа с реляционными БД (PostgreSQL)
- Используется в `Order` модели и `OrderRepository`
- Асинхронный доступ к данным через R2DBC

### 3. **spring-boot-starter-webflux**
- Реактивный веб-фреймворк
- Все контроллеры (`UserController`, `OrderController`, `AggregateController`)
- Поддержка реактивных стримов и корутин

### 4. **jackson-module-kotlin**
- Сериализация/десериализация Kotlin классов
- Автоматически настроен в `WebFluxConfig`
- Используется во всех REST endpoints

### 5. **reactor-kotlin-extensions**
- Kotlin расширения для Project Reactor
- Используется в `OrderService` (`.switchIfEmpty {}`)
- Используется в `AggregateService` для конвертации Flow в Flux

### 6. **kotlin-reflect**
- Рефлексия для Kotlin
- Необходима для Spring и Jackson
- Используется автоматически фреймворком

### 7. **kotlinx-coroutines-reactor**
- Интеграция корутин с Reactor
- Методы `.awaitFirst()`, `.awaitFirstOrNull()`, `.asFlow()`
- Используется во всех сервисах для suspend функций

### 8. **spring-boot-configuration-processor**
- Обработка аннотаций конфигурации
- Используется в `DatabaseProperties`
- Генерирует метаданные для IDE

### 9. **reactor-test**
- Тестирование реактивных потоков
- `StepVerifier` в тестах (`UserServiceTest`, `OrderServiceTest`)
- Проверка асинхронных операций

### 10. **kotlinx-coroutines-test**
- Тестирование корутин
- `runTest {}` для suspend функций в тестах
- Используется в `UserServiceTest` и `OrderServiceTest`

## Структура проекта

```
src/main/kotlin/com/example/demo/
├── config/
│   ├── DatabaseConfig.kt          # Конфигурация MongoDB и R2DBC
│   └── WebFluxConfig.kt           # Конфигурация WebFlux и Jackson
├── controller/
│   ├── UserController.kt          # REST API для пользователей
│   ├── OrderController.kt         # REST API для заказов
│   └── AggregateController.kt     # Агрегация данных из MongoDB и PostgreSQL
├── dto/
│   ├── UserDto.kt                 # DTO для пользователей
│   └── OrderDto.kt                # DTO для заказов
├── model/
│   ├── User.kt                    # MongoDB документ
│   └── Order.kt                   # PostgreSQL сущность
├── repository/
│   ├── UserRepository.kt          # Reactive MongoDB Repository
│   └── OrderRepository.kt         # R2DBC Repository
└── service/
    ├── UserService.kt             # Бизнес-логика с корутинами
    ├── OrderService.kt            # Бизнес-логика с Reactor
    └── AggregateService.kt        # Комбинирование данных из двух БД
```

## API Endpoints

### Пользователи (MongoDB)
- `POST /api/users` - создать пользователя
- `GET /api/users` - получить всех пользователей (Flow)
- `GET /api/users/{id}` - получить пользователя по ID (suspend)
- `GET /api/users/by-tag/{tag}` - найти по тегу (Flux)
- `GET /api/users/older-than/{age}` - найти старше возраста (Mono)
- `DELETE /api/users/{id}` - удалить пользователя

### Заказы (PostgreSQL)
- `POST /api/orders` - создать заказ
- `GET /api/orders/{id}` - получить заказ по ID
- `GET /api/orders/user/{userId}` - заказы пользователя (Flux)
- `GET /api/orders/expensive?minPrice=100` - дорогие заказы (Flow)
- `GET /api/orders/recent/{userId}?limit=10` - последние заказы
- `DELETE /api/orders/{id}` - удалить заказ

### Агрегация
- `GET /api/aggregate/users-with-orders` - все пользователи с заказами (suspend)
- `GET /api/aggregate/users-with-orders/{userId}` - пользователь с заказами (suspend)

## Демонстрация возможностей

### Корутины
```kotlin
suspend fun createUser(request: CreateUserRequest): UserDto {
    return userRepository.save(user).awaitFirst().toDto()
}
```

### Реактивные потоки (Flux/Mono)
```kotlin
fun getUsersByTag(tag: String): Flux<UserDto> {
    return userRepository.findByTagsContaining(tag)
        .map { it.toDto() }
}
```

### Flow (Kotlin Coroutines)
```kotlin
fun getAllUsers(): Flow<UserDto> {
    return userRepository.findAll()
        .asFlow()
        .map { it.toDto() }
}
```

### Комбинирование MongoDB + PostgreSQL
```kotlin
suspend fun getUsersWithOrders(): List<UserWithOrders> {
    val users = userService.getAllUsers().toList()
    return users.map { user ->
        val orders = orderService.getOrdersByUserId(user.id!!)
            .collectList()
            .awaitFirstOrNull() ?: emptyList()
        UserWithOrders(user, orders)
    }
}
```

## Запуск проекта

### Требования
- Java 21
- MongoDB (localhost:27017)
- PostgreSQL (localhost:5432)

### База данных
PostgreSQL создаст таблицу автоматически из `schema.sql`.

MongoDB коллекция создастся автоматически при первом запросе.

### Запуск
```bash
./gradlew bootRun
```

## Тестирование

```bash
./gradlew test
```

Тесты демонстрируют:
- `StepVerifier` для тестирования Flux/Mono
- `runTest` для тестирования suspend функций
- `WebTestClient` для интеграционных тестов контроллеров

## Примеры запросов

### Создать пользователя
```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john",
    "email": "john@example.com",
    "age": 30,
    "tags": ["kotlin", "reactive"]
  }'
```

### Создать заказ
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "USER_ID",
    "productName": "Laptop",
    "quantity": 1,
    "price": 999.99
  }'
```

### Получить пользователей с заказами
```bash
curl http://localhost:8080/api/aggregate/users-with-orders
```

