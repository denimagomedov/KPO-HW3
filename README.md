# Антиплагиат — микросервисное приложение

Система для приёма контрольных работ, их хранения и проверки на плагиат. Реализовано на Java 21 + Spring Boot 3.2 + Gradle, развертывается через Docker Compose.

## Архитектура и роли сервисов
- **API Gateway (8080)** — единственная точка входа для клиентов. Принимает загрузку работы, отправляет файл в хранилище, запускает анализ и возвращает агрегированный ответ. При недоступности внутренних сервисов возвращает 502 с понятным текстом.
- **File Storage Service (8081)** — принимает файлы, записывает их на диск, хранит метаданные в БД и отдает скачивание по `fileUrl`. Ничего не знает про плагиат.
- **Analysis Service (8082)** — по `fileUrl` скачивает работу, вычисляет хэш и решает, есть ли плагиат. Хранит отчёты в своей БД.

Swagger UI у каждого сервиса: `http://localhost:<порт>/swagger-ui.html`.

### Как устроен алгоритм плагиата
1. Analysis-service скачивает файл по `fileUrl` и считает MD5 всего содержимого.
2. В своей БД ищет более раннюю сдачу с тем же `assignment`, тем же хэшем и другим `studentName`.
3. Если найдено совпадение — отчёт получает `flagged=true`, заполняется `plagiarizedFromWorkId` и текстовая причина. Иначе отчёт остаётся уникальным.
4. При включённом `analysis.word-cloud-enabled=true` строится ссылка на облако слов через QuickChart (текст собирается из файла как UTF-8). URL обрезается до 255 символов, чтобы не бить БД.

### Данные и хранилища
- **file-storage-service**: файлы лежат в `storage.root` (по умолчанию `./data/files`), метаданные в H2 (файл `./data/storage-db`). Метаданные включают `studentName`, `assignment`, `uploadedAt`, `contentType`, размер и путь к файлу.
- **analysis-service**: H2 (файл `./data/analysis-db`) хранит отчёты: `workId`, `assignment`, `studentName`, `uploadedAt`, `contentHash`, флаги плагиата, причина, `wordCloudUrl`.
- Gateway сам не хранит данных, только проксирует и оркестрирует.

## Запуск
Требуется Docker и доступ в интернет для скачивания Gradle и Maven-зависимостей при первой сборке.

```bash
# сборка и запуск всего стека
docker compose up --build

# при желании в фоне
docker compose up -d
```

Проверка доступности:
- Gateway: http://localhost:8080/swagger-ui.html
- Storage: http://localhost:8081/swagger-ui.html
- Analysis: http://localhost:8082/swagger-ui.html

### Запуск без Docker (по очереди)
```bash
./gradlew :file-storage-service:bootRun
./gradlew :analysis-service:bootRun
./gradlew :gateway:bootRun
```

### Важные переменные окружения
```
GATEWAY_STORAGE_BASE_URL=http://file-storage-service:8081
GATEWAY_ANALYSIS_BASE_URL=http://analysis-service:8082
STORAGE_ROOT=./data/files
STORAGE_EXTERNAL_BASE_URL=http://localhost:8081
SPRING_DATASOURCE_URL=jdbc:h2:file:./data/{storage-db|analysis-db};DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
```

## Как пользоваться (ручной сценарий)
1. В Gateway Swagger (`/api/works`, POST) выберите файл и передайте поля `studentName` и `assignment`. Ответ: `{ work, report }` с `work.id` и `report.flagged`.
2. Отправьте тот же файл ещё раз с другим `studentName`, тем же `assignment`. Второй отчёт должен прийти с `flagged=true` и ссылкой на первую работу в `plagiarizedFromWorkId`.
3. Посмотреть все отчёты по работе: в Gateway `GET /api/works/{workId}/reports`.
4. Скачать файл напрямую: Storage `GET /files/{id}`.

CLI-проверка (альтернатива Swagger):
```bash
curl -F "file=@README.md" -F "studentName=Alice" -F "assignment=demo" http://localhost:8080/api/works
curl http://localhost:8080/api/works/<workId>/reports
```

## API по сервисам
### Gateway (8080)
- `POST /api/works` — загрузить файл (multipart: `file`, `studentName`, `assignment`), синхронно получить отчёт.
- `GET /api/works/{workId}/reports` — список отчётов по работе.

### File Storage (8081)
- `POST /works` — сохранить файл и метаданные, вернуть `workId` и `fileUrl`.
- `GET /works/{id}` — метаданные сохранённой работы.
- `GET /files/{id}` — скачать оригинальный файл.

### Analysis (8082)
- `POST /reports/analyze` — запустить анализ (JSON: `workId`, `studentName`, `assignment`, `uploadedAt`, `fileUrl`).
- `GET /reports/{id}` — получить отчёт.
- `GET /reports/works/{workId}` — отчёты по конкретной работе.

## Что находится в репозитории
- Модули `gateway`, `file-storage-service`, `analysis-service` с Spring Boot кодом.
- Gradle wrapper (`gradlew`, `gradlew.bat`, каталог `gradle/`) и конфигурация `build.gradle.kts`, `settings.gradle.kts`.
- `docker-compose.yml` и Dockerfile для каждого сервиса.
- `postman_collection.json` — пример коллекции запросов.
