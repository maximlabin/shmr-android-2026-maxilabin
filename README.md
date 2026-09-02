# SHMR Finance — учёт личных финансов

Android-приложение для учёта доходов, расходов и счетов. Работает офлайн и
синхронизируется с [SHMR Finance API](https://shmr-finance.ru/swagger) в фоне.
Учебный проект Школы мобильной разработки Яндекса (2026).

## Возможности

- Расходы, доходы и счета с фильтрацией по периоду
- Многовалютные счета: у каждого счёта своя валюта, сводный баланс приводится
  к выбранной в настройках валюте по курсам
- Аналитика по категориям с диаграммой и детализацией операций
- Создание и редактирование операций и счетов с кастомной клавиатурой ввода суммы
- Блокировка входа: PIN-код (шифрованное хранилище) и биометрия (Face ID / Touch ID)
- Тёмная тема, локализация (русский / английский)

## Скриншоты

<table>
  <tr>
    <td><img src="docs/screenshots/accounts.png" width="200" alt="Счета"></td>
    <td><img src="docs/screenshots/add-account.png" width="200" alt="Создание счёта"></td>
    <td><img src="docs/screenshots/add-transaction.png" width="200" alt="Новая операция"></td>
    <td><img src="docs/screenshots/settings.png" width="200" alt="Настройки"></td>
  </tr>
  <tr>
    <td align="center">Счета</td>
    <td align="center">Создание счёта</td>
    <td align="center">Новая операция</td>
    <td align="center">Настройки</td>
  </tr>
  <tr>
    <td><img src="docs/screenshots/biometric.png" width="200" alt="Биометрия"></td>
    <td><img src="docs/screenshots/dark-settings.png" width="200" alt="Тёмная тема"></td>
    <td><img src="docs/screenshots/dark-biometric.png" width="200" alt="Биометрия · тёмная"></td>
    <td><img src="docs/screenshots/dark-keyboard.png" width="200" alt="Клавиатура · тёмная"></td>
  </tr>
  <tr>
    <td align="center">Биометрия</td>
    <td align="center">Тёмная тема</td>
    <td align="center">Биометрия · тёмная</td>
    <td align="center">Клавиатура · тёмная</td>
  </tr>
</table>

## Стек

| Слой | Технологии |
|---|---|
| Язык / UI | Kotlin, Jetpack Compose, Material 3 |
| Навигация | Navigation 3 |
| Архитектура | MVVM + однонаправленный поток данных, фиче-модульная структура |
| DI | Hilt (KSP) |
| Сеть | Retrofit 3, OkHttp 5, kotlinx.serialization |
| Хранилище | Room, EncryptedSharedPreferences, WorkManager |
| Асинхронность | Coroutines / Flow |
| Тесты | JUnit, MockK, Turbine, Compose UI Test |

## Архитектура

Offline-first: **Room — единственный источник правды** для UI.

- Экраны наблюдают данные из Room через `Flow` и рендерят `StateFlow<UiState>`
  (`Loading` / `Content` / `Error`).
- Мутации применяются оптимистично к Room и ставятся в очередь отложенных
  операций (`PendingOperation`).
- Фоновый `WorkManager`-воркер отправляет очередь на сервер при появлении сети,
  обрабатывая конфликты и неисправимые («poison») операции.
- Денежные величины хранятся и считаются в `BigDecimal`, а не в числах
  с плавающей точкой.

Каждая фича — самодостаточный вертикальный срез:

```
data (dto → mapper → repository) → domain (model, use case) → presentation (screen + ViewModel + UiState)
```

## Сборка и запуск

Токен API кладётся в `local.properties` (не коммитится):

```properties
API_TOKEN=<ваш токен>
```

```bash
./gradlew assembleDebug         # debug APK
./gradlew test                  # unit-тесты
./gradlew connectedAndroidTest  # инструментальные тесты (нужен девайс/эмулятор)
```

Release-сборка подписывается автоматически через Gradle: реквизиты берутся из
`keystore.properties` или переменных окружения, а при их отсутствии происходит
откат на debug-ключ, так что сборка на чистом клоне всегда устанавливаема.

## Требования

- Android SDK 36, minSdk 26
- JDK 11
