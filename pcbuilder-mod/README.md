# PC Builder — мод для Minecraft 1.21.11 (NeoForge)

## Что внутри
- Детали: процессор, видеокарта, оперативка, материнская плата, блок питания, корпус.
- Сборочный стол (крафтится из железа и верстака): в окне кладёшь все 6 деталей и жмёшь «Собрать ПК».
- Собранный ПК — предмет, полученный из деталей.

## Сборка на Mac (Terminal)
1. Установи Java 21:
   brew install openjdk@21
2. Скопируй из шаблона NeoForge MDK для 1.21.11 папки `gradle/`, файлы `gradlew` и `gradlew.bat`
   (шаблон: https://github.com/NeoForged/MDK, ветка для 1.21.11) в папку мода.
   Сверь версию плагина `net.neoforged.moddev` в build.gradle с той, что в шаблоне.
3. В папке мода:
   chmod +x gradlew
   ./gradlew build
4. Готовый jar: build/libs/pcbuilder-1.0.0.jar — клади его в папку mods/ клиента и сервера.
5. Проверить в игре без установки: ./gradlew runClient
