import argparse
import os
import subprocess
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SCRIPTS = os.path.join(ROOT, "scripts")


def run_step(script_name: str, extra_args=None):
    cmd = [sys.executable, os.path.join(SCRIPTS, script_name)]
    if extra_args:
        cmd.extend(extra_args)
    print(f"\n=== Running {script_name} {' '.join(extra_args or [])} ===".strip())
    res = subprocess.run(cmd, cwd=ROOT)
    if res.returncode != 0:
        sys.exit(res.returncode)


def main():
    parser = argparse.ArgumentParser(description="Build, verify, package, and deploy Swamp Wanderer")
    parser.add_argument("--regen-textures", action="store_true", help="Regenerate 128x128 textures & remap UVs")
    parser.add_argument("--regen-anims", action="store_true", help="Regenerate twin fangs Epic Fight animations")
    parser.add_argument("--skip-zip", action="store_true", help="Skip updating vst_modpack (3).zip")
    args = parser.parse_args()

    if args.regen_textures:
        run_step("upgrade_textures_128.py")
    if args.regen_anims:
        run_step("generate_twin_fangs_anims.py")

    run_step("build_refactor.py")
    run_step("package_refactor.py", ["--no-deploy"])
    run_step("verify_128_jar.py", ["--jar-only"])

    deploy_args = ["--deploy-only"]
    if args.skip_zip:
        deploy_args.append("--skip-zip")
    run_step("package_refactor.py", deploy_args)
    run_step("verify_128_jar.py", [] if args.skip_zip else ["--check-zip"])


if __name__ == "__main__":
    main()
