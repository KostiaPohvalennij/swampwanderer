import json, sys, os

def main():
    raw = sys.stdin.read().strip()
    if not raw:
        print("{}")
        return
    try:
        payload = json.loads(raw)
    except Exception:
        print("{}")
        return
    ti = payload.get("toolInput") or payload.get("tool_input") or {}
    path = ti.get("Path") or ti.get("path") or ""
    if not path or not path.lower().endswith(".json") or not os.path.isfile(path):
        print("{}")
        return
    try:
        with open(path, "r", encoding="utf-8") as f:
            json.load(f)
        print("{}")
    except Exception as e:
        print(json.dumps({
            "additionalContext": f"JSON syntax check failed for {path}: {e}"
        }))
        sys.exit(2)

if __name__ == "__main__":
    main()
