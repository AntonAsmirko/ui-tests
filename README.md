# Русский музей и Wikipedia

На [сайте Русского музея](https://rusmuseum.ru/) мы проверяем афишу, список дворцов, адреса, часы работы, раздел «Архитектура» и наличие медали Ушакова в коллекции «Нумизматика». В Wikipedia на Android открываем статью, очищаем запрос, меняем язык поиска и проверяем, сохранился ли размер текста.

Для запуска нужен JDK 17 или 21. Gradle Wrapper скачает Gradle 9.4.0 и зависимости проекта, в том числе Selenium 4.50.0, TestNG 7.11.0 и Java-клиент Appium 11.1.0. Команды ниже выполняем из корня проекта в PowerShell. В macOS и Linux вместо `.\gradlew.bat` используем `./gradlew`.

## Сайт

Нужны Chrome и доступ в интернет. Драйвер подберёт Selenium Manager.

```powershell
.\gradlew.bat test --tests "tests.web.*"
```

По умолчанию браузер запускается без окна. Чтобы видеть его, добавьте `"-Dheadless=false"`. Адрес сайта меняется через `"-DbaseUrl=https://rusmuseum.ru/"`.

## Wikipedia на Android

1. Установите Node.js 24 LTS и Android Studio с SDK Platform-Tools, Build-Tools и Emulator. Укажите в `JAVA_HOME` каталог JDK, в `ANDROID_HOME` каталог SDK. Добавьте в `PATH` каталог `platform-tools`.
2. В Device Manager запустите отдельный эмулятор Android 11 (API 30, x86_64) с английским интерфейсом и интернетом. Перед каждым сценарием Appium сбрасывает данные Wikipedia. Используйте тестовое устройство.
3. Скачайте [Wikipedia 50626 с сайта Wikimedia](https://releases.wikimedia.org/mobile/android/wikipedia/stable/wikipedia-50626-r-2026-12-16.apk) в корень проекта. Проверьте номер эмулятора и установите приложение.

```powershell
adb devices
adb -s emulator-5554 install -r wikipedia-50626-r-2026-12-16.apk
npm ci
npm start
```

Команда `npm ci` устанавливает Appium 3.9.1 и UiAutomator2 6.9.3 в папку проекта. Оставьте Appium запущенным. Во втором терминале выполните одну из команд.

```powershell
# Только Wikipedia
.\gradlew.bat test --tests "tests.mobile.*"

# Весь проект
.\gradlew.bat test
```

По умолчанию используем `emulator-5554` и `http://127.0.0.1:4723`. Если у эмулятора другой номер, укажите его в команде установки APK и в параметре `-Dudid`. Так мы запускали тесты с другим портом и номером устройства.

```powershell
npm start -- --port 4727
# Во втором терминале
.\gradlew.bat test "-Dudid=emulator-5562" "-DappiumUrl=http://127.0.0.1:4727"
```

## Результат

Проверили на Windows с JDK 21, Chrome 159 и эмулятором Android 11. Все 11 проверок прошли. Для сайта написали 6 сценариев. Адреса Михайловского и Мраморного дворцов проверяем одним тестом с двумя наборами данных в DataProvider. Поэтому в отчёте 7 запусков для сайта и 4 для Wikipedia.

| Класс | Всего | Упало | Пропущено |
| --- | ---: | ---: | ---: |
| MuseumTest | 7 | 0 | 0 |
| WikipediaTest | 4 | 0 | 0 |

После запуска откройте `build/reports/tests/test/index.html`. В нём можно выбрать класс, посмотреть время каждой проверки и причину ошибки. XML лежит в `build/test-results/test/`.
