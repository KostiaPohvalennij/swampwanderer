import argparse
import hashlib
import json
import os
import shutil
import zipfile

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SCRIPTS_DIR = os.path.join(ROOT, "scripts")
CFG = json.load(open(os.path.join(SCRIPTS_DIR, "project_config.json"), encoding="utf-8"))


def sha256_hex(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def build_root_jar(jar_path: str) -> bytes:
    classes_dir = os.path.join(ROOT, "build", "classes")
    res_dir = os.path.join(ROOT, "src", "main", "resources")
    tmp_jar = jar_path + ".tmp"

    if not os.path.isdir(classes_dir):
        raise RuntimeError("Missing build/classes — run build_refactor.py first")
    if not os.path.isdir(res_dir):
        raise RuntimeError("Missing src/main/resources")

    entries = {}
    for base_dir in (res_dir, classes_dir):
        for r, _, fs in os.walk(base_dir):
            for fn in fs:
                full = os.path.join(r, fn)
                arc = os.path.relpath(full, base_dir).replace("\\", "/")
                with open(full, "rb") as f:
                    entries[arc] = f.read()

    with zipfile.ZipFile(tmp_jar, "w", compression=zipfile.ZIP_DEFLATED) as zout:
        for arc in sorted(entries):
            zout.writestr(arc, entries[arc])
    shutil.move(tmp_jar, jar_path)

    with open(jar_path, "rb") as f:
        jar_bytes = f.read()
    print(f"Packaged {jar_path}: {sha256_hex(jar_bytes)[:12]} ({len(jar_bytes)} bytes, {len(entries)} entries)")
    return jar_bytes


def deploy_jar(jar_path: str, jar_bytes: bytes, skip_zip: bool):
    expected_sha = sha256_hex(jar_bytes)

    for dst in CFG.get("deploy_targets", []):
        parent = os.path.dirname(dst)
        if not os.path.isdir(parent):
            print(f"  WARN: Deploy target directory missing, skipped: {dst}")
            continue
        shutil.copy2(jar_path, dst)
        with open(dst, "rb") as f:
            b = f.read()
        actual_sha = sha256_hex(b)
        if actual_sha != expected_sha:
            raise RuntimeError(f"SHA-256 mismatch after copying to {dst}: expected {expected_sha}, got {actual_sha}")
        print(f"  Synced -> {dst}: {actual_sha[:12]} ({len(b)} bytes)")

    zip_path = CFG.get("modpack_zip")
    zip_entry = CFG.get("modpack_zip_entry")
    if not skip_zip and zip_path:
        if not os.path.exists(zip_path):
            print(f"  WARN: Modpack ZIP missing, skipped: {zip_path}")
            return
        bak_path = zip_path + ".bak"
        shutil.copy2(zip_path, bak_path)
        print(f"  Backup -> {bak_path}")

        tmp_zip = zip_path + ".tmp"
        replaced = False
        with zipfile.ZipFile(zip_path, "r") as zin, zipfile.ZipFile(tmp_zip, "w", compression=zipfile.ZIP_DEFLATED) as zout:
            for item in zin.infolist():
                if item.filename == zip_entry:
                    zout.writestr(zip_entry, jar_bytes)
                    replaced = True
                else:
                    zout.writestr(item, zin.read(item.filename))
            if not replaced:
                zout.writestr(zip_entry, jar_bytes)
        shutil.move(tmp_zip, zip_path)
        with zipfile.ZipFile(zip_path, "r") as z:
            zb = z.read(zip_entry)
        actual_sha = sha256_hex(zb)
        if actual_sha != expected_sha:
            raise RuntimeError(f"SHA-256 mismatch in {zip_path} ({zip_entry}): expected {expected_sha}, got {actual_sha}")
        print(f"  Synced ZIP -> {zip_path}: {actual_sha[:12]} ({len(zb)} bytes)")


def main():
    parser = argparse.ArgumentParser(description="Package and optionally deploy Swamp Wanderer JAR")
    parser.add_argument("--skip-zip", action="store_true", help="Skip updating modpack ZIP")
    parser.add_argument("--no-deploy", action="store_true", help="Only build the root JAR without deploying")
    parser.add_argument("--deploy-only", action="store_true", help="Deploy existing root JAR without rebuilding it")
    args = parser.parse_args()

    if args.no_deploy and args.deploy_only:
        raise RuntimeError("--no-deploy and --deploy-only cannot be used together")

    jar_path = os.path.join(ROOT, CFG["mod_jar"])

    if args.deploy_only:
        if not os.path.isfile(jar_path):
            raise RuntimeError(f"Missing root JAR for --deploy-only: {jar_path}")
        with open(jar_path, "rb") as f:
            jar_bytes = f.read()
        deploy_jar(jar_path, jar_bytes, args.skip_zip)
        return

    jar_bytes = build_root_jar(jar_path)
    if not args.no_deploy:
        deploy_jar(jar_path, jar_bytes, args.skip_zip)


if __name__ == "__main__":
    main()
