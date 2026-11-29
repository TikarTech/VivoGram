#!/usr/bin/env python3
"""Idempotent source patches for VivoGram (run from the repository root before building)."""
import re, sys
from pathlib import Path

root = Path(sys.argv[1] if len(sys.argv) > 1 else ".").resolve()
java = root / "TMessagesProj/src/main/java"

def patch(path, old, new, marker):
    s = path.read_text(encoding="utf-8")
    if marker in s:
        print(f"skip (already patched): {path.name}")
        return
    assert s.count(old) == 1, f"{path}: expected exactly one match of {old!r}, found {s.count(old)}"
    path.write_text(s.replace(old, new), encoding="utf-8")
    print(f"patched: {path.name}")

# 1. ghost mode hook in ConnectionsManager
patch(
    java / "org/telegram/tgnet/ConnectionsManager.java",
    "            object = modifiedRequest;\n",
    "            object = modifiedRequest;\n"
    "            // VivoGram ghost mode\n"
    "            if (!com.exteragram.messenger.preferences.vivo.VivoGhost.beforeSend(currentAccount, object, onComplete, onCompleteTimestamp)) {\n"
    "                return;\n"
    "            }\n",
    "VivoGhost.beforeSend",
)

# 2. settings header: cat boy on a light background instead of the exteraGram logo
hdr = java / "com/exteragram/messenger/preferences/components/HeaderSettingsCell.java"
patch(hdr, "R.drawable.ic_foreground).mutate();", "R.drawable.vivo_catboy).mutate();", "vivo_catboy")
patch(hdr, "ContextCompat.getColor(context, R.color.ic_background);", "ContextCompat.getColor(context, R.color.vivo_header_bg);", "vivo_header_bg")
