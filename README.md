# Caret IME

在 IntelliJ IDEA 里写 Java 时，输入 `//` 就能接着打中文注释。光标回到代码里，微软拼音自动切回英文。

[**下载 CaretIME-1.1.2.zip**](https://github.com/fan389569/caret-ime/releases/download/v1.1.2/CaretIME-1.1.2.zip) · [版本记录](https://github.com/fan389569/caret-ime/releases) · [English](README.en.md) · [VS Code 版](https://github.com/fan389569/caret-ime-vscode)

适用环境为 **Windows 11、IntelliJ IDEA 2025.2、微软拼音**。插件切换的是当前输入法的中英文模式，无需额外添加英文键盘。

## 光标放在哪里，会切到什么模式？

下表用 `▏` 标出光标位置。中文模式下，光标会用当前主题的注释色，回到英文时恢复原色。

| 编辑器里的内容 | 目标模式 | 判断依据 |
| --- | --- | --- |
| `String ▏name = "张三";` | 英文 | 光标在变量名旁边，同一行的中文不影响它 |
| `// ▏` | 中文 | 正在写注释 |
| `String tip = "▏";` | 中文 | 刚输入一对引号，内容为空 |
| `String tip = "欢迎▏回来";` | 中文 | 字符串里已有中文 |
| `String key = "user▏Id";` | 英文 | 字符串只包含英文字符 |

想在注释里写一段英文？按 `Shift` 手动切换。插件检测到手动切换后，会在当前注释或字符串里暂停接管，离开后再恢复自动判断。

## 安装

1. 下载上方的 **CaretIME-1.1.2.zip**，保留 ZIP 格式。发布页里的 `Source code` 是源码包。
2. 在 IDEA 中按 `Ctrl + Alt + S` 打开设置，进入 **Plugins（插件）**。
3. 点击齿轮图标，选择 **Install Plugin from Disk…（从磁盘安装插件）**，选中下载的 ZIP，重启 IDEA。
4. 选用微软拼音，在 `.java` 文件里输入 `// `，试着打一句中文。再把光标移到变量名中，检查是否恢复英文。

插件处理以下扩展名，具体识别效果取决于 IDEA 的语言支持。

- Java、Kotlin、Groovy — `.java`、`.kt`、`.kts`、`.groovy`
- 配置文件和 SQL — `.yml`、`.yaml`、`.properties`、`.sql`

## 使用时需要注意什么？

**没有自动切换？** 先确认当前文件在上面的列表中，然后单按一次 `Shift`，检查微软拼音是否会切换中英文。其他输入法和自定义切换键尚未验证。macOS 和 Linux 上插件不会启用。

**快捷键有冲突？** 插件会模拟按键。它先发出 `F24`，再按一下 `Shift`，减少 IDEA 将连续切换识别为双击 Shift 搜索的情况。若回读状态显示切换失败，插件可能改用 `Ctrl + Space`。这些键若绑定了其他操作，可能触发对应快捷键。

**切到别的窗口会怎样？** 从 1.1.2 开始，插件发送按键前会检查编辑器焦点和 Windows 前台窗口。编辑器失焦时会取消待执行的重试。这个检查能降低按键误发的风险。

**日志里会出现代码吗？** 1.1.2 移除了光标诊断日志中的当前行文本，保留文件类型、光标位置、语境和目标模式等信息。升级不会清理旧版日志。

## 开发

使用 JDK 21 和 IntelliJ IDEA 2025.2 自带的依赖，在仓库根目录用 Git Bash 执行以下命令。请按本机安装位置修改 `IDEA_HOME`。

```bash
export IDEA_HOME="C:/Program Files/JetBrains/IntelliJ IDEA 2025.2"
bash build.sh
```

编译产物为 `build/CaretIME.jar`。如需生成可从磁盘安装的插件包，继续执行：

```bash
mkdir -p dist/CaretIME/lib
cp build/CaretIME.jar dist/CaretIME/lib/
jar cfM CaretIME-1.1.2.zip -C dist CaretIME
```

[焦点保护测试](test/FocusGuardTest.java)使用模拟接收器检查按键顺序、失焦拦截和延迟重试，不向系统发送按键。

[MIT 许可证](LICENSE)
