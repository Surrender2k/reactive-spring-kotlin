# Настройка и запуск проекта

## Быстрый старт (без баз данных)

Приложение можно запустить **без MongoDB и PostgreSQL** для демонстрации WebFlux и корутин:

```bash
./gradlew bootRun
```

Приложение запустится на http://localhost:8080

### Проверка работоспособности:

```bash
# Простой health check (Mono)
curl http://localhost:8080/api/health

# Демо корутин (suspend)
curl http://localhost:8080/api/health/demo
```

---

## Полный запуск (с базами данных)

### 1. Запуск MongoDB через Docker

```bash
docker run -d \
  --name demo-mongodb \
  -p 27017:27017 \
  -e MONGO_INITDB_DATABASE=demo \
  mongo:latest
```

### 2. Запуск PostgreSQL через Docker

```bash
docker run -d \
  --name demo-postgres \
  -p 5432:5432 \
  -e POSTGRES_DB=demo \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  postgres:latest
```

### 3. Проверка запущенных контейнеров

```bash
docker ps
```

### 4. Запуск приложения с профилем

```bash
./gradlew bootRun --args='--spring.profiles.active=with-databases'
```

### 5. Тестирование API

#### Создание пользователя (MongoDB)
```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "username": "ivan",
    "email": "ivan@example.com",
    "age": 28,
    "tags": ["kotlin", "spring", "reactive"]
  }'
```

#### Получение всех пользователей
```bash
curl http://localhost:8080/api/users
```

#### Создание заказа (PostgreSQL)
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "USER_ID_FROM_PREVIOUS_RESPONSE",
    "productName": "Ноутбук",
    "quantity": 1,
    "price": 75000.00
  }'
```

#### Получение заказов пользователя
```bash
curl http://localhost:8080/api/orders/user/USER_ID
```

#### Агрегация данных из MongoDB + PostgreSQL
```bash
curl http://localhost:8080/api/aggregate/users-with-orders
```

---

## Остановка и очистка

### Остановка контейнеров
```bash
docker stop demo-mongodb demo-postgres
```

### Удаление контейнеров
```bash
docker rm demo-mongodb demo-postgres
```

### Удаление данных (опционально)
```bash
docker volume prune
```

---

## Docker Compose (альтернатива)

Создайте файл `docker-compose.yml`:

```yaml
version: '3.8'

services:
  mongodb:
    image: mongo:latest
    container_name: demo-mongodb
    ports:
      - "27017:27017"
    environment:
      MONGO_INITDB_DATABASE: demo
    volumes:
      - mongodb_data:/data/db

  postgres:
    image: postgres:latest
    container_name: demo-postgres
    ports:
      - "5432:5432"
    environment:
      POSTGRES_DB: demo
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: postgres
    volumes:
      - postgres_data:/var/lib/postgresql/data

volumes:
  mongodb_data:
  postgres_data:
```

Запуск:
```bash
docker-compose up -d
```

Остановка:
```bash
docker-compose down
```

---

## Структура профилей

### Профиль по умолчанию (без БД)
- Отключены MongoDB и PostgreSQL автоконфигурации
- Работают только WebFlux контроллеры
- Доступен `/api/health` для проверки

### Профиль `with-databases`
- Включены все автоконфигурации
- Требуются запущенные MongoDB и PostgreSQL
- Доступны все API endpoints

---

## Troubleshooting

### Ошибка: "database demo does not exist"
**Решение**: Убедитесь что PostgreSQL запущен и создана БД `demo`

```bash
docker exec -it demo-postgres psql -U postgres -c "CREATE DATABASE demo;"
```

### Ошибка: "Connection refused to MongoDB"
**Решение**: Проверьте что MongoDB запущен

```bash
docker logs demo-mongodb
```

### Порты заняты
**Решение**: Измените порты в `docker run` командах:

```bash
# MongoDB на другом порту
docker run -d -p 27018:27017 ...

# И в application.yaml измените:
spring.data.mongodb.uri: mongodb://localhost:27018/demo
```

---

## Полезные команды

### Проверка логов Spring приложения
```bash
./gradlew bootRun | grep -i error
```

### Проверка подключения к PostgreSQL
```bash
docker exec -it demo-postgres psql -U postgres -d demo -c "\dt"
```

### Проверка данных в MongoDB
```bash
docker exec -it demo-mongodb mongosh demo --eval "db.users.find().pretty()"
```

### Очистка данных
```bash
# PostgreSQL
docker exec -it demo-postgres psql -U postgres -d demo -c "TRUNCATE orders;"

# MongoDB
docker exec -it demo-mongodb mongosh demo --eval "db.users.deleteMany({})"
```

