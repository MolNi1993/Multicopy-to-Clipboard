<p align="center">
  <img src="docs/icon.png" width="112" alt="Clipboard 应用图标">
</p>

<h1 align="center">Multicopy to Clipboard</h1>

<p align="center">
  <b>一键将最多 40 段文本复制到 Android 剪贴板</b><br>
  字段 · 空格模式 · 分号模式 · 模板 · 后台运行 · 完全离线
</p>

<p align="center">
  <a href="LICENSE"><img alt="许可证：Apache-2.0" src="https://img.shields.io/badge/License-Apache--2.0-blue"></a>
  <img alt="Android 8.0+" src="https://img.shields.io/badge/Android-8.0%2B-3DDC84">
  <a href="../../releases/latest"><img alt="版本 1.0" src="https://img.shields.io/badge/Version-1.0-success"></a>
  <img alt="无需联网权限" src="https://img.shields.io/badge/Internet-not%20required-lightgrey">
</p>

<p align="center">
  <a href="README.md">English</a> ·
  <a href="README.fr.md">Français</a> ·
  <a href="README.de.md">Deutsch</a> ·
  <a href="README.ru.md">Русский</a> ·
  <b>中文</b> ·
  <a href="README.hi.md">हिन्दी</a>
</p>

---

**Clipboard** 是一款 Android 应用，适合需要反复粘贴同类信息的人——地址、订单数据、常用回复等。
您最多可填写 40 个文本字段，只需点按一次 **复制**，应用就会**自动地逐个**将字段写入剪贴板，
两次复制之间有短暂的间隔。之后，每个条目都会出现在您键盘（例如 Samsung Keyboard 或 Gboard）
的剪贴板历史记录中，可以粘贴到任何需要的地方。

**下载：** APK 位于[发布页面](../../releases/latest)。需要 Android 8.0 或更高版本。

<p>
<img src="docs/screenshots/zh/1-language-selection.png" width="200" alt="首次启动时选择语言">
<img src="docs/screenshots/zh/2-fields.png" width="200" alt="由模板填写的字段">
<img src="docs/screenshots/zh/3-copying.png" width="200" alt="正在复制">
</p>
<p>
<img src="docs/screenshots/zh/4-semicolon-mode.png" width="200" alt="分号模式">
<img src="docs/screenshots/zh/5-template-editor.png" width="200" alt="编辑模板">
<img src="docs/screenshots/zh/6-settings.png" width="200" alt="设置">
</p>

## 功能

- **三种输入方式**
  - **字段**——1 到 40 个独立的文本字段。
  - **空格**——一个文本字段；每个空格开始一个新条目，因此每个词单独复制。
  - **分号**——一个文本字段；每个 `;` 开始一个新条目，因此条目中可以包含空格。
    全角 `；` 和阿拉伯文 `؛` 同样有效。
- **模板：** 创建、修改和删除命名的字段组。每个字段都有可选的标签和可选的默认文本。
  当前字段可以一步另存为模板。
- **自动复制：** 只需点按一次 **复制**——两次复制之间无需再点按。
- **后台运行：** 切换到其他应用时，复制会继续进行。通知会显示进度，并提供 **取消** 按钮。
- **设置：** 两次复制之间的间隔（0.1 秒到 30 秒，默认 0.5 秒）以及 **倒序**
  （先复制最后一个条目，这样第一个条目会排在剪贴板历史记录的最上方）。
- **11 种语言：** 英语、德语、普通话（中文）、印地语、西班牙语、法语、阿拉伯语（从右到左）、
  孟加拉语、葡萄牙语、俄语和乌尔都语。首次启动时应用以英语打开并询问您的语言；之后可在设置中更改。
- 用于清除所有输入的 **重置** 按钮和 **退出** 按钮。
- **调试日志**，格式为 `.txt` 文件，可在应用中查看、分享、保存或删除（详见下文）。
- 当 Android 在后台关闭应用时，您的输入会被保留。

## 使用方法

1. 在顶部选择一种模式：**字段**、**空格** 或 **分号**。
2. 输入文本。在 **字段** 模式下，点按一个模板即可填写字段，用 **添加字段** 增加字段，
   用 **另存为模板** 保存当前字段。
3. 点按 **复制**。按钮上会显示将要复制的条目数。
4. 切换到需要粘贴的应用，打开键盘的剪贴板历史记录。条目会一个接一个地出现在那里。

在 **空格** 和 **分号** 模式下，应用会在复制前显示识别到的条目。如果超过 40 个，
只复制前 40 个，应用会提示您。

## 须知

- 每个条目是否出现在剪贴板 **历史记录** 中取决于您的键盘。如果缺少条目，
  请在 **设置 → 复制过程** 中选择更长的间隔。
- Android 本身只保留一个当前剪贴板条目。一次复制完成后，它就是最后复制的条目。
- 从 Android 13 起，应用会请求一次显示通知的权限。没有该权限也能复制，只是不显示进度通知。

## 隐私

- 无联网权限、无统计分析、无广告、无账户。
- 输入的文本、模板和调试日志都保存在应用的私有存储中。应用数据的备份和设备间转移已关闭。
- 调试日志绝不会包含您输入的文本——只记录数量和长度。

## 调试日志

日志有助于查找错误。安装后的前 24 小时内会自动记录，之后仅在每次启动应用后的第一分钟内记录。
在 **设置 → 调试日志** 中，您可以

- 设置每次启动后的记录分钟数，或始终记录日志，
- 通过 **立即启用** 马上开启记录（直到关闭应用），
- 打开日志并分享、保存为文件或删除。

## 权限

| 权限 | 用途 |
|---|---|
| `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE` | 在其他应用位于屏幕上时继续复制 |
| `POST_NOTIFICATIONS` | 在通知中显示进度和取消按钮（可选） |
| `WAKE_LOCK` | 复制过程中屏幕关闭时，仍能准确保持间隔 |

## 校验下载

发布页面上的 `SHA256SUMS.txt` 文件包含 APK 的 SHA-256 校验和。APK 使用以下证书签名（SHA-256 指纹）：

```
AC:7D:30:38:72:26:62:C4:B0:EC:64:89:E7:D3:20:71:71:47:BD:5B:5A:04:32:88:B0:22:56:1A:45:96:20:28
```

## 从源代码构建

1. 在 Android Studio 中打开该文件夹（**File → Open**）。Gradle 会自动同步
   （wrapper 8.14.3、Android Gradle Plugin 8.13.2、Kotlin 2.2.21、JDK 17 或更高版本）。
2. 选择构建变体 `githubDebug` 并按 **Run ▶**，或在终端中运行：
   ```
   ./gradlew assembleGithubDebug
   ```
3. 测试（单元测试以及使用 Robolectric 的界面测试）：
   ```
   ./gradlew testGithubDebugUnitTest
   ```
4. 如需签名的发布版本，请创建文件 `signing/github.properties`（该文件夹被 Git 忽略），
   写入 `storeFile`、`storePassword`、`keyAlias` 和 `keyPassword`，然后运行
   `./gradlew assembleGithubRelease`。没有该文件时，发布版 APK 不会签名。

技术细节：Kotlin、Jetpack Compose、Material 3，复制由前台服务完成；
`minSdk 26`、`targetSdk 36`。除 AndroidX 外不使用任何库。

### 项目结构

```
app/src/main/java/app/multiclipboard/
  MainActivity.kt, MainViewModel.kt, App.kt
  core/   Splitter（输入格式）、DebugLog + LogPolicy、Languages
  copy/   CopyService（前台服务）、CopyController
  data/   设置、模板和草稿（JSON）
  ui/     Compose 界面
app/src/main/res/values-*/strings.xml   翻译
app/src/test/                           测试
```

## 许可证

Apache License 2.0——参见 [LICENSE](LICENSE)。

---

*本页的翻译借助 AI 完成。*
