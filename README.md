# SmartRoom — приложение гостя отеля

Веб-приложение для гостей: заказ услуг, корзина, заказы, настройки номера, профиль. Курсовой проект (РИС).

---

## Технологии

### Backend (`backend/`)

| Технология | Назначение |
|------------|------------|
| **Java 21** | Язык |
| **Spring Boot 3.2** | REST API, конфигурация |
| **Spring Security** | JWT, роли, защита эндпоинтов |
| **Spring OAuth2 Client** | вход через **Google** |
| **Spring Data JPA** | доступ к БД |
| **PostgreSQL** | хранение данных |
| **Flyway** | версионирование схемы БД |
| **JJWT** | генерация и проверка JWT |
| **MapStruct** | маппинг сущностей в DTO |
| **Lombok** | уменьшение шаблонного кода |
| **Stripe Java SDK** | Checkout Session, webhook оплаты |
| **Redis** + **Spring Cache** | кэш каталога услуг и настроек номера (TTL 10 мин.) |
| **Spring Kafka** | события заказов → брокер → уведомления гостю |
| **Доменные исключения** | `DomainException` → 404/400/409/403/502/503 + поле `code` в JSON |
| **Reflection** | `RecordPayloadInspector` — анализ компонентов Java record для отладочного лога |
| **Maven** | сборка и зависимости |
| **Testcontainers** (тесты) | интеграционные тесты с PostgreSQL |

### Frontend (`frontend/`)

| Технология | Назначение |
|------------|------------|
| **React 18** | UI |
| **TypeScript** | типизация |
| **Vite 5** | сборка и dev-сервер |
| **React Router 6** | маршрутизация |
| **Zustand** | состояние (авторизация, корзина) |
| **Axios** | HTTP-клиент к API |

### Инфраструктура и внешние сервисы

- **PostgreSQL** — локально или в Docker (порт по умолчанию в проекте: **5433**).
- **Redis 7** — кэш приложения (порт по умолчанию **6379**); без запущенного Redis backend не стартует.
- **Docker / Docker Compose** — контейнеры PostgreSQL, Redis, **Redpanda (Kafka API)**, backend, nginx (см. `docker-compose.yml`).
- **Redpanda / Kafka** — топик `hotel.order.notifications`: после создания, оплаты или отмены заказа событие уходит в брокер, consumer кладёт текст в in-memory хранилище; фронт опрашивает `GET /api/v1/notifications?afterId=`.
- **Google OAuth 2.0** — авторизация (Client ID / Secret в консоли Google Cloud).
- **Stripe** — приём оплаты (тестовые ключи, webhook для подтверждения платежа).

### Админ-панель

Требуется JWT с ролью **`ROLE_ADMIN`** (в сидах: `admin@hotel.com`). Все эндпоинты с префиксом **`/api/v1/admin/*`** защищены `@PreAuthorize("hasRole('ADMIN')")`.

| Метод | Путь | Назначение |
|--------|------|------------|
| GET | `/admin/summary` | Сводка: номера, гости, услуги, открытые обращения, заказы |
| GET | `/admin/orders` | Все заказы (гость, комната, позиции) |
| PATCH | `/admin/orders/{id}/status` | Смена статуса заказа (допустимые переходы в `AdminOrderService`) |
| GET | `/admin/support-requests` | Все обращения «Помощь в номер» |
| PATCH | `/admin/support-requests/{id}/status` | Статус обращения |
| GET | `/admin/guests` | Профили гостей и привязка к номерам |
| GET | `/admin/rooms` | Номерной фонд |
| CRUD | `/admin/services` | Каталог услуг (как раньше) |

Во фронте: раздел **`/admin`** (подстраницы: обзор, заказы, обращения, гости, номера, услуги).

---

## Структура репозитория

```
ris_kurs/
├── docker-compose.yml       # PostgreSQL + Redis + Redpanda + backend + nginx (фронт)
├── backend/
│   ├── Dockerfile
│   ├── src/main/resources/
│   │   ├── application.yml
│   │   └── application-docker.yml  # профиль docker (БД, forward-headers)
│   └── db/migration/        # Flyway: V1__…, V2__…, V3__…
├── frontend/
│   ├── Dockerfile
│   ├── nginx.conf           # прокси /api, /oauth2 → backend в Docker
│   └── vite.config.ts       # прокси при локальном npm run dev
└── README.md
```

---

## Требования

- **JDK 21** (или совместимый; в проекте также проверялся Java 23)
- **Node.js 18+** и **npm**
- **PostgreSQL** с созданной БД (см. ниже)
- **Redis** — локально (`redis-server` / Docker `redis:7-alpine`) на **localhost:6379**, либо только через Compose
- **Kafka (Redpanda)** — для уведомлений: при локальном запуске бэкенда поднимите брокер, например `docker compose up -d redpanda`, и задайте **`KAFKA_BOOTSTRAP_SERVERS=localhost:19092`** (см. `.env.example`). Без доступного брокера Spring не стартует.
- **Maven 3.8+** (или используйте встроенный wrapper, если добавите)
- **Docker Desktop** (или Docker Engine + Compose) — для запуска через Compose

---

## База данных

1. Создайте БД, например:

   ```sql
   CREATE DATABASE hotel_app;
   ```

2. Учётные данные и URL задаются в `backend/src/main/resources/application.yml`:

   - по умолчанию: `jdbc:postgresql://localhost:5433/hotel_app`, пользователь `postgres`, пароль `postgres`.

3. При старте приложения **Flyway** применит миграции (`V1` — схема, `V2` — тестовые данные, `V3` — платежи).

Если после правок старых миграций Flyway сообщает о **несовпадении checksum** для уже применённой версии, выполните `flyway repair` для этой БД или пересоздайте схему на чистой БД для разработки.

---

## Переменные окружения (опционально)

Их можно не задавать, если достаточно значений по умолчанию в `application.yml` и вы не используете Google/Stripe.

| Переменная | Назначение |
|------------|------------|
| `GOOGLE_CLIENT_ID` | OAuth 2.0 Client ID (Google Cloud) |
| `GOOGLE_CLIENT_SECRET` | OAuth 2.0 Client Secret |
| `STRIPE_SECRET_KEY` | секретный ключ Stripe (sk_test_…) |
| `STRIPE_WEBHOOK_SECRET` | секрет подписи webhook (whsec_… или из Stripe CLI) |
| `STRIPE_CURRENCY` | код валюты для Checkout (по умолчанию `usd`) |
| `APP_FRONTEND_URL` | Базовый URL фронта для Stripe (success/cancel) и запасной вариант, если OAuth открыт напрямую на порту **8080**. Редирект после **Google** берётся из того же origin, что и запрос (через `Host` / `X-Forwarded-*`), чтобы JWT попал в `localStorage` нужного порта (`http://localhost` и `http://localhost:5173` — разные origin). |
| `REDIS_HOST` | хост Redis (по умолчанию `localhost`; в Compose — `redis`) |
| `REDIS_PORT` | порт Redis (по умолчанию `6379`) |

**Google Cloud Console** → APIs & Services → Credentials → ваш OAuth 2.0 Client ID → **Authorized redirect URIs**. Должны быть перечислены **все** URI, с которых реально идёт вход (иначе ошибка **400: redirect_uri_mismatch**):

- `http://localhost:8080/login/oauth2/code/google` — backend напрямую
- `http://localhost/login/oauth2/code/google` — Docker / nginx, **http://localhost** (порт 80)
- `http://localhost:5173/login/oauth2/code/google` — **http://localhost:5173** (тот же nginx в Docker, см. `5173:80` в `docker-compose.yml`) или локальный `npm run dev`

После правок в консоли Google подождите 1–5 минут и пересоберите frontend-образ, если меняли `nginx.conf`: `docker compose up --build -d frontend`.

**Stripe (локально):** пересылка webhook:

```bash
stripe listen --forward-to localhost:8080/api/v1/payments/webhook
```

---

## Запуск

### Рекомендуемый способ: всё в Docker (одна команда)

Из **корня репозитория** (где лежит `docker-compose.yml`):

```bash
docker compose up --build -d
```

Поднимаются **PostgreSQL**, **Redis**, **backend** (Spring Boot, профиль `docker`) и **frontend** (nginx со статикой). Frontend стартует после того, как backend проходит проверку готовности (`/actuator/health`).

Если нужен вывод логов в терминал, уберите `-d`.

### Docker Compose (детали)

Сервисы:

| Сервис    | Описание | Порт на хосте |
|-----------|----------|----------------|
| `postgres` | PostgreSQL 16, БД `hotel_app` | **5433** |
| `redis`    | Redis 7 (кэш Spring) | **6379** |
| `backend`  | Spring Boot, профиль `docker` | **8080** |
| `frontend` | nginx + статика Vite build | **80** и **5173** (оба — тот же nginx) |

- UI: **http://localhost** или **http://localhost:5173** (nginx проксирует `/api`, `/oauth2`, `/login/oauth2` на backend).
- API напрямую: **http://localhost:8080**.
- `APP_FRONTEND_URL` и `STRIPE_CURRENCY` задаются в `docker-compose.yml` (можно через `.env` на хосте для подстановки).
- Ключи **Google / Stripe** в образе по умолчанию берутся из `application.yml`. Не передавайте в контейнер **пустые** `GOOGLE_CLIENT_ID` / `GOOGLE_CLIENT_SECRET` (например через `environment: ... ${VAR:-}` с пустым значением) — Spring выдаст ошибку «Client id must not be empty». Для своих ключей добавьте в секцию `environment` сервиса `backend` только непустые значения или смонтируйте свой `application.yml`.
- `APP_FRONTEND_URL` в Compose по умолчанию: `http://localhost` (редиректы OAuth и Stripe после оплаты).
- Шаблон переменных: [.env.example](.env.example) — скопируйте в `.env` при необходимости.

Остановка: `docker compose down`. Данные PostgreSQL в volume `hotel_pgdata` сохраняются.

Только PostgreSQL в Docker, backend/frontend локально — можно поднять `postgres` отдельно или использовать порт **5433** как в `application.yml`.

### Backend (локально)

Из каталога `backend/`:

```bash
mvn spring-boot:run
```

Или сборка и запуск JAR:

```bash
mvn -DskipTests package
java -jar target/hotel-app-backend-0.0.1-SNAPSHOT.jar
```

API по умолчанию: **http://localhost:8080**

### Frontend (локально)

Из каталога `frontend/`:

```bash
npm install
npm run dev
```

Приложение: **http://localhost:5173** (прокси на backend для `/api`, `/oauth2`, `/login/oauth2`).

### Полезные команды

| Команда | Где | Описание |
|---------|-----|----------|
| `mvn compile` | `backend/` | компиляция без тестов |
| `mvn test` | `backend/` | unit / интеграционные тесты |
| `mvn -DskipTests package` | `backend/` | JAR для деплоя |
| `npm run dev` | `frontend/` | dev-сервер с HMR |
| `npm run build` | `frontend/` | production-сборка в `dist/` |
| `npm run preview` | `frontend/` | предпросмотр production-сборки |
| `npm run lint` | `frontend/` | ESLint |
| `docker compose up --build -d` | корень репозитория | сборка и запуск в фоне (без логов в консоли) |
| `docker compose down` | корень | остановка контейнеров |
| `docker compose build` | корень | только пересборка образов |

---

## Функциональность (текущая)

- **Регистрация и вход** по email/паролю; выдача **JWT**.
- **Вход через Google** — OAuth2, после успеха редирект на фронт с токеном (`/oauth-callback`).
- **Каталог услуг** — просмотр активных услуг (с авторизацией); в БД около **20** позиций (Flyway `V2` + `V4`); ответы кэшируются в **Redis** (по категории).
- **Админка услуг** — пользователь с ролью `ADMIN` (тестовый вход `admin@hotel.com` / `password123`): CRUD `/api/v1/admin/services`, страница **«Админ: услуги»** (`/admin/services`); «Скрыть» = `is_active = false`, кэш каталога сбрасывается.
- **Настройки номера** — GET кэшируется в Redis; после PATCH кэш сбрасывается для этого номера.
- **Корзина** — добавление позиций, оформление заказа (guest/room из формы).
- **Заказы** — список по гостю, отмена в допустимых статусах.
- **Оплата Stripe** — для заказа в статусе `CREATED`: создание Checkout Session, после успешной оплаты (webhook `checkout.session.completed`) заказ переводится в **PAID**, запись в таблице `payments`.
- **Номер** — настройки комнаты (температура, свет и т.д., по реализованному API).
- **Профиль** — данные пользователя/гостя (по реализованным эндпоинтам); опционально **Web Push** о заказах (кнопка в профиле, если на сервере заданы VAPID-ключи).
- **Email и push о заказах** — после оплаты (`PAID`) и после выполнения (`COMPLETED` в админке) отправляются **письмо** (если заданы `SPRING_MAIL_*` и при необходимости `APP_MAIL_FROM` в `.env`) и **Web Push** (если в `.env` заданы `APP_VAPID_PUBLIC_KEY`, `APP_VAPID_PRIVATE_KEY`, опционально `APP_VAPID_SUBJECT`). Шаблон переменных — `.env.example` (скопируйте в `.env`, не коммитьте). Дубли при повторном webhook не создаются: событие публикуется только при реальном переходе статуса.
- **CORS** настроен для `http://localhost`, `http://localhost:5173` и `http://localhost:3000`.

---

## Планы на будущее (ориентир для развития)

Ниже — направления, от которых можно отталкиваться в следующих итерациях:

1. **Связка «пользователь ↔ гость» без ручного ввода ID** — автоматическое определение `guestId` по JWT на бэкенде и на фронте.
2. **Роли и доступ** — расширить админ-панель (заказы, поддержка) и сценарии для персонала `STAFF`.
3. **Валидация бизнес-правил** — слоты услуг, лимиты, отмена с политикой возврата через Stripe.
4. **Деплой** — CI/CD (GitHub Actions / GitLab CI), публикация образов в registry, продакшен-секреты и HTTPS.
5. **Тесты** — расширение API-тестов, e2e (Playwright/Cypress) для критичных сценариев.
6. **Локализация** — вынести строки UI, единый формат валют и дат (цены в интерфейсе — **BYN**, белорусский рубль).
7. **Безопасность** — ротация JWT-секрета, refresh-токены, rate limiting, аудит платежей.

---

## API (кратко)

Базовый префикс: `/api/v1/`

- `/auth/register`, `/auth/login` — регистрация и вход.
- `/services` — услуги (требуется JWT).
- `/orders`, `/orders/by-guest/{id}`, `/orders/{id}/cancel` — заказы.
- `/payments/checkout-session` — создание сессии Stripe (JWT).
- `/admin/services` — CRUD услуг (только `ROLE_ADMIN`).
- `/payments/webhook` — webhook Stripe (без JWT, проверка подписи).
- `/push/vapid-public-key` (GET, без JWT) — публичный VAPID для подписки в браузере.
- `/push/subscriptions` (POST/DELETE, JWT) — сохранить/удалить подписку Web Push.

Полный список смотрите в контроллерах пакета `ru.ris.hotelapp.api.controller` (при необходимости можно подключить springdoc-openapi и использовать `/swagger-ui.html` — маршруты уже разрешены в Security).

---

## Лицензия и контекст

Учебный проект. Перед публикацией смените секреты JWT, пароли БД и ключи внешних сервисов.
