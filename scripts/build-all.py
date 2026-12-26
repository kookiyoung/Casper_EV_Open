#!/usr/bin/env python3
"""Casper EV Open 1.230 전체 소스 빌드 및 USB 설치 번들 패키징 파이프라인 (GNU AGPL-3.0).

JDK 17 + Android SDK (aapt2, d8, zipalign, apksigner)만으로 다음 산출물을 소스에서 빌드합니다:
  1. out/wireless-carplay-aa.zip  (HMG-API 서명 완료)
  2. out/casper-ev-open-vehicle.zip    (HMG-API 서명 완료)
  3. out/CasperEVOpen.apk             (Android 4.4.2 / API 19, KitKat v1 JAR 서명 완료)
  4. out/casper.ev.open.zip            (NEMESIS 패키지, POSIX 권한/LF 줄바꿈 보장)
  5. out/Casper-EV-Open-1.230/         (USB 배포 폴더 + out/Casper-EV-Open-1.230.zip + SHA256SUMS.txt)

사용법:
  python scripts/build-all.py
"""

import argparse
import hashlib
import os
import shutil
import stat
import subprocess
import sys
import zipfile
from pathlib import Path

VERSION = "1.230"
ROOT = Path(__file__).resolve().parent.parent
OUT = ROOT / "out"
WORK = OUT / "build-work"
KEYS = ROOT / "keys"

MOD_KEY = KEYS / "casper-ev-open-mod.key"
APP_KS = KEYS / "casper-ev-open-app.p12"
APP_KS_PASS = "casper-ev-open-local-dev"

MOD_SKIP_TOP = {"src", "stubs", "tools", "native", "keys"}
LF_EXTS = {".sh", ".data", ".txt", ".json", ".cfg", ".xml", ".md"}


def _rm_readonly(func, path, _exc):
    os.chmod(path, stat.S_IWRITE)
    func(path)


def rmtree_safe(path: Path) -> None:
    if path.exists():
        shutil.rmtree(path, onerror=_rm_readonly)


def find_sdk_tools() -> dict[str, Path]:
    candidates = []
    for env_key in ("ANDROID_HOME", "ANDROID_SDK_ROOT"):
        v = os.environ.get(env_key)
        if v:
            candidates.append(Path(v))
    candidates.extend([
        Path.home() / "AppData" / "Local" / "Android" / "Sdk",
        Path.home() / ".local" / "share" / "android-sdk",
        Path.home() / "Android" / "Sdk",
    ])
    sdk = next((p for p in candidates if (p / "platforms").is_dir() and (p / "build-tools").is_dir()), None)
    if sdk is None:
        raise SystemExit("[ERROR] Android SDK를 찾지 못했습니다. ANDROID_HOME을 지정하세요.")

    android_jars = sorted((sdk / "platforms").glob("android-*/android.jar"))
    if not android_jars:
        raise SystemExit("[ERROR] android.jar를 찾지 못했습니다.")

    exe = ".exe" if os.name == "nt" else ""
    bat = ".bat" if os.name == "nt" else ""
    bt_dirs = sorted((p for p in (sdk / "build-tools").iterdir() if p.is_dir()), reverse=True)
    for bt in bt_dirs:
        tools = {
            "sdk": sdk,
            "android_jar": android_jars[-1],
            "aapt2": bt / f"aapt2{exe}",
            "d8": bt / f"d8{bat}",
            "zipalign": bt / f"zipalign{exe}",
            "apksigner": bt / f"apksigner{bat}",
        }
        if all(path.is_file() for k, path in tools.items() if k != "sdk"):
            return tools
    raise SystemExit(f"[ERROR] aapt2/d8/zipalign/apksigner가 모두 포함된 build-tools를 찾지 못했습니다: {sdk / 'build-tools'}")


def run_cmd(cmd: list[str], cwd: Path | None = None) -> subprocess.CompletedProcess:
    res = subprocess.run(
        cmd,
        cwd=str(cwd) if cwd else None,
        capture_output=True,
        text=True,
        encoding="utf-8",
        errors="replace",
    )
    if res.returncode != 0:
        raise SystemExit(
            f"[ERROR] 명령 실패 ({res.returncode}): {' '.join(cmd[:8])}\n"
            f"--- STDOUT ---\n{res.stdout}\n--- STDERR ---\n{res.stderr}"
        )
    return res


def normalize_lf(data: bytes) -> bytes:
    return data.replace(b"\r\n", b"\n").replace(b"\r", b"\n")


def write_zip_dir(zf: zipfile.ZipFile, arcdir: str, mode: int = 0o755) -> None:
    if not arcdir.endswith("/"):
        arcdir += "/"
    zi = zipfile.ZipInfo(arcdir, date_time=(2026, 1, 1, 0, 0, 0))
    zi.compress_type = zipfile.ZIP_STORED
    zi.create_system = 3  # Unix
    zi.external_attr = ((0o040000 | mode) << 16) | 0x10
    zf.writestr(zi, b"")


def write_zip_entry(zf: zipfile.ZipFile, arcname: str, data: bytes, mode: int = 0o644) -> None:
    zi = zipfile.ZipInfo(arcname, date_time=(2026, 1, 1, 0, 0, 0))
    zi.compress_type = zipfile.ZIP_DEFLATED
    zi.create_system = 3  # Unix
    zi.external_attr = (0o100000 | mode) << 16
    zf.writestr(zi, data)


def compile_hmgapi_sdk(tools: dict[str, Path]) -> tuple[Path, Path]:
    print("=== [1/6] Compile HMG-API 1.1.0 SDK (engine + hook runtime) ===")
    eng_cls = WORK / "hmgapi-engine"
    rt_cls = WORK / "hmgapi-rt"
    eng_cls.mkdir(parents=True, exist_ok=True)
    rt_cls.mkdir(parents=True, exist_ok=True)

    sdk_java = ROOT / "sdk" / "hmgapi" / "java"
    eng_srcs = sorted(str(p) for p in (sdk_java / "hmgapi" / "engine").glob("*.java"))
    run_cmd([
        "javac", "-encoding", "UTF-8", "--release", "8", "-Xlint:-options", "-nowarn",
        "-d", str(eng_cls),
    ] + eng_srcs)

    rt_srcs = sorted(
        str(p) for p in (sdk_java / "hmgapi").rglob("*.java")
        if p.parent.name in ("engine", "hook")
    )
    run_cmd([
        "javac", "-encoding", "UTF-8", "--release", "8", "-Xlint:-options", "-nowarn",
        "-cp", str(tools["android_jar"]),
        "-d", str(rt_cls),
    ] + rt_srcs)

    print(f"[OK] HMG-API engine ({len(eng_srcs)} files) & runtime ({len(rt_srcs)} files) compiled")
    return eng_cls, rt_cls


def ensure_mod_key(eng_cls: Path, key_path: Path) -> None:
    key_path.parent.mkdir(parents=True, exist_ok=True)
    if not key_path.is_file():
        run_cmd(["java", "-cp", str(eng_cls), "hmgapi.engine.Signing", "keygen", str(key_path)])
        print(f"[OK] Generated local HMG-API mod signing key: {key_path}")


def build_hmgapi_mod(
    mod_dir: Path,
    mod_name: str,
    out_zip: Path,
    tools: dict[str, Path],
    eng_cls: Path,
    rt_cls: Path,
    key_path: Path,
) -> Path:
    sep = os.pathsep
    mwork = WORK / f"mod-{mod_name}"
    stub_cls = mwork / "stubs"
    mod_cls = mwork / "classes"
    pkg_dir = mwork / "pkg"
    for d in (stub_cls, mod_cls, pkg_dir):
        d.mkdir(parents=True, exist_ok=True)

    cp_parts = [str(tools["android_jar"]), str(rt_cls)]
    d8_cp = ["--classpath", str(rt_cls)]

    if (mod_dir / "stubs").is_dir():
        stub_srcs = sorted(str(p) for p in (mod_dir / "stubs").rglob("*.java"))
        if stub_srcs:
            run_cmd([
                "javac", "-encoding", "UTF-8", "--release", "8", "-Xlint:-options", "-nowarn",
                "-cp", str(tools["android_jar"]),
                "-d", str(stub_cls),
            ] + stub_srcs)
            cp_parts.append(str(stub_cls))
            d8_cp.extend(["--classpath", str(stub_cls)])

    mod_srcs = sorted(str(p) for p in (mod_dir / "src").rglob("*.java"))
    run_cmd([
        "javac", "-encoding", "UTF-8", "--release", "8", "-Xlint:-options", "-nowarn",
        "-cp", sep.join(cp_parts),
        "-d", str(mod_cls),
    ] + mod_srcs)

    classes_jar = mwork / "classes.jar"
    class_files = sorted(mod_cls.rglob("*.class"))
    with zipfile.ZipFile(classes_jar, "w", compression=zipfile.ZIP_STORED) as zf:
        for cf in class_files:
            zf.write(cf, cf.relative_to(mod_cls).as_posix())

    hooks_jar = mwork / "hooks.jar"
    run_cmd(
        [str(tools["d8"]), "--release", "--min-api", "19", "--lib", str(tools["android_jar"])]
        + d8_cp
        + ["--output", str(hooks_jar), str(classes_jar)]
    )

    for item in sorted(mod_dir.iterdir()):
        if item.name in MOD_SKIP_TOP:
            continue
        dst = pkg_dir / item.name
        if item.is_dir():
            shutil.copytree(item, dst, copy_function=shutil.copy)
        else:
            shutil.copy(item, dst)
    shutil.copy(hooks_jar, pkg_dir / "hooks.jar")

    ensure_mod_key(eng_cls, key_path)
    run_cmd(["java", "-cp", str(eng_cls), "hmgapi.engine.Signing", "sign", str(pkg_dir), str(key_path)])
    ver = run_cmd(["java", "-cp", str(eng_cls), "hmgapi.engine.Signing", "verify", str(pkg_dir)])

    out_zip.parent.mkdir(parents=True, exist_ok=True)
    with zipfile.ZipFile(out_zip, "w", compression=zipfile.ZIP_DEFLATED) as zf:
        for f in sorted(p for p in pkg_dir.rglob("*") if p.is_file()):
            rel = f.relative_to(pkg_dir).as_posix()
            write_zip_entry(zf, rel, f.read_bytes(), mode=0o644)

    print(f"[OK] Built & verified {out_zip.name}: {len(mod_srcs)} java -> {len(class_files)} classes, {out_zip.stat().st_size:,} bytes ({ver.stdout.strip()})")
    return out_zip


def build_casperevopen_apk(tools: dict[str, Path], out_apk: Path, ks_path: Path) -> Path:
    print("=== [4/6] Build & Sign CasperEVOpen.apk (Android 4.4.2 / API 19) ===")
    app_dir = ROOT / "app"
    awork = WORK / "app"
    cls_dir = awork / "classes"
    dex_dir = awork / "dex"
    for d in (cls_dir, dex_dir):
        d.mkdir(parents=True, exist_ok=True)

    # 1) aapt2 compile (res/ if present) + link (manifest + assets + res)
    base_apk = awork / "base.apk"
    res_dir = app_dir / "res"
    link_cmd = [
        str(tools["aapt2"]), "link",
        "-I", str(tools["android_jar"]),
        "--manifest", str(app_dir / "AndroidManifest.xml"),
        "-A", str(app_dir / "assets"),
        "--min-sdk-version", "19",
        "--target-sdk-version", "19",
        "-o", str(base_apk),
    ]
    if res_dir.is_dir():
        res_zip = awork / "res.zip"
        run_cmd([
            str(tools["aapt2"]), "compile",
            "--dir", str(res_dir),
            "-o", str(res_zip),
        ])
        link_cmd.extend(["-R", str(res_zip)])
    run_cmd(link_cmd)

    # 2) javac (--release 8)
    java_srcs = sorted(str(p) for p in (app_dir / "src").rglob("*.java"))
    run_cmd([
        "javac", "-encoding", "UTF-8", "--release", "8", "-Xlint:-options", "-nowarn",
        "-cp", str(tools["android_jar"]),
        "-d", str(cls_dir),
    ] + java_srcs)

    # 3) d8 (--min-api 19)
    classes_jar = awork / "app-classes.jar"
    class_files = sorted(cls_dir.rglob("*.class"))
    with zipfile.ZipFile(classes_jar, "w", compression=zipfile.ZIP_STORED) as zf:
        for cf in class_files:
            zf.write(cf, cf.relative_to(cls_dir).as_posix())
    run_cmd([
        str(tools["d8"]), "--release", "--min-api", "19",
        "--lib", str(tools["android_jar"]),
        "--output", str(dex_dir),
        str(classes_jar),
    ])

    # 4) base.apk + classes.dex -> zipalign
    unsigned_apk = awork / "unsigned.apk"
    shutil.copy(base_apk, unsigned_apk)
    with zipfile.ZipFile(unsigned_apk, "a", compression=zipfile.ZIP_DEFLATED) as zf:
        zf.write(dex_dir / "classes.dex", "classes.dex")

    aligned_apk = awork / "aligned.apk"
    run_cmd([str(tools["zipalign"]), "-f", "4", str(unsigned_apk), str(aligned_apk)])

    # 5) KitKat-compatible v1 JAR signing
    ks_path.parent.mkdir(parents=True, exist_ok=True)
    if not ks_path.is_file():
        run_cmd([
            "keytool", "-genkeypair",
            "-keystore", str(ks_path),
            "-storetype", "pkcs12",
            "-storepass", APP_KS_PASS,
            "-keypass", APP_KS_PASS,
            "-alias", "casperevopen",
            "-keyalg", "RSA",
            "-keysize", "2048",
            "-validity", "10000",
            "-dname", "CN=Casper EV Open Source Rebuild",
        ])
        print(f"[OK] Generated local APK keystore: {ks_path}")

    out_apk.parent.mkdir(parents=True, exist_ok=True)
    run_cmd([
        str(tools["apksigner"]), "sign",
        "--ks", str(ks_path),
        "--ks-pass", f"pass:{APP_KS_PASS}",
        "--min-sdk-version", "19",
        "--v1-signing-enabled", "true",
        "--v2-signing-enabled", "false",
        "--v3-signing-enabled", "false",
        "--out", str(out_apk),
        str(aligned_apk),
    ])

    run_cmd([str(tools["apksigner"]), "verify", "--min-sdk-version", "19", str(out_apk)])
    badging = run_cmd([str(tools["aapt2"]), "dump", "badging", str(out_apk)])
    first_line = badging.stdout.splitlines()[0] if badging.stdout else ""
    print(f"[OK] Built & verified {out_apk.name}: {len(java_srcs)} java -> {len(class_files)} classes, {out_apk.stat().st_size:,} bytes")
    print(f"     {first_line}")
    return out_apk


def build_nemesis_package(wireless_zip: Path, vehicle_zip: Path, app_apk: Path, out_pkg: Path) -> Path:
    print("=== [5/6] Package out/casper.ev.open.zip (NEMESIS package, LF + POSIX perms) ===")
    pkg_src = ROOT / "pkg" / "casper.ev.open"
    out_pkg.parent.mkdir(parents=True, exist_ok=True)

    with zipfile.ZipFile(out_pkg, "w", compression=zipfile.ZIP_DEFLATED) as zf:
        for dname in ("app/", "bin/", "hmgapi/", "lib/", "lib/modules/", "scripts/", "svc/"):
            write_zip_dir(zf, dname, mode=0o755)

        for f in sorted(p for p in pkg_src.rglob("*") if p.is_file()):
            rel = f.relative_to(pkg_src).as_posix()
            raw = f.read_bytes()
            if f.suffix in LF_EXTS:
                raw = normalize_lf(raw)
            mode = 0o755 if f.suffix == ".sh" else 0o644
            write_zip_entry(zf, rel, raw, mode=mode)

        # Vendor BusyBox
        write_zip_entry(zf, "bin/busybox", (ROOT / "vendor" / "busybox").read_bytes(), mode=0o755)
        write_zip_entry(
            zf,
            "bin/busybox-LICENSE.txt",
            normalize_lf((ROOT / "vendor" / "busybox-LICENSE.txt").read_bytes()),
            mode=0o644,
        )

        # Built mods & APK
        write_zip_entry(zf, "hmgapi/wireless-carplay-aa.zip", wireless_zip.read_bytes(), mode=0o644)
        write_zip_entry(zf, "hmgapi/casper-ev-open-vehicle.zip", vehicle_zip.read_bytes(), mode=0o644)
        write_zip_entry(zf, "app/CasperEVOpen.apk", app_apk.read_bytes(), mode=0o644)
        smarttube_apk = ROOT / "vendor" / "SmartTube.apk"
        if smarttube_apk.is_file():
            write_zip_entry(zf, "app/SmartTube.apk", smarttube_apk.read_bytes(), mode=0o644)

    print(f"[OK] Built {out_pkg.name}: {out_pkg.stat().st_size:,} bytes")
    return out_pkg


def sha256_file(path: Path) -> str:
    h = hashlib.sha256()
    with path.open("rb") as f:
        for chunk in iter(lambda: f.read(65536), b""):
            h.update(chunk)
    return h.hexdigest()


def build_usb_bundle(pkg_zip: Path) -> tuple[Path, Path]:
    bundle_name = f"Casper-EV-Open-{VERSION}"
    print(f"=== [6/6] Assemble USB bundle (out/{bundle_name} + .zip) ===")
    usb_dir = OUT / bundle_name
    rmtree_safe(usb_dir)
    (usb_dir / "packages").mkdir(parents=True, exist_ok=True)

    for f in sorted((ROOT / "usb-installer").iterdir()):
        if f.is_file():
            data = normalize_lf(f.read_bytes()) if f.suffix in LF_EXTS else f.read_bytes()
            (usb_dir / f.name).write_bytes(data)

    shutil.copy(ROOT / "vendor" / "hmgapi.zip", usb_dir / "packages" / "hmgapi.zip")
    shutil.copy(pkg_zip, usb_dir / "packages" / "casper.ev.open.zip")

    lines = []
    for f in sorted(p for p in usb_dir.rglob("*") if p.is_file()):
        rel = f.relative_to(usb_dir).as_posix()
        lines.append(f"{sha256_file(f)}  {rel}")
    (usb_dir / "SHA256SUMS.txt").write_bytes(("\n".join(lines) + "\n").encode("utf-8"))

    usb_zip = OUT / f"Casper-EV-Open-{VERSION}.zip"
    with zipfile.ZipFile(usb_zip, "w", compression=zipfile.ZIP_DEFLATED) as zf:
        for f in sorted(p for p in usb_dir.rglob("*") if p.is_file()):
            rel = f.relative_to(usb_dir).as_posix()
            mode = 0o755 if f.suffix == ".sh" else 0o644
            write_zip_entry(zf, rel, f.read_bytes(), mode=mode)

    print(f"[OK] Built USB bundle: {usb_dir} & {usb_zip.name} ({usb_zip.stat().st_size:,} bytes)")
    return usb_dir, usb_zip


def main() -> None:
    parser = argparse.ArgumentParser(description=f"Casper EV Open {VERSION} 빌드 파이프라인")
    parser.add_argument("--keep-work", action="store_true", help="중간 빌드 작업 폴더(out/build-work)를 유지")
    parser.add_argument("--rebuild-wireless", action="store_true", help="(호환용) wireless-mod 소스에서 재빌드 (기본값)")
    parser.add_argument("--use-vendor-wireless", action="store_true", help="wireless-mod 소스 빌드 대신 vendor/wireless-carplay-aa-1.4.zip 검증본 사용")
    args = parser.parse_args()

    tools = find_sdk_tools()
    rmtree_safe(WORK)
    WORK.mkdir(parents=True, exist_ok=True)

    eng_cls, rt_cls = compile_hmgapi_sdk(tools)

    print("=== [2/6] Prepare & Verify wireless-carplay-aa.zip ===")
    vendor_wl = ROOT / "vendor" / "wireless-carplay-aa-1.4.zip"
    wireless_zip = OUT / "wireless-carplay-aa.zip"
    if args.use_vendor_wireless and not args.rebuild_wireless and vendor_wl.is_file():
        wl_chk = WORK / "wl-verify"
        wl_chk.mkdir(parents=True, exist_ok=True)
        with zipfile.ZipFile(vendor_wl, "r") as zf:
            zf.extractall(wl_chk)
        ver = run_cmd(["java", "-cp", str(eng_cls), "hmgapi.engine.Signing", "verify", str(wl_chk)])
        wireless_zip.parent.mkdir(parents=True, exist_ok=True)
        shutil.copy(vendor_wl, wireless_zip)
        print(f"[OK] Bundled & verified stock 1.4 wireless-carplay-aa.zip: {wireless_zip.stat().st_size:,} bytes ({ver.stdout.strip()})")
    else:
        wireless_zip = build_hmgapi_mod(
            ROOT / "wireless-mod", "wireless", wireless_zip, tools, eng_cls, rt_cls, MOD_KEY
        )

    print("=== [3/6] Build & Sign casper-ev-open-vehicle.zip ===")
    vehicle_zip = build_hmgapi_mod(
        ROOT / "vehicle-mod", "vehicle", OUT / "casper-ev-open-vehicle.zip", tools, eng_cls, rt_cls, MOD_KEY
    )

    app_apk = build_casperevopen_apk(tools, OUT / "CasperEVOpen.apk", APP_KS)
    pkg_zip = build_nemesis_package(wireless_zip, vehicle_zip, app_apk, OUT / "casper.ev.open.zip")
    build_usb_bundle(pkg_zip)

    if not args.keep_work:
        rmtree_safe(WORK)

    print("\n=== BUILD COMPLETE ===")
    for name in ("wireless-carplay-aa.zip", "casper-ev-open-vehicle.zip", "CasperEVOpen.apk", "casper.ev.open.zip", f"Casper-EV-Open-{VERSION}.zip"):
        p = OUT / name
        print(f"  - out/{name:28s} {p.stat().st_size:>10,} bytes")


if __name__ == "__main__":
    main()
