# Caret IME

Type `//` in IntelliJ IDEA and start a comment in Chinese. Move back to a variable name and Microsoft Pinyin switches to English.

[**Download CaretIME-1.1.2.zip**](https://github.com/fan389569/caret-ime/releases/download/v1.1.2/CaretIME-1.1.2.zip) · [Releases](https://github.com/fan389569/caret-ime/releases) · [中文](README.md) · [VS Code version](https://github.com/fan389569/caret-ime-vscode)

Designed for **Windows 11, IntelliJ IDEA 2025.2 and Microsoft Pinyin**. The plugin switches modes within the current IME. You do not need a separate English keyboard layout.

## How it works

The `▏` symbol marks the caret. The plugin uses the theme’s comment color for Chinese and restores the original caret color for English.

| Caret position | Target mode |
| --- | --- |
| `String ▏name = "张三";` | English |
| `// ▏` | Chinese |
| `String tip = "▏";` | Chinese |
| `String tip = "欢迎▏回来";` | Chinese |
| `String key = "user▏Id";` | English |

To write English in a comment, press `Shift`. When the plugin detects a manual switch, it leaves the mode alone until you leave that comment or string.

## Installation

1. Download **CaretIME-1.1.2.zip** above. Keep it zipped. The GitHub source archives are for developers.
2. Press `Ctrl + Alt + S` in IDEA and open **Plugins**. Click the gear icon and choose **Install Plugin from Disk…**.
3. Select the ZIP and restart IDEA. With Microsoft Pinyin active, type `// ` in a Java file and try entering Chinese. Move to a variable name to check that English returns.

Supported extensions are `.java`, `.kt`, `.kts`, `.groovy`, `.yml`, `.yaml`, `.properties` and `.sql`. Recognition depends on IDEA’s language support.

## Compatibility and privacy

- Check that pressing `Shift` toggles Microsoft Pinyin. Other IMEs and custom toggle keys are unverified. The plugin stays inactive outside Windows.
- Caret IME simulates `F24` before `Shift` to reduce accidental double-Shift searches. If the switch fails, it may try `Ctrl + Space`. Other bindings on these keys can conflict.
- Version 1.1.2 checks editor focus and the Windows foreground window before sending keys, and cancels pending retries when the editor loses focus.
- Version 1.1.2 removes source line text from caret diagnostics. File extension, caret offset, context and target mode remain in the logs. Existing logs are unchanged.

## Build

Use JDK 21 and Git Bash at the repository root. Set `IDEA_HOME` to your local IDEA installation.

```bash
export IDEA_HOME="C:/Program Files/JetBrains/IntelliJ IDEA 2025.2"
bash build.sh
mkdir -p dist/CaretIME/lib
cp build/CaretIME.jar dist/CaretIME/lib/
jar cfM CaretIME-1.1.2.zip -C dist CaretIME
```

[FocusGuardTest](test/FocusGuardTest.java) checks key ordering, focus loss and delayed retries without sending keystrokes to Windows.

[MIT License](LICENSE)
