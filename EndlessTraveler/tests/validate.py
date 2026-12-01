#!/usr/bin/env python3
"""Static conversion audit validator (per mod-to-plugin-guide.md §7.1 & §8)."""
import json
import re
import sys
from pathlib import Path
import yaml

if hasattr(sys.stdout, "reconfigure"):
    sys.stdout.reconfigure(encoding="utf-8")

ROOT = Path(sys.argv[1]) if len(sys.argv) > 1 else Path(__file__).resolve().parent.parent
ORAXEN = ROOT / "server-pack" / "plugins" / "Oraxen"
MM = ROOT / "server-pack" / "plugins" / "MythicMobs"
RES = ROOT / "plugin-source" / "src" / "main" / "resources"

CRAFT_21 = [
    "et_orb_rebirth", "et_mana_elixir", "et_upgrade_stone", "et_backpack",
    "et_waystone_scroll", "et_stew_traveler", "et_honey_cake",
    "et_belt_lantern", "et_ring_mana", "et_ring_power", "et_ring_vampiric",
    "et_amulet_vitality", "et_amulet_wind", "et_emblem_scholar",
    "et_spellbook_fire", "et_spellbook_frost", "et_spellbook_lightning",
    "et_spellbook_void", "et_spellbook_holy", "et_blade_origin", "et_shield_medusa",
]

errors = []
items = {}
seen_names = {}

# 1. Validate Oraxen items & textures & models
for f in sorted((ORAXEN / "items").glob("*.yml")):
    try:
        data = yaml.safe_load(f.read_text(encoding="utf-8")) or {}
    except yaml.YAMLError as e:
        errors.append(f"[ORAXEN YAML] {f.name}: {e}")
        continue
    for item_id, cfg in data.items():
        if not isinstance(cfg, dict):
            continue
        items[item_id] = cfg
        if "material" not in cfg:
            errors.append(f"[ITEM] {item_id} ({f.name}): thieu 'material'")
        plain_name = re.sub(r"<[^>]+>", "", str(cfg.get("displayname", ""))).strip()
        if not plain_name:
            errors.append(f"[ITEM] {item_id} ({f.name}): thieu 'displayname'")
        elif plain_name in seen_names:
            errors.append(f"[NAME-DUP] '{plain_name}' trung giua {seen_names[plain_name]} va {item_id}")
        else:
            seen_names[plain_name] = item_id

        pack = cfg.get("Pack") or {}
        for tex in (pack.get("textures") or []):
            t = str(tex)
            p = ORAXEN / "pack" / "textures" / (t if t.endswith(".png") else t + ".png")
            if not p.exists():
                errors.append(f"[TEXTURE] {item_id}: khong thay {p}")

        mdl = pack.get("model")
        if mdl:
            mp = ORAXEN / "pack" / "models" / (str(mdl) if str(mdl).endswith(".json") else str(mdl) + ".json")
            if not mp.exists():
                errors.append(f"[MODEL] {item_id}: khong thay {mp}")
            else:
                try:
                    mjson = json.loads(mp.read_text(encoding="utf-8"))
                    for _, tv in (mjson.get("textures") or {}).items():
                        if isinstance(tv, str) and not tv.startswith("#") and ":" not in tv:
                            tp = ORAXEN / "pack" / "textures" / f"{tv}.png"
                            if not tp.exists():
                                errors.append(f"[MODEL-TEX] {item_id} ({mdl}): khong thay {tp}")
                except json.JSONDecodeError as e:
                    errors.append(f"[MODEL-JSON] {item_id} ({mdl}): {e}")

# 2. Check all 21 craftable items
for cid in CRAFT_21:
    if cid not in items:
        errors.append(f"[CRAFT-21] {cid}: khong co trong Oraxen items")

# 3. Validate MythicMobs YAMLs & cross-refs
mm_mobs, mm_skills = {}, {}
for folder, store in [("Mobs", mm_mobs), ("Skills", mm_skills), ("DropTables", {})]:
    d = MM / folder
    if d.exists():
        for f in sorted(d.glob("*.yml")):
            try:
                y = yaml.safe_load(f.read_text(encoding="utf-8")) or {}
                if isinstance(y, dict):
                    store.update(y)
            except yaml.YAMLError as e:
                errors.append(f"[MM YAML] {folder}/{f.name}: {e}")

for mid, mcfg in mm_mobs.items():
    if not isinstance(mcfg, dict):
        continue
    for sk in (mcfg.get("Skills") or []):
        m = re.search(r"skill\{s=([A-Za-z0-9_]+)", str(sk))
        if m and m.group(1) not in mm_skills:
            errors.append(f"[MM-SKILL] Mob {mid} goi skill thieu {m.group(1)}")

# 4. Cross-check bosses.yml, shop.yml, quests.yml
bosses = (yaml.safe_load((RES / "bosses.yml").read_text(encoding="utf-8")) or {}).get("bosses", {})
for bid, bcfg in bosses.items():
    if bid not in mm_mobs:
        errors.append(f"[BOSS-MM] bosses.yml {bid} thieu trong MythicMobs Mobs")
    for k in ("summon-item", "helmet-item", "weapon-item"):
        iv = bcfg.get(k)
        if iv and iv not in items:
            errors.append(f"[BOSS-ITEM] {bid}.{k}={iv} khong co trong Oraxen")
    for d in (bcfg.get("drops") or []):
        iv = d.get("item") if isinstance(d, dict) else None
        if iv and iv.startswith("et_") and iv not in items:
            errors.append(f"[BOSS-DROP] {bid} drop thieu {iv}")

shop = (yaml.safe_load((RES / "shop.yml").read_text(encoding="utf-8")) or {}).get("shop", {})
for sid, scfg in shop.items():
    iv = scfg.get("item-id")
    if iv and iv not in items:
        errors.append(f"[SHOP] {sid} -> thieu {iv}")

quests = (yaml.safe_load((RES / "quests.yml").read_text(encoding="utf-8")) or {}).get("chapters", {})
for chid, ch in quests.items():
    for qid, q in (ch.get("quests") or {}).items():
        if q.get("type") == "KILL_MYTHIC_BOSS" and q.get("target") not in bosses:
            errors.append(f"[QUEST-BOSS] {chid}.{qid} -> boss thieu {q.get('target')}")
        io = q.get("icon-oraxen")
        if io and io not in items:
            errors.append(f"[QUEST-ICON] {chid}.{qid} -> icon-oraxen thieu {io}")
        for ri in ((q.get("rewards") or {}).get("items") or []):
            iid = str(ri).split(":")[0].strip()
            if iid not in items:
                errors.append(f"[QUEST-REWARD] {chid}.{qid} -> item thieu {iid}")

print(f"Audited {len(items)} Oraxen items (21/21 craftables), {len(mm_mobs)} MM mobs, {len(mm_skills)} MM skills, {len(bosses)} bosses, {len(quests)} chapters.")
if errors:
    print("\n".join(errors))
    sys.exit(1)
print("OK: 0 conversion errors.")
