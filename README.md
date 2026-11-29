# Random All by 4life

[![Minecraft Java 1.21.1](https://img.shields.io/badge/Minecraft%20Java-1.21.1-4B8037)](https://www.minecraft.net/)
[![Fabric](https://img.shields.io/badge/Mod%20loader-Fabric-DBD0B4)](https://fabricmc.net/)
[![Java 21](https://img.shields.io/badge/Java-21-E87438)](https://adoptium.net/temurin/releases/?version=21)
[![License CC0-1.0](https://img.shields.io/badge/License-CC0--1.0-5675B4)](LICENSE)
[![GitHub Release](https://img.shields.io/github/v/release/4lifeeee/random-all?label=GitHub%20Release)](https://github.com/4lifeeee/random-all/releases/latest)

Break a purple mystery block and watch blocks and items race past the pink pointers. The roulette slows to a stop, then the winning reward flies into the world in a soft pink firework burst. It might be a familiar block or something from another mod you installed.

[Download the latest release](https://github.com/4lifeeee/random-all/releases/latest) · [Changelog](CHANGELOG.md) · [Русский](#русский)

## How it works

1. Find **Random All** in the **Functional Blocks** creative tab and place it. It has no crafting recipe.
2. Break it in Survival to start the roulette above your hotbar. The spin lasts 48 game ticks, about 2.4 seconds at normal tick speed.
3. The server drops one copy of the reward in the highlighted slot. The reward spins in the air, then lands. Nearby players see pink sparks and hear a quiet pop. The effect deals no damage.

The server first chooses a category with a **98% chance for a placeable block** and a **2% chance for another item**. Each eligible entry has equal odds within its category, including entries from installed mods. The generator, air, disabled entries, and known technical entries are excluded. Creative-mode breaks yield no reward.

The interface supports English and Russian, with English as the fallback. Reward names use the original Minecraft or mod translations.

## Requirements and installation

- **Minecraft Java Edition 1.21.1**
- **Fabric Loader 0.20.1** or a newer compatible release
- [**Fabric API 0.116.18+1.21.1**](https://www.curseforge.com/minecraft/mc-mods/fabric-api) or a newer compatible Fabric API build for Minecraft 1.21.1
- **Java 21**

1. In the Modrinth App, create or open a **Minecraft 1.21.1** instance using **Fabric**.
2. Install Fabric API for that instance.
3. Download `random-all-1.3.2.jar` from [GitHub Releases](https://github.com/4lifeeee/random-all/releases/tag/v1.3.2) and add it to the instance's `mods` folder. If you are updating, remove the previous Random All JAR first.
4. Launch the instance.

Random All runs in single-player and in worlds shared through **Open to LAN**. The host and joining players need the same Random All release, Fabric API, and compatible versions of any other content mods installed in the world.

## Build from source

Install a Java 21 JDK and clone the repository. The included Gradle Wrapper supplies the Gradle version.

```sh
git clone https://github.com/4lifeeee/random-all.git
cd random-all
./gradlew clean build
```

On Windows, use `gradlew.bat clean build`. The installable JAR is `build/libs/random-all-1.3.2.jar`. The build runs an automated 100,000-draw distribution check and verifies that the roulette includes both reward categories and preserves the winning slot.

## Credits and license

Random All by 4life is credited to **4life** and distributed under [CC0-1.0](LICENSE). OpenAI Codex assisted with implementation, testing, and documentation. The block texture was created with OpenAI image generation for this project.

## Русский

**Random All by 4life** добавляет одноразовый блок **Случайная награда**. Его можно взять во вкладке **Функциональные блоки** творческого инвентаря. При разрушении в выживании над панелью быстрого доступа запускается рулетка. Через 48 тиков, примерно 2,4 секунды, она останавливается, и награда из центральной ячейки вылетает в мир. Игроки поблизости видят розовые искры и слышат тихий хлопок. Фейерверк не наносит урона.

Шанс получить размещаемый блок — **98%**, другой предмет — **2%**. Внутри каждой категории шансы равны, в том числе для наград из установленных модов. Сам генератор, воздух, технические и отключённые предметы исключены. В творческом режиме награды нет.

Для установки нужна сборка **Minecraft Java 1.21.1** с **Fabric Loader 0.20.1** или более новой совместимой версией, **Fabric API 0.116.18+1.21.1** и **Java 21**. Скачайте [JAR релиза](https://github.com/4lifeeee/random-all/releases/tag/v1.3.2) и добавьте его в папку `mods` нужной сборки Modrinth App. Мод работает в одиночной игре и по LAN. У хоста и гостей должны совпадать версия мода и набор модов с игровым содержимым.

Название блока, подсказка и сообщения следуют языку Minecraft. Текст мода доступен на русском и английском, а названия наград берутся из переводов игры и установленных модов.

Сборка из исходников на Java 21 запускается командой `./gradlew clean build` или `gradlew.bat clean build` на Windows. Готовый JAR находится в `build/libs/`. Автор — **4life**, лицензия — [CC0-1.0](LICENSE). При разработке, тестировании и подготовке документации использовался OpenAI Codex, при создании текстуры — генерация изображений OpenAI.
