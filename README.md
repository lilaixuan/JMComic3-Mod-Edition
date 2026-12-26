<div align="center">

<img src="docs/icon.png" width="112" alt="JMComic3 修改版" />

# JMComic3 · 修改版

**免广告 · 本地永久 VIP · 简体中文**  
JMComic3 Android 本地修改版。跳过启动等待，底栏可以自己调。

[![Android](https://img.shields.io/badge/Android-6.0%2B-3DDC84?style=flat-square&logo=android&logoColor=white)](https://developer.android.com)
[![No Ads](https://img.shields.io/badge/ads-none-2ea44f?style=flat-square)](#功能)
[![Permanent VIP](https://img.shields.io/badge/VIP-permanent%20(local)-8b5cf6?style=flat-square)](#功能)
[![Chinese](https://img.shields.io/badge/lang-zh--CN-3b82f6?style=flat-square)](#功能)
[![License](https://img.shields.io/badge/license-MIT-8b5cf6?style=flat-square)](LICENSE)

[简介](#简介) · [功能](#功能) · [安装](#安装) · [使用](#使用) · [设置](#设置) · [原版](#原版) · [源码](#源码) · [开源协议](#开源协议) · [免责声明](#免责声明) · [常见问题](#常见问题)

</div>

---

## 简介

JMComic3 的本地修改版。在保留原版阅读功能的前提下，去掉了广告、精简了启动流程，加入本地永久 VIP 状态，并将界面默认语言改为简体中文。

- **免广告**：本地去除 App 内广告
- **永久 VIP（本地修改）**：仅客户端本地生效，不是官方会员
- **简体中文**：界面、底栏和提示文案统一简体
- **启动流程**：跳过选线路 / 开屏广告 / 年龄确认
- **底栏增强**：可隐藏指定项
- **数据互通**：不修改服务端，账号、收藏、阅读记录与原版同步

> 这是个人学习与本地化自用项目，不是 JMComic3 官方客户端。永久 VIP、免广告均为本地修改，不代表官方会员或服务器权益。

## 功能

- **免广告**：首页、详情页、阅读页、影片页等广告位已移除；不再请求广告接口，也不再读取本地缓存的旧广告。
- **永久 VIP（本地修改）**：本地将 VIP 状态改为永久；仅客户端本地生效，不代表官方会员，服务端付费内容 / 账号权益仍以官方为准。
- **简体中文**：默认 zh-CN，接口语言 CN；补齐、修正语言包并清理硬编码繁体文案。
- **启动流程**：跳过选线路、「观看 3 秒广告」和年龄确认；请求失败时自动切换可用线路；关闭服务端热更新。
- **底部栏**：改为原生透明样式，悬空显示；切换带弹性动画，跟随页面深浅主题；设置中可隐藏指定项，隐藏「个人中心」或全部隐藏时保留 `≡` 设置入口；状态改为事件驱动，减少后台轮询。
- **包体与权限**：移除 JS source map、清理无引用旧图、压缩静态图片（GIF 动图保持原样）；移除相机、录音权限，保留存储和音量相关权限。
- **修复**：修复加载动画帧叠加、部分页面 / 底栏偶发回繁体、原底栏闪现。

## 安装

发布页：[GitHub Releases](https://github.com/lilaixuan/JMComic3-Mod-Edition/releases/tag/2.1.12)

- 修改版：[JMComic3_2.1.12_Mod-Edition.apk](https://github.com/lilaixuan/JMComic3-Mod-Edition/releases/download/2.1.12/JMComic3_2.1.12_Mod-Edition.apk)
- 原版：[JMComic3_2.1.12_Original.apk](https://github.com/lilaixuan/JMComic3-Mod-Edition/releases/download/2.1.12/JMComic3_2.1.12_Original.apk)

最低支持 **Android 6.0（API 23）**。

> 本版签名与原版不同。如果手机上装的是官方版或其他签名版本，请先卸载旧版；同签名的修改版通常可以直接覆盖安装。首次从原版切换需要重新登录。若提示「应用未安装」，请卸载旧版后重新安装。

## 使用

1. 打开 App，登录账号（与原版账号互通）
2. 进入 设置 → 底部栏显示项，勾选需要隐藏的底栏项
3. 隐藏「个人中心」或全部隐藏后，底栏右侧会出现 `≡` 设置入口
4. 阅读、收藏、评论、签到、下载等功能保持原版用法

## 设置

**底部栏显示项**：进入 设置 → 底部栏显示项，勾选要隐藏的项目。隐藏「个人中心」或全部隐藏时，右侧会保留 `≡` 设置入口，避免进不去设置。

## 原版

本修改版基于 **JMComic3 2.1.12** 制作（`com.a7m3p9xv.t6qk2z8.app`，versionCode 20113）。

- 原版安装包：[JMComic3_2.1.12_Original.apk](https://github.com/lilaixuan/JMComic3-Mod-Edition/releases/download/2.1.12/JMComic3_2.1.12_Original.apk)
- 原版 SHA-256：`693174a65c74a1d0b717281f0099653ac48068eb507fb3b217378956b019a5bb`
- 原版及其全部内容版权归原权利人所有；本仓库与官方 / 原作者无隶属关系。

## 源码

本仓库提供修改层源码和完整构建源包：

- 修改层源码（原生底栏 Java、构建脚本、说明）：[source/](source)
- 完整构建源包（含修改后的 smali、Web 资源、预构建 dex 和原始 source map 解包源码）：[JMComic3_2.1.12_Mod-Edition-source.zip](https://github.com/lilaixuan/JMComic3-Mod-Edition/releases/download/2.1.12/JMComic3_2.1.12_Mod-Edition-source.zip)
- 构建方法：[source/README.md](source/README.md)
- 源码包中的原版 JMComic3 代码、smali、Web 资源和图标版权归原权利人所有；本仓库不主张对原版内容的权利。完整免责声明见 [DISCLAIMER.md](DISCLAIMER.md)。

## 开源协议

本仓库的 **README、修改说明，以及 `source/` 下由作者编写的原生源码、脚本和构建说明** 采用 [MIT License](LICENSE)；该许可不覆盖原版 JMComic3、修改后的 smali、Web 资源、原版安装包、图标、漫画内容或任何第三方组件。

本修改版包含的主要开源组件：

- **MIT**：React、React DOM、Material UI、Emotion、Redux Toolkit、React Redux、React Router、i18next、react-i18next、Framer Motion、Swiper、Capacitor 等
- **Apache-2.0**：AndroidX、Cordova、HLS.js、AndroidLiquidGlass
- **BSD-3-Clause**：react-transition-group、hoist-non-react-statics、ieee754、charenc、crypt、md5
- **ISC**：@capacitor/synapse
- **双许可**：JSZip（MIT 或 GPL-3.0，本版按 MIT 使用）、node-forge（BSD-3-Clause 或 GPL-2.0，本版按 BSD-3-Clause 使用）
- **构建 / 处理工具（不随 APK 分发）**：Android SDK Build-Tools、OpenJDK、smali/baksmali、Pillow

完整组件、许可证分组和协议正文：

- [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)
- [LICENSES/](LICENSES)

`jsonp` 的 npm 元数据未填写 license 字段，但其 bower.json / README 标注为 MIT，清单中按 MIT 收录。

原版 JMComic3 为闭源项目，版权归原权利人所有，不适用上述开源许可证。

## 致谢

- 底栏的玻璃折射效果基于 [Kyant0/AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass)（Apache-2.0）。
- 界面依赖 React、Material UI、i18next 等众多开源项目，完整名单见上方第三方清单。
- 感谢 JMComic3 原版作者与运营方。

## 免责声明

> **本项目为个人学习与技术交流项目，与 JMComic3 官方及其开发者、运营方无隶属、合作或授权关系。**
>
> 永久 VIP、免广告等均为本地修改，仅客户端本地生效，不代表官方会员或服务器权益；服务端判定的付费内容 / 账号权益以官方为准。
>
> 原版应用、图标、漫画、文字、图片及其他内容版权归原权利人所有；本仓库仅用于个人学习、备份与本地化，不对原版内容主张任何权利。
>
> 本安装包按「现状」提供，不对安全性、稳定性、可用性作任何保证。下载、安装或使用本仓库内容产生的账号、数据、设备或法律风险由使用者自行承担；请遵守当地法律法规，支持正版，不得用于商业用途、二次分发或违法用途。

完整声明见 [DISCLAIMER.md](DISCLAIMER.md)。

## 常见问题

**Q：永久 VIP 是官方会员吗？**  
A：不是。永久 VIP 和免广告都是本地修改，仅在客户端本地生效；服务端会员 / 付费内容仍由官方返回和判定。

**Q：为什么有些漫画正文还是繁体？**  
A：界面、底栏和提示文案已经简体化；漫画正文由服务端按 `lang=CN` 返回，个别没有简体版本的旧内容仍可能显示繁体。

**Q：为什么有两个 APK？**  
A：`JMComic3_2.1.12_Mod-Edition.apk` 是修改版；`JMComic3_2.1.12_Original.apk` 是原版，供对比或备份。

**Q：怎么隐藏底部栏的某个项目？**  
A：设置 → 底部栏显示项，勾选需要隐藏的项目。

**Q：安装提示「应用未安装」？**  
A：请先卸载手机上的旧版本，再安装本包。从官方版切换到修改版时签名不同，必须卸载。

**Q：这个包和官方版数据互通吗？**  
A：服务端数据互通。本版只修改本地界面和前端逻辑，不改变服务端数据。

## 版本信息

- 包名：`com.a7m3p9xv.t6qk2z8.app`
- 版本：2.1.12（versionCode 20113）
- 修改版：`JMComic3_2.1.12_Mod-Edition.apk`
  - SHA-256：`28af84b7d4024bd69279511c5af53024063b2c88c86b193b74102663dc722178`
- 原版：`JMComic3_2.1.12_Original.apk`
  - SHA-256：`693174a65c74a1d0b717281f0099653ac48068eb507fb3b217378956b019a5bb`
- 修改方式：本地静态补丁（资源 + 前端逻辑），不修改服务端
- 用途：个人学习与本地化自用

---

*最后更新：2026-12-26*
