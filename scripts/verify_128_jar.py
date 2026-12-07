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

def verify_jar(path: str):
    assert os.path.isfile(path), f"Missing JAR: {path}"
    with zipfile.ZipFile(path, "r") as z:
        names = set(z.namelist())
        for c in (
            "com/swampwanderer/SwampWandererMod.class",
            "com/swampwanderer/SwampBalance.class",
            "com/swampwanderer/compat/EpicFightCompat.class",
            "com/swampwanderer/compat/EpicFightClientCompat.class",
            "com/swampwanderer/client/ForgottenCrownMaskCurioRenderer.class",
        ):
            assert c in names, f"MISSING class: {c}"

        for p in (
            "assets/swampwanderer/textures/entity/forgotten_swamp_wanderer.png",
            "assets/swampwanderer/textures/item/forgotten_crown_mask.png",
            "assets/swampwanderer/textures/item/twin_bog_iron_fangs.png",
        ):
            sz = png_size(z.read(p))
            assert sz == (128, 128), f"{p} size is {sz}"

        for gp in (
            "assets/swampwanderer/geo/entity/forgotten_swamp_wanderer.geo.json",
            "assets/swampwanderer/geo/item/forgotten_crown_mask.geo.json",
            "assets/swampwanderer/geo/item/twin_bog_iron_fangs.geo.json",
            "assets/swampwanderer/geo/item/twin_bog_iron_fangs_offhand.geo.json",
        ):
            g = json.loads(z.read(gp).decode("utf-8"))["minecraft:geometry"][0]
            tw, th = g["description"]["texture_width"], g["description"]["texture_height"]
            assert (tw, th) == (128, 128), f"{gp} tex {tw}x{th}"
            for b in g["bones"]:
                for c in b.get("cubes", []):
                    for fd in c["uv"].values():
                        u, v = fd["uv"]
                        su, sv = fd["uv_size"]
                        assert 0 <= min(u, u + su) <= max(u, u + su) <= 128
                        assert 0 <= min(v, v + sv) <= max(v, v + sv) <= 128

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
            assert jp in names, f"MISSING json: {jp}"
            json.loads(z.read(jp).decode("utf-8"))

        anim_jar = z.read("assets/swampwanderer/animations/entity/forgotten_swamp_wanderer.animation.json")
        assert anim_jar == open(ANIM_DISK, "rb").read(), "Boss animation drifted!"
        class_cnt = sum(1 for n in names if n.startswith("com/swampwanderer/") and n.endswith(".class"))
        sha = hashlib.sha256(open(path, "rb").read()).hexdigest()[:12]
        print(f"OK JAR {path} -> sha256={sha}, classes={class_cnt}, entries={len(names)}")

def main():
    verify_jar(JAR_PATH)
    for dst in CFG.get("deploy_targets", []):
        if os.path.exists(dst):
            verify_jar(dst)

if __name__ == "__main__":
    main()
