# Table Application

Проект для отслеживания учебного расписания:
- `app/` — Android-клиент (Kotlin, Jetpack Compose, MVVM, Hilt, Room, Retrofit, AlarmManager).
- `server/` — backend на Cloudflare Workers (TypeScript + Hono) с базой Cloudflare D1.

## Быстрый обзор

### Android
- Экран расписания с фильтром по важности.
- Экран раскраски с редактированием важности/уведомлений и массовым применением уведомлений по диапазону важности.
- Экран администратора с добавлением/редактированием/удалением пар.
- Экран настроек URL/ключей/группы.
- Локальный кэш в Room + синхронизация с сервером.
- Еженедельные уведомления через AlarmManager за 15 минут до пары.

### Сервер
- `GET /groups` — список групп (требует `X-Read-Key`).
- `GET /schedules?group=...` — расписание группы (требует `X-Read-Key`).
- `POST /schedules` — создание записи (требует `X-Write-Key`).
- `PUT /schedules/{id}` — обновление записи (требует `X-Write-Key`).
- `DELETE /schedules/{id}` — удаление записи (требует `X-Write-Key`).

## Стандартные ключи доступа
- `READ_KEY = read123`
- `WRITE_KEY = write456`

Ключи должны задаваться как секреты Worker (`wrangler secret put ...`), а не храниться в коде.
