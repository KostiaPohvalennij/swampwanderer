import json
import os
import sys


def allow():
    print(json.dumps({"decision": "allow"}))


def deny(reason: str):
    print(json.dumps({"decision": "deny", "reason": reason}))


def read_text(path: str):
    if not os.path.isfile(path):
        return None
    with open(path, "r", encoding="utf-8") as f:
        return f.read()


def main():
    raw = sys.stdin.read().strip()
    if not raw:
        allow()
        return

    try:
        payload = json.loads(raw)
    except Exception:
        allow()
        return

    call = payload.get("toolCall") or {}
    name = call.get("name") or ""
    args = call.get("args") or {}
    path = args.get("Path") or args.get("path") or ""

    if not path or not path.lower().endswith(".json"):
        allow()
        return

    if name == "write_file":
        content = args.get("Content")
        if content is None:
            allow()
            return
        if args.get("Append"):
            existing = read_text(path) or ""
            text = existing + content
        else:
            text = content
    elif name == "edit_file":
        existing = read_text(path)
        if existing is None:
            allow()
            return
        text = existing
        edits = args.get("Edits")
        if edits is None:
            target = args.get("Target")
            replacement = args.get("Replacement")
            if target is None or replacement is None:
                allow()
                return
            edits = [{"Target": target, "Replacement": replacement}]
        for edit in edits:
            target = edit.get("Target")
            replacement = edit.get("Replacement")
            if target is None or replacement is None:
                continue
            text = text.replace(target, replacement)
    else:
        allow()
        return

    if text.startswith("\ufeff"):
        deny(f"UTF-8 BOM (EF BB BF) is forbidden in JSON file {path}; save as UTF-8 without BOM.")
        return

    try:
        json.loads(text)
        allow()
    except json.JSONDecodeError as ex:
        deny(f"Invalid JSON in {path}: {ex}")


if __name__ == "__main__":
    main()
