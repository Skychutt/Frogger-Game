# Frogger

---

## 中文

基于 JavaFX 的 Frogger 小游戏（菜单、关于、排行榜、多关卡）。

### 运行前准备

1. 安装 **JDK**（版本与 `pom.xml` 中 `maven-compiler-plugin` 的 `source` / `target` 一致，当前为 **25**）和 **Maven**。
2. 将课程提供的 **`ucd.comp2011.engine.jar`** 放到项目根目录的 **`libs/`** 下。

### 如何运行

在项目根目录（`pom.xml` 所在目录）执行：

```bash
mvn clean javafx:run
```

Windows 也可使用 Maven Wrapper：

```bash
.\mvnw.cmd clean javafx:run
```

可选调试参数：`debug` 或 `--debug`。

### 依赖说明

- **JavaFX**：Maven 依赖 `javafx-controls`（见 `pom.xml`）。
- **引擎**：本地 `libs/ucd.comp2011.engine.jar`。

### 项目结构（简要）

- `src/main/java/si/display/` — 界面与入口（主类 `ApplicationStart`）
- `src/main/java/si/model/` — 游戏逻辑
- `scores.txt` — 本地分数（运行后生成）

---

## English

A JavaFX Frogger-style game with menu, about screen, high scores, and multiple levels.

### Prerequisites

1. **JDK** matching `source` / `target` in `pom.xml` (`maven-compiler-plugin`, currently **25**) and **Maven**.
2. Place the course **`ucd.comp2011.engine.jar`** under **`libs/`** at the project root.

### How to run

From the project root (where `pom.xml` is):

```bash
mvn clean javafx:run
```

On Windows you can use the Maven Wrapper:

```bash
.\mvnw.cmd clean javafx:run
```

Optional debug flags: `debug` or `--debug`.

### Dependencies

- **JavaFX**: `javafx-controls` (see `pom.xml`).
- **Engine**: local `libs/ucd.comp2011.engine.jar`.

### Layout (brief)

- `src/main/java/si/display/` — UI and entry point (`ApplicationStart`)
- `src/main/java/si/model/` — game logic
- `scores.txt` — local scores (created when you run the game)
