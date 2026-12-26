# Third-Party Notices

最后更新：2026-12-26

JMComic3 修改版及其源码包包含下列开源软件。各组件仍受其各自许可证约束；本仓库的 MIT 许可（见 [LICENSE](LICENSE)）仅覆盖本仓库作者编写的文档和修改源码，不覆盖原版 JMComic3、原版反编译内容或下列第三方组件。

- 前端 npm 依赖：72 个包（MIT 62 个，BSD-3-Clause 6 个，ISC 1 个，Apache-2.0 1 个，双许可 2 个）
- 原生组件：AndroidX、Capacitor、Cordova、Cordova 插件、AndroidLiquidGlass
- 构建/处理工具（不随 APK 分发）：Android SDK Build-Tools、OpenJDK、smali/baksmali、Pillow

## 本仓库源码许可

本仓库作者编写的修改层源码（例如 `source/` 下的原生 Java 代码以及源码包中作者原创的修改）以 MIT 许可开源，详见根目录 [LICENSE](LICENSE)。原版 JMComic3、反编译得到的 smali、原版 Web 资源和图标等版权归原权利人，不适用 MIT。

## 前端 npm 依赖

### MIT (62)

@babel/runtime, @capacitor/app, @capacitor/core, @capacitor/filesystem, @capacitor/preferences, @emotion/cache, @emotion/hash, @emotion/is-prop-valid, @emotion/memoize, @emotion/react, @emotion/serialize, @emotion/sheet, @emotion/styled, @emotion/unitless, @emotion/use-insertion-effect-with-fallbacks, @emotion/utils, @mui/icons-material, @mui/material, @mui/styled-engine, @mui/system, @mui/utils, @reduxjs/toolkit, base64-js, buffer, classnames, clsx, crypto-js, framer-motion, html-parse-stringify, i18next, i18next-browser-languagedetector, i18next-http-backend, is-buffer, jsonp, motion-dom, motion-utils, object-assign, path, prop-types, react, react-dom, react-fast-compare, react-ga4, react-helmet, react-i18next, react-intersection-observer, react-is, react-lazy-load-image-component, react-pull-to-refreshify, react-redux, react-router, react-router-dom, react-share, react-side-effect, react-virtuoso, redux, redux-thunk, scheduler, stylis, swiper, use-sync-external-store, void-elements

### BSD-3-Clause (6)

charenc, crypt, hoist-non-react-statics, ieee754, md5, react-transition-group

### ISC (1)

@capacitor/synapse

### Apache-2.0 (1)

hls.js

### 双许可组件

- jszip — `MIT OR GPL-3.0-or-later`；本版按 MIT 使用。
- node-forge — `BSD-3-Clause OR GPL-2.0`；本版按 BSD-3-Clause 使用。

### 许可证字段补充

- `jsonp` — npm 元数据未填写 `license` 字段；其 `bower.json` 与 README 标注为 MIT，本清单按 MIT 收录。

## Android / 原生组件

- **AndroidX (Apache-2.0)**：activity、appcompat、coordinatorlayout、core、emoji2、fragment、lifecycle、profileinstaller、savedstate、startup、versionedparcelable。  
  <https://developer.android.com/jetpack/androidx>
- **Capacitor (MIT)**：`com.getcapacitor` 原生运行时；`@capacitor/app`、`@capacitor/core`、`@capacitor/filesystem`、`@capacitor/preferences`（MIT）及 `@capacitor/synapse`（ISC）已在 npm 清单中列出。  
  <https://capacitorjs.com/>
- **Cordova (Apache-2.0)**：`org.apache.cordova` 引擎。  
  <https://cordova.apache.org/>
- **cordova-plugin-volume-control (MIT)**：版本 0.1.8，作者 jlorente。  
  <https://github.com/jlorente/cordova-plugin-volume-control>
- **AndroidLiquidGlass (Apache-2.0)**：底栏玻璃折射效果使用的 AGSL Shader 思路/代码。  
  <https://github.com/Kyant0/AndroidLiquidGlass>
- **HLS.js (Apache-2.0)**：已在前端依赖清单中列出。

## 构建 / 处理工具

以下工具仅用于构建或处理 APK，不随 APK 分发：

- **Android SDK Build-Tools**（aapt2、d8、zipalign、apksigner）— Apache-2.0  
  <https://developer.android.com/tools>
- **OpenJDK**（javac）— GPL-2.0-only WITH Classpath-exception-2.0  
  <https://openjdk.org/>
- **smali / baksmali** — BSD-3-Clause，Copyright (c) 2010 Ben Gruver (JesusFreke)  
  <https://github.com/baksmali/smali>
- **Pillow** — HPND  
  <https://python-pillow.org/>

## 许可证正文

各许可证全文位于仓库的 `LICENSES/` 目录：

- [LICENSES/MIT.txt](LICENSES/MIT.txt)
- [LICENSES/Apache-2.0.txt](LICENSES/Apache-2.0.txt)
- [LICENSES/BSD-3-Clause.txt](LICENSES/BSD-3-Clause.txt)
- [LICENSES/ISC.txt](LICENSES/ISC.txt)
- [LICENSES/HPND.txt](LICENSES/HPND.txt)
- [LICENSES/GPL-2.0-only.txt](LICENSES/GPL-2.0-only.txt)
- [LICENSES/Classpath-exception-2.0.txt](LICENSES/Classpath-exception-2.0.txt)

## 原版

**JMComic3 原版应用及其资源为闭源/专有内容，版权归原权利人所有，不适用上述任何开源许可证。** 本仓库保留的原版安装包仅用于学习、对比与备份。

## 备注

- npm 依赖清单来自实际 source map 与源码 import；许可证信息取自 npm registry 元数据（以及上述补充说明），实际打包版本可能与最新版本不同。
- 安卓系统、设备厂商组件及运行时环境不在本清单范围内。
