# JMComic3 修改版 源码说明

本目录是 JMComic3 2.1.12 修改版的修改层源码和构建脚本。完整的修改后源码包见 Release 中的 `JMComic3_2.1.12_Mod-Edition-source.zip`。

## 目录

- `native/src/com/jm/nativeglass/`：原生底栏代码（玻璃效果、胶囊动画、设置入口、事件驱动）
- `repack_native.py`：从原版 APK 重新打包的脚本
- `axml.py`：处理二进制 AndroidManifest、移除权限的脚本
- `manifests/patched.xml`：已移除 CAMERA / RECORD_AUDIO 的清单

完整源包还包含：

- `smali_full/`：修改后的 smali 源码
- `classes.dex`：由 `smali_full` 汇编的主 dex
- `webstage/assets/public/`：修改后的前端构建资源
- `srcmap/`：由原始 source map 还原的 Web 源码（修改前参考）
- `native/dex/classes.dex`：编译后的原生 classes2.dex
- `manifests/orig.xml`、`manifests/axml.py` 等

## 构建

要求：JDK 8+、Android SDK build-tools（`javac`、`d8`、`zipalign`、`apksigner`）、Python 3、原版 APK。

1. 从 Release 下载原版 `JMComic3_2.1.12_Original.apk`，作为重打包输入。
2. 编译原生层：

   ```bash
   export ANDROID_JAR=/opt/android-sdk/platforms/android-36/android.jar
   mkdir -p native/classes native/dex
   javac -source 8 -target 8 -Xlint:-options -classpath "$ANDROID_JAR" \
     -d native/classes $(find native/src -name '*.java')
   jar cf native/classes.jar -C native/classes .
   /opt/android-sdk/build-tools/36.0.0/d8 --lib "$ANDROID_JAR" --min-api 23 \
     --release --output native/dex native/classes.jar
   ```

3. 重打包：

   ```bash
   python3 repack_native.py /path/to/JMComic3_2.1.12_Original.apk
   ```

   输出 `JMComic3_2.1.12_Mod-Edition-repacked.apk`。

4. 签名（私钥不随源码发布）：

   ```bash
   zipalign -f 4 JMComic3_2.1.12_Mod-Edition-repacked.apk aligned.apk
   apksigner sign --ks your.keystore --v4-signing-enabled false --out JMComic3_2.1.12_Mod-Edition.apk aligned.apk
   ```

5. 如果修改 smali，需要 baksmali / smali 重新生成 `classes.dex`：

   ```bash
   java -jar smali.jar a smali_full -o classes.dex
   ```

6. 签名校验：发布版 `MainActivity.smali` 中签名自检哈希对应本仓库发布证书（`a263a0019d491dc033e51e956b3331002e379712208c12e0d36085fba0288fdb`）；使用不同的签名 key 时，需要同步修改该哈希或关闭自检，否则启动会被拦截。位置：`smali_full/com/a7m3p9xv/t6qk2z8/app/MainActivity.smali`（`const-string` 的 `a263...` 字符串）。
7. Web 说明：`webstage/assets/public` 是构建产物；本次 Web 修改直接应用在构建产物上；`srcmap/` 是原始 source map 还原的源码，仅作参考。
8. `repack_native.py` 会跳过 `assets/public` 下不存在的条目（已删除的 source map / 旧图片）。

## 修改内容

- 原生底栏：AndroidLiquidGlass AGSL Shader 实时玻璃效果、胶囊 / 弹簧动画、设置隐藏 tab、事件驱动状态。
- smali：MainActivity 注入 `GlassEntry`；签名校验替换。
- Web：移除 source map / 旧图、压缩静态图（GIF 原样）、简体化文案、启动脚本、`index.html` 首帧隐藏原底栏。
- 权限：移除 CAMERA、RECORD_AUDIO。
- 修复：加载动画帧叠加、界面 / 底栏偶发繁体、原底栏闪现。

## 许可

- 本仓库作者编写的 `source/` 代码、脚本与构建说明：MIT（见根目录 [LICENSE](../LICENSE)）。
- 原版 JMComic3、修改后 smali、Web 资源、图标与内容：版权归原权利人所有，不适用 MIT；仅供个人学习、对比与本地化研究。
- 第三方组件及构建工具：见 [THIRD_PARTY_NOTICES.md](../THIRD_PARTY_NOTICES.md) 与 [LICENSES/](../LICENSES)。
- 完整免责声明：[DISCLAIMER.md](../DISCLAIMER.md)。
