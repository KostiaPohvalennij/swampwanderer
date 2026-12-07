import argparse
import hashlib
import json
import os
import shutil
import zipfile

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SCRIPTS_DIR = os.path.join(ROOT, "scripts")
CFG = json.load(open(os.path.join(SCRIPTS_DIR, "project_config.json"), encoding="utf-8"))

def sha12(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()[:12]

def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--skip-zip", action="store_true", help="Skip updating modpack ZIP")
    args = parser.parse_args()

    classes_dir = os.path.join(ROOT, "build", "classes")
    res_dir = os.path.join(ROOT, "src", "main", "resources")
    jar_path = os.path.join(ROOT, CFG["mod_jar"])
    tmp_jar = jar_path + ".tmp"

    assert os.path.isdir(classes_dir), "Missing build/classes — run build_refactor.py first"
    assert os.path.isdir(res_dir), "Missing src/main/resources"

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

    jar_bytes = open(jar_path, "rb").read()
    print(f"Packaged {jar_path}: {sha12(jar_bytes)} ({len(jar_bytes)} bytes, {len(entries)} entries)")

    for dst in CFG.get("deploy_targets", []):
        if os.path.isdir(os.path.dirname(dst)):
            shutil.copy2(jar_path, dst)
            b = open(dst, "rb").read()
            print(f"  Synced -> {dst}: {sha12(b)} ({len(b)} bytes)")

    zip_path = CFG.get("modpack_zip")
    zip_entry = CFG.get("modpack_zip_entry")
    if not args.skip_zip and zip_path and os.path.exists(zip_path):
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
            print(f"  Synced ZIP -> {zip_path}: {sha12(zb)} ({len(zb)} bytes)")

if __name__ == "__main__":
    main()
