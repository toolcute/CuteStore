# Внешний каталог CuteStore

Этот файл — пример JSON-каталога, который CuteStore умеет загружать с внешнего адреса.
Его можно разместить на своём сервере или прямо в GitHub и указать ссылку в
«Настройки → Источники каталога».

Если сервер временно недоступен, приложение использует последнюю сохранённую копию,
а затем встроенный резервный список. Поэтому каталог остаётся рабочим даже без сети.

## Формат

```json
{
  "version": 1,
  "updatedAt": "2026-12-06",
  "developers": [
    { "name": "CuteTool", "url": "https://github.com/toolcute" }
  ],
  "apps": [
    {
      "packageName": "com.example.app",
      "name": "Название",
      "developer": "Разработчик",
      "source": "CuteTool",
      "summary": "Короткое описание",
      "description": "Полное описание",
      "iconUrl": "https://example.com/icon.png",
      "screenshots": ["https://example.com/1.png"],
      "versionName": "1.0.0",
      "versionCode": 1,
      "downloadUrl": "https://example.com/app.apk",
      "externalUrl": "https://example.com/app",
      "repoUrl": "https://github.com/example/app",
      "categories": ["Инструменты"],
      "sizeBytes": 1234567,
      "rating": 4.8,
      "license": "MIT",
      "isOpenSource": true
    }
  ]
}
```

Обязательны только `packageName` и `name`. Остальные поля можно не указывать.
