# SteamTimeManage

Сервис для отслеживания игровой статистики Steam. Покажет сколько времени потрачено на игры за день, неделю, месяц с разбивкой по играм и дням.

## Архитектура

```
[React Frontend] <--REST--> [Spring Boot Backend] <--HTTP--> [Steam Web API]
                                    |
                              [PostgreSQL DB]
```

## Требования

- JDK 17+
- PostgreSQL
- Node.js 18+
- Steam Web API Key ([получить тут](https://steamcommunity.com/dev/apikey))

## Backend

**Стек:** Kotlin, Spring Boot 3, Spring Data JPA, WebClient

```bash
cd backend

# Установить переменные окружения
export STEAM_API_KEY=your_key_here
export DB_USERNAME=postgres
export DB_PASSWORD=postgres

# Создать БД
createdb steamtime

# Запуск
./gradlew bootRun
```

Backend стартует на `http://localhost:8080`.

### API Endpoints

| Method | URL | Описание |
|--------|-----|----------|
| GET | `/api/player/resolve?query=...` | Резолв vanity URL / ссылки → steamId |
| GET | `/api/player/{steamId}` | Профиль + общая статистика |
| GET | `/api/player/{steamId}/stats?period=day\|week\|month` | Время за период |
| GET | `/api/player/{steamId}/games?period=week\|month` | Игры за период |
| GET | `/api/player/{steamId}/daily` | Разбивка по дням за неделю |

## Frontend

**Стек:** React 18, TypeScript, Vite, Tailwind CSS, Recharts, React Router

```bash
cd frontend
npm install
npm run dev
```

Frontend стартует на `http://localhost:5173` и проксирует `/api` запросы на backend.

## Как это работает

Steam API не предоставляет разбивку playtime по дням — только `playtime_forever` и `playtime_2weeks`. Поэтому бэкенд каждый час делает снапшоты playtime для отслеживаемых игроков и вычисляет разницу между снапшотами для отображения статистики по периодам.
