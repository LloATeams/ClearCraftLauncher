# HMCL 启动指南

## 环境要求
- Java 11 或更高版本（推荐使用 OpenJDK 或 Oracle JDK）
- JavaFX 17 或更高版本（如果未集成在 JDK 中）

## 配置步骤

1. **设置环境变量**
   - 确保 `JAVA_HOME` 指向 Java 11 或更高版本的安装路径。
   - 如果 JavaFX 未集成在 JDK 中，设置 `JAVAFX_HOME` 指向 JavaFX 的安装路径。

2. **使用 VS Code 运行**
   - 打开 VS Code 并加载 HMCL 项目。
   - 确保已安装 Java 扩展（如 `redhat.java`）。
   - 使用 `.vscode/launch.json` 配置文件一键启动 HMCL。

3. **手动运行**
   ```bash
   java --module-path ${JAVAFX_HOME}/lib --add-modules javafx.controls,javafx.fxml,javafx.graphics -jar HMCL.jar
   ```

## 常见问题
- **Java 版本不兼容**：确保使用 Java 11 或更高版本。
- **JavaFX 缺失**：下载并配置 JavaFX，或使用已集成 JavaFX 的 JDK。

## 参考链接
- [HMCL 官方文档](https://docs.hmcl.net/)
- [JavaFX 下载](https://openjfx.io/)