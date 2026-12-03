#!/usr/bin/env python3
"""Static conversion & v2.2.1 balance audit validator."""
import hashlib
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
PACK_CFG = ROOT / "server-pack" / "plugins" / "EndlessTraveler"
RES = ROOT / "plugin-source" / "src" / "main" / "resources"

CRAFT_19 = [
    "et_orb_rebirth", "et_mana_elixir", "et_backpack",
    "et_waystone_scroll", "et_stew_traveler", "et_honey_cake",
    "et_belt_lantern", "et_ring_mana", "et_ring_power", "et_ring_vampiric",
    "et_amulet_vitality", "et_amulet_wind", "et_emblem_scholar",
    "et_spellbook_fire", "et_spellbook_frost", "et_spellbook_lightning",
    "et_spellbook_void", "et_spellbook_holy", "et_emblem_chronicle",
]

ACTIVE_WEAPONS = {
    "et_blade_origin", "et_blade_twilight", "et_staff_lich", "et_scythe_reaper",
    "et_dagger_shadow", "et_shield_medusa", "et_trident_aegir", "et_spear_valkyrie",
    "et_greatsword_surtr", "et_shield_aether", "et_hammer_mjolnir", "et_greatsword_endless",
}
RETIRED_WEAPONS = {
    "et_blade_echo", "et_staff_frost", "et_staff_snake", "et_staff_anubis", "et_gauntlet_titan",
}
ALL_WEAPONS = ACTIVE_WEAPONS | RETIRED_WEAPONS

PNG_SIG = b"\x89PNG\r\n\x1a\n"
def is_pow2(n: int) -> bool:
    return n > 0 and (n & (n - 1)) == 0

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

# 1b. Check all PNG textures (header & power-of-2)
for p in sorted((ORAXEN / "pack" / "textures").rglob("*.png")):
    raw = p.read_bytes()
    if raw[:8] != PNG_SIG:
        errors.append(f"[PNG] Sai header PNG: {p}")
        continue
    w = int.from_bytes(raw[16:20], "big")
    h = int.from_bytes(raw[20:24], "big")
    has_mcmeta = Path(str(p) + ".mcmeta").exists()
    if has_mcmeta:
        if not (is_pow2(w) and h >= w and h % w == 0):
            errors.append(f"[PNG-ANIM] Sprite sheet sai ti le ({w}x{h}): {p}")
    elif not (is_pow2(w) and is_pow2(h)):
        errors.append(f"[PNG] Kich thuoc khong phai luy thua 2 ({w}x{h}): {p}")

# 2. Check all 19 craftable items
for cid in CRAFT_19:
    if cid not in items:
        errors.append(f"[CRAFT-19] {cid}: khong co trong Oraxen items")
for wid in ALL_WEAPONS:
    if wid not in items:
        errors.append(f"[WEAPON-KEEP] {wid}: bi xoa khoi Oraxen (khong duoc xoa de tranh item mo coi)")

# 3. Validate MythicMobs YAMLs & balance rules
mm_mobs, mm_skills, mm_drops = {}, {}, {}
for folder, store in [("Mobs", mm_mobs), ("Skills", mm_skills), ("DropTables", mm_drops)]:
    d = MM / folder
    if d.exists():
        for f in sorted(d.glob("*.yml")):
            txt = f.read_text(encoding="utf-8")
            for idx, line in enumerate(txt.splitlines(), 1):
                if re.search(r"^\s*(Type|Disguise)\s*:\s*PLAYER\b", line, re.I):
                    errors.append(f"[MM-OFFLINE] {folder}/{f.name}:{idx}: cam PLAYER ({line.strip()})")
            if folder == "Skills":
                if "ignoreArmor=true" in txt:
                    errors.append(f"[MM-SKILL-CAP] {f.name}: van con ignoreArmor=true")
                for idx, line in enumerate(txt.splitlines(), 1):
                    if re.search(r"-\s*lightning\s+@", line):
                        errors.append(f"[MM-SKILL-LIGHTNING] {f.name}:{idx}: dung effect:lightning thay vi lightning ({line.strip()})")
            try:
                y = yaml.safe_load(txt) or {}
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

# 3b. Enforce strict 1-Boss = 1-Weapon drop integrity
weapon_drop_owners = {w: [] for w in ACTIVE_WEAPONS}
for did, dcfg in mm_drops.items():
    if not isinstance(dcfg, dict):
        continue
    weapons_in_table = []
    for entry in (dcfg.get("Drops") or []):
        s = str(entry)
        if "cmd{c=" in s:
            errors.append(f"[MM-DROP-CMD] {did}: dung 'cmd{{cmd=...}}' thay vi 'c='")
        for m in re.findall(r"\bet_[a-z0-9_]+\b", s):
            if m not in items:
                errors.append(f"[MM-DROP-ITEM] {did}: thieu {m} trong Oraxen")
            if m in RETIRED_WEAPONS:
                errors.append(f"[RETIRED-DROP] {did}: van roi vu khi retire {m}")
            if m in ACTIVE_WEAPONS:
                weapons_in_table.append(m)
                weapon_drop_owners[m].append(did)
    if len(weapons_in_table) > 1:
        errors.append(f"[BOSS-MULTI-WEAPON] {did} roi nhieu hon 1 vu khi: {weapons_in_table}")

for w, owners in sorted(weapon_drop_owners.items()):
    if len(owners) != 1:
        errors.append(f"[WEAPON-EXCLUSIVITY] {w} phai roi tu DUNG 1 boss, hien tai: {owners}")

# 4. Cross-check bosses.yml, shop.yml, quests.yml
bosses = (yaml.safe_load((RES / "bosses.yml").read_text(encoding="utf-8")) or {}).get("bosses", {})
for bid, bcfg in bosses.items():
    if bid not in mm_mobs:
        errors.append(f"[BOSS-MM] bosses.yml {bid} thieu trong MythicMobs Mobs")
    for k in ("summon-item-id", "helmet-oraxen-id", "mainhand-oraxen-id"):
        iv = bcfg.get(k)
        if iv and iv not in items:
            errors.append(f"[BOSS-ITEM] {bid}.{k}={iv} khong co trong Oraxen")
    mh = bcfg.get("mainhand-oraxen-id", "")
    if mh in RETIRED_WEAPONS:
        errors.append(f"[BOSS-RETIRED-MH] {bid}.mainhand-oraxen-id dung vu khi retire {mh}")

shop = (yaml.safe_load((RES / "shop.yml").read_text(encoding="utf-8")) or {}).get("shop", {})
for sid, scfg in shop.items():
    iv = scfg.get("item-id")
    buyable = scfg.get("buyable", True)
    vp = float(scfg.get("vault-price", 0.0))
    cp = int(scfg.get("coins-price", 0))
    sv = float(scfg.get("sell-vault", 0.0))
    if iv and iv.startswith("et_") and iv not in items:
        errors.append(f"[SHOP] {sid} -> thieu {iv}")
    if iv and iv.startswith("et_summon_"):
        errors.append(f"[SHOP-BANNED] {sid} van chua Da Trieu Hoi {iv}")
    if iv in RETIRED_WEAPONS:
        errors.append(f"[SHOP-WEAPON] {sid} van chua vu khi retire {iv}")
    if iv in ("ELYTRA", "NETHERITE_SCRAP", "NETHERITE_INGOT"):
        errors.append(f"[SHOP-BANNED] {sid} van chua vat pham cam trong shop: {iv}")
    if iv in ACTIVE_WEAPONS or iv == "et_upgrade_stone":
        if buyable is not False or vp != 0.0 or cp != 0 or sv <= 0.0:
            errors.append(f"[SHOP-BANNED] {sid} ({iv}) chi duoc thu mua (buyable:false, gia mua=0, sell-vault>0)")

quests = (yaml.safe_load((RES / "quests.yml").read_text(encoding="utf-8")) or {}).get("chapters", {})
for chid, ch in quests.items():
    for qid, q in (ch.get("quests") or {}).items():
        if q.get("type") == "KILL_MYTHIC_BOSS":
            tgt = q.get("target")
            if tgt != "ANY" and tgt not in bosses:
                errors.append(f"[QUEST-BOSS] {chid}.{qid} -> boss thieu {tgt}")
        if q.get("type") == "KILL_WORLD_BOSS":
            errors.append(f"[QUEST-WORLDBOSS] {chid}.{qid} -> van dung KILL_WORLD_BOSS")
        io = q.get("icon-oraxen")
        if io and io not in items:
            errors.append(f"[QUEST-ICON] {chid}.{qid} -> icon-oraxen thieu {io}")
        for ri in ((q.get("rewards") or {}).get("items") or []):
            iid = str(ri).split(":")[0].strip()
            if iid not in items:
                errors.append(f"[QUEST-REWARD] {chid}.{qid} -> item thieu {iid}")
            if iid in ALL_WEAPONS:
                errors.append(f"[QUEST-WEAPON] {chid}.{qid} -> khong duoc thuong vu khi/khien {iid}")
            if iid.startswith("et_summon_"):
                errors.append(f"[QUEST-SUMMON] {chid}.{qid} -> khong duoc thuong Da Trieu Hoi {iid}")

# 5. Check resource <-> server-pack sync
for fname in (
    "config.yml", "messages.yml", "quests.yml", "shop.yml", "realms.yml", "bosses.yml",
    "fishing/rarities.yml", "fishing/fish.yml", "fishing/rods.yml", "fishing/baits.yml",
    "cooking/ingredients.yml", "cooking/recipes.yml", "cooking/quality.yml", "cooking/buffs.yml",
):
    a = RES / fname
    b = PACK_CFG / fname
    if not a.exists() or not b.exists():
        errors.append(f"[SYNC] Thieu file {fname}")
    elif hashlib.sha256(a.read_bytes()).hexdigest() != hashlib.sha256(b.read_bytes()).hexdigest():
        errors.append(f"[SYNC] Lech noi dung giua resources/{fname} va server-pack/{fname}")

print(f"Audited {len(items)} Oraxen items (19/19 craftables, 12/12 boss-drop weapons), {len(mm_mobs)} MM mobs, {len(mm_skills)} MM skills, {len(bosses)} bosses, {len(quests)} chapters.")
if errors:
    print("\n".join(errors))
    sys.exit(1)
print("OK: 0 conversion errors.")
