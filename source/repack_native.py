#!/usr/bin/env python3
"""Repack JMComic3 修改版 from the original APK.

Usage:
    python3 repack_native.py /path/to/JMComic3_2.1.12_Original.apk [output.apk]
"""
import os
import sys
import zipfile

ROOT = os.path.dirname(os.path.abspath(__file__))


def main():
    if len(sys.argv) < 2:
        print("usage: python3 repack_native.py <original.apk> [output.apk]")
        return 2
    src = os.path.abspath(sys.argv[1])
    out = os.path.abspath(sys.argv[2]) if len(sys.argv) > 2 else os.path.join(
        ROOT, "JMComic3_2.1.12_Mod-Edition-repacked.apk"
    )
    replace = {
        "classes.dex": os.path.join(ROOT, "classes.dex"),
        "AndroidManifest.xml": os.path.join(ROOT, "manifests", "patched.xml"),
    }
    for path in replace.values():
        if not os.path.isfile(path):
            raise SystemExit("missing: " + path)
    native_dex = os.path.join(ROOT, "native", "dex", "classes.dex")
    if not os.path.isfile(native_dex):
        raise SystemExit("missing: " + native_dex)

    with zipfile.ZipFile(src) as zin, zipfile.ZipFile(out, "w") as zout:
        if "classes2.dex" in zin.namelist():
            raise SystemExit("input APK already contains classes2.dex")
        for info in zin.infolist():
            n = info.filename
            if n.startswith("META-INF/") and (
                n.endswith((".SF", ".RSA", ".DSA", ".EC")) or n == "META-INF/MANIFEST.MF"
            ):
                continue
            if n in replace:
                data = open(replace[n], "rb").read()
            elif n.startswith("assets/public/"):
                p = os.path.join(ROOT, "webstage", n)
                if not os.path.isfile(p):
                    # source maps and removed legacy assets are deliberately omitted
                    continue
                data = open(p, "rb").read()
            else:
                data = zin.read(n)
            zi = zipfile.ZipInfo(n, date_time=info.date_time)
            zi.compress_type = info.compress_type
            zi.external_attr = info.external_attr
            zout.writestr(zi, data)
        zi = zipfile.ZipInfo("classes2.dex", date_time=(1981, 1, 1, 1, 1, 2))
        zi.compress_type = zipfile.ZIP_DEFLATED
        zout.writestr(zi, open(native_dex, "rb").read())
    print("wrote", out)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
