// Auto-generated from live EndlessTraveler v2.2.0 config, Java sources & assets
window.ET_WIKI_DATA = {
  "meta": {
    "name": "EndlessTraveler — Vô Tận Lữ Khách",
    "version": "2.2.0",
    "serverVersion": "Paper 26.3 (Java 25)",
    "clientRequirement": "100% Minecraft Vanilla & Offline-Mode (Không cần cài mod)",
    "stellarityRpUrl": "https://cdn.modrinth.com/data/NfszI0rL/versions/MoI9vgc3/Stellarity-6.0.1-RP.zip",
    "stellarityRpSha1": "1090b211bb353257d0a1d555939df88e1e069828",
    "soulboundItems": [
      {
        "id": "et_handbook",
        "name": "Sổ Tay Vô Tận Lữ Khách",
        "icon": "assets/icons/et_handbook.png"
      },
      {
        "id": "et_guide_book",
        "name": "Cẩm Nang Hướng Dẫn Chơi (10 Trang)",
        "icon": "assets/icons/et_guide_book.png"
      },
      {
        "id": "et_backpack",
        "name": "Ba Lô Vô Tận Lữ Khách",
        "icon": "assets/icons/et_backpack.png"
      },
      {
        "id": "et_key_twilight",
        "name": "Ấn Ký Rừng Mộ Quang",
        "icon": "assets/icons/et_key_twilight.png"
      },
      {
        "id": "et_key_undergarden",
        "name": "Ấn Ký Vườn Địa Hạ",
        "icon": "assets/icons/et_key_undergarden.png"
      },
      {
        "id": "et_key_aether",
        "name": "Ấn Ký Không Vực Thiên Cảnh",
        "icon": "assets/icons/et_key_aether.png"
      },
      {
        "id": "et_key_cataclysm",
        "name": "Ấn Ký Hư Vô Chi Địa",
        "icon": "assets/icons/et_key_cataclysm.png"
      }
    ],
    "startingCoins": 5,
    "mana": {
      "max-mana": 100.0,
      "regen-per-second": 4.5,
      "bar-segments": 8,
      "hud-update-ticks": 10,
      "elixir-item-id": "et_mana_elixir",
      "elixir-restore-amount": 60.0
    },
    "survival": {
      "herb-drop-chance": 0.08,
      "fish-star-chance": 0.22,
      "fish-carp-chance": 0.15,
      "fish-chest-chance": 0.08
    },
    "worldBoss": {
      "enabled": true,
      "interval-minutes": 120,
      "min-players": 1,
      "boss-pool": [
        "ET_ForestGuardian",
        "ET_TwilightNaga",
        "ET_HoneyQueen",
        "ET_CellWarden",
        "ET_FrostDragon",
        "ET_FireDragon",
        "ET_StarlightGolem",
        "ET_KingSlime",
        "ET_Wroughtnaut",
        "ET_PumpkinLord"
      ]
    },
    "dungeonBoss": {
      "enabled": true,
      "respawn-minutes": 30
    },
    "companion": {
      "respawn-cooldown-seconds": 120
    },
    "counts": {
      "bosses": 18,
      "items": 85,
      "chapters": 16,
      "quests": 39,
      "shop": 52,
      "origins": 9,
      "elements": 5,
      "spells": 29,
      "datapacks": 10,
      "pets": 4,
      "recipes": 5
    }
  },
  "origins": [
    {
      "id": "HUMAN",
      "emoji": "🧑",
      "name": "Nhân Loại (Human)",
      "coloredName": "🧑 Nhân Loại (Human)",
      "material": "PLAYER_HEAD",
      "powers": [
        "+10% Kinh nghiệm (XP) nhận được từ mọi nguồn",
        "+1 Xu Lữ Khách thưởng thêm khi hoàn thành Nhiệm Vụ",
        "Không có điểm yếu môi trường"
      ],
      "weaknesses": [
        "Không có nhược điểm đặc biệt"
      ],
      "activeName": "Ý Chí Lữ Khách",
      "activeDesc": "Hồi 25 Mana (0 tốn Mana) & Tăng Tốc I (5s)",
      "activeMana": 0,
      "activeCooldown": 20
    },
    {
      "id": "AVIAN",
      "emoji": "🕊",
      "name": "Điểu Nhân (Avian)",
      "coloredName": "🕊 Điểu Nhân (Avian)",
      "material": "FEATHER",
      "powers": [
        "Rơi Chậm (Slow Falling) tự động khi rơi (giữ Shift để rơi nhanh)",
        "+12% Tốc độ di chuyển",
        "Ngủ ở độ cao Y ≥ 86 để hồi đầy HP & Mana"
      ],
      "weaknesses": [
        "-1 Tim (18 HP tối đa)",
        "Ăn chay: ăn thịt sẽ bị Đói (Hunger)"
      ],
      "activeName": "Vỗ Cánh Lên Trời",
      "activeDesc": "Đạp gió phóng vút lên không trung (miễn sát thương rơi)",
      "activeMana": 20,
      "activeCooldown": 8
    },
    {
      "id": "BLAZEBORN",
      "emoji": "🔥",
      "name": "Hỏa Tộc (Blazeborn)",
      "coloredName": "🔥 Hỏa Tộc (Blazeborn)",
      "material": "BLAZE_ROD",
      "powers": [
        "Miễn nhiễm Lửa, Dung Nham & hiệu ứng Kháng Lửa vĩnh viễn",
        "+20% Sát thương khi đang cháy hoặc ở Địa Ngục (Nether)"
      ],
      "weaknesses": [
        "Bị bỏng nước: Mất máu khi ngâm nước hoặc dầm mưa"
      ],
      "activeName": "Bùng Nổ Hỏa Ngục",
      "activeDesc": "Thiêu đốt toàn bộ kẻ địch trong bán kính 5 block (10 ST)",
      "activeMana": 35,
      "activeCooldown": 10
    },
    {
      "id": "ENDERIAN",
      "emoji": "🔮",
      "name": "Dị Nhân Ender (Enderian)",
      "coloredName": "🔮 Dị Nhân Ender (Enderian)",
      "material": "ENDER_PEARL",
      "powers": [
        "+1 Tim (22 HP tối đa)",
        "+1.0 Tầm đánh & Tầm đặt/đào block"
      ],
      "weaknesses": [
        "Kỵ nước: Bị sát thương khi chạm nước hoặc gặp mưa"
      ],
      "activeName": "Dịch Chuyển Ngọc Ender",
      "activeDesc": "Ném Ngọc Ender miễn phí (không tốn ngọc, không mất máu)",
      "activeMana": 25,
      "activeCooldown": 9
    },
    {
      "id": "MERLING",
      "emoji": "🌊",
      "name": "Thủy Nhân (Merling)",
      "coloredName": "🌊 Thủy Nhân (Merling)",
      "material": "PRISMARINE_SHARD",
      "powers": [
        "Thở dưới nước vĩnh viễn + Bơi siêu nhanh + Nhìn đêm dưới nước",
        "+15% Sát thương khi ở dưới nước hoặc trời mưa"
      ],
      "weaknesses": [
        "Yếu ớt nơi khô nóng: Bị Chậm I khi ở Nether hoặc Sa Mạc"
      ],
      "activeName": "Thủy Triều Xung Kích",
      "activeDesc": "Lướt sóng mạnh về phía trước và hất văng kẻ địch",
      "activeMana": 25,
      "activeCooldown": 8
    },
    {
      "id": "FELINE",
      "emoji": "🐱",
      "name": "Miêu Tộc (Feline)",
      "coloredName": "🐱 Miêu Tộc (Feline)",
      "material": "STRING",
      "powers": [
        "Miễn nhiễm hoàn toàn sát thương rơi (Fall Damage)",
        "Nhảy Cao khi chạy nhanh + Nhìn đêm trong bóng tối",
        "Creeper e sợ và không chủ động tấn công"
      ],
      "weaknesses": [
        "-1 Tim (18 HP tối đa)"
      ],
      "activeName": "Vồ Mồi Linh Hoạt",
      "activeDesc": "Nhảy vồ về phía trước kèm Tăng Tốc II (4s)",
      "activeMana": 20,
      "activeCooldown": 7
    },
    {
      "id": "ARACHNID",
      "emoji": "🕷",
      "name": "Nhện Nhân (Arachnid)",
      "coloredName": "🕷 Nhện Nhân (Arachnid)",
      "material": "COBWEB",
      "powers": [
        "Leo tường thẳng đứng (nhìn lên + áp sát vách tường hoặc giữ Shift)",
        "25% tỷ lệ trói chân kẻ địch khi đánh trúng (Chậm II)"
      ],
      "weaknesses": [
        "-2 Tim (16 HP tối đa)",
        "Ăn thịt: Chỉ hấp thụ tốt các món thịt/cá (đồ thực vật gây Đói)"
      ],
      "activeName": "Bắn Tơ Độc",
      "activeDesc": "Bắn lưới tơ trói Chậm IV & Độc I mục tiêu phía trước",
      "activeMana": 25,
      "activeCooldown": 9
    },
    {
      "id": "SHULK",
      "emoji": "🛡",
      "name": "Giáp Tộc Shulk (Shulk)",
      "coloredName": "🛡 Giáp Tộc (Shulk)",
      "material": "SHULKER_SHELL",
      "powers": [
        "+6 Giáp (Armor) & +30% Kháng đẩy lùi tự nhiên",
        "Đào nhanh (Haste I) vĩnh viễn"
      ],
      "weaknesses": [
        "-10% Tốc độ di chuyển cơ bản"
      ],
      "activeName": "Khiên Giáp Tuyệt Đối",
      "activeDesc": "Kích hoạt Kháng Cự II & Hấp Thụ II trong 6 giây",
      "activeMana": 30,
      "activeCooldown": 14
    },
    {
      "id": "PHANTOM",
      "emoji": "👻",
      "name": "Bóng Ma (Phantom)",
      "coloredName": "👻 Bóng Ma (Phantom)",
      "material": "PHANTOM_MEMBRANE",
      "powers": [
        "Chế độ Hồn Ma giúp tàng hình, đi lén khỏi quái & miễn rơi",
        "Tốc độ linh hoạt trong đêm tối"
      ],
      "weaknesses": [
        "-2 Tim (16 HP tối đa)",
        "Cháy dưới ánh nắng ban ngày nếu không đội mũ/vương miện"
      ],
      "activeName": "Hồn Ma Thoát Xác",
      "activeDesc": "Tàng hình + Tăng Tốc II + Né Skeleton/Zombie trong 7 giây",
      "activeMana": 30,
      "activeCooldown": 12
    }
  ],
  "elements": {
    "list": [
      {
        "id": "FIRE",
        "name": "Hỏa",
        "coloredName": "🔥 Hỏa (Fire)",
        "emoji": "🔥",
        "color": "#ff5a36",
        "passive": "+6% sát thương lên mục tiêu đang cháy"
      },
      {
        "id": "WATER",
        "name": "Thủy",
        "coloredName": "💧 Thủy (Water)",
        "emoji": "💧",
        "color": "#22d3ee",
        "passive": "+1.2 hồi Mana/giây khi ở dưới nước hoặc trời mưa"
      },
      {
        "id": "EARTH",
        "name": "Thổ",
        "coloredName": "🌍 Thổ (Earth)",
        "emoji": "🌍",
        "color": "#eab308",
        "passive": "+2 Giáp (Armor) vĩnh viễn"
      },
      {
        "id": "WIND",
        "name": "Phong",
        "coloredName": "🌪 Phong (Wind)",
        "emoji": "🌪",
        "color": "#34d399",
        "passive": "+6% Tốc độ di chuyển"
      },
      {
        "id": "DARKNESS",
        "name": "Bóng Tối",
        "coloredName": "🌑 Bóng Tối (Darkness)",
        "emoji": "🌑",
        "color": "#a855f7",
        "passive": "+10% sát thương trong bóng tối (Ánh sáng <= 7)"
      },
      {
        "id": "NONE",
        "name": "Vô Hệ",
        "coloredName": "Vô Hệ (None)",
        "emoji": "⚪",
        "color": "#94a3b8",
        "passive": "Chưa thức tỉnh nguyên tố (nhận 120% ST nguyên tố)"
      }
    ],
    "matrix": {
      "FIRE": {
        "FIRE": 1.0,
        "WATER": 0.8,
        "EARTH": 0.9,
        "WIND": 0.9,
        "DARKNESS": 1.2,
        "NONE": 1.2
      },
      "WATER": {
        "FIRE": 1.2,
        "WATER": 1.0,
        "EARTH": 0.8,
        "WIND": 0.8,
        "DARKNESS": 1.1,
        "NONE": 1.2
      },
      "EARTH": {
        "FIRE": 1.1,
        "WATER": 1.2,
        "EARTH": 1.0,
        "WIND": 0.8,
        "DARKNESS": 0.9,
        "NONE": 1.2
      },
      "WIND": {
        "FIRE": 0.9,
        "WATER": 1.1,
        "EARTH": 1.2,
        "WIND": 1.0,
        "DARKNESS": 0.8,
        "NONE": 1.2
      },
      "DARKNESS": {
        "FIRE": 0.8,
        "WATER": 0.9,
        "EARTH": 1.1,
        "WIND": 1.1,
        "DARKNESS": 1.0,
        "NONE": 1.2
      },
      "NONE": {
        "FIRE": 1.0,
        "WATER": 1.0,
        "EARTH": 1.0,
        "WIND": 1.0,
        "DARKNESS": 1.0,
        "NONE": 1.0
      }
    },
    "vanillaMobs": {
      "FIRE": [
        "BLAZE",
        "MAGMA_CUBE",
        "GHAST",
        "PIGLIN",
        "PIGLIN_BRUTE",
        "ZOMBIFIED_PIGLIN",
        "HOGLIN",
        "ZOGLIN",
        "STRIDER"
      ],
      "WATER": [
        "DROWNED",
        "GUARDIAN",
        "ELDER_GUARDIAN",
        "SLIME",
        "SQUID",
        "GLOW_SQUID",
        "DOLPHIN",
        "TURTLE",
        "AXOLOTL",
        "STRAY",
        "SNOW_GOLEM",
        "POLAR_BEAR"
      ],
      "EARTH": [
        "IRON_GOLEM",
        "SPIDER",
        "CAVE_SPIDER",
        "CREEPER",
        "SILVERFISH",
        "RAVAGER",
        "SNIFFER"
      ],
      "WIND": [
        "PHANTOM",
        "BREEZE",
        "VEX",
        "BEE",
        "PARROT",
        "ALLAY",
        "BAT"
      ],
      "DARKNESS": [
        "ZOMBIE",
        "ZOMBIE_VILLAGER",
        "HUSK",
        "SKELETON",
        "WITHER_SKELETON",
        "WITHER",
        "ENDERMAN",
        "ENDERMITE",
        "SHULKER",
        "ENDER_DRAGON",
        "WARDEN",
        "WITCH",
        "BOGGED",
        "CREAKING"
      ]
    },
    "rebirthRecipe": {
      "resultId": "et_orb_rebirth",
      "resultName": "Ngọc Luân Hồi Tộc & Hệ",
      "resultIcon": "assets/icons/et_orb_rebirth.png",
      "pattern": [
        "A",
        "D",
        "A",
        "B",
        "E",
        "B",
        "A",
        "D",
        "A"
      ],
      "legend": {
        "A": {
          "name": "Mảnh Thạch Anh (Amethyst Shard)",
          "short": "Thạch Anh",
          "color": "#c084fc"
        },
        "D": {
          "name": "Kim Cương (Diamond)",
          "short": "Kim Cương",
          "color": "#22d3ee"
        },
        "B": {
          "name": "Bột Quỷ Lửa (Blaze Powder)",
          "short": "Bột Lửa",
          "color": "#fb923c"
        },
        "E": {
          "name": "Mắt Ender (Eye of Ender)",
          "short": "Mắt Ender",
          "color": "#34d399"
        }
      }
    }
  },
  "stellarityDragon": {
    "name": "Ender Dragon (Stellarity Overhaul)",
    "hpConfigDefault": 500,
    "armor": 8,
    "element": "DARKNESS",
    "altarCenter": "(0, 61, 0)",
    "lootChest": "(7, 60, 0) — Có sẵn 4 End Crystal + Loot Table stellarity:dragons_den",
    "crystalSpots": [
      {
        "dir": "Đông (+X)",
        "crystalPos": "(4, 62, 0)",
        "blockBelow": "Bedrock (4, 61, 0)"
      },
      {
        "dir": "Tây (-X)",
        "crystalPos": "(-4, 62, 0)",
        "blockBelow": "Bedrock (-4, 61, 0)"
      },
      {
        "dir": "Nam (+Z)",
        "crystalPos": "(0, 62, 4)",
        "blockBelow": "Bedrock (0, 61, 4)"
      },
      {
        "dir": "Bắc (-Z)",
        "crystalPos": "(0, 62, -4)",
        "blockBelow": "Bedrock (0, 61, -4)"
      }
    ],
    "ritualSeconds": 31,
    "fixCommand": "/function stellarity:_cmd/fix_dragon_altar",
    "bugFixedNote": "Đã vá triệt để lỗi cú pháp dấu cách sau \\ trong conditions.mcfunction (Stellarity 6.0.1 gốc) khiến server không thể nạp hàm kiểm tra 4 Crystal + chuyển generate.mcfunction sang /place template dọn sạch cổng cũ chồng lấn.",
    "mechanics": [
      "Lần đầu đặt chân vào The End, Stellarity tự động xóa Rồng vanilla và dựng Bàn Thờ 13×13 mới tại (0, 61, 0) kèm rương 4 End Crystal ở (7, 60, 0).",
      "Khác với Vanilla (±3 block), bàn thờ Stellarity yêu cầu đặt 4 End Crystal trên 4 trụ Bedrock phát sáng cách tâm đúng ±4 block.",
      "Rồng bất tử khi trên 10 trụ Hắc Diện Thạch vẫn còn End Crystal (cần phá hết 10 trụ, gồm 4 trụ có lồng sắt).",
      "Khi Rồng hạ gục lần đầu sẽ tạo Dragon Egg + mở End Portal về Overworld và kích hoạt dần tối đa 20 End Gateway."
    ]
  },
  "bosses": [
    {
      "id": "ET_ForestGuardian",
      "name": "Hộ Vệ Rừng Sâu",
      "vanillaBase": "IRON_GOLEM",
      "hp": 260,
      "damage": 10,
      "armor": 6,
      "scale": 1.4,
      "element": "EARTH",
      "summonItemId": "et_summon_guardian",
      "summonIcon": "assets/icons/et_summon_guardian.png",
      "helmetId": "et_crown_twilight",
      "helmetName": "Vương Miện Mộ Quang",
      "helmetIcon": "assets/icons/et_crown_twilight.png",
      "weaponId": "et_blade_origin",
      "weaponName": "Kiếm Khởi Nguyên Lữ Khách",
      "weaponIcon": "assets/icons/et_blade_origin.png",
      "isWorldBoss": true,
      "dungeonStructures": [
        "Các công trình Overworld (Temple / Tower / Ruins)"
      ],
      "skills": [
        "Rễ Cây Địa Chấn (AOE hất tung + Chậm)"
      ],
      "expDrop": 120,
      "drops": [
        {
          "type": "vanilla",
          "itemId": "emerald",
          "name": "Emerald",
          "amount": "4-8",
          "chancePct": 100
        },
        {
          "type": "vanilla",
          "itemId": "iron_ingot",
          "name": "Iron Ingot",
          "amount": "4-10",
          "chancePct": 100
        },
        {
          "type": "custom",
          "itemId": "et_key_twilight",
          "name": "Ấn Ký Rừng Mộ Quang",
          "icon": "assets/icons/et_key_twilight.png",
          "amount": 1,
          "chancePct": 100
        },
        {
          "type": "custom",
          "itemId": "et_upgrade_stone",
          "name": "Đá Tinh Luyện Dị Giới",
          "icon": "assets/icons/et_upgrade_stone.png",
          "amount": 2,
          "chancePct": 100
        },
        {
          "type": "custom",
          "itemId": "et_gauntlet_titan",
          "name": "Thiết Quyền Titan",
          "icon": "assets/icons/et_gauntlet_titan.png",
          "amount": 1,
          "chancePct": 25
        }
      ]
    },
    {
      "id": "ET_TwilightNaga",
      "name": "Xà Vương Mộ Quang",
      "vanillaBase": "RAVAGER",
      "hp": 420,
      "damage": 13,
      "armor": 8,
      "scale": 1.45,
      "element": "EARTH",
      "summonItemId": "et_summon_naga",
      "summonIcon": "assets/icons/et_summon_naga.png",
      "helmetId": "et_crown_twilight",
      "helmetName": "Vương Miện Mộ Quang",
      "helmetIcon": "assets/icons/et_crown_twilight.png",
      "weaponId": "et_blade_twilight",
      "weaponName": "Kiếm Huyết Nguyệt Mộ Quang",
      "weaponIcon": "assets/icons/et_blade_twilight.png",
      "isWorldBoss": true,
      "dungeonStructures": [
        "Ocean Monument / Công trình Overworld"
      ],
      "skills": [
        "Xà Vương Lao Húc (Lướt nhanh + Độc)"
      ],
      "expDrop": 220,
      "drops": [
        {
          "type": "vanilla",
          "itemId": "emerald",
          "name": "Emerald",
          "amount": "6-12",
          "chancePct": 100
        },
        {
          "type": "vanilla",
          "itemId": "diamond",
          "name": "Diamond",
          "amount": "2-4",
          "chancePct": 100
        },
        {
          "type": "custom",
          "itemId": "et_upgrade_stone",
          "name": "Đá Tinh Luyện Dị Giới",
          "icon": "assets/icons/et_upgrade_stone.png",
          "amount": 3,
          "chancePct": 100
        },
        {
          "type": "custom",
          "itemId": "et_staff_snake",
          "name": "Trượng Hắc Xà Jormungandr",
          "icon": "assets/icons/et_staff_snake.png",
          "amount": 1,
          "chancePct": 30
        },
        {
          "type": "custom",
          "itemId": "et_shield_medusa",
          "name": "Khiên Hóa Đá Medusa",
          "icon": "assets/icons/et_shield_medusa.png",
          "amount": 1,
          "chancePct": 20
        }
      ]
    },
    {
      "id": "ET_TwilightLich",
      "name": "Pháp Sư Bất Tử",
      "vanillaBase": "WITHER_SKELETON",
      "hp": 520,
      "damage": 14,
      "armor": 8,
      "scale": 1.35,
      "element": "DARKNESS",
      "summonItemId": "et_summon_lich",
      "summonIcon": "assets/icons/et_summon_lich.png",
      "helmetId": "et_crown_lich",
      "helmetName": "Vương Miện Pháp Sư Bất Tử",
      "helmetIcon": "assets/icons/et_crown_lich.png",
      "weaponId": "et_staff_lich",
      "weaponName": "Quyền Trượng Bất Tử",
      "weaponIcon": "assets/icons/et_staff_lich.png",
      "isWorldBoss": false,
      "dungeonStructures": [
        "Mansion Overhaul / Illager Manor / Mage Complex"
      ],
      "skills": [
        "Cầu Tử Linh (Bắn chưởng từ xa)",
        "Gọi Tinh Linh Rừng Tối (Minion)"
      ],
      "expDrop": 320,
      "drops": [
        {
          "type": "vanilla",
          "itemId": "gold_ingot",
          "name": "Gold Ingot",
          "amount": "8-14",
          "chancePct": 100
        },
        {
          "type": "vanilla",
          "itemId": "amethyst_shard",
          "name": "Amethyst Shard",
          "amount": "6-12",
          "chancePct": 100
        },
        {
          "type": "custom",
          "itemId": "et_mana_elixir",
          "name": "Linh Dịch Mana",
          "icon": "assets/icons/et_mana_elixir.png",
          "amount": 2,
          "chancePct": 100
        },
        {
          "type": "custom",
          "itemId": "et_upgrade_stone",
          "name": "Đá Tinh Luyện Dị Giới",
          "icon": "assets/icons/et_upgrade_stone.png",
          "amount": 4,
          "chancePct": 100
        },
        {
          "type": "custom",
          "itemId": "et_hat_witch",
          "name": "Mũ Phù Thủy Hắc Ám",
          "icon": "assets/icons/et_hat_witch.png",
          "amount": 1,
          "chancePct": 30
        },
        {
          "type": "custom",
          "itemId": "et_dagger_shadow",
          "name": "Đoản Đao Hắc Ám",
          "icon": "assets/icons/et_dagger_shadow.png",
          "amount": 1,
          "chancePct": 25
        }
      ]
    },
    {
      "id": "ET_SnowQueen",
      "name": "Nữ Hoàng Băng Tuyết",
      "vanillaBase": "STRAY",
      "hp": 620,
      "damage": 15,
      "armor": 10,
      "scale": 1.45,
      "element": "WATER",
      "summonItemId": "et_summon_snowqueen",
      "summonIcon": "assets/icons/et_summon_snowqueen.png",
      "helmetId": "et_crown_frost",
      "helmetName": "Vương Miện Băng Tuyết",
      "helmetIcon": "assets/icons/et_crown_frost.png",
      "weaponId": "et_staff_frost",
      "weaponName": "Trượng Băng Tuyết Nữ Hoàng",
      "weaponIcon": "assets/icons/et_staff_frost.png",
      "isWorldBoss": false,
      "dungeonStructures": [
        "Công trình băng tuyết (Ice / Cold / Snow)"
      ],
      "skills": [
        "Bão Tuyết Đóng Băng (AOE Chậm nặng)"
      ],
      "expDrop": 400,
      "drops": [
        {
          "type": "vanilla",
          "itemId": "packed_ice",
          "name": "Packed Ice",
          "amount": "12-20",
          "chancePct": 100
        },
        {
          "type": "vanilla",
          "itemId": "diamond",
          "name": "Diamond",
          "amount": "3-6",
          "chancePct": 100
        },
        {
          "type": "custom",
          "itemId": "et_key_undergarden",
          "name": "Ấn Ký Vườn Địa Hạ",
          "icon": "assets/icons/et_key_undergarden.png",
          "amount": 1,
          "chancePct": 100
        },
        {
          "type": "custom",
          "itemId": "et_upgrade_stone",
          "name": "Đá Tinh Luyện Dị Giới",
          "icon": "assets/icons/et_upgrade_stone.png",
          "amount": 4,
          "chancePct": 100
        },
        {
          "type": "custom",
          "itemId": "et_staff_frost",
          "name": "Trượng Băng Tuyết Nữ Hoàng",
          "icon": "assets/icons/et_staff_frost.png",
          "amount": 1,
          "chancePct": 25
        }
      ]
    },
    {
      "id": "ET_ForgottenGuardian",
      "name": "Kẻ Quên Lãng",
      "vanillaBase": "IRON_GOLEM",
      "hp": 780,
      "damage": 17,
      "armor": 12,
      "scale": 1.55,
      "element": "EARTH",
      "summonItemId": "et_summon_forgotten",
      "summonIcon": "assets/icons/et_summon_forgotten.png",
      "helmetId": "et_mask_echo",
      "helmetName": "Mặt Nạ Tử Thần Viễn Cổ",
      "helmetIcon": "assets/icons/et_mask_echo.png",
      "weaponId": "et_blade_echo",
      "weaponName": "Đại Kiếm Vực Thẳm Viễn Cổ",
      "weaponIcon": "assets/icons/et_blade_echo.png",
      "isWorldBoss": false,
      "dungeonStructures": [
        "Ancient City / Underground Dungeon / Deep / Crypt / Stronghold"
      ],
      "skills": [
        "Địa Chấn Linh Hồn (Kéo & đập AOE)"
      ],
      "expDrop": 500,
      "drops": [
        {
          "type": "vanilla",
          "itemId": "netherite_scrap",
          "name": "Netherite Scrap",
          "amount": "1-2",
          "chancePct": 100
        },
        {
          "type": "vanilla",
          "itemId": "echo_shard",
          "name": "Echo Shard",
          "amount": "3-6",
          "chancePct": 100
        },
        {
          "type": "custom",
          "itemId": "et_upgrade_stone",
          "name": "Đá Tinh Luyện Dị Giới",
          "icon": "assets/icons/et_upgrade_stone.png",
          "amount": 5,
          "chancePct": 100
        }
      ]
    },
    {
      "id": "ET_AncientEcho",
      "name": "Tiếng Vọng Viễn Cổ",
      "vanillaBase": "WARDEN",
      "hp": 950,
      "damage": 19,
      "armor": 12,
      "scale": 1.25,
      "element": "DARKNESS",
      "summonItemId": "et_summon_echo",
      "summonIcon": "assets/icons/et_summon_echo.png",
      "helmetId": "et_mask_echo",
      "helmetName": "Mặt Nạ Tử Thần Viễn Cổ",
      "helmetIcon": "assets/icons/et_mask_echo.png",
      "weaponId": "et_blade_echo",
      "weaponName": "Đại Kiếm Vực Thẳm Viễn Cổ",
      "weaponIcon": "assets/icons/et_blade_echo.png",
      "isWorldBoss": false,
      "dungeonStructures": [
        "Ancient City / Underground Dungeon / Deep / Crypt / Stronghold"
      ],
      "skills": [
        "Sóng Âm Viễn Cổ (Xuyên giáp + Mù Tối)"
      ],
      "expDrop": 650,
      "drops": [
        {
          "type": "vanilla",
          "itemId": "echo_shard",
          "name": "Echo Shard",
          "amount": "5-10",
          "chancePct": 100
        },
        {
          "type": "vanilla",
          "itemId": "diamond",
          "name": "Diamond",
          "amount": "4-8",
          "chancePct": 100
        },
        {
          "type": "custom",
          "itemId": "et_key_aether",
          "name": "Ấn Ký Không Vực Thiên Cảnh",
          "icon": "assets/icons/et_key_aether.png",
          "amount": 1,
          "chancePct": 100
        },
        {
          "type": "custom",
          "itemId": "et_upgrade_stone",
          "name": "Đá Tinh Luyện Dị Giới",
          "icon": "assets/icons/et_upgrade_stone.png",
          "amount": 6,
          "chancePct": 100
        },
        {
          "type": "custom",
          "itemId": "et_dagger_shadow",
          "name": "Đoản Đao Hắc Ám",
          "icon": "assets/icons/et_dagger_shadow.png",
          "amount": 1,
          "chancePct": 35
        }
      ]
    },
    {
      "id": "ET_ValkyrieQueen",
      "name": "Nữ Thần Chiến Tranh Valkyrie",
      "vanillaBase": "BREEZE",
      "hp": 1100,
      "damage": 20,
      "armor": 14,
      "scale": 1.5,
      "element": "WIND",
      "summonItemId": "et_summon_valkyrie",
      "summonIcon": "assets/icons/et_summon_valkyrie.png",
      "helmetId": "et_halo_valkyrie",
      "helmetName": "Vầng Hào Quang Valkyrie",
      "helmetIcon": "assets/icons/et_halo_valkyrie.png",
      "weaponId": "et_spear_valkyrie",
      "weaponName": "Thương Thần Valkyrie",
      "weaponIcon": "assets/icons/et_spear_valkyrie.png",
      "isWorldBoss": false,
      "dungeonStructures": [
        "The End (End Castle, Structory End Tower)"
      ],
      "skills": [
        "Thiên Lôi Chiến Thần (Nhảy bổ gọi sét)"
      ],
      "expDrop": 750,
      "drops": [
        {
          "type": "vanilla",
          "itemId": "golden_apple",
          "name": "Golden Apple",
          "amount": "2-4",
          "chancePct": 100
        },
        {
          "type": "vanilla",
          "itemId": "glowstone_dust",
          "name": "Glowstone Dust",
          "amount": "10-18",
          "chancePct": 100
        },
        {
          "type": "custom",
          "itemId": "et_upgrade_stone",
          "name": "Đá Tinh Luyện Dị Giới",
          "icon": "assets/icons/et_upgrade_stone.png",
          "amount": 6,
          "chancePct": 100
        }
      ]
    },
    {
      "id": "ET_SunSpirit",
      "name": "Thái Dương Thần",
      "vanillaBase": "BLAZE",
      "hp": 1300,
      "damage": 22,
      "armor": 14,
      "scale": 1.55,
      "element": "FIRE",
      "summonItemId": "et_summon_sunspirit",
      "summonIcon": "assets/icons/et_summon_sunspirit.png",
      "helmetId": "et_halo_valkyrie",
      "helmetName": "Vầng Hào Quang Valkyrie",
      "helmetIcon": "assets/icons/et_halo_valkyrie.png",
      "weaponId": "et_spear_valkyrie",
      "weaponName": "Thương Thần Valkyrie",
      "weaponIcon": "assets/icons/et_spear_valkyrie.png",
      "isWorldBoss": false,
      "dungeonStructures": [
        "Desert Temple / Pyramid / Sacred Relic Temple"
      ],
      "skills": [
        "Thái Dương Bùng Nổ (Vòng lửa thiêu đốt)"
      ],
      "expDrop": 900,
      "drops": [
        {
          "type": "vanilla",
          "itemId": "blaze_rod",
          "name": "Blaze Rod",
          "amount": "6-12",
          "chancePct": 100
        },
        {
          "type": "vanilla",
          "itemId": "enchanted_golden_apple",
          "name": "Enchanted Golden Apple",
          "amount": "1",
          "chancePct": 50
        },
        {
          "type": "custom",
          "itemId": "et_key_cataclysm",
          "name": "Ấn Ký Hư Vô Chi Địa",
          "icon": "assets/icons/et_key_cataclysm.png",
          "amount": 1,
          "chancePct": 100
        },
        {
          "type": "custom",
          "itemId": "et_upgrade_stone",
          "name": "Đá Tinh Luyện Dị Giới",
          "icon": "assets/icons/et_upgrade_stone.png",
          "amount": 8,
          "chancePct": 100
        },
        {
          "type": "custom",
          "itemId": "et_staff_anubis",
          "name": "Quyền Trượng Thần Anubis",
          "icon": "assets/icons/et_staff_anubis.png",
          "amount": 1,
          "chancePct": 35
        }
      ]
    },
    {
      "id": "ET_FrostfireLord",
      "name": "Hỏa Băng Song Đế",
      "vanillaBase": "PIGLIN_BRUTE",
      "hp": 1600,
      "damage": 24,
      "armor": 16,
      "scale": 1.6,
      "element": "FIRE",
      "summonItemId": "et_summon_frostfire",
      "summonIcon": "assets/icons/et_summon_frostfire.png",
      "helmetId": "et_crown_frost",
      "helmetName": "Vương Miện Băng Tuyết",
      "helmetIcon": "assets/icons/et_crown_frost.png",
      "weaponId": "et_greatsword_endless",
      "weaponName": "Đại Kiếm Vô Tận Lữ Khách",
      "weaponIcon": "assets/icons/et_greatsword_endless.png",
      "isWorldBoss": false,
      "dungeonStructures": [
        "Nether (Incendium Forbidden Castle, Nether Fortress)"
      ],
      "skills": [
        "Giao Hòa Băng Hỏa (Băng + Lửa AOE)"
      ],
      "expDrop": 1100,
      "drops": [
        {
          "type": "vanilla",
          "itemId": "netherite_ingot",
          "name": "Netherite Ingot",
          "amount": "1",
          "chancePct": 65
        },
        {
          "type": "vanilla",
          "itemId": "diamond",
          "name": "Diamond",
          "amount": "6-10",
          "chancePct": 100
        },
        {
          "type": "custom",
          "itemId": "et_upgrade_stone",
          "name": "Đá Tinh Luyện Dị Giới",
          "icon": "assets/icons/et_upgrade_stone.png",
          "amount": 10,
          "chancePct": 100
        }
      ]
    },
    {
      "id": "ET_EndlessOverlord",
      "name": "Chúa Tể Vô Tận",
      "vanillaBase": "WITHER_SKELETON",
      "hp": 2400,
      "damage": 28,
      "armor": 18,
      "scale": 1.85,
      "element": "DARKNESS",
      "summonItemId": "et_summon_overlord",
      "summonIcon": "assets/icons/et_summon_overlord.png",
      "helmetId": "et_crown_overlord",
      "helmetName": "Vương Miện Chúa Tể Vô Tận",
      "helmetIcon": "assets/icons/et_crown_overlord.png",
      "weaponId": "et_greatsword_endless",
      "weaponName": "Đại Kiếm Vô Tận Lữ Khách",
      "weaponIcon": "assets/icons/et_greatsword_endless.png",
      "isWorldBoss": false,
      "dungeonStructures": [
        "Chỉ triệu hồi qua Ấn Ký Chương V hoặc lệnh Admin"
      ],
      "skills": [
        "Sóng Âm Viễn Cổ (Xuyên giáp + Mù Tối)",
        "Phase 2 (<65% HP): Hư Không Thức Tỉnh (Gọi 3 Bóng Ma Hư Vô)",
        "Phase 3 (<30% HP): Tinh Vân Hủy Diệt (Sét liên hoàn + Hồi HP)"
      ],
      "expDrop": 2500,
      "drops": [
        {
          "type": "vanilla",
          "itemId": "nether_star",
          "name": "Nether Star",
          "amount": "1",
          "chancePct": 100
        },
        {
          "type": "vanilla",
          "itemId": "netherite_ingot",
          "name": "Netherite Ingot",
          "amount": "2-3",
          "chancePct": 100
        },
        {
          "type": "vanilla",
          "itemId": "enchanted_golden_apple",
          "name": "Enchanted Golden Apple",
          "amount": "2",
          "chancePct": 100
        },
        {
          "type": "custom",
          "itemId": "et_coin",
          "name": "Xu Lữ Khách",
          "icon": "assets/icons/et_coin.png",
          "amount": 15,
          "chancePct": 100
        },
        {
          "type": "custom",
          "itemId": "et_upgrade_stone",
          "name": "Đá Tinh Luyện Dị Giới",
          "icon": "assets/icons/et_upgrade_stone.png",
          "amount": 15,
          "chancePct": 100
        },
        {
          "type": "custom",
          "itemId": "et_emblem_endless",
          "name": "Huy Hiệu Vô Tận",
          "icon": "assets/icons/et_emblem_endless.png",
          "amount": 1,
          "chancePct": 35
        },
        {
          "type": "custom",
          "itemId": "et_hat_demon_horns",
          "name": "Sừng Ác Quỷ Vô Tận",
          "icon": "assets/icons/et_hat_demon_horns.png",
          "amount": 1,
          "chancePct": 50
        }
      ]
    },
    {
      "id": "ET_HoneyQueen",
      "name": "Ong Chúa Mật Ngọt",
      "vanillaBase": "BEE",
      "hp": 480,
      "damage": 12,
      "armor": 6,
      "scale": 2.6,
      "element": "FIRE",
      "summonItemId": "et_summon_honeyqueen",
      "summonIcon": "assets/icons/et_summon_honeyqueen.png",
      "helmetId": "et_crown_honey",
      "helmetName": "Vương Miện Ong Chúa",
      "helmetIcon": "assets/icons/et_crown_honey.png",
      "weaponId": "",
      "weaponName": "",
      "weaponIcon": "",
      "isWorldBoss": true,
      "dungeonStructures": [
        "Công trình Overworld"
      ],
      "skills": [
        "Bầy Ong Hộ Vệ (Gọi Ong Hộ Vệ + Độc/Chậm)"
      ],
      "expDrop": 260,
      "drops": [
        {
          "type": "vanilla",
          "itemId": "honeycomb",
          "name": "Honeycomb",
          "amount": "6-12",
          "chancePct": 100
        },
        {
          "type": "vanilla",
          "itemId": "honey_bottle",
          "name": "Honey Bottle",
          "amount": "3-6",
          "chancePct": 100
        },
        {
          "type": "custom",
          "itemId": "et_honey_cake",
          "name": "Bánh Mật Ngọt",
          "icon": "assets/icons/et_honey_cake.png",
          "amount": 3,
          "chancePct": 100
        },
        {
          "type": "custom",
          "itemId": "et_upgrade_stone",
          "name": "Đá Tinh Luyện Dị Giới",
          "icon": "assets/icons/et_upgrade_stone.png",
          "amount": 3,
          "chancePct": 100
        },
        {
          "type": "custom",
          "itemId": "et_amulet_vitality",
          "name": "Dây Chuyền Sinh Lực",
          "icon": "assets/icons/et_amulet_vitality.png",
          "amount": 1,
          "chancePct": 25
        }
      ]
    },
    {
      "id": "ET_CellWarden",
      "name": "Cai Ngục Tế Bào",
      "vanillaBase": "VINDICATOR",
      "hp": 680,
      "damage": 16,
      "armor": 10,
      "scale": 1.45,
      "element": "DARKNESS",
      "summonItemId": "et_summon_cellwarden",
      "summonIcon": "assets/icons/et_summon_cellwarden.png",
      "helmetId": "et_mask_echo",
      "helmetName": "Mặt Nạ Tử Thần Viễn Cổ",
      "helmetIcon": "assets/icons/et_mask_echo.png",
      "weaponId": "et_scythe_reaper",
      "weaponName": "Lưỡi Hái Tử Thần Hel",
      "weaponIcon": "assets/icons/et_scythe_reaper.png",
      "isWorldBoss": true,
      "dungeonStructures": [
        "Mansion Overhaul / Illager Manor / Lone Citadel / Prison"
      ],
      "skills": [
        "Xích Giam Ngục (Kéo tù nhân vào tâm nổ + gọi Tù Nhân)"
      ],
      "expDrop": 420,
      "drops": [
        {
          "type": "vanilla",
          "itemId": "iron_ingot",
          "name": "Iron Ingot",
          "amount": "8-14",
          "chancePct": 100
        },
        {
          "type": "vanilla",
          "itemId": "diamond",
          "name": "Diamond",
          "amount": "3-5",
          "chancePct": 100
        },
        {
          "type": "custom",
          "itemId": "et_upgrade_stone",
          "name": "Đá Tinh Luyện Dị Giới",
          "icon": "assets/icons/et_upgrade_stone.png",
          "amount": 4,
          "chancePct": 100
        },
        {
          "type": "custom",
          "itemId": "et_ring_vampiric",
          "name": "Nhẫn Huyết Nguyệt",
          "icon": "assets/icons/et_ring_vampiric.png",
          "amount": 1,
          "chancePct": 25
        },
        {
          "type": "custom",
          "itemId": "et_spellbook_void",
          "name": "Sách Phép: Hư Không",
          "icon": "assets/icons/et_spellbook_void.png",
          "amount": 1,
          "chancePct": 20
        },
        {
          "type": "custom",
          "itemId": "et_scythe_reaper",
          "name": "Lưỡi Hái Tử Thần Hel",
          "icon": "assets/icons/et_scythe_reaper.png",
          "amount": 1,
          "chancePct": 35
        }
      ]
    },
    {
      "id": "ET_StarlightGolem",
      "name": "Vệ Binh Tinh Tú",
      "vanillaBase": "IRON_GOLEM",
      "hp": 1450,
      "damage": 22,
      "armor": 14,
      "scale": 1.65,
      "element": "WIND",
      "summonItemId": "et_summon_starlight",
      "summonIcon": "assets/icons/et_summon_starlight.png",
      "helmetId": "et_crown_starlight",
      "helmetName": "Vương Miện Tinh Tú",
      "helmetIcon": "assets/icons/et_crown_starlight.png",
      "weaponId": "et_hammer_mjolnir",
      "weaponName": "Thần Chùy Mjolnir",
      "weaponIcon": "assets/icons/et_hammer_mjolnir.png",
      "isWorldBoss": true,
      "dungeonStructures": [
        "The End (End Castle, Structory End Tower)"
      ],
      "skills": [
        "Tia Sáng Tinh Tú (Kéo mục tiêu + Sát thương xuyên giáp)"
      ],
      "expDrop": 1000,
      "drops": [
        {
          "type": "vanilla",
          "itemId": "amethyst_shard",
          "name": "Amethyst Shard",
          "amount": "8-16",
          "chancePct": 100
        },
        {
          "type": "vanilla",
          "itemId": "netherite_scrap",
          "name": "Netherite Scrap",
          "amount": "1-2",
          "chancePct": 100
        },
        {
          "type": "custom",
          "itemId": "et_upgrade_stone",
          "name": "Đá Tinh Luyện Dị Giới",
          "icon": "assets/icons/et_upgrade_stone.png",
          "amount": 8,
          "chancePct": 100
        },
        {
          "type": "custom",
          "itemId": "et_coin",
          "name": "Xu Lữ Khách",
          "icon": "assets/icons/et_coin.png",
          "amount": 8,
          "chancePct": 100
        },
        {
          "type": "custom",
          "itemId": "et_spellbook_holy",
          "name": "Sách Phép: Thánh Quang",
          "icon": "assets/icons/et_spellbook_holy.png",
          "amount": 1,
          "chancePct": 30
        },
        {
          "type": "custom",
          "itemId": "et_hammer_mjolnir",
          "name": "Thần Chùy Mjolnir",
          "icon": "assets/icons/et_hammer_mjolnir.png",
          "amount": 1,
          "chancePct": 35
        }
      ]
    },
    {
      "id": "ET_FrostDragon",
      "name": "Băng Long Viễn Cổ",
      "vanillaBase": "PHANTOM",
      "hp": 1200,
      "damage": 20,
      "armor": 12,
      "scale": 2.0,
      "element": "WATER",
      "summonItemId": "et_summon_frostdragon",
      "summonIcon": "assets/icons/et_summon_frostdragon.png",
      "helmetId": "et_crown_frost",
      "helmetName": "Vương Miện Băng Tuyết",
      "helmetIcon": "assets/icons/et_crown_frost.png",
      "weaponId": "et_trident_aegir",
      "weaponName": "Đinh Ba Hải Thần Aegir",
      "weaponIcon": "assets/icons/et_trident_aegir.png",
      "isWorldBoss": true,
      "dungeonStructures": [
        "Công trình băng tuyết (Ice / Cold / Snow)"
      ],
      "skills": [
        "Hơi Thở Băng Long (Bão tuyết đóng băng diện rộng)"
      ],
      "expDrop": 850,
      "drops": [
        {
          "type": "vanilla",
          "itemId": "blue_ice",
          "name": "Blue Ice",
          "amount": "8-16",
          "chancePct": 100
        },
        {
          "type": "vanilla",
          "itemId": "diamond",
          "name": "Diamond",
          "amount": "4-8",
          "chancePct": 100
        },
        {
          "type": "custom",
          "itemId": "et_upgrade_stone",
          "name": "Đá Tinh Luyện Dị Giới",
          "icon": "assets/icons/et_upgrade_stone.png",
          "amount": 6,
          "chancePct": 100
        },
        {
          "type": "custom",
          "itemId": "et_spellbook_frost",
          "name": "Sách Phép: Băng Hàn",
          "icon": "assets/icons/et_spellbook_frost.png",
          "amount": 1,
          "chancePct": 30
        },
        {
          "type": "custom",
          "itemId": "et_trident_aegir",
          "name": "Đinh Ba Hải Thần Aegir",
          "icon": "assets/icons/et_trident_aegir.png",
          "amount": 1,
          "chancePct": 35
        }
      ]
    },
    {
      "id": "ET_FireDragon",
      "name": "Hỏa Long Luyện Ngục",
      "vanillaBase": "BLAZE",
      "hp": 1350,
      "damage": 22,
      "armor": 12,
      "scale": 1.75,
      "element": "FIRE",
      "summonItemId": "et_summon_firedragon",
      "summonIcon": "assets/icons/et_summon_firedragon.png",
      "helmetId": "et_crown_overlord",
      "helmetName": "Vương Miện Chúa Tể Vô Tận",
      "helmetIcon": "assets/icons/et_crown_overlord.png",
      "weaponId": "et_greatsword_surtr",
      "weaponName": "Hỏa Kiếm Surtr Luyện Ngục",
      "weaponIcon": "assets/icons/et_greatsword_surtr.png",
      "isWorldBoss": true,
      "dungeonStructures": [
        "Nether (Incendium Forbidden Castle, Sanctum, Nether Fortress)"
      ],
      "skills": [
        "Hơi Thở Luyện Ngục (Bùng nổ lửa thiêu đốt)"
      ],
      "expDrop": 950,
      "drops": [
        {
          "type": "vanilla",
          "itemId": "blaze_rod",
          "name": "Blaze Rod",
          "amount": "8-14",
          "chancePct": 100
        },
        {
          "type": "vanilla",
          "itemId": "magma_cream",
          "name": "Magma Cream",
          "amount": "6-10",
          "chancePct": 100
        },
        {
          "type": "custom",
          "itemId": "et_upgrade_stone",
          "name": "Đá Tinh Luyện Dị Giới",
          "icon": "assets/icons/et_upgrade_stone.png",
          "amount": 7,
          "chancePct": 100
        },
        {
          "type": "custom",
          "itemId": "et_spellbook_fire",
          "name": "Sách Phép: Hỏa Ngục",
          "icon": "assets/icons/et_spellbook_fire.png",
          "amount": 1,
          "chancePct": 30
        },
        {
          "type": "custom",
          "itemId": "et_greatsword_surtr",
          "name": "Hỏa Kiếm Surtr Luyện Ngục",
          "icon": "assets/icons/et_greatsword_surtr.png",
          "amount": 1,
          "chancePct": 35
        }
      ]
    },
    {
      "id": "ET_KingSlime",
      "name": "Vua Slime Hội Lưu",
      "vanillaBase": "SLIME",
      "hp": 720,
      "damage": 14,
      "armor": 8,
      "scale": 1.25,
      "element": "WATER",
      "summonItemId": "et_summon_kingslime",
      "summonIcon": "assets/icons/et_summon_kingslime.png",
      "helmetId": "et_crown_slime",
      "helmetName": "Vương Miện Vua Slime",
      "helmetIcon": "assets/icons/et_crown_slime.png",
      "weaponId": "",
      "weaponName": "",
      "weaponIcon": "",
      "isWorldBoss": true,
      "dungeonStructures": [
        "Mage Complex / Công trình Overworld"
      ],
      "skills": [
        "Vua Slime Nhảy Đè (Đập AOE + tách Slime Hộ Vệ)"
      ],
      "expDrop": 450,
      "drops": [
        {
          "type": "vanilla",
          "itemId": "slime_ball",
          "name": "Slime Ball",
          "amount": "10-18",
          "chancePct": 100
        },
        {
          "type": "vanilla",
          "itemId": "diamond",
          "name": "Diamond",
          "amount": "2-4",
          "chancePct": 100
        },
        {
          "type": "custom",
          "itemId": "et_upgrade_stone",
          "name": "Đá Tinh Luyện Dị Giới",
          "icon": "assets/icons/et_upgrade_stone.png",
          "amount": 4,
          "chancePct": 100
        },
        {
          "type": "custom",
          "itemId": "et_crown_slime",
          "name": "Vương Miện Vua Slime",
          "icon": "assets/icons/et_crown_slime.png",
          "amount": 1,
          "chancePct": 40
        },
        {
          "type": "custom",
          "itemId": "et_backpack",
          "name": "Ba Lô Vô Tận Lữ Khách",
          "icon": "assets/icons/et_backpack.png",
          "amount": 1,
          "chancePct": 35
        }
      ]
    },
    {
      "id": "ET_Wroughtnaut",
      "name": "Thiết Giáp Cổ Đại",
      "vanillaBase": "IRON_GOLEM",
      "hp": 1150,
      "damage": 20,
      "armor": 16,
      "scale": 1.6,
      "element": "EARTH",
      "summonItemId": "et_summon_wroughtnaut",
      "summonIcon": "assets/icons/et_summon_wroughtnaut.png",
      "helmetId": "et_mask_echo",
      "helmetName": "Mặt Nạ Tử Thần Viễn Cổ",
      "helmetIcon": "assets/icons/et_mask_echo.png",
      "weaponId": "et_gauntlet_titan",
      "weaponName": "Thiết Quyền Titan",
      "weaponIcon": "assets/icons/et_gauntlet_titan.png",
      "isWorldBoss": true,
      "dungeonStructures": [
        "Underground Dungeon / Lone Citadel / Đền Cổ / Monument"
      ],
      "skills": [
        "ET_Skill_WroughtnautSlam"
      ],
      "expDrop": 780,
      "drops": [
        {
          "type": "vanilla",
          "itemId": "iron_block",
          "name": "Iron Block",
          "amount": "2-4",
          "chancePct": 100
        },
        {
          "type": "vanilla",
          "itemId": "netherite_scrap",
          "name": "Netherite Scrap",
          "amount": "1-2",
          "chancePct": 100
        },
        {
          "type": "custom",
          "itemId": "et_upgrade_stone",
          "name": "Đá Tinh Luyện Dị Giới",
          "icon": "assets/icons/et_upgrade_stone.png",
          "amount": 7,
          "chancePct": 100
        },
        {
          "type": "custom",
          "itemId": "et_gauntlet_titan",
          "name": "Thiết Quyền Titan",
          "icon": "assets/icons/et_gauntlet_titan.png",
          "amount": 1,
          "chancePct": 45
        }
      ]
    },
    {
      "id": "ET_PumpkinLord",
      "name": "Lãnh Chúa Bí Ngô",
      "vanillaBase": "WITHER_SKELETON",
      "hp": 980,
      "damage": 18,
      "armor": 12,
      "scale": 1.5,
      "element": "DARKNESS",
      "summonItemId": "et_summon_pumpkinlord",
      "summonIcon": "assets/icons/et_summon_pumpkinlord.png",
      "helmetId": "et_hat_demon_horns",
      "helmetName": "Sừng Ác Quỷ Vô Tận",
      "helmetIcon": "assets/icons/et_hat_demon_horns.png",
      "weaponId": "et_scythe_reaper",
      "weaponName": "Lưỡi Hái Tử Thần Hel",
      "weaponIcon": "assets/icons/et_scythe_reaper.png",
      "isWorldBoss": true,
      "dungeonStructures": [
        "Nether Sanctum / Lâu đài Mansion & Manor"
      ],
      "skills": [
        "ET_Skill_PumpkinBarrage"
      ],
      "expDrop": 700,
      "drops": [
        {
          "type": "vanilla",
          "itemId": "pumpkin_pie",
          "name": "Pumpkin Pie",
          "amount": "4-8",
          "chancePct": 100
        },
        {
          "type": "vanilla",
          "itemId": "blaze_rod",
          "name": "Blaze Rod",
          "amount": "4-8",
          "chancePct": 100
        },
        {
          "type": "custom",
          "itemId": "et_upgrade_stone",
          "name": "Đá Tinh Luyện Dị Giới",
          "icon": "assets/icons/et_upgrade_stone.png",
          "amount": 6,
          "chancePct": 100
        },
        {
          "type": "custom",
          "itemId": "et_scythe_reaper",
          "name": "Lưỡi Hái Tử Thần Hel",
          "icon": "assets/icons/et_scythe_reaper.png",
          "amount": 1,
          "chancePct": 40
        }
      ]
    }
  ],
  "items": [
    {
      "id": "et_blade_origin",
      "name": "Kiếm Khởi Nguyên Lữ Khách",
      "category": "Vũ Khí & Khiên 3D",
      "sourceFile": "endlesstraveler_weapons.yml",
      "material": "IRON_SWORD",
      "lore": [
        "Thánh kiếm cổ Sekhmet dành cho người bước vào Vô Tận Giới.",
        "Chương I: Khởi Đầu Hành Trình",
        "✦ Model 3D Cao Cấp",
        "▸ Chuột phải: Không có kỹ năng chủ động"
      ],
      "icon": "assets/icons/et_blade_origin.png",
      "is3d": true,
      "attributes": [
        {
          "attribute": "ATTACK_DAMAGE",
          "amount": 7.5,
          "slot": "HAND"
        }
      ],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [
        {
          "chapterId": "ch1_origin",
          "chapterTitle": "Chương I: 《Bước Chân Khởi Đầu》",
          "questTitle": "Thu Thập Gỗ Khởi Đầu",
          "amount": 1
        }
      ],
      "shop": null
    },
    {
      "id": "et_blade_twilight",
      "name": "Kiếm Huyết Nguyệt Mộ Quang",
      "category": "Vũ Khí & Khiên 3D",
      "sourceFile": "endlesstraveler_weapons.yml",
      "material": "DIAMOND_SWORD",
      "lore": [
        "Rèn từ nanh Xà Vương và huyết ngọc rừng hoàng hôn.",
        "Chương II: Rừng Mộ Quang",
        "✦ Model 3D Cao Cấp",
        "▸ Chuột phải: Trảm Mộ Quang (25 Mana | 4s)",
        "Phóng sóng kiếm bóng tối gây sát thương & làm chậm."
      ],
      "icon": "assets/icons/et_blade_twilight.png",
      "is3d": true,
      "attributes": [
        {
          "attribute": "ATTACK_DAMAGE",
          "amount": 10.0,
          "slot": "HAND"
        }
      ],
      "weaponSkill": {
        "key": "twilight_slash",
        "mana": 25,
        "cooldown": 4,
        "effect": "Phóng 10 đợt sóng kiếm bóng tối tầm 9 block, gây 9.0 ST phép + Chậm II (3s)."
      },
      "accessory": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [
        {
          "chapterId": "ch2_twilight",
          "chapterTitle": "Chương II: 《Rừng Mộ Quang》",
          "questTitle": "Boss: Xà Vương Mộ Quang",
          "amount": 1
        }
      ],
      "shop": {
        "amount": 1,
        "buyVault": 2500.0,
        "buyCoins": 8,
        "sellVault": 500.0
      }
    },
    {
      "id": "et_staff_lich",
      "name": "Quyền Trượng Bất Tử",
      "category": "Vũ Khí & Khiên 3D",
      "sourceFile": "endlesstraveler_weapons.yml",
      "material": "BLAZE_ROD",
      "lore": [
        "Cây trượng tà thuật của Pháp Sư Bất Tử.",
        "Chương II: Rừng Mộ Quang",
        "✦ Model 3D Cao Cấp",
        "▸ Chuột phải: Hỏa Cầu Tử Linh (30 Mana | 3s)",
        "Bắn cầu lửa linh hồn phát nổ khi chạm mục tiêu."
      ],
      "icon": "assets/icons/et_staff_lich.png",
      "is3d": true,
      "attributes": [],
      "weaponSkill": {
        "key": "lich_firebolt",
        "mana": 30,
        "cooldown": 3,
        "effect": "Bắn Hỏa Cầu Tử Linh tầm xa gây nổ nhẹ (không phá block)."
      },
      "accessory": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [
        {
          "chapterId": "ch2_twilight",
          "chapterTitle": "Chương II: 《Rừng Mộ Quang》",
          "questTitle": "Boss: Pháp Sư Bất Tử",
          "amount": 1
        }
      ],
      "shop": {
        "amount": 1,
        "buyVault": 3200.0,
        "buyCoins": 10,
        "sellVault": 600.0
      }
    },
    {
      "id": "et_staff_frost",
      "name": "Trượng Băng Tuyết Nữ Hoàng",
      "category": "Vũ Khí & Khiên 3D",
      "sourceFile": "endlesstraveler_weapons.yml",
      "material": "DIAMOND_HOE",
      "lore": [
        "Ngưng tụ giá rét vĩnh cửu của Cung Điện Băng.",
        "Chương II: Rừng Mộ Quang",
        "✦ Model 3D Phát Sáng",
        "▸ Chuột phải: Bão Tuyết Đóng Băng (35 Mana | 5s)",
        "Đóng băng và gây sát thương mọi kẻ địch xung quanh."
      ],
      "icon": "assets/icons/et_staff_frost.png",
      "is3d": true,
      "attributes": [],
      "weaponSkill": {
        "key": "frost_nova",
        "mana": 35,
        "cooldown": 5,
        "effect": "Bùng nổ vòng băng bán kính 6 block, gây 11.0 ST phép + Chậm III (5s)."
      },
      "accessory": null,
      "soulbound": false,
      "droppedBy": [
        {
          "bossId": "ET_SnowQueen",
          "bossName": "Nữ Hoàng Băng Tuyết",
          "chancePct": 25,
          "amount": 1
        }
      ],
      "questRewards": [],
      "shop": {
        "amount": 1,
        "buyVault": 3500.0,
        "buyCoins": 10,
        "sellVault": 650.0
      }
    },
    {
      "id": "et_blade_echo",
      "name": "Đại Kiếm Vực Thẳm Viễn Cổ",
      "category": "Vũ Khí & Khiên 3D",
      "sourceFile": "endlesstraveler_weapons.yml",
      "material": "NETHERITE_SWORD",
      "lore": [
        "Rung động bởi tiếng vọng từ Vườn Địa Hạ.",
        "Chương III: Vườn Địa Hạ & Viễn Cổ",
        "✦ Model 3D Phát Sáng",
        "▸ Chuột phải: Sóng Âm Hủy Diệt (40 Mana | 5s)",
        "Phóng xung kích sculk xuyên qua mục tiêu."
      ],
      "icon": "assets/icons/et_blade_echo.png",
      "is3d": true,
      "attributes": [
        {
          "attribute": "ATTACK_DAMAGE",
          "amount": 12.5,
          "slot": "HAND"
        }
      ],
      "weaponSkill": {
        "key": "sonic_echo",
        "mana": 40,
        "cooldown": 5,
        "effect": "Phóng sóng âm Sculk xuyên thẳng 14 block, gây 13.5 ST phép + Yếu I (4s)."
      },
      "accessory": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [
        {
          "chapterId": "ch3_undergarden",
          "chapterTitle": "Chương III: 《Vườn Địa Hạ & Viễn Cổ》",
          "questTitle": "Boss: Tiếng Vọng Viễn Cổ",
          "amount": 1
        }
      ],
      "shop": {
        "amount": 1,
        "buyVault": 5500.0,
        "buyCoins": 15,
        "sellVault": 1000.0
      }
    },
    {
      "id": "et_spear_valkyrie",
      "name": "Thương Thần Valkyrie",
      "category": "Vũ Khí & Khiên 3D",
      "sourceFile": "endlesstraveler_weapons.yml",
      "material": "TRIDENT",
      "lore": [
        "Ngọn thương thánh giáng sét từ đỉnh Thiên Cảnh.",
        "Chương IV: Không Vực Thiên Cảnh",
        "✦ Model 3D Cao Cấp",
        "▸ Chuột phải: Thiên Lôi Giáng Thế (45 Mana | 6s)",
        "Triệu hồi sét đánh xuống điểm nhìn."
      ],
      "icon": "assets/icons/et_spear_valkyrie.png",
      "is3d": true,
      "attributes": [
        {
          "attribute": "ATTACK_DAMAGE",
          "amount": 14.0,
          "slot": "HAND"
        }
      ],
      "weaponSkill": {
        "key": "valkyrie_lightning",
        "mana": 45,
        "cooldown": 6,
        "effect": "Giáng Thiên Lôi tại điểm nhìn (tầm 28 block), gây 16.0 ST phép AOE 4.5 block."
      },
      "accessory": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [
        {
          "chapterId": "ch4_aether",
          "chapterTitle": "Chương IV: 《Không Vực Thiên Cảnh》",
          "questTitle": "Boss: Nữ Thần Valkyrie",
          "amount": 1
        }
      ],
      "shop": {
        "amount": 1,
        "buyVault": 7500.0,
        "buyCoins": 20,
        "sellVault": 1400.0
      }
    },
    {
      "id": "et_greatsword_endless",
      "name": "Đại Kiếm Vô Tận Lữ Khách",
      "category": "Vũ Khí & Khiên 3D",
      "sourceFile": "endlesstraveler_weapons.yml",
      "material": "NETHERITE_SWORD",
      "lore": [
        "Thánh kiếm tối thượng kết tinh từ 5 Dị Giới.",
        "Chương V: Hư Vô Chi Địa",
        "✦ Model 3D Cao Cấp",
        "▸ Chuột phải: Vô Tận Tinh Vân (60 Mana | 8s)",
        "Bùng nổ tinh cầu xung quanh, hồi máu & thiêu đốt kẻ thù."
      ],
      "icon": "assets/icons/et_greatsword_endless.png",
      "is3d": true,
      "attributes": [
        {
          "attribute": "ATTACK_DAMAGE",
          "amount": 17.0,
          "slot": "HAND"
        }
      ],
      "weaponSkill": {
        "key": "endless_cataclysm",
        "mana": 60,
        "cooldown": 8,
        "effect": "Bùng nổ tinh vân bán kính 7.5 block gây 22.0 ST phép + Héo Mòn II (4s) + tự Hồi Phục II (5s)."
      },
      "accessory": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [
        {
          "chapterId": "ch5_cataclysm",
          "chapterTitle": "Chương V: 《Hư Vô Chi Địa》",
          "questTitle": "Trùm Cuối: Chúa Tể Vô Tận",
          "amount": 1
        }
      ],
      "shop": null
    },
    {
      "id": "et_shield_aether",
      "name": "Khiên Thánh Thiên Cảnh",
      "category": "Vũ Khí & Khiên 3D",
      "sourceFile": "endlesstraveler_weapons.yml",
      "material": "SHIELD",
      "lore": [
        "Bảo vật phòng ngự của Chiến Binh Thiên Giới.",
        "Chương IV: Không Vực Thiên Cảnh",
        "✦ Model 3D Cao Cấp"
      ],
      "icon": "assets/icons/et_shield_aether.png",
      "is3d": true,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [
        {
          "chapterId": "ch4_aether",
          "chapterTitle": "Chương IV: 《Không Vực Thiên Cảnh》",
          "questTitle": "Boss: Thái Dương Thần",
          "amount": 1
        }
      ],
      "shop": null
    },
    {
      "id": "et_scythe_reaper",
      "name": "Lưỡi Hái Tử Thần Hel",
      "category": "Vũ Khí & Khiên 3D",
      "sourceFile": "endlesstraveler_weapons.yml",
      "material": "NETHERITE_HOE",
      "lore": [
        "Vũ khí gặt linh hồn từ Hầm Ngục Tế Bào.",
        "✦ Model 3D Cao Cấp",
        "▸ Chuột phải: Huyết Trảm Xoáy (35 Mana | 5s)",
        "Quét vòng xoáy héo mòn AOE và hồi +4 HP."
      ],
      "icon": "assets/icons/et_scythe_reaper.png",
      "is3d": true,
      "attributes": [
        {
          "attribute": "ATTACK_DAMAGE",
          "amount": 14.5,
          "slot": "HAND"
        }
      ],
      "weaponSkill": {
        "key": "reaper_whirl",
        "mana": 35,
        "cooldown": 5,
        "effect": "Chém xoáy tử thần bán kính 5 block gây 14.0 ST phép + Héo Mòn II (4s) + hồi +4.0 HP."
      },
      "accessory": null,
      "soulbound": false,
      "droppedBy": [
        {
          "bossId": "ET_CellWarden",
          "bossName": "Cai Ngục Tế Bào",
          "chancePct": 35,
          "amount": 1
        },
        {
          "bossId": "ET_PumpkinLord",
          "bossName": "Lãnh Chúa Bí Ngô",
          "chancePct": 40,
          "amount": 1
        }
      ],
      "questRewards": [],
      "shop": {
        "amount": 1,
        "buyVault": 4800.0,
        "buyCoins": 14,
        "sellVault": 950.0
      }
    },
    {
      "id": "et_greatsword_surtr",
      "name": "Hỏa Kiếm Surtr Luyện Ngục",
      "category": "Vũ Khí & Khiên 3D",
      "sourceFile": "endlesstraveler_weapons.yml",
      "material": "NETHERITE_SWORD",
      "lore": [
        "Đại kiếm rực lửa của Hỏa Long Luyện Ngục.",
        "✦ Model 3D Cao Cấp",
        "▸ Chuột phải: Liệt Hỏa Phần Thiên (45 Mana | 6s)",
        "Phóng sóng lửa nổ tung và thiêu đốt kẻ địch."
      ],
      "icon": "assets/icons/et_greatsword_surtr.png",
      "is3d": true,
      "attributes": [
        {
          "attribute": "ATTACK_DAMAGE",
          "amount": 16.0,
          "slot": "HAND"
        }
      ],
      "weaponSkill": {
        "key": "surtr_inferno",
        "mana": 45,
        "cooldown": 6,
        "effect": "Phóng cột lửa 11 đợt gây 14.5 ST phép + thiêu đốt mục tiêu 4s."
      },
      "accessory": null,
      "soulbound": false,
      "droppedBy": [
        {
          "bossId": "ET_FireDragon",
          "bossName": "Hỏa Long Luyện Ngục",
          "chancePct": 35,
          "amount": 1
        }
      ],
      "questRewards": [],
      "shop": {
        "amount": 1,
        "buyVault": 6200.0,
        "buyCoins": 17,
        "sellVault": 1200.0
      }
    },
    {
      "id": "et_trident_aegir",
      "name": "Đinh Ba Hải Thần Aegir",
      "category": "Vũ Khí & Khiên 3D",
      "sourceFile": "endlesstraveler_weapons.yml",
      "material": "TRIDENT",
      "lore": [
        "Thần khí băng giá của Băng Long Viễn Cổ.",
        "✦ Model 3D Cao Cấp",
        "▸ Chuột phải: Băng Hải Cuồng Lưu (40 Mana | 5s)",
        "Kéo kẻ thù lại gần và đóng băng nặng."
      ],
      "icon": "assets/icons/et_trident_aegir.png",
      "is3d": true,
      "attributes": [
        {
          "attribute": "ATTACK_DAMAGE",
          "amount": 14.5,
          "slot": "HAND"
        }
      ],
      "weaponSkill": {
        "key": "aegir_maelstrom",
        "mana": 40,
        "cooldown": 5,
        "effect": "Tạo xoáy nước bán kính 6.5 block hút quái lại tâm, gây 13.5 ST phép + Chậm III (5s)."
      },
      "accessory": null,
      "soulbound": false,
      "droppedBy": [
        {
          "bossId": "ET_FrostDragon",
          "bossName": "Băng Long Viễn Cổ",
          "chancePct": 35,
          "amount": 1
        }
      ],
      "questRewards": [],
      "shop": {
        "amount": 1,
        "buyVault": 5200.0,
        "buyCoins": 15,
        "sellVault": 1000.0
      }
    },
    {
      "id": "et_hammer_mjolnir",
      "name": "Thần Chùy Mjolnir",
      "category": "Vũ Khí & Khiên 3D",
      "sourceFile": "endlesstraveler_weapons.yml",
      "material": "MACE",
      "lore": [
        "Cây búa sấm sét của Vệ Binh Tinh Tú.",
        "✦ Model 3D Cao Cấp",
        "▸ Chuột phải: Lôi Thần Phán Quyết (45 Mana | 6s)",
        "Giáng sấm sét liên hoàn AOE và hất văng kẻ địch."
      ],
      "icon": "assets/icons/et_hammer_mjolnir.png",
      "is3d": true,
      "attributes": [
        {
          "attribute": "ATTACK_DAMAGE",
          "amount": 15.0,
          "slot": "HAND"
        }
      ],
      "weaponSkill": {
        "key": "mjolnir_thunder",
        "mana": 45,
        "cooldown": 6,
        "effect": "Đánh sét liên hoàn mọi kẻ địch trong bán kính 7.5 block, gây 16.0 ST phép + hất văng."
      },
      "accessory": null,
      "soulbound": false,
      "droppedBy": [
        {
          "bossId": "ET_StarlightGolem",
          "bossName": "Vệ Binh Tinh Tú",
          "chancePct": 35,
          "amount": 1
        }
      ],
      "questRewards": [],
      "shop": {
        "amount": 1,
        "buyVault": 5800.0,
        "buyCoins": 16,
        "sellVault": 1100.0
      }
    },
    {
      "id": "et_dagger_shadow",
      "name": "Đoản Đao Hắc Ám",
      "category": "Vũ Khí & Khiên 3D",
      "sourceFile": "endlesstraveler_weapons.yml",
      "material": "DIAMOND_SWORD",
      "lore": [
        "Lưỡi dao của thích khách bóng đêm.",
        "✦ Model 3D Cao Cấp",
        "▸ Chuột phải: Ảnh Bộ Đột Kích (25 Mana | 4s)",
        "Lướt tới trước, ẩn thân 2s và chém chí mạng."
      ],
      "icon": "assets/icons/et_dagger_shadow.png",
      "is3d": true,
      "attributes": [
        {
          "attribute": "ATTACK_DAMAGE",
          "amount": 9.5,
          "slot": "HAND"
        }
      ],
      "weaponSkill": {
        "key": "shadow_ambush",
        "mana": 25,
        "cooldown": 4,
        "effect": "Lướt tốc độ cao về trước, tàng hình 2s và chém 12.0 ST phép xung quanh."
      },
      "accessory": null,
      "soulbound": false,
      "droppedBy": [
        {
          "bossId": "ET_TwilightLich",
          "bossName": "Pháp Sư Bất Tử",
          "chancePct": 25,
          "amount": 1
        },
        {
          "bossId": "ET_AncientEcho",
          "bossName": "Tiếng Vọng Viễn Cổ",
          "chancePct": 35,
          "amount": 1
        }
      ],
      "questRewards": [],
      "shop": {
        "amount": 1,
        "buyVault": 2400.0,
        "buyCoins": 7,
        "sellVault": 450.0
      }
    },
    {
      "id": "et_staff_snake",
      "name": "Trượng Hắc Xà Jormungandr",
      "category": "Vũ Khí & Khiên 3D",
      "sourceFile": "endlesstraveler_weapons.yml",
      "material": "BLAZE_ROD",
      "lore": [
        "Trượng độc xà chạm khắc từ Xà Vương Mộ Quang.",
        "✦ Model 3D Cao Cấp",
        "▸ Chuột phải: Độc Xà Phun Trào (30 Mana | 4s)",
        "Phóng sóng độc gây Trúng Độc II trên đường thẳng."
      ],
      "icon": "assets/icons/et_staff_snake.png",
      "is3d": true,
      "attributes": [],
      "weaponSkill": {
        "key": "snake_venom",
        "mana": 30,
        "cooldown": 4,
        "effect": "Phóng luồng độc 11 đợt gây 10.5 ST phép + Trúng Độc II (5s)."
      },
      "accessory": null,
      "soulbound": false,
      "droppedBy": [
        {
          "bossId": "ET_TwilightNaga",
          "bossName": "Xà Vương Mộ Quang",
          "chancePct": 30,
          "amount": 1
        }
      ],
      "questRewards": [],
      "shop": {
        "amount": 1,
        "buyVault": 3000.0,
        "buyCoins": 9,
        "sellVault": 580.0
      }
    },
    {
      "id": "et_gauntlet_titan",
      "name": "Thiết Quyền Titan",
      "category": "Vũ Khí & Khiên 3D",
      "sourceFile": "endlesstraveler_weapons.yml",
      "material": "NETHERITE_AXE",
      "lore": [
        "Găng tay khổng lồ của Thiết Giáp Cổ Đại.",
        "✦ Model 3D Cao Cấp",
        "▸ Chuột phải: Địa Chấn Khổng Lồ (35 Mana | 5s)",
        "Giậm đất tung hất mọi kẻ địch xung quanh."
      ],
      "icon": "assets/icons/et_gauntlet_titan.png",
      "is3d": true,
      "attributes": [
        {
          "attribute": "ATTACK_DAMAGE",
          "amount": 13.0,
          "slot": "HAND"
        }
      ],
      "weaponSkill": {
        "key": "titan_quake",
        "mana": 35,
        "cooldown": 5,
        "effect": "Giậm đất bán kính 6 block gây 14.5 ST phép + hất tung quái lên trời."
      },
      "accessory": null,
      "soulbound": false,
      "droppedBy": [
        {
          "bossId": "ET_ForestGuardian",
          "bossName": "Hộ Vệ Rừng Sâu",
          "chancePct": 25,
          "amount": 1
        },
        {
          "bossId": "ET_Wroughtnaut",
          "bossName": "Thiết Giáp Cổ Đại",
          "chancePct": 45,
          "amount": 1
        }
      ],
      "questRewards": [
        {
          "chapterId": "combat_confluence",
          "chapterTitle": "Hội Lưu Lai Thế: Tam Vương",
          "questTitle": "Boss: Thiết Giáp Cổ Đại",
          "amount": 1
        }
      ],
      "shop": {
        "amount": 1,
        "buyVault": 4500.0,
        "buyCoins": 12,
        "sellVault": 850.0
      }
    },
    {
      "id": "et_staff_anubis",
      "name": "Quyền Trượng Thần Anubis",
      "category": "Vũ Khí & Khiên 3D",
      "sourceFile": "endlesstraveler_weapons.yml",
      "material": "BLAZE_ROD",
      "lore": [
        "Thánh trượng sa mạc của Thái Dương Thần.",
        "✦ Model 3D Cao Cấp",
        "▸ Chuột phải: Ánh Sáng Sa Mạc (40 Mana | 6s)",
        "Chiếu tia năng lượng vàng hút sinh lực kẻ thù."
      ],
      "icon": "assets/icons/et_staff_anubis.png",
      "is3d": true,
      "attributes": [],
      "weaponSkill": {
        "key": "anubis_beam",
        "mana": 40,
        "cooldown": 6,
        "effect": "Chiếu tia ánh sáng 13 block gây 13.5 ST phép + Héo Mòn I + tự buff Hấp Thụ I (8s)."
      },
      "accessory": null,
      "soulbound": false,
      "droppedBy": [
        {
          "bossId": "ET_SunSpirit",
          "bossName": "Thái Dương Thần",
          "chancePct": 35,
          "amount": 1
        }
      ],
      "questRewards": [],
      "shop": {
        "amount": 1,
        "buyVault": 4600.0,
        "buyCoins": 13,
        "sellVault": 900.0
      }
    },
    {
      "id": "et_shield_medusa",
      "name": "Khiên Hóa Đá Medusa",
      "category": "Vũ Khí & Khiên 3D",
      "sourceFile": "endlesstraveler_weapons.yml",
      "material": "SHIELD",
      "lore": [
        "Chiếc khiên mang ánh nhìn hóa đá kẻ tấn công.",
        "✦ Model 3D Phát Sáng",
        "▸ Phản đòn khiên: Làm chậm cực nặng kẻ địch 4s!"
      ],
      "icon": "assets/icons/et_shield_medusa.png",
      "is3d": true,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [
        {
          "bossId": "ET_TwilightNaga",
          "bossName": "Xà Vương Mộ Quang",
          "chancePct": 20,
          "amount": 1
        }
      ],
      "questRewards": [],
      "shop": {
        "amount": 1,
        "buyVault": 3600.0,
        "buyCoins": 10,
        "sellVault": 700.0
      }
    },
    {
      "id": "et_spellbook_fire",
      "name": "Sách Phép: Hỏa Ngục",
      "category": "Sách Phép Cổ Đại",
      "sourceFile": "endlesstraveler_spellbooks.yml",
      "material": "ENCHANTED_BOOK",
      "lore": [
        "Tập hợp 3 bí thuật hệ Hỏa cổ xưa.",
        "▸ Shift + Chuột phải: Đổi phép",
        "▸ Chuột phải: Thi triển phép đang chọn",
        "▸ Phép đang chọn: Hỏa Cầu Liên Hoàn"
      ],
      "icon": "assets/icons/et_spellbook_fire.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [
        {
          "bossId": "ET_FireDragon",
          "bossName": "Hỏa Long Luyện Ngục",
          "chancePct": 30,
          "amount": 1
        }
      ],
      "questRewards": [
        {
          "chapterId": "ch2_twilight",
          "chapterTitle": "Chương II: 《Rừng Mộ Quang》",
          "questTitle": "Boss: Pháp Sư Bất Tử",
          "amount": 1
        }
      ],
      "shop": {
        "amount": 1,
        "buyVault": 2800.0,
        "buyCoins": 8,
        "sellVault": 500.0
      },
      "spells": [
        {
          "id": "fire_barrage",
          "name": "Hỏa Cầu Liên Hoàn",
          "mana": 22,
          "cooldown": 3,
          "desc": "Bắn 3 quả cầu lửa tỏa hình quạt về phía trước."
        },
        {
          "id": "fire_ring",
          "name": "Vòng Lửa Hủy Diệt",
          "mana": 35,
          "cooldown": 5,
          "desc": "Vòng lửa bán kính 5.5 block gây 11.0 ST phép + thiêu đốt."
        },
        {
          "id": "fire_meteor",
          "name": "Thiên Thạch Rực Cháy",
          "mana": 55,
          "cooldown": 8,
          "desc": "Thiên thạch rơi xuống điểm nhìn (tầm 26 block), gây 18.0 ST phép AOE 5 block + thiêu đốt."
        }
      ]
    },
    {
      "id": "et_spellbook_frost",
      "name": "Sách Phép: Băng Hàn",
      "category": "Sách Phép Cổ Đại",
      "sourceFile": "endlesstraveler_spellbooks.yml",
      "material": "ENCHANTED_BOOK",
      "lore": [
        "Tập hợp 3 bí thuật đóng băng của Nữ Hoàng Tuyết.",
        "▸ Shift + Chuột phải: Đổi phép",
        "▸ Chuột phải: Thi triển phép đang chọn",
        "▸ Phép đang chọn: Băng Thương"
      ],
      "icon": "assets/icons/et_spellbook_frost.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [
        {
          "bossId": "ET_FrostDragon",
          "bossName": "Băng Long Viễn Cổ",
          "chancePct": 30,
          "amount": 1
        }
      ],
      "questRewards": [
        {
          "chapterId": "combat_icefire",
          "chapterTitle": "Khúc Ca Băng Hỏa",
          "questTitle": "Săn Băng Long Viễn Cổ",
          "amount": 1
        }
      ],
      "shop": {
        "amount": 1,
        "buyVault": 2800.0,
        "buyCoins": 8,
        "sellVault": 500.0
      },
      "spells": [
        {
          "id": "frost_lance",
          "name": "Băng Thương",
          "mana": 20,
          "cooldown": 3,
          "desc": "Ngọn giáo băng dài 10.8 block gây 9.5 ST phép + Chậm II (4s)."
        },
        {
          "id": "frost_nova_book",
          "name": "Bão Tuyết Cực Hàn",
          "mana": 38,
          "cooldown": 6,
          "desc": "Bão tuyết bán kính 6.5 block gây 13.5 ST phép + Chậm III (6s)."
        },
        {
          "id": "frost_aegis",
          "name": "Giáp Băng Hộ Thân",
          "mana": 40,
          "cooldown": 9,
          "desc": "Tạo giáp băng bản thân: Hấp Thụ II/III (12s) + Kháng Cự I (10s)."
        }
      ]
    },
    {
      "id": "et_spellbook_lightning",
      "name": "Sách Phép: Thiên Lôi",
      "category": "Sách Phép Cổ Đại",
      "sourceFile": "endlesstraveler_spellbooks.yml",
      "material": "ENCHANTED_BOOK",
      "lore": [
        "Tập hợp 3 bí thuật sấm sét của Chiến Thần.",
        "▸ Shift + Chuột phải: Đổi phép",
        "▸ Chuột phải: Thi triển phép đang chọn",
        "▸ Phép đang chọn: Tia Sét Nhanh"
      ],
      "icon": "assets/icons/et_spellbook_lightning.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [
        {
          "chapterId": "ch4_aether",
          "chapterTitle": "Chương IV: 《Không Vực Thiên Cảnh》",
          "questTitle": "Boss: Nữ Thần Valkyrie",
          "amount": 1
        }
      ],
      "shop": {
        "amount": 1,
        "buyVault": 3400.0,
        "buyCoins": 10,
        "sellVault": 650.0
      },
      "spells": [
        {
          "id": "thunder_bolt",
          "name": "Tia Sét Nhanh",
          "mana": 24,
          "cooldown": 3,
          "desc": "Giáng tia sét tầm 26 block gây 13.0 ST phép AOE 3.8 block."
        },
        {
          "id": "thunder_step",
          "name": "Lôi Bộ Xung Kích",
          "mana": 28,
          "cooldown": 4,
          "desc": "Lướt điện về phía trước, gây 10.0 ST phép lên quái gần."
        },
        {
          "id": "thunder_storm",
          "name": "Thiên Lôi Cuồng Bạo",
          "mana": 55,
          "cooldown": 8,
          "desc": "Triệu hồi thiên lôi đánh tất cả kẻ địch trong bán kính 9 block (16.5 ST phép/mục tiêu)."
        }
      ]
    },
    {
      "id": "et_spellbook_void",
      "name": "Sách Phép: Hư Không",
      "category": "Sách Phép Cổ Đại",
      "sourceFile": "endlesstraveler_spellbooks.yml",
      "material": "ENCHANTED_BOOK",
      "lore": [
        "Tập hợp 3 bí thuật bóng tối từ Vực Thẳm.",
        "▸ Shift + Chuột phải: Đổi phép",
        "▸ Chuột phải: Thi triển phép đang chọn",
        "▸ Phép đang chọn: Dịch Chuyển Bóng Tối"
      ],
      "icon": "assets/icons/et_spellbook_void.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [
        {
          "bossId": "ET_CellWarden",
          "bossName": "Cai Ngục Tế Bào",
          "chancePct": 20,
          "amount": 1
        }
      ],
      "questRewards": [
        {
          "chapterId": "ch2c_minecells",
          "chapterTitle": "Chương II-C: 《Hầm Ngục Tế Bào》",
          "questTitle": "Boss: Cai Ngục Tế Bào",
          "amount": 1
        }
      ],
      "shop": {
        "amount": 1,
        "buyVault": 4200.0,
        "buyCoins": 12,
        "sellVault": 800.0
      },
      "spells": [
        {
          "id": "void_blink",
          "name": "Dịch Chuyển Bóng Tối",
          "mana": 22,
          "cooldown": 4,
          "desc": "Dịch chuyển tức thời xuyên không lên tới 8 block (miễn sát thương rơi)."
        },
        {
          "id": "void_hole",
          "name": "Hố Đen Hư Vô",
          "mana": 45,
          "cooldown": 7,
          "desc": "Tạo Hố Đen tầm 22 block hút quái bán kính 7.5 block về tâm, gây 13.0 ST phép + Héo Mòn II."
        },
        {
          "id": "void_slash",
          "name": "Sóng Âm Viễn Cổ",
          "mana": 40,
          "cooldown": 5,
          "desc": "Bắn Sóng Âm Viễn Cổ 14 block gây 14.0 ST phép + Yếu I."
        }
      ]
    },
    {
      "id": "et_spellbook_holy",
      "name": "Sách Phép: Thánh Quang",
      "category": "Sách Phép Cổ Đại",
      "sourceFile": "endlesstraveler_spellbooks.yml",
      "material": "ENCHANTED_BOOK",
      "lore": [
        "Tập hợp 3 bí thuật chữa lành và thanh tẩy.",
        "▸ Shift + Chuột phải: Đổi phép",
        "▸ Chuột phải: Thi triển phép đang chọn",
        "▸ Phép đang chọn: Thánh Quang Chữa Lành"
      ],
      "icon": "assets/icons/et_spellbook_holy.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [
        {
          "bossId": "ET_StarlightGolem",
          "bossName": "Vệ Binh Tinh Tú",
          "chancePct": 30,
          "amount": 1
        }
      ],
      "questRewards": [
        {
          "chapterId": "ch4b_starlight",
          "chapterTitle": "Chương IV-B: 《Phồn Tinh Điểm Đăng》",
          "questTitle": "Boss: Vệ Binh Tinh Tú",
          "amount": 1
        }
      ],
      "shop": {
        "amount": 1,
        "buyVault": 4200.0,
        "buyCoins": 12,
        "sellVault": 800.0
      },
      "spells": [
        {
          "id": "holy_heal",
          "name": "Thánh Quang Chữa Lành",
          "mana": 25,
          "cooldown": 4,
          "desc": "Chữa lành ngay lập tức +7.0 HP (nhân theo Sức Mạnh Phép)."
        },
        {
          "id": "holy_circle",
          "name": "Vòng Tròn Ban Phước",
          "mana": 42,
          "cooldown": 7,
          "desc": "Vòng thánh bán kính 6 block: hồi máu + Hấp Thụ cho đồng minh & gây 10.0 ST lên quái."
        },
        {
          "id": "holy_judgement",
          "name": "Ánh Sáng Phán Quyết",
          "mana": 52,
          "cooldown": 8,
          "desc": "Gọi cột thánh quang tầm 24 block gây 17.5 ST phép AOE 5.5 block + Phát Sáng."
        }
      ]
    },
    {
      "id": "et_ring_mana",
      "name": "Nhẫn Ma Lực",
      "category": "Phụ Kiện Curios",
      "sourceFile": "endlesstraveler_accessories.yml",
      "material": "PAPER",
      "lore": [
        "Phụ kiện ô [Nhẫn] — Trang bị qua /et acc.",
        "• +35 Mana Tối Đa",
        "• +2.0 Hồi Mana/giây"
      ],
      "icon": "assets/icons/et_ring_mana.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": {
        "slot": "RING",
        "maxHp": 0.0,
        "attackDmg": 0.0,
        "moveSpeedPct": 0,
        "maxMana": 35.0,
        "manaRegen": 2.0,
        "spellPowerPct": 0,
        "xpBonusPct": 0,
        "dynamicLight": false,
        "vampiric": false
      },
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [
        {
          "chapterId": "leisure_cooking",
          "chapterTitle": "Mỹ Thực & Thần Nông",
          "questTitle": "Đầu Bếp Thảo Dược",
          "amount": 1
        }
      ],
      "shop": {
        "amount": 1,
        "buyVault": 2200.0,
        "buyCoins": 6,
        "sellVault": 400.0
      }
    },
    {
      "id": "et_ring_power",
      "name": "Nhẫn Sức Mạnh",
      "category": "Phụ Kiện Curios",
      "sourceFile": "endlesstraveler_accessories.yml",
      "material": "PAPER",
      "lore": [
        "Phụ kiện ô [Nhẫn] — Trang bị qua /et acc.",
        "• +3.0 Sát Thương Cận Chiến",
        "• +10% Sát Thương Phép Thuật"
      ],
      "icon": "assets/icons/et_ring_power.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": {
        "slot": "RING",
        "maxHp": 0.0,
        "attackDmg": 3.0,
        "moveSpeedPct": 0,
        "maxMana": 0.0,
        "manaRegen": 0.0,
        "spellPowerPct": 10,
        "xpBonusPct": 0,
        "dynamicLight": false,
        "vampiric": false
      },
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [
        {
          "chapterId": "combat_icefire",
          "chapterTitle": "Khúc Ca Băng Hỏa",
          "questTitle": "Săn Hỏa Long Luyện Ngục",
          "amount": 1
        }
      ],
      "shop": {
        "amount": 1,
        "buyVault": 2600.0,
        "buyCoins": 8,
        "sellVault": 500.0
      }
    },
    {
      "id": "et_ring_vampiric",
      "name": "Nhẫn Huyết Nguyệt",
      "category": "Phụ Kiện Curios",
      "sourceFile": "endlesstraveler_accessories.yml",
      "material": "PAPER",
      "lore": [
        "Phụ kiện ô [Nhẫn] — Trang bị qua /et acc.",
        "• Hút 8% máu khi tấn công kẻ địch",
        "• +1.5 Sát Thương Cận Chiến"
      ],
      "icon": "assets/icons/et_ring_vampiric.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": {
        "slot": "RING",
        "maxHp": 0.0,
        "attackDmg": 1.5,
        "moveSpeedPct": 0,
        "maxMana": 0.0,
        "manaRegen": 0.0,
        "spellPowerPct": 0,
        "xpBonusPct": 0,
        "dynamicLight": false,
        "vampiric": true
      },
      "soulbound": false,
      "droppedBy": [
        {
          "bossId": "ET_CellWarden",
          "bossName": "Cai Ngục Tế Bào",
          "chancePct": 25,
          "amount": 1
        }
      ],
      "questRewards": [
        {
          "chapterId": "ch2c_minecells",
          "chapterTitle": "Chương II-C: 《Hầm Ngục Tế Bào》",
          "questTitle": "Boss: Cai Ngục Tế Bào",
          "amount": 1
        }
      ],
      "shop": {
        "amount": 1,
        "buyVault": 3500.0,
        "buyCoins": 10,
        "sellVault": 700.0
      }
    },
    {
      "id": "et_amulet_vitality",
      "name": "Dây Chuyền Sinh Lực",
      "category": "Phụ Kiện Curios",
      "sourceFile": "endlesstraveler_accessories.yml",
      "material": "PAPER",
      "lore": [
        "Phụ kiện ô [Dây Chuyền] — Trang bị qua /et acc.",
        "• +6.0 Máu Tối Đa (3 Tim)"
      ],
      "icon": "assets/icons/et_amulet_vitality.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": {
        "slot": "NECKLACE",
        "maxHp": 6.0,
        "attackDmg": 0.0,
        "moveSpeedPct": 0,
        "maxMana": 0.0,
        "manaRegen": 0.0,
        "spellPowerPct": 0,
        "xpBonusPct": 0,
        "dynamicLight": false,
        "vampiric": false
      },
      "soulbound": false,
      "droppedBy": [
        {
          "bossId": "ET_HoneyQueen",
          "bossName": "Ong Chúa Mật Ngọt",
          "chancePct": 25,
          "amount": 1
        }
      ],
      "questRewards": [
        {
          "chapterId": "ch2b_bumblezone",
          "chapterTitle": "Chương II-B: 《Thế Giới Mật Ngọt》",
          "questTitle": "Boss: Ong Chúa Mật Ngọt",
          "amount": 1
        }
      ],
      "shop": {
        "amount": 1,
        "buyVault": 2400.0,
        "buyCoins": 7,
        "sellVault": 450.0
      }
    },
    {
      "id": "et_amulet_wind",
      "name": "Dây Chuyền Phong Thần",
      "category": "Phụ Kiện Curios",
      "sourceFile": "endlesstraveler_accessories.yml",
      "material": "PAPER",
      "lore": [
        "Phụ kiện ô [Dây Chuyền] — Trang bị qua /et acc.",
        "• +15% Tốc Độ Di Chuyển",
        "• +1.0 Hồi Mana/giây"
      ],
      "icon": "assets/icons/et_amulet_wind.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": {
        "slot": "NECKLACE",
        "maxHp": 0.0,
        "attackDmg": 0.0,
        "moveSpeedPct": 15,
        "maxMana": 0.0,
        "manaRegen": 1.0,
        "spellPowerPct": 0,
        "xpBonusPct": 0,
        "dynamicLight": false,
        "vampiric": false
      },
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [
        {
          "chapterId": "leisure_companions",
          "chapterTitle": "Bạn Đồng Hành Thân Thiết",
          "questTitle": "Gắn Kết Đồng Hành",
          "amount": 1
        }
      ],
      "shop": {
        "amount": 1,
        "buyVault": 2400.0,
        "buyCoins": 7,
        "sellVault": 450.0
      }
    },
    {
      "id": "et_belt_lantern",
      "name": "Đai Đèn Thắt Lưng",
      "category": "Phụ Kiện Curios",
      "sourceFile": "endlesstraveler_accessories.yml",
      "material": "LANTERN",
      "lore": [
        "Phụ kiện ô [Đai Đèn] — Trang bị qua /et acc.",
        "• Tự động phát sáng xung quanh trong bóng tối",
        "• +10 Mana Tối Đa"
      ],
      "icon": "assets/icons/et_belt_lantern.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": {
        "slot": "LANTERN",
        "maxHp": 0.0,
        "attackDmg": 0.0,
        "moveSpeedPct": 0,
        "maxMana": 10.0,
        "manaRegen": 0.0,
        "spellPowerPct": 0,
        "xpBonusPct": 0,
        "dynamicLight": true,
        "vampiric": false
      },
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [
        {
          "chapterId": "ch1_origin",
          "chapterTitle": "Chương I: 《Bước Chân Khởi Đầu》",
          "questTitle": "Rèn Giũa Tinh Thần",
          "amount": 1
        }
      ],
      "shop": {
        "amount": 1,
        "buyVault": 1800.0,
        "buyCoins": 5,
        "sellVault": 350.0
      }
    },
    {
      "id": "et_emblem_scholar",
      "name": "Huy Hiệu Học Giả",
      "category": "Phụ Kiện Curios",
      "sourceFile": "endlesstraveler_accessories.yml",
      "material": "PAPER",
      "lore": [
        "Phụ kiện ô [Huy Hiệu] — Trang bị qua /et acc.",
        "• +25% Kinh Nghiệm nhận được",
        "• +25 Mana Tối Đa & +1.5 Hồi Mana/giây"
      ],
      "icon": "assets/icons/et_emblem_scholar.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": {
        "slot": "EMBLEM",
        "maxHp": 0.0,
        "attackDmg": 0.0,
        "moveSpeedPct": 0,
        "maxMana": 25.0,
        "manaRegen": 1.5,
        "spellPowerPct": 0,
        "xpBonusPct": 25,
        "dynamicLight": false,
        "vampiric": false
      },
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [
        {
          "chapterId": "ch4b_starlight",
          "chapterTitle": "Chương IV-B: 《Phồn Tinh Điểm Đăng》",
          "questTitle": "Khám Phá Quần Xã",
          "amount": 1
        }
      ],
      "shop": {
        "amount": 1,
        "buyVault": 3000.0,
        "buyCoins": 9,
        "sellVault": 600.0
      }
    },
    {
      "id": "et_emblem_endless",
      "name": "Huy Hiệu Vô Tận",
      "category": "Phụ Kiện Curios",
      "sourceFile": "endlesstraveler_accessories.yml",
      "material": "PAPER",
      "lore": [
        "Phụ kiện ô [Huy Hiệu] — Thánh vật tối thượng.",
        "• +8.0 Máu Tối Đa & +4.0 Sát Thương",
        "• +50 Mana Tối Đa & +25% Sát Thương Phép"
      ],
      "icon": "assets/icons/et_emblem_endless.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": {
        "slot": "EMBLEM",
        "maxHp": 8.0,
        "attackDmg": 4.0,
        "moveSpeedPct": 0,
        "maxMana": 50.0,
        "manaRegen": 2.5,
        "spellPowerPct": 25,
        "xpBonusPct": 0,
        "dynamicLight": false,
        "vampiric": false
      },
      "soulbound": false,
      "droppedBy": [
        {
          "bossId": "ET_EndlessOverlord",
          "bossName": "Chúa Tể Vô Tận",
          "chancePct": 35,
          "amount": 1
        }
      ],
      "questRewards": [
        {
          "chapterId": "ch5_cataclysm",
          "chapterTitle": "Chương V: 《Hư Vô Chi Địa》",
          "questTitle": "Trùm Cuối: Chúa Tể Vô Tận",
          "amount": 1
        }
      ],
      "shop": null
    },
    {
      "id": "et_crown_twilight",
      "name": "Vương Miện Mộ Quang",
      "category": "Vương Miện & Mũ 3D",
      "sourceFile": "endlesstraveler_boss_gear.yml",
      "material": "PAPER",
      "lore": [
        "Model 3D dành riêng cho Boss & Lữ Khách.",
        "Hiển thị trực tiếp qua Resource Pack (không cần Skin)."
      ],
      "icon": "assets/icons/et_crown_twilight.png",
      "is3d": true,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_crown_lich",
      "name": "Vương Miện Pháp Sư Bất Tử",
      "category": "Vương Miện & Mũ 3D",
      "sourceFile": "endlesstraveler_boss_gear.yml",
      "material": "PAPER",
      "lore": [
        "Model 3D Vương Miện Tử Linh phát sáng."
      ],
      "icon": "assets/icons/et_crown_lich.png",
      "is3d": true,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_crown_frost",
      "name": "Vương Miện Băng Tuyết",
      "category": "Vương Miện & Mũ 3D",
      "sourceFile": "endlesstraveler_boss_gear.yml",
      "material": "PAPER",
      "lore": [
        "Model 3D Vương Miện Pha Lê Băng."
      ],
      "icon": "assets/icons/et_crown_frost.png",
      "is3d": true,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_mask_echo",
      "name": "Mặt Nạ Tử Thần Viễn Cổ",
      "category": "Vương Miện & Mũ 3D",
      "sourceFile": "endlesstraveler_boss_gear.yml",
      "material": "PAPER",
      "lore": [
        "Model 3D Mũ Giáp Tử Thần từ Vườn Địa Hạ."
      ],
      "icon": "assets/icons/et_mask_echo.png",
      "is3d": true,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_halo_valkyrie",
      "name": "Vầng Hào Quang Valkyrie",
      "category": "Vương Miện & Mũ 3D",
      "sourceFile": "endlesstraveler_boss_gear.yml",
      "material": "PAPER",
      "lore": [
        "Model 3D Vòng Thiên Thần Chiến Tranh."
      ],
      "icon": "assets/icons/et_halo_valkyrie.png",
      "is3d": true,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_crown_overlord",
      "name": "Vương Miện Chúa Tể Vô Tận",
      "category": "Vương Miện & Mũ 3D",
      "sourceFile": "endlesstraveler_boss_gear.yml",
      "material": "PAPER",
      "lore": [
        "Model 3D Vương Miện Tối Thượng của Boss Cuối."
      ],
      "icon": "assets/icons/et_crown_overlord.png",
      "is3d": true,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [
        {
          "chapterId": "ch5_cataclysm",
          "chapterTitle": "Chương V: 《Hư Vô Chi Địa》",
          "questTitle": "Trùm Cuối: Chúa Tể Vô Tận",
          "amount": 1
        }
      ],
      "shop": null
    },
    {
      "id": "et_crown_honey",
      "name": "Vương Miện Ong Chúa",
      "category": "Vương Miện & Mũ 3D",
      "sourceFile": "endlesstraveler_boss_gear.yml",
      "material": "PAPER",
      "lore": [
        "Model 3D Vương Miện Vàng của Thế Giới Mật Ngọt."
      ],
      "icon": "assets/icons/et_crown_honey.png",
      "is3d": true,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [
        {
          "chapterId": "ch2b_bumblezone",
          "chapterTitle": "Chương II-B: 《Thế Giới Mật Ngọt》",
          "questTitle": "Boss: Ong Chúa Mật Ngọt",
          "amount": 1
        }
      ],
      "shop": null
    },
    {
      "id": "et_crown_starlight",
      "name": "Vương Miện Tinh Tú",
      "category": "Vương Miện & Mũ 3D",
      "sourceFile": "endlesstraveler_boss_gear.yml",
      "material": "PAPER",
      "lore": [
        "Model 3D Vương Miện Ánh Sao của Vệ Binh Tinh Tú."
      ],
      "icon": "assets/icons/et_crown_starlight.png",
      "is3d": true,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [
        {
          "chapterId": "ch4b_starlight",
          "chapterTitle": "Chương IV-B: 《Phồn Tinh Điểm Đăng》",
          "questTitle": "Boss: Vệ Binh Tinh Tú",
          "amount": 1
        }
      ],
      "shop": null
    },
    {
      "id": "et_crown_slime",
      "name": "Vương Miện Vua Slime",
      "category": "Vương Miện & Mũ 3D",
      "sourceFile": "endlesstraveler_boss_gear.yml",
      "material": "PAPER",
      "lore": [
        "Model 3D Vương Miện Hoàng Kim của Vua Slime Hội Lưu."
      ],
      "icon": "assets/icons/et_crown_slime.png",
      "is3d": true,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [
        {
          "bossId": "ET_KingSlime",
          "bossName": "Vua Slime Hội Lưu",
          "chancePct": 40,
          "amount": 1
        }
      ],
      "questRewards": [
        {
          "chapterId": "combat_confluence",
          "chapterTitle": "Hội Lưu Lai Thế: Tam Vương",
          "questTitle": "Boss: Vua Slime Hội Lưu",
          "amount": 1
        }
      ],
      "shop": null
    },
    {
      "id": "et_hat_demon_horns",
      "name": "Sừng Ác Quỷ Vô Tận",
      "category": "Vương Miện & Mũ 3D",
      "sourceFile": "endlesstraveler_boss_gear.yml",
      "material": "PAPER",
      "lore": [
        "Model 3D cặp sừng Quỷ Vương rớt từ Chúa Tể Vô Tận."
      ],
      "icon": "assets/icons/et_hat_demon_horns.png",
      "is3d": true,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [
        {
          "bossId": "ET_EndlessOverlord",
          "bossName": "Chúa Tể Vô Tận",
          "chancePct": 50,
          "amount": 1
        }
      ],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_hat_witch",
      "name": "Mũ Phù Thủy Hắc Ám",
      "category": "Vương Miện & Mũ 3D",
      "sourceFile": "endlesstraveler_boss_gear.yml",
      "material": "PAPER",
      "lore": [
        "Model 3D Mũ Phù Thủy cổ điển."
      ],
      "icon": "assets/icons/et_hat_witch.png",
      "is3d": true,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [
        {
          "bossId": "ET_TwilightLich",
          "bossName": "Pháp Sư Bất Tử",
          "chancePct": 30,
          "amount": 1
        }
      ],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_hat_chef",
      "name": "Mũ Đầu Bếp Hoàng Gia",
      "category": "Vương Miện & Mũ 3D",
      "sourceFile": "endlesstraveler_boss_gear.yml",
      "material": "PAPER",
      "lore": [
        "Model 3D Mũ Đầu Bếp dành cho bậc thầy ẩm thực."
      ],
      "icon": "assets/icons/et_hat_chef.png",
      "is3d": true,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [
        {
          "chapterId": "leisure_cooking",
          "chapterTitle": "Mỹ Thực & Thần Nông",
          "questTitle": "Đệ Nhất Đầu Bếp",
          "amount": 1
        }
      ],
      "shop": null
    },
    {
      "id": "et_handbook",
      "name": "Sổ Tay Vô Tận Lữ Khách",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "sourceFile": "endlesstraveler_keys_relics.yml",
      "material": "BOOK",
      "lore": [
        "Cuốn sổ ghi chép hành trình qua các Dị Giới.",
        "▸ Chuột phải để mở Giao Diện Nhiệm Vụ!",
        "✦ Linh Hồn Gắn Kết: Không bị rơi khi chết"
      ],
      "icon": "assets/icons/et_handbook.png",
      "is3d": true,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": true,
      "droppedBy": [],
      "questRewards": [],
      "shop": {
        "amount": 1,
        "buyVault": 50.0,
        "buyCoins": 0,
        "sellVault": 0.0
      }
    },
    {
      "id": "et_coin",
      "name": "Xu Lữ Khách",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "sourceFile": "endlesstraveler_keys_relics.yml",
      "material": "GOLD_NUGGET",
      "lore": [
        "Tiền tệ cổ xưa lưu hành trong Vô Tận Lữ Quán.",
        "Dùng để trao đổi vật phẩm hiếm tại Cửa Hàng."
      ],
      "icon": "assets/icons/et_coin.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [
        {
          "bossId": "ET_EndlessOverlord",
          "bossName": "Chúa Tể Vô Tận",
          "chancePct": 100,
          "amount": 15
        },
        {
          "bossId": "ET_StarlightGolem",
          "bossName": "Vệ Binh Tinh Tú",
          "chancePct": 100,
          "amount": 8
        }
      ],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_key_twilight",
      "name": "Ấn Ký Rừng Mộ Quang",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "sourceFile": "endlesstraveler_keys_relics.yml",
      "material": "TRIPWIRE_HOOK",
      "lore": [
        "Kỷ vật chứng nhận hoàn thành Chương I cốt truyện.",
        "✦ Linh Hồn Gắn Kết: Không bị rơi khi chết"
      ],
      "icon": "assets/icons/et_key_twilight.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": true,
      "droppedBy": [
        {
          "bossId": "ET_ForestGuardian",
          "bossName": "Hộ Vệ Rừng Sâu",
          "chancePct": 100,
          "amount": 1
        }
      ],
      "questRewards": [
        {
          "chapterId": "ch1_origin",
          "chapterTitle": "Chương I: 《Bước Chân Khởi Đầu》",
          "questTitle": "Boss Chương I: Hộ Vệ Rừng Sâu",
          "amount": 1
        }
      ],
      "shop": null
    },
    {
      "id": "et_key_undergarden",
      "name": "Ấn Ký Vườn Địa Hạ",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "sourceFile": "endlesstraveler_keys_relics.yml",
      "material": "TRIPWIRE_HOOK",
      "lore": [
        "Kỷ vật chứng nhận hoàn thành Chương II cốt truyện.",
        "✦ Linh Hồn Gắn Kết: Không bị rơi khi chết"
      ],
      "icon": "assets/icons/et_key_undergarden.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": true,
      "droppedBy": [
        {
          "bossId": "ET_SnowQueen",
          "bossName": "Nữ Hoàng Băng Tuyết",
          "chancePct": 100,
          "amount": 1
        }
      ],
      "questRewards": [
        {
          "chapterId": "ch2_twilight",
          "chapterTitle": "Chương II: 《Rừng Mộ Quang》",
          "questTitle": "Boss: Nữ Hoàng Băng Tuyết",
          "amount": 1
        }
      ],
      "shop": null
    },
    {
      "id": "et_key_aether",
      "name": "Ấn Ký Không Vực Thiên Cảnh",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "sourceFile": "endlesstraveler_keys_relics.yml",
      "material": "TRIPWIRE_HOOK",
      "lore": [
        "Kỷ vật chứng nhận hoàn thành Chương III cốt truyện.",
        "✦ Linh Hồn Gắn Kết: Không bị rơi khi chết"
      ],
      "icon": "assets/icons/et_key_aether.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": true,
      "droppedBy": [
        {
          "bossId": "ET_AncientEcho",
          "bossName": "Tiếng Vọng Viễn Cổ",
          "chancePct": 100,
          "amount": 1
        }
      ],
      "questRewards": [
        {
          "chapterId": "ch3_undergarden",
          "chapterTitle": "Chương III: 《Vườn Địa Hạ & Viễn Cổ》",
          "questTitle": "Boss: Tiếng Vọng Viễn Cổ",
          "amount": 1
        }
      ],
      "shop": null
    },
    {
      "id": "et_key_cataclysm",
      "name": "Ấn Ký Hư Vô Chi Địa",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "sourceFile": "endlesstraveler_keys_relics.yml",
      "material": "TRIPWIRE_HOOK",
      "lore": [
        "Kỷ vật chứng nhận hoàn thành Chương IV cốt truyện.",
        "✦ Linh Hồn Gắn Kết: Không bị rơi khi chết"
      ],
      "icon": "assets/icons/et_key_cataclysm.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": true,
      "droppedBy": [
        {
          "bossId": "ET_SunSpirit",
          "bossName": "Thái Dương Thần",
          "chancePct": 100,
          "amount": 1
        }
      ],
      "questRewards": [
        {
          "chapterId": "ch4_aether",
          "chapterTitle": "Chương IV: 《Không Vực Thiên Cảnh》",
          "questTitle": "Boss: Thái Dương Thần",
          "amount": 1
        }
      ],
      "shop": null
    },
    {
      "id": "et_summon_guardian",
      "name": "Đá Triệu Hồi: Hộ Vệ Rừng Sâu",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "sourceFile": "endlesstraveler_keys_relics.yml",
      "material": "EMERALD",
      "lore": [
        "Chuột phải xuống đất thoáng để triệu hồi Boss Chương I."
      ],
      "icon": "assets/icons/et_summon_guardian.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [
        {
          "chapterId": "ch1_origin",
          "chapterTitle": "Chương I: 《Bước Chân Khởi Đầu》",
          "questTitle": "Rèn Giũa Tinh Thần",
          "amount": 1
        }
      ],
      "shop": {
        "amount": 1,
        "buyVault": 400.0,
        "buyCoins": 1,
        "sellVault": 0.0
      }
    },
    {
      "id": "et_summon_naga",
      "name": "Đá Triệu Hồi: Xà Vương Mộ Quang",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "sourceFile": "endlesstraveler_keys_relics.yml",
      "material": "EMERALD",
      "lore": [
        "Chuột phải để triệu hồi Boss Xà Vương Mộ Quang."
      ],
      "icon": "assets/icons/et_summon_naga.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [
        {
          "chapterId": "ch1_origin",
          "chapterTitle": "Chương I: 《Bước Chân Khởi Đầu》",
          "questTitle": "Boss Chương I: Hộ Vệ Rừng Sâu",
          "amount": 1
        }
      ],
      "shop": {
        "amount": 1,
        "buyVault": 800.0,
        "buyCoins": 2,
        "sellVault": 0.0
      }
    },
    {
      "id": "et_summon_lich",
      "name": "Đá Triệu Hồi: Pháp Sư Bất Tử",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "sourceFile": "endlesstraveler_keys_relics.yml",
      "material": "AMETHYST_SHARD",
      "lore": [
        "Chuột phải để triệu hồi Boss Pháp Sư Bất Tử."
      ],
      "icon": "assets/icons/et_summon_lich.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [
        {
          "chapterId": "ch2_twilight",
          "chapterTitle": "Chương II: 《Rừng Mộ Quang》",
          "questTitle": "Boss: Xà Vương Mộ Quang",
          "amount": 1
        }
      ],
      "shop": {
        "amount": 1,
        "buyVault": 1000.0,
        "buyCoins": 3,
        "sellVault": 0.0
      }
    },
    {
      "id": "et_summon_snowqueen",
      "name": "Đá Triệu Hồi: Nữ Hoàng Băng Tuyết",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "sourceFile": "endlesstraveler_keys_relics.yml",
      "material": "PRISMARINE_CRYSTALS",
      "lore": [
        "Chuột phải để triệu hồi Boss Nữ Hoàng Băng Tuyết."
      ],
      "icon": "assets/icons/et_summon_snowqueen.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [
        {
          "chapterId": "ch2_twilight",
          "chapterTitle": "Chương II: 《Rừng Mộ Quang》",
          "questTitle": "Boss: Pháp Sư Bất Tử",
          "amount": 1
        }
      ],
      "shop": {
        "amount": 1,
        "buyVault": 1200.0,
        "buyCoins": 3,
        "sellVault": 0.0
      }
    },
    {
      "id": "et_summon_forgotten",
      "name": "Đá Triệu Hồi: Kẻ Quên Lãng",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "sourceFile": "endlesstraveler_keys_relics.yml",
      "material": "ECHO_SHARD",
      "lore": [
        "Chuột phải để triệu hồi Boss Kẻ Quên Lãng."
      ],
      "icon": "assets/icons/et_summon_forgotten.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [
        {
          "chapterId": "ch2_twilight",
          "chapterTitle": "Chương II: 《Rừng Mộ Quang》",
          "questTitle": "Boss: Nữ Hoàng Băng Tuyết",
          "amount": 1
        }
      ],
      "shop": {
        "amount": 1,
        "buyVault": 1600.0,
        "buyCoins": 4,
        "sellVault": 0.0
      }
    },
    {
      "id": "et_summon_echo",
      "name": "Đá Triệu Hồi: Tiếng Vọng Viễn Cổ",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "sourceFile": "endlesstraveler_keys_relics.yml",
      "material": "ECHO_SHARD",
      "lore": [
        "Chuột phải để triệu hồi Boss Tiếng Vọng Viễn Cổ."
      ],
      "icon": "assets/icons/et_summon_echo.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [
        {
          "chapterId": "ch3_undergarden",
          "chapterTitle": "Chương III: 《Vườn Địa Hạ & Viễn Cổ》",
          "questTitle": "Boss: Kẻ Quên Lãng",
          "amount": 1
        }
      ],
      "shop": {
        "amount": 1,
        "buyVault": 2000.0,
        "buyCoins": 5,
        "sellVault": 0.0
      }
    },
    {
      "id": "et_summon_valkyrie",
      "name": "Đá Triệu Hồi: Nữ Thần Valkyrie",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "sourceFile": "endlesstraveler_keys_relics.yml",
      "material": "NETHER_STAR",
      "lore": [
        "Chuột phải để triệu hồi Boss Nữ Thần Valkyrie."
      ],
      "icon": "assets/icons/et_summon_valkyrie.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [
        {
          "chapterId": "ch3_undergarden",
          "chapterTitle": "Chương III: 《Vườn Địa Hạ & Viễn Cổ》",
          "questTitle": "Boss: Tiếng Vọng Viễn Cổ",
          "amount": 1
        }
      ],
      "shop": {
        "amount": 1,
        "buyVault": 2600.0,
        "buyCoins": 6,
        "sellVault": 0.0
      }
    },
    {
      "id": "et_summon_sunspirit",
      "name": "Đá Triệu Hồi: Thái Dương Thần",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "sourceFile": "endlesstraveler_keys_relics.yml",
      "material": "FIRE_CHARGE",
      "lore": [
        "Chuột phải để triệu hồi Boss Thái Dương Thần."
      ],
      "icon": "assets/icons/et_summon_sunspirit.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [
        {
          "chapterId": "ch4_aether",
          "chapterTitle": "Chương IV: 《Không Vực Thiên Cảnh》",
          "questTitle": "Boss: Nữ Thần Valkyrie",
          "amount": 1
        }
      ],
      "shop": {
        "amount": 1,
        "buyVault": 3000.0,
        "buyCoins": 7,
        "sellVault": 0.0
      }
    },
    {
      "id": "et_summon_frostfire",
      "name": "Đá Triệu Hồi: Hỏa Băng Song Đế",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "sourceFile": "endlesstraveler_keys_relics.yml",
      "material": "NETHER_STAR",
      "lore": [
        "Chuột phải để triệu hồi Boss Hỏa Băng Song Đế."
      ],
      "icon": "assets/icons/et_summon_frostfire.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [
        {
          "chapterId": "ch4_aether",
          "chapterTitle": "Chương IV: 《Không Vực Thiên Cảnh》",
          "questTitle": "Boss: Thái Dương Thần",
          "amount": 1
        }
      ],
      "shop": {
        "amount": 1,
        "buyVault": 3800.0,
        "buyCoins": 8,
        "sellVault": 0.0
      }
    },
    {
      "id": "et_summon_overlord",
      "name": "Ấn Ký Triệu Hồi: Chúa Tể Vô Tận",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "sourceFile": "endlesstraveler_keys_relics.yml",
      "material": "NETHER_STAR",
      "lore": [
        "CẢNH BÁO: Triệu hồi Trùm Cuối 3 Giai Đoạn!",
        "Chuột phải tại đấu trường rộng rãi."
      ],
      "icon": "assets/icons/et_summon_overlord.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [
        {
          "chapterId": "ch5_cataclysm",
          "chapterTitle": "Chương V: 《Hư Vô Chi Địa》",
          "questTitle": "Mở Cổng The End (Stellarity)",
          "amount": 1
        }
      ],
      "shop": {
        "amount": 1,
        "buyVault": 5000.0,
        "buyCoins": 12,
        "sellVault": 0.0
      }
    },
    {
      "id": "et_mana_elixir",
      "name": "Linh Dịch Mana",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "sourceFile": "endlesstraveler_keys_relics.yml",
      "material": "GLASS_BOTTLE",
      "lore": [
        "Chuột phải để hồi phục ngay 60 Mana."
      ],
      "icon": "assets/icons/et_mana_elixir.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [
        {
          "bossId": "ET_TwilightLich",
          "bossName": "Pháp Sư Bất Tử",
          "chancePct": 100,
          "amount": 2
        }
      ],
      "questRewards": [
        {
          "chapterId": "ch1_origin",
          "chapterTitle": "Chương I: 《Bước Chân Khởi Đầu》",
          "questTitle": "Rèn Giũa Tinh Thần",
          "amount": 2
        },
        {
          "chapterId": "ch3_undergarden",
          "chapterTitle": "Chương III: 《Vườn Địa Hạ & Viễn Cổ》",
          "questTitle": "Boss: Kẻ Quên Lãng",
          "amount": 3
        },
        {
          "chapterId": "combat_trials",
          "chapterTitle": "Chiến Đấu Phiên: Khảo Nghiệm",
          "questTitle": "Thanh Trừng Bóng Tối",
          "amount": 2
        }
      ],
      "shop": {
        "amount": 2,
        "buyVault": 250.0,
        "buyCoins": 1,
        "sellVault": 40.0
      }
    },
    {
      "id": "et_upgrade_stone",
      "name": "Đá Tinh Luyện Dị Giới",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "sourceFile": "endlesstraveler_keys_relics.yml",
      "material": "QUARTZ",
      "lore": [
        "Nguyên liệu hiếm rơi ra từ các Boss Dị Giới.",
        "Dùng tại Lò Rèn (/et forge) để cường hóa vũ khí +1 đến +10."
      ],
      "icon": "assets/icons/et_upgrade_stone.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [
        {
          "bossId": "ET_ForestGuardian",
          "bossName": "Hộ Vệ Rừng Sâu",
          "chancePct": 100,
          "amount": 2
        },
        {
          "bossId": "ET_TwilightNaga",
          "bossName": "Xà Vương Mộ Quang",
          "chancePct": 100,
          "amount": 3
        },
        {
          "bossId": "ET_TwilightLich",
          "bossName": "Pháp Sư Bất Tử",
          "chancePct": 100,
          "amount": 4
        },
        {
          "bossId": "ET_SnowQueen",
          "bossName": "Nữ Hoàng Băng Tuyết",
          "chancePct": 100,
          "amount": 4
        },
        {
          "bossId": "ET_ForgottenGuardian",
          "bossName": "Kẻ Quên Lãng",
          "chancePct": 100,
          "amount": 5
        },
        {
          "bossId": "ET_AncientEcho",
          "bossName": "Tiếng Vọng Viễn Cổ",
          "chancePct": 100,
          "amount": 6
        },
        {
          "bossId": "ET_ValkyrieQueen",
          "bossName": "Nữ Thần Chiến Tranh Valkyrie",
          "chancePct": 100,
          "amount": 6
        },
        {
          "bossId": "ET_SunSpirit",
          "bossName": "Thái Dương Thần",
          "chancePct": 100,
          "amount": 8
        },
        {
          "bossId": "ET_FrostfireLord",
          "bossName": "Hỏa Băng Song Đế",
          "chancePct": 100,
          "amount": 10
        },
        {
          "bossId": "ET_EndlessOverlord",
          "bossName": "Chúa Tể Vô Tận",
          "chancePct": 100,
          "amount": 15
        },
        {
          "bossId": "ET_HoneyQueen",
          "bossName": "Ong Chúa Mật Ngọt",
          "chancePct": 100,
          "amount": 3
        },
        {
          "bossId": "ET_CellWarden",
          "bossName": "Cai Ngục Tế Bào",
          "chancePct": 100,
          "amount": 4
        },
        {
          "bossId": "ET_StarlightGolem",
          "bossName": "Vệ Binh Tinh Tú",
          "chancePct": 100,
          "amount": 8
        },
        {
          "bossId": "ET_FrostDragon",
          "bossName": "Băng Long Viễn Cổ",
          "chancePct": 100,
          "amount": 6
        },
        {
          "bossId": "ET_FireDragon",
          "bossName": "Hỏa Long Luyện Ngục",
          "chancePct": 100,
          "amount": 7
        },
        {
          "bossId": "ET_KingSlime",
          "bossName": "Vua Slime Hội Lưu",
          "chancePct": 100,
          "amount": 4
        },
        {
          "bossId": "ET_Wroughtnaut",
          "bossName": "Thiết Giáp Cổ Đại",
          "chancePct": 100,
          "amount": 7
        },
        {
          "bossId": "ET_PumpkinLord",
          "bossName": "Lãnh Chúa Bí Ngô",
          "chancePct": 100,
          "amount": 6
        }
      ],
      "questRewards": [
        {
          "chapterId": "ch1_origin",
          "chapterTitle": "Chương I: 《Bước Chân Khởi Đầu》",
          "questTitle": "Trưởng Thành Qua Thử Thách",
          "amount": 2
        },
        {
          "chapterId": "ch2c_minecells",
          "chapterTitle": "Chương II-C: 《Hầm Ngục Tế Bào》",
          "questTitle": "Rèn Sắc Lưỡi Kiếm",
          "amount": 3
        },
        {
          "chapterId": "ch5_cataclysm",
          "chapterTitle": "Chương V: 《Hư Vô Chi Địa》",
          "questTitle": "Boss: Hỏa Băng Song Đế",
          "amount": 10
        },
        {
          "chapterId": "combat_trials",
          "chapterTitle": "Chiến Đấu Phiên: Khảo Nghiệm",
          "questTitle": "Xạ Thủ Xương Khô",
          "amount": 3
        },
        {
          "chapterId": "combat_suppression",
          "chapterTitle": "Trấn Áp Dị Giới (World Boss)",
          "questTitle": "Chiến Công Trấn Áp",
          "amount": 5
        }
      ],
      "shop": {
        "amount": 1,
        "buyVault": 450.0,
        "buyCoins": 2,
        "sellVault": 120.0
      }
    },
    {
      "id": "et_summon_honeyqueen",
      "name": "Đá Triệu Hồi: Ong Chúa Mật Ngọt",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "sourceFile": "endlesstraveler_keys_relics.yml",
      "material": "HONEYCOMB",
      "lore": [
        "Chuột phải xuống đất thoáng để triệu hồi Boss Thế Giới Mật Ngọt."
      ],
      "icon": "assets/icons/et_summon_honeyqueen.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [
        {
          "chapterId": "ch1_origin",
          "chapterTitle": "Chương I: 《Bước Chân Khởi Đầu》",
          "questTitle": "Boss Chương I: Hộ Vệ Rừng Sâu",
          "amount": 1
        }
      ],
      "shop": {
        "amount": 1,
        "buyVault": 900.0,
        "buyCoins": 2,
        "sellVault": 0.0
      }
    },
    {
      "id": "et_summon_cellwarden",
      "name": "Đá Triệu Hồi: Cai Ngục Tế Bào",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "sourceFile": "endlesstraveler_keys_relics.yml",
      "material": "IRON_NUGGET",
      "lore": [
        "Chuột phải để triệu hồi Boss Hầm Ngục Tế Bào."
      ],
      "icon": "assets/icons/et_summon_cellwarden.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [
        {
          "chapterId": "ch2_twilight",
          "chapterTitle": "Chương II: 《Rừng Mộ Quang》",
          "questTitle": "Boss: Nữ Hoàng Băng Tuyết",
          "amount": 1
        }
      ],
      "shop": {
        "amount": 1,
        "buyVault": 1400.0,
        "buyCoins": 3,
        "sellVault": 0.0
      }
    },
    {
      "id": "et_summon_starlight",
      "name": "Đá Triệu Hồi: Vệ Binh Tinh Tú",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "sourceFile": "endlesstraveler_keys_relics.yml",
      "material": "AMETHYST_SHARD",
      "lore": [
        "Chuột phải để triệu hồi Boss Tháp Ánh Sao."
      ],
      "icon": "assets/icons/et_summon_starlight.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [
        {
          "chapterId": "ch4_aether",
          "chapterTitle": "Chương IV: 《Không Vực Thiên Cảnh》",
          "questTitle": "Boss: Thái Dương Thần",
          "amount": 1
        }
      ],
      "shop": {
        "amount": 1,
        "buyVault": 3600.0,
        "buyCoins": 8,
        "sellVault": 0.0
      }
    },
    {
      "id": "et_summon_frostdragon",
      "name": "Đá Triệu Hồi: Băng Long Viễn Cổ",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "sourceFile": "endlesstraveler_keys_relics.yml",
      "material": "BLUE_ICE",
      "lore": [
        "Chuột phải để triệu hồi Boss Băng Long trong Khúc Ca Băng Hỏa."
      ],
      "icon": "assets/icons/et_summon_frostdragon.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [],
      "shop": {
        "amount": 1,
        "buyVault": 3200.0,
        "buyCoins": 7,
        "sellVault": 0.0
      }
    },
    {
      "id": "et_summon_firedragon",
      "name": "Đá Triệu Hồi: Hỏa Long Luyện Ngục",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "sourceFile": "endlesstraveler_keys_relics.yml",
      "material": "BLAZE_POWDER",
      "lore": [
        "Chuột phải để triệu hồi Boss Hỏa Long trong Khúc Ca Băng Hỏa."
      ],
      "icon": "assets/icons/et_summon_firedragon.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [],
      "shop": {
        "amount": 1,
        "buyVault": 3400.0,
        "buyCoins": 8,
        "sellVault": 0.0
      }
    },
    {
      "id": "et_summon_kingslime",
      "name": "Đá Triệu Hồi: Vua Slime Hội Lưu",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "sourceFile": "endlesstraveler_keys_relics.yml",
      "material": "SLIME_BALL",
      "lore": [
        "Chuột phải để triệu hồi Boss Vua Slime Hội Lưu."
      ],
      "icon": "assets/icons/et_summon_kingslime.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [],
      "shop": {
        "amount": 1,
        "buyVault": 1300.0,
        "buyCoins": 3,
        "sellVault": 0.0
      }
    },
    {
      "id": "et_summon_wroughtnaut",
      "name": "Đá Triệu Hồi: Thiết Giáp Cổ Đại",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "sourceFile": "endlesstraveler_keys_relics.yml",
      "material": "IRON_INGOT",
      "lore": [
        "Chuột phải để triệu hồi Boss Thiết Giáp Cổ Đại."
      ],
      "icon": "assets/icons/et_summon_wroughtnaut.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [],
      "shop": {
        "amount": 1,
        "buyVault": 2400.0,
        "buyCoins": 6,
        "sellVault": 0.0
      }
    },
    {
      "id": "et_summon_pumpkinlord",
      "name": "Đá Triệu Hồi: Lãnh Chúa Bí Ngô",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "sourceFile": "endlesstraveler_keys_relics.yml",
      "material": "CARVED_PUMPKIN",
      "lore": [
        "Chuột phải để triệu hồi Boss Lãnh Chúa Bí Ngô."
      ],
      "icon": "assets/icons/et_summon_pumpkinlord.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [],
      "shop": {
        "amount": 1,
        "buyVault": 2200.0,
        "buyCoins": 5,
        "sellVault": 0.0
      }
    },
    {
      "id": "et_backpack",
      "name": "Ba Lô Vô Tận Lữ Khách",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "sourceFile": "endlesstraveler_keys_relics.yml",
      "material": "CHEST",
      "lore": [
        "Kho chứa di động 27 ô (lưu an toàn trong SQLite).",
        "▸ Chuột phải hoặc gõ /et bp để mở Ba Lô!",
        "✦ Linh Hồn Gắn Kết: Không bị rơi khi chết"
      ],
      "icon": "assets/icons/et_backpack.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": true,
      "droppedBy": [
        {
          "bossId": "ET_KingSlime",
          "bossName": "Vua Slime Hội Lưu",
          "chancePct": 35,
          "amount": 1
        }
      ],
      "questRewards": [
        {
          "chapterId": "combat_confluence",
          "chapterTitle": "Hội Lưu Lai Thế: Tam Vương",
          "questTitle": "Boss: Vua Slime Hội Lưu",
          "amount": 1
        }
      ],
      "shop": {
        "amount": 1,
        "buyVault": 1500.0,
        "buyCoins": 4,
        "sellVault": 0.0
      }
    },
    {
      "id": "et_waystone_scroll",
      "name": "Cuộn Đá Dịch Chuyển (Waystone)",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "sourceFile": "endlesstraveler_keys_relics.yml",
      "material": "PAPER",
      "lore": [
        "Lưu tối đa 6 tọa độ cá nhân và dịch chuyển nhanh.",
        "▸ Chuột phải hoặc gõ /et ws để mở Waystones!"
      ],
      "icon": "assets/icons/et_waystone_scroll.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [
        {
          "chapterId": "combat_confluence",
          "chapterTitle": "Hội Lưu Lai Thế: Tam Vương",
          "questTitle": "Boss: Lãnh Chúa Bí Ngô",
          "amount": 1
        }
      ],
      "shop": {
        "amount": 1,
        "buyVault": 900.0,
        "buyCoins": 2,
        "sellVault": 0.0
      }
    },
    {
      "id": "et_orb_rebirth",
      "name": "Ngọc Luân Hồi Tộc & Hệ",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "sourceFile": "endlesstraveler_keys_relics.yml",
      "material": "AMETHYST_SHARD",
      "lore": [
        "Viên ngọc cổ chứa năng lượng tái sinh huyết thống và ngũ hành.",
        "▸ Chuột phải để mở Giao Diện Đổi Chủng Tộc hoặc Đổi Hệ Nguyên Tố!",
        "✦ Chế tạo: 4 Mảnh Thạch Anh + 2 Kim Cương + 2 Bột Quỷ Lửa + 1 Mắt Ender"
      ],
      "icon": "assets/icons/et_orb_rebirth.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_herb_vital",
      "name": "Thảo Dược Sinh Mệnh",
      "category": "Ẩm Thực, Cá & Huân Chương",
      "sourceFile": "endlesstraveler_food_misc.yml",
      "material": "DRIED_KELP",
      "lore": [
        "Nhánh Sinh Tồn: Thảo dược quý thu thập khi phiêu lưu."
      ],
      "icon": "assets/icons/et_herb_vital.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [
        {
          "chapterId": "leisure_life",
          "chapterTitle": "Lưu Thủy Chi Âm: Sinh Tồn",
          "questTitle": "Hương Vị Ẩm Thực",
          "amount": 3
        }
      ],
      "shop": {
        "amount": 2,
        "buyVault": 160.0,
        "buyCoins": 0,
        "sellVault": 20.0
      }
    },
    {
      "id": "et_stew_traveler",
      "name": "Món Hầm Lữ Khách",
      "category": "Ẩm Thực, Cá & Huân Chương",
      "sourceFile": "endlesstraveler_food_misc.yml",
      "material": "RABBIT_STEW",
      "lore": [
        "Nhánh Sinh Tồn: Bữa ăn ấm áp phục hồi thể lực."
      ],
      "icon": "assets/icons/et_stew_traveler.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [
        {
          "chapterId": "ch1_origin",
          "chapterTitle": "Chương I: 《Bước Chân Khởi Đầu》",
          "questTitle": "Thu Thập Gỗ Khởi Đầu",
          "amount": 2
        },
        {
          "chapterId": "leisure_life",
          "chapterTitle": "Lưu Thủy Chi Âm: Sinh Tồn",
          "questTitle": "Thưởng Thức Mỹ Thực",
          "amount": 3
        }
      ],
      "shop": {
        "amount": 3,
        "buyVault": 180.0,
        "buyCoins": 0,
        "sellVault": 20.0
      }
    },
    {
      "id": "et_honey_cake",
      "name": "Bánh Mật Ngọt",
      "category": "Ẩm Thực, Cá & Huân Chương",
      "sourceFile": "endlesstraveler_food_misc.yml",
      "material": "PUMPKIN_PIE",
      "lore": [
        "Nhánh Sinh Tồn: Đặc sản Thế Giới Mật Ngọt."
      ],
      "icon": "assets/icons/et_honey_cake.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [
        {
          "bossId": "ET_HoneyQueen",
          "bossName": "Ong Chúa Mật Ngọt",
          "chancePct": 100,
          "amount": 3
        }
      ],
      "questRewards": [
        {
          "chapterId": "ch2b_bumblezone",
          "chapterTitle": "Chương II-B: 《Thế Giới Mật Ngọt》",
          "questTitle": "Thu Hoạch Sáp Mật",
          "amount": 3
        },
        {
          "chapterId": "leisure_life",
          "chapterTitle": "Lưu Thủy Chi Âm: Sinh Tồn",
          "questTitle": "Hương Vị Ẩm Thực",
          "amount": 2
        }
      ],
      "shop": {
        "amount": 2,
        "buyVault": 220.0,
        "buyCoins": 0,
        "sellVault": 25.0
      }
    },
    {
      "id": "et_star_fish",
      "name": "Cá Ánh Sao",
      "category": "Ẩm Thực, Cá & Huân Chương",
      "sourceFile": "endlesstraveler_food_misc.yml",
      "material": "TROPICAL_FISH",
      "lore": [
        "Nhánh Sinh Tồn: Loài cá hiếm từ Thời Gian Câu Cá."
      ],
      "icon": "assets/icons/et_star_fish.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [
        {
          "chapterId": "leisure_fishing",
          "chapterTitle": "Thời Gian Câu Cá",
          "questTitle": "Cần Thủ Lữ Khách",
          "amount": 3
        }
      ],
      "shop": null
    },
    {
      "id": "et_trophy_twilight",
      "name": "Huân Chương: Chinh Phục Mộ Quang",
      "category": "Ẩm Thực, Cá & Huân Chương",
      "sourceFile": "endlesstraveler_food_misc.yml",
      "material": "PAPER",
      "lore": [
        "Chứng nhận đã đánh bại các Boss Rừng Mộ Quang."
      ],
      "icon": "assets/icons/et_trophy_twilight.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [
        {
          "chapterId": "ch2_twilight",
          "chapterTitle": "Chương II: 《Rừng Mộ Quang》",
          "questTitle": "Boss: Nữ Hoàng Băng Tuyết",
          "amount": 1
        }
      ],
      "shop": null
    },
    {
      "id": "et_trophy_abyss",
      "name": "Huân Chương: Tiếng Vọng Địa Hạ",
      "category": "Ẩm Thực, Cá & Huân Chương",
      "sourceFile": "endlesstraveler_food_misc.yml",
      "material": "PAPER",
      "lore": [
        "Chứng nhận đã vượt qua Vườn Địa Hạ."
      ],
      "icon": "assets/icons/et_trophy_abyss.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [
        {
          "chapterId": "ch3_undergarden",
          "chapterTitle": "Chương III: 《Vườn Địa Hạ & Viễn Cổ》",
          "questTitle": "Boss: Tiếng Vọng Viễn Cổ",
          "amount": 1
        }
      ],
      "shop": null
    },
    {
      "id": "et_trophy_aether",
      "name": "Huân Chương: Đỉnh Cao Thiên Cảnh",
      "category": "Ẩm Thực, Cá & Huân Chương",
      "sourceFile": "endlesstraveler_food_misc.yml",
      "material": "PAPER",
      "lore": [
        "Chứng nhận đã chinh phục Không Vực Thiên Cảnh."
      ],
      "icon": "assets/icons/et_trophy_aether.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [
        {
          "chapterId": "ch4_aether",
          "chapterTitle": "Chương IV: 《Không Vực Thiên Cảnh》",
          "questTitle": "Boss: Thái Dương Thần",
          "amount": 1
        }
      ],
      "shop": null
    },
    {
      "id": "et_trophy_endless",
      "name": "Huân Chương: Vô Tận Lữ Khách",
      "category": "Ẩm Thực, Cá & Huân Chương",
      "sourceFile": "endlesstraveler_food_misc.yml",
      "material": "PAPER",
      "lore": [
        "Vinh quang tối cao dành cho người hạ Chúa Tể Vô Tận."
      ],
      "icon": "assets/icons/et_trophy_endless.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [
        {
          "chapterId": "ch5_cataclysm",
          "chapterTitle": "Chương V: 《Hư Vô Chi Địa》",
          "questTitle": "Trùm Cuối: Chúa Tể Vô Tận",
          "amount": 1
        }
      ],
      "shop": null
    },
    {
      "id": "et_twilight_carp",
      "name": "Cá Chép Mộ Quang",
      "category": "Ẩm Thực, Cá & Huân Chương",
      "sourceFile": "endlesstraveler_food_misc.yml",
      "material": "COD",
      "lore": [
        "Loài cá quý chỉ cắn câu vào ban đêm hoặc vùng rừng sâu."
      ],
      "icon": "assets/icons/et_twilight_carp.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_abyss_chest",
      "name": "Rương Kho Báu Vực Sâu",
      "category": "Ẩm Thực, Cá & Huân Chương",
      "sourceFile": "endlesstraveler_food_misc.yml",
      "material": "CHEST",
      "lore": [
        "Rương cổ vớt lên từ đáy biển hoặc vùng dị giới.",
        "▸ Chuột phải để mở kho báu!"
      ],
      "icon": "assets/icons/et_abyss_chest.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [
        {
          "chapterId": "leisure_fishing",
          "chapterTitle": "Thời Gian Câu Cá",
          "questTitle": "Săn Rương Vực Sâu",
          "amount": 2
        }
      ],
      "shop": null
    },
    {
      "id": "et_dish_herb_soup",
      "name": "Canh Thảo Dược Sinh Mệnh",
      "category": "Ẩm Thực, Cá & Huân Chương",
      "sourceFile": "endlesstraveler_food_misc.yml",
      "material": "MUSHROOM_STEW",
      "lore": [
        "Món ăn dưỡng sinh nấu từ Thảo Dược Sinh Mệnh.",
        "• Hồi phục HP + tăng tốc độ hồi Mana trong 8 phút."
      ],
      "icon": "assets/icons/et_dish_herb_soup.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_dish_star_feast",
      "name": "Yến Tiệc Cá Ánh Sao",
      "category": "Ẩm Thực, Cá & Huân Chương",
      "sourceFile": "endlesstraveler_food_misc.yml",
      "material": "COOKED_SALMON",
      "lore": [
        "Mỹ thực thượng hạng chế biến từ Cá Ánh Sao.",
        "• Buff Tốc Độ + Hấp Thụ + Hồi Mana mạnh trong 10 phút."
      ],
      "icon": "assets/icons/et_dish_star_feast.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_dish_dragon_steak",
      "name": "Bít Tết Long Hỏa",
      "category": "Ẩm Thực, Cá & Huân Chương",
      "sourceFile": "endlesstraveler_food_misc.yml",
      "material": "COOKED_BEEF",
      "lore": [
        "Món ăn chiến đấu giúp bộc phát sức mạnh.",
        "• Buff Sức Mạnh II + Kháng Lửa + Sinh Lực trong 10 phút."
      ],
      "icon": "assets/icons/et_dish_dragon_steak.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_guide_book",
      "name": "Cẩm Nang Hướng Dẫn Chơi (10 Trang)",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "sourceFile": "GuideBookGui.java",
      "material": "WRITTEN_BOOK",
      "lore": [
        "Sách 10 trang hướng dẫn đầy đủ cách chơi từ A–Z trực tiếp trong game.",
        "Tự động trao khi vào server lần đầu hoặc gõ /et guide give.",
        "✦ Linh Hồn Gắn Kết: Không bị rơi khi chết"
      ],
      "icon": "assets/icons/et_guide_book.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "soulbound": true,
      "droppedBy": [],
      "questRewards": [],
      "shop": null
    }
  ],
  "spellbooks": [
    {
      "itemId": "et_spellbook_fire",
      "spells": [
        {
          "id": "fire_barrage",
          "name": "Hỏa Cầu Liên Hoàn",
          "mana": 22,
          "cooldown": 3,
          "desc": "Bắn 3 quả cầu lửa tỏa hình quạt về phía trước."
        },
        {
          "id": "fire_ring",
          "name": "Vòng Lửa Hủy Diệt",
          "mana": 35,
          "cooldown": 5,
          "desc": "Vòng lửa bán kính 5.5 block gây 11.0 ST phép + thiêu đốt."
        },
        {
          "id": "fire_meteor",
          "name": "Thiên Thạch Rực Cháy",
          "mana": 55,
          "cooldown": 8,
          "desc": "Thiên thạch rơi xuống điểm nhìn (tầm 26 block), gây 18.0 ST phép AOE 5 block + thiêu đốt."
        }
      ]
    },
    {
      "itemId": "et_spellbook_frost",
      "spells": [
        {
          "id": "frost_lance",
          "name": "Băng Thương",
          "mana": 20,
          "cooldown": 3,
          "desc": "Ngọn giáo băng dài 10.8 block gây 9.5 ST phép + Chậm II (4s)."
        },
        {
          "id": "frost_nova_book",
          "name": "Bão Tuyết Cực Hàn",
          "mana": 38,
          "cooldown": 6,
          "desc": "Bão tuyết bán kính 6.5 block gây 13.5 ST phép + Chậm III (6s)."
        },
        {
          "id": "frost_aegis",
          "name": "Giáp Băng Hộ Thân",
          "mana": 40,
          "cooldown": 9,
          "desc": "Tạo giáp băng bản thân: Hấp Thụ II/III (12s) + Kháng Cự I (10s)."
        }
      ]
    },
    {
      "itemId": "et_spellbook_lightning",
      "spells": [
        {
          "id": "thunder_bolt",
          "name": "Tia Sét Nhanh",
          "mana": 24,
          "cooldown": 3,
          "desc": "Giáng tia sét tầm 26 block gây 13.0 ST phép AOE 3.8 block."
        },
        {
          "id": "thunder_step",
          "name": "Lôi Bộ Xung Kích",
          "mana": 28,
          "cooldown": 4,
          "desc": "Lướt điện về phía trước, gây 10.0 ST phép lên quái gần."
        },
        {
          "id": "thunder_storm",
          "name": "Thiên Lôi Cuồng Bạo",
          "mana": 55,
          "cooldown": 8,
          "desc": "Triệu hồi thiên lôi đánh tất cả kẻ địch trong bán kính 9 block (16.5 ST phép/mục tiêu)."
        }
      ]
    },
    {
      "itemId": "et_spellbook_void",
      "spells": [
        {
          "id": "void_blink",
          "name": "Dịch Chuyển Bóng Tối",
          "mana": 22,
          "cooldown": 4,
          "desc": "Dịch chuyển tức thời xuyên không lên tới 8 block (miễn sát thương rơi)."
        },
        {
          "id": "void_hole",
          "name": "Hố Đen Hư Vô",
          "mana": 45,
          "cooldown": 7,
          "desc": "Tạo Hố Đen tầm 22 block hút quái bán kính 7.5 block về tâm, gây 13.0 ST phép + Héo Mòn II."
        },
        {
          "id": "void_slash",
          "name": "Sóng Âm Viễn Cổ",
          "mana": 40,
          "cooldown": 5,
          "desc": "Bắn Sóng Âm Viễn Cổ 14 block gây 14.0 ST phép + Yếu I."
        }
      ]
    },
    {
      "itemId": "et_spellbook_holy",
      "spells": [
        {
          "id": "holy_heal",
          "name": "Thánh Quang Chữa Lành",
          "mana": 25,
          "cooldown": 4,
          "desc": "Chữa lành ngay lập tức +7.0 HP (nhân theo Sức Mạnh Phép)."
        },
        {
          "id": "holy_circle",
          "name": "Vòng Tròn Ban Phước",
          "mana": 42,
          "cooldown": 7,
          "desc": "Vòng thánh bán kính 6 block: hồi máu + Hấp Thụ cho đồng minh & gây 10.0 ST lên quái."
        },
        {
          "id": "holy_judgement",
          "name": "Ánh Sáng Phán Quyết",
          "mana": 52,
          "cooldown": 8,
          "desc": "Gọi cột thánh quang tầm 24 block gây 17.5 ST phép AOE 5.5 block + Phát Sáng."
        }
      ]
    }
  ],
  "chapters": [
    {
      "id": "ch1_origin",
      "branch": "MAIN",
      "order": 1,
      "title": "Chương I: 《Bước Chân Khởi Đầu》",
      "subtitle": "Khám phá thế giới, rèn trang bị và hạ Hộ Vệ Rừng Sâu",
      "lore": [
        "Bạn tỉnh dậy giữa đại lục Vô Tận Giới rộng lớn.",
        "Hãy dựng trại, rèn vũ khí đầu tiên và chứng minh bản thân trước Hộ Vệ Rừng Sâu."
      ],
      "unlockedByDefault": true,
      "prerequisiteChapter": "",
      "nextChapters": [
        "ch2_twilight",
        "ch2b_bumblezone"
      ],
      "quests": [
        {
          "id": "q1_wood",
          "title": "Thu Thập Gỗ Khởi Đầu",
          "description": [
            "Thu thập 16x Gỗ Sồi (OAK_LOG) để dựng trại.",
            "Click vào nhiệm vụ khi đủ vật phẩm trong túi để nộp!"
          ],
          "type": "COLLECT_ITEM",
          "target": "OAK_LOG",
          "amount": 16,
          "consumeItems": true,
          "prerequisites": [],
          "rewards": {
            "vault": 150.0,
            "coins": 2,
            "xp": 50,
            "title": "",
            "items": [
              {
                "itemId": "et_blade_origin",
                "name": "Kiếm Khởi Nguyên Lữ Khách",
                "icon": "assets/icons/et_blade_origin.png",
                "amount": 1
              },
              {
                "itemId": "et_stew_traveler",
                "name": "Món Hầm Lữ Khách",
                "icon": "assets/icons/et_stew_traveler.png",
                "amount": 2
              }
            ]
          }
        },
        {
          "id": "q1_iron",
          "title": "Rèn Giũa Tinh Thần",
          "description": [
            "Thu thập 8x Phôi Sắt (IRON_INGOT)."
          ],
          "type": "COLLECT_ITEM",
          "target": "IRON_INGOT",
          "amount": 8,
          "consumeItems": true,
          "prerequisites": [
            "q1_wood"
          ],
          "rewards": {
            "vault": 250.0,
            "coins": 3,
            "xp": 80,
            "title": "",
            "items": [
              {
                "itemId": "et_summon_guardian",
                "name": "Đá Triệu Hồi: Hộ Vệ Rừng Sâu",
                "icon": "assets/icons/et_summon_guardian.png",
                "amount": 1
              },
              {
                "itemId": "et_mana_elixir",
                "name": "Linh Dịch Mana",
                "icon": "assets/icons/et_mana_elixir.png",
                "amount": 2
              },
              {
                "itemId": "et_belt_lantern",
                "name": "Đai Đèn Thắt Lưng",
                "icon": "assets/icons/et_belt_lantern.png",
                "amount": 1
              }
            ]
          }
        },
        {
          "id": "q1_level",
          "title": "Trưởng Thành Qua Thử Thách",
          "description": [
            "Đạt cấp độ kinh nghiệm Level 5."
          ],
          "type": "REACH_LEVEL",
          "target": "LEVEL",
          "amount": 5,
          "consumeItems": false,
          "prerequisites": [
            "q1_wood"
          ],
          "rewards": {
            "vault": 200.0,
            "coins": 2,
            "xp": 100,
            "title": "",
            "items": [
              {
                "itemId": "et_upgrade_stone",
                "name": "Đá Tinh Luyện Dị Giới",
                "icon": "assets/icons/et_upgrade_stone.png",
                "amount": 2
              }
            ]
          }
        },
        {
          "id": "q1_guardian",
          "title": "Boss Chương I: Hộ Vệ Rừng Sâu",
          "description": [
            "Dùng Đá Triệu Hồi: Hộ Vệ Rừng Sâu và hạ gục nó!"
          ],
          "type": "KILL_MYTHIC_BOSS",
          "target": "ET_ForestGuardian",
          "amount": 1,
          "consumeItems": false,
          "prerequisites": [
            "q1_iron",
            "q1_level"
          ],
          "rewards": {
            "vault": 600.0,
            "coins": 5,
            "xp": 250,
            "title": "[Lữ Khách Khởi Nguyên]",
            "items": [
              {
                "itemId": "et_key_twilight",
                "name": "Ấn Ký Rừng Mộ Quang",
                "icon": "assets/icons/et_key_twilight.png",
                "amount": 1
              },
              {
                "itemId": "et_summon_naga",
                "name": "Đá Triệu Hồi: Xà Vương Mộ Quang",
                "icon": "assets/icons/et_summon_naga.png",
                "amount": 1
              },
              {
                "itemId": "et_summon_honeyqueen",
                "name": "Đá Triệu Hồi: Ong Chúa Mật Ngọt",
                "icon": "assets/icons/et_summon_honeyqueen.png",
                "amount": 1
              }
            ]
          }
        }
      ]
    },
    {
      "id": "ch2_twilight",
      "branch": "MAIN",
      "order": 2,
      "title": "Chương II: 《Rừng Mộ Quang》",
      "subtitle": "Đặt chân vào Rừng Hoàng Hôn và đánh bại 3 Đại Thủ Lĩnh",
      "lore": [
        "Màn sương tím phủ kín cánh rừng cổ đại không bao giờ thấy mặt trời.",
        "Xà Vương, Pháp Sư Bất Tử và Nữ Hoàng Băng Tuyết đang canh giữ bí mật của nơi đây."
      ],
      "unlockedByDefault": false,
      "prerequisiteChapter": "ch1_origin",
      "nextChapters": [
        "ch3_undergarden",
        "ch2c_minecells"
      ],
      "quests": [
        {
          "id": "q2_visit",
          "title": "Khám Phá Vùng Đất Mới",
          "description": [
            "Khám phá 3 quần xã sinh thái (Biomes) mới trên đại lục."
          ],
          "type": "DISCOVER_BIOME",
          "target": "ANY",
          "amount": 3,
          "consumeItems": false,
          "prerequisites": [],
          "rewards": {
            "vault": 300.0,
            "coins": 3,
            "xp": 120,
            "title": "",
            "items": []
          }
        },
        {
          "id": "q2_naga",
          "title": "Boss: Xà Vương Mộ Quang",
          "description": [
            "Hạ gục Xà Vương Mộ Quang (ET_TwilightNaga)."
          ],
          "type": "KILL_MYTHIC_BOSS",
          "target": "ET_TwilightNaga",
          "amount": 1,
          "consumeItems": false,
          "prerequisites": [
            "q2_visit"
          ],
          "rewards": {
            "vault": 900.0,
            "coins": 6,
            "xp": 350,
            "title": "",
            "items": [
              {
                "itemId": "et_blade_twilight",
                "name": "Kiếm Huyết Nguyệt Mộ Quang",
                "icon": "assets/icons/et_blade_twilight.png",
                "amount": 1
              },
              {
                "itemId": "et_summon_lich",
                "name": "Đá Triệu Hồi: Pháp Sư Bất Tử",
                "icon": "assets/icons/et_summon_lich.png",
                "amount": 1
              }
            ]
          }
        },
        {
          "id": "q2_lich",
          "title": "Boss: Pháp Sư Bất Tử",
          "description": [
            "Hạ gục Pháp Sư Bất Tử (ET_TwilightLich)."
          ],
          "type": "KILL_MYTHIC_BOSS",
          "target": "ET_TwilightLich",
          "amount": 1,
          "consumeItems": false,
          "prerequisites": [
            "q2_naga"
          ],
          "rewards": {
            "vault": 1200.0,
            "coins": 8,
            "xp": 450,
            "title": "",
            "items": [
              {
                "itemId": "et_staff_lich",
                "name": "Quyền Trượng Bất Tử",
                "icon": "assets/icons/et_staff_lich.png",
                "amount": 1
              },
              {
                "itemId": "et_summon_snowqueen",
                "name": "Đá Triệu Hồi: Nữ Hoàng Băng Tuyết",
                "icon": "assets/icons/et_summon_snowqueen.png",
                "amount": 1
              },
              {
                "itemId": "et_spellbook_fire",
                "name": "Sách Phép: Hỏa Ngục",
                "icon": "assets/icons/et_spellbook_fire.png",
                "amount": 1
              }
            ]
          }
        },
        {
          "id": "q2_snowqueen",
          "title": "Boss: Nữ Hoàng Băng Tuyết",
          "description": [
            "Chinh phục Cung Điện Băng và hạ Nữ Hoàng Băng Tuyết."
          ],
          "type": "KILL_MYTHIC_BOSS",
          "target": "ET_SnowQueen",
          "amount": 1,
          "consumeItems": false,
          "prerequisites": [
            "q2_lich"
          ],
          "rewards": {
            "vault": 1500.0,
            "coins": 10,
            "xp": 600,
            "title": "[Kẻ Chinh Phục Mộ Quang]",
            "items": [
              {
                "itemId": "et_key_undergarden",
                "name": "Ấn Ký Vườn Địa Hạ",
                "icon": "assets/icons/et_key_undergarden.png",
                "amount": 1
              },
              {
                "itemId": "et_trophy_twilight",
                "name": "Huân Chương: Chinh Phục Mộ Quang",
                "icon": "assets/icons/et_trophy_twilight.png",
                "amount": 1
              },
              {
                "itemId": "et_summon_forgotten",
                "name": "Đá Triệu Hồi: Kẻ Quên Lãng",
                "icon": "assets/icons/et_summon_forgotten.png",
                "amount": 1
              },
              {
                "itemId": "et_summon_cellwarden",
                "name": "Đá Triệu Hồi: Cai Ngục Tế Bào",
                "icon": "assets/icons/et_summon_cellwarden.png",
                "amount": 1
              }
            ]
          }
        }
      ]
    },
    {
      "id": "ch2b_bumblezone",
      "branch": "MAIN",
      "order": 3,
      "title": "Chương II-B: 《Thế Giới Mật Ngọt》",
      "subtitle": "Vương quốc mật ong vàng óng và Ong Chúa Mật Ngọt",
      "lore": [
        "Sau cánh cổng mật ngọt là vương quốc rực rỡ của loài ong khổng lồ.",
        "Thu thập mật ong, nướng Bánh Mật Ngọt và khiêu chiến Ong Chúa!"
      ],
      "unlockedByDefault": false,
      "prerequisiteChapter": "ch1_origin",
      "nextChapters": [],
      "quests": [
        {
          "id": "q2b_honey",
          "title": "Thu Hoạch Sáp Mật",
          "description": [
            "Thu thập 12x Sáp Ong (HONEYCOMB)."
          ],
          "type": "COLLECT_ITEM",
          "target": "HONEYCOMB",
          "amount": 12,
          "consumeItems": true,
          "prerequisites": [],
          "rewards": {
            "vault": 400.0,
            "coins": 4,
            "xp": 150,
            "title": "",
            "items": [
              {
                "itemId": "et_honey_cake",
                "name": "Bánh Mật Ngọt",
                "icon": "assets/icons/et_honey_cake.png",
                "amount": 3
              }
            ]
          }
        },
        {
          "id": "q2b_queen",
          "title": "Boss: Ong Chúa Mật Ngọt",
          "description": [
            "Dùng Đá Triệu Hồi: Ong Chúa Mật Ngọt và đánh bại nó."
          ],
          "type": "KILL_MYTHIC_BOSS",
          "target": "ET_HoneyQueen",
          "amount": 1,
          "consumeItems": false,
          "prerequisites": [
            "q2b_honey"
          ],
          "rewards": {
            "vault": 1100.0,
            "coins": 7,
            "xp": 400,
            "title": "[Vệ Sĩ Mật Ngọt]",
            "items": [
              {
                "itemId": "et_amulet_vitality",
                "name": "Dây Chuyền Sinh Lực",
                "icon": "assets/icons/et_amulet_vitality.png",
                "amount": 1
              },
              {
                "itemId": "et_crown_honey",
                "name": "Vương Miện Ong Chúa",
                "icon": "assets/icons/et_crown_honey.png",
                "amount": 1
              }
            ]
          }
        }
      ]
    },
    {
      "id": "ch2c_minecells",
      "branch": "MAIN",
      "order": 4,
      "title": "Chương II-C: 《Hầm Ngục Tế Bào》",
      "subtitle": "Đột kích ngục tối tử thần và hạ Cai Ngục Tế Bào",
      "lore": [
        "Lấy cảm hứng từ hầm ngục Mine Cells: không đường lui, chỉ có chiến đấu.",
        "Cường hóa vũ khí tại Lò Rèn và tiêu diệt Cai Ngục Tế Bào!"
      ],
      "unlockedByDefault": false,
      "prerequisiteChapter": "ch2_twilight",
      "nextChapters": [],
      "quests": [
        {
          "id": "q2c_forge",
          "title": "Rèn Sắc Lưỡi Kiếm",
          "description": [
            "Cường hóa trang bị tại Lò Rèn (/et forge) thành công 2 lần."
          ],
          "type": "ENHANCE_ITEM",
          "target": "ANY",
          "amount": 2,
          "consumeItems": false,
          "prerequisites": [],
          "rewards": {
            "vault": 600.0,
            "coins": 5,
            "xp": 220,
            "title": "",
            "items": [
              {
                "itemId": "et_upgrade_stone",
                "name": "Đá Tinh Luyện Dị Giới",
                "icon": "assets/icons/et_upgrade_stone.png",
                "amount": 3
              }
            ]
          }
        },
        {
          "id": "q2c_warden",
          "title": "Boss: Cai Ngục Tế Bào",
          "description": [
            "Đánh bại Cai Ngục Tế Bào (ET_CellWarden)."
          ],
          "type": "KILL_MYTHIC_BOSS",
          "target": "ET_CellWarden",
          "amount": 1,
          "consumeItems": false,
          "prerequisites": [
            "q2c_forge"
          ],
          "rewards": {
            "vault": 1600.0,
            "coins": 9,
            "xp": 550,
            "title": "[Kẻ Phá Ngục]",
            "items": [
              {
                "itemId": "et_ring_vampiric",
                "name": "Nhẫn Huyết Nguyệt",
                "icon": "assets/icons/et_ring_vampiric.png",
                "amount": 1
              },
              {
                "itemId": "et_spellbook_void",
                "name": "Sách Phép: Hư Không",
                "icon": "assets/icons/et_spellbook_void.png",
                "amount": 1
              }
            ]
          }
        }
      ]
    },
    {
      "id": "ch3_undergarden",
      "branch": "MAIN",
      "order": 5,
      "title": "Chương III: 《Vườn Địa Hạ & Viễn Cổ》",
      "subtitle": "Lặn sâu xuống vực thẳm nơi Tiếng Vọng Viễn Cổ ngủ yên",
      "lore": [
        "Dưới lòng đất sâu thẳm, những khối Sculk cổ xưa đang thì thầm.",
        "Kẻ Quên Lãng và Tiếng Vọng Viễn Cổ đang chờ thử thách bản lĩnh của bạn."
      ],
      "unlockedByDefault": false,
      "prerequisiteChapter": "ch2_twilight",
      "nextChapters": [
        "ch4_aether"
      ],
      "quests": [
        {
          "id": "q3_visit",
          "title": "Chuẩn Bị Tiến Xuống Địa Ngục",
          "description": [
            "Thu thập 10x Hắc Diện Thạch (OBSIDIAN) để mở cổng Địa Ngục."
          ],
          "type": "COLLECT_ITEM",
          "target": "OBSIDIAN",
          "amount": 10,
          "consumeItems": false,
          "prerequisites": [],
          "rewards": {
            "vault": 500.0,
            "coins": 4,
            "xp": 200,
            "title": "",
            "items": []
          }
        },
        {
          "id": "q3_forgotten",
          "title": "Boss: Kẻ Quên Lãng",
          "description": [
            "Hạ gục Kẻ Quên Lãng (ET_ForgottenGuardian)."
          ],
          "type": "KILL_MYTHIC_BOSS",
          "target": "ET_ForgottenGuardian",
          "amount": 1,
          "consumeItems": false,
          "prerequisites": [
            "q3_visit"
          ],
          "rewards": {
            "vault": 1800.0,
            "coins": 10,
            "xp": 700,
            "title": "",
            "items": [
              {
                "itemId": "et_summon_echo",
                "name": "Đá Triệu Hồi: Tiếng Vọng Viễn Cổ",
                "icon": "assets/icons/et_summon_echo.png",
                "amount": 1
              },
              {
                "itemId": "et_mana_elixir",
                "name": "Linh Dịch Mana",
                "icon": "assets/icons/et_mana_elixir.png",
                "amount": 3
              }
            ]
          }
        },
        {
          "id": "q3_echo",
          "title": "Boss: Tiếng Vọng Viễn Cổ",
          "description": [
            "Đánh bại Tiếng Vọng Viễn Cổ (ET_AncientEcho)."
          ],
          "type": "KILL_MYTHIC_BOSS",
          "target": "ET_AncientEcho",
          "amount": 1,
          "consumeItems": false,
          "prerequisites": [
            "q3_forgotten"
          ],
          "rewards": {
            "vault": 2400.0,
            "coins": 12,
            "xp": 900,
            "title": "[Thủ Hộ Viễn Cổ]",
            "items": [
              {
                "itemId": "et_blade_echo",
                "name": "Đại Kiếm Vực Thẳm Viễn Cổ",
                "icon": "assets/icons/et_blade_echo.png",
                "amount": 1
              },
              {
                "itemId": "et_key_aether",
                "name": "Ấn Ký Không Vực Thiên Cảnh",
                "icon": "assets/icons/et_key_aether.png",
                "amount": 1
              },
              {
                "itemId": "et_trophy_abyss",
                "name": "Huân Chương: Tiếng Vọng Địa Hạ",
                "icon": "assets/icons/et_trophy_abyss.png",
                "amount": 1
              },
              {
                "itemId": "et_summon_valkyrie",
                "name": "Đá Triệu Hồi: Nữ Thần Valkyrie",
                "icon": "assets/icons/et_summon_valkyrie.png",
                "amount": 1
              }
            ]
          }
        }
      ]
    },
    {
      "id": "ch4_aether",
      "branch": "MAIN",
      "order": 6,
      "title": "Chương IV: 《Không Vực Thiên Cảnh》",
      "subtitle": "Chạm tới tầng mây và đối đầu các Chiến Thần Ánh Sáng",
      "lore": [
        "Vượt lên trên những tầng mây là thiên giới rực rỡ ánh vàng.",
        "Chỉ những chiến binh vượt qua Nữ Thần Valkyrie và Thái Dương Thần mới chạm được đỉnh cao."
      ],
      "unlockedByDefault": false,
      "prerequisiteChapter": "ch3_undergarden",
      "nextChapters": [
        "ch5_cataclysm",
        "ch4b_starlight"
      ],
      "quests": [
        {
          "id": "q4_visit",
          "title": "Thử Thách Đẳng Cấp Lữ Khách",
          "description": [
            "Đạt cấp độ kinh nghiệm Level 25 để sẵn sàng đối đầu Chiến Thần."
          ],
          "type": "REACH_LEVEL",
          "target": "LEVEL",
          "amount": 25,
          "consumeItems": false,
          "prerequisites": [],
          "rewards": {
            "vault": 800.0,
            "coins": 6,
            "xp": 350,
            "title": "",
            "items": []
          }
        },
        {
          "id": "q4_valkyrie",
          "title": "Boss: Nữ Thần Valkyrie",
          "description": [
            "Hạ gục Nữ Thần Chiến Tranh Valkyrie (ET_ValkyrieQueen)."
          ],
          "type": "KILL_MYTHIC_BOSS",
          "target": "ET_ValkyrieQueen",
          "amount": 1,
          "consumeItems": false,
          "prerequisites": [
            "q4_visit"
          ],
          "rewards": {
            "vault": 3000.0,
            "coins": 15,
            "xp": 1100,
            "title": "",
            "items": [
              {
                "itemId": "et_spear_valkyrie",
                "name": "Thương Thần Valkyrie",
                "icon": "assets/icons/et_spear_valkyrie.png",
                "amount": 1
              },
              {
                "itemId": "et_summon_sunspirit",
                "name": "Đá Triệu Hồi: Thái Dương Thần",
                "icon": "assets/icons/et_summon_sunspirit.png",
                "amount": 1
              },
              {
                "itemId": "et_spellbook_lightning",
                "name": "Sách Phép: Thiên Lôi",
                "icon": "assets/icons/et_spellbook_lightning.png",
                "amount": 1
              }
            ]
          }
        },
        {
          "id": "q4_sunspirit",
          "title": "Boss: Thái Dương Thần",
          "description": [
            "Đánh bại Thái Dương Thần (ET_SunSpirit)."
          ],
          "type": "KILL_MYTHIC_BOSS",
          "target": "ET_SunSpirit",
          "amount": 1,
          "consumeItems": false,
          "prerequisites": [
            "q4_valkyrie"
          ],
          "rewards": {
            "vault": 3800.0,
            "coins": 18,
            "xp": 1400,
            "title": "[Chiến Binh Thiên Giới]",
            "items": [
              {
                "itemId": "et_shield_aether",
                "name": "Khiên Thánh Thiên Cảnh",
                "icon": "assets/icons/et_shield_aether.png",
                "amount": 1
              },
              {
                "itemId": "et_key_cataclysm",
                "name": "Ấn Ký Hư Vô Chi Địa",
                "icon": "assets/icons/et_key_cataclysm.png",
                "amount": 1
              },
              {
                "itemId": "et_trophy_aether",
                "name": "Huân Chương: Đỉnh Cao Thiên Cảnh",
                "icon": "assets/icons/et_trophy_aether.png",
                "amount": 1
              },
              {
                "itemId": "et_summon_frostfire",
                "name": "Đá Triệu Hồi: Hỏa Băng Song Đế",
                "icon": "assets/icons/et_summon_frostfire.png",
                "amount": 1
              },
              {
                "itemId": "et_summon_starlight",
                "name": "Đá Triệu Hồi: Vệ Binh Tinh Tú",
                "icon": "assets/icons/et_summon_starlight.png",
                "amount": 1
              }
            ]
          }
        }
      ]
    },
    {
      "id": "ch4b_starlight",
      "branch": "MAIN",
      "order": 7,
      "title": "Chương IV-B: 《Phồn Tinh Điểm Đăng》",
      "subtitle": "Thắp sáng tinh tú và đánh bại Vệ Binh Tinh Tú",
      "lore": [
        "Giữa bầu trời sao bất tận, Tháp Ánh Sao lưu giữ nguồn ma lực cổ xưa.",
        "Đánh bại Vệ Binh Tinh Tú để nhận Thánh Vật Ánh Sao và Sách Phép Thánh Quang."
      ],
      "unlockedByDefault": false,
      "prerequisiteChapter": "ch4_aether",
      "nextChapters": [],
      "quests": [
        {
          "id": "q4b_explore",
          "title": "Khám Phá Quần Xã",
          "description": [
            "Đặt chân qua 12 quần xã (Biomes) khác nhau."
          ],
          "type": "DISCOVER_BIOME",
          "target": "ANY",
          "amount": 12,
          "consumeItems": false,
          "prerequisites": [],
          "rewards": {
            "vault": 1200.0,
            "coins": 8,
            "xp": 500,
            "title": "",
            "items": [
              {
                "itemId": "et_emblem_scholar",
                "name": "Huy Hiệu Học Giả",
                "icon": "assets/icons/et_emblem_scholar.png",
                "amount": 1
              }
            ]
          }
        },
        {
          "id": "q4b_starlight",
          "title": "Boss: Vệ Binh Tinh Tú",
          "description": [
            "Hạ gục Vệ Binh Tinh Tú (ET_StarlightGolem)."
          ],
          "type": "KILL_MYTHIC_BOSS",
          "target": "ET_StarlightGolem",
          "amount": 1,
          "consumeItems": false,
          "prerequisites": [
            "q4b_explore"
          ],
          "rewards": {
            "vault": 4200.0,
            "coins": 18,
            "xp": 1500,
            "title": "[Người Thắp Sao]",
            "items": [
              {
                "itemId": "et_spellbook_holy",
                "name": "Sách Phép: Thánh Quang",
                "icon": "assets/icons/et_spellbook_holy.png",
                "amount": 1
              },
              {
                "itemId": "et_crown_starlight",
                "name": "Vương Miện Tinh Tú",
                "icon": "assets/icons/et_crown_starlight.png",
                "amount": 1
              }
            ]
          }
        }
      ]
    },
    {
      "id": "ch5_cataclysm",
      "branch": "MAIN",
      "order": 8,
      "title": "Chương V: 《Hư Vô Chi Địa》",
      "subtitle": "Chương cuối của hành trình Vô Tận Lữ Khách",
      "lore": [
        "Mọi con đường đều hội tụ tại Hư Vô Chi Địa — nơi tận cùng của không gian và thời gian.",
        "Hạ gục Hỏa Băng Song Đế và Chúa Tể Vô Tận để viết nên truyền thuyết!"
      ],
      "unlockedByDefault": false,
      "prerequisiteChapter": "ch4_aether",
      "nextChapters": [],
      "quests": [
        {
          "id": "q5_visit",
          "title": "Mở Cổng The End (Stellarity)",
          "description": [
            "Thu thập 12x Mắt Ender (ENDER_EYE) để khai mở Cổng The End."
          ],
          "type": "COLLECT_ITEM",
          "target": "ENDER_EYE",
          "amount": 12,
          "consumeItems": false,
          "prerequisites": [],
          "rewards": {
            "vault": 1200.0,
            "coins": 10,
            "xp": 500,
            "title": "",
            "items": [
              {
                "itemId": "et_summon_overlord",
                "name": "Ấn Ký Triệu Hồi: Chúa Tể Vô Tận",
                "icon": "assets/icons/et_summon_overlord.png",
                "amount": 1
              }
            ]
          }
        },
        {
          "id": "q5_frostfire",
          "title": "Boss: Hỏa Băng Song Đế",
          "description": [
            "Hạ gục Hỏa Băng Song Đế (ET_FrostfireLord)."
          ],
          "type": "KILL_MYTHIC_BOSS",
          "target": "ET_FrostfireLord",
          "amount": 1,
          "consumeItems": false,
          "prerequisites": [
            "q5_visit"
          ],
          "rewards": {
            "vault": 4500.0,
            "coins": 20,
            "xp": 1800,
            "title": "",
            "items": [
              {
                "itemId": "et_upgrade_stone",
                "name": "Đá Tinh Luyện Dị Giới",
                "icon": "assets/icons/et_upgrade_stone.png",
                "amount": 10
              }
            ]
          }
        },
        {
          "id": "q5_overlord",
          "title": "Trùm Cuối: Chúa Tể Vô Tận",
          "description": [
            "Đánh bại Chúa Tể Vô Tận (ET_EndlessOverlord)!"
          ],
          "type": "KILL_MYTHIC_BOSS",
          "target": "ET_EndlessOverlord",
          "amount": 1,
          "consumeItems": false,
          "prerequisites": [
            "q5_frostfire"
          ],
          "rewards": {
            "vault": 10000.0,
            "coins": 50,
            "xp": 3500,
            "title": "[Vô Tận Lữ Khách]",
            "items": [
              {
                "itemId": "et_greatsword_endless",
                "name": "Đại Kiếm Vô Tận Lữ Khách",
                "icon": "assets/icons/et_greatsword_endless.png",
                "amount": 1
              },
              {
                "itemId": "et_crown_overlord",
                "name": "Vương Miện Chúa Tể Vô Tận",
                "icon": "assets/icons/et_crown_overlord.png",
                "amount": 1
              },
              {
                "itemId": "et_trophy_endless",
                "name": "Huân Chương: Vô Tận Lữ Khách",
                "icon": "assets/icons/et_trophy_endless.png",
                "amount": 1
              },
              {
                "itemId": "et_emblem_endless",
                "name": "Huy Hiệu Vô Tận",
                "icon": "assets/icons/et_emblem_endless.png",
                "amount": 1
              }
            ]
          }
        }
      ]
    },
    {
      "id": "combat_trials",
      "branch": "COMBAT",
      "order": 1,
      "title": "Chiến Đấu Phiên: Khảo Nghiệm",
      "subtitle": "Săn quái vật và thử thách bản thân",
      "lore": [
        "Thanh tẩy lũ quái vật bóng tối đang hoành hành trên đại lục."
      ],
      "unlockedByDefault": true,
      "prerequisiteChapter": "",
      "nextChapters": [],
      "quests": [
        {
          "id": "qc_undead",
          "title": "Thanh Trừng Bóng Tối",
          "description": [
            "Tiêu diệt 25x Zombie."
          ],
          "type": "KILL_MOB",
          "target": "ZOMBIE",
          "amount": 25,
          "consumeItems": false,
          "prerequisites": [],
          "rewards": {
            "vault": 400.0,
            "coins": 4,
            "xp": 150,
            "title": "",
            "items": [
              {
                "itemId": "et_mana_elixir",
                "name": "Linh Dịch Mana",
                "icon": "assets/icons/et_mana_elixir.png",
                "amount": 2
              }
            ]
          }
        },
        {
          "id": "qc_skeleton",
          "title": "Xạ Thủ Xương Khô",
          "description": [
            "Tiêu diệt 25x Skeleton."
          ],
          "type": "KILL_MOB",
          "target": "SKELETON",
          "amount": 25,
          "consumeItems": false,
          "prerequisites": [],
          "rewards": {
            "vault": 450.0,
            "coins": 4,
            "xp": 160,
            "title": "",
            "items": [
              {
                "itemId": "et_upgrade_stone",
                "name": "Đá Tinh Luyện Dị Giới",
                "icon": "assets/icons/et_upgrade_stone.png",
                "amount": 3
              }
            ]
          }
        },
        {
          "id": "qc_enderman",
          "title": "Thợ Săn Enderman",
          "description": [
            "Tiêu diệt 12x Enderman."
          ],
          "type": "KILL_MOB",
          "target": "ENDERMAN",
          "amount": 12,
          "consumeItems": false,
          "prerequisites": [],
          "rewards": {
            "vault": 800.0,
            "coins": 8,
            "xp": 300,
            "title": "[Thợ Săn Dị Giới]",
            "items": []
          }
        }
      ]
    },
    {
      "id": "combat_icefire",
      "branch": "COMBAT",
      "order": 2,
      "title": "Khúc Ca Băng Hỏa",
      "subtitle": "Săn lùng Băng Long và Hỏa Long huyền thoại",
      "lore": [
        "Hai loài cự long đối lập giữa băng hàn và lửa ngục đang trỗi dậy."
      ],
      "unlockedByDefault": true,
      "prerequisiteChapter": "",
      "nextChapters": [],
      "quests": [
        {
          "id": "qci_frost",
          "title": "Săn Băng Long Viễn Cổ",
          "description": [
            "Hạ gục Băng Long Viễn Cổ (ET_FrostDragon)."
          ],
          "type": "KILL_MYTHIC_BOSS",
          "target": "ET_FrostDragon",
          "amount": 1,
          "consumeItems": false,
          "prerequisites": [],
          "rewards": {
            "vault": 2800.0,
            "coins": 12,
            "xp": 1000,
            "title": "",
            "items": [
              {
                "itemId": "et_spellbook_frost",
                "name": "Sách Phép: Băng Hàn",
                "icon": "assets/icons/et_spellbook_frost.png",
                "amount": 1
              }
            ]
          }
        },
        {
          "id": "qci_fire",
          "title": "Săn Hỏa Long Luyện Ngục",
          "description": [
            "Hạ gục Hỏa Long Luyện Ngục (ET_FireDragon)."
          ],
          "type": "KILL_MYTHIC_BOSS",
          "target": "ET_FireDragon",
          "amount": 1,
          "consumeItems": false,
          "prerequisites": [],
          "rewards": {
            "vault": 3000.0,
            "coins": 14,
            "xp": 1100,
            "title": "[Kỵ Sĩ Diệt Long]",
            "items": [
              {
                "itemId": "et_ring_power",
                "name": "Nhẫn Sức Mạnh",
                "icon": "assets/icons/et_ring_power.png",
                "amount": 1
              }
            ]
          }
        }
      ]
    },
    {
      "id": "combat_suppression",
      "branch": "COMBAT",
      "order": 3,
      "title": "Trấn Áp Dị Giới (World Boss)",
      "subtitle": "Tham gia sự kiện World Boss toàn server",
      "lore": [
        "Mỗi khi World Boss xuất hiện, các Lữ Khách hãy hợp sức tiêu diệt!"
      ],
      "unlockedByDefault": true,
      "prerequisiteChapter": "",
      "nextChapters": [],
      "quests": [
        {
          "id": "qcs_worldboss",
          "title": "Chiến Công Trấn Áp",
          "description": [
            "Hạ gục thành công 1 World Boss bất kỳ."
          ],
          "type": "KILL_WORLD_BOSS",
          "target": "ANY",
          "amount": 1,
          "consumeItems": false,
          "prerequisites": [],
          "rewards": {
            "vault": 2500.0,
            "coins": 15,
            "xp": 900,
            "title": "[Thủ Hộ Lục Địa]",
            "items": [
              {
                "itemId": "et_upgrade_stone",
                "name": "Đá Tinh Luyện Dị Giới",
                "icon": "assets/icons/et_upgrade_stone.png",
                "amount": 5
              }
            ]
          }
        }
      ]
    },
    {
      "id": "combat_confluence",
      "branch": "COMBAT",
      "order": 4,
      "title": "Hội Lưu Lai Thế: Tam Vương",
      "subtitle": "Khiêu chiến Vua Slime, Thiết Giáp Cổ Đại & Lãnh Chúa Bí Ngô",
      "lore": [
        "Ba thủ lĩnh dị giới bước ra từ vết nứt Hội Lưu đang ẩn nấp trong các hầm ngục."
      ],
      "unlockedByDefault": true,
      "prerequisiteChapter": "",
      "nextChapters": [],
      "quests": [
        {
          "id": "qcf_slime",
          "title": "Boss: Vua Slime Hội Lưu",
          "description": [
            "Hạ gục Vua Slime Hội Lưu (ET_KingSlime)."
          ],
          "type": "KILL_MYTHIC_BOSS",
          "target": "ET_KingSlime",
          "amount": 1,
          "consumeItems": false,
          "prerequisites": [],
          "rewards": {
            "vault": 1800.0,
            "coins": 8,
            "xp": 600,
            "title": "",
            "items": [
              {
                "itemId": "et_backpack",
                "name": "Ba Lô Vô Tận Lữ Khách",
                "icon": "assets/icons/et_backpack.png",
                "amount": 1
              },
              {
                "itemId": "et_crown_slime",
                "name": "Vương Miện Vua Slime",
                "icon": "assets/icons/et_crown_slime.png",
                "amount": 1
              }
            ]
          }
        },
        {
          "id": "qcf_wroughtnaut",
          "title": "Boss: Thiết Giáp Cổ Đại",
          "description": [
            "Hạ gục Thiết Giáp Cổ Đại (ET_Wroughtnaut)."
          ],
          "type": "KILL_MYTHIC_BOSS",
          "target": "ET_Wroughtnaut",
          "amount": 1,
          "consumeItems": false,
          "prerequisites": [],
          "rewards": {
            "vault": 3000.0,
            "coins": 12,
            "xp": 1000,
            "title": "",
            "items": [
              {
                "itemId": "et_gauntlet_titan",
                "name": "Thiết Quyền Titan",
                "icon": "assets/icons/et_gauntlet_titan.png",
                "amount": 1
              }
            ]
          }
        },
        {
          "id": "qcf_pumpkin",
          "title": "Boss: Lãnh Chúa Bí Ngô",
          "description": [
            "Hạ gục Lãnh Chúa Bí Ngô (ET_PumpkinLord)."
          ],
          "type": "KILL_MYTHIC_BOSS",
          "target": "ET_PumpkinLord",
          "amount": 1,
          "consumeItems": false,
          "prerequisites": [],
          "rewards": {
            "vault": 2800.0,
            "coins": 12,
            "xp": 950,
            "title": "[Kẻ Phá Hội Lưu]",
            "items": [
              {
                "itemId": "et_waystone_scroll",
                "name": "Cuộn Đá Dịch Chuyển (Waystone)",
                "icon": "assets/icons/et_waystone_scroll.png",
                "amount": 1
              }
            ]
          }
        }
      ]
    },
    {
      "id": "leisure_life",
      "branch": "LEISURE",
      "order": 1,
      "title": "Lưu Thủy Chi Âm: Sinh Tồn",
      "subtitle": "Thảo dược, bánh mì và mỹ thực cơ bản",
      "lore": [
        "Tạm gác lại binh đao để tận hưởng cuộc sống thanh bình của Lữ Khách."
      ],
      "unlockedByDefault": true,
      "prerequisiteChapter": "",
      "nextChapters": [],
      "quests": [
        {
          "id": "ql_craft_bread",
          "title": "Hương Vị Ẩm Thực",
          "description": [
            "Chế tạo 12x Bánh Mì (BREAD)."
          ],
          "type": "CRAFT_ITEM",
          "target": "BREAD",
          "amount": 12,
          "consumeItems": false,
          "prerequisites": [],
          "rewards": {
            "vault": 250.0,
            "coins": 3,
            "xp": 90,
            "title": "",
            "items": [
              {
                "itemId": "et_honey_cake",
                "name": "Bánh Mật Ngọt",
                "icon": "assets/icons/et_honey_cake.png",
                "amount": 2
              },
              {
                "itemId": "et_herb_vital",
                "name": "Thảo Dược Sinh Mệnh",
                "icon": "assets/icons/et_herb_vital.png",
                "amount": 3
              }
            ]
          }
        },
        {
          "id": "ql_eat",
          "title": "Thưởng Thức Mỹ Thực",
          "description": [
            "Ăn 10 món ăn bất kỳ để hồi sức."
          ],
          "type": "CONSUME_ITEM",
          "target": "ANY",
          "amount": 10,
          "consumeItems": false,
          "prerequisites": [],
          "rewards": {
            "vault": 300.0,
            "coins": 3,
            "xp": 100,
            "title": "[Lữ Khách Thảnh Thơi]",
            "items": [
              {
                "itemId": "et_stew_traveler",
                "name": "Món Hầm Lữ Khách",
                "icon": "assets/icons/et_stew_traveler.png",
                "amount": 3
              }
            ]
          }
        }
      ]
    },
    {
      "id": "leisure_fishing",
      "branch": "LEISURE",
      "order": 2,
      "title": "Thời Gian Câu Cá",
      "subtitle": "Thả cần bên bờ hồ và săn kho báu đáy biển",
      "lore": [
        "Những loài cá ánh sao và rương kho báu cổ chỉ lộ diện với người kiên nhẫn."
      ],
      "unlockedByDefault": true,
      "prerequisiteChapter": "",
      "nextChapters": [],
      "quests": [
        {
          "id": "ql_fish",
          "title": "Cần Thủ Lữ Khách",
          "description": [
            "Câu thành công 10 lần bất kỳ."
          ],
          "type": "FISH_COUNT",
          "target": "ANY",
          "amount": 10,
          "consumeItems": false,
          "prerequisites": [],
          "rewards": {
            "vault": 350.0,
            "coins": 4,
            "xp": 120,
            "title": "",
            "items": [
              {
                "itemId": "et_star_fish",
                "name": "Cá Ánh Sao",
                "icon": "assets/icons/et_star_fish.png",
                "amount": 3
              }
            ]
          }
        },
        {
          "id": "ql_fish_master",
          "title": "Săn Rương Vực Sâu",
          "description": [
            "Câu thành công 30 lần để săn Cá Chép Mộ Quang & Rương Vực Sâu."
          ],
          "type": "FISH_COUNT",
          "target": "ANY",
          "amount": 30,
          "consumeItems": false,
          "prerequisites": [
            "ql_fish"
          ],
          "rewards": {
            "vault": 900.0,
            "coins": 8,
            "xp": 350,
            "title": "[Ngư Phủ Huyền Thoại]",
            "items": [
              {
                "itemId": "et_abyss_chest",
                "name": "Rương Kho Báu Vực Sâu",
                "icon": "assets/icons/et_abyss_chest.png",
                "amount": 2
              }
            ]
          }
        }
      ]
    },
    {
      "id": "leisure_cooking",
      "branch": "LEISURE",
      "order": 3,
      "title": "Mỹ Thực & Thần Nông",
      "subtitle": "Thu thập thảo dược và nấu ăn tại Nồi Nấu (/et cook)",
      "lore": [
        "Phá cỏ dại hoặc lá cây để hái Thảo Dược Sinh Mệnh, rồi nấu món ăn tăng Mana!"
      ],
      "unlockedByDefault": true,
      "prerequisiteChapter": "",
      "nextChapters": [],
      "quests": [
        {
          "id": "ql_cook_soup",
          "title": "Đầu Bếp Thảo Dược",
          "description": [
            "Nấu 2x Canh Thảo Dược tại Nồi Nấu (/et cook)."
          ],
          "type": "COOK_DISH",
          "target": "et_dish_herb_soup",
          "amount": 2,
          "consumeItems": false,
          "prerequisites": [],
          "rewards": {
            "vault": 500.0,
            "coins": 5,
            "xp": 200,
            "title": "",
            "items": [
              {
                "itemId": "et_ring_mana",
                "name": "Nhẫn Ma Lực",
                "icon": "assets/icons/et_ring_mana.png",
                "amount": 1
              }
            ]
          }
        },
        {
          "id": "ql_cook_feast",
          "title": "Đệ Nhất Đầu Bếp",
          "description": [
            "Nấu 1x Yến Tiệc Cá Ánh Sao tại Nồi Nấu (/et cook)."
          ],
          "type": "COOK_DISH",
          "target": "et_dish_star_feast",
          "amount": 1,
          "consumeItems": false,
          "prerequisites": [
            "ql_cook_soup"
          ],
          "rewards": {
            "vault": 800.0,
            "coins": 7,
            "xp": 300,
            "title": "[Thần Nông Mỹ Thực]",
            "items": [
              {
                "itemId": "et_hat_chef",
                "name": "Mũ Đầu Bếp Hoàng Gia",
                "icon": "assets/icons/et_hat_chef.png",
                "amount": 1
              }
            ]
          }
        }
      ]
    },
    {
      "id": "leisure_companions",
      "branch": "LEISURE",
      "order": 4,
      "title": "Bạn Đồng Hành Thân Thiết",
      "subtitle": "Triệu hồi và nâng cấp Bạn Đồng Hành (/et pet)",
      "lore": [
        "Một người bạn đồng hành trung thành sẽ giúp bạn nhặt đồ, chiến đấu và hồi Mana."
      ],
      "unlockedByDefault": true,
      "prerequisiteChapter": "",
      "nextChapters": [],
      "quests": [
        {
          "id": "ql_upgrade_pet",
          "title": "Gắn Kết Đồng Hành",
          "description": [
            "Nâng cấp Bạn Đồng Hành (/et pet) thành công 1 lần."
          ],
          "type": "UPGRADE_PET",
          "target": "ANY",
          "amount": 1,
          "consumeItems": false,
          "prerequisites": [],
          "rewards": {
            "vault": 600.0,
            "coins": 6,
            "xp": 250,
            "title": "[Tri Kỷ Lữ Khách]",
            "items": [
              {
                "itemId": "et_amulet_wind",
                "name": "Dây Chuyền Phong Thần",
                "icon": "assets/icons/et_amulet_wind.png",
                "amount": 1
              }
            ]
          }
        }
      ]
    }
  ],
  "shop": [
    {
      "key": "handbook",
      "itemId": "et_handbook",
      "name": "Sổ Tay Vô Tận Lữ Khách",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "icon": "assets/icons/et_handbook.png",
      "amount": 1,
      "buyVault": 50.0,
      "buyCoins": 0,
      "sellVault": 0.0
    },
    {
      "key": "mana_elixir",
      "itemId": "et_mana_elixir",
      "name": "Linh Dịch Mana",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "icon": "assets/icons/et_mana_elixir.png",
      "amount": 2,
      "buyVault": 250.0,
      "buyCoins": 1,
      "sellVault": 40.0
    },
    {
      "key": "upgrade_stone",
      "itemId": "et_upgrade_stone",
      "name": "Đá Tinh Luyện Dị Giới",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "icon": "assets/icons/et_upgrade_stone.png",
      "amount": 1,
      "buyVault": 450.0,
      "buyCoins": 2,
      "sellVault": 120.0
    },
    {
      "key": "herb_vital",
      "itemId": "et_herb_vital",
      "name": "Thảo Dược Sinh Mệnh",
      "category": "Ẩm Thực, Cá & Huân Chương",
      "icon": "assets/icons/et_herb_vital.png",
      "amount": 2,
      "buyVault": 160.0,
      "buyCoins": 0,
      "sellVault": 20.0
    },
    {
      "key": "stew_traveler",
      "itemId": "et_stew_traveler",
      "name": "Món Hầm Lữ Khách",
      "category": "Ẩm Thực, Cá & Huân Chương",
      "icon": "assets/icons/et_stew_traveler.png",
      "amount": 3,
      "buyVault": 180.0,
      "buyCoins": 0,
      "sellVault": 20.0
    },
    {
      "key": "honey_cake",
      "itemId": "et_honey_cake",
      "name": "Bánh Mật Ngọt",
      "category": "Ẩm Thực, Cá & Huân Chương",
      "icon": "assets/icons/et_honey_cake.png",
      "amount": 2,
      "buyVault": 220.0,
      "buyCoins": 0,
      "sellVault": 25.0
    },
    {
      "key": "summon_guardian",
      "itemId": "et_summon_guardian",
      "name": "Đá Triệu Hồi: Hộ Vệ Rừng Sâu",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "icon": "assets/icons/et_summon_guardian.png",
      "amount": 1,
      "buyVault": 400.0,
      "buyCoins": 1,
      "sellVault": 0.0
    },
    {
      "key": "summon_naga",
      "itemId": "et_summon_naga",
      "name": "Đá Triệu Hồi: Xà Vương Mộ Quang",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "icon": "assets/icons/et_summon_naga.png",
      "amount": 1,
      "buyVault": 800.0,
      "buyCoins": 2,
      "sellVault": 0.0
    },
    {
      "key": "summon_honeyqueen",
      "itemId": "et_summon_honeyqueen",
      "name": "Đá Triệu Hồi: Ong Chúa Mật Ngọt",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "icon": "assets/icons/et_summon_honeyqueen.png",
      "amount": 1,
      "buyVault": 900.0,
      "buyCoins": 2,
      "sellVault": 0.0
    },
    {
      "key": "summon_lich",
      "itemId": "et_summon_lich",
      "name": "Đá Triệu Hồi: Pháp Sư Bất Tử",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "icon": "assets/icons/et_summon_lich.png",
      "amount": 1,
      "buyVault": 1000.0,
      "buyCoins": 3,
      "sellVault": 0.0
    },
    {
      "key": "summon_snowqueen",
      "itemId": "et_summon_snowqueen",
      "name": "Đá Triệu Hồi: Nữ Hoàng Băng Tuyết",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "icon": "assets/icons/et_summon_snowqueen.png",
      "amount": 1,
      "buyVault": 1200.0,
      "buyCoins": 3,
      "sellVault": 0.0
    },
    {
      "key": "summon_cellwarden",
      "itemId": "et_summon_cellwarden",
      "name": "Đá Triệu Hồi: Cai Ngục Tế Bào",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "icon": "assets/icons/et_summon_cellwarden.png",
      "amount": 1,
      "buyVault": 1400.0,
      "buyCoins": 3,
      "sellVault": 0.0
    },
    {
      "key": "summon_forgotten",
      "itemId": "et_summon_forgotten",
      "name": "Đá Triệu Hồi: Kẻ Quên Lãng",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "icon": "assets/icons/et_summon_forgotten.png",
      "amount": 1,
      "buyVault": 1600.0,
      "buyCoins": 4,
      "sellVault": 0.0
    },
    {
      "key": "summon_echo",
      "itemId": "et_summon_echo",
      "name": "Đá Triệu Hồi: Tiếng Vọng Viễn Cổ",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "icon": "assets/icons/et_summon_echo.png",
      "amount": 1,
      "buyVault": 2000.0,
      "buyCoins": 5,
      "sellVault": 0.0
    },
    {
      "key": "summon_valkyrie",
      "itemId": "et_summon_valkyrie",
      "name": "Đá Triệu Hồi: Nữ Thần Valkyrie",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "icon": "assets/icons/et_summon_valkyrie.png",
      "amount": 1,
      "buyVault": 2600.0,
      "buyCoins": 6,
      "sellVault": 0.0
    },
    {
      "key": "summon_sunspirit",
      "itemId": "et_summon_sunspirit",
      "name": "Đá Triệu Hồi: Thái Dương Thần",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "icon": "assets/icons/et_summon_sunspirit.png",
      "amount": 1,
      "buyVault": 3000.0,
      "buyCoins": 7,
      "sellVault": 0.0
    },
    {
      "key": "summon_frostdragon",
      "itemId": "et_summon_frostdragon",
      "name": "Đá Triệu Hồi: Băng Long Viễn Cổ",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "icon": "assets/icons/et_summon_frostdragon.png",
      "amount": 1,
      "buyVault": 3200.0,
      "buyCoins": 7,
      "sellVault": 0.0
    },
    {
      "key": "summon_firedragon",
      "itemId": "et_summon_firedragon",
      "name": "Đá Triệu Hồi: Hỏa Long Luyện Ngục",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "icon": "assets/icons/et_summon_firedragon.png",
      "amount": 1,
      "buyVault": 3400.0,
      "buyCoins": 8,
      "sellVault": 0.0
    },
    {
      "key": "summon_starlight",
      "itemId": "et_summon_starlight",
      "name": "Đá Triệu Hồi: Vệ Binh Tinh Tú",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "icon": "assets/icons/et_summon_starlight.png",
      "amount": 1,
      "buyVault": 3600.0,
      "buyCoins": 8,
      "sellVault": 0.0
    },
    {
      "key": "summon_frostfire",
      "itemId": "et_summon_frostfire",
      "name": "Đá Triệu Hồi: Hỏa Băng Song Đế",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "icon": "assets/icons/et_summon_frostfire.png",
      "amount": 1,
      "buyVault": 3800.0,
      "buyCoins": 8,
      "sellVault": 0.0
    },
    {
      "key": "summon_overlord",
      "itemId": "et_summon_overlord",
      "name": "Ấn Ký Triệu Hồi: Chúa Tể Vô Tận",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "icon": "assets/icons/et_summon_overlord.png",
      "amount": 1,
      "buyVault": 5000.0,
      "buyCoins": 12,
      "sellVault": 0.0
    },
    {
      "key": "blade_twilight",
      "itemId": "et_blade_twilight",
      "name": "Kiếm Huyết Nguyệt Mộ Quang",
      "category": "Vũ Khí & Khiên 3D",
      "icon": "assets/icons/et_blade_twilight.png",
      "amount": 1,
      "buyVault": 2500.0,
      "buyCoins": 8,
      "sellVault": 500.0
    },
    {
      "key": "staff_lich",
      "itemId": "et_staff_lich",
      "name": "Quyền Trượng Bất Tử",
      "category": "Vũ Khí & Khiên 3D",
      "icon": "assets/icons/et_staff_lich.png",
      "amount": 1,
      "buyVault": 3200.0,
      "buyCoins": 10,
      "sellVault": 600.0
    },
    {
      "key": "staff_frost",
      "itemId": "et_staff_frost",
      "name": "Trượng Băng Tuyết Nữ Hoàng",
      "category": "Vũ Khí & Khiên 3D",
      "icon": "assets/icons/et_staff_frost.png",
      "amount": 1,
      "buyVault": 3500.0,
      "buyCoins": 10,
      "sellVault": 650.0
    },
    {
      "key": "blade_echo",
      "itemId": "et_blade_echo",
      "name": "Đại Kiếm Vực Thẳm Viễn Cổ",
      "category": "Vũ Khí & Khiên 3D",
      "icon": "assets/icons/et_blade_echo.png",
      "amount": 1,
      "buyVault": 5500.0,
      "buyCoins": 15,
      "sellVault": 1000.0
    },
    {
      "key": "spear_valkyrie",
      "itemId": "et_spear_valkyrie",
      "name": "Thương Thần Valkyrie",
      "category": "Vũ Khí & Khiên 3D",
      "icon": "assets/icons/et_spear_valkyrie.png",
      "amount": 1,
      "buyVault": 7500.0,
      "buyCoins": 20,
      "sellVault": 1400.0
    },
    {
      "key": "spellbook_fire",
      "itemId": "et_spellbook_fire",
      "name": "Sách Phép: Hỏa Ngục",
      "category": "Sách Phép Cổ Đại",
      "icon": "assets/icons/et_spellbook_fire.png",
      "amount": 1,
      "buyVault": 2800.0,
      "buyCoins": 8,
      "sellVault": 500.0
    },
    {
      "key": "spellbook_frost",
      "itemId": "et_spellbook_frost",
      "name": "Sách Phép: Băng Hàn",
      "category": "Sách Phép Cổ Đại",
      "icon": "assets/icons/et_spellbook_frost.png",
      "amount": 1,
      "buyVault": 2800.0,
      "buyCoins": 8,
      "sellVault": 500.0
    },
    {
      "key": "spellbook_lightning",
      "itemId": "et_spellbook_lightning",
      "name": "Sách Phép: Thiên Lôi",
      "category": "Sách Phép Cổ Đại",
      "icon": "assets/icons/et_spellbook_lightning.png",
      "amount": 1,
      "buyVault": 3400.0,
      "buyCoins": 10,
      "sellVault": 650.0
    },
    {
      "key": "spellbook_void",
      "itemId": "et_spellbook_void",
      "name": "Sách Phép: Hư Không",
      "category": "Sách Phép Cổ Đại",
      "icon": "assets/icons/et_spellbook_void.png",
      "amount": 1,
      "buyVault": 4200.0,
      "buyCoins": 12,
      "sellVault": 800.0
    },
    {
      "key": "spellbook_holy",
      "itemId": "et_spellbook_holy",
      "name": "Sách Phép: Thánh Quang",
      "category": "Sách Phép Cổ Đại",
      "icon": "assets/icons/et_spellbook_holy.png",
      "amount": 1,
      "buyVault": 4200.0,
      "buyCoins": 12,
      "sellVault": 800.0
    },
    {
      "key": "ring_mana",
      "itemId": "et_ring_mana",
      "name": "Nhẫn Ma Lực",
      "category": "Phụ Kiện Curios",
      "icon": "assets/icons/et_ring_mana.png",
      "amount": 1,
      "buyVault": 2200.0,
      "buyCoins": 6,
      "sellVault": 400.0
    },
    {
      "key": "ring_power",
      "itemId": "et_ring_power",
      "name": "Nhẫn Sức Mạnh",
      "category": "Phụ Kiện Curios",
      "icon": "assets/icons/et_ring_power.png",
      "amount": 1,
      "buyVault": 2600.0,
      "buyCoins": 8,
      "sellVault": 500.0
    },
    {
      "key": "ring_vampiric",
      "itemId": "et_ring_vampiric",
      "name": "Nhẫn Huyết Nguyệt",
      "category": "Phụ Kiện Curios",
      "icon": "assets/icons/et_ring_vampiric.png",
      "amount": 1,
      "buyVault": 3500.0,
      "buyCoins": 10,
      "sellVault": 700.0
    },
    {
      "key": "amulet_vitality",
      "itemId": "et_amulet_vitality",
      "name": "Dây Chuyền Sinh Lực",
      "category": "Phụ Kiện Curios",
      "icon": "assets/icons/et_amulet_vitality.png",
      "amount": 1,
      "buyVault": 2400.0,
      "buyCoins": 7,
      "sellVault": 450.0
    },
    {
      "key": "amulet_wind",
      "itemId": "et_amulet_wind",
      "name": "Dây Chuyền Phong Thần",
      "category": "Phụ Kiện Curios",
      "icon": "assets/icons/et_amulet_wind.png",
      "amount": 1,
      "buyVault": 2400.0,
      "buyCoins": 7,
      "sellVault": 450.0
    },
    {
      "key": "belt_lantern",
      "itemId": "et_belt_lantern",
      "name": "Đai Đèn Thắt Lưng",
      "category": "Phụ Kiện Curios",
      "icon": "assets/icons/et_belt_lantern.png",
      "amount": 1,
      "buyVault": 1800.0,
      "buyCoins": 5,
      "sellVault": 350.0
    },
    {
      "key": "emblem_scholar",
      "itemId": "et_emblem_scholar",
      "name": "Huy Hiệu Học Giả",
      "category": "Phụ Kiện Curios",
      "icon": "assets/icons/et_emblem_scholar.png",
      "amount": 1,
      "buyVault": 3000.0,
      "buyCoins": 9,
      "sellVault": 600.0
    },
    {
      "key": "backpack",
      "itemId": "et_backpack",
      "name": "Ba Lô Vô Tận Lữ Khách",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "icon": "assets/icons/et_backpack.png",
      "amount": 1,
      "buyVault": 1500.0,
      "buyCoins": 4,
      "sellVault": 0.0
    },
    {
      "key": "waystone_scroll",
      "itemId": "et_waystone_scroll",
      "name": "Cuộn Đá Dịch Chuyển (Waystone)",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "icon": "assets/icons/et_waystone_scroll.png",
      "amount": 1,
      "buyVault": 900.0,
      "buyCoins": 2,
      "sellVault": 0.0
    },
    {
      "key": "summon_kingslime",
      "itemId": "et_summon_kingslime",
      "name": "Đá Triệu Hồi: Vua Slime Hội Lưu",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "icon": "assets/icons/et_summon_kingslime.png",
      "amount": 1,
      "buyVault": 1300.0,
      "buyCoins": 3,
      "sellVault": 0.0
    },
    {
      "key": "summon_wroughtnaut",
      "itemId": "et_summon_wroughtnaut",
      "name": "Đá Triệu Hồi: Thiết Giáp Cổ Đại",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "icon": "assets/icons/et_summon_wroughtnaut.png",
      "amount": 1,
      "buyVault": 2400.0,
      "buyCoins": 6,
      "sellVault": 0.0
    },
    {
      "key": "summon_pumpkinlord",
      "itemId": "et_summon_pumpkinlord",
      "name": "Đá Triệu Hồi: Lãnh Chúa Bí Ngô",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "icon": "assets/icons/et_summon_pumpkinlord.png",
      "amount": 1,
      "buyVault": 2200.0,
      "buyCoins": 5,
      "sellVault": 0.0
    },
    {
      "key": "scythe_reaper",
      "itemId": "et_scythe_reaper",
      "name": "Lưỡi Hái Tử Thần Hel",
      "category": "Vũ Khí & Khiên 3D",
      "icon": "assets/icons/et_scythe_reaper.png",
      "amount": 1,
      "buyVault": 4800.0,
      "buyCoins": 14,
      "sellVault": 950.0
    },
    {
      "key": "greatsword_surtr",
      "itemId": "et_greatsword_surtr",
      "name": "Hỏa Kiếm Surtr Luyện Ngục",
      "category": "Vũ Khí & Khiên 3D",
      "icon": "assets/icons/et_greatsword_surtr.png",
      "amount": 1,
      "buyVault": 6200.0,
      "buyCoins": 17,
      "sellVault": 1200.0
    },
    {
      "key": "trident_aegir",
      "itemId": "et_trident_aegir",
      "name": "Đinh Ba Hải Thần Aegir",
      "category": "Vũ Khí & Khiên 3D",
      "icon": "assets/icons/et_trident_aegir.png",
      "amount": 1,
      "buyVault": 5200.0,
      "buyCoins": 15,
      "sellVault": 1000.0
    },
    {
      "key": "hammer_mjolnir",
      "itemId": "et_hammer_mjolnir",
      "name": "Thần Chùy Mjolnir",
      "category": "Vũ Khí & Khiên 3D",
      "icon": "assets/icons/et_hammer_mjolnir.png",
      "amount": 1,
      "buyVault": 5800.0,
      "buyCoins": 16,
      "sellVault": 1100.0
    },
    {
      "key": "dagger_shadow",
      "itemId": "et_dagger_shadow",
      "name": "Đoản Đao Hắc Ám",
      "category": "Vũ Khí & Khiên 3D",
      "icon": "assets/icons/et_dagger_shadow.png",
      "amount": 1,
      "buyVault": 2400.0,
      "buyCoins": 7,
      "sellVault": 450.0
    },
    {
      "key": "staff_snake",
      "itemId": "et_staff_snake",
      "name": "Trượng Hắc Xà Jormungandr",
      "category": "Vũ Khí & Khiên 3D",
      "icon": "assets/icons/et_staff_snake.png",
      "amount": 1,
      "buyVault": 3000.0,
      "buyCoins": 9,
      "sellVault": 580.0
    },
    {
      "key": "gauntlet_titan",
      "itemId": "et_gauntlet_titan",
      "name": "Thiết Quyền Titan",
      "category": "Vũ Khí & Khiên 3D",
      "icon": "assets/icons/et_gauntlet_titan.png",
      "amount": 1,
      "buyVault": 4500.0,
      "buyCoins": 12,
      "sellVault": 850.0
    },
    {
      "key": "staff_anubis",
      "itemId": "et_staff_anubis",
      "name": "Quyền Trượng Thần Anubis",
      "category": "Vũ Khí & Khiên 3D",
      "icon": "assets/icons/et_staff_anubis.png",
      "amount": 1,
      "buyVault": 4600.0,
      "buyCoins": 13,
      "sellVault": 900.0
    },
    {
      "key": "shield_medusa",
      "itemId": "et_shield_medusa",
      "name": "Khiên Hóa Đá Medusa",
      "category": "Vũ Khí & Khiên 3D",
      "icon": "assets/icons/et_shield_medusa.png",
      "amount": 1,
      "buyVault": 3600.0,
      "buyCoins": 10,
      "sellVault": 700.0
    }
  ],
  "mechanics": {
    "combat": {
      "combo": [
        {
          "step": "Đòn 1",
          "multiplier": "100%",
          "desc": "Chém thường kèm hiệu ứng quét kiếm (khi thanh hồi chiêu >= 75%, trong cửa sổ 2.6 giây)."
        },
        {
          "step": "Đòn 2",
          "multiplier": "115%",
          "desc": "Chí mạng mạnh mẽ (+15% ST + âm thanh Strong Attack + tia Crit)."
        },
        {
          "step": "Đòn 3 (Kết liễu)",
          "multiplier": "135% + 60% AOE",
          "desc": "Bùng nổ AOE bán kính 3.2 block quét 60% sát thương sang mọi quái xung quanh (không đánh trúng Pet/người chơi)."
        }
      ],
      "parry": {
        "window": "≤ 1.0 giây đầu tiên sau khi giơ khiên đỡ đòn",
        "damageReduction": "Giảm 85% sát thương nhận vào (chỉ chịu 15%)",
        "manaGain": "+15 Mana mỗi lần Parry thành công",
        "shields": [
          {
            "name": "Khiên Thường (Vanilla)",
            "reflect": "5.5 ST",
            "bonus": "Hất văng kẻ địch lùi lại"
          },
          {
            "name": "Khiên Hóa Đá Medusa (et_shield_medusa)",
            "reflect": "8.0 ST",
            "bonus": "Hóa đá: Chậm IV + Yếu II trong 4 giây"
          },
          {
            "name": "Khiên Thánh Thiên Cảnh (et_shield_aether)",
            "reflect": "10.0 ST",
            "bonus": "Phản sát thương cao nhất + hất văng mạnh"
          }
        ]
      }
    },
    "forge": [
      {
        "targetLevel": 1,
        "stones": 1,
        "vault": 300,
        "coins": 0,
        "chancePct": 100,
        "bonusMeleeDmg": 1.2,
        "bonusSpellPct": 8
      },
      {
        "targetLevel": 2,
        "stones": 1,
        "vault": 600,
        "coins": 0,
        "chancePct": 100,
        "bonusMeleeDmg": 2.4,
        "bonusSpellPct": 16
      },
      {
        "targetLevel": 3,
        "stones": 2,
        "vault": 900,
        "coins": 0,
        "chancePct": 100,
        "bonusMeleeDmg": 3.6,
        "bonusSpellPct": 24
      },
      {
        "targetLevel": 4,
        "stones": 2,
        "vault": 1200,
        "coins": 0,
        "chancePct": 100,
        "bonusMeleeDmg": 4.8,
        "bonusSpellPct": 32
      },
      {
        "targetLevel": 5,
        "stones": 3,
        "vault": 1500,
        "coins": 0,
        "chancePct": 100,
        "bonusMeleeDmg": 6.0,
        "bonusSpellPct": 40
      },
      {
        "targetLevel": 6,
        "stones": 3,
        "vault": 1800,
        "coins": 2,
        "chancePct": 85,
        "bonusMeleeDmg": 7.2,
        "bonusSpellPct": 48
      },
      {
        "targetLevel": 7,
        "stones": 4,
        "vault": 2100,
        "coins": 3,
        "chancePct": 75,
        "bonusMeleeDmg": 8.4,
        "bonusSpellPct": 56
      },
      {
        "targetLevel": 8,
        "stones": 4,
        "vault": 2400,
        "coins": 4,
        "chancePct": 65,
        "bonusMeleeDmg": 9.6,
        "bonusSpellPct": 64
      },
      {
        "targetLevel": 9,
        "stones": 5,
        "vault": 2700,
        "coins": 5,
        "chancePct": 55,
        "bonusMeleeDmg": 10.8,
        "bonusSpellPct": 72
      },
      {
        "targetLevel": 10,
        "stones": 5,
        "vault": 3000,
        "coins": 6,
        "chancePct": 45,
        "bonusMeleeDmg": 12.0,
        "bonusSpellPct": 80
      }
    ],
    "cooking": [
      {
        "id": "stew_traveler",
        "resultItemId": "et_stew_traveler",
        "name": "Món Hầm Lữ Khách",
        "icon": "assets/icons/et_stew_traveler.png",
        "effects": [
          "• Hồi phục I (5 phút) + No lâu"
        ],
        "ingredients": [
          {
            "itemId": "CARROT",
            "name": "Carrot",
            "icon": "",
            "amount": 2
          },
          {
            "itemId": "POTATO",
            "name": "Potato",
            "icon": "",
            "amount": 2
          }
        ]
      },
      {
        "id": "honey_cake",
        "resultItemId": "et_honey_cake",
        "name": "Bánh Mật Ngọt",
        "icon": "assets/icons/et_honey_cake.png",
        "effects": [
          "• Tốc Độ I (6 phút) + Dùng nâng cấp Pet!"
        ],
        "ingredients": [
          {
            "itemId": "WHEAT",
            "name": "Wheat",
            "icon": "",
            "amount": 3
          },
          {
            "itemId": "SUGAR",
            "name": "Sugar",
            "icon": "",
            "amount": 2
          }
        ]
      },
      {
        "id": "dish_herb_soup",
        "resultItemId": "et_dish_herb_soup",
        "name": "Canh Thảo Dược Sinh Mệnh",
        "icon": "assets/icons/et_dish_herb_soup.png",
        "effects": [
          "• Hồi phục II (8 phút) + +3.0 Mana/giây"
        ],
        "ingredients": [
          {
            "itemId": "et_herb_vital",
            "name": "Thảo Dược Sinh Mệnh",
            "icon": "assets/icons/et_herb_vital.png",
            "amount": 2
          },
          {
            "itemId": "BROWN_MUSHROOM",
            "name": "Brown Mushroom",
            "icon": "",
            "amount": 2
          }
        ]
      },
      {
        "id": "dish_star_feast",
        "resultItemId": "et_dish_star_feast",
        "name": "Yến Tiệc Cá Ánh Sao",
        "icon": "assets/icons/et_dish_star_feast.png",
        "effects": [
          "• Tốc Độ II + Hấp Thụ II + +5.0 Mana/giây (10 phút)"
        ],
        "ingredients": [
          {
            "itemId": "et_star_fish",
            "name": "Cá Ánh Sao",
            "icon": "assets/icons/et_star_fish.png",
            "amount": 1
          },
          {
            "itemId": "et_herb_vital",
            "name": "Thảo Dược Sinh Mệnh",
            "icon": "assets/icons/et_herb_vital.png",
            "amount": 1
          }
        ]
      },
      {
        "id": "dish_dragon_steak",
        "resultItemId": "et_dish_dragon_steak",
        "name": "Bít Tết Long Hỏa",
        "icon": "assets/icons/et_dish_dragon_steak.png",
        "effects": [
          "• Sức Mạnh II + Kháng Lửa + Sinh Lực (10 phút)"
        ],
        "ingredients": [
          {
            "itemId": "COOKED_BEEF",
            "name": "Cooked Beef",
            "icon": "",
            "amount": 2
          },
          {
            "itemId": "BLAZE_POWDER",
            "name": "Blaze Powder",
            "icon": "",
            "amount": 1
          }
        ]
      }
    ],
    "pets": {
      "list": [
        {
          "id": "ALLAY",
          "name": "Tiên Linh Hộ Mệnh",
          "entityType": "ALLAY",
          "summary": "Tự nhặt vật phẩm rơi + hồi HP nhẹ cho chủ nhân.",
          "abilityDetail": "Nhặt vật phẩm rơi trong bán kính (4 + Lv) block & hồi (0.35 × Lv) HP/giây cho chủ.",
          "buyVault": 1500.0,
          "buyCoins": 5,
          "baseHp": 30,
          "hpPerLevel": 8,
          "hpByLevel": [
            30,
            38,
            46,
            54,
            62
          ]
        },
        {
          "id": "WOLF",
          "name": "Chiến Lang Bóng Đêm",
          "entityType": "WOLF",
          "summary": "Cắn kẻ địch lân cận + tăng tốc độ di chuyển.",
          "abilityDetail": "Buff Tốc Độ I vĩnh viễn + cắn quái bán kính 8 block gây (3.0 + 1.8 × Lv) sát thương/giây.",
          "buyVault": 2800.0,
          "buyCoins": 8,
          "baseHp": 45,
          "hpPerLevel": 12,
          "hpByLevel": [
            45,
            57,
            69,
            81,
            93
          ]
        },
        {
          "id": "FOX",
          "name": "Linh Hồ Cửu Vĩ",
          "entityType": "FOX",
          "summary": "Tăng tốc độ hồi Mana mỗi giây cho chủ nhân.",
          "abilityDetail": "Hồi thêm +(0.6 × Lv) Mana/giây (+0.6 đến +3.0 Mana/giây) cho chủ nhân.",
          "buyVault": 2000.0,
          "buyCoins": 6,
          "baseHp": 32,
          "hpPerLevel": 8,
          "hpByLevel": [
            32,
            40,
            48,
            56,
            64
          ]
        },
        {
          "id": "BREEZE",
          "name": "Phong Linh Pháp Sư",
          "entityType": "BREEZE",
          "summary": "Bắn luồng gió phép đẩy lùi và gây sát thương quái.",
          "abilityDetail": "Bắn luồng gió bán kính 10 block gây (4.0 + 2.0 × Lv) sát thương & đẩy lùi kẻ địch.",
          "buyVault": 3500.0,
          "buyCoins": 10,
          "baseHp": 40,
          "hpPerLevel": 10,
          "hpByLevel": [
            40,
            50,
            60,
            70,
            80
          ]
        }
      ],
      "respawnCooldownSec": 120,
      "maxLevel": 5,
      "upgradeFormula": "Cần (Cấp hiện tại + 1) Bánh Mật Ngọt + (Cấp hiện tại × 2) Xu Lữ Khách",
      "rules": [
        "Phải mua vĩnh viễn từng Pet bằng Tiền Vault + Xu Lữ Khách mới có thể triệu hồi.",
        "Mỗi Pet sở hữu thanh Máu riêng (❤ hiện trên đầu) tăng mạnh theo cấp Lv.1–Lv.5.",
        "Chủ nhân miễn nhiễm đánh nhầm Pet (Friendly-fire chặn 100%), Pet tự hồi nhẹ 0.5 HP/s khi ngoài giao tranh 6s.",
        "Nếu Pet bị Boss/Quái đánh hết máu, phải chờ 120 giây hồi sinh mới gọi lại được."
      ]
    },
    "fishing": {
      "rates": [
        {
          "itemId": "et_star_fish",
          "name": "Cá Ánh Sao",
          "icon": "assets/icons/et_star_fish.png",
          "chance": "22%",
          "condition": "Câu cá ở bất kỳ vùng nước nào"
        },
        {
          "itemId": "et_twilight_carp",
          "name": "Cá Chép Mộ Quang",
          "icon": "assets/icons/et_twilight_carp.png",
          "chance": "15%",
          "condition": "Câu cá ở bất kỳ vùng nước nào"
        },
        {
          "itemId": "et_abyss_chest",
          "name": "Rương Kho Báu Vực Sâu",
          "icon": "assets/icons/et_abyss_chest.png",
          "chance": "8%",
          "condition": "Vùng nước Biển/Deep, độ cao Y < 55, Nether hoặc The End"
        },
        {
          "itemId": "et_herb_vital",
          "name": "Thảo Dược Sinh Mệnh",
          "icon": "assets/icons/et_herb_vital.png",
          "chance": "8%",
          "condition": "Phá cỏ, dương xỉ, hoa (Bồ Công Anh/Anh Túc/Ngô) hoặc lá cây"
        }
      ],
      "abyssChestLoot": "Chuột phải mở Rương Kho Báu Vực Sâu nhận ngay: 2–5 Xu Lữ Khách + 1–2x Đá Tinh Luyện / Linh Dịch Mana / Cá Ánh Sao + 25% cơ hội rơi thẳng 1 Phụ Kiện Curios hiếm!"
    },
    "utilities": [
      {
        "name": "Ba Lô Vô Tận (27 Ô)",
        "cmd": "/et bp",
        "icon": "assets/icons/et_backpack.png",
        "desc": "Kho đồ di động lưu vĩnh viễn trong SQLite, Linh Hồn Gắn Kết (không mất khi chết)."
      },
      {
        "name": "Đá Dịch Chuyển Waystones",
        "cmd": "/et ws",
        "icon": "assets/icons/et_waystone_scroll.png",
        "desc": "Lưu tối đa 6 tọa độ cá nhân; mỗi lần dịch chuyển tốn 20 Mana (Cooldown 15s)."
      },
      {
        "name": "Thanh Mana Gọn Đẹp",
        "cmd": "/et hud",
        "icon": "assets/icons/et_mana_elixir.png",
        "desc": "100 Mana gốc (tối đa lên tới 210+ với Phụ Kiện), hồi 4.5 Mana/giây mặc định, thanh ActionBar 8 vạch nhỏ gọn."
      },
      {
        "name": "Thông Báo Vùng Biome",
        "cmd": "/et regiontitle",
        "icon": "assets/icons/et_handbook.png",
        "desc": "Hiển thị chữ nhỏ (Subtitle) duy nhất 1 lần khi khám phá mỗi Biome mới."
      }
    ]
  },
  "world": {
    "datapacks": [
      {
        "filename": "DnT Desert Temple Overhaul v2.2.zip",
        "id": "DnT Desert Temple Overhaul v2.2",
        "dimension": "Overworld",
        "sizeKB": 213.7,
        "description": "Structure datapack overhauling the Desert Temple"
      },
      {
        "filename": "DnT Nether Fortress Overhaul 3.2.1.zip",
        "id": "DnT Nether Fortress Overhaul 3.2.1",
        "dimension": "The Nether",
        "sizeKB": 348.2,
        "description": "Structure datapack overhauling the Nether Fortress"
      },
      {
        "filename": "DnT Ocean Monument Overhaul v2.3.zip",
        "id": "DnT Ocean Monument Overhaul v2.3",
        "dimension": "Overworld",
        "sizeKB": 950.7,
        "description": "Structure datapack overhauling the Ocean Monument"
      },
      {
        "filename": "DnT Pillager Outpost Overhaul 3.4.2.zip",
        "id": "DnT Pillager Outpost Overhaul 3.4.2",
        "dimension": "Overworld",
        "sizeKB": 172.1,
        "description": "Structure datapack overhauling the Pillager Outpost"
      },
      {
        "filename": "DnT Woodland Mansion Overhaul 2.2.1.zip",
        "id": "DnT Woodland Mansion Overhaul 2.2.1",
        "dimension": "Overworld",
        "sizeKB": 3074.7,
        "description": "Structure datapack overhauling the Woodland Mansion"
      },
      {
        "filename": "Dungeons and Taverns v6.2.0.zip",
        "id": "Dungeons and Taverns v6.2.0",
        "dimension": "Overworld / Nether / End",
        "sizeKB": 21409.2,
        "description": "Structure datapack adding unique new structures in the vanilla style"
      },
      {
        "filename": "Incendium_Legacy_v5.5.4+26.3.zip",
        "id": "incendium",
        "dimension": "The Nether",
        "sizeKB": 3988.4,
        "description": "Incendium - Legacy Edition - Nether Expansion - Created by Stardust Labs"
      },
      {
        "filename": "Stellarity-6.0.1.zip",
        "id": "Stellarity-6.0.1",
        "dimension": "The End",
        "sizeKB": 5533.5,
        "description": "This ender expansion is kinda beyond hardcore :drum:"
      },
      {
        "filename": "Structory_Towers_v1.0.19+26.3.zip",
        "id": "structory_towers",
        "dimension": "Overworld",
        "sizeKB": 469.4,
        "description": "Structory: Towers - Created by Stardust Labs"
      },
      {
        "filename": "Terralith_v2.6.5+26.3.zip",
        "id": "terralith",
        "dimension": "Overworld",
        "sizeKB": 2915.8,
        "description": "Terralith - Overworld Evolved - Created by Stardust Labs"
      }
    ],
    "structures": [
      {
        "world": "Overworld",
        "name": "Lâu Đài Hắc Ám (Mansion Overhaul)",
        "command": "/locate structure minecraft:mansion",
        "bosses": [
          "ET_CellWarden",
          "ET_TwilightLich",
          "ET_PumpkinLord"
        ]
      },
      {
        "world": "Overworld",
        "name": "Pháo Đài Hắc Ám (Lone Citadel)",
        "command": "/locate structure nova_structures:lone_citadel",
        "bosses": [
          "ET_CellWarden",
          "ET_Wroughtnaut"
        ]
      },
      {
        "world": "Overworld",
        "name": "Dinh Thự Illager Manor",
        "command": "/locate structure nova_structures:illager_manor",
        "bosses": [
          "ET_CellWarden",
          "ET_TwilightLich"
        ]
      },
      {
        "world": "Overworld",
        "name": "Hầm Ngục Ngầm (Terralith)",
        "command": "/locate structure terralith:underground_dungeon",
        "bosses": [
          "ET_AncientEcho",
          "ET_ForgottenGuardian",
          "ET_Wroughtnaut"
        ]
      },
      {
        "world": "Overworld",
        "name": "Khu Phức Hợp Pháp Sư (Terralith)",
        "command": "/locate structure terralith:mage_complex",
        "bosses": [
          "ET_TwilightLich",
          "ET_KingSlime"
        ]
      },
      {
        "world": "Overworld",
        "name": "Đền Cổ Tháp Cao (Structory Towers)",
        "command": "/locate structure structory_towers:sacred_relic_temple",
        "bosses": [
          "ET_SunSpirit",
          "ET_Wroughtnaut"
        ]
      },
      {
        "world": "Overworld",
        "name": "Đền Thờ Đáy Biển Overhaul",
        "command": "/locate structure minecraft:monument",
        "bosses": [
          "ET_TwilightNaga",
          "ET_Wroughtnaut"
        ]
      },
      {
        "world": "The Nether",
        "name": "Thành Trì Lửa (Forbidden Castle)",
        "command": "/locate structure incendium:forbidden_castle",
        "bosses": [
          "ET_FireDragon",
          "ET_FrostfireLord"
        ]
      },
      {
        "world": "The Nether",
        "name": "Thánh Điện Địa Ngục (Sanctum)",
        "command": "/locate structure incendium:sanctum",
        "bosses": [
          "ET_FireDragon",
          "ET_PumpkinLord"
        ]
      },
      {
        "world": "The Nether",
        "name": "Pháo Đài Nether Overhaul",
        "command": "/locate structure minecraft:fortress",
        "bosses": [
          "ET_FireDragon",
          "ET_FrostfireLord"
        ]
      },
      {
        "world": "The End",
        "name": "Lâu Đài End (End Castle)",
        "command": "/locate structure nova_structures:end_castle",
        "bosses": [
          "ET_StarlightGolem",
          "ET_ValkyrieQueen"
        ]
      },
      {
        "world": "The End",
        "name": "Tháp End (Structory Towers)",
        "command": "/locate structure structory_towers:end/end_tower",
        "bosses": [
          "ET_StarlightGolem",
          "ET_ValkyrieQueen"
        ]
      }
    ]
  },
  "commands": {
    "keybinds": [
      {
        "key": "Chuột Phải (Sổ Tay / Vũ Khí 3D)",
        "action": "Mở Sổ Tay Vô Tận Lữ Khách hoặc tung kỹ năng riêng của vũ khí Boss."
      },
      {
        "key": "Shift + F (Swap Offhand)",
        "action": "Kích hoạt Kỹ Năng Chủ Động của Chủng Tộc (Origins)."
      },
      {
        "key": "Shift + Chuột Phải (Sách Phép)",
        "action": "Đổi qua lại giữa 3 chiêu thức trong Sách Phép đang cầm."
      },
      {
        "key": "Chuột Phải (Khiên trong ≤1s đầu)",
        "action": "Phản Đòn (Parry): Giảm 85% ST, phản đòn, hất văng & hồi +15 Mana."
      },
      {
        "key": "Chuột Phải (Ngọc Luân Hồi / Đá Triệu Hồi / Xu)",
        "action": "Mở GUI Đổi Tộc & Hệ / Mở trận pháp gọi Boss (3s) / Nạp Xu vào tài khoản."
      }
    ],
    "player": [
      {
        "cmd": "/et",
        "desc": "Mở Sổ Tay Vô Tận Lữ Khách (Menu trung tâm 1 chạm)."
      },
      {
        "cmd": "/et guide",
        "desc": "Mở Cẩm Nang Hướng Dẫn 10 trang (thêm give để nhận lại sách vật lý)."
      },
      {
        "cmd": "/et quests",
        "desc": "Mở bảng 15 Chương & 39 Nhiệm Vụ theo cây phụ thuộc."
      },
      {
        "cmd": "/et origin",
        "desc": "Xem hồ sơ Chủng Tộc (Origins) & Hệ Ngũ Hành MU đang sở hữu."
      },
      {
        "cmd": "/et power",
        "desc": "Kích hoạt kỹ năng Chủng Tộc (tương đương Shift + F)."
      },
      {
        "cmd": "/et rebirth",
        "desc": "Mở giao diện Luân Hồi bằng Ngọc Luân Hồi (et_orb_rebirth)."
      },
      {
        "cmd": "/et acc",
        "desc": "Mở Khoang Phụ Kiện 4 ô Curios (Nhẫn, Dây Chuyền, Đai Đèn, Huy Hiệu)."
      },
      {
        "cmd": "/et forge",
        "desc": "Mở Lò Rèn Cường Hóa (+1 đến +10)."
      },
      {
        "cmd": "/et cook",
        "desc": "Mở Nồi Nấu Lữ Khách (5 món buff đặc biệt)."
      },
      {
        "cmd": "/et pet",
        "desc": "Mua, triệu hồi và nâng cấp Bạn Đồng Hành (Lv.1–Lv.5)."
      },
      {
        "cmd": "/et bp",
        "desc": "Mở Ba Lô Lữ Khách 27 ô an toàn (Soulbound)."
      },
      {
        "cmd": "/et ws",
        "desc": "Mở Cuộn Đá Dịch Chuyển Waystones (tối đa 6 tọa độ cá nhân)."
      },
      {
        "cmd": "/et shop",
        "desc": "Mở Vô Tận Lữ Quán (51 mặt hàng mua/bán Vault & Xu)."
      },
      {
        "cmd": "/et top",
        "desc": "Xem Bảng Xếp Hạng (Boss / Nhiệm Vụ / Xu)."
      },
      {
        "cmd": "/et progress",
        "desc": "Xem % Tiến Trình, bộ sưu tập 18 Boss & Thánh Vật."
      },
      {
        "cmd": "/et titles",
        "desc": "Xem & trang bị Danh Hiệu Thành Tựu."
      },
      {
        "cmd": "/et hud",
        "desc": "Bật / Tắt thanh Mana ngoài màn hình (ActionBar)."
      },
      {
        "cmd": "/et regiontitle",
        "desc": "Bật / Tắt thông báo tên quần xã Biome."
      }
    ],
    "admin": [
      {
        "cmd": "/function stellarity:_cmd/fix_dragon_altar",
        "desc": "Sửa ngay Bàn Thờ Rồng Ender bị cổng vanilla đè hoặc kẹt trong world_the_end cũ."
      },
      {
        "cmd": "/et admin reload",
        "desc": "Tải lại toàn bộ cấu hình plugin."
      },
      {
        "cmd": "/et admin give <player> <itemId> [amount]",
        "desc": "Trao vật phẩm Oraxen hoặc et_guide_book cho người chơi."
      },
      {
        "cmd": "/et admin summon <bossId>",
        "desc": "Triệu hồi trực tiếp 1 trong 18 Boss 3D tại chỗ đứng."
      },
      {
        "cmd": "/et admin worldboss [bossId]",
        "desc": "Phát động sự kiện World Boss toàn server."
      },
      {
        "cmd": "/et admin unlock <player> <chapterId>",
        "desc": "Mở khóa ngay 1 Chương nhiệm vụ cho người chơi."
      },
      {
        "cmd": "/et admin coins <player> <add|set> <amount>",
        "desc": "Cộng hoặc đặt lại số Xu Lữ Khách."
      },
      {
        "cmd": "/et admin setorigin <player> <ORIGIN|reset>",
        "desc": "Đặt Chủng Tộc hoặc reset để người chơi chọn lại từ đầu."
      },
      {
        "cmd": "/et admin setelement <player> <FIRE|WATER|EARTH|WIND|DARKNESS|random>",
        "desc": "Đặt hoặc quay lại Hệ Ngũ Hành MU cho người chơi."
      }
    ]
  }
};
