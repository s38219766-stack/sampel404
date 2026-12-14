# 404 SP DAW - Android App

Android DAW приложение с нативным аудио движком.

## Как собрать APK

### Вариант 1: Через GitHub Actions (автоматически)
1. Закинь репозиторий на GitHub
2. GitHub сам соберёт APK при каждом коммите
3. Скачай APK из **Artifacts** (снизу страницы коммита)

### Вариант 2: Локально
```bash
./gradlew assembleDebug
```

## Структура

```
404-android/
├── app/src/main/
│   ├── java/com/roland/daw/     # Kotlin: MainActivity, AudioService
│   └── res/                      # Layouts, drawables, values
├── .github/workflows/            # Автоматическая сборка
└── build.sh                      # Локальный скрипт
```

## Файлы для GitHub

Скопируй всё содержимое в свой репозиторий.

## Требования

- Android 8.0+ (API 26+)
- ARM64 устройство

## Готовый APK

После сборки: `app/build/outputs/apk/debug/app-debug.apk`
