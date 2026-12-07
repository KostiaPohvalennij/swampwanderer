import argparse
import hashlib
import json
import os
import struct
import zipfile

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
CFG = json.load(open(os.path.join(ROOT, "scripts", "project_config.json"), encoding="utf-8"))
JAR_PATH = os.path.join(ROOT, CFG["mod_jar"])
ANIM_DISK = os.path.join(ROOT, "src", "main", "resources", "assets", "swampwanderer", "animations", "entity", "forgotten_swamp_wanderer.animation.json")


def png_size(data: bytes):
    return struct.unpack(">II", data[16:24])


def check(cond: bool, msg: str):
    if not cond:
        raise RuntimeError(msg)


def verify_jar(path: str) -> str:
    check(os.path.isfile(path), f"Missing JAR: {path}")
    with zipfile.ZipFile(path, "r") as z:
        names = set(z.namelist())
        for c in (
            "com/swampwanderer/SwampWandererMod.class",
            "com/swampwanderer/SwampBalance.class",
            "com/swampwanderer/compat/EpicFightCompat.class",
            "com/swampwanderer/compat/EpicFightClientCompat.class",
            "com/swampwanderer/client/ForgottenCrownMaskCurioRenderer.class",
        ):
            check(c in names, f"MISSING class in {path}: {c}")

        for p in (
            "assets/swampwanderer/textures/entity/forgotten_swamp_wanderer.png",
            "assets/swampwanderer/textures/item/forgotten_crown_mask.png",
            "assets/swampwanderer/textures/item/twin_bog_iron_fangs.png",
        ):
            check(p in names, f"MISSING texture in {path}: {p}")
            sz = png_size(z.read(p))
            check(sz == (128, 128), f"{p} size is {sz}, expected (128, 128)")

        for gp in (
            "assets/swampwanderer/geo/entity/forgotten_swamp_wanderer.geo.json",
            "assets/swampwanderer/geo/item/forgotten_crown_mask.geo.json",
            "assets/swampwanderer/geo/item/twin_bog_iron_fangs.geo.json",
            "assets/swampwanderer/geo/item/twin_bog_iron_fangs_offhand.geo.json",
        ):
            check(gp in names, f"MISSING geo in {path}: {gp}")
            g = json.loads(z.read(gp).decode("utf-8"))["minecraft:geometry"][0]
            tw, th = g["description"]["texture_width"], g["description"]["texture_height"]
            check((tw, th) == (128, 128), f"{gp} tex {tw}x{th}, expected 128x128")
            for b in g["bones"]:
                for c in b.get("cubes", []):
                    for fd in c["uv"].values():
                        u, v = fd["uv"]
                        su, sv = fd["uv_size"]
                        check(0 <= min(u, u + su) <= max(u, u + su) <= 128, f"{gp} U out of [0, 128]: {u}, {su}")
                        check(0 <= min(v, v + sv) <= max(v, v + sv) <= 128, f"{gp} V out of [0, 128]: {v}, {sv}")

        for jp in (
            "assets/swampwanderer/models/item/twin_bog_iron_fangs_3d.json",
            "assets/swampwanderer/models/item/twin_bog_iron_fangs_offhand.json",
            "assets/swampwanderer/item_skins/twin_bog_iron_fangs.json",
            "assets/swampwanderer/item_skins/twin_bog_iron_fangs_offhand.json",
            "assets/swampwanderer/animmodels/animations/biped/living/twin_fangs_idle.json",
            "assets/swampwanderer/animmodels/animations/biped/living/twin_fangs_walk.json",
            "assets/swampwanderer/animmodels/animations/biped/living/twin_fangs_run.json",
            "assets/swampwanderer/animmodels/animations/biped/combat/twin_fangs_auto1.json",
            "assets/swampwanderer/animmodels/animations/biped/combat/twin_fangs_auto2.json",
            "assets/swampwanderer/animmodels/animations/biped/combat/twin_fangs_auto3.json",
            "assets/swampwanderer/animmodels/animations/biped/combat/twin_fangs_airslash.json",
            "assets/swampwanderer/animmodels/animations/biped/living/data/twin_fangs_idle.json",
            "assets/swampwanderer/animmodels/animations/biped/living/data/twin_fangs_walk.json",
            "assets/swampwanderer/animmodels/animations/biped/living/data/twin_fangs_run.json",
            "assets/swampwanderer/animmodels/animations/biped/combat/data/twin_fangs_auto1.json",
            "assets/swampwanderer/animmodels/animations/biped/combat/data/twin_fangs_auto2.json",
            "assets/swampwanderer/animmodels/animations/biped/combat/data/twin_fangs_auto3.json",
            "data/swampwanderer/capabilities/weapons/twin_bog_iron_fangs.json",
            "data/swampwanderer/capabilities/weapons/twin_bog_iron_fangs_offhand.json",
        ):
            check(jp in names, f"MISSING json in {path}: {jp}")
            json.loads(z.read(jp).decode("utf-8"))

        anim_jar = z.read("assets/swampwanderer/animations/entity/forgotten_swamp_wanderer.animation.json")
        with open(ANIM_DISK, "rb") as af:
            check(anim_jar == af.read(), f"Boss animation drifted in {path}!")

        class_cnt = sum(1 for n in names if n.startswith("com/swampwanderer/") and n.endswith(".class"))
        with open(path, "rb") as jf:
            sha = hashlib.sha256(jf.read()).hexdigest()
        print(f"OK JAR {path} -> sha256={sha[:12]}, classes={class_cnt}, entries={len(names)}")
        return sha


def main():
    parser = argparse.ArgumentParser(description="Verify Swamp Wanderer JAR integrity")
    parser.add_argument("--jar-only", action="store_true", help="Verify only the root JAR before deployment")
    args = parser.parse_args()

    root_sha = verify_jar(JAR_PATH)
    if args.jar_only:
        return

    for dst in CFG.get("deploy_targets", []):
        if os.path.exists(dst):
            dst_sha = verify_jar(dst)
            check(dst_sha == root_sha, f"SHA-256 mismatch for {dst}: {dst_sha} != {root_sha}")


if __name__ == "__main__":
    main()
