# CuteStore

[![GitHub Release](https://img.shields.io/github/v/release/toolcute/CuteStore?style=flat-square&color=E58FA5)](https://github.com/toolcute/CuteStore/releases/latest)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg?style=flat-square)](LICENSE)
[![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=flat-square&logo=android&logoColor=white)](https://developer.android.com)

**CuteStore** — уютный магазин приложений для Android. В одном месте собраны
программы из **RuStore**, **F-Droid** и собственные приложения **CuteTool**.
Красивый интерфейс, понятные карточки, быстрый поиск и никакой лишней суеты.

<p align="center">
  <img src="icon.png" width="112" alt="CuteStore">
</p>

---

## Что внутри

- **Один каталог — три источника.** Ищите приложения сразу везде или переключайтесь
  между RuStore, F-Droid и CuteTool одним касанием.
- **Понятные карточки.** У каждого приложения видно название, разработчика и источник.
- **Настоящие страницы приложений.** Скриншоты, описание, версия, размер, характеристики
  и кнопка скачивания с прогрессом прямо внутри.
- **Раздел «Моё».** Установленные приложения, обновления, настройки и отдельный блок
  **by CuteTool**.
- **Приложения CuteTool.** Swemory, Местячковое и VistaK — с загрузкой прямо из GitHub
  Releases и разработчиком CuteTool.
- **Живой дизайн.** Material Design 3 Expressive, мягкие формы, аккуратные анимации,
  светлая и тёмная темы, динамические цвета Android.
- **Плавающая нижняя панель.** Выбранный раздел превращается в большую уютную таблетку.
- **Без рекламы и лишних аккаунтов.** Никаких трекеров, навязчивых баннеров и
  обязательной регистрации.

---

## Откуда берутся приложения

| Источник | Что это |
|---|---|
| **RuStore** | Официальный российский магазин приложений. CuteStore показывает его каталог в чистом и удобном интерфейсе. |
| **F-Droid** | Каталог свободных приложений с открытым исходным кодом. |
| **CuteTool** | Наши собственные приложения. APK-файлы скачиваются напрямую из GitHub Releases. |

В настройках можно включить или отключить любой источник, а также подключить
собственный JSON-каталог для своих приложений.

---

## Почему CuteStore безопасен

- Приложения скачиваются **напрямую из выбранного источника** — RuStore, F-Droid
  или официального GitHub-репозитория CuteTool.
- CuteStore **не подменяет APK** и не встраивает в них рекламу или сторонние модули.
- Перед установкой Android сам показывает стандартный экран подтверждения — вы всегда
  видите, что и откуда устанавливается.
- В приложении нет аналитики, трекеров и скрытой отправки ваших данных.
- Для работы с RuStore используются защищённые соединения и официальные сертификаты.
- Исходный код CuteStore открыт: его можно проверить, собрать самостоятельно или
  предложить улучшение.

> CuteStore — независимый клиент каталога. Он не является официальным приложением
> RuStore, F-Droid или CuteTool.

---

## Установка

1. Откройте [последний релиз](https://github.com/toolcute/CuteStore/releases/latest).
2. Скачайте APK-файл.
3. Разрешите установку из этого источника, если Android попросит.
4. Установите CuteStore и выбирайте приложения с удовольствием.

Требуется Android 8.0 или новее.

---

## Сборка

Нужны JDK 17+ и Android SDK (API 35).

```bash
git clone https://github.com/toolcute/CuteStore.git
cd CuteStore
./gradlew assembleDebug
```

Готовый APK появится в `app/build/outputs/apk/debug/app-debug.apk`.

---

## Обратная связь

- **GitHub Issues:** [сообщить о проблеме или предложить идею](https://github.com/toolcute/CuteStore/issues)
- **CuteTool на GitHub:** [github.com/toolcute](https://github.com/toolcute)
- **Напоминание о будущем Android:** [keepandroidopen.org/ru](https://keepandroidopen.org/ru/)

---

## Лицензия

Проект распространяется под лицензией [MIT](LICENSE).

<p align="center">Сделано с заботой <b>by CuteTool</b></p>
