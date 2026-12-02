// Auto-generated from EndlessTraveler v2.2.1 + Official Datapack Wikis & Assets
window.ET_WIKI_DATA = {
  "meta": {
    "name": "EndlessTraveler — Bách Khoa Vô Tận Lữ Khách",
    "version": "2.2.1",
    "serverVersion": "Paper 26.3 (Java 25)",
    "clientRequirement": "100% Minecraft Vanilla & Offline-Mode",
    "backdrop": "assets/media/backdrop.jpg",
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
      },
      {
        "id": "et_trophy_twilight",
        "name": "Huân Chương: Chinh Phục Mộ Quang",
        "icon": "assets/icons/et_trophy_twilight.png"
      },
      {
        "id": "et_trophy_abyss",
        "name": "Huân Chương: Tiếng Vọng Địa Hạ",
        "icon": "assets/icons/et_trophy_abyss.png"
      },
      {
        "id": "et_trophy_aether",
        "name": "Huân Chương: Đỉnh Cao Thiên Cảnh",
        "icon": "assets/icons/et_trophy_aether.png"
      },
      {
        "id": "et_trophy_endless",
        "name": "Huân Chương: Vô Tận Lữ Khách",
        "icon": "assets/icons/et_trophy_endless.png"
      },
      {
        "id": "et_emblem_chronicle",
        "name": "Thánh Ấn Biên Niên Lữ Khách",
        "icon": "assets/icons/et_emblem_chronicle.png"
      }
    ],
    "startingCoins": 5,
    "dungeonRespawnMin": 360,
    "counts": {
      "bosses": 18,
      "items": 87,
      "recipes": 19,
      "chapters": 16,
      "quests": 39,
      "shop": 234,
      "origins": 9,
      "elements": 5,
      "spells": 29,
      "datapacks": 10,
      "stellarityItems": 31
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
        "Tiềm Năng Song Hệ: Ngọc Luân Hồi đầu tiên mở khóa ngẫu nhiên Hệ thứ 2!",
        "Từ Ngọc thứ 2 trở đi: chọn quay ngẫu nhiên Hệ 1, Hệ 2 hoặc cả 2 Hệ",
        "Hưởng nội tại & ưu thế khắc chế tốt nhất từ cả 2 Hệ, không điểm yếu môi trường"
      ],
      "weaknesses": [
        "Không có kỹ năng chủ động (Shift+F)"
      ],
      "activeName": "Tiềm Năng Song Hệ (Nội Tại)",
      "activeDesc": "Ngọc 1: ngẫu nhiên Hệ 2 · Từ Ngọc 2: chọn quay ngẫu nhiên 1 trong 2 hoặc cả 2 Hệ",
      "activeMana": 0,
      "activeCooldown": 0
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
      "itemId": "et_orb_rebirth",
      "outputAmount": 1,
      "unlockQuestId": "q1_guardian",
      "unlockQuestTitle": "Boss Chương I: Hộ Vệ Rừng Sâu",
      "unlockChapterTitle": "Chương I: 《Bước Chân Khởi Đầu》",
      "grid": [
        {
          "material": "AMETHYST_SHARD",
          "name": "Mảnh Thạch Anh",
          "short": "Thạch Anh",
          "color": "#c084fc",
          "icon": "assets/mc/amethyst_shard.png"
        },
        {
          "material": "DIAMOND",
          "name": "Kim Cương",
          "short": "Kim Cương",
          "color": "#22d3ee",
          "icon": "assets/mc/diamond.png"
        },
        {
          "material": "AMETHYST_SHARD",
          "name": "Mảnh Thạch Anh",
          "short": "Thạch Anh",
          "color": "#c084fc",
          "icon": "assets/mc/amethyst_shard.png"
        },
        {
          "material": "BLAZE_POWDER",
          "name": "Bột Quỷ Lửa",
          "short": "Bột Lửa",
          "color": "#fb923c",
          "icon": "assets/mc/blaze_powder.png"
        },
        {
          "material": "ENDER_EYE",
          "name": "Mắt Ender",
          "short": "Mắt Ender",
          "color": "#34d399",
          "icon": "assets/mc/ender_eye.png"
        },
        {
          "material": "BLAZE_POWDER",
          "name": "Bột Quỷ Lửa",
          "short": "Bột Lửa",
          "color": "#fb923c",
          "icon": "assets/mc/blaze_powder.png"
        },
        {
          "material": "AMETHYST_SHARD",
          "name": "Mảnh Thạch Anh",
          "short": "Thạch Anh",
          "color": "#c084fc",
          "icon": "assets/mc/amethyst_shard.png"
        },
        {
          "material": "DIAMOND",
          "name": "Kim Cương",
          "short": "Kim Cương",
          "color": "#22d3ee",
          "icon": "assets/mc/diamond.png"
        },
        {
          "material": "AMETHYST_SHARD",
          "name": "Mảnh Thạch Anh",
          "short": "Thạch Anh",
          "color": "#c084fc",
          "icon": "assets/mc/amethyst_shard.png"
        }
      ],
      "summary": [
        "4× Mảnh Thạch Anh",
        "2× Kim Cương",
        "2× Bột Quỷ Lửa",
        "1× Mắt Ender"
      ]
    }
  },
  "bosses": [
    {
      "id": "ET_ForestGuardian",
      "name": "Hộ Vệ Rừng Sâu",
      "vanillaBase": "IRON_GOLEM",
      "hp": 260,
      "damage": 8,
      "armor": 6,
      "scale": 1.4,
      "element": "EARTH",
      "summonItemId": "et_summon_guardian",
      "summonName": "Đá Triệu Hồi: Hộ Vệ Rừng Sâu",
      "summonIcon": "assets/icons/et_summon_guardian.png",
      "helmetId": "et_crown_twilight",
      "helmetName": "Vương Miện Mộ Quang",
      "helmetIcon": "assets/icons/et_crown_twilight.png",
      "weaponId": "et_blade_origin",
      "weaponName": "Kiếm Khởi Nguyên Lữ Khách",
      "weaponIcon": "assets/icons/et_blade_origin.png",
      "isWorldBoss": false,
      "dungeonStructures": [
        "minecraft:pillager_outpost",
        "nova_structures:illager_hideout"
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
          "itemId": "et_upgrade_stone",
          "name": "Đá Tinh Luyện Dị Giới",
          "icon": "assets/icons/et_upgrade_stone.png",
          "amount": 2,
          "chancePct": 100
        },
        {
          "type": "custom",
          "itemId": "et_blade_origin",
          "name": "Kiếm Khởi Nguyên Lữ Khách",
          "icon": "assets/icons/et_blade_origin.png",
          "amount": 1,
          "chancePct": 50
        }
      ],
      "ritual": "4x Phôi Sắt + 20 Mana + 1 Bản Đồ Du Hành Thủ Lĩnh (Overworld · Chương I)"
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
      "summonName": "Đá Triệu Hồi: Xà Vương Mộ Quang",
      "summonIcon": "assets/icons/et_summon_naga.png",
      "helmetId": "et_crown_twilight",
      "helmetName": "Vương Miện Mộ Quang",
      "helmetIcon": "assets/icons/et_crown_twilight.png",
      "weaponId": "et_blade_twilight",
      "weaponName": "Kiếm Huyết Nguyệt Mộ Quang",
      "weaponIcon": "assets/icons/et_blade_twilight.png",
      "isWorldBoss": false,
      "dungeonStructures": [
        "minecraft:monument"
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
          "itemId": "et_blade_twilight",
          "name": "Kiếm Huyết Nguyệt Mộ Quang",
          "icon": "assets/icons/et_blade_twilight.png",
          "amount": 1,
          "chancePct": 35
        }
      ],
      "ritual": "4x Mảnh Lăng Kính + 30 Mana + 1 Bản Đồ Du Hành Thủ Lĩnh (Overworld · Chương II)"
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
      "summonName": "Đá Triệu Hồi: Pháp Sư Bất Tử",
      "summonIcon": "assets/icons/et_summon_lich.png",
      "helmetId": "et_crown_lich",
      "helmetName": "Vương Miện Pháp Sư Bất Tử",
      "helmetIcon": "assets/icons/et_crown_lich.png",
      "weaponId": "et_staff_lich",
      "weaponName": "Quyền Trượng Bất Tử",
      "weaponIcon": "assets/icons/et_staff_lich.png",
      "isWorldBoss": false,
      "dungeonStructures": [
        "nova_structures:illager_manor"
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
          "itemId": "et_staff_lich",
          "name": "Quyền Trượng Bất Tử",
          "icon": "assets/icons/et_staff_lich.png",
          "amount": 1,
          "chancePct": 35
        }
      ],
      "ritual": "4x Xương + 2x Ngọc Ender + 30 Mana + 1 Bản Đồ Du Hành Thủ Lĩnh (Overworld · Chương II)"
    },
    {
      "id": "ET_SnowQueen",
      "name": "Nữ Hoàng Băng Tuyết",
      "vanillaBase": "STRAY",
      "hp": 620,
      "damage": 14,
      "armor": 10,
      "scale": 1.45,
      "element": "WATER",
      "summonItemId": "et_summon_snowqueen",
      "summonName": "Đá Triệu Hồi: Nữ Hoàng Băng Tuyết",
      "summonIcon": "assets/icons/et_summon_snowqueen.png",
      "helmetId": "et_crown_frost",
      "helmetName": "Vương Miện Băng Tuyết",
      "helmetIcon": "assets/icons/et_crown_frost.png",
      "weaponId": null,
      "weaponName": null,
      "weaponIcon": null,
      "isWorldBoss": false,
      "dungeonStructures": [
        "nova_structures:lone_citadel"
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
          "itemId": "et_upgrade_stone",
          "name": "Đá Tinh Luyện Dị Giới",
          "icon": "assets/icons/et_upgrade_stone.png",
          "amount": 5,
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
          "itemId": "et_crown_frost",
          "name": "Vương Miện Băng Tuyết",
          "icon": "assets/icons/et_crown_frost.png",
          "amount": 1,
          "chancePct": 30
        }
      ],
      "ritual": "8x Băng Nén + 35 Mana + 1 Bản Đồ Du Hành Thủ Lĩnh (Overworld · Chương II)"
    },
    {
      "id": "ET_ForgottenGuardian",
      "name": "Kẻ Quên Lãng",
      "vanillaBase": "IRON_GOLEM",
      "hp": 780,
      "damage": 16,
      "armor": 12,
      "scale": 1.55,
      "element": "EARTH",
      "summonItemId": "et_summon_forgotten",
      "summonName": "Đá Triệu Hồi: Kẻ Quên Lãng",
      "summonIcon": "assets/icons/et_summon_forgotten.png",
      "helmetId": "et_mask_echo",
      "helmetName": "Mặt Nạ Tử Thần Viễn Cổ",
      "helmetIcon": "assets/icons/et_mask_echo.png",
      "weaponId": null,
      "weaponName": null,
      "weaponIcon": null,
      "isWorldBoss": false,
      "dungeonStructures": [
        "nova_structures:catacomb",
        "nova_structures:undead_crypt"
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
          "amount": 7,
          "chancePct": 100
        },
        {
          "type": "custom",
          "itemId": "et_mask_echo",
          "name": "Mặt Nạ Tử Thần Viễn Cổ",
          "icon": "assets/icons/et_mask_echo.png",
          "amount": 1,
          "chancePct": 25
        }
      ],
      "ritual": "2x Kim Cương + 40 Mana + 1 Bản Đồ Du Hành Thủ Lĩnh (Overworld · Chương III)"
    },
    {
      "id": "ET_AncientEcho",
      "name": "Tiếng Vọng Viễn Cổ",
      "vanillaBase": "WARDEN",
      "hp": 950,
      "damage": 17,
      "armor": 12,
      "scale": 1.25,
      "element": "DARKNESS",
      "summonItemId": "et_summon_echo",
      "summonName": "Đá Triệu Hồi: Tiếng Vọng Viễn Cổ",
      "summonIcon": "assets/icons/et_summon_echo.png",
      "helmetId": "et_mask_echo",
      "helmetName": "Mặt Nạ Tử Thần Viễn Cổ",
      "helmetIcon": "assets/icons/et_mask_echo.png",
      "weaponId": "et_dagger_shadow",
      "weaponName": "Đoản Đao Hắc Ám",
      "weaponIcon": "assets/icons/et_dagger_shadow.png",
      "isWorldBoss": false,
      "dungeonStructures": [
        "minecraft:ancient_city",
        "nova_structures:catacomb (sau Kẻ Quên Lãng)"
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
      ],
      "ritual": "2x Mảnh Vọng Âm + 45 Mana + 1 Bản Đồ Du Hành Thủ Lĩnh (Overworld · Chương III)"
    },
    {
      "id": "ET_ValkyrieQueen",
      "name": "Nữ Thần Chiến Tranh Valkyrie",
      "vanillaBase": "BREEZE",
      "hp": 1100,
      "damage": 18,
      "armor": 14,
      "scale": 1.5,
      "element": "WIND",
      "summonItemId": "et_summon_valkyrie",
      "summonName": "Đá Triệu Hồi: Nữ Thần Valkyrie",
      "summonIcon": "assets/icons/et_summon_valkyrie.png",
      "helmetId": "et_halo_valkyrie",
      "helmetName": "Vầng Hào Quang Valkyrie",
      "helmetIcon": "assets/icons/et_halo_valkyrie.png",
      "weaponId": "et_spear_valkyrie",
      "weaponName": "Thương Thần Valkyrie",
      "weaponIcon": "assets/icons/et_spear_valkyrie.png",
      "isWorldBoss": false,
      "dungeonStructures": [
        "structory_towers:end/end_tower"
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
        },
        {
          "type": "custom",
          "itemId": "et_spellbook_lightning",
          "name": "Sách Phép: Thiên Lôi",
          "icon": "assets/icons/et_spellbook_lightning.png",
          "amount": 1,
          "chancePct": 25
        },
        {
          "type": "custom",
          "itemId": "et_spear_valkyrie",
          "name": "Thương Thần Valkyrie",
          "icon": "assets/icons/et_spear_valkyrie.png",
          "amount": 1,
          "chancePct": 35
        }
      ],
      "ritual": "4x Lông Vũ + 2x Táo Vàng + 55 Mana + 1 Bản Đồ Du Hành Thủ Lĩnh (The End · Chương IV)"
    },
    {
      "id": "ET_SunSpirit",
      "name": "Thái Dương Thần",
      "vanillaBase": "BLAZE",
      "hp": 1300,
      "damage": 18,
      "armor": 14,
      "scale": 1.55,
      "element": "FIRE",
      "summonItemId": "et_summon_sunspirit",
      "summonName": "Đá Triệu Hồi: Thái Dương Thần",
      "summonIcon": "assets/icons/et_summon_sunspirit.png",
      "helmetId": "et_halo_valkyrie",
      "helmetName": "Vầng Hào Quang Valkyrie",
      "helmetIcon": "assets/icons/et_halo_valkyrie.png",
      "weaponId": null,
      "weaponName": null,
      "weaponIcon": null,
      "isWorldBoss": false,
      "dungeonStructures": [
        "structory_towers:ancient_temple",
        "stellarity:chapel_of_light"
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
          "itemId": "et_upgrade_stone",
          "name": "Đá Tinh Luyện Dị Giới",
          "icon": "assets/icons/et_upgrade_stone.png",
          "amount": 8,
          "chancePct": 100
        },
        {
          "type": "custom",
          "itemId": "et_shield_aether",
          "name": "Khiên Thánh Thiên Cảnh",
          "icon": "assets/icons/et_shield_aether.png",
          "amount": 1,
          "chancePct": 35
        }
      ],
      "ritual": "8x Bụi Đá Phát Sáng + 2x Táo Vàng + 55 Mana + 1 Bản Đồ Du Hành Thủ Lĩnh (Overworld / The End · Chương IV)"
    },
    {
      "id": "ET_FrostfireLord",
      "name": "Hỏa Băng Song Đế",
      "vanillaBase": "PIGLIN_BRUTE",
      "hp": 1600,
      "damage": 20,
      "armor": 16,
      "scale": 1.6,
      "element": "FIRE",
      "summonItemId": "et_summon_frostfire",
      "summonName": "Đá Triệu Hồi: Hỏa Băng Song Đế",
      "summonIcon": "assets/icons/et_summon_frostfire.png",
      "helmetId": "et_crown_frost",
      "helmetName": "Vương Miện Băng Tuyết",
      "helmetIcon": "assets/icons/et_crown_frost.png",
      "weaponId": null,
      "weaponName": null,
      "weaponIcon": null,
      "isWorldBoss": false,
      "dungeonStructures": [
        "minecraft:fortress",
        "incendium:nether_reactor",
        "incendium:forbidden_castle (sau Hỏa Long)"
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
          "amount": 12,
          "chancePct": 100
        },
        {
          "type": "custom",
          "itemId": "et_spellbook_fire",
          "name": "Sách Phép: Hỏa Ngục",
          "icon": "assets/icons/et_spellbook_fire.png",
          "amount": 1,
          "chancePct": 30
        }
      ],
      "ritual": "4x Băng Xanh + 4x Que Quỷ Lửa + 65 Mana + 1 Bản Đồ Du Hành Thủ Lĩnh (Nether · Chương V)"
    },
    {
      "id": "ET_EndlessOverlord",
      "name": "Chúa Tể Vô Tận",
      "vanillaBase": "WITHER_SKELETON",
      "hp": 2400,
      "damage": 22,
      "armor": 18,
      "scale": 1.85,
      "element": "DARKNESS",
      "summonItemId": "et_summon_overlord",
      "summonName": "Ấn Ký Triệu Hồi: Chúa Tể Vô Tận",
      "summonIcon": "assets/icons/et_summon_overlord.png",
      "helmetId": "et_crown_overlord",
      "helmetName": "Vương Miện Chúa Tể Vô Tận",
      "helmetIcon": "assets/icons/et_crown_overlord.png",
      "weaponId": "et_greatsword_endless",
      "weaponName": "Đại Kiếm Vô Tận Lữ Khách",
      "weaponIcon": "assets/icons/et_greatsword_endless.png",
      "isWorldBoss": false,
      "dungeonStructures": [
        "nova_structures:end_castle (sau Vệ Binh Tinh Tú)",
        "minecraft:end_city"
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
          "chancePct": 40
        },
        {
          "type": "custom",
          "itemId": "et_greatsword_endless",
          "name": "Đại Kiếm Vô Tận Lữ Khách",
          "icon": "assets/icons/et_greatsword_endless.png",
          "amount": 1,
          "chancePct": 40
        }
      ],
      "ritual": "4x Mắt Ender + 75 Mana + 1 Bản Đồ Du Hành Thủ Lĩnh (The End · Chương V)"
    },
    {
      "id": "ET_HoneyQueen",
      "name": "Ong Chúa Mật Ngọt",
      "vanillaBase": "BEE",
      "hp": 480,
      "damage": 9,
      "armor": 6,
      "scale": 2.6,
      "element": "FIRE",
      "summonItemId": "et_summon_honeyqueen",
      "summonName": "Đá Triệu Hồi: Ong Chúa Mật Ngọt",
      "summonIcon": "assets/icons/et_summon_honeyqueen.png",
      "helmetId": "et_crown_honey",
      "helmetName": "Vương Miện Ong Chúa",
      "helmetIcon": "assets/icons/et_crown_honey.png",
      "weaponId": null,
      "weaponName": null,
      "weaponIcon": null,
      "isWorldBoss": false,
      "dungeonStructures": [
        "terralith:underground/giant_bee_hive",
        "minecraft:desert_pyramid"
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
        },
        {
          "type": "custom",
          "itemId": "et_crown_honey",
          "name": "Vương Miện Ong Chúa",
          "icon": "assets/icons/et_crown_honey.png",
          "amount": 1,
          "chancePct": 30
        }
      ],
      "ritual": "4x Sáp Ong + 25 Mana + 1 Bản Đồ Du Hành Thủ Lĩnh (Overworld · Chương II-B)"
    },
    {
      "id": "ET_CellWarden",
      "name": "Cai Ngục Tế Bào",
      "vanillaBase": "VINDICATOR",
      "hp": 680,
      "damage": 15,
      "armor": 10,
      "scale": 1.45,
      "element": "DARKNESS",
      "summonItemId": "et_summon_cellwarden",
      "summonName": "Đá Triệu Hồi: Cai Ngục Tế Bào",
      "summonIcon": "assets/icons/et_summon_cellwarden.png",
      "helmetId": "et_mask_echo",
      "helmetName": "Mặt Nạ Tử Thần Viễn Cổ",
      "helmetIcon": "assets/icons/et_mask_echo.png",
      "weaponId": "et_scythe_reaper",
      "weaponName": "Lưỡi Hái Tử Thần Hel",
      "weaponIcon": "assets/icons/et_scythe_reaper.png",
      "isWorldBoss": false,
      "dungeonStructures": [
        "minecraft:mansion"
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
      ],
      "ritual": "4x Song Sắt + 35 Mana + 1 Bản Đồ Du Hành Thủ Lĩnh (Overworld · Chương II-C)"
    },
    {
      "id": "ET_StarlightGolem",
      "name": "Vệ Binh Tinh Tú",
      "vanillaBase": "IRON_GOLEM",
      "hp": 1450,
      "damage": 19,
      "armor": 14,
      "scale": 1.65,
      "element": "WIND",
      "summonItemId": "et_summon_starlight",
      "summonName": "Đá Triệu Hồi: Vệ Binh Tinh Tú",
      "summonIcon": "assets/icons/et_summon_starlight.png",
      "helmetId": "et_crown_starlight",
      "helmetName": "Vương Miện Tinh Tú",
      "helmetIcon": "assets/icons/et_crown_starlight.png",
      "weaponId": "et_hammer_mjolnir",
      "weaponName": "Thần Chùy Mjolnir",
      "weaponIcon": "assets/icons/et_hammer_mjolnir.png",
      "isWorldBoss": false,
      "dungeonStructures": [
        "nova_structures:end_castle"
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
      ],
      "ritual": "4x Mảnh Thạch Anh + 2x Mắt Ender + 60 Mana + 1 Bản Đồ Du Hành Thủ Lĩnh (The End · Chương IV-B)"
    },
    {
      "id": "ET_FrostDragon",
      "name": "Băng Long Viễn Cổ",
      "vanillaBase": "PHANTOM",
      "hp": 1200,
      "damage": 18,
      "armor": 12,
      "scale": 2.0,
      "element": "WATER",
      "summonItemId": "et_summon_frostdragon",
      "summonName": "Đá Triệu Hồi: Băng Long Viễn Cổ",
      "summonIcon": "assets/icons/et_summon_frostdragon.png",
      "helmetId": "et_crown_frost",
      "helmetName": "Vương Miện Băng Tuyết",
      "helmetIcon": "assets/icons/et_crown_frost.png",
      "weaponId": "et_trident_aegir",
      "weaponName": "Đinh Ba Hải Thần Aegir",
      "weaponIcon": "assets/icons/et_trident_aegir.png",
      "isWorldBoss": false,
      "dungeonStructures": [
        "terralith:underground/frosted_dungeon",
        "nova_structures:stray_fort"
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
          "chancePct": 25
        },
        {
          "type": "custom",
          "itemId": "et_trident_aegir",
          "name": "Đinh Ba Hải Thần Aegir",
          "icon": "assets/icons/et_trident_aegir.png",
          "amount": 1,
          "chancePct": 35
        }
      ],
      "ritual": "4x Băng Xanh + 2x Kim Cương + 50 Mana + 1 Bản Đồ Du Hành Thủ Lĩnh (Overworld · Chương IV)"
    },
    {
      "id": "ET_FireDragon",
      "name": "Hỏa Long Luyện Ngục",
      "vanillaBase": "BLAZE",
      "hp": 1350,
      "damage": 18,
      "armor": 12,
      "scale": 1.75,
      "element": "FIRE",
      "summonItemId": "et_summon_firedragon",
      "summonName": "Đá Triệu Hồi: Hỏa Long Luyện Ngục",
      "summonIcon": "assets/icons/et_summon_firedragon.png",
      "helmetId": "et_crown_overlord",
      "helmetName": "Vương Miện Chúa Tể Vô Tận",
      "helmetIcon": "assets/icons/et_crown_overlord.png",
      "weaponId": "et_greatsword_surtr",
      "weaponName": "Hỏa Kiếm Surtr Luyện Ngục",
      "weaponIcon": "assets/icons/et_greatsword_surtr.png",
      "isWorldBoss": false,
      "dungeonStructures": [
        "incendium:forbidden_castle"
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
          "chancePct": 25
        },
        {
          "type": "custom",
          "itemId": "et_greatsword_surtr",
          "name": "Hỏa Kiếm Surtr Luyện Ngục",
          "icon": "assets/icons/et_greatsword_surtr.png",
          "amount": 1,
          "chancePct": 35
        }
      ],
      "ritual": "6x Que Quỷ Lửa + 4x Kem Dung Nham + 50 Mana + 1 Bản Đồ Du Hành Thủ Lĩnh (Nether · Chương IV)"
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
      "summonName": "Đá Triệu Hồi: Vua Slime Hội Lưu",
      "summonIcon": "assets/icons/et_summon_kingslime.png",
      "helmetId": "et_crown_slime",
      "helmetName": "Vương Miện Vua Slime",
      "helmetIcon": "assets/icons/et_crown_slime.png",
      "weaponId": null,
      "weaponName": null,
      "weaponIcon": null,
      "isWorldBoss": false,
      "dungeonStructures": [
        "terralith:mage_complex"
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
          "chancePct": 30
        }
      ],
      "ritual": "8x Bóng Slime + 25 Mana + 1 Bản Đồ Du Hành Thủ Lĩnh (Overworld · Chương II)"
    },
    {
      "id": "ET_Wroughtnaut",
      "name": "Thiết Giáp Cổ Đại",
      "vanillaBase": "IRON_GOLEM",
      "hp": 1150,
      "damage": 17,
      "armor": 16,
      "scale": 1.6,
      "element": "EARTH",
      "summonItemId": "et_summon_wroughtnaut",
      "summonName": "Đá Triệu Hồi: Thiết Giáp Cổ Đại",
      "summonIcon": "assets/icons/et_summon_wroughtnaut.png",
      "helmetId": "et_mask_echo",
      "helmetName": "Mặt Nạ Tử Thần Viễn Cổ",
      "helmetIcon": "assets/icons/et_mask_echo.png",
      "weaponId": null,
      "weaponName": null,
      "weaponIcon": null,
      "isWorldBoss": false,
      "dungeonStructures": [
        "structory_towers:sacred_relic_temple"
      ],
      "skills": [
        ""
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
          "itemId": "et_shield_medusa",
          "name": "Khiên Hóa Đá Medusa",
          "icon": "assets/icons/et_shield_medusa.png",
          "amount": 1,
          "chancePct": 35
        }
      ],
      "ritual": "2x Khối Sắt + 45 Mana + 1 Bản Đồ Du Hành Thủ Lĩnh (Overworld · Chương III)"
    },
    {
      "id": "ET_PumpkinLord",
      "name": "Lãnh Chúa Bí Ngô",
      "vanillaBase": "WITHER_SKELETON",
      "hp": 980,
      "damage": 16,
      "armor": 12,
      "scale": 1.5,
      "element": "DARKNESS",
      "summonItemId": "et_summon_pumpkinlord",
      "summonName": "Đá Triệu Hồi: Lãnh Chúa Bí Ngô",
      "summonIcon": "assets/icons/et_summon_pumpkinlord.png",
      "helmetId": "et_hat_demon_horns",
      "helmetName": "Sừng Ác Quỷ Vô Tận",
      "helmetIcon": "assets/icons/et_hat_demon_horns.png",
      "weaponId": null,
      "weaponName": null,
      "weaponIcon": null,
      "isWorldBoss": false,
      "dungeonStructures": [
        "incendium:sanctum"
      ],
      "skills": [
        ""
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
          "amount": 7,
          "chancePct": 100
        },
        {
          "type": "custom",
          "itemId": "et_waystone_scroll",
          "name": "Cuộn Đá Dịch Chuyển (Waystone)",
          "icon": "assets/icons/et_waystone_scroll.png",
          "amount": 1,
          "chancePct": 30
        },
        {
          "type": "custom",
          "itemId": "et_hat_demon_horns",
          "name": "Sừng Ác Quỷ Vô Tận",
          "icon": "assets/icons/et_hat_demon_horns.png",
          "amount": 1,
          "chancePct": 25
        }
      ],
      "ritual": "1x Bí Ngô Khắc + 4x Que Quỷ Lửa + 40 Mana + 1 Bản Đồ Du Hành Thủ Lĩnh (Nether · Chương III)"
    }
  ],
  "items": [
    {
      "id": "et_blade_origin",
      "name": "Kiếm Khởi Nguyên Lữ Khách",
      "category": "Vũ Khí & Khiên 3D",
      "material": "IRON_SWORD",
      "lore": [
        "Thánh kiếm cổ Sekhmet dành cho người bước vào Vô Tận Giới.",
        "Bậc T1 · Rơi độc quyền: Hộ Vệ Rừng Sâu",
        "✦ Model 3D Cao Cấp",
        "▸ Chuột phải: Không có kỹ năng chủ động"
      ],
      "icon": "assets/icons/et_blade_origin.png",
      "is3d": true,
      "attributes": [
        {
          "attribute": "ATTACK_DAMAGE",
          "amount": 5.0,
          "slot": "HAND"
        },
        {
          "attribute": "ATTACK_SPEED",
          "amount": -2.4,
          "slot": "HAND"
        }
      ],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
      "soulbound": false,
      "droppedBy": [
        {
          "bossId": "ET_ForestGuardian",
          "bossName": "Hộ Vệ Rừng Sâu",
          "chancePct": 50,
          "amount": 1
        }
      ],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_blade_twilight",
      "name": "Kiếm Huyết Nguyệt Mộ Quang",
      "category": "Vũ Khí & Khiên 3D",
      "material": "DIAMOND_SWORD",
      "lore": [
        "Rèn từ nanh Xà Vương và huyết ngọc rừng hoàng hôn.",
        "Bậc T2 · Rơi độc quyền: Xà Vương Mộ Quang",
        "✦ Model 3D Cao Cấp",
        "▸ Chuột phải: Trảm Mộ Quang (25 Mana | 4s)",
        "Phóng sóng kiếm gây 8 ST cung 3 block & Chậm I 1s."
      ],
      "icon": "assets/icons/et_blade_twilight.png",
      "is3d": true,
      "attributes": [
        {
          "attribute": "ATTACK_DAMAGE",
          "amount": 6.0,
          "slot": "HAND"
        },
        {
          "attribute": "ATTACK_SPEED",
          "amount": -2.4,
          "slot": "HAND"
        }
      ],
      "weaponSkill": {
        "key": "twilight_slash",
        "mana": 25,
        "cooldown": 4,
        "effect": "Phóng sóng kiếm gây 8.0 ST phép trong cung 3 block + Chậm I (1s)."
      },
      "accessory": null,
      "recipe": null,
      "soulbound": false,
      "droppedBy": [
        {
          "bossId": "ET_TwilightNaga",
          "bossName": "Xà Vương Mộ Quang",
          "chancePct": 35,
          "amount": 1
        }
      ],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_staff_lich",
      "name": "Quyền Trượng Bất Tử",
      "category": "Vũ Khí & Khiên 3D",
      "material": "BLAZE_ROD",
      "lore": [
        "Cây trượng tà thuật duy nhất của Pháp Sư Bất Tử.",
        "Bậc T2 · Rơi độc quyền: Pháp Sư Bất Tử",
        "✦ Model 3D Cao Cấp",
        "▸ Chuột phải: Cầu Tử Linh (20 Mana | 3s)",
        "Bắn cầu tử linh gây 9 ST & Héo I 3s."
      ],
      "icon": "assets/icons/et_staff_lich.png",
      "is3d": true,
      "attributes": [
        {
          "attribute": "ATTACK_DAMAGE",
          "amount": 2.0,
          "slot": "HAND"
        },
        {
          "attribute": "ATTACK_SPEED",
          "amount": -2.8,
          "slot": "HAND"
        }
      ],
      "weaponSkill": {
        "key": "lich_firebolt",
        "mana": 20,
        "cooldown": 3,
        "effect": "Bắn cầu tử linh gây 9.0 ST phép + Héo I (3s)."
      },
      "accessory": null,
      "recipe": null,
      "soulbound": false,
      "droppedBy": [
        {
          "bossId": "ET_TwilightLich",
          "bossName": "Pháp Sư Bất Tử",
          "chancePct": 35,
          "amount": 1
        }
      ],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_staff_frost",
      "name": "Trượng Băng Tuyết Nữ Hoàng",
      "category": "Vũ Khí & Khiên 3D",
      "material": "DIAMOND_HOE",
      "lore": [
        "Ngưng tụ giá rét vĩnh cửu của Cung Điện Băng.",
        "⚠ Trang bị Cổ Điển (Ngừng rơi mới — giới hạn chỉ số)",
        "✦ Model 3D Phát Sáng",
        "▸ Chuột phải: Bão Tuyết Đóng Băng (35 Mana | 5s)",
        "Đóng băng và gây sát thương mọi kẻ địch xung quanh."
      ],
      "icon": "assets/icons/et_staff_frost.png",
      "is3d": true,
      "attributes": [
        {
          "attribute": "ATTACK_DAMAGE",
          "amount": 2.0,
          "slot": "HAND"
        },
        {
          "attribute": "ATTACK_SPEED",
          "amount": -2.8,
          "slot": "HAND"
        }
      ],
      "weaponSkill": {
        "key": "frost_nova",
        "mana": 35,
        "cooldown": 5,
        "effect": "Bùng nổ vòng băng bán kính 6 block, gây 11.0 ST phép + Chậm III (5s)."
      },
      "accessory": null,
      "recipe": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_blade_echo",
      "name": "Đại Kiếm Vực Thẳm Viễn Cổ",
      "category": "Vũ Khí & Khiên 3D",
      "material": "NETHERITE_SWORD",
      "lore": [
        "Rung động bởi tiếng vọng từ Vườn Địa Hạ.",
        "⚠ Trang bị Cổ Điển (Ngừng rơi mới — giới hạn chỉ số ≤ 9 ST)",
        "✦ Model 3D Phát Sáng",
        "▸ Chuột phải: Sóng Âm Hủy Diệt (40 Mana | 5s)",
        "Phóng xung kích sculk xuyên qua mục tiêu."
      ],
      "icon": "assets/icons/et_blade_echo.png",
      "is3d": true,
      "attributes": [
        {
          "attribute": "ATTACK_DAMAGE",
          "amount": 8.0,
          "slot": "HAND"
        },
        {
          "attribute": "ATTACK_SPEED",
          "amount": -2.4,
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
      "recipe": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_spear_valkyrie",
      "name": "Thương Thần Valkyrie",
      "category": "Vũ Khí & Khiên 3D",
      "material": "TRIDENT",
      "lore": [
        "Ngọn thương thánh giáng phạt từ đỉnh Thiên Cảnh.",
        "Bậc T4 · Rơi độc quyền: Nữ Thần Valkyrie",
        "✦ Model 3D Cao Cấp",
        "▸ Chuột phải: Phóng Thương (40 Mana | 5s)",
        "Phóng luồng thương gây 12 ST theo đường thẳng 8 block."
      ],
      "icon": "assets/icons/et_spear_valkyrie.png",
      "is3d": true,
      "attributes": [
        {
          "attribute": "ATTACK_DAMAGE",
          "amount": 7.0,
          "slot": "HAND"
        },
        {
          "attribute": "ATTACK_SPEED",
          "amount": -2.7,
          "slot": "HAND"
        }
      ],
      "weaponSkill": {
        "key": "valkyrie_lightning",
        "mana": 40,
        "cooldown": 5,
        "effect": "Phóng thương đường thẳng 8 block gây 12.0 ST phép."
      },
      "accessory": null,
      "recipe": null,
      "soulbound": false,
      "droppedBy": [
        {
          "bossId": "ET_ValkyrieQueen",
          "bossName": "Nữ Thần Chiến Tranh Valkyrie",
          "chancePct": 35,
          "amount": 1
        }
      ],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_greatsword_endless",
      "name": "Đại Kiếm Vô Tận Lữ Khách",
      "category": "Vũ Khí & Khiên 3D",
      "material": "NETHERITE_SWORD",
      "lore": [
        "Thánh kiếm tối thượng rèn từ tinh hoa Hư Vô Chi Địa.",
        "Bậc T5 · Rơi độc quyền: Chúa Tể Vô Tận",
        "✦ Model 3D Cao Cấp",
        "▸ Chuột phải: Vô Tận Trảm (50 Mana | 7s)",
        "18 ST AOE bán kính 6 & hồi 1 máu cho mỗi mục tiêu trúng."
      ],
      "icon": "assets/icons/et_greatsword_endless.png",
      "is3d": true,
      "attributes": [
        {
          "attribute": "ATTACK_DAMAGE",
          "amount": 11.0,
          "slot": "HAND"
        },
        {
          "attribute": "ATTACK_SPEED",
          "amount": -3.0,
          "slot": "HAND"
        }
      ],
      "weaponSkill": {
        "key": "endless_cataclysm",
        "mana": 50,
        "cooldown": 7,
        "effect": "Vô Tận Trảm AOE bán kính 6 gây 18.0 ST phép & hồi 1 HP/mục tiêu trúng."
      },
      "accessory": null,
      "recipe": null,
      "soulbound": false,
      "droppedBy": [
        {
          "bossId": "ET_EndlessOverlord",
          "bossName": "Chúa Tể Vô Tận",
          "chancePct": 40,
          "amount": 1
        }
      ],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_shield_aether",
      "name": "Khiên Thánh Thiên Cảnh",
      "category": "Vũ Khí & Khiên 3D",
      "material": "SHIELD",
      "lore": [
        "Bảo vật phòng ngự của Chiến Binh Thiên Giới.",
        "Bậc T4 · Rơi độc quyền: Thái Dương Thần",
        "✦ Model 3D Cao Cấp",
        "▸ Phản đòn khiên: Giảm 85% ST, +20 Mana & phản 6 ST!"
      ],
      "icon": "assets/icons/et_shield_aether.png",
      "is3d": true,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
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
      "shop": null
    },
    {
      "id": "et_scythe_reaper",
      "name": "Lưỡi Hái Tử Thần Hel",
      "category": "Vũ Khí & Khiên 3D",
      "material": "NETHERITE_HOE",
      "lore": [
        "Vũ khí gặt linh hồn từ Hầm Ngục Tế Bào.",
        "Bậc T2 · Rơi độc quyền: Cai Ngục Tế Bào",
        "✦ Model 3D Cao Cấp",
        "▸ Chuột phải: Huyết Trảm (35 Mana | 5s)",
        "Gây 10 ST AOE & hồi 25% lượng sát thương gây ra."
      ],
      "icon": "assets/icons/et_scythe_reaper.png",
      "is3d": true,
      "attributes": [
        {
          "attribute": "ATTACK_DAMAGE",
          "amount": 7.0,
          "slot": "HAND"
        },
        {
          "attribute": "ATTACK_SPEED",
          "amount": -3.0,
          "slot": "HAND"
        }
      ],
      "weaponSkill": {
        "key": "reaper_whirl",
        "mana": 35,
        "cooldown": 5,
        "effect": "Chém xoáy AOE gây 10.0 ST phép & hồi 25% sát thương gây ra."
      },
      "accessory": null,
      "recipe": null,
      "soulbound": false,
      "droppedBy": [
        {
          "bossId": "ET_CellWarden",
          "bossName": "Cai Ngục Tế Bào",
          "chancePct": 35,
          "amount": 1
        }
      ],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_greatsword_surtr",
      "name": "Hỏa Kiếm Surtr Luyện Ngục",
      "category": "Vũ Khí & Khiên 3D",
      "material": "NETHERITE_SWORD",
      "lore": [
        "Đại kiếm rực lửa của Hỏa Long Luyện Ngục.",
        "Bậc T4 · Rơi độc quyền: Hỏa Long Luyện Ngục",
        "✦ Model 3D Cao Cấp",
        "▸ Chuột phải: Sóng Lửa (45 Mana | 6s)",
        "Phóng sóng lửa gây 12 ST & thiêu đốt kẻ địch 3s."
      ],
      "icon": "assets/icons/et_greatsword_surtr.png",
      "is3d": true,
      "attributes": [
        {
          "attribute": "ATTACK_DAMAGE",
          "amount": 9.0,
          "slot": "HAND"
        },
        {
          "attribute": "ATTACK_SPEED",
          "amount": -3.0,
          "slot": "HAND"
        }
      ],
      "weaponSkill": {
        "key": "surtr_inferno",
        "mana": 45,
        "cooldown": 6,
        "effect": "Phóng sóng lửa gây 12.0 ST phép + thiêu đốt 3s."
      },
      "accessory": null,
      "recipe": null,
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
      "shop": null
    },
    {
      "id": "et_trident_aegir",
      "name": "Đinh Ba Hải Thần Aegir",
      "category": "Vũ Khí & Khiên 3D",
      "material": "TRIDENT",
      "lore": [
        "Thần khí băng giá của Băng Long Viễn Cổ.",
        "Bậc T4 · Rơi độc quyền: Băng Long Viễn Cổ",
        "✦ Model 3D Cao Cấp",
        "▸ Chuột phải: Xoáy Nước (40 Mana | 5s)",
        "Kéo mục tiêu lại gần, gây 8 ST & Chậm II 3s (r4)."
      ],
      "icon": "assets/icons/et_trident_aegir.png",
      "is3d": true,
      "attributes": [
        {
          "attribute": "ATTACK_DAMAGE",
          "amount": 8.0,
          "slot": "HAND"
        },
        {
          "attribute": "ATTACK_SPEED",
          "amount": -2.9,
          "slot": "HAND"
        }
      ],
      "weaponSkill": {
        "key": "aegir_maelstrom",
        "mana": 40,
        "cooldown": 5,
        "effect": "Kéo mục tiêu & gây 8.0 ST phép + Chậm II (3s) bán kính 4."
      },
      "accessory": null,
      "recipe": null,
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
      "shop": null
    },
    {
      "id": "et_hammer_mjolnir",
      "name": "Thần Chùy Mjolnir",
      "category": "Vũ Khí & Khiên 3D",
      "material": "MACE",
      "lore": [
        "Cây búa sấm sét của Vệ Binh Tinh Tú.",
        "Bậc T4 · Rơi độc quyền: Vệ Binh Tinh Tú",
        "✦ Model 3D Cao Cấp",
        "▸ Chuột phải: Sấm Sét (45 Mana | 6s)",
        "Giáng sét AOE bán kính 5 gây 12 ST & làm choáng 1s."
      ],
      "icon": "assets/icons/et_hammer_mjolnir.png",
      "is3d": true,
      "attributes": [
        {
          "attribute": "ATTACK_DAMAGE",
          "amount": 10.0,
          "slot": "HAND"
        },
        {
          "attribute": "ATTACK_SPEED",
          "amount": -3.2,
          "slot": "HAND"
        }
      ],
      "weaponSkill": {
        "key": "mjolnir_thunder",
        "mana": 45,
        "cooldown": 6,
        "effect": "Giáng sét AOE bán kính 5 gây 12.0 ST phép + choáng 1s."
      },
      "accessory": null,
      "recipe": null,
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
      "shop": null
    },
    {
      "id": "et_dagger_shadow",
      "name": "Đoản Đao Hắc Ám",
      "category": "Vũ Khí & Khiên 3D",
      "material": "DIAMOND_SWORD",
      "lore": [
        "Lưỡi dao siêu tốc của Tiếng Vọng Viễn Cổ.",
        "Bậc T3 · Rơi độc quyền: Tiếng Vọng Viễn Cổ",
        "✦ Model 3D Cao Cấp",
        "▸ Chuột phải: Ảnh Bộ Đột Kích (25 Mana | 4s)",
        "Lướt 6 block, tàng hình 3s & đòn đánh kế +50% ST."
      ],
      "icon": "assets/icons/et_dagger_shadow.png",
      "is3d": true,
      "attributes": [
        {
          "attribute": "ATTACK_DAMAGE",
          "amount": 4.0,
          "slot": "HAND"
        },
        {
          "attribute": "ATTACK_SPEED",
          "amount": -1.6,
          "slot": "HAND"
        }
      ],
      "weaponSkill": {
        "key": "shadow_ambush",
        "mana": 25,
        "cooldown": 4,
        "effect": "Lướt 6 block, tàng hình 3s & đòn đánh kế tiếp +50% sát thương."
      },
      "accessory": null,
      "recipe": null,
      "soulbound": false,
      "droppedBy": [
        {
          "bossId": "ET_AncientEcho",
          "bossName": "Tiếng Vọng Viễn Cổ",
          "chancePct": 35,
          "amount": 1
        }
      ],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_staff_snake",
      "name": "Trượng Hắc Xà Jormungandr",
      "category": "Vũ Khí & Khiên 3D",
      "material": "BLAZE_ROD",
      "lore": [
        "Trượng độc xà chạm khắc từ Xà Vương Mộ Quang.",
        "⚠ Trang bị Cổ Điển (Ngừng rơi mới — giới hạn chỉ số)",
        "✦ Model 3D Cao Cấp",
        "▸ Chuột phải: Độc Xà Phun Trào (30 Mana | 4s)",
        "Phóng sóng độc gây Trúng Độc II trên đường thẳng."
      ],
      "icon": "assets/icons/et_staff_snake.png",
      "is3d": true,
      "attributes": [
        {
          "attribute": "ATTACK_DAMAGE",
          "amount": 2.0,
          "slot": "HAND"
        },
        {
          "attribute": "ATTACK_SPEED",
          "amount": -2.8,
          "slot": "HAND"
        }
      ],
      "weaponSkill": {
        "key": "snake_venom",
        "mana": 30,
        "cooldown": 4,
        "effect": "Phóng luồng độc 11 đợt gây 10.5 ST phép + Trúng Độc II (5s)."
      },
      "accessory": null,
      "recipe": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_gauntlet_titan",
      "name": "Thiết Quyền Titan",
      "category": "Vũ Khí & Khiên 3D",
      "material": "NETHERITE_AXE",
      "lore": [
        "Găng tay khổng lồ của Thiết Giáp Cổ Đại.",
        "⚠ Trang bị Cổ Điển (Ngừng rơi mới — giới hạn chỉ số ≤ 9 ST)",
        "✦ Model 3D Cao Cấp",
        "▸ Chuột phải: Địa Chấn Khổng Lồ (35 Mana | 5s)",
        "Giậm đất tung hất mọi kẻ địch xung quanh."
      ],
      "icon": "assets/icons/et_gauntlet_titan.png",
      "is3d": true,
      "attributes": [
        {
          "attribute": "ATTACK_DAMAGE",
          "amount": 8.0,
          "slot": "HAND"
        },
        {
          "attribute": "ATTACK_SPEED",
          "amount": -3.0,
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
      "recipe": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_staff_anubis",
      "name": "Quyền Trượng Thần Anubis",
      "category": "Vũ Khí & Khiên 3D",
      "material": "BLAZE_ROD",
      "lore": [
        "Thánh trượng sa mạc của Thái Dương Thần.",
        "⚠ Trang bị Cổ Điển (Ngừng rơi mới — giới hạn chỉ số)",
        "✦ Model 3D Cao Cấp",
        "▸ Chuột phải: Ánh Sáng Sa Mạc (40 Mana | 6s)",
        "Chiếu tia năng lượng vàng hút sinh lực kẻ thù."
      ],
      "icon": "assets/icons/et_staff_anubis.png",
      "is3d": true,
      "attributes": [
        {
          "attribute": "ATTACK_DAMAGE",
          "amount": 2.0,
          "slot": "HAND"
        },
        {
          "attribute": "ATTACK_SPEED",
          "amount": -2.8,
          "slot": "HAND"
        }
      ],
      "weaponSkill": {
        "key": "anubis_beam",
        "mana": 40,
        "cooldown": 6,
        "effect": "Chiếu tia ánh sáng 13 block gây 13.5 ST phép + Héo Mòn I + tự buff Hấp Thụ I (8s)."
      },
      "accessory": null,
      "recipe": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_shield_medusa",
      "name": "Khiên Hóa Đá Medusa",
      "category": "Vũ Khí & Khiên 3D",
      "material": "SHIELD",
      "lore": [
        "Chiếc khiên mang ánh nhìn hóa đá kẻ tấn công.",
        "Bậc T3 · Rơi độc quyền: Thiết Giáp Cổ Đại",
        "✦ Model 3D Phát Sáng",
        "▸ Phản đòn khiên: Giảm 85% ST, +15 Mana, phản 4 ST & Chậm III 1.5s!"
      ],
      "icon": "assets/icons/et_shield_medusa.png",
      "is3d": true,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
      "soulbound": false,
      "droppedBy": [
        {
          "bossId": "ET_Wroughtnaut",
          "bossName": "Thiết Giáp Cổ Đại",
          "chancePct": 35,
          "amount": 1
        }
      ],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_spellbook_fire",
      "name": "Sách Phép: Hỏa Ngục",
      "category": "Sách Phép Cổ Đại",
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
      "recipe": {
        "itemId": "et_spellbook_fire",
        "outputAmount": 1,
        "unlockQuestId": "q2_lich",
        "unlockQuestTitle": "Boss: Pháp Sư Bất Tử",
        "unlockChapterTitle": "Chương II: 《Rừng Mộ Quang》",
        "grid": [
          {
            "material": "BLAZE_POWDER",
            "name": "Bột Quỷ Lửa",
            "short": "Bột Lửa",
            "color": "#fb923c",
            "icon": "assets/mc/blaze_powder.png"
          },
          {
            "material": "FIRE_CHARGE",
            "name": "Cầu Lửa",
            "short": "Cầu Lửa",
            "color": "#f97316",
            "icon": "assets/mc/fire_charge.png"
          },
          {
            "material": "BLAZE_POWDER",
            "name": "Bột Quỷ Lửa",
            "short": "Bột Lửa",
            "color": "#fb923c",
            "icon": "assets/mc/blaze_powder.png"
          },
          {
            "material": "BLAZE_POWDER",
            "name": "Bột Quỷ Lửa",
            "short": "Bột Lửa",
            "color": "#fb923c",
            "icon": "assets/mc/blaze_powder.png"
          },
          {
            "material": "BOOK",
            "name": "Sách Thường",
            "short": "Sách",
            "color": "#b45309",
            "icon": "assets/mc/book.png"
          },
          {
            "material": "BLAZE_POWDER",
            "name": "Bột Quỷ Lửa",
            "short": "Bột Lửa",
            "color": "#fb923c",
            "icon": "assets/mc/blaze_powder.png"
          },
          {
            "material": "DIAMOND",
            "name": "Kim Cương",
            "short": "Kim Cương",
            "color": "#22d3ee",
            "icon": "assets/mc/diamond.png"
          },
          {
            "material": "MAGMA_CREAM",
            "name": "Kem Magma",
            "short": "Kem Magma",
            "color": "#fb7185",
            "icon": "assets/mc/magma_cream.png"
          },
          {
            "material": "DIAMOND",
            "name": "Kim Cương",
            "short": "Kim Cương",
            "color": "#22d3ee",
            "icon": "assets/mc/diamond.png"
          }
        ],
        "summary": [
          "4× Bột Quỷ Lửa",
          "1× Cầu Lửa",
          "1× Sách Thường",
          "2× Kim Cương",
          "1× Kem Magma"
        ]
      },
      "soulbound": false,
      "droppedBy": [
        {
          "bossId": "ET_FrostfireLord",
          "bossName": "Hỏa Băng Song Đế",
          "chancePct": 30,
          "amount": 1
        },
        {
          "bossId": "ET_FireDragon",
          "bossName": "Hỏa Long Luyện Ngục",
          "chancePct": 25,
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
      "shop": null,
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
      "recipe": {
        "itemId": "et_spellbook_frost",
        "outputAmount": 1,
        "unlockQuestId": "qci_frost",
        "unlockQuestTitle": "Săn Băng Long Viễn Cổ",
        "unlockChapterTitle": "Khúc Ca Băng Hỏa",
        "grid": [
          {
            "material": "PACKED_ICE",
            "name": "Băng Nén",
            "short": "Băng Nén",
            "color": "#7dd3fc",
            "icon": "assets/mc/packed_ice.png"
          },
          {
            "material": "BLUE_ICE",
            "name": "Băng Xanh",
            "short": "Băng Xanh",
            "color": "#38bdf8",
            "icon": "assets/mc/blue_ice.png"
          },
          {
            "material": "PACKED_ICE",
            "name": "Băng Nén",
            "short": "Băng Nén",
            "color": "#7dd3fc",
            "icon": "assets/mc/packed_ice.png"
          },
          {
            "material": "PRISMARINE_CRYSTALS",
            "name": "Tinh Thể Hải Lân",
            "short": "Hải Lân",
            "color": "#5eead4",
            "icon": "assets/mc/prismarine_crystals.png"
          },
          {
            "material": "BOOK",
            "name": "Sách Thường",
            "short": "Sách",
            "color": "#b45309",
            "icon": "assets/mc/book.png"
          },
          {
            "material": "PRISMARINE_CRYSTALS",
            "name": "Tinh Thể Hải Lân",
            "short": "Hải Lân",
            "color": "#5eead4",
            "icon": "assets/mc/prismarine_crystals.png"
          },
          {
            "material": "DIAMOND",
            "name": "Kim Cương",
            "short": "Kim Cương",
            "color": "#22d3ee",
            "icon": "assets/mc/diamond.png"
          },
          {
            "material": "PACKED_ICE",
            "name": "Băng Nén",
            "short": "Băng Nén",
            "color": "#7dd3fc",
            "icon": "assets/mc/packed_ice.png"
          },
          {
            "material": "DIAMOND",
            "name": "Kim Cương",
            "short": "Kim Cương",
            "color": "#22d3ee",
            "icon": "assets/mc/diamond.png"
          }
        ],
        "summary": [
          "3× Băng Nén",
          "1× Băng Xanh",
          "2× Tinh Thể Hải Lân",
          "1× Sách Thường",
          "2× Kim Cương"
        ]
      },
      "soulbound": false,
      "droppedBy": [
        {
          "bossId": "ET_SnowQueen",
          "bossName": "Nữ Hoàng Băng Tuyết",
          "chancePct": 30,
          "amount": 1
        },
        {
          "bossId": "ET_FrostDragon",
          "bossName": "Băng Long Viễn Cổ",
          "chancePct": 25,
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
      "shop": null,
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
      "recipe": {
        "itemId": "et_spellbook_lightning",
        "outputAmount": 1,
        "unlockQuestId": "q4_valkyrie",
        "unlockQuestTitle": "Boss: Nữ Thần Valkyrie",
        "unlockChapterTitle": "Chương IV: 《Không Vực Thiên Cảnh》",
        "grid": [
          {
            "material": "COPPER_INGOT",
            "name": "Phôi Đồng",
            "short": "Đồng",
            "color": "#ea580c",
            "icon": "assets/mc/copper_ingot.png"
          },
          {
            "material": "LIGHTNING_ROD",
            "name": "Cột Thu Lôi",
            "short": "Thu Lôi",
            "color": "#f97316",
            "icon": "assets/mc/lightning_rod.png"
          },
          {
            "material": "COPPER_INGOT",
            "name": "Phôi Đồng",
            "short": "Đồng",
            "color": "#ea580c",
            "icon": "assets/mc/copper_ingot.png"
          },
          {
            "material": "AMETHYST_SHARD",
            "name": "Mảnh Thạch Anh",
            "short": "Thạch Anh",
            "color": "#c084fc",
            "icon": "assets/mc/amethyst_shard.png"
          },
          {
            "material": "BOOK",
            "name": "Sách Thường",
            "short": "Sách",
            "color": "#b45309",
            "icon": "assets/mc/book.png"
          },
          {
            "material": "AMETHYST_SHARD",
            "name": "Mảnh Thạch Anh",
            "short": "Thạch Anh",
            "color": "#c084fc",
            "icon": "assets/mc/amethyst_shard.png"
          },
          {
            "material": "DIAMOND",
            "name": "Kim Cương",
            "short": "Kim Cương",
            "color": "#22d3ee",
            "icon": "assets/mc/diamond.png"
          },
          {
            "material": "COPPER_INGOT",
            "name": "Phôi Đồng",
            "short": "Đồng",
            "color": "#ea580c",
            "icon": "assets/mc/copper_ingot.png"
          },
          {
            "material": "DIAMOND",
            "name": "Kim Cương",
            "short": "Kim Cương",
            "color": "#22d3ee",
            "icon": "assets/mc/diamond.png"
          }
        ],
        "summary": [
          "3× Phôi Đồng",
          "1× Cột Thu Lôi",
          "2× Mảnh Thạch Anh",
          "1× Sách Thường",
          "2× Kim Cương"
        ]
      },
      "soulbound": false,
      "droppedBy": [
        {
          "bossId": "ET_ValkyrieQueen",
          "bossName": "Nữ Thần Chiến Tranh Valkyrie",
          "chancePct": 25,
          "amount": 1
        }
      ],
      "questRewards": [
        {
          "chapterId": "ch4_aether",
          "chapterTitle": "Chương IV: 《Không Vực Thiên Cảnh》",
          "questTitle": "Boss: Nữ Thần Valkyrie",
          "amount": 1
        }
      ],
      "shop": null,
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
      "recipe": {
        "itemId": "et_spellbook_void",
        "outputAmount": 1,
        "unlockQuestId": "q3_echo",
        "unlockQuestTitle": "Boss: Tiếng Vọng Viễn Cổ",
        "unlockChapterTitle": "Chương III: 《Vườn Địa Hạ & Viễn Cổ》",
        "grid": [
          {
            "material": "OBSIDIAN",
            "name": "Hắc Diện Thạch",
            "short": "Obsidian",
            "color": "#6b21a8",
            "icon": "assets/mc/obsidian.png"
          },
          {
            "material": "CRYING_OBSIDIAN",
            "name": "Hắc Diện Thạch Khóc",
            "short": "Cry. Obs.",
            "color": "#a855f7",
            "icon": "assets/mc/crying_obsidian.png"
          },
          {
            "material": "OBSIDIAN",
            "name": "Hắc Diện Thạch",
            "short": "Obsidian",
            "color": "#6b21a8",
            "icon": "assets/mc/obsidian.png"
          },
          {
            "material": "ENDER_EYE",
            "name": "Mắt Ender",
            "short": "Mắt Ender",
            "color": "#34d399",
            "icon": "assets/mc/ender_eye.png"
          },
          {
            "material": "BOOK",
            "name": "Sách Thường",
            "short": "Sách",
            "color": "#b45309",
            "icon": "assets/mc/book.png"
          },
          {
            "material": "ENDER_EYE",
            "name": "Mắt Ender",
            "short": "Mắt Ender",
            "color": "#34d399",
            "icon": "assets/mc/ender_eye.png"
          },
          {
            "material": "DIAMOND",
            "name": "Kim Cương",
            "short": "Kim Cương",
            "color": "#22d3ee",
            "icon": "assets/mc/diamond.png"
          },
          {
            "material": "ECHO_SHARD",
            "name": "Mảnh Tiếng Vọng",
            "short": "Echo Shard",
            "color": "#0891b2",
            "icon": "assets/mc/echo_shard.png"
          },
          {
            "material": "DIAMOND",
            "name": "Kim Cương",
            "short": "Kim Cương",
            "color": "#22d3ee",
            "icon": "assets/mc/diamond.png"
          }
        ],
        "summary": [
          "2× Hắc Diện Thạch",
          "1× Hắc Diện Thạch Khóc",
          "2× Mắt Ender",
          "1× Sách Thường",
          "2× Kim Cương",
          "1× Mảnh Tiếng Vọng"
        ]
      },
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
      "shop": null,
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
      "recipe": {
        "itemId": "et_spellbook_holy",
        "outputAmount": 1,
        "unlockQuestId": "q4b_starlight",
        "unlockQuestTitle": "Boss: Vệ Binh Tinh Tú",
        "unlockChapterTitle": "Chương IV-B: 《Phồn Tinh Điểm Đăng》",
        "grid": [
          {
            "material": "GOLD_INGOT",
            "name": "Phôi Vàng",
            "short": "Vàng",
            "color": "#facc15",
            "icon": "assets/mc/gold_ingot.png"
          },
          {
            "material": "GOLDEN_APPLE",
            "name": "Táo Vàng",
            "short": "Táo Vàng",
            "color": "#fde047",
            "icon": "assets/mc/golden_apple.png"
          },
          {
            "material": "GOLD_INGOT",
            "name": "Phôi Vàng",
            "short": "Vàng",
            "color": "#facc15",
            "icon": "assets/mc/gold_ingot.png"
          },
          {
            "material": "GLOWSTONE_DUST",
            "name": "Bụi Đá Phát Sáng",
            "short": "Đá Sáng",
            "color": "#fde047",
            "icon": "assets/mc/glowstone_dust.png"
          },
          {
            "material": "BOOK",
            "name": "Sách Thường",
            "short": "Sách",
            "color": "#b45309",
            "icon": "assets/mc/book.png"
          },
          {
            "material": "GLOWSTONE_DUST",
            "name": "Bụi Đá Phát Sáng",
            "short": "Đá Sáng",
            "color": "#fde047",
            "icon": "assets/mc/glowstone_dust.png"
          },
          {
            "material": "DIAMOND",
            "name": "Kim Cương",
            "short": "Kim Cương",
            "color": "#22d3ee",
            "icon": "assets/mc/diamond.png"
          },
          {
            "material": "GOLD_INGOT",
            "name": "Phôi Vàng",
            "short": "Vàng",
            "color": "#facc15",
            "icon": "assets/mc/gold_ingot.png"
          },
          {
            "material": "DIAMOND",
            "name": "Kim Cương",
            "short": "Kim Cương",
            "color": "#22d3ee",
            "icon": "assets/mc/diamond.png"
          }
        ],
        "summary": [
          "3× Phôi Vàng",
          "1× Táo Vàng",
          "2× Bụi Đá Phát Sáng",
          "1× Sách Thường",
          "2× Kim Cương"
        ]
      },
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
      "shop": null,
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
      "material": "PAPER",
      "lore": [
        "Phụ kiện ô [Nhẫn] — Trang bị qua /et acc.",
        "• +30 Mana Tối Đa",
        "• +1.5 Hồi Mana/giây"
      ],
      "icon": "assets/icons/et_ring_mana.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": {
        "slot": "RING",
        "maxHp": 0,
        "attackDmg": 0,
        "moveSpeedPct": 0,
        "maxMana": 30,
        "manaRegen": 1.5,
        "spellPowerPct": 0,
        "xpBonusPct": 0,
        "dynamicLight": false,
        "vampiric": false
      },
      "recipe": {
        "itemId": "et_ring_mana",
        "outputAmount": 1,
        "unlockQuestId": "ql_cook_soup",
        "unlockQuestTitle": "Đầu Bếp Thảo Dược",
        "unlockChapterTitle": "Mỹ Thực & Thần Nông",
        "grid": [
          {
            "material": "GOLD_INGOT",
            "name": "Phôi Vàng",
            "short": "Vàng",
            "color": "#facc15",
            "icon": "assets/mc/gold_ingot.png"
          },
          {
            "material": "AMETHYST_SHARD",
            "name": "Mảnh Thạch Anh",
            "short": "Thạch Anh",
            "color": "#c084fc",
            "icon": "assets/mc/amethyst_shard.png"
          },
          {
            "material": "GOLD_INGOT",
            "name": "Phôi Vàng",
            "short": "Vàng",
            "color": "#facc15",
            "icon": "assets/mc/gold_ingot.png"
          },
          {
            "material": "GOLD_INGOT",
            "name": "Phôi Vàng",
            "short": "Vàng",
            "color": "#facc15",
            "icon": "assets/mc/gold_ingot.png"
          },
          null,
          {
            "material": "GOLD_INGOT",
            "name": "Phôi Vàng",
            "short": "Vàng",
            "color": "#facc15",
            "icon": "assets/mc/gold_ingot.png"
          },
          {
            "material": "GOLD_INGOT",
            "name": "Phôi Vàng",
            "short": "Vàng",
            "color": "#facc15",
            "icon": "assets/mc/gold_ingot.png"
          },
          {
            "material": "LAPIS_BLOCK",
            "name": "Khối Lưu Ly",
            "short": "Khối Lapis",
            "color": "#2563eb",
            "icon": "assets/mc/lapis_block.png"
          },
          {
            "material": "GOLD_INGOT",
            "name": "Phôi Vàng",
            "short": "Vàng",
            "color": "#facc15",
            "icon": "assets/mc/gold_ingot.png"
          }
        ],
        "summary": [
          "6× Phôi Vàng",
          "1× Mảnh Thạch Anh",
          "1× Khối Lưu Ly"
        ]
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
      "material": "PAPER",
      "lore": [
        "Phụ kiện ô [Nhẫn] — Trang bị qua /et acc.",
        "• +2.0 Sát Thương Cận Chiến",
        "• +10% Sát Thương Phép Thuật"
      ],
      "icon": "assets/icons/et_ring_power.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": {
        "slot": "RING",
        "maxHp": 0,
        "attackDmg": 2.0,
        "moveSpeedPct": 0,
        "maxMana": 0,
        "manaRegen": 0,
        "spellPowerPct": 10,
        "xpBonusPct": 0,
        "dynamicLight": false,
        "vampiric": false
      },
      "recipe": {
        "itemId": "et_ring_power",
        "outputAmount": 1,
        "unlockQuestId": "qci_fire",
        "unlockQuestTitle": "Săn Hỏa Long Luyện Ngục",
        "unlockChapterTitle": "Khúc Ca Băng Hỏa",
        "grid": [
          {
            "material": "GOLD_INGOT",
            "name": "Phôi Vàng",
            "short": "Vàng",
            "color": "#facc15",
            "icon": "assets/mc/gold_ingot.png"
          },
          {
            "material": "BLAZE_POWDER",
            "name": "Bột Quỷ Lửa",
            "short": "Bột Lửa",
            "color": "#fb923c",
            "icon": "assets/mc/blaze_powder.png"
          },
          {
            "material": "GOLD_INGOT",
            "name": "Phôi Vàng",
            "short": "Vàng",
            "color": "#facc15",
            "icon": "assets/mc/gold_ingot.png"
          },
          {
            "material": "GOLD_INGOT",
            "name": "Phôi Vàng",
            "short": "Vàng",
            "color": "#facc15",
            "icon": "assets/mc/gold_ingot.png"
          },
          null,
          {
            "material": "GOLD_INGOT",
            "name": "Phôi Vàng",
            "short": "Vàng",
            "color": "#facc15",
            "icon": "assets/mc/gold_ingot.png"
          },
          {
            "material": "GOLD_INGOT",
            "name": "Phôi Vàng",
            "short": "Vàng",
            "color": "#facc15",
            "icon": "assets/mc/gold_ingot.png"
          },
          {
            "material": "DIAMOND",
            "name": "Kim Cương",
            "short": "Kim Cương",
            "color": "#22d3ee",
            "icon": "assets/mc/diamond.png"
          },
          {
            "material": "GOLD_INGOT",
            "name": "Phôi Vàng",
            "short": "Vàng",
            "color": "#facc15",
            "icon": "assets/mc/gold_ingot.png"
          }
        ],
        "summary": [
          "6× Phôi Vàng",
          "1× Bột Quỷ Lửa",
          "1× Kim Cương"
        ]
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
      "shop": null
    },
    {
      "id": "et_ring_vampiric",
      "name": "Nhẫn Huyết Nguyệt",
      "category": "Phụ Kiện Curios",
      "material": "PAPER",
      "lore": [
        "Phụ kiện ô [Nhẫn] — Trang bị qua /et acc.",
        "• Hút 5% máu khi tấn công kẻ địch",
        "• +1.0 Sát Thương Cận Chiến"
      ],
      "icon": "assets/icons/et_ring_vampiric.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": {
        "slot": "RING",
        "maxHp": 0,
        "attackDmg": 1.0,
        "moveSpeedPct": 0,
        "maxMana": 0,
        "manaRegen": 0,
        "spellPowerPct": 0,
        "xpBonusPct": 0,
        "dynamicLight": false,
        "vampiric": true
      },
      "recipe": {
        "itemId": "et_ring_vampiric",
        "outputAmount": 1,
        "unlockQuestId": "q2c_warden",
        "unlockQuestTitle": "Boss: Cai Ngục Tế Bào",
        "unlockChapterTitle": "Chương II-C: 《Hầm Ngục Tế Bào》",
        "grid": [
          {
            "material": "GOLD_INGOT",
            "name": "Phôi Vàng",
            "short": "Vàng",
            "color": "#facc15",
            "icon": "assets/mc/gold_ingot.png"
          },
          {
            "material": "REDSTONE_BLOCK",
            "name": "Khối Redstone",
            "short": "Khối Đá Đỏ",
            "color": "#ef4444",
            "icon": "assets/mc/redstone_block.png"
          },
          {
            "material": "GOLD_INGOT",
            "name": "Phôi Vàng",
            "short": "Vàng",
            "color": "#facc15",
            "icon": "assets/mc/gold_ingot.png"
          },
          {
            "material": "GOLD_INGOT",
            "name": "Phôi Vàng",
            "short": "Vàng",
            "color": "#facc15",
            "icon": "assets/mc/gold_ingot.png"
          },
          null,
          {
            "material": "GOLD_INGOT",
            "name": "Phôi Vàng",
            "short": "Vàng",
            "color": "#facc15",
            "icon": "assets/mc/gold_ingot.png"
          },
          {
            "material": "GOLD_INGOT",
            "name": "Phôi Vàng",
            "short": "Vàng",
            "color": "#facc15",
            "icon": "assets/mc/gold_ingot.png"
          },
          {
            "material": "NETHERITE_SCRAP",
            "name": "Mảnh Netherite",
            "short": "Mảnh Neth.",
            "color": "#a8a29e",
            "icon": "assets/mc/netherite_scrap.png"
          },
          {
            "material": "GOLD_INGOT",
            "name": "Phôi Vàng",
            "short": "Vàng",
            "color": "#facc15",
            "icon": "assets/mc/gold_ingot.png"
          }
        ],
        "summary": [
          "6× Phôi Vàng",
          "1× Khối Redstone",
          "1× Mảnh Netherite"
        ]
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
      "shop": null
    },
    {
      "id": "et_amulet_vitality",
      "name": "Dây Chuyền Sinh Lực",
      "category": "Phụ Kiện Curios",
      "material": "PAPER",
      "lore": [
        "Phụ kiện ô [Dây Chuyền] — Trang bị qua /et acc.",
        "• +4.0 Máu Tối Đa (2 Tim)"
      ],
      "icon": "assets/icons/et_amulet_vitality.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": {
        "slot": "NECKLACE",
        "maxHp": 4.0,
        "attackDmg": 0,
        "moveSpeedPct": 0,
        "maxMana": 0,
        "manaRegen": 0,
        "spellPowerPct": 0,
        "xpBonusPct": 0,
        "dynamicLight": false,
        "vampiric": false
      },
      "recipe": {
        "itemId": "et_amulet_vitality",
        "outputAmount": 1,
        "unlockQuestId": "q2b_queen",
        "unlockQuestTitle": "Boss: Ong Chúa Mật Ngọt",
        "unlockChapterTitle": "Chương II-B: 《Thế Giới Mật Ngọt》",
        "grid": [
          null,
          {
            "material": "STRING",
            "name": "Sợi Chỉ",
            "short": "Chỉ",
            "color": "#e2e8f0",
            "icon": "assets/mc/string.png"
          },
          null,
          {
            "material": "STRING",
            "name": "Sợi Chỉ",
            "short": "Chỉ",
            "color": "#e2e8f0",
            "icon": "assets/mc/string.png"
          },
          null,
          {
            "material": "STRING",
            "name": "Sợi Chỉ",
            "short": "Chỉ",
            "color": "#e2e8f0",
            "icon": "assets/mc/string.png"
          },
          {
            "material": "GOLD_INGOT",
            "name": "Phôi Vàng",
            "short": "Vàng",
            "color": "#facc15",
            "icon": "assets/mc/gold_ingot.png"
          },
          {
            "material": "GOLDEN_APPLE",
            "name": "Táo Vàng",
            "short": "Táo Vàng",
            "color": "#fde047",
            "icon": "assets/mc/golden_apple.png"
          },
          {
            "material": "GOLD_INGOT",
            "name": "Phôi Vàng",
            "short": "Vàng",
            "color": "#facc15",
            "icon": "assets/mc/gold_ingot.png"
          }
        ],
        "summary": [
          "3× Sợi Chỉ",
          "2× Phôi Vàng",
          "1× Táo Vàng"
        ]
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
      "shop": null
    },
    {
      "id": "et_amulet_wind",
      "name": "Dây Chuyền Phong Thần",
      "category": "Phụ Kiện Curios",
      "material": "PAPER",
      "lore": [
        "Phụ kiện ô [Dây Chuyền] — Trang bị qua /et acc.",
        "• +12% Tốc Độ Di Chuyển",
        "• +1.0 Hồi Mana/giây"
      ],
      "icon": "assets/icons/et_amulet_wind.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": {
        "slot": "NECKLACE",
        "maxHp": 0,
        "attackDmg": 0,
        "moveSpeedPct": 12,
        "maxMana": 0,
        "manaRegen": 1.0,
        "spellPowerPct": 0,
        "xpBonusPct": 0,
        "dynamicLight": false,
        "vampiric": false
      },
      "recipe": {
        "itemId": "et_amulet_wind",
        "outputAmount": 1,
        "unlockQuestId": "ql_upgrade_pet",
        "unlockQuestTitle": "Gắn Kết Đồng Hành",
        "unlockChapterTitle": "Bạn Đồng Hành Thân Thiết",
        "grid": [
          null,
          {
            "material": "STRING",
            "name": "Sợi Chỉ",
            "short": "Chỉ",
            "color": "#e2e8f0",
            "icon": "assets/mc/string.png"
          },
          null,
          {
            "material": "STRING",
            "name": "Sợi Chỉ",
            "short": "Chỉ",
            "color": "#e2e8f0",
            "icon": "assets/mc/string.png"
          },
          null,
          {
            "material": "STRING",
            "name": "Sợi Chỉ",
            "short": "Chỉ",
            "color": "#e2e8f0",
            "icon": "assets/mc/string.png"
          },
          {
            "material": "FEATHER",
            "name": "Lông Vũ",
            "short": "Lông Vũ",
            "color": "#f1f5f9",
            "icon": "assets/mc/feather.png"
          },
          {
            "material": "PHANTOM_MEMBRANE",
            "name": "Màng Phantom",
            "short": "Màng Ma",
            "color": "#cbd5e1",
            "icon": "assets/mc/phantom_membrane.png"
          },
          {
            "material": "FEATHER",
            "name": "Lông Vũ",
            "short": "Lông Vũ",
            "color": "#f1f5f9",
            "icon": "assets/mc/feather.png"
          }
        ],
        "summary": [
          "3× Sợi Chỉ",
          "2× Lông Vũ",
          "1× Màng Phantom"
        ]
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
      "shop": null
    },
    {
      "id": "et_belt_lantern",
      "name": "Đai Đèn Thắt Lưng",
      "category": "Phụ Kiện Curios",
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
        "maxHp": 0,
        "attackDmg": 0,
        "moveSpeedPct": 0,
        "maxMana": 10,
        "manaRegen": 0,
        "spellPowerPct": 0,
        "xpBonusPct": 0,
        "dynamicLight": true,
        "vampiric": false
      },
      "recipe": {
        "itemId": "et_belt_lantern",
        "outputAmount": 1,
        "unlockQuestId": "qc_undead",
        "unlockQuestTitle": "Thanh Trừng Bóng Tối",
        "unlockChapterTitle": "Chiến Đấu Phiên: Khảo Nghiệm",
        "grid": [
          {
            "material": "LEATHER",
            "name": "Da Bò",
            "short": "Da",
            "color": "#b45309",
            "icon": "assets/mc/leather.png"
          },
          {
            "material": "IRON_INGOT",
            "name": "Phôi Sắt",
            "short": "Sắt",
            "color": "#e2e8f0",
            "icon": "assets/mc/iron_ingot.png"
          },
          {
            "material": "LEATHER",
            "name": "Da Bò",
            "short": "Da",
            "color": "#b45309",
            "icon": "assets/mc/leather.png"
          },
          {
            "material": "IRON_INGOT",
            "name": "Phôi Sắt",
            "short": "Sắt",
            "color": "#e2e8f0",
            "icon": "assets/mc/iron_ingot.png"
          },
          {
            "material": "LANTERN",
            "name": "Đèn Lồng",
            "short": "Đèn Lồng",
            "color": "#f59e0b",
            "icon": "assets/mc/lantern.png"
          },
          {
            "material": "IRON_INGOT",
            "name": "Phôi Sắt",
            "short": "Sắt",
            "color": "#e2e8f0",
            "icon": "assets/mc/iron_ingot.png"
          },
          {
            "material": "LEATHER",
            "name": "Da Bò",
            "short": "Da",
            "color": "#b45309",
            "icon": "assets/mc/leather.png"
          },
          {
            "material": "IRON_INGOT",
            "name": "Phôi Sắt",
            "short": "Sắt",
            "color": "#e2e8f0",
            "icon": "assets/mc/iron_ingot.png"
          },
          {
            "material": "LEATHER",
            "name": "Da Bò",
            "short": "Da",
            "color": "#b45309",
            "icon": "assets/mc/leather.png"
          }
        ],
        "summary": [
          "4× Da Bò",
          "4× Phôi Sắt",
          "1× Đèn Lồng"
        ]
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
        "maxHp": 0,
        "attackDmg": 0,
        "moveSpeedPct": 0,
        "maxMana": 25,
        "manaRegen": 1.5,
        "spellPowerPct": 0,
        "xpBonusPct": 25,
        "dynamicLight": false,
        "vampiric": false
      },
      "recipe": {
        "itemId": "et_emblem_scholar",
        "outputAmount": 1,
        "unlockQuestId": "q4b_explore",
        "unlockQuestTitle": "Khám Phá Quần Xã",
        "unlockChapterTitle": "Chương IV-B: 《Phồn Tinh Điểm Đăng》",
        "grid": [
          {
            "material": "GOLD_INGOT",
            "name": "Phôi Vàng",
            "short": "Vàng",
            "color": "#facc15",
            "icon": "assets/mc/gold_ingot.png"
          },
          {
            "material": "EMERALD",
            "name": "Ngọc Lục Bảo",
            "short": "Lục Bảo",
            "color": "#10b981",
            "icon": "assets/mc/emerald.png"
          },
          {
            "material": "GOLD_INGOT",
            "name": "Phôi Vàng",
            "short": "Vàng",
            "color": "#facc15",
            "icon": "assets/mc/gold_ingot.png"
          },
          {
            "material": "BOOK",
            "name": "Sách Thường",
            "short": "Sách",
            "color": "#b45309",
            "icon": "assets/mc/book.png"
          },
          {
            "material": "DIAMOND",
            "name": "Kim Cương",
            "short": "Kim Cương",
            "color": "#22d3ee",
            "icon": "assets/mc/diamond.png"
          },
          {
            "material": "BOOK",
            "name": "Sách Thường",
            "short": "Sách",
            "color": "#b45309",
            "icon": "assets/mc/book.png"
          },
          {
            "material": "GOLD_INGOT",
            "name": "Phôi Vàng",
            "short": "Vàng",
            "color": "#facc15",
            "icon": "assets/mc/gold_ingot.png"
          },
          {
            "material": "EMERALD",
            "name": "Ngọc Lục Bảo",
            "short": "Lục Bảo",
            "color": "#10b981",
            "icon": "assets/mc/emerald.png"
          },
          {
            "material": "GOLD_INGOT",
            "name": "Phôi Vàng",
            "short": "Vàng",
            "color": "#facc15",
            "icon": "assets/mc/gold_ingot.png"
          }
        ],
        "summary": [
          "4× Phôi Vàng",
          "2× Ngọc Lục Bảo",
          "2× Sách Thường",
          "1× Kim Cương"
        ]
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
      "shop": null
    },
    {
      "id": "et_emblem_endless",
      "name": "Huy Hiệu Vô Tận",
      "category": "Phụ Kiện Curios",
      "material": "PAPER",
      "lore": [
        "Phụ kiện ô [Huy Hiệu] — Thánh vật tối thượng.",
        "• +4.0 Máu Tối Đa & +2.0 Sát Thương",
        "• +30 Mana Tối Đa, +1.5/s & +15% Sát Thương Phép"
      ],
      "icon": "assets/icons/et_emblem_endless.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": {
        "slot": "EMBLEM",
        "maxHp": 4.0,
        "attackDmg": 2.0,
        "moveSpeedPct": 0,
        "maxMana": 30,
        "manaRegen": 1.5,
        "spellPowerPct": 15,
        "xpBonusPct": 0,
        "dynamicLight": false,
        "vampiric": false
      },
      "recipe": null,
      "soulbound": false,
      "droppedBy": [
        {
          "bossId": "ET_EndlessOverlord",
          "bossName": "Chúa Tể Vô Tận",
          "chancePct": 35,
          "amount": 1
        }
      ],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_crown_twilight",
      "name": "Vương Miện Mộ Quang",
      "category": "Vương Miện & Mũ 3D",
      "material": "PAPER",
      "lore": [
        "Mũ 3D Rừng Mộ Quang — Hiển thị trực tiếp trên đầu.",
        "• +2 Giáp · +2 Máu · +15 Mana Tối Đa",
        "✦ Nội tại: Nhìn Đêm khi ở nơi tối (Ánh sáng ≤ 7)",
        "▸ Chuột phải hoặc kéo vào ô Mũ để đội!"
      ],
      "icon": "assets/icons/et_crown_twilight.png",
      "is3d": true,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_crown_lich",
      "name": "Vương Miện Pháp Sư Bất Tử",
      "category": "Vương Miện & Mũ 3D",
      "material": "PAPER",
      "lore": [
        "Mũ 3D Vương Miện Tử Linh phát sáng.",
        "• +3 Giáp · +35 Mana · +1.5 Mana/giây · +8% Phép",
        "✦ Nội tại: Hào quang Tử Linh quanh đầu",
        "▸ Chuột phải hoặc kéo vào ô Mũ để đội!"
      ],
      "icon": "assets/icons/et_crown_lich.png",
      "is3d": true,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_crown_frost",
      "name": "Vương Miện Băng Tuyết",
      "category": "Vương Miện & Mũ 3D",
      "material": "PAPER",
      "lore": [
        "Mũ 3D Vương Miện Pha Lê Băng.",
        "• +3 Giáp · +3 Máu · +25 Mana · +6% Phép",
        "✦ Nội tại: Miễn nhiễm làm Chậm & hào quang tuyết",
        "▸ Chuột phải hoặc kéo vào ô Mũ để đội!"
      ],
      "icon": "assets/icons/et_crown_frost.png",
      "is3d": true,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
      "soulbound": false,
      "droppedBy": [
        {
          "bossId": "ET_SnowQueen",
          "bossName": "Nữ Hoàng Băng Tuyết",
          "chancePct": 30,
          "amount": 1
        }
      ],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_mask_echo",
      "name": "Mặt Nạ Tử Thần Viễn Cổ",
      "category": "Vương Miện & Mũ 3D",
      "material": "PAPER",
      "lore": [
        "Mũ 3D Giáp Tử Thần từ Vườn Địa Hạ.",
        "• +4 Giáp · +4 Máu · +1.5 Sát Thương",
        "✦ Nội tại: Nhìn Đêm & miễn nhiễm Mù / Bóng Tối",
        "▸ Chuột phải hoặc kéo vào ô Mũ để đội!"
      ],
      "icon": "assets/icons/et_mask_echo.png",
      "is3d": true,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
      "soulbound": false,
      "droppedBy": [
        {
          "bossId": "ET_ForgottenGuardian",
          "bossName": "Kẻ Quên Lãng",
          "chancePct": 25,
          "amount": 1
        }
      ],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_halo_valkyrie",
      "name": "Vầng Hào Quang Valkyrie",
      "category": "Vương Miện & Mũ 3D",
      "material": "PAPER",
      "lore": [
        "Mũ 3D Vòng Thiên Thần Chiến Tranh.",
        "• +4 Giáp · +4 Máu · +10% Tốc Độ · +25 Mana",
        "✦ Nội tại: Giữ Shift khi rơi để kích hoạt Rơi Chậm",
        "▸ Chuột phải hoặc kéo vào ô Mũ để đội!"
      ],
      "icon": "assets/icons/et_halo_valkyrie.png",
      "is3d": true,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_crown_overlord",
      "name": "Vương Miện Chúa Tể Vô Tận",
      "category": "Vương Miện & Mũ 3D",
      "material": "PAPER",
      "lore": [
        "Mũ 3D Vương Miện Tối Thượng của Boss Cuối.",
        "• +6 Giáp · +6 Máu · +2.0 ST · +50 Mana · +12% Phép",
        "✦ Nội tại: Kháng Lửa vĩnh viễn & hào quang Hư Vô",
        "▸ Chuột phải hoặc kéo vào ô Mũ để đội!"
      ],
      "icon": "assets/icons/et_crown_overlord.png",
      "is3d": true,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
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
      "material": "PAPER",
      "lore": [
        "Mũ 3D Vương Miện Vàng của Thế Giới Mật Ngọt.",
        "• +2 Giáp · +2 Máu · +1.0 Mana/giây",
        "✦ Nội tại: Tốc Độ I khi Máu ≥ 80% & hạt mật ong",
        "▸ Chuột phải hoặc kéo vào ô Mũ để đội!"
      ],
      "icon": "assets/icons/et_crown_honey.png",
      "is3d": true,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
      "soulbound": false,
      "droppedBy": [
        {
          "bossId": "ET_HoneyQueen",
          "bossName": "Ong Chúa Mật Ngọt",
          "chancePct": 30,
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
      "shop": null
    },
    {
      "id": "et_crown_starlight",
      "name": "Vương Miện Tinh Tú",
      "category": "Vương Miện & Mũ 3D",
      "material": "PAPER",
      "lore": [
        "Mũ 3D Vương Miện Ánh Sao của Vệ Binh Tinh Tú.",
        "• +4 Giáp · +45 Mana · +2.0 Mana/s · +10% Phép",
        "✦ Nội tại: +10% Kinh Nghiệm & hào quang Tinh Tú",
        "▸ Chuột phải hoặc kéo vào ô Mũ để đội!"
      ],
      "icon": "assets/icons/et_crown_starlight.png",
      "is3d": true,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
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
      "material": "PAPER",
      "lore": [
        "Mũ 3D Vương Miện Hoàng Kim của Vua Slime Hội Lưu.",
        "• +2 Giáp · +2 Máu · +15% Kháng Đẩy Lùi",
        "✦ Nội tại: Bật Nhảy I & giảm 40% sát thương rơi",
        "▸ Chuột phải hoặc kéo vào ô Mũ để đội!"
      ],
      "icon": "assets/icons/et_crown_slime.png",
      "is3d": true,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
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
      "material": "PAPER",
      "lore": [
        "Mũ 3D cặp sừng Quỷ Vương rớt từ Chúa Tể Vô Tận.",
        "• +4 Giáp · +2 Máu · +2.5 Sát Thương",
        "✦ Nội tại: Kháng Lửa vĩnh viễn & hào quang lửa",
        "▸ Chuột phải hoặc kéo vào ô Mũ để đội!"
      ],
      "icon": "assets/icons/et_hat_demon_horns.png",
      "is3d": true,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
      "soulbound": false,
      "droppedBy": [
        {
          "bossId": "ET_EndlessOverlord",
          "bossName": "Chúa Tể Vô Tận",
          "chancePct": 40,
          "amount": 1
        },
        {
          "bossId": "ET_PumpkinLord",
          "bossName": "Lãnh Chúa Bí Ngô",
          "chancePct": 25,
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
      "material": "PAPER",
      "lore": [
        "Mũ 3D Mũ Phù Thủy cổ điển.",
        "• +2 Giáp · +35 Mana · +2.0 Mana/s · +10% Phép",
        "✦ Nội tại: Miễn nhiễm Độc & hào quang ma thuật",
        "▸ Chuột phải hoặc kéo vào ô Mũ để đội!"
      ],
      "icon": "assets/icons/et_hat_witch.png",
      "is3d": true,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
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
      "material": "PAPER",
      "lore": [
        "Mũ 3D Mũ Đầu Bếp dành cho bậc thầy ẩm thực.",
        "• +2 Giáp · +2 Máu",
        "✦ Nội tại: Tự hồi nhẹ độ no & ×1.5 thời gian buff /et cook",
        "▸ Chuột phải hoặc kéo vào ô Mũ để đội!"
      ],
      "icon": "assets/icons/et_hat_chef.png",
      "is3d": true,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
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
      "material": "BOOK",
      "lore": [
        "Cuốn sổ ghi chép hành trình chinh phục Vô Tận Giới.",
        "▸ Chuột phải để mở Giao Diện Nhiệm Vụ!",
        "✦ Linh Hồn Gắn Kết: Không bị rơi khi chết"
      ],
      "icon": "assets/icons/et_handbook.png",
      "is3d": true,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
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
      "id": "et_boss_map",
      "name": "Bản Đồ Du Hành Thủ Lĩnh",
      "category": "Chìa Khóa & Ấn Ký",
      "material": "FILLED_MAP",
      "lore": [
        "Bản đồ cổ dẫn đường tới Công Trình Thủ Lĩnh theo đúng cốt truyện.",
        "▸ Chuột phải (ngoài công trình): Dò tọa độ Boss kế tiếp",
        "▸ Shift + Chuột phải: Đổi Boss đã mở khóa để định vị",
        "▸ Chuột phải (trong công trình): Dâng lễ vật & Mana thức tỉnh Boss!"
      ],
      "icon": "assets/icons/et_boss_map.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [],
      "shop": {
        "amount": 1,
        "buyVault": 150.0,
        "buyCoins": 0,
        "sellVault": 0.0
      }
    },
    {
      "id": "et_coin",
      "name": "Xu Lữ Khách",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "material": "GOLD_NUGGET",
      "lore": [
        "Tiền tệ cổ xưa lưu hành trong Vô Tận Lữ Quán.",
        "Dùng để trao đổi vật phẩm & bạn đồng hành."
      ],
      "icon": "assets/icons/et_coin.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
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
      "material": "TRIPWIRE_HOOK",
      "lore": [
        "Chứng nhận hoàn thành Chương I cốt truyện.",
        "✦ Tụ tập đủ 5 Chứng Nhận Chương I–V tại /et acc hoặc Bàn Chế Tạo để hợp thành Thánh Ấn Biên Niên!",
        "✦ Linh Hồn Gắn Kết: Không bị rơi khi chết"
      ],
      "icon": "assets/icons/et_key_twilight.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
      "soulbound": true,
      "droppedBy": [],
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
      "material": "TRIPWIRE_HOOK",
      "lore": [
        "Chứng nhận hoàn thành Chương II cốt truyện.",
        "✦ Tụ tập đủ 5 Chứng Nhận Chương I–V tại /et acc hoặc Bàn Chế Tạo để hợp thành Thánh Ấn Biên Niên!",
        "✦ Linh Hồn Gắn Kết: Không bị rơi khi chết"
      ],
      "icon": "assets/icons/et_key_undergarden.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
      "soulbound": true,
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
      "id": "et_key_aether",
      "name": "Ấn Ký Không Vực Thiên Cảnh",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "material": "TRIPWIRE_HOOK",
      "lore": [
        "Chứng nhận hoàn thành Chương III cốt truyện.",
        "✦ Tụ tập đủ 5 Chứng Nhận Chương I–V tại /et acc hoặc Bàn Chế Tạo để hợp thành Thánh Ấn Biên Niên!",
        "✦ Linh Hồn Gắn Kết: Không bị rơi khi chết"
      ],
      "icon": "assets/icons/et_key_aether.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
      "soulbound": true,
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
      "id": "et_key_cataclysm",
      "name": "Ấn Ký Hư Vô Chi Địa",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "material": "TRIPWIRE_HOOK",
      "lore": [
        "Chứng nhận hoàn thành Chương IV cốt truyện.",
        "✦ Tụ tập đủ 5 Chứng Nhận Chương I–V tại /et acc hoặc Bàn Chế Tạo để hợp thành Thánh Ấn Biên Niên!",
        "✦ Linh Hồn Gắn Kết: Không bị rơi khi chết"
      ],
      "icon": "assets/icons/et_key_cataclysm.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
      "soulbound": true,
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
      "id": "et_summon_guardian",
      "name": "Đá Triệu Hồi: Hộ Vệ Rừng Sâu",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "material": "EMERALD",
      "lore": [
        "Chuột phải bên trong công trình tương ứng để triệu hồi Boss."
      ],
      "icon": "assets/icons/et_summon_guardian.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_summon_naga",
      "name": "Đá Triệu Hồi: Xà Vương Mộ Quang",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "material": "EMERALD",
      "lore": [
        "Chuột phải bên trong công trình tương ứng để triệu hồi Boss."
      ],
      "icon": "assets/icons/et_summon_naga.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_summon_lich",
      "name": "Đá Triệu Hồi: Pháp Sư Bất Tử",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "material": "AMETHYST_SHARD",
      "lore": [
        "Chuột phải bên trong công trình tương ứng để triệu hồi Boss."
      ],
      "icon": "assets/icons/et_summon_lich.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_summon_snowqueen",
      "name": "Đá Triệu Hồi: Nữ Hoàng Băng Tuyết",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "material": "PRISMARINE_CRYSTALS",
      "lore": [
        "Chuột phải bên trong công trình tương ứng để triệu hồi Boss."
      ],
      "icon": "assets/icons/et_summon_snowqueen.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_summon_forgotten",
      "name": "Đá Triệu Hồi: Kẻ Quên Lãng",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "material": "ECHO_SHARD",
      "lore": [
        "Chuột phải bên trong công trình tương ứng để triệu hồi Boss."
      ],
      "icon": "assets/icons/et_summon_forgotten.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_summon_echo",
      "name": "Đá Triệu Hồi: Tiếng Vọng Viễn Cổ",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "material": "ECHO_SHARD",
      "lore": [
        "Chuột phải bên trong công trình tương ứng để triệu hồi Boss."
      ],
      "icon": "assets/icons/et_summon_echo.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_summon_valkyrie",
      "name": "Đá Triệu Hồi: Nữ Thần Valkyrie",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "material": "NETHER_STAR",
      "lore": [
        "Chuột phải bên trong công trình tương ứng để triệu hồi Boss."
      ],
      "icon": "assets/icons/et_summon_valkyrie.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_summon_sunspirit",
      "name": "Đá Triệu Hồi: Thái Dương Thần",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "material": "FIRE_CHARGE",
      "lore": [
        "Chuột phải bên trong công trình tương ứng để triệu hồi Boss."
      ],
      "icon": "assets/icons/et_summon_sunspirit.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_summon_frostfire",
      "name": "Đá Triệu Hồi: Hỏa Băng Song Đế",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "material": "NETHER_STAR",
      "lore": [
        "Chuột phải bên trong công trình tương ứng để triệu hồi Boss."
      ],
      "icon": "assets/icons/et_summon_frostfire.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_summon_overlord",
      "name": "Ấn Ký Triệu Hồi: Chúa Tể Vô Tận",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "material": "NETHER_STAR",
      "lore": [
        "CẢNH BÁO: Triệu hồi Trùm Cuối 3 Giai Đoạn!",
        "Chuột phải bên trong công trình End (End Castle / End City)."
      ],
      "icon": "assets/icons/et_summon_overlord.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_mana_elixir",
      "name": "Linh Dịch Mana",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "material": "GLASS_BOTTLE",
      "lore": [
        "Chuột phải để hồi phục ngay 60 Mana."
      ],
      "icon": "assets/icons/et_mana_elixir.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": {
        "itemId": "et_mana_elixir",
        "outputAmount": 2,
        "unlockQuestId": "q1_iron",
        "unlockQuestTitle": "Rèn Giũa Tinh Thần",
        "unlockChapterTitle": "Chương I: 《Bước Chân Khởi Đầu》",
        "grid": [
          null,
          {
            "material": "AMETHYST_SHARD",
            "name": "Mảnh Thạch Anh",
            "short": "Thạch Anh",
            "color": "#c084fc",
            "icon": "assets/mc/amethyst_shard.png"
          },
          null,
          {
            "material": "LAPIS_LAZULI",
            "name": "Ngọc Lưu Ly (Lapis)",
            "short": "Lapis",
            "color": "#3b82f6",
            "icon": "assets/mc/lapis_lazuli.png"
          },
          {
            "material": "GLASS_BOTTLE",
            "name": "Chai Thủy Tinh",
            "short": "Chai Kính",
            "color": "#cbd5e1",
            "icon": "assets/mc/glass_bottle.png"
          },
          {
            "material": "LAPIS_LAZULI",
            "name": "Ngọc Lưu Ly (Lapis)",
            "short": "Lapis",
            "color": "#3b82f6",
            "icon": "assets/mc/lapis_lazuli.png"
          },
          null,
          {
            "material": "LAPIS_LAZULI",
            "name": "Ngọc Lưu Ly (Lapis)",
            "short": "Lapis",
            "color": "#3b82f6",
            "icon": "assets/mc/lapis_lazuli.png"
          },
          null
        ],
        "summary": [
          "1× Mảnh Thạch Anh",
          "3× Ngọc Lưu Ly (Lapis)",
          "1× Chai Thủy Tinh"
        ]
      },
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
          "questTitle": "Thu Thập Gỗ Khởi Đầu",
          "amount": 1
        },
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
      "material": "QUARTZ",
      "lore": [
        "Nguyên liệu hiếm rơi ra từ các Boss & nhiệm vụ.",
        "Dùng tại Lò Rèn (/et forge) để cường hóa vũ khí +1 đến +10."
      ],
      "icon": "assets/icons/et_upgrade_stone.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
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
          "amount": 5
        },
        {
          "bossId": "ET_ForgottenGuardian",
          "bossName": "Kẻ Quên Lãng",
          "chancePct": 100,
          "amount": 7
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
          "amount": 12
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
          "amount": 7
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
          "chapterId": "ch2_twilight",
          "chapterTitle": "Chương II: 《Rừng Mộ Quang》",
          "questTitle": "Boss: Xà Vương Mộ Quang",
          "amount": 3
        },
        {
          "chapterId": "ch2_twilight",
          "chapterTitle": "Chương II: 《Rừng Mộ Quang》",
          "questTitle": "Boss: Pháp Sư Bất Tử",
          "amount": 3
        },
        {
          "chapterId": "ch2c_minecells",
          "chapterTitle": "Chương II-C: 《Hầm Ngục Tế Bào》",
          "questTitle": "Rèn Sắc Lưỡi Kiếm",
          "amount": 3
        },
        {
          "chapterId": "ch3_undergarden",
          "chapterTitle": "Chương III: 《Vườn Địa Hạ & Viễn Cổ》",
          "questTitle": "Boss: Tiếng Vọng Viễn Cổ",
          "amount": 4
        },
        {
          "chapterId": "ch4_aether",
          "chapterTitle": "Chương IV: 《Không Vực Thiên Cảnh》",
          "questTitle": "Boss: Nữ Thần Valkyrie",
          "amount": 4
        },
        {
          "chapterId": "ch4_aether",
          "chapterTitle": "Chương IV: 《Không Vực Thiên Cảnh》",
          "questTitle": "Boss: Thái Dương Thần",
          "amount": 5
        },
        {
          "chapterId": "ch5_cataclysm",
          "chapterTitle": "Chương V: 《Hư Vô Chi Địa》",
          "questTitle": "Boss: Hỏa Băng Song Đế",
          "amount": 10
        },
        {
          "chapterId": "ch5_cataclysm",
          "chapterTitle": "Chương V: 《Hư Vô Chi Địa》",
          "questTitle": "Trùm Cuối: Chúa Tể Vô Tận",
          "amount": 12
        },
        {
          "chapterId": "combat_trials",
          "chapterTitle": "Chiến Đấu Phiên: Khảo Nghiệm",
          "questTitle": "Xạ Thủ Xương Khô",
          "amount": 3
        },
        {
          "chapterId": "combat_suppression",
          "chapterTitle": "Trấn Áp Thủ Lĩnh Công Trình",
          "questTitle": "Chiến Công Trấn Áp",
          "amount": 5
        },
        {
          "chapterId": "combat_confluence",
          "chapterTitle": "Hội Lưu Lai Thế: Tam Vương",
          "questTitle": "Boss: Thiết Giáp Cổ Đại",
          "amount": 5
        }
      ],
      "shop": null
    },
    {
      "id": "et_summon_honeyqueen",
      "name": "Đá Triệu Hồi: Ong Chúa Mật Ngọt",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "material": "HONEYCOMB",
      "lore": [
        "Chuột phải bên trong công trình tương ứng để triệu hồi Boss."
      ],
      "icon": "assets/icons/et_summon_honeyqueen.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_summon_cellwarden",
      "name": "Đá Triệu Hồi: Cai Ngục Tế Bào",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "material": "IRON_NUGGET",
      "lore": [
        "Chuột phải bên trong công trình tương ứng để triệu hồi Boss."
      ],
      "icon": "assets/icons/et_summon_cellwarden.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_summon_starlight",
      "name": "Đá Triệu Hồi: Vệ Binh Tinh Tú",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "material": "AMETHYST_SHARD",
      "lore": [
        "Chuột phải bên trong công trình tương ứng để triệu hồi Boss."
      ],
      "icon": "assets/icons/et_summon_starlight.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_summon_frostdragon",
      "name": "Đá Triệu Hồi: Băng Long Viễn Cổ",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "material": "BLUE_ICE",
      "lore": [
        "Chuột phải bên trong công trình tương ứng để triệu hồi Boss."
      ],
      "icon": "assets/icons/et_summon_frostdragon.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_summon_firedragon",
      "name": "Đá Triệu Hồi: Hỏa Long Luyện Ngục",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "material": "BLAZE_POWDER",
      "lore": [
        "Chuột phải bên trong công trình tương ứng để triệu hồi Boss."
      ],
      "icon": "assets/icons/et_summon_firedragon.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_summon_kingslime",
      "name": "Đá Triệu Hồi: Vua Slime Hội Lưu",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "material": "SLIME_BALL",
      "lore": [
        "Chuột phải bên trong công trình tương ứng để triệu hồi Boss."
      ],
      "icon": "assets/icons/et_summon_kingslime.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_summon_wroughtnaut",
      "name": "Đá Triệu Hồi: Thiết Giáp Cổ Đại",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "material": "IRON_INGOT",
      "lore": [
        "Chuột phải bên trong công trình tương ứng để triệu hồi Boss."
      ],
      "icon": "assets/icons/et_summon_wroughtnaut.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_summon_pumpkinlord",
      "name": "Đá Triệu Hồi: Lãnh Chúa Bí Ngô",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "material": "CARVED_PUMPKIN",
      "lore": [
        "Chuột phải bên trong công trình tương ứng để triệu hồi Boss."
      ],
      "icon": "assets/icons/et_summon_pumpkinlord.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_backpack",
      "name": "Ba Lô Vô Tận Lữ Khách",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "material": "CHEST",
      "lore": [
        "Kho chứa di động trong Sổ Tay (/et), lưu an toàn trong SQLite.",
        "▸ Chuột phải: Nâng +9 ô sức chứa Ba Lô (/et bp) lên tối đa 54 ô",
        "▸ Khi đã tối đa 54 ô: Mở trực tiếp Ba Lô",
        "✦ Linh Hồn Gắn Kết: Không bị rơi khi chết"
      ],
      "icon": "assets/icons/et_backpack.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": {
        "itemId": "et_backpack",
        "outputAmount": 1,
        "unlockQuestId": "qcf_slime",
        "unlockQuestTitle": "Boss: Vua Slime Hội Lưu",
        "unlockChapterTitle": "Hội Lưu Lai Thế: Tam Vương",
        "grid": [
          {
            "material": "LEATHER",
            "name": "Da Bò",
            "short": "Da",
            "color": "#b45309",
            "icon": "assets/mc/leather.png"
          },
          {
            "material": "LEATHER",
            "name": "Da Bò",
            "short": "Da",
            "color": "#b45309",
            "icon": "assets/mc/leather.png"
          },
          {
            "material": "LEATHER",
            "name": "Da Bò",
            "short": "Da",
            "color": "#b45309",
            "icon": "assets/mc/leather.png"
          },
          {
            "material": "LEATHER",
            "name": "Da Bò",
            "short": "Da",
            "color": "#b45309",
            "icon": "assets/mc/leather.png"
          },
          {
            "material": "CHEST",
            "name": "Rương Gỗ",
            "short": "Rương",
            "color": "#d97706",
            "icon": "assets/mc/chest.png"
          },
          {
            "material": "LEATHER",
            "name": "Da Bò",
            "short": "Da",
            "color": "#b45309",
            "icon": "assets/mc/leather.png"
          },
          {
            "material": "LEATHER",
            "name": "Da Bò",
            "short": "Da",
            "color": "#b45309",
            "icon": "assets/mc/leather.png"
          },
          {
            "material": "IRON_INGOT",
            "name": "Phôi Sắt",
            "short": "Sắt",
            "color": "#e2e8f0",
            "icon": "assets/mc/iron_ingot.png"
          },
          {
            "material": "LEATHER",
            "name": "Da Bò",
            "short": "Da",
            "color": "#b45309",
            "icon": "assets/mc/leather.png"
          }
        ],
        "summary": [
          "7× Da Bò",
          "1× Rương Gỗ",
          "1× Phôi Sắt"
        ]
      },
      "soulbound": true,
      "droppedBy": [
        {
          "bossId": "ET_KingSlime",
          "bossName": "Vua Slime Hội Lưu",
          "chancePct": 30,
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
      "material": "PAPER",
      "lore": [
        "Kho lưu tọa độ dịch chuyển nhanh trong Sổ Tay (/et ws).",
        "▸ Chuột phải: Mở rộng +2 ô Waystones (mặc định 2, tối đa 12 ô)",
        "▸ Khi đã tối đa 12 ô: Mở giao diện Waystones"
      ],
      "icon": "assets/icons/et_waystone_scroll.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": {
        "itemId": "et_waystone_scroll",
        "outputAmount": 1,
        "unlockQuestId": "qcf_pumpkin",
        "unlockQuestTitle": "Boss: Lãnh Chúa Bí Ngô",
        "unlockChapterTitle": "Hội Lưu Lai Thế: Tam Vương",
        "grid": [
          null,
          {
            "material": "PAPER",
            "name": "Giấy",
            "short": "Giấy",
            "color": "#f8fafc",
            "icon": "assets/mc/paper.png"
          },
          null,
          {
            "material": "PAPER",
            "name": "Giấy",
            "short": "Giấy",
            "color": "#f8fafc",
            "icon": "assets/mc/paper.png"
          },
          {
            "material": "ENDER_PEARL",
            "name": "Ngọc Ender",
            "short": "Ender Pearl",
            "color": "#2dd4bf",
            "icon": "assets/mc/ender_pearl.png"
          },
          {
            "material": "PAPER",
            "name": "Giấy",
            "short": "Giấy",
            "color": "#f8fafc",
            "icon": "assets/mc/paper.png"
          },
          null,
          {
            "material": "LAPIS_LAZULI",
            "name": "Ngọc Lưu Ly (Lapis)",
            "short": "Lapis",
            "color": "#3b82f6",
            "icon": "assets/mc/lapis_lazuli.png"
          },
          null
        ],
        "summary": [
          "3× Giấy",
          "1× Ngọc Ender",
          "1× Ngọc Lưu Ly (Lapis)"
        ]
      },
      "soulbound": false,
      "droppedBy": [
        {
          "bossId": "ET_PumpkinLord",
          "bossName": "Lãnh Chúa Bí Ngô",
          "chancePct": 30,
          "amount": 1
        }
      ],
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
      "recipe": {
        "itemId": "et_orb_rebirth",
        "outputAmount": 1,
        "unlockQuestId": "q1_guardian",
        "unlockQuestTitle": "Boss Chương I: Hộ Vệ Rừng Sâu",
        "unlockChapterTitle": "Chương I: 《Bước Chân Khởi Đầu》",
        "grid": [
          {
            "material": "AMETHYST_SHARD",
            "name": "Mảnh Thạch Anh",
            "short": "Thạch Anh",
            "color": "#c084fc",
            "icon": "assets/mc/amethyst_shard.png"
          },
          {
            "material": "DIAMOND",
            "name": "Kim Cương",
            "short": "Kim Cương",
            "color": "#22d3ee",
            "icon": "assets/mc/diamond.png"
          },
          {
            "material": "AMETHYST_SHARD",
            "name": "Mảnh Thạch Anh",
            "short": "Thạch Anh",
            "color": "#c084fc",
            "icon": "assets/mc/amethyst_shard.png"
          },
          {
            "material": "BLAZE_POWDER",
            "name": "Bột Quỷ Lửa",
            "short": "Bột Lửa",
            "color": "#fb923c",
            "icon": "assets/mc/blaze_powder.png"
          },
          {
            "material": "ENDER_EYE",
            "name": "Mắt Ender",
            "short": "Mắt Ender",
            "color": "#34d399",
            "icon": "assets/mc/ender_eye.png"
          },
          {
            "material": "BLAZE_POWDER",
            "name": "Bột Quỷ Lửa",
            "short": "Bột Lửa",
            "color": "#fb923c",
            "icon": "assets/mc/blaze_powder.png"
          },
          {
            "material": "AMETHYST_SHARD",
            "name": "Mảnh Thạch Anh",
            "short": "Thạch Anh",
            "color": "#c084fc",
            "icon": "assets/mc/amethyst_shard.png"
          },
          {
            "material": "DIAMOND",
            "name": "Kim Cương",
            "short": "Kim Cương",
            "color": "#22d3ee",
            "icon": "assets/mc/diamond.png"
          },
          {
            "material": "AMETHYST_SHARD",
            "name": "Mảnh Thạch Anh",
            "short": "Thạch Anh",
            "color": "#c084fc",
            "icon": "assets/mc/amethyst_shard.png"
          }
        ],
        "summary": [
          "4× Mảnh Thạch Anh",
          "2× Kim Cương",
          "2× Bột Quỷ Lửa",
          "1× Mắt Ender"
        ]
      },
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_herb_vital",
      "name": "Thảo Dược Sinh Mệnh",
      "category": "Ẩm Thực, Cá & Huân Chương",
      "material": "DRIED_KELP",
      "lore": [
        "Nhánh Sinh Tồn: Thảo dược quý thu thập khi phiêu lưu."
      ],
      "icon": "assets/icons/et_herb_vital.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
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
      "material": "RABBIT_STEW",
      "lore": [
        "Nhánh Sinh Tồn: Bữa ăn ấm áp phục hồi thể lực."
      ],
      "icon": "assets/icons/et_stew_traveler.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": {
        "itemId": "et_stew_traveler",
        "outputAmount": 1,
        "unlockQuestId": "ql_eat",
        "unlockQuestTitle": "Thưởng Thức Mỹ Thực",
        "unlockChapterTitle": "Lưu Thủy Chi Âm: Sinh Tồn",
        "grid": [
          null,
          {
            "material": "CARROT",
            "name": "Cà Rốt",
            "short": "Cà Rốt",
            "color": "#fb923c",
            "icon": "assets/mc/carrot.png"
          },
          null,
          {
            "material": "POTATO",
            "name": "Khoai Tây",
            "short": "Khoai Tây",
            "color": "#fde047",
            "icon": "assets/mc/potato.png"
          },
          {
            "material": "COOKED_BEEF",
            "name": "Thịt Bò Nướng",
            "short": "Bò Nướng",
            "color": "#f87171",
            "icon": "assets/mc/cooked_beef.png"
          },
          {
            "material": "POTATO",
            "name": "Khoai Tây",
            "short": "Khoai Tây",
            "color": "#fde047",
            "icon": "assets/mc/potato.png"
          },
          null,
          {
            "material": "BOWL",
            "name": "Bát Gỗ",
            "short": "Bát Gỗ",
            "color": "#a16207",
            "icon": "assets/mc/bowl.png"
          },
          null
        ],
        "summary": [
          "1× Cà Rốt",
          "2× Khoai Tây",
          "1× Thịt Bò Nướng",
          "1× Bát Gỗ"
        ]
      },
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
      "material": "PUMPKIN_PIE",
      "lore": [
        "Nhánh Sinh Tồn: Đặc sản Vương Quốc Mật Ngọt."
      ],
      "icon": "assets/icons/et_honey_cake.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": {
        "itemId": "et_honey_cake",
        "outputAmount": 1,
        "unlockQuestId": "q2b_honey",
        "unlockQuestTitle": "Thu Hoạch Sáp Mật",
        "unlockChapterTitle": "Chương II-B: 《Thế Giới Mật Ngọt》",
        "grid": [
          {
            "material": "SUGAR",
            "name": "Đường",
            "short": "Đường",
            "color": "#f8fafc",
            "icon": "assets/mc/sugar.png"
          },
          {
            "material": "HONEY_BOTTLE",
            "name": "Chai Mật Ong",
            "short": "Mật Ong",
            "color": "#facc15",
            "icon": "assets/mc/honey_bottle.png"
          },
          {
            "material": "SUGAR",
            "name": "Đường",
            "short": "Đường",
            "color": "#f8fafc",
            "icon": "assets/mc/sugar.png"
          },
          {
            "material": "WHEAT",
            "name": "Lúa Mì",
            "short": "Lúa Mì",
            "color": "#eab308",
            "icon": "assets/mc/wheat.png"
          },
          {
            "material": "WHEAT",
            "name": "Lúa Mì",
            "short": "Lúa Mì",
            "color": "#eab308",
            "icon": "assets/mc/wheat.png"
          },
          {
            "material": "WHEAT",
            "name": "Lúa Mì",
            "short": "Lúa Mì",
            "color": "#eab308",
            "icon": "assets/mc/wheat.png"
          },
          null,
          {
            "material": "EGG",
            "name": "Trứng Gà",
            "short": "Trứng",
            "color": "#fef08a",
            "icon": "assets/mc/egg.png"
          },
          null
        ],
        "summary": [
          "2× Đường",
          "1× Chai Mật Ong",
          "3× Lúa Mì",
          "1× Trứng Gà"
        ]
      },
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
      "material": "TROPICAL_FISH",
      "lore": [
        "Nhánh Sinh Tồn: Loài cá hiếm từ Thời Gian Câu Cá."
      ],
      "icon": "assets/icons/et_star_fish.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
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
      "material": "PAPER",
      "lore": [
        "Kỷ vật vinh danh đã đánh bại các Boss Rừng Mộ Quang.",
        "✦ Linh Hồn Gắn Kết: Không bị rơi khi chết"
      ],
      "icon": "assets/icons/et_trophy_twilight.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
      "soulbound": true,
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
      "material": "PAPER",
      "lore": [
        "Kỷ vật vinh danh đã vượt qua Vườn Địa Hạ.",
        "✦ Linh Hồn Gắn Kết: Không bị rơi khi chết"
      ],
      "icon": "assets/icons/et_trophy_abyss.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
      "soulbound": true,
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
      "material": "PAPER",
      "lore": [
        "Kỷ vật vinh danh đã chinh phục Không Vực Thiên Cảnh.",
        "✦ Linh Hồn Gắn Kết: Không bị rơi khi chết"
      ],
      "icon": "assets/icons/et_trophy_aether.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
      "soulbound": true,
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
      "material": "PAPER",
      "lore": [
        "Chứng nhận hoàn thành Chương V — hạ Chúa Tể Vô Tận.",
        "✦ Tụ tập đủ 5 Chứng Nhận Chương I–V tại /et acc hoặc Bàn Chế Tạo để hợp thành Thánh Ấn Biên Niên!",
        "✦ Linh Hồn Gắn Kết: Không bị rơi khi chết"
      ],
      "icon": "assets/icons/et_trophy_endless.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
      "soulbound": true,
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
      "material": "COD",
      "lore": [
        "Loài cá quý chỉ cắn câu vào ban đêm hoặc vùng rừng sâu."
      ],
      "icon": "assets/icons/et_twilight_carp.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_abyss_chest",
      "name": "Rương Kho Báu Vực Sâu",
      "category": "Ẩm Thực, Cá & Huân Chương",
      "material": "CHEST",
      "lore": [
        "Rương cổ vớt lên từ đáy biển sâu hoặc vùng thám hiểm.",
        "▸ Chuột phải để mở kho báu!"
      ],
      "icon": "assets/icons/et_abyss_chest.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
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
      "recipe": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_dish_star_feast",
      "name": "Yến Tiệc Cá Ánh Sao",
      "category": "Ẩm Thực, Cá & Huân Chương",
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
      "recipe": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_dish_dragon_steak",
      "name": "Bít Tết Long Hỏa",
      "category": "Ẩm Thực, Cá & Huân Chương",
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
      "recipe": null,
      "soulbound": false,
      "droppedBy": [],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_guide_book",
      "name": "Cẩm Nang Hướng Dẫn Chơi (10 Trang)",
      "category": "Đá Triệu Hồi & Thánh Vật",
      "material": "WRITTEN_BOOK",
      "lore": [
        "Sách 10 trang hướng dẫn đầy đủ cách chơi từ A–Z trực tiếp trong game.",
        "Tự động trao khi vào thế giới lần đầu.",
        "✦ Linh Hồn Gắn Kết: Không bị rơi khi chết"
      ],
      "icon": "assets/icons/et_guide_book.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": null,
      "recipe": null,
      "soulbound": true,
      "droppedBy": [],
      "questRewards": [],
      "shop": null
    },
    {
      "id": "et_emblem_chronicle",
      "name": "Thánh Ấn Biên Niên Lữ Khách",
      "category": "Phụ Kiện Curios",
      "material": "PAPER",
      "lore": [
        "Phụ kiện ô [Huy Hiệu] — Hợp thành từ 5 Chứng Nhận Chương I–V.",
        "• +4.0 Máu Tối Đa, +1.5 Sát Thương & +15% Kinh Nghiệm",
        "• +30 Mana Tối Đa, +2.0 Mana/giây & +15% Sát Thương Phép",
        "✦ Hào Quang Lữ Khách: Tỏa hạt tinh tú hộ thể",
        "✦ Bất Diệt Biên Niên (90s): Chặn đòn chí tử, hồi +6 HP & +40 Mana, Hấp Thụ II + Kháng Cự I & đẩy lùi địch",
        "✦ Hòa Hợp Ngũ Hành: Miễn bị khắc chế Ngũ Hành khi nhận sát thương từ Boss",
        "✦ Linh Hồn Gắn Kết: Không bị rơi khi chết"
      ],
      "icon": "assets/icons/et_emblem_chronicle.png",
      "is3d": false,
      "attributes": [],
      "weaponSkill": null,
      "accessory": {
        "slot": "EMBLEM",
        "maxHp": 4.0,
        "attackDmg": 1.5,
        "moveSpeedPct": 0,
        "maxMana": 30,
        "manaRegen": 2.0,
        "spellPowerPct": 15,
        "xpBonusPct": 15,
        "dynamicLight": false,
        "vampiric": false
      },
      "recipe": {
        "itemId": "et_emblem_chronicle",
        "outputAmount": 1,
        "unlockQuestId": "q5_overlord",
        "unlockQuestTitle": "Trùm Cuối: Chúa Tể Vô Tận",
        "unlockChapterTitle": "Chương V: 《Hư Vô Chi Địa》",
        "grid": [
          null,
          {
            "material": "TRIPWIRE_HOOK",
            "name": "Ấn Ký Rừng Mộ Quang",
            "short": "Ấn Ký Rừng",
            "color": "#38bdf8",
            "icon": "assets/icons/et_key_twilight.png"
          },
          null,
          {
            "material": "TRIPWIRE_HOOK",
            "name": "Ấn Ký Vườn Địa Hạ",
            "short": "Ấn Ký Vườn",
            "color": "#38bdf8",
            "icon": "assets/icons/et_key_undergarden.png"
          },
          {
            "material": "PAPER",
            "name": "Huân Chương: Vô Tận Lữ Khách",
            "short": "Huân Chươn",
            "color": "#38bdf8",
            "icon": "assets/icons/et_trophy_endless.png"
          },
          {
            "material": "TRIPWIRE_HOOK",
            "name": "Ấn Ký Không Vực Thiên Cảnh",
            "short": "Ấn Ký Khôn",
            "color": "#38bdf8",
            "icon": "assets/icons/et_key_aether.png"
          },
          null,
          {
            "material": "TRIPWIRE_HOOK",
            "name": "Ấn Ký Hư Vô Chi Địa",
            "short": "Ấn Ký Hư V",
            "color": "#38bdf8",
            "icon": "assets/icons/et_key_cataclysm.png"
          },
          null
        ],
        "summary": [
          "1× Chứng Nhận Chương I (et_key_twilight)",
          "1× Chứng Nhận Chương II (et_key_undergarden)",
          "1× Chứng Nhận Chương III (et_key_aether)",
          "1× Chứng Nhận Chương IV (et_key_cataclysm)",
          "1× Chứng Nhận Chương V (et_trophy_endless)"
        ]
      },
      "soulbound": true,
      "droppedBy": [],
      "questRewards": [],
      "shop": null
    }
  ],
  "craftingRecipes": [
    {
      "itemId": "et_orb_rebirth",
      "outputAmount": 1,
      "unlockQuestId": "q1_guardian",
      "unlockQuestTitle": "Boss Chương I: Hộ Vệ Rừng Sâu",
      "unlockChapterTitle": "Chương I: 《Bước Chân Khởi Đầu》",
      "grid": [
        {
          "material": "AMETHYST_SHARD",
          "name": "Mảnh Thạch Anh",
          "short": "Thạch Anh",
          "color": "#c084fc",
          "icon": "assets/mc/amethyst_shard.png"
        },
        {
          "material": "DIAMOND",
          "name": "Kim Cương",
          "short": "Kim Cương",
          "color": "#22d3ee",
          "icon": "assets/mc/diamond.png"
        },
        {
          "material": "AMETHYST_SHARD",
          "name": "Mảnh Thạch Anh",
          "short": "Thạch Anh",
          "color": "#c084fc",
          "icon": "assets/mc/amethyst_shard.png"
        },
        {
          "material": "BLAZE_POWDER",
          "name": "Bột Quỷ Lửa",
          "short": "Bột Lửa",
          "color": "#fb923c",
          "icon": "assets/mc/blaze_powder.png"
        },
        {
          "material": "ENDER_EYE",
          "name": "Mắt Ender",
          "short": "Mắt Ender",
          "color": "#34d399",
          "icon": "assets/mc/ender_eye.png"
        },
        {
          "material": "BLAZE_POWDER",
          "name": "Bột Quỷ Lửa",
          "short": "Bột Lửa",
          "color": "#fb923c",
          "icon": "assets/mc/blaze_powder.png"
        },
        {
          "material": "AMETHYST_SHARD",
          "name": "Mảnh Thạch Anh",
          "short": "Thạch Anh",
          "color": "#c084fc",
          "icon": "assets/mc/amethyst_shard.png"
        },
        {
          "material": "DIAMOND",
          "name": "Kim Cương",
          "short": "Kim Cương",
          "color": "#22d3ee",
          "icon": "assets/mc/diamond.png"
        },
        {
          "material": "AMETHYST_SHARD",
          "name": "Mảnh Thạch Anh",
          "short": "Thạch Anh",
          "color": "#c084fc",
          "icon": "assets/mc/amethyst_shard.png"
        }
      ],
      "summary": [
        "4× Mảnh Thạch Anh",
        "2× Kim Cương",
        "2× Bột Quỷ Lửa",
        "1× Mắt Ender"
      ]
    },
    {
      "itemId": "et_mana_elixir",
      "outputAmount": 2,
      "unlockQuestId": "q1_iron",
      "unlockQuestTitle": "Rèn Giũa Tinh Thần",
      "unlockChapterTitle": "Chương I: 《Bước Chân Khởi Đầu》",
      "grid": [
        null,
        {
          "material": "AMETHYST_SHARD",
          "name": "Mảnh Thạch Anh",
          "short": "Thạch Anh",
          "color": "#c084fc",
          "icon": "assets/mc/amethyst_shard.png"
        },
        null,
        {
          "material": "LAPIS_LAZULI",
          "name": "Ngọc Lưu Ly (Lapis)",
          "short": "Lapis",
          "color": "#3b82f6",
          "icon": "assets/mc/lapis_lazuli.png"
        },
        {
          "material": "GLASS_BOTTLE",
          "name": "Chai Thủy Tinh",
          "short": "Chai Kính",
          "color": "#cbd5e1",
          "icon": "assets/mc/glass_bottle.png"
        },
        {
          "material": "LAPIS_LAZULI",
          "name": "Ngọc Lưu Ly (Lapis)",
          "short": "Lapis",
          "color": "#3b82f6",
          "icon": "assets/mc/lapis_lazuli.png"
        },
        null,
        {
          "material": "LAPIS_LAZULI",
          "name": "Ngọc Lưu Ly (Lapis)",
          "short": "Lapis",
          "color": "#3b82f6",
          "icon": "assets/mc/lapis_lazuli.png"
        },
        null
      ],
      "summary": [
        "1× Mảnh Thạch Anh",
        "3× Ngọc Lưu Ly (Lapis)",
        "1× Chai Thủy Tinh"
      ]
    },
    {
      "itemId": "et_backpack",
      "outputAmount": 1,
      "unlockQuestId": "qcf_slime",
      "unlockQuestTitle": "Boss: Vua Slime Hội Lưu",
      "unlockChapterTitle": "Hội Lưu Lai Thế: Tam Vương",
      "grid": [
        {
          "material": "LEATHER",
          "name": "Da Bò",
          "short": "Da",
          "color": "#b45309",
          "icon": "assets/mc/leather.png"
        },
        {
          "material": "LEATHER",
          "name": "Da Bò",
          "short": "Da",
          "color": "#b45309",
          "icon": "assets/mc/leather.png"
        },
        {
          "material": "LEATHER",
          "name": "Da Bò",
          "short": "Da",
          "color": "#b45309",
          "icon": "assets/mc/leather.png"
        },
        {
          "material": "LEATHER",
          "name": "Da Bò",
          "short": "Da",
          "color": "#b45309",
          "icon": "assets/mc/leather.png"
        },
        {
          "material": "CHEST",
          "name": "Rương Gỗ",
          "short": "Rương",
          "color": "#d97706",
          "icon": "assets/mc/chest.png"
        },
        {
          "material": "LEATHER",
          "name": "Da Bò",
          "short": "Da",
          "color": "#b45309",
          "icon": "assets/mc/leather.png"
        },
        {
          "material": "LEATHER",
          "name": "Da Bò",
          "short": "Da",
          "color": "#b45309",
          "icon": "assets/mc/leather.png"
        },
        {
          "material": "IRON_INGOT",
          "name": "Phôi Sắt",
          "short": "Sắt",
          "color": "#e2e8f0",
          "icon": "assets/mc/iron_ingot.png"
        },
        {
          "material": "LEATHER",
          "name": "Da Bò",
          "short": "Da",
          "color": "#b45309",
          "icon": "assets/mc/leather.png"
        }
      ],
      "summary": [
        "7× Da Bò",
        "1× Rương Gỗ",
        "1× Phôi Sắt"
      ]
    },
    {
      "itemId": "et_waystone_scroll",
      "outputAmount": 1,
      "unlockQuestId": "qcf_pumpkin",
      "unlockQuestTitle": "Boss: Lãnh Chúa Bí Ngô",
      "unlockChapterTitle": "Hội Lưu Lai Thế: Tam Vương",
      "grid": [
        null,
        {
          "material": "PAPER",
          "name": "Giấy",
          "short": "Giấy",
          "color": "#f8fafc",
          "icon": "assets/mc/paper.png"
        },
        null,
        {
          "material": "PAPER",
          "name": "Giấy",
          "short": "Giấy",
          "color": "#f8fafc",
          "icon": "assets/mc/paper.png"
        },
        {
          "material": "ENDER_PEARL",
          "name": "Ngọc Ender",
          "short": "Ender Pearl",
          "color": "#2dd4bf",
          "icon": "assets/mc/ender_pearl.png"
        },
        {
          "material": "PAPER",
          "name": "Giấy",
          "short": "Giấy",
          "color": "#f8fafc",
          "icon": "assets/mc/paper.png"
        },
        null,
        {
          "material": "LAPIS_LAZULI",
          "name": "Ngọc Lưu Ly (Lapis)",
          "short": "Lapis",
          "color": "#3b82f6",
          "icon": "assets/mc/lapis_lazuli.png"
        },
        null
      ],
      "summary": [
        "3× Giấy",
        "1× Ngọc Ender",
        "1× Ngọc Lưu Ly (Lapis)"
      ]
    },
    {
      "itemId": "et_stew_traveler",
      "outputAmount": 1,
      "unlockQuestId": "ql_eat",
      "unlockQuestTitle": "Thưởng Thức Mỹ Thực",
      "unlockChapterTitle": "Lưu Thủy Chi Âm: Sinh Tồn",
      "grid": [
        null,
        {
          "material": "CARROT",
          "name": "Cà Rốt",
          "short": "Cà Rốt",
          "color": "#fb923c",
          "icon": "assets/mc/carrot.png"
        },
        null,
        {
          "material": "POTATO",
          "name": "Khoai Tây",
          "short": "Khoai Tây",
          "color": "#fde047",
          "icon": "assets/mc/potato.png"
        },
        {
          "material": "COOKED_BEEF",
          "name": "Thịt Bò Nướng",
          "short": "Bò Nướng",
          "color": "#f87171",
          "icon": "assets/mc/cooked_beef.png"
        },
        {
          "material": "POTATO",
          "name": "Khoai Tây",
          "short": "Khoai Tây",
          "color": "#fde047",
          "icon": "assets/mc/potato.png"
        },
        null,
        {
          "material": "BOWL",
          "name": "Bát Gỗ",
          "short": "Bát Gỗ",
          "color": "#a16207",
          "icon": "assets/mc/bowl.png"
        },
        null
      ],
      "summary": [
        "1× Cà Rốt",
        "2× Khoai Tây",
        "1× Thịt Bò Nướng",
        "1× Bát Gỗ"
      ]
    },
    {
      "itemId": "et_honey_cake",
      "outputAmount": 1,
      "unlockQuestId": "q2b_honey",
      "unlockQuestTitle": "Thu Hoạch Sáp Mật",
      "unlockChapterTitle": "Chương II-B: 《Thế Giới Mật Ngọt》",
      "grid": [
        {
          "material": "SUGAR",
          "name": "Đường",
          "short": "Đường",
          "color": "#f8fafc",
          "icon": "assets/mc/sugar.png"
        },
        {
          "material": "HONEY_BOTTLE",
          "name": "Chai Mật Ong",
          "short": "Mật Ong",
          "color": "#facc15",
          "icon": "assets/mc/honey_bottle.png"
        },
        {
          "material": "SUGAR",
          "name": "Đường",
          "short": "Đường",
          "color": "#f8fafc",
          "icon": "assets/mc/sugar.png"
        },
        {
          "material": "WHEAT",
          "name": "Lúa Mì",
          "short": "Lúa Mì",
          "color": "#eab308",
          "icon": "assets/mc/wheat.png"
        },
        {
          "material": "WHEAT",
          "name": "Lúa Mì",
          "short": "Lúa Mì",
          "color": "#eab308",
          "icon": "assets/mc/wheat.png"
        },
        {
          "material": "WHEAT",
          "name": "Lúa Mì",
          "short": "Lúa Mì",
          "color": "#eab308",
          "icon": "assets/mc/wheat.png"
        },
        null,
        {
          "material": "EGG",
          "name": "Trứng Gà",
          "short": "Trứng",
          "color": "#fef08a",
          "icon": "assets/mc/egg.png"
        },
        null
      ],
      "summary": [
        "2× Đường",
        "1× Chai Mật Ong",
        "3× Lúa Mì",
        "1× Trứng Gà"
      ]
    },
    {
      "itemId": "et_belt_lantern",
      "outputAmount": 1,
      "unlockQuestId": "qc_undead",
      "unlockQuestTitle": "Thanh Trừng Bóng Tối",
      "unlockChapterTitle": "Chiến Đấu Phiên: Khảo Nghiệm",
      "grid": [
        {
          "material": "LEATHER",
          "name": "Da Bò",
          "short": "Da",
          "color": "#b45309",
          "icon": "assets/mc/leather.png"
        },
        {
          "material": "IRON_INGOT",
          "name": "Phôi Sắt",
          "short": "Sắt",
          "color": "#e2e8f0",
          "icon": "assets/mc/iron_ingot.png"
        },
        {
          "material": "LEATHER",
          "name": "Da Bò",
          "short": "Da",
          "color": "#b45309",
          "icon": "assets/mc/leather.png"
        },
        {
          "material": "IRON_INGOT",
          "name": "Phôi Sắt",
          "short": "Sắt",
          "color": "#e2e8f0",
          "icon": "assets/mc/iron_ingot.png"
        },
        {
          "material": "LANTERN",
          "name": "Đèn Lồng",
          "short": "Đèn Lồng",
          "color": "#f59e0b",
          "icon": "assets/mc/lantern.png"
        },
        {
          "material": "IRON_INGOT",
          "name": "Phôi Sắt",
          "short": "Sắt",
          "color": "#e2e8f0",
          "icon": "assets/mc/iron_ingot.png"
        },
        {
          "material": "LEATHER",
          "name": "Da Bò",
          "short": "Da",
          "color": "#b45309",
          "icon": "assets/mc/leather.png"
        },
        {
          "material": "IRON_INGOT",
          "name": "Phôi Sắt",
          "short": "Sắt",
          "color": "#e2e8f0",
          "icon": "assets/mc/iron_ingot.png"
        },
        {
          "material": "LEATHER",
          "name": "Da Bò",
          "short": "Da",
          "color": "#b45309",
          "icon": "assets/mc/leather.png"
        }
      ],
      "summary": [
        "4× Da Bò",
        "4× Phôi Sắt",
        "1× Đèn Lồng"
      ]
    },
    {
      "itemId": "et_ring_mana",
      "outputAmount": 1,
      "unlockQuestId": "ql_cook_soup",
      "unlockQuestTitle": "Đầu Bếp Thảo Dược",
      "unlockChapterTitle": "Mỹ Thực & Thần Nông",
      "grid": [
        {
          "material": "GOLD_INGOT",
          "name": "Phôi Vàng",
          "short": "Vàng",
          "color": "#facc15",
          "icon": "assets/mc/gold_ingot.png"
        },
        {
          "material": "AMETHYST_SHARD",
          "name": "Mảnh Thạch Anh",
          "short": "Thạch Anh",
          "color": "#c084fc",
          "icon": "assets/mc/amethyst_shard.png"
        },
        {
          "material": "GOLD_INGOT",
          "name": "Phôi Vàng",
          "short": "Vàng",
          "color": "#facc15",
          "icon": "assets/mc/gold_ingot.png"
        },
        {
          "material": "GOLD_INGOT",
          "name": "Phôi Vàng",
          "short": "Vàng",
          "color": "#facc15",
          "icon": "assets/mc/gold_ingot.png"
        },
        null,
        {
          "material": "GOLD_INGOT",
          "name": "Phôi Vàng",
          "short": "Vàng",
          "color": "#facc15",
          "icon": "assets/mc/gold_ingot.png"
        },
        {
          "material": "GOLD_INGOT",
          "name": "Phôi Vàng",
          "short": "Vàng",
          "color": "#facc15",
          "icon": "assets/mc/gold_ingot.png"
        },
        {
          "material": "LAPIS_BLOCK",
          "name": "Khối Lưu Ly",
          "short": "Khối Lapis",
          "color": "#2563eb",
          "icon": "assets/mc/lapis_block.png"
        },
        {
          "material": "GOLD_INGOT",
          "name": "Phôi Vàng",
          "short": "Vàng",
          "color": "#facc15",
          "icon": "assets/mc/gold_ingot.png"
        }
      ],
      "summary": [
        "6× Phôi Vàng",
        "1× Mảnh Thạch Anh",
        "1× Khối Lưu Ly"
      ]
    },
    {
      "itemId": "et_ring_power",
      "outputAmount": 1,
      "unlockQuestId": "qci_fire",
      "unlockQuestTitle": "Săn Hỏa Long Luyện Ngục",
      "unlockChapterTitle": "Khúc Ca Băng Hỏa",
      "grid": [
        {
          "material": "GOLD_INGOT",
          "name": "Phôi Vàng",
          "short": "Vàng",
          "color": "#facc15",
          "icon": "assets/mc/gold_ingot.png"
        },
        {
          "material": "BLAZE_POWDER",
          "name": "Bột Quỷ Lửa",
          "short": "Bột Lửa",
          "color": "#fb923c",
          "icon": "assets/mc/blaze_powder.png"
        },
        {
          "material": "GOLD_INGOT",
          "name": "Phôi Vàng",
          "short": "Vàng",
          "color": "#facc15",
          "icon": "assets/mc/gold_ingot.png"
        },
        {
          "material": "GOLD_INGOT",
          "name": "Phôi Vàng",
          "short": "Vàng",
          "color": "#facc15",
          "icon": "assets/mc/gold_ingot.png"
        },
        null,
        {
          "material": "GOLD_INGOT",
          "name": "Phôi Vàng",
          "short": "Vàng",
          "color": "#facc15",
          "icon": "assets/mc/gold_ingot.png"
        },
        {
          "material": "GOLD_INGOT",
          "name": "Phôi Vàng",
          "short": "Vàng",
          "color": "#facc15",
          "icon": "assets/mc/gold_ingot.png"
        },
        {
          "material": "DIAMOND",
          "name": "Kim Cương",
          "short": "Kim Cương",
          "color": "#22d3ee",
          "icon": "assets/mc/diamond.png"
        },
        {
          "material": "GOLD_INGOT",
          "name": "Phôi Vàng",
          "short": "Vàng",
          "color": "#facc15",
          "icon": "assets/mc/gold_ingot.png"
        }
      ],
      "summary": [
        "6× Phôi Vàng",
        "1× Bột Quỷ Lửa",
        "1× Kim Cương"
      ]
    },
    {
      "itemId": "et_ring_vampiric",
      "outputAmount": 1,
      "unlockQuestId": "q2c_warden",
      "unlockQuestTitle": "Boss: Cai Ngục Tế Bào",
      "unlockChapterTitle": "Chương II-C: 《Hầm Ngục Tế Bào》",
      "grid": [
        {
          "material": "GOLD_INGOT",
          "name": "Phôi Vàng",
          "short": "Vàng",
          "color": "#facc15",
          "icon": "assets/mc/gold_ingot.png"
        },
        {
          "material": "REDSTONE_BLOCK",
          "name": "Khối Redstone",
          "short": "Khối Đá Đỏ",
          "color": "#ef4444",
          "icon": "assets/mc/redstone_block.png"
        },
        {
          "material": "GOLD_INGOT",
          "name": "Phôi Vàng",
          "short": "Vàng",
          "color": "#facc15",
          "icon": "assets/mc/gold_ingot.png"
        },
        {
          "material": "GOLD_INGOT",
          "name": "Phôi Vàng",
          "short": "Vàng",
          "color": "#facc15",
          "icon": "assets/mc/gold_ingot.png"
        },
        null,
        {
          "material": "GOLD_INGOT",
          "name": "Phôi Vàng",
          "short": "Vàng",
          "color": "#facc15",
          "icon": "assets/mc/gold_ingot.png"
        },
        {
          "material": "GOLD_INGOT",
          "name": "Phôi Vàng",
          "short": "Vàng",
          "color": "#facc15",
          "icon": "assets/mc/gold_ingot.png"
        },
        {
          "material": "NETHERITE_SCRAP",
          "name": "Mảnh Netherite",
          "short": "Mảnh Neth.",
          "color": "#a8a29e",
          "icon": "assets/mc/netherite_scrap.png"
        },
        {
          "material": "GOLD_INGOT",
          "name": "Phôi Vàng",
          "short": "Vàng",
          "color": "#facc15",
          "icon": "assets/mc/gold_ingot.png"
        }
      ],
      "summary": [
        "6× Phôi Vàng",
        "1× Khối Redstone",
        "1× Mảnh Netherite"
      ]
    },
    {
      "itemId": "et_amulet_vitality",
      "outputAmount": 1,
      "unlockQuestId": "q2b_queen",
      "unlockQuestTitle": "Boss: Ong Chúa Mật Ngọt",
      "unlockChapterTitle": "Chương II-B: 《Thế Giới Mật Ngọt》",
      "grid": [
        null,
        {
          "material": "STRING",
          "name": "Sợi Chỉ",
          "short": "Chỉ",
          "color": "#e2e8f0",
          "icon": "assets/mc/string.png"
        },
        null,
        {
          "material": "STRING",
          "name": "Sợi Chỉ",
          "short": "Chỉ",
          "color": "#e2e8f0",
          "icon": "assets/mc/string.png"
        },
        null,
        {
          "material": "STRING",
          "name": "Sợi Chỉ",
          "short": "Chỉ",
          "color": "#e2e8f0",
          "icon": "assets/mc/string.png"
        },
        {
          "material": "GOLD_INGOT",
          "name": "Phôi Vàng",
          "short": "Vàng",
          "color": "#facc15",
          "icon": "assets/mc/gold_ingot.png"
        },
        {
          "material": "GOLDEN_APPLE",
          "name": "Táo Vàng",
          "short": "Táo Vàng",
          "color": "#fde047",
          "icon": "assets/mc/golden_apple.png"
        },
        {
          "material": "GOLD_INGOT",
          "name": "Phôi Vàng",
          "short": "Vàng",
          "color": "#facc15",
          "icon": "assets/mc/gold_ingot.png"
        }
      ],
      "summary": [
        "3× Sợi Chỉ",
        "2× Phôi Vàng",
        "1× Táo Vàng"
      ]
    },
    {
      "itemId": "et_amulet_wind",
      "outputAmount": 1,
      "unlockQuestId": "ql_upgrade_pet",
      "unlockQuestTitle": "Gắn Kết Đồng Hành",
      "unlockChapterTitle": "Bạn Đồng Hành Thân Thiết",
      "grid": [
        null,
        {
          "material": "STRING",
          "name": "Sợi Chỉ",
          "short": "Chỉ",
          "color": "#e2e8f0",
          "icon": "assets/mc/string.png"
        },
        null,
        {
          "material": "STRING",
          "name": "Sợi Chỉ",
          "short": "Chỉ",
          "color": "#e2e8f0",
          "icon": "assets/mc/string.png"
        },
        null,
        {
          "material": "STRING",
          "name": "Sợi Chỉ",
          "short": "Chỉ",
          "color": "#e2e8f0",
          "icon": "assets/mc/string.png"
        },
        {
          "material": "FEATHER",
          "name": "Lông Vũ",
          "short": "Lông Vũ",
          "color": "#f1f5f9",
          "icon": "assets/mc/feather.png"
        },
        {
          "material": "PHANTOM_MEMBRANE",
          "name": "Màng Phantom",
          "short": "Màng Ma",
          "color": "#cbd5e1",
          "icon": "assets/mc/phantom_membrane.png"
        },
        {
          "material": "FEATHER",
          "name": "Lông Vũ",
          "short": "Lông Vũ",
          "color": "#f1f5f9",
          "icon": "assets/mc/feather.png"
        }
      ],
      "summary": [
        "3× Sợi Chỉ",
        "2× Lông Vũ",
        "1× Màng Phantom"
      ]
    },
    {
      "itemId": "et_emblem_scholar",
      "outputAmount": 1,
      "unlockQuestId": "q4b_explore",
      "unlockQuestTitle": "Khám Phá Quần Xã",
      "unlockChapterTitle": "Chương IV-B: 《Phồn Tinh Điểm Đăng》",
      "grid": [
        {
          "material": "GOLD_INGOT",
          "name": "Phôi Vàng",
          "short": "Vàng",
          "color": "#facc15",
          "icon": "assets/mc/gold_ingot.png"
        },
        {
          "material": "EMERALD",
          "name": "Ngọc Lục Bảo",
          "short": "Lục Bảo",
          "color": "#10b981",
          "icon": "assets/mc/emerald.png"
        },
        {
          "material": "GOLD_INGOT",
          "name": "Phôi Vàng",
          "short": "Vàng",
          "color": "#facc15",
          "icon": "assets/mc/gold_ingot.png"
        },
        {
          "material": "BOOK",
          "name": "Sách Thường",
          "short": "Sách",
          "color": "#b45309",
          "icon": "assets/mc/book.png"
        },
        {
          "material": "DIAMOND",
          "name": "Kim Cương",
          "short": "Kim Cương",
          "color": "#22d3ee",
          "icon": "assets/mc/diamond.png"
        },
        {
          "material": "BOOK",
          "name": "Sách Thường",
          "short": "Sách",
          "color": "#b45309",
          "icon": "assets/mc/book.png"
        },
        {
          "material": "GOLD_INGOT",
          "name": "Phôi Vàng",
          "short": "Vàng",
          "color": "#facc15",
          "icon": "assets/mc/gold_ingot.png"
        },
        {
          "material": "EMERALD",
          "name": "Ngọc Lục Bảo",
          "short": "Lục Bảo",
          "color": "#10b981",
          "icon": "assets/mc/emerald.png"
        },
        {
          "material": "GOLD_INGOT",
          "name": "Phôi Vàng",
          "short": "Vàng",
          "color": "#facc15",
          "icon": "assets/mc/gold_ingot.png"
        }
      ],
      "summary": [
        "4× Phôi Vàng",
        "2× Ngọc Lục Bảo",
        "2× Sách Thường",
        "1× Kim Cương"
      ]
    },
    {
      "itemId": "et_spellbook_fire",
      "outputAmount": 1,
      "unlockQuestId": "q2_lich",
      "unlockQuestTitle": "Boss: Pháp Sư Bất Tử",
      "unlockChapterTitle": "Chương II: 《Rừng Mộ Quang》",
      "grid": [
        {
          "material": "BLAZE_POWDER",
          "name": "Bột Quỷ Lửa",
          "short": "Bột Lửa",
          "color": "#fb923c",
          "icon": "assets/mc/blaze_powder.png"
        },
        {
          "material": "FIRE_CHARGE",
          "name": "Cầu Lửa",
          "short": "Cầu Lửa",
          "color": "#f97316",
          "icon": "assets/mc/fire_charge.png"
        },
        {
          "material": "BLAZE_POWDER",
          "name": "Bột Quỷ Lửa",
          "short": "Bột Lửa",
          "color": "#fb923c",
          "icon": "assets/mc/blaze_powder.png"
        },
        {
          "material": "BLAZE_POWDER",
          "name": "Bột Quỷ Lửa",
          "short": "Bột Lửa",
          "color": "#fb923c",
          "icon": "assets/mc/blaze_powder.png"
        },
        {
          "material": "BOOK",
          "name": "Sách Thường",
          "short": "Sách",
          "color": "#b45309",
          "icon": "assets/mc/book.png"
        },
        {
          "material": "BLAZE_POWDER",
          "name": "Bột Quỷ Lửa",
          "short": "Bột Lửa",
          "color": "#fb923c",
          "icon": "assets/mc/blaze_powder.png"
        },
        {
          "material": "DIAMOND",
          "name": "Kim Cương",
          "short": "Kim Cương",
          "color": "#22d3ee",
          "icon": "assets/mc/diamond.png"
        },
        {
          "material": "MAGMA_CREAM",
          "name": "Kem Magma",
          "short": "Kem Magma",
          "color": "#fb7185",
          "icon": "assets/mc/magma_cream.png"
        },
        {
          "material": "DIAMOND",
          "name": "Kim Cương",
          "short": "Kim Cương",
          "color": "#22d3ee",
          "icon": "assets/mc/diamond.png"
        }
      ],
      "summary": [
        "4× Bột Quỷ Lửa",
        "1× Cầu Lửa",
        "1× Sách Thường",
        "2× Kim Cương",
        "1× Kem Magma"
      ]
    },
    {
      "itemId": "et_spellbook_frost",
      "outputAmount": 1,
      "unlockQuestId": "qci_frost",
      "unlockQuestTitle": "Săn Băng Long Viễn Cổ",
      "unlockChapterTitle": "Khúc Ca Băng Hỏa",
      "grid": [
        {
          "material": "PACKED_ICE",
          "name": "Băng Nén",
          "short": "Băng Nén",
          "color": "#7dd3fc",
          "icon": "assets/mc/packed_ice.png"
        },
        {
          "material": "BLUE_ICE",
          "name": "Băng Xanh",
          "short": "Băng Xanh",
          "color": "#38bdf8",
          "icon": "assets/mc/blue_ice.png"
        },
        {
          "material": "PACKED_ICE",
          "name": "Băng Nén",
          "short": "Băng Nén",
          "color": "#7dd3fc",
          "icon": "assets/mc/packed_ice.png"
        },
        {
          "material": "PRISMARINE_CRYSTALS",
          "name": "Tinh Thể Hải Lân",
          "short": "Hải Lân",
          "color": "#5eead4",
          "icon": "assets/mc/prismarine_crystals.png"
        },
        {
          "material": "BOOK",
          "name": "Sách Thường",
          "short": "Sách",
          "color": "#b45309",
          "icon": "assets/mc/book.png"
        },
        {
          "material": "PRISMARINE_CRYSTALS",
          "name": "Tinh Thể Hải Lân",
          "short": "Hải Lân",
          "color": "#5eead4",
          "icon": "assets/mc/prismarine_crystals.png"
        },
        {
          "material": "DIAMOND",
          "name": "Kim Cương",
          "short": "Kim Cương",
          "color": "#22d3ee",
          "icon": "assets/mc/diamond.png"
        },
        {
          "material": "PACKED_ICE",
          "name": "Băng Nén",
          "short": "Băng Nén",
          "color": "#7dd3fc",
          "icon": "assets/mc/packed_ice.png"
        },
        {
          "material": "DIAMOND",
          "name": "Kim Cương",
          "short": "Kim Cương",
          "color": "#22d3ee",
          "icon": "assets/mc/diamond.png"
        }
      ],
      "summary": [
        "3× Băng Nén",
        "1× Băng Xanh",
        "2× Tinh Thể Hải Lân",
        "1× Sách Thường",
        "2× Kim Cương"
      ]
    },
    {
      "itemId": "et_spellbook_lightning",
      "outputAmount": 1,
      "unlockQuestId": "q4_valkyrie",
      "unlockQuestTitle": "Boss: Nữ Thần Valkyrie",
      "unlockChapterTitle": "Chương IV: 《Không Vực Thiên Cảnh》",
      "grid": [
        {
          "material": "COPPER_INGOT",
          "name": "Phôi Đồng",
          "short": "Đồng",
          "color": "#ea580c",
          "icon": "assets/mc/copper_ingot.png"
        },
        {
          "material": "LIGHTNING_ROD",
          "name": "Cột Thu Lôi",
          "short": "Thu Lôi",
          "color": "#f97316",
          "icon": "assets/mc/lightning_rod.png"
        },
        {
          "material": "COPPER_INGOT",
          "name": "Phôi Đồng",
          "short": "Đồng",
          "color": "#ea580c",
          "icon": "assets/mc/copper_ingot.png"
        },
        {
          "material": "AMETHYST_SHARD",
          "name": "Mảnh Thạch Anh",
          "short": "Thạch Anh",
          "color": "#c084fc",
          "icon": "assets/mc/amethyst_shard.png"
        },
        {
          "material": "BOOK",
          "name": "Sách Thường",
          "short": "Sách",
          "color": "#b45309",
          "icon": "assets/mc/book.png"
        },
        {
          "material": "AMETHYST_SHARD",
          "name": "Mảnh Thạch Anh",
          "short": "Thạch Anh",
          "color": "#c084fc",
          "icon": "assets/mc/amethyst_shard.png"
        },
        {
          "material": "DIAMOND",
          "name": "Kim Cương",
          "short": "Kim Cương",
          "color": "#22d3ee",
          "icon": "assets/mc/diamond.png"
        },
        {
          "material": "COPPER_INGOT",
          "name": "Phôi Đồng",
          "short": "Đồng",
          "color": "#ea580c",
          "icon": "assets/mc/copper_ingot.png"
        },
        {
          "material": "DIAMOND",
          "name": "Kim Cương",
          "short": "Kim Cương",
          "color": "#22d3ee",
          "icon": "assets/mc/diamond.png"
        }
      ],
      "summary": [
        "3× Phôi Đồng",
        "1× Cột Thu Lôi",
        "2× Mảnh Thạch Anh",
        "1× Sách Thường",
        "2× Kim Cương"
      ]
    },
    {
      "itemId": "et_spellbook_void",
      "outputAmount": 1,
      "unlockQuestId": "q3_echo",
      "unlockQuestTitle": "Boss: Tiếng Vọng Viễn Cổ",
      "unlockChapterTitle": "Chương III: 《Vườn Địa Hạ & Viễn Cổ》",
      "grid": [
        {
          "material": "OBSIDIAN",
          "name": "Hắc Diện Thạch",
          "short": "Obsidian",
          "color": "#6b21a8",
          "icon": "assets/mc/obsidian.png"
        },
        {
          "material": "CRYING_OBSIDIAN",
          "name": "Hắc Diện Thạch Khóc",
          "short": "Cry. Obs.",
          "color": "#a855f7",
          "icon": "assets/mc/crying_obsidian.png"
        },
        {
          "material": "OBSIDIAN",
          "name": "Hắc Diện Thạch",
          "short": "Obsidian",
          "color": "#6b21a8",
          "icon": "assets/mc/obsidian.png"
        },
        {
          "material": "ENDER_EYE",
          "name": "Mắt Ender",
          "short": "Mắt Ender",
          "color": "#34d399",
          "icon": "assets/mc/ender_eye.png"
        },
        {
          "material": "BOOK",
          "name": "Sách Thường",
          "short": "Sách",
          "color": "#b45309",
          "icon": "assets/mc/book.png"
        },
        {
          "material": "ENDER_EYE",
          "name": "Mắt Ender",
          "short": "Mắt Ender",
          "color": "#34d399",
          "icon": "assets/mc/ender_eye.png"
        },
        {
          "material": "DIAMOND",
          "name": "Kim Cương",
          "short": "Kim Cương",
          "color": "#22d3ee",
          "icon": "assets/mc/diamond.png"
        },
        {
          "material": "ECHO_SHARD",
          "name": "Mảnh Tiếng Vọng",
          "short": "Echo Shard",
          "color": "#0891b2",
          "icon": "assets/mc/echo_shard.png"
        },
        {
          "material": "DIAMOND",
          "name": "Kim Cương",
          "short": "Kim Cương",
          "color": "#22d3ee",
          "icon": "assets/mc/diamond.png"
        }
      ],
      "summary": [
        "2× Hắc Diện Thạch",
        "1× Hắc Diện Thạch Khóc",
        "2× Mắt Ender",
        "1× Sách Thường",
        "2× Kim Cương",
        "1× Mảnh Tiếng Vọng"
      ]
    },
    {
      "itemId": "et_spellbook_holy",
      "outputAmount": 1,
      "unlockQuestId": "q4b_starlight",
      "unlockQuestTitle": "Boss: Vệ Binh Tinh Tú",
      "unlockChapterTitle": "Chương IV-B: 《Phồn Tinh Điểm Đăng》",
      "grid": [
        {
          "material": "GOLD_INGOT",
          "name": "Phôi Vàng",
          "short": "Vàng",
          "color": "#facc15",
          "icon": "assets/mc/gold_ingot.png"
        },
        {
          "material": "GOLDEN_APPLE",
          "name": "Táo Vàng",
          "short": "Táo Vàng",
          "color": "#fde047",
          "icon": "assets/mc/golden_apple.png"
        },
        {
          "material": "GOLD_INGOT",
          "name": "Phôi Vàng",
          "short": "Vàng",
          "color": "#facc15",
          "icon": "assets/mc/gold_ingot.png"
        },
        {
          "material": "GLOWSTONE_DUST",
          "name": "Bụi Đá Phát Sáng",
          "short": "Đá Sáng",
          "color": "#fde047",
          "icon": "assets/mc/glowstone_dust.png"
        },
        {
          "material": "BOOK",
          "name": "Sách Thường",
          "short": "Sách",
          "color": "#b45309",
          "icon": "assets/mc/book.png"
        },
        {
          "material": "GLOWSTONE_DUST",
          "name": "Bụi Đá Phát Sáng",
          "short": "Đá Sáng",
          "color": "#fde047",
          "icon": "assets/mc/glowstone_dust.png"
        },
        {
          "material": "DIAMOND",
          "name": "Kim Cương",
          "short": "Kim Cương",
          "color": "#22d3ee",
          "icon": "assets/mc/diamond.png"
        },
        {
          "material": "GOLD_INGOT",
          "name": "Phôi Vàng",
          "short": "Vàng",
          "color": "#facc15",
          "icon": "assets/mc/gold_ingot.png"
        },
        {
          "material": "DIAMOND",
          "name": "Kim Cương",
          "short": "Kim Cương",
          "color": "#22d3ee",
          "icon": "assets/mc/diamond.png"
        }
      ],
      "summary": [
        "3× Phôi Vàng",
        "1× Táo Vàng",
        "2× Bụi Đá Phát Sáng",
        "1× Sách Thường",
        "2× Kim Cương"
      ]
    },
    {
      "itemId": "et_emblem_chronicle",
      "outputAmount": 1,
      "unlockQuestId": "q5_overlord",
      "unlockQuestTitle": "Trùm Cuối: Chúa Tể Vô Tận",
      "unlockChapterTitle": "Chương V: 《Hư Vô Chi Địa》",
      "grid": [
        null,
        {
          "material": "TRIPWIRE_HOOK",
          "name": "Ấn Ký Rừng Mộ Quang",
          "short": "Ấn Ký Rừng",
          "color": "#38bdf8",
          "icon": "assets/icons/et_key_twilight.png"
        },
        null,
        {
          "material": "TRIPWIRE_HOOK",
          "name": "Ấn Ký Vườn Địa Hạ",
          "short": "Ấn Ký Vườn",
          "color": "#38bdf8",
          "icon": "assets/icons/et_key_undergarden.png"
        },
        {
          "material": "PAPER",
          "name": "Huân Chương: Vô Tận Lữ Khách",
          "short": "Huân Chươn",
          "color": "#38bdf8",
          "icon": "assets/icons/et_trophy_endless.png"
        },
        {
          "material": "TRIPWIRE_HOOK",
          "name": "Ấn Ký Không Vực Thiên Cảnh",
          "short": "Ấn Ký Khôn",
          "color": "#38bdf8",
          "icon": "assets/icons/et_key_aether.png"
        },
        null,
        {
          "material": "TRIPWIRE_HOOK",
          "name": "Ấn Ký Hư Vô Chi Địa",
          "short": "Ấn Ký Hư V",
          "color": "#38bdf8",
          "icon": "assets/icons/et_key_cataclysm.png"
        },
        null
      ],
      "summary": [
        "1× Chứng Nhận Chương I (et_key_twilight)",
        "1× Chứng Nhận Chương II (et_key_undergarden)",
        "1× Chứng Nhận Chương III (et_key_aether)",
        "1× Chứng Nhận Chương IV (et_key_cataclysm)",
        "1× Chứng Nhận Chương V (et_trophy_endless)"
      ]
    }
  ],
  "spellbooks": [
    {
      "itemId": "et_spellbook_fire",
      "spells": [
        {
          "id": "fire_barrage",
          "name": "Hỏa Cầu Liên Hoàn",
          "mana": 20,
          "cooldown": 3,
          "desc": "Bắn 3 quả cầu lửa tỏa hình quạt, mỗi cầu 3.0 ST phép."
        },
        {
          "id": "fire_ring",
          "name": "Vòng Lửa Hủy Diệt",
          "mana": 35,
          "cooldown": 5,
          "desc": "Vòng lửa bán kính 4 block gây 10.0 ST phép + thiêu đốt 3s."
        },
        {
          "id": "fire_meteor",
          "name": "Thiên Thạch Rực Cháy",
          "mana": 60,
          "cooldown": 15,
          "desc": "Thiên thạch rơi xuống điểm nhìn, gây 18.0 ST phép AOE 6 block + thiêu đốt."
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
          "desc": "Phóng tia băng tầm 11 block gây 8.0 ST phép + Chậm I (3s)."
        },
        {
          "id": "frost_nova_book",
          "name": "Bão Tuyết Cực Hàn",
          "mana": 40,
          "cooldown": 6,
          "desc": "Nổ băng bán kính 5 block gây 12.0 ST phép + Chậm II (5s)."
        },
        {
          "id": "frost_aegis",
          "name": "Giáp Băng Hộ Thân",
          "mana": 30,
          "cooldown": 9,
          "desc": "Tạo +6 máu Hấp Thụ trong 8 giây."
        }
      ]
    },
    {
      "itemId": "et_spellbook_lightning",
      "spells": [
        {
          "id": "thunder_bolt",
          "name": "Tia Sét Nhanh",
          "mana": 15,
          "cooldown": 3,
          "desc": "Giáng sét tại điểm nhìn gây 7.0 ST phép."
        },
        {
          "id": "thunder_step",
          "name": "Lôi Bộ Xung Kích",
          "mana": 35,
          "cooldown": 4,
          "desc": "Lướt nhanh về trước gây 10.0 ST phép trên đường đi."
        },
        {
          "id": "thunder_storm",
          "name": "Thiên Lôi Cuồng Bạo",
          "mana": 60,
          "cooldown": 8,
          "desc": "Giáng thiên lôi nảy tối đa 3 mục tiêu, mỗi mục tiêu 20.0 ST phép."
        }
      ]
    },
    {
      "itemId": "et_spellbook_void",
      "spells": [
        {
          "id": "void_blink",
          "name": "Dịch Chuyển Bóng Tối",
          "mana": 20,
          "cooldown": 4,
          "desc": "Dịch chuyển tức thời tới trước tối đa 8 block."
        },
        {
          "id": "void_hole",
          "name": "Hố Đen Hư Vô",
          "mana": 45,
          "cooldown": 7,
          "desc": "Hút quái trong 3 giây, gây tổng 8.0 ST phép + Héo I."
        },
        {
          "id": "void_slash",
          "name": "Sóng Âm Viễn Cổ",
          "mana": 50,
          "cooldown": 5,
          "desc": "Bắn sóng âm 14 block gây 14.0 ST phép (có giảm giáp, không xuyên giáp)."
        }
      ]
    },
    {
      "itemId": "et_spellbook_holy",
      "spells": [
        {
          "id": "holy_heal",
          "name": "Thánh Quang Chữa Lành",
          "mana": 35,
          "cooldown": 4,
          "desc": "Hồi ngay 6.0 HP cho bản thân."
        },
        {
          "id": "holy_circle",
          "name": "Vòng Tròn Ban Phước",
          "mana": 50,
          "cooldown": 7,
          "desc": "Ban Hồi Máu II trong 8 giây cho đồng minh & 8.0 ST lên địch."
        },
        {
          "id": "holy_judgement",
          "name": "Ánh Sáng Phán Quyết",
          "mana": 60,
          "cooldown": 8,
          "desc": "Giáng thánh quang gây 16.0 ST phép (×1.5 với quái Undead)."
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
      "subtitle": "Khám phá thế giới, rèn luyện bản thân và hạ Hộ Vệ Rừng Sâu",
      "lore": [
        "Bạn tỉnh dậy giữa đại lục Vô Tận Giới rộng lớn.",
        "Hãy dựng trại, rèn luyện thực lực và vượt qua Hộ Vệ Rừng Sâu để nhận Chứng Nhận Chương I."
      ],
      "unlockedByDefault": true,
      "prerequisiteChapter": "",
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
          "prerequisites": [],
          "rewards": {
            "vault": 150.0,
            "coins": 2,
            "xp": 50,
            "title": "",
            "items": [
              {
                "itemId": "et_stew_traveler",
                "name": "Món Hầm Lữ Khách",
                "amount": 2
              },
              {
                "itemId": "et_mana_elixir",
                "name": "Linh Dịch Mana",
                "amount": 1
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
                "itemId": "et_mana_elixir",
                "name": "Linh Dịch Mana",
                "amount": 2
              },
              {
                "itemId": "et_belt_lantern",
                "name": "Đai Đèn Thắt Lưng",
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
                "amount": 2
              }
            ]
          }
        },
        {
          "id": "q1_guardian",
          "title": "Boss Chương I: Hộ Vệ Rừng Sâu",
          "description": [
            "Tìm công trình Pillager Outpost / Illager Hideout và hạ Hộ Vệ Rừng Sâu!"
          ],
          "type": "KILL_MYTHIC_BOSS",
          "target": "ET_ForestGuardian",
          "amount": 1,
          "prerequisites": [
            "q1_iron",
            "q1_level"
          ],
          "rewards": {
            "vault": 500.0,
            "coins": 5,
            "xp": 250,
            "title": "[Lữ Khách Khởi Nguyên]",
            "items": [
              {
                "itemId": "et_key_twilight",
                "name": "Ấn Ký Rừng Mộ Quang",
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
        "Xà Vương, Pháp Sư Bất Tử và Nữ Hoàng Băng Tuyết đang canh giữ Chứng Nhận Chương II."
      ],
      "unlockedByDefault": false,
      "prerequisiteChapter": "ch1_origin",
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
            "Tìm Ocean Monument và hạ gục Xà Vương Mộ Quang (ET_TwilightNaga)."
          ],
          "type": "KILL_MYTHIC_BOSS",
          "target": "ET_TwilightNaga",
          "amount": 1,
          "prerequisites": [
            "q2_visit"
          ],
          "rewards": {
            "vault": 750.0,
            "coins": 6,
            "xp": 350,
            "title": "",
            "items": [
              {
                "itemId": "et_upgrade_stone",
                "name": "Đá Tinh Luyện Dị Giới",
                "amount": 3
              }
            ]
          }
        },
        {
          "id": "q2_lich",
          "title": "Boss: Pháp Sư Bất Tử",
          "description": [
            "Tìm Illager Manor và hạ gục Pháp Sư Bất Tử (ET_TwilightLich)."
          ],
          "type": "KILL_MYTHIC_BOSS",
          "target": "ET_TwilightLich",
          "amount": 1,
          "prerequisites": [
            "q2_naga"
          ],
          "rewards": {
            "vault": 950.0,
            "coins": 8,
            "xp": 450,
            "title": "",
            "items": [
              {
                "itemId": "et_upgrade_stone",
                "name": "Đá Tinh Luyện Dị Giới",
                "amount": 3
              },
              {
                "itemId": "et_spellbook_fire",
                "name": "Sách Phép: Hỏa Ngục",
                "amount": 1
              }
            ]
          }
        },
        {
          "id": "q2_snowqueen",
          "title": "Boss: Nữ Hoàng Băng Tuyết",
          "description": [
            "Chinh phục Lone Citadel và hạ Nữ Hoàng Băng Tuyết."
          ],
          "type": "KILL_MYTHIC_BOSS",
          "target": "ET_SnowQueen",
          "amount": 1,
          "prerequisites": [
            "q2_lich"
          ],
          "rewards": {
            "vault": 1200.0,
            "coins": 10,
            "xp": 600,
            "title": "[Kẻ Chinh Phục Mộ Quang]",
            "items": [
              {
                "itemId": "et_key_undergarden",
                "name": "Ấn Ký Vườn Địa Hạ",
                "amount": 1
              },
              {
                "itemId": "et_trophy_twilight",
                "name": "Huân Chương: Chinh Phục Mộ Quang",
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
          "prerequisites": [],
          "rewards": {
            "vault": 350.0,
            "coins": 4,
            "xp": 150,
            "title": "",
            "items": [
              {
                "itemId": "et_honey_cake",
                "name": "Bánh Mật Ngọt",
                "amount": 3
              }
            ]
          }
        },
        {
          "id": "q2b_queen",
          "title": "Boss: Ong Chúa Mật Ngọt",
          "description": [
            "Tìm Giant Bee Hive hoặc Desert Pyramid và đánh bại Ong Chúa Mật Ngọt."
          ],
          "type": "KILL_MYTHIC_BOSS",
          "target": "ET_HoneyQueen",
          "amount": 1,
          "prerequisites": [
            "q2b_honey"
          ],
          "rewards": {
            "vault": 900.0,
            "coins": 7,
            "xp": 400,
            "title": "[Vệ Sĩ Mật Ngọt]",
            "items": [
              {
                "itemId": "et_amulet_vitality",
                "name": "Dây Chuyền Sinh Lực",
                "amount": 1
              },
              {
                "itemId": "et_crown_honey",
                "name": "Vương Miện Ong Chúa",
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
          "prerequisites": [],
          "rewards": {
            "vault": 500.0,
            "coins": 5,
            "xp": 220,
            "title": "",
            "items": [
              {
                "itemId": "et_upgrade_stone",
                "name": "Đá Tinh Luyện Dị Giới",
                "amount": 3
              }
            ]
          }
        },
        {
          "id": "q2c_warden",
          "title": "Boss: Cai Ngục Tế Bào",
          "description": [
            "Đột kích Woodland Mansion và đánh bại Cai Ngục Tế Bào (ET_CellWarden)."
          ],
          "type": "KILL_MYTHIC_BOSS",
          "target": "ET_CellWarden",
          "amount": 1,
          "prerequisites": [
            "q2c_forge"
          ],
          "rewards": {
            "vault": 1200.0,
            "coins": 9,
            "xp": 550,
            "title": "[Kẻ Phá Ngục]",
            "items": [
              {
                "itemId": "et_ring_vampiric",
                "name": "Nhẫn Huyết Nguyệt",
                "amount": 1
              },
              {
                "itemId": "et_spellbook_void",
                "name": "Sách Phép: Hư Không",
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
        "Kẻ Quên Lãng và Tiếng Vọng Viễn Cổ đang canh giữ Chứng Nhận Chương III."
      ],
      "unlockedByDefault": false,
      "prerequisiteChapter": "ch2_twilight",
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
            "Tìm Catacomb hoặc Undead Crypt và hạ gục Kẻ Quên Lãng (ET_ForgottenGuardian)."
          ],
          "type": "KILL_MYTHIC_BOSS",
          "target": "ET_ForgottenGuardian",
          "amount": 1,
          "prerequisites": [
            "q3_visit"
          ],
          "rewards": {
            "vault": 1400.0,
            "coins": 10,
            "xp": 700,
            "title": "",
            "items": [
              {
                "itemId": "et_mana_elixir",
                "name": "Linh Dịch Mana",
                "amount": 3
              }
            ]
          }
        },
        {
          "id": "q3_echo",
          "title": "Boss: Tiếng Vọng Viễn Cổ",
          "description": [
            "Tìm Ancient City (hoặc quay lại Catacomb) và đánh bại Tiếng Vọng Viễn Cổ (ET_AncientEcho)."
          ],
          "type": "KILL_MYTHIC_BOSS",
          "target": "ET_AncientEcho",
          "amount": 1,
          "prerequisites": [
            "q3_forgotten"
          ],
          "rewards": {
            "vault": 1800.0,
            "coins": 12,
            "xp": 900,
            "title": "[Thủ Hộ Viễn Cổ]",
            "items": [
              {
                "itemId": "et_key_aether",
                "name": "Ấn Ký Không Vực Thiên Cảnh",
                "amount": 1
              },
              {
                "itemId": "et_trophy_abyss",
                "name": "Huân Chương: Tiếng Vọng Địa Hạ",
                "amount": 1
              },
              {
                "itemId": "et_upgrade_stone",
                "name": "Đá Tinh Luyện Dị Giới",
                "amount": 4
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
        "Vượt qua Nữ Thần Valkyrie và Thái Dương Thần để nhận Chứng Nhận Chương IV."
      ],
      "unlockedByDefault": false,
      "prerequisiteChapter": "ch3_undergarden",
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
            "Tìm End Tower và hạ gục Nữ Thần Chiến Tranh Valkyrie (ET_ValkyrieQueen)."
          ],
          "type": "KILL_MYTHIC_BOSS",
          "target": "ET_ValkyrieQueen",
          "amount": 1,
          "prerequisites": [
            "q4_visit"
          ],
          "rewards": {
            "vault": 2200.0,
            "coins": 15,
            "xp": 1100,
            "title": "",
            "items": [
              {
                "itemId": "et_upgrade_stone",
                "name": "Đá Tinh Luyện Dị Giới",
                "amount": 4
              },
              {
                "itemId": "et_spellbook_lightning",
                "name": "Sách Phép: Thiên Lôi",
                "amount": 1
              }
            ]
          }
        },
        {
          "id": "q4_sunspirit",
          "title": "Boss: Thái Dương Thần",
          "description": [
            "Tìm Ancient Temple hoặc Chapel of Light và đánh bại Thái Dương Thần (ET_SunSpirit)."
          ],
          "type": "KILL_MYTHIC_BOSS",
          "target": "ET_SunSpirit",
          "amount": 1,
          "prerequisites": [
            "q4_valkyrie"
          ],
          "rewards": {
            "vault": 2600.0,
            "coins": 18,
            "xp": 1400,
            "title": "[Chiến Binh Thiên Giới]",
            "items": [
              {
                "itemId": "et_key_cataclysm",
                "name": "Ấn Ký Hư Vô Chi Địa",
                "amount": 1
              },
              {
                "itemId": "et_trophy_aether",
                "name": "Huân Chương: Đỉnh Cao Thiên Cảnh",
                "amount": 1
              },
              {
                "itemId": "et_upgrade_stone",
                "name": "Đá Tinh Luyện Dị Giới",
                "amount": 5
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
        "Giữa bầu trời sao bất tận, Lâu Đài End lưu giữ nguồn ma lực cổ xưa.",
        "Đánh bại Vệ Binh Tinh Tú để nhận Thánh Vật Ánh Sao và Sách Phép Thánh Quang."
      ],
      "unlockedByDefault": false,
      "prerequisiteChapter": "ch4_aether",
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
                "amount": 1
              }
            ]
          }
        },
        {
          "id": "q4b_starlight",
          "title": "Boss: Vệ Binh Tinh Tú",
          "description": [
            "Đột kích End Castle và hạ gục Vệ Binh Tinh Tú (ET_StarlightGolem)."
          ],
          "type": "KILL_MYTHIC_BOSS",
          "target": "ET_StarlightGolem",
          "amount": 1,
          "prerequisites": [
            "q4b_explore"
          ],
          "rewards": {
            "vault": 3000.0,
            "coins": 18,
            "xp": 1500,
            "title": "[Người Thắp Sao]",
            "items": [
              {
                "itemId": "et_spellbook_holy",
                "name": "Sách Phép: Thánh Quang",
                "amount": 1
              },
              {
                "itemId": "et_crown_starlight",
                "name": "Vương Miện Tinh Tú",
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
        "Hạ gục Chúa Tể Vô Tận để nhận Chứng Nhận Chương V và hợp thành Thánh Ấn Biên Niên!"
      ],
      "unlockedByDefault": false,
      "prerequisiteChapter": "ch4_aether",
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
          "prerequisites": [],
          "rewards": {
            "vault": 1200.0,
            "coins": 10,
            "xp": 500,
            "title": "",
            "items": [
              {
                "itemId": "et_mana_elixir",
                "name": "Linh Dịch Mana",
                "amount": 3
              }
            ]
          }
        },
        {
          "id": "q5_frostfire",
          "title": "Boss: Hỏa Băng Song Đế",
          "description": [
            "Tìm Nether Fortress hoặc Nether Reactor và hạ gục Hỏa Băng Song Đế (ET_FrostfireLord)."
          ],
          "type": "KILL_MYTHIC_BOSS",
          "target": "ET_FrostfireLord",
          "amount": 1,
          "prerequisites": [
            "q5_visit"
          ],
          "rewards": {
            "vault": 3500.0,
            "coins": 20,
            "xp": 1800,
            "title": "",
            "items": [
              {
                "itemId": "et_upgrade_stone",
                "name": "Đá Tinh Luyện Dị Giới",
                "amount": 10
              }
            ]
          }
        },
        {
          "id": "q5_overlord",
          "title": "Trùm Cuối: Chúa Tể Vô Tận",
          "description": [
            "Đánh bại Chúa Tể Vô Tận (ET_EndlessOverlord) tại End Castle / End City!"
          ],
          "type": "KILL_MYTHIC_BOSS",
          "target": "ET_EndlessOverlord",
          "amount": 1,
          "prerequisites": [
            "q5_frostfire"
          ],
          "rewards": {
            "vault": 6000.0,
            "coins": 50,
            "xp": 3500,
            "title": "[Vô Tận Lữ Khách]",
            "items": [
              {
                "itemId": "et_crown_overlord",
                "name": "Vương Miện Chúa Tể Vô Tận",
                "amount": 1
              },
              {
                "itemId": "et_trophy_endless",
                "name": "Huân Chương: Vô Tận Lữ Khách",
                "amount": 1
              },
              {
                "itemId": "et_upgrade_stone",
                "name": "Đá Tinh Luyện Dị Giới",
                "amount": 12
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
      "unlockedByDefault": false,
      "prerequisiteChapter": "ch1_origin",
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
          "prerequisites": [],
          "rewards": {
            "vault": 300.0,
            "coins": 4,
            "xp": 150,
            "title": "",
            "items": [
              {
                "itemId": "et_mana_elixir",
                "name": "Linh Dịch Mana",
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
          "prerequisites": [],
          "rewards": {
            "vault": 350.0,
            "coins": 4,
            "xp": 160,
            "title": "",
            "items": [
              {
                "itemId": "et_upgrade_stone",
                "name": "Đá Tinh Luyện Dị Giới",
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
          "prerequisites": [],
          "rewards": {
            "vault": 600.0,
            "coins": 8,
            "xp": 300,
            "title": "[Thợ Săn Vô Tận]",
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
        "Hai loài cự long đối lập giữa băng hàn và lửa ngục đang trỗi dậy tại các công trình."
      ],
      "unlockedByDefault": false,
      "prerequisiteChapter": "ch3_undergarden",
      "quests": [
        {
          "id": "qci_frost",
          "title": "Săn Băng Long Viễn Cổ",
          "description": [
            "Tìm Frosted Dungeon hoặc Stray Fort và hạ Băng Long Viễn Cổ (ET_FrostDragon)."
          ],
          "type": "KILL_MYTHIC_BOSS",
          "target": "ET_FrostDragon",
          "amount": 1,
          "prerequisites": [],
          "rewards": {
            "vault": 1500.0,
            "coins": 12,
            "xp": 1000,
            "title": "",
            "items": [
              {
                "itemId": "et_spellbook_frost",
                "name": "Sách Phép: Băng Hàn",
                "amount": 1
              }
            ]
          }
        },
        {
          "id": "qci_fire",
          "title": "Săn Hỏa Long Luyện Ngục",
          "description": [
            "Tìm Forbidden Castle và hạ Hỏa Long Luyện Ngục (ET_FireDragon)."
          ],
          "type": "KILL_MYTHIC_BOSS",
          "target": "ET_FireDragon",
          "amount": 1,
          "prerequisites": [],
          "rewards": {
            "vault": 1600.0,
            "coins": 14,
            "xp": 1100,
            "title": "[Kỵ Sĩ Diệt Long]",
            "items": [
              {
                "itemId": "et_ring_power",
                "name": "Nhẫn Sức Mạnh",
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
      "title": "Trấn Áp Thủ Lĩnh Công Trình",
      "subtitle": "Chinh phạt các Thủ Lĩnh canh giữ công trình lớn",
      "lore": [
        "Hãy đột kích các pháo đài và hầm ngục để trấn áp các Thủ Lĩnh hùng mạnh!"
      ],
      "unlockedByDefault": false,
      "prerequisiteChapter": "ch2_twilight",
      "quests": [
        {
          "id": "qcs_worldboss",
          "title": "Chiến Công Trấn Áp",
          "description": [
            "Hạ gục thành công 3 Boss Thủ Lĩnh bất kỳ tại công trình."
          ],
          "type": "KILL_MYTHIC_BOSS",
          "target": "ANY",
          "amount": 3,
          "prerequisites": [],
          "rewards": {
            "vault": 1200.0,
            "coins": 15,
            "xp": 900,
            "title": "[Thủ Hộ Lục Địa]",
            "items": [
              {
                "itemId": "et_upgrade_stone",
                "name": "Đá Tinh Luyện Dị Giới",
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
        "Ba thủ lĩnh cổ xưa đang ẩn nấp trong Mage Complex, Sacred Relic Temple & Sanctum."
      ],
      "unlockedByDefault": false,
      "prerequisiteChapter": "ch2_twilight",
      "quests": [
        {
          "id": "qcf_slime",
          "title": "Boss: Vua Slime Hội Lưu",
          "description": [
            "Hạ gục Vua Slime Hội Lưu (ET_KingSlime) tại Mage Complex."
          ],
          "type": "KILL_MYTHIC_BOSS",
          "target": "ET_KingSlime",
          "amount": 1,
          "prerequisites": [],
          "rewards": {
            "vault": 800.0,
            "coins": 8,
            "xp": 600,
            "title": "",
            "items": [
              {
                "itemId": "et_backpack",
                "name": "Ba Lô Lữ Khách",
                "amount": 1
              },
              {
                "itemId": "et_crown_slime",
                "name": "Vương Miện Vua Slime",
                "amount": 1
              }
            ]
          }
        },
        {
          "id": "qcf_wroughtnaut",
          "title": "Boss: Thiết Giáp Cổ Đại",
          "description": [
            "Hạ gục Thiết Giáp Cổ Đại (ET_Wroughtnaut) tại Sacred Relic Temple."
          ],
          "type": "KILL_MYTHIC_BOSS",
          "target": "ET_Wroughtnaut",
          "amount": 1,
          "prerequisites": [],
          "rewards": {
            "vault": 1200.0,
            "coins": 12,
            "xp": 1000,
            "title": "",
            "items": [
              {
                "itemId": "et_upgrade_stone",
                "name": "Đá Tinh Luyện Dị Giới",
                "amount": 5
              }
            ]
          }
        },
        {
          "id": "qcf_pumpkin",
          "title": "Boss: Lãnh Chúa Bí Ngô",
          "description": [
            "Hạ gục Lãnh Chúa Bí Ngô (ET_PumpkinLord) tại Incendium Sanctum."
          ],
          "type": "KILL_MYTHIC_BOSS",
          "target": "ET_PumpkinLord",
          "amount": 1,
          "prerequisites": [],
          "rewards": {
            "vault": 1200.0,
            "coins": 12,
            "xp": 950,
            "title": "[Kẻ Phá Hội Lưu]",
            "items": [
              {
                "itemId": "et_waystone_scroll",
                "name": "Cuộn Giấy Dịch Chuyển",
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
          "prerequisites": [],
          "rewards": {
            "vault": 200.0,
            "coins": 3,
            "xp": 90,
            "title": "",
            "items": [
              {
                "itemId": "et_honey_cake",
                "name": "Bánh Mật Ngọt",
                "amount": 2
              },
              {
                "itemId": "et_herb_vital",
                "name": "Thảo Dược Sinh Mệnh",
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
          "prerequisites": [],
          "rewards": {
            "vault": 250.0,
            "coins": 3,
            "xp": 100,
            "title": "[Lữ Khách Thảnh Thơi]",
            "items": [
              {
                "itemId": "et_stew_traveler",
                "name": "Món Hầm Lữ Khách",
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
      "unlockedByDefault": false,
      "prerequisiteChapter": "ch1_origin",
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
          "prerequisites": [],
          "rewards": {
            "vault": 300.0,
            "coins": 4,
            "xp": 120,
            "title": "",
            "items": [
              {
                "itemId": "et_star_fish",
                "name": "Cá Ánh Sao",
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
          "prerequisites": [
            "ql_fish"
          ],
          "rewards": {
            "vault": 700.0,
            "coins": 8,
            "xp": 350,
            "title": "[Ngư Phủ Huyền Thoại]",
            "items": [
              {
                "itemId": "et_abyss_chest",
                "name": "Rương Kho Báu Vực Sâu",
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
      "unlockedByDefault": false,
      "prerequisiteChapter": "ch1_origin",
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
          "prerequisites": [],
          "rewards": {
            "vault": 450.0,
            "coins": 5,
            "xp": 200,
            "title": "",
            "items": [
              {
                "itemId": "et_ring_mana",
                "name": "Nhẫn Ma Lực",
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
          "prerequisites": [
            "ql_cook_soup"
          ],
          "rewards": {
            "vault": 700.0,
            "coins": 7,
            "xp": 300,
            "title": "[Thần Nông Mỹ Thực]",
            "items": [
              {
                "itemId": "et_hat_chef",
                "name": "Mũ Đầu Bếp Hoàng Gia",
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
      "unlockedByDefault": false,
      "prerequisiteChapter": "ch1_origin",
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
          "prerequisites": [],
          "rewards": {
            "vault": 500.0,
            "coins": 6,
            "xp": 250,
            "title": "[Tri Kỷ Lữ Khách]",
            "items": [
              {
                "itemId": "et_amulet_wind",
                "name": "Dây Chuyền Phong Thần",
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
      "category": "Tiện Ích & Sinh Tồn",
      "icon": "assets/icons/et_handbook.png",
      "amount": 1,
      "buyable": true,
      "buyVault": 50.0,
      "buyCoins": 0,
      "sellVault": 15.0
    },
    {
      "key": "boss_map",
      "itemId": "et_boss_map",
      "name": "Bản Đồ Du Hành Thủ Lĩnh",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": "assets/icons/et_boss_map.png",
      "amount": 1,
      "buyable": true,
      "buyVault": 150.0,
      "buyCoins": 0,
      "sellVault": 45.0
    },
    {
      "key": "mana_elixir",
      "itemId": "et_mana_elixir",
      "name": "Linh Dịch Mana",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": "assets/icons/et_mana_elixir.png",
      "amount": 2,
      "buyable": true,
      "buyVault": 250.0,
      "buyCoins": 1,
      "sellVault": 45.0
    },
    {
      "key": "backpack",
      "itemId": "et_backpack",
      "name": "Ba Lô Lữ Khách",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": "assets/icons/et_backpack.png",
      "amount": 1,
      "buyable": true,
      "buyVault": 2000.0,
      "buyCoins": 5,
      "sellVault": 550.0
    },
    {
      "key": "waystone_scroll",
      "itemId": "et_waystone_scroll",
      "name": "Cuộn Giấy Dịch Chuyển",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": "assets/icons/et_waystone_scroll.png",
      "amount": 1,
      "buyable": true,
      "buyVault": 1200.0,
      "buyCoins": 3,
      "sellVault": 320.0
    },
    {
      "key": "orb_rebirth",
      "itemId": "et_orb_rebirth",
      "name": "Ngọc Luân Hồi Tộc & Hệ",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": "assets/icons/et_orb_rebirth.png",
      "amount": 1,
      "buyable": true,
      "buyVault": 3500.0,
      "buyCoins": 10,
      "sellVault": 900.0
    },
    {
      "key": "abyss_chest",
      "itemId": "et_abyss_chest",
      "name": "Rương Kho Báu Vực Sâu",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": "assets/icons/et_abyss_chest.png",
      "amount": 1,
      "buyable": true,
      "buyVault": 4500.0,
      "buyCoins": 10,
      "sellVault": 1200.0
    },
    {
      "key": "exp_bottle",
      "itemId": "EXPERIENCE_BOTTLE",
      "name": "Chai Kinh Nghiệm",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": null,
      "amount": 4,
      "buyable": true,
      "buyVault": 120.0,
      "buyCoins": 0,
      "sellVault": 12.0
    },
    {
      "key": "util_torch",
      "itemId": "TORCH",
      "name": "Đuốc",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": null,
      "amount": 16,
      "buyable": true,
      "buyVault": 48.0,
      "buyCoins": 0,
      "sellVault": 1.5
    },
    {
      "key": "util_lantern",
      "itemId": "LANTERN",
      "name": "Đèn Lồng",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": null,
      "amount": 4,
      "buyable": true,
      "buyVault": 80.0,
      "buyCoins": 0,
      "sellVault": 9.0
    },
    {
      "key": "util_book",
      "itemId": "BOOK",
      "name": "Sách Thường",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": null,
      "amount": 4,
      "buyable": true,
      "buyVault": 64.0,
      "buyCoins": 0,
      "sellVault": 7.0
    },
    {
      "key": "util_bookshelf",
      "itemId": "BOOKSHELF",
      "name": "Giá Sách",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": null,
      "amount": 2,
      "buyable": true,
      "buyVault": 120.0,
      "buyCoins": 0,
      "sellVault": 25.0
    },
    {
      "key": "util_paper",
      "itemId": "PAPER",
      "name": "Giấy",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": null,
      "amount": 16,
      "buyable": true,
      "buyVault": 48.0,
      "buyCoins": 0,
      "sellVault": 1.5
    },
    {
      "key": "util_name_tag",
      "itemId": "NAME_TAG",
      "name": "Thẻ Tên",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": null,
      "amount": 1,
      "buyable": true,
      "buyVault": 180.0,
      "buyCoins": 0,
      "sellVault": 55.0
    },
    {
      "key": "util_saddle",
      "itemId": "SADDLE",
      "name": "Yên Ngựa",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": null,
      "amount": 1,
      "buyable": true,
      "buyVault": 220.0,
      "buyCoins": 0,
      "sellVault": 65.0
    },
    {
      "key": "util_lead",
      "itemId": "LEAD",
      "name": "Dây Dắt",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": null,
      "amount": 2,
      "buyable": true,
      "buyVault": 80.0,
      "buyCoins": 0,
      "sellVault": 15.0
    },
    {
      "key": "util_spyglass",
      "itemId": "SPYGLASS",
      "name": "Ống Nhòm",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": null,
      "amount": 1,
      "buyable": true,
      "buyVault": 160.0,
      "buyCoins": 0,
      "sellVault": 45.0
    },
    {
      "key": "util_bucket",
      "itemId": "BUCKET",
      "name": "Xô Sắt",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": null,
      "amount": 1,
      "buyable": true,
      "buyVault": 90.0,
      "buyCoins": 0,
      "sellVault": 28.0
    },
    {
      "key": "util_water_bucket",
      "itemId": "WATER_BUCKET",
      "name": "Xô Nước",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": null,
      "amount": 1,
      "buyable": true,
      "buyVault": 100.0,
      "buyCoins": 0,
      "sellVault": 30.0
    },
    {
      "key": "util_lava_bucket",
      "itemId": "LAVA_BUCKET",
      "name": "Xô Dung Nham",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": null,
      "amount": 1,
      "buyable": true,
      "buyVault": 140.0,
      "buyCoins": 0,
      "sellVault": 40.0
    },
    {
      "key": "util_flint_steel",
      "itemId": "FLINT_AND_STEEL",
      "name": "Bật Lửa",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": null,
      "amount": 1,
      "buyable": true,
      "buyVault": 80.0,
      "buyCoins": 0,
      "sellVault": 25.0
    },
    {
      "key": "util_shears",
      "itemId": "SHEARS",
      "name": "Kéo Cắt Lông",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": null,
      "amount": 1,
      "buyable": true,
      "buyVault": 70.0,
      "buyCoins": 0,
      "sellVault": 20.0
    },
    {
      "key": "util_compass",
      "itemId": "COMPASS",
      "name": "La Bàn",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": null,
      "amount": 1,
      "buyable": true,
      "buyVault": 140.0,
      "buyCoins": 0,
      "sellVault": 40.0
    },
    {
      "key": "util_clock",
      "itemId": "CLOCK",
      "name": "Đồng Hồ",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": null,
      "amount": 1,
      "buyable": true,
      "buyVault": 220.0,
      "buyCoins": 0,
      "sellVault": 65.0
    },
    {
      "key": "util_firework",
      "itemId": "FIREWORK_ROCKET",
      "name": "Pháo Hoa Bay",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": null,
      "amount": 16,
      "buyable": true,
      "buyVault": 160.0,
      "buyCoins": 0,
      "sellVault": 4.0
    },
    {
      "key": "util_chest",
      "itemId": "CHEST",
      "name": "Rương Gỗ",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": null,
      "amount": 4,
      "buyable": true,
      "buyVault": 64.0,
      "buyCoins": 0,
      "sellVault": 6.0
    },
    {
      "key": "util_ender_chest",
      "itemId": "ENDER_CHEST",
      "name": "Rương Ender",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": null,
      "amount": 1,
      "buyable": true,
      "buyVault": 450.0,
      "buyCoins": 0,
      "sellVault": 130.0
    },
    {
      "key": "util_shulker_box",
      "itemId": "SHULKER_BOX",
      "name": "Hộp Shulker",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": null,
      "amount": 1,
      "buyable": true,
      "buyVault": 1850.0,
      "buyCoins": 0,
      "sellVault": 520.0
    },
    {
      "key": "util_anvil",
      "itemId": "ANVIL",
      "name": "Đe Rèn",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": null,
      "amount": 1,
      "buyable": true,
      "buyVault": 850.0,
      "buyCoins": 0,
      "sellVault": 250.0
    },
    {
      "key": "util_enchanting_table",
      "itemId": "ENCHANTING_TABLE",
      "name": "Bàn Phù Phép",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": null,
      "amount": 1,
      "buyable": true,
      "buyVault": 1400.0,
      "buyCoins": 0,
      "sellVault": 400.0
    },
    {
      "key": "util_brewing_stand",
      "itemId": "BREWING_STAND",
      "name": "Giàn Pha Thuốc",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": null,
      "amount": 1,
      "buyable": true,
      "buyVault": 280.0,
      "buyCoins": 0,
      "sellVault": 80.0
    },
    {
      "key": "util_beacon",
      "itemId": "BEACON",
      "name": "Đèn Hiệu Beacon",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": null,
      "amount": 1,
      "buyable": true,
      "buyVault": 5500.0,
      "buyCoins": 0,
      "sellVault": 1600.0
    },
    {
      "key": "util_hopper",
      "itemId": "HOPPER",
      "name": "Phễu Chuyển Đồ",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": null,
      "amount": 2,
      "buyable": true,
      "buyVault": 320.0,
      "buyCoins": 0,
      "sellVault": 65.0
    },
    {
      "key": "util_piston",
      "itemId": "PISTON",
      "name": "Piston",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": null,
      "amount": 4,
      "buyable": true,
      "buyVault": 160.0,
      "buyCoins": 0,
      "sellVault": 16.0
    },
    {
      "key": "util_sticky_piston",
      "itemId": "STICKY_PISTON",
      "name": "Piston Dính",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": null,
      "amount": 4,
      "buyable": true,
      "buyVault": 240.0,
      "buyCoins": 0,
      "sellVault": 24.0
    },
    {
      "key": "util_observer",
      "itemId": "OBSERVER",
      "name": "Máy Quan Sát",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": null,
      "amount": 2,
      "buyable": true,
      "buyVault": 180.0,
      "buyCoins": 0,
      "sellVault": 35.0
    },
    {
      "key": "util_repeater",
      "itemId": "REPEATER",
      "name": "Bộ Lặp Đá Đỏ",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": null,
      "amount": 4,
      "buyable": true,
      "buyVault": 120.0,
      "buyCoins": 0,
      "sellVault": 12.0
    },
    {
      "key": "util_comparator",
      "itemId": "COMPARATOR",
      "name": "Bộ So Sánh Đá Đỏ",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": null,
      "amount": 4,
      "buyable": true,
      "buyVault": 160.0,
      "buyCoins": 0,
      "sellVault": 16.0
    },
    {
      "key": "util_rail",
      "itemId": "RAIL",
      "name": "Đường Ray Thường",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": null,
      "amount": 16,
      "buyable": true,
      "buyVault": 160.0,
      "buyCoins": 0,
      "sellVault": 4.0
    },
    {
      "key": "util_powered_rail",
      "itemId": "POWERED_RAIL",
      "name": "Đường Ray Tăng Tốc",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": null,
      "amount": 8,
      "buyable": true,
      "buyVault": 320.0,
      "buyCoins": 0,
      "sellVault": 16.0
    },
    {
      "key": "util_minecart",
      "itemId": "MINECART",
      "name": "Xe Mỏ",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": null,
      "amount": 1,
      "buyable": true,
      "buyVault": 160.0,
      "buyCoins": 0,
      "sellVault": 45.0
    },
    {
      "key": "util_bow",
      "itemId": "BOW",
      "name": "Cung Tên",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": null,
      "amount": 1,
      "buyable": true,
      "buyVault": 120.0,
      "buyCoins": 0,
      "sellVault": 30.0
    },
    {
      "key": "util_crossbow",
      "itemId": "CROSSBOW",
      "name": "Nỏ",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": null,
      "amount": 1,
      "buyable": true,
      "buyVault": 200.0,
      "buyCoins": 0,
      "sellVault": 55.0
    },
    {
      "key": "util_shield",
      "itemId": "SHIELD",
      "name": "Khiên Sắt",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": null,
      "amount": 1,
      "buyable": true,
      "buyVault": 120.0,
      "buyCoins": 0,
      "sellVault": 32.0
    },
    {
      "key": "util_fishing_rod",
      "itemId": "FISHING_ROD",
      "name": "Cần Câu Cá",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": null,
      "amount": 1,
      "buyable": true,
      "buyVault": 100.0,
      "buyCoins": 0,
      "sellVault": 25.0
    },
    {
      "key": "util_trident",
      "itemId": "TRIDENT",
      "name": "Đinh Ba Hải Thần",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": null,
      "amount": 1,
      "buyable": true,
      "buyVault": 2800.0,
      "buyCoins": 0,
      "sellVault": 800.0
    },
    {
      "key": "util_diamond_sword",
      "itemId": "DIAMOND_SWORD",
      "name": "Kiếm Kim Cương",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": null,
      "amount": 1,
      "buyable": true,
      "buyVault": 1250.0,
      "buyCoins": 0,
      "sellVault": 360.0
    },
    {
      "key": "util_diamond_pickaxe",
      "itemId": "DIAMOND_PICKAXE",
      "name": "Cuốc Kim Cương",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": null,
      "amount": 1,
      "buyable": true,
      "buyVault": 1850.0,
      "buyCoins": 0,
      "sellVault": 520.0
    },
    {
      "key": "util_diamond_axe",
      "itemId": "DIAMOND_AXE",
      "name": "Rìu Kim Cương",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": null,
      "amount": 1,
      "buyable": true,
      "buyVault": 1850.0,
      "buyCoins": 0,
      "sellVault": 520.0
    },
    {
      "key": "util_diamond_shovel",
      "itemId": "DIAMOND_SHOVEL",
      "name": "Xẻng Kim Cương",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": null,
      "amount": 1,
      "buyable": true,
      "buyVault": 650.0,
      "buyCoins": 0,
      "sellVault": 190.0
    },
    {
      "key": "util_diamond_helmet",
      "itemId": "DIAMOND_HELMET",
      "name": "Mũ Kim Cương",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": null,
      "amount": 1,
      "buyable": true,
      "buyVault": 3000.0,
      "buyCoins": 0,
      "sellVault": 850.0
    },
    {
      "key": "util_diamond_chestplate",
      "itemId": "DIAMOND_CHESTPLATE",
      "name": "Giáp Ngực Kim Cương",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": null,
      "amount": 1,
      "buyable": true,
      "buyVault": 4800.0,
      "buyCoins": 0,
      "sellVault": 1350.0
    },
    {
      "key": "util_diamond_leggings",
      "itemId": "DIAMOND_LEGGINGS",
      "name": "Quần Kim Cương",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": null,
      "amount": 1,
      "buyable": true,
      "buyVault": 4200.0,
      "buyCoins": 0,
      "sellVault": 1200.0
    },
    {
      "key": "util_diamond_boots",
      "itemId": "DIAMOND_BOOTS",
      "name": "Ủng Kim Cương",
      "category": "Tiện Ích & Sinh Tồn",
      "icon": null,
      "amount": 1,
      "buyable": true,
      "buyVault": 2400.0,
      "buyCoins": 0,
      "sellVault": 680.0
    },
    {
      "key": "herb_vital",
      "itemId": "et_herb_vital",
      "name": "Thảo Dược Sinh Mệnh",
      "category": "Ẩm Thực & Câu Cá",
      "icon": "assets/icons/et_herb_vital.png",
      "amount": 2,
      "buyable": true,
      "buyVault": 160.0,
      "buyCoins": 0,
      "sellVault": 25.0
    },
    {
      "key": "stew_traveler",
      "itemId": "et_stew_traveler",
      "name": "Món Hầm Lữ Khách",
      "category": "Ẩm Thực & Câu Cá",
      "icon": "assets/icons/et_stew_traveler.png",
      "amount": 3,
      "buyable": true,
      "buyVault": 180.0,
      "buyCoins": 0,
      "sellVault": 20.0
    },
    {
      "key": "honey_cake",
      "itemId": "et_honey_cake",
      "name": "Bánh Mật Ngọt",
      "category": "Ẩm Thực & Câu Cá",
      "icon": "assets/icons/et_honey_cake.png",
      "amount": 2,
      "buyable": true,
      "buyVault": 220.0,
      "buyCoins": 0,
      "sellVault": 30.0
    },
    {
      "key": "dish_herb_soup",
      "itemId": "et_dish_herb_soup",
      "name": "Canh Thảo Dược Sinh Mệnh",
      "category": "Ẩm Thực & Câu Cá",
      "icon": "assets/icons/et_dish_herb_soup.png",
      "amount": 1,
      "buyable": true,
      "buyVault": 320.0,
      "buyCoins": 0,
      "sellVault": 95.0
    },
    {
      "key": "dish_star_feast",
      "itemId": "et_dish_star_feast",
      "name": "Yến Tiệc Cá Ánh Sao",
      "category": "Ẩm Thực & Câu Cá",
      "icon": "assets/icons/et_dish_star_feast.png",
      "amount": 1,
      "buyable": true,
      "buyVault": 520.0,
      "buyCoins": 0,
      "sellVault": 160.0
    },
    {
      "key": "dish_dragon_steak",
      "itemId": "et_dish_dragon_steak",
      "name": "Bít Tết Long Hỏa",
      "category": "Ẩm Thực & Câu Cá",
      "icon": "assets/icons/et_dish_dragon_steak.png",
      "amount": 1,
      "buyable": true,
      "buyVault": 560.0,
      "buyCoins": 0,
      "sellVault": 175.0
    },
    {
      "key": "fish_star",
      "itemId": "et_star_fish",
      "name": "Cá Ánh Sao",
      "category": "Ẩm Thực & Câu Cá",
      "icon": "assets/icons/et_star_fish.png",
      "amount": 1,
      "buyable": true,
      "buyVault": 220.0,
      "buyCoins": 0,
      "sellVault": 95.0
    },
    {
      "key": "fish_carp",
      "itemId": "et_twilight_carp",
      "name": "Cá Chép Mộ Quang",
      "category": "Ẩm Thực & Câu Cá",
      "icon": "assets/icons/et_twilight_carp.png",
      "amount": 1,
      "buyable": true,
      "buyVault": 380.0,
      "buyCoins": 0,
      "sellVault": 160.0
    },
    {
      "key": "ing_carrot",
      "itemId": "CARROT",
      "name": "Cà Rốt",
      "category": "Ẩm Thực & Câu Cá",
      "icon": null,
      "amount": 4,
      "buyable": true,
      "buyVault": 40.0,
      "buyCoins": 0,
      "sellVault": 5.0
    },
    {
      "key": "ing_potato",
      "itemId": "POTATO",
      "name": "Khoai Tây",
      "category": "Ẩm Thực & Câu Cá",
      "icon": null,
      "amount": 4,
      "buyable": true,
      "buyVault": 40.0,
      "buyCoins": 0,
      "sellVault": 5.0
    },
    {
      "key": "ing_wheat",
      "itemId": "WHEAT",
      "name": "Lúa Mì",
      "category": "Ẩm Thực & Câu Cá",
      "icon": null,
      "amount": 6,
      "buyable": true,
      "buyVault": 50.0,
      "buyCoins": 0,
      "sellVault": 5.0
    },
    {
      "key": "ing_sugar",
      "itemId": "SUGAR",
      "name": "Đường",
      "category": "Ẩm Thực & Câu Cá",
      "icon": null,
      "amount": 4,
      "buyable": true,
      "buyVault": 45.0,
      "buyCoins": 0,
      "sellVault": 5.0
    },
    {
      "key": "ing_bread",
      "itemId": "BREAD",
      "name": "Bánh Mì",
      "category": "Ẩm Thực & Câu Cá",
      "icon": null,
      "amount": 4,
      "buyable": true,
      "buyVault": 60.0,
      "buyCoins": 0,
      "sellVault": 8.0
    },
    {
      "key": "ing_mushroom",
      "itemId": "BROWN_MUSHROOM",
      "name": "Nấm Nâu",
      "category": "Ẩm Thực & Câu Cá",
      "icon": null,
      "amount": 4,
      "buyable": true,
      "buyVault": 60.0,
      "buyCoins": 0,
      "sellVault": 8.0
    },
    {
      "key": "ing_honey",
      "itemId": "HONEY_BOTTLE",
      "name": "Chai Mật Ong",
      "category": "Ẩm Thực & Câu Cá",
      "icon": null,
      "amount": 2,
      "buyable": true,
      "buyVault": 90.0,
      "buyCoins": 0,
      "sellVault": 15.0
    },
    {
      "key": "ing_beef",
      "itemId": "COOKED_BEEF",
      "name": "Thịt Bò Chín",
      "category": "Ẩm Thực & Câu Cá",
      "icon": null,
      "amount": 3,
      "buyable": true,
      "buyVault": 110.0,
      "buyCoins": 0,
      "sellVault": 18.0
    },
    {
      "key": "ing_salmon",
      "itemId": "COOKED_SALMON",
      "name": "Cá Hồi Chín",
      "category": "Ẩm Thực & Câu Cá",
      "icon": null,
      "amount": 3,
      "buyable": true,
      "buyVault": 100.0,
      "buyCoins": 0,
      "sellVault": 16.0
    },
    {
      "key": "ing_blaze_powder",
      "itemId": "BLAZE_POWDER",
      "name": "Bột Quỷ Lửa",
      "category": "Ẩm Thực & Câu Cá",
      "icon": null,
      "amount": 2,
      "buyable": true,
      "buyVault": 180.0,
      "buyCoins": 0,
      "sellVault": 25.0
    },
    {
      "key": "ing_beetroot",
      "itemId": "BEETROOT",
      "name": "Củ Dền",
      "category": "Ẩm Thực & Câu Cá",
      "icon": null,
      "amount": 4,
      "buyable": true,
      "buyVault": 40.0,
      "buyCoins": 0,
      "sellVault": 5.0
    },
    {
      "key": "ing_melon_slice",
      "itemId": "MELON_SLICE",
      "name": "Dưa Hấu Miếng",
      "category": "Ẩm Thực & Câu Cá",
      "icon": null,
      "amount": 6,
      "buyable": true,
      "buyVault": 48.0,
      "buyCoins": 0,
      "sellVault": 4.0
    },
    {
      "key": "ing_sweet_berries",
      "itemId": "SWEET_BERRIES",
      "name": "Quả Mọng Ngọt",
      "category": "Ẩm Thực & Câu Cá",
      "icon": null,
      "amount": 6,
      "buyable": true,
      "buyVault": 48.0,
      "buyCoins": 0,
      "sellVault": 4.0
    },
    {
      "key": "ing_glow_berries",
      "itemId": "GLOW_BERRIES",
      "name": "Quả Mọng Phát Sáng",
      "category": "Ẩm Thực & Câu Cá",
      "icon": null,
      "amount": 4,
      "buyable": true,
      "buyVault": 64.0,
      "buyCoins": 0,
      "sellVault": 8.0
    },
    {
      "key": "ing_apple",
      "itemId": "APPLE",
      "name": "Táo Đỏ",
      "category": "Ẩm Thực & Câu Cá",
      "icon": null,
      "amount": 4,
      "buyable": true,
      "buyVault": 60.0,
      "buyCoins": 0,
      "sellVault": 8.0
    },
    {
      "key": "ing_red_mushroom",
      "itemId": "RED_MUSHROOM",
      "name": "Nấm Đỏ",
      "category": "Ẩm Thực & Câu Cá",
      "icon": null,
      "amount": 4,
      "buyable": true,
      "buyVault": 60.0,
      "buyCoins": 0,
      "sellVault": 8.0
    },
    {
      "key": "ing_cocoa_beans",
      "itemId": "COCOA_BEANS",
      "name": "Hạt Ca Cao",
      "category": "Ẩm Thực & Câu Cá",
      "icon": null,
      "amount": 6,
      "buyable": true,
      "buyVault": 60.0,
      "buyCoins": 0,
      "sellVault": 5.0
    },
    {
      "key": "ing_egg",
      "itemId": "EGG",
      "name": "Trứng Gà",
      "category": "Ẩm Thực & Câu Cá",
      "icon": null,
      "amount": 4,
      "buyable": true,
      "buyVault": 50.0,
      "buyCoins": 0,
      "sellVault": 6.0
    },
    {
      "key": "ing_milk_bucket",
      "itemId": "MILK_BUCKET",
      "name": "Xô Sữa",
      "category": "Ẩm Thực & Câu Cá",
      "icon": null,
      "amount": 1,
      "buyable": true,
      "buyVault": 80.0,
      "buyCoins": 0,
      "sellVault": 25.0
    },
    {
      "key": "ing_raw_beef",
      "itemId": "BEEF",
      "name": "Thịt Bò Sống",
      "category": "Ẩm Thực & Câu Cá",
      "icon": null,
      "amount": 3,
      "buyable": true,
      "buyVault": 75.0,
      "buyCoins": 0,
      "sellVault": 12.0
    },
    {
      "key": "ing_raw_porkchop",
      "itemId": "PORKCHOP",
      "name": "Thịt Heo Sống",
      "category": "Ẩm Thực & Câu Cá",
      "icon": null,
      "amount": 3,
      "buyable": true,
      "buyVault": 70.0,
      "buyCoins": 0,
      "sellVault": 11.0
    },
    {
      "key": "ing_cooked_porkchop",
      "itemId": "COOKED_PORKCHOP",
      "name": "Thịt Heo Chín",
      "category": "Ẩm Thực & Câu Cá",
      "icon": null,
      "amount": 3,
      "buyable": true,
      "buyVault": 105.0,
      "buyCoins": 0,
      "sellVault": 17.0
    },
    {
      "key": "ing_raw_chicken",
      "itemId": "CHICKEN",
      "name": "Thịt Gà Sống",
      "category": "Ẩm Thực & Câu Cá",
      "icon": null,
      "amount": 4,
      "buyable": true,
      "buyVault": 60.0,
      "buyCoins": 0,
      "sellVault": 8.0
    },
    {
      "key": "ing_cooked_chicken",
      "itemId": "COOKED_CHICKEN",
      "name": "Thịt Gà Chín",
      "category": "Ẩm Thực & Câu Cá",
      "icon": null,
      "amount": 4,
      "buyable": true,
      "buyVault": 90.0,
      "buyCoins": 0,
      "sellVault": 12.0
    },
    {
      "key": "ing_raw_salmon",
      "itemId": "SALMON",
      "name": "Cá Hồi Sống",
      "category": "Ẩm Thực & Câu Cá",
      "icon": null,
      "amount": 4,
      "buyable": true,
      "buyVault": 80.0,
      "buyCoins": 0,
      "sellVault": 10.0
    },
    {
      "key": "ing_wheat_seeds",
      "itemId": "WHEAT_SEEDS",
      "name": "Hạt Giống Lúa Mì",
      "category": "Ẩm Thực & Câu Cá",
      "icon": null,
      "amount": 8,
      "buyable": true,
      "buyVault": 32.0,
      "buyCoins": 0,
      "sellVault": 1.5
    },
    {
      "key": "ing_pumpkin",
      "itemId": "PUMPKIN",
      "name": "Quả Bí Ngô",
      "category": "Ẩm Thực & Câu Cá",
      "icon": null,
      "amount": 4,
      "buyable": true,
      "buyVault": 56.0,
      "buyCoins": 0,
      "sellVault": 6.0
    },
    {
      "key": "ing_melon",
      "itemId": "MELON",
      "name": "Quả Dưa Hấu",
      "category": "Ẩm Thực & Câu Cá",
      "icon": null,
      "amount": 4,
      "buyable": true,
      "buyVault": 72.0,
      "buyCoins": 0,
      "sellVault": 8.0
    },
    {
      "key": "ing_chorus_fruit",
      "itemId": "CHORUS_FRUIT",
      "name": "Quả Điệp Khúc",
      "category": "Ẩm Thực & Câu Cá",
      "icon": null,
      "amount": 4,
      "buyable": true,
      "buyVault": 140.0,
      "buyCoins": 0,
      "sellVault": 15.0
    },
    {
      "key": "ing_golden_carrot",
      "itemId": "GOLDEN_CARROT",
      "name": "Cà Rốt Vàng",
      "category": "Ẩm Thực & Câu Cá",
      "icon": null,
      "amount": 4,
      "buyable": true,
      "buyVault": 280.0,
      "buyCoins": 0,
      "sellVault": 30.0
    },
    {
      "key": "ing_baked_potato",
      "itemId": "BAKED_POTATO",
      "name": "Khoai Tây Nướng",
      "category": "Ẩm Thực & Câu Cá",
      "icon": null,
      "amount": 4,
      "buyable": true,
      "buyVault": 72.0,
      "buyCoins": 0,
      "sellVault": 8.0
    },
    {
      "key": "ing_raw_mutton",
      "itemId": "MUTTON",
      "name": "Thịt Cừu Sống",
      "category": "Ẩm Thực & Câu Cá",
      "icon": null,
      "amount": 3,
      "buyable": true,
      "buyVault": 70.0,
      "buyCoins": 0,
      "sellVault": 10.0
    },
    {
      "key": "ing_cooked_mutton",
      "itemId": "COOKED_MUTTON",
      "name": "Thịt Cừu Chín",
      "category": "Ẩm Thực & Câu Cá",
      "icon": null,
      "amount": 3,
      "buyable": true,
      "buyVault": 105.0,
      "buyCoins": 0,
      "sellVault": 16.0
    },
    {
      "key": "ing_raw_cod",
      "itemId": "COD",
      "name": "Cá Tuyết Sống",
      "category": "Ẩm Thực & Câu Cá",
      "icon": null,
      "amount": 4,
      "buyable": true,
      "buyVault": 80.0,
      "buyCoins": 0,
      "sellVault": 10.0
    },
    {
      "key": "ing_cooked_cod",
      "itemId": "COOKED_COD",
      "name": "Cá Tuyết Chín",
      "category": "Ẩm Thực & Câu Cá",
      "icon": null,
      "amount": 3,
      "buyable": true,
      "buyVault": 95.0,
      "buyCoins": 0,
      "sellVault": 14.0
    },
    {
      "key": "ing_pumpkin_pie",
      "itemId": "PUMPKIN_PIE",
      "name": "Bánh Bí Ngô",
      "category": "Ẩm Thực & Câu Cá",
      "icon": null,
      "amount": 2,
      "buyable": true,
      "buyVault": 80.0,
      "buyCoins": 0,
      "sellVault": 18.0
    },
    {
      "key": "ing_cake",
      "itemId": "CAKE",
      "name": "Bánh Kem",
      "category": "Ẩm Thực & Câu Cá",
      "icon": null,
      "amount": 1,
      "buyable": true,
      "buyVault": 160.0,
      "buyCoins": 0,
      "sellVault": 45.0
    },
    {
      "key": "ing_cookie",
      "itemId": "COOKIE",
      "name": "Bánh Quy",
      "category": "Ẩm Thực & Câu Cá",
      "icon": null,
      "amount": 8,
      "buyable": true,
      "buyVault": 64.0,
      "buyCoins": 0,
      "sellVault": 3.0
    },
    {
      "key": "ing_mushroom_stew",
      "itemId": "MUSHROOM_STEW",
      "name": "Súp Nấm",
      "category": "Ẩm Thực & Câu Cá",
      "icon": null,
      "amount": 2,
      "buyable": true,
      "buyVault": 90.0,
      "buyCoins": 0,
      "sellVault": 20.0
    },
    {
      "key": "ing_dried_kelp_block",
      "itemId": "DRIED_KELP_BLOCK",
      "name": "Khối Tảo Bẹ Khô",
      "category": "Ẩm Thực & Câu Cá",
      "icon": null,
      "amount": 4,
      "buyable": true,
      "buyVault": 96.0,
      "buyCoins": 0,
      "sellVault": 10.0
    },
    {
      "key": "ing_enchanted_golden_apple",
      "itemId": "ENCHANTED_GOLDEN_APPLE",
      "name": "Táo Vàng Phù Phép",
      "category": "Ẩm Thực & Câu Cá",
      "icon": null,
      "amount": 1,
      "buyable": true,
      "buyVault": 4200.0,
      "buyCoins": 0,
      "sellVault": 1200.0
    },
    {
      "key": "mat_oak_log",
      "itemId": "OAK_LOG",
      "name": "Gỗ Sồi",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 16,
      "buyable": true,
      "buyVault": 64.0,
      "buyCoins": 0,
      "sellVault": 2.0
    },
    {
      "key": "mat_cobblestone",
      "itemId": "COBBLESTONE",
      "name": "Đá Cuội",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 32,
      "buyable": true,
      "buyVault": 64.0,
      "buyCoins": 0,
      "sellVault": 1.0
    },
    {
      "key": "mat_coal",
      "itemId": "COAL",
      "name": "Than Đá",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 8,
      "buyable": true,
      "buyVault": 64.0,
      "buyCoins": 0,
      "sellVault": 4.0
    },
    {
      "key": "mat_iron_ingot",
      "itemId": "IRON_INGOT",
      "name": "Phôi Sắt",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 4,
      "buyable": true,
      "buyVault": 120.0,
      "buyCoins": 0,
      "sellVault": 14.0
    },
    {
      "key": "mat_gold_ingot",
      "itemId": "GOLD_INGOT",
      "name": "Phôi Vàng",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 4,
      "buyable": true,
      "buyVault": 180.0,
      "buyCoins": 0,
      "sellVault": 22.0
    },
    {
      "key": "mat_redstone",
      "itemId": "REDSTONE",
      "name": "Đá Đỏ",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 8,
      "buyable": true,
      "buyVault": 80.0,
      "buyCoins": 0,
      "sellVault": 5.0
    },
    {
      "key": "mat_lapis",
      "itemId": "LAPIS_LAZULI",
      "name": "Ngọc Lưu Ly",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 8,
      "buyable": true,
      "buyVault": 96.0,
      "buyCoins": 0,
      "sellVault": 6.0
    },
    {
      "key": "mat_quartz",
      "itemId": "QUARTZ",
      "name": "Thạch Anh Nether",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 8,
      "buyable": true,
      "buyVault": 112.0,
      "buyCoins": 0,
      "sellVault": 7.0
    },
    {
      "key": "mat_emerald",
      "itemId": "EMERALD",
      "name": "Ngọc Lục Bảo",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 2,
      "buyable": true,
      "buyVault": 200.0,
      "buyCoins": 0,
      "sellVault": 45.0
    },
    {
      "key": "mat_diamond",
      "itemId": "DIAMOND",
      "name": "Kim Cương",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 1,
      "buyable": true,
      "buyVault": 600.0,
      "buyCoins": 0,
      "sellVault": 200.0
    },
    {
      "key": "mat_honeycomb",
      "itemId": "HONEYCOMB",
      "name": "Sáp Ong",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 4,
      "buyable": true,
      "buyVault": 100.0,
      "buyCoins": 0,
      "sellVault": 12.0
    },
    {
      "key": "mat_slime_ball",
      "itemId": "SLIME_BALL",
      "name": "Bóng Slime",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 4,
      "buyable": true,
      "buyVault": 120.0,
      "buyCoins": 0,
      "sellVault": 14.0
    },
    {
      "key": "mat_prismarine_shard",
      "itemId": "PRISMARINE_SHARD",
      "name": "Mảnh Lăng Kính",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 4,
      "buyable": true,
      "buyVault": 140.0,
      "buyCoins": 0,
      "sellVault": 16.0
    },
    {
      "key": "mat_bone",
      "itemId": "BONE",
      "name": "Xương",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 8,
      "buyable": true,
      "buyVault": 64.0,
      "buyCoins": 0,
      "sellVault": 4.0
    },
    {
      "key": "mat_ender_pearl",
      "itemId": "ENDER_PEARL",
      "name": "Ngọc Ender",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 2,
      "buyable": true,
      "buyVault": 160.0,
      "buyCoins": 0,
      "sellVault": 35.0
    },
    {
      "key": "mat_packed_ice",
      "itemId": "PACKED_ICE",
      "name": "Băng Nén",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 8,
      "buyable": true,
      "buyVault": 120.0,
      "buyCoins": 0,
      "sellVault": 7.0
    },
    {
      "key": "mat_blue_ice",
      "itemId": "BLUE_ICE",
      "name": "Băng Xanh",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 4,
      "buyable": true,
      "buyVault": 240.0,
      "buyCoins": 0,
      "sellVault": 28.0
    },
    {
      "key": "mat_iron_bars",
      "itemId": "IRON_BARS",
      "name": "Song Sắt",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 8,
      "buyable": true,
      "buyVault": 112.0,
      "buyCoins": 0,
      "sellVault": 7.0
    },
    {
      "key": "mat_iron_block",
      "itemId": "IRON_BLOCK",
      "name": "Khối Sắt",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 1,
      "buyable": true,
      "buyVault": 280.0,
      "buyCoins": 0,
      "sellVault": 100.0
    },
    {
      "key": "mat_echo_shard",
      "itemId": "ECHO_SHARD",
      "name": "Mảnh Vọng Âm",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 1,
      "buyable": true,
      "buyVault": 1200.0,
      "buyCoins": 0,
      "sellVault": 360.0
    },
    {
      "key": "mat_carved_pumpkin",
      "itemId": "CARVED_PUMPKIN",
      "name": "Bí Ngô Khắc",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 2,
      "buyable": true,
      "buyVault": 60.0,
      "buyCoins": 0,
      "sellVault": 12.0
    },
    {
      "key": "mat_blaze_rod",
      "itemId": "BLAZE_ROD",
      "name": "Que Quỷ Lửa",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 2,
      "buyable": true,
      "buyVault": 240.0,
      "buyCoins": 0,
      "sellVault": 55.0
    },
    {
      "key": "mat_magma_cream",
      "itemId": "MAGMA_CREAM",
      "name": "Kem Dung Nham",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 4,
      "buyable": true,
      "buyVault": 180.0,
      "buyCoins": 0,
      "sellVault": 20.0
    },
    {
      "key": "mat_feather",
      "itemId": "FEATHER",
      "name": "Lông Vũ",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 8,
      "buyable": true,
      "buyVault": 64.0,
      "buyCoins": 0,
      "sellVault": 4.0
    },
    {
      "key": "mat_golden_apple",
      "itemId": "GOLDEN_APPLE",
      "name": "Táo Vàng",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 1,
      "buyable": true,
      "buyVault": 380.0,
      "buyCoins": 0,
      "sellVault": 130.0
    },
    {
      "key": "mat_glowstone_dust",
      "itemId": "GLOWSTONE_DUST",
      "name": "Bụi Đá Phát Sáng",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 8,
      "buyable": true,
      "buyVault": 120.0,
      "buyCoins": 0,
      "sellVault": 7.0
    },
    {
      "key": "mat_amethyst_shard",
      "itemId": "AMETHYST_SHARD",
      "name": "Mảnh Thạch Anh",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 4,
      "buyable": true,
      "buyVault": 120.0,
      "buyCoins": 0,
      "sellVault": 14.0
    },
    {
      "key": "mat_ender_eye",
      "itemId": "ENDER_EYE",
      "name": "Mắt Ender",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 2,
      "buyable": true,
      "buyVault": 320.0,
      "buyCoins": 0,
      "sellVault": 75.0
    },
    {
      "key": "mat_spruce_log",
      "itemId": "SPRUCE_LOG",
      "name": "Gỗ Vân Sam",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 16,
      "buyable": true,
      "buyVault": 64.0,
      "buyCoins": 0,
      "sellVault": 2.0
    },
    {
      "key": "mat_birch_log",
      "itemId": "BIRCH_LOG",
      "name": "Gỗ Bạch Dương",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 16,
      "buyable": true,
      "buyVault": 64.0,
      "buyCoins": 0,
      "sellVault": 2.0
    },
    {
      "key": "mat_dark_oak_log",
      "itemId": "DARK_OAK_LOG",
      "name": "Gỗ Sồi Sẫm",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 16,
      "buyable": true,
      "buyVault": 68.0,
      "buyCoins": 0,
      "sellVault": 2.0
    },
    {
      "key": "mat_sand",
      "itemId": "SAND",
      "name": "Cát Vàng",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 32,
      "buyable": true,
      "buyVault": 64.0,
      "buyCoins": 0,
      "sellVault": 1.0
    },
    {
      "key": "mat_gravel",
      "itemId": "GRAVEL",
      "name": "Sỏi Đá",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 32,
      "buyable": true,
      "buyVault": 64.0,
      "buyCoins": 0,
      "sellVault": 1.0
    },
    {
      "key": "mat_clay_ball",
      "itemId": "CLAY_BALL",
      "name": "Đất Sét",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 16,
      "buyable": true,
      "buyVault": 80.0,
      "buyCoins": 0,
      "sellVault": 2.5
    },
    {
      "key": "mat_copper_ingot",
      "itemId": "COPPER_INGOT",
      "name": "Phôi Đồng",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 8,
      "buyable": true,
      "buyVault": 96.0,
      "buyCoins": 0,
      "sellVault": 5.0
    },
    {
      "key": "mat_rotten_flesh",
      "itemId": "ROTTEN_FLESH",
      "name": "Thịt Thối",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 16,
      "buyable": true,
      "buyVault": 64.0,
      "buyCoins": 0,
      "sellVault": 2.0
    },
    {
      "key": "mat_string",
      "itemId": "STRING",
      "name": "Tơ Nhện",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 8,
      "buyable": true,
      "buyVault": 80.0,
      "buyCoins": 0,
      "sellVault": 5.0
    },
    {
      "key": "mat_spider_eye",
      "itemId": "SPIDER_EYE",
      "name": "Mắt Nhện",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 4,
      "buyable": true,
      "buyVault": 96.0,
      "buyCoins": 0,
      "sellVault": 10.0
    },
    {
      "key": "mat_gunpowder",
      "itemId": "GUNPOWDER",
      "name": "Thuốc Súng",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 8,
      "buyable": true,
      "buyVault": 128.0,
      "buyCoins": 0,
      "sellVault": 8.0
    },
    {
      "key": "mat_arrow",
      "itemId": "ARROW",
      "name": "Mũi Tên",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 16,
      "buyable": true,
      "buyVault": 96.0,
      "buyCoins": 0,
      "sellVault": 3.0
    },
    {
      "key": "mat_leather",
      "itemId": "LEATHER",
      "name": "Da Thuộc",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 8,
      "buyable": true,
      "buyVault": 112.0,
      "buyCoins": 0,
      "sellVault": 7.0
    },
    {
      "key": "mat_white_wool",
      "itemId": "WHITE_WOOL",
      "name": "Len Trắng",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 8,
      "buyable": true,
      "buyVault": 96.0,
      "buyCoins": 0,
      "sellVault": 6.0
    },
    {
      "key": "mat_ink_sac",
      "itemId": "INK_SAC",
      "name": "Túi Mực",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 4,
      "buyable": true,
      "buyVault": 80.0,
      "buyCoins": 0,
      "sellVault": 9.0
    },
    {
      "key": "mat_glow_ink_sac",
      "itemId": "GLOW_INK_SAC",
      "name": "Túi Mực Phát Sáng",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 4,
      "buyable": true,
      "buyVault": 120.0,
      "buyCoins": 0,
      "sellVault": 14.0
    },
    {
      "key": "mat_sugar_cane",
      "itemId": "SUGAR_CANE",
      "name": "Mía Đường",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 16,
      "buyable": true,
      "buyVault": 80.0,
      "buyCoins": 0,
      "sellVault": 2.0
    },
    {
      "key": "mat_bamboo",
      "itemId": "BAMBOO",
      "name": "Tre Trúc",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 16,
      "buyable": true,
      "buyVault": 64.0,
      "buyCoins": 0,
      "sellVault": 1.5
    },
    {
      "key": "mat_cactus",
      "itemId": "CACTUS",
      "name": "Xương Rồng",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 16,
      "buyable": true,
      "buyVault": 64.0,
      "buyCoins": 0,
      "sellVault": 1.5
    },
    {
      "key": "mat_kelp",
      "itemId": "KELP",
      "name": "Tảo Bẹ",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 16,
      "buyable": true,
      "buyVault": 64.0,
      "buyCoins": 0,
      "sellVault": 1.5
    },
    {
      "key": "mat_nether_wart",
      "itemId": "NETHER_WART",
      "name": "Bướu Nether",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 8,
      "buyable": true,
      "buyVault": 160.0,
      "buyCoins": 0,
      "sellVault": 10.0
    },
    {
      "key": "mat_ghast_tear",
      "itemId": "GHAST_TEAR",
      "name": "Nước Mắt Ghast",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 2,
      "buyable": true,
      "buyVault": 320.0,
      "buyCoins": 0,
      "sellVault": 75.0
    },
    {
      "key": "mat_phantom_membrane",
      "itemId": "PHANTOM_MEMBRANE",
      "name": "Màng Phantom",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 2,
      "buyable": true,
      "buyVault": 280.0,
      "buyCoins": 0,
      "sellVault": 65.0
    },
    {
      "key": "mat_shulker_shell",
      "itemId": "SHULKER_SHELL",
      "name": "Vỏ Shulker",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 1,
      "buyable": true,
      "buyVault": 900.0,
      "buyCoins": 0,
      "sellVault": 260.0
    },
    {
      "key": "mat_jungle_log",
      "itemId": "JUNGLE_LOG",
      "name": "Gỗ Rừng Nhiệt Đới",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 16,
      "buyable": true,
      "buyVault": 64.0,
      "buyCoins": 0,
      "sellVault": 2.0
    },
    {
      "key": "mat_acacia_log",
      "itemId": "ACACIA_LOG",
      "name": "Gỗ Keo",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 16,
      "buyable": true,
      "buyVault": 64.0,
      "buyCoins": 0,
      "sellVault": 2.0
    },
    {
      "key": "mat_mangrove_log",
      "itemId": "MANGROVE_LOG",
      "name": "Gỗ Đước",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 16,
      "buyable": true,
      "buyVault": 72.0,
      "buyCoins": 0,
      "sellVault": 2.0
    },
    {
      "key": "mat_cherry_log",
      "itemId": "CHERRY_LOG",
      "name": "Gỗ Anh Đào",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 16,
      "buyable": true,
      "buyVault": 72.0,
      "buyCoins": 0,
      "sellVault": 2.0
    },
    {
      "key": "mat_crimson_stem",
      "itemId": "CRIMSON_STEM",
      "name": "Thân Nấm Đỏ Thẫm",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 16,
      "buyable": true,
      "buyVault": 96.0,
      "buyCoins": 0,
      "sellVault": 3.0
    },
    {
      "key": "mat_warped_stem",
      "itemId": "WARPED_STEM",
      "name": "Thân Nấm Xanh Lam",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 16,
      "buyable": true,
      "buyVault": 96.0,
      "buyCoins": 0,
      "sellVault": 3.0
    },
    {
      "key": "mat_stone",
      "itemId": "STONE",
      "name": "Đá Mịn",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 32,
      "buyable": true,
      "buyVault": 80.0,
      "buyCoins": 0,
      "sellVault": 1.2
    },
    {
      "key": "mat_deepslate",
      "itemId": "DEEPSLATE",
      "name": "Đá Phiến Sâu",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 32,
      "buyable": true,
      "buyVault": 96.0,
      "buyCoins": 0,
      "sellVault": 1.5
    },
    {
      "key": "mat_cobbled_deepslate",
      "itemId": "COBBLED_DEEPSLATE",
      "name": "Đá Cuội Phiến Sâu",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 32,
      "buyable": true,
      "buyVault": 80.0,
      "buyCoins": 0,
      "sellVault": 1.2
    },
    {
      "key": "mat_dirt",
      "itemId": "DIRT",
      "name": "Đất",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 32,
      "buyable": true,
      "buyVault": 48.0,
      "buyCoins": 0,
      "sellVault": 0.8
    },
    {
      "key": "mat_grass_block",
      "itemId": "GRASS_BLOCK",
      "name": "Khối Cỏ",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 16,
      "buyable": true,
      "buyVault": 64.0,
      "buyCoins": 0,
      "sellVault": 2.0
    },
    {
      "key": "mat_glass",
      "itemId": "GLASS",
      "name": "Kính Trong Suốt",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 16,
      "buyable": true,
      "buyVault": 80.0,
      "buyCoins": 0,
      "sellVault": 2.5
    },
    {
      "key": "mat_obsidian",
      "itemId": "OBSIDIAN",
      "name": "Hắc Diện Thạch",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 8,
      "buyable": true,
      "buyVault": 240.0,
      "buyCoins": 0,
      "sellVault": 14.0
    },
    {
      "key": "mat_crying_obsidian",
      "itemId": "CRYING_OBSIDIAN",
      "name": "Hắc Diện Thạch Khóc",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 4,
      "buyable": true,
      "buyVault": 320.0,
      "buyCoins": 0,
      "sellVault": 35.0
    },
    {
      "key": "mat_netherrack",
      "itemId": "NETHERRACK",
      "name": "Đá Địa Ngục",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 32,
      "buyable": true,
      "buyVault": 64.0,
      "buyCoins": 0,
      "sellVault": 1.0
    },
    {
      "key": "mat_soul_sand",
      "itemId": "SOUL_SAND",
      "name": "Cát Linh Hồn",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 16,
      "buyable": true,
      "buyVault": 96.0,
      "buyCoins": 0,
      "sellVault": 3.0
    },
    {
      "key": "mat_blackstone",
      "itemId": "BLACKSTONE",
      "name": "Đá Đen",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 32,
      "buyable": true,
      "buyVault": 96.0,
      "buyCoins": 0,
      "sellVault": 1.5
    },
    {
      "key": "mat_basalt",
      "itemId": "BASALT",
      "name": "Đá Bazan",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 32,
      "buyable": true,
      "buyVault": 96.0,
      "buyCoins": 0,
      "sellVault": 1.5
    },
    {
      "key": "mat_end_stone",
      "itemId": "END_STONE",
      "name": "Đá End",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 32,
      "buyable": true,
      "buyVault": 128.0,
      "buyCoins": 0,
      "sellVault": 2.0
    },
    {
      "key": "mat_brick",
      "itemId": "BRICK",
      "name": "Gạch Nung",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 16,
      "buyable": true,
      "buyVault": 80.0,
      "buyCoins": 0,
      "sellVault": 2.5
    },
    {
      "key": "mat_flint",
      "itemId": "FLINT",
      "name": "Đá Lửa",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 16,
      "buyable": true,
      "buyVault": 80.0,
      "buyCoins": 0,
      "sellVault": 2.5
    },
    {
      "key": "mat_glowstone",
      "itemId": "GLOWSTONE",
      "name": "Đá Phát Sáng",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 4,
      "buyable": true,
      "buyVault": 140.0,
      "buyCoins": 0,
      "sellVault": 16.0
    },
    {
      "key": "mat_sea_lantern",
      "itemId": "SEA_LANTERN",
      "name": "Đèn Biển",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 4,
      "buyable": true,
      "buyVault": 200.0,
      "buyCoins": 0,
      "sellVault": 22.0
    },
    {
      "key": "mat_amethyst_block",
      "itemId": "AMETHYST_BLOCK",
      "name": "Khối Thạch Anh Tím",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 4,
      "buyable": true,
      "buyVault": 220.0,
      "buyCoins": 0,
      "sellVault": 25.0
    },
    {
      "key": "mat_raw_copper",
      "itemId": "RAW_COPPER",
      "name": "Đồng Thô",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 8,
      "buyable": true,
      "buyVault": 80.0,
      "buyCoins": 0,
      "sellVault": 5.0
    },
    {
      "key": "mat_raw_iron",
      "itemId": "RAW_IRON",
      "name": "Sắt Thô",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 4,
      "buyable": true,
      "buyVault": 112.0,
      "buyCoins": 0,
      "sellVault": 12.0
    },
    {
      "key": "mat_raw_gold",
      "itemId": "RAW_GOLD",
      "name": "Vàng Thô",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 4,
      "buyable": true,
      "buyVault": 168.0,
      "buyCoins": 0,
      "sellVault": 20.0
    },
    {
      "key": "mat_charcoal",
      "itemId": "CHARCOAL",
      "name": "Than Gỗ",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 8,
      "buyable": true,
      "buyVault": 64.0,
      "buyCoins": 0,
      "sellVault": 4.0
    },
    {
      "key": "mat_prismarine_crystals",
      "itemId": "PRISMARINE_CRYSTALS",
      "name": "Tinh Thể Lăng Kính",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 4,
      "buyable": true,
      "buyVault": 160.0,
      "buyCoins": 0,
      "sellVault": 18.0
    },
    {
      "key": "mat_bone_meal",
      "itemId": "BONE_MEAL",
      "name": "Bột Xương",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 16,
      "buyable": true,
      "buyVault": 48.0,
      "buyCoins": 0,
      "sellVault": 1.5
    },
    {
      "key": "mat_rabbit_hide",
      "itemId": "RABBIT_HIDE",
      "name": "Da Thỏ",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 8,
      "buyable": true,
      "buyVault": 96.0,
      "buyCoins": 0,
      "sellVault": 5.0
    },
    {
      "key": "mat_rabbit_foot",
      "itemId": "RABBIT_FOOT",
      "name": "Chân Thỏ May Mắn",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 2,
      "buyable": true,
      "buyVault": 180.0,
      "buyCoins": 0,
      "sellVault": 40.0
    },
    {
      "key": "mat_nautilus_shell",
      "itemId": "NAUTILUS_SHELL",
      "name": "Vỏ Ốc Anh Vũ",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 2,
      "buyable": true,
      "buyVault": 320.0,
      "buyCoins": 0,
      "sellVault": 75.0
    },
    {
      "key": "mat_heart_of_the_sea",
      "itemId": "HEART_OF_THE_SEA",
      "name": "Trái Tim Biển Cả",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 1,
      "buyable": true,
      "buyVault": 1500.0,
      "buyCoins": 0,
      "sellVault": 450.0
    },
    {
      "key": "mat_wither_skull",
      "itemId": "WITHER_SKELETON_SKULL",
      "name": "Đầu Wither Skeleton",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 1,
      "buyable": true,
      "buyVault": 2800.0,
      "buyCoins": 0,
      "sellVault": 800.0
    },
    {
      "key": "mat_nether_star",
      "itemId": "NETHER_STAR",
      "name": "Ngôi Sao Nether",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 1,
      "buyable": true,
      "buyVault": 5200.0,
      "buyCoins": 0,
      "sellVault": 1500.0
    },
    {
      "key": "mat_dragon_breath",
      "itemId": "DRAGON_BREATH",
      "name": "Hơi Thở Rồng",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 2,
      "buyable": true,
      "buyVault": 360.0,
      "buyCoins": 0,
      "sellVault": 85.0
    },
    {
      "key": "mat_totem",
      "itemId": "TOTEM_OF_UNDYING",
      "name": "Vật Tổ Bất Tử",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 1,
      "buyable": true,
      "buyVault": 3200.0,
      "buyCoins": 0,
      "sellVault": 950.0
    },
    {
      "key": "mat_turtle_scute",
      "itemId": "TURTLE_SCUTE",
      "name": "Vảy Rùa",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 2,
      "buyable": true,
      "buyVault": 240.0,
      "buyCoins": 0,
      "sellVault": 55.0
    },
    {
      "key": "mat_armadillo_scute",
      "itemId": "ARMADILLO_SCUTE",
      "name": "Vảy Tatu",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 2,
      "buyable": true,
      "buyVault": 240.0,
      "buyCoins": 0,
      "sellVault": 55.0
    },
    {
      "key": "mat_breeze_rod",
      "itemId": "BREEZE_ROD",
      "name": "Que Gió Breeze",
      "category": "Khoáng Sản & Lễ Vật",
      "icon": null,
      "amount": 2,
      "buyable": true,
      "buyVault": 380.0,
      "buyCoins": 0,
      "sellVault": 90.0
    },
    {
      "key": "ring_mana",
      "itemId": "et_ring_mana",
      "name": "Nhẫn Ma Lực",
      "category": "Phụ Kiện Curios",
      "icon": "assets/icons/et_ring_mana.png",
      "amount": 1,
      "buyable": true,
      "buyVault": 2800.0,
      "buyCoins": 8,
      "sellVault": 700.0
    },
    {
      "key": "ring_power",
      "itemId": "et_ring_power",
      "name": "Nhẫn Sức Mạnh",
      "category": "Phụ Kiện Curios",
      "icon": "assets/icons/et_ring_power.png",
      "amount": 1,
      "buyable": true,
      "buyVault": 4500.0,
      "buyCoins": 12,
      "sellVault": 1150.0
    },
    {
      "key": "ring_vampiric",
      "itemId": "et_ring_vampiric",
      "name": "Nhẫn Huyết Nguyệt",
      "category": "Phụ Kiện Curios",
      "icon": "assets/icons/et_ring_vampiric.png",
      "amount": 1,
      "buyable": true,
      "buyVault": 5500.0,
      "buyCoins": 16,
      "sellVault": 1400.0
    },
    {
      "key": "amulet_vitality",
      "itemId": "et_amulet_vitality",
      "name": "Dây Chuyền Sinh Lực",
      "category": "Phụ Kiện Curios",
      "icon": "assets/icons/et_amulet_vitality.png",
      "amount": 1,
      "buyable": true,
      "buyVault": 3800.0,
      "buyCoins": 10,
      "sellVault": 950.0
    },
    {
      "key": "amulet_wind",
      "itemId": "et_amulet_wind",
      "name": "Dây Chuyền Phong Thần",
      "category": "Phụ Kiện Curios",
      "icon": "assets/icons/et_amulet_wind.png",
      "amount": 1,
      "buyable": true,
      "buyVault": 3800.0,
      "buyCoins": 10,
      "sellVault": 950.0
    },
    {
      "key": "belt_lantern",
      "itemId": "et_belt_lantern",
      "name": "Đai Đèn Thắt Lưng",
      "category": "Phụ Kiện Curios",
      "icon": "assets/icons/et_belt_lantern.png",
      "amount": 1,
      "buyable": true,
      "buyVault": 2200.0,
      "buyCoins": 6,
      "sellVault": 550.0
    },
    {
      "key": "emblem_scholar",
      "itemId": "et_emblem_scholar",
      "name": "Huy Hiệu Học Giả",
      "category": "Phụ Kiện Curios",
      "icon": "assets/icons/et_emblem_scholar.png",
      "amount": 1,
      "buyable": true,
      "buyVault": 4800.0,
      "buyCoins": 14,
      "sellVault": 1200.0
    },
    {
      "key": "emblem_endless",
      "itemId": "et_emblem_endless",
      "name": "Huy Hiệu Vô Tận",
      "category": "Phụ Kiện Curios",
      "icon": "assets/icons/et_emblem_endless.png",
      "amount": 1,
      "buyable": true,
      "buyVault": 12000.0,
      "buyCoins": 35,
      "sellVault": 3200.0
    },
    {
      "key": "spellbook_fire",
      "itemId": "et_spellbook_fire",
      "name": "Sách Phép: Hỏa Ngục",
      "category": "Sách Phép",
      "icon": "assets/icons/et_spellbook_fire.png",
      "amount": 1,
      "buyable": true,
      "buyVault": 5000.0,
      "buyCoins": 14,
      "sellVault": 1300.0
    },
    {
      "key": "spellbook_frost",
      "itemId": "et_spellbook_frost",
      "name": "Sách Phép: Băng Hàn",
      "category": "Sách Phép",
      "icon": "assets/icons/et_spellbook_frost.png",
      "amount": 1,
      "buyable": true,
      "buyVault": 5000.0,
      "buyCoins": 14,
      "sellVault": 1300.0
    },
    {
      "key": "spellbook_void",
      "itemId": "et_spellbook_void",
      "name": "Sách Phép: Hư Không",
      "category": "Sách Phép",
      "icon": "assets/icons/et_spellbook_void.png",
      "amount": 1,
      "buyable": true,
      "buyVault": 7000.0,
      "buyCoins": 20,
      "sellVault": 1800.0
    },
    {
      "key": "spellbook_lightning",
      "itemId": "et_spellbook_lightning",
      "name": "Sách Phép: Thiên Lôi",
      "category": "Sách Phép",
      "icon": "assets/icons/et_spellbook_lightning.png",
      "amount": 1,
      "buyable": true,
      "buyVault": 9000.0,
      "buyCoins": 26,
      "sellVault": 2400.0
    },
    {
      "key": "spellbook_holy",
      "itemId": "et_spellbook_holy",
      "name": "Sách Phép: Thánh Quang",
      "category": "Sách Phép",
      "icon": "assets/icons/et_spellbook_holy.png",
      "amount": 1,
      "buyable": true,
      "buyVault": 10500.0,
      "buyCoins": 30,
      "sellVault": 2800.0
    },
    {
      "key": "crown_twilight",
      "itemId": "et_crown_twilight",
      "name": "Vương Miện Mộ Quang",
      "category": "Mũ & Vương Miện 3D",
      "icon": "assets/icons/et_crown_twilight.png",
      "amount": 1,
      "buyable": true,
      "buyVault": 2400.0,
      "buyCoins": 6,
      "sellVault": 650.0
    },
    {
      "key": "crown_honey",
      "itemId": "et_crown_honey",
      "name": "Vương Miện Ong Chúa",
      "category": "Mũ & Vương Miện 3D",
      "icon": "assets/icons/et_crown_honey.png",
      "amount": 1,
      "buyable": true,
      "buyVault": 2600.0,
      "buyCoins": 7,
      "sellVault": 700.0
    },
    {
      "key": "crown_slime",
      "itemId": "et_crown_slime",
      "name": "Vương Miện Vua Slime",
      "category": "Mũ & Vương Miện 3D",
      "icon": "assets/icons/et_crown_slime.png",
      "amount": 1,
      "buyable": true,
      "buyVault": 2600.0,
      "buyCoins": 7,
      "sellVault": 700.0
    },
    {
      "key": "crown_lich",
      "itemId": "et_crown_lich",
      "name": "Vương Miện Pháp Sư Bất Tử",
      "category": "Mũ & Vương Miện 3D",
      "icon": "assets/icons/et_crown_lich.png",
      "amount": 1,
      "buyable": true,
      "buyVault": 4500.0,
      "buyCoins": 12,
      "sellVault": 1200.0
    },
    {
      "key": "crown_frost",
      "itemId": "et_crown_frost",
      "name": "Vương Miện Băng Tuyết",
      "category": "Mũ & Vương Miện 3D",
      "icon": "assets/icons/et_crown_frost.png",
      "amount": 1,
      "buyable": true,
      "buyVault": 4800.0,
      "buyCoins": 13,
      "sellVault": 1250.0
    },
    {
      "key": "mask_echo",
      "itemId": "et_mask_echo",
      "name": "Mặt Nạ Tử Thần Viễn Cổ",
      "category": "Mũ & Vương Miện 3D",
      "icon": "assets/icons/et_mask_echo.png",
      "amount": 1,
      "buyable": true,
      "buyVault": 6800.0,
      "buyCoins": 18,
      "sellVault": 1800.0
    },
    {
      "key": "halo_valkyrie",
      "itemId": "et_halo_valkyrie",
      "name": "Vầng Hào Quang Valkyrie",
      "category": "Mũ & Vương Miện 3D",
      "icon": "assets/icons/et_halo_valkyrie.png",
      "amount": 1,
      "buyable": true,
      "buyVault": 8200.0,
      "buyCoins": 22,
      "sellVault": 2200.0
    },
    {
      "key": "crown_starlight",
      "itemId": "et_crown_starlight",
      "name": "Vương Miện Tinh Tú",
      "category": "Mũ & Vương Miện 3D",
      "icon": "assets/icons/et_crown_starlight.png",
      "amount": 1,
      "buyable": true,
      "buyVault": 8800.0,
      "buyCoins": 24,
      "sellVault": 2350.0
    },
    {
      "key": "crown_overlord",
      "itemId": "et_crown_overlord",
      "name": "Vương Miện Chúa Tể Vô Tận",
      "category": "Mũ & Vương Miện 3D",
      "icon": "assets/icons/et_crown_overlord.png",
      "amount": 1,
      "buyable": true,
      "buyVault": 15000.0,
      "buyCoins": 45,
      "sellVault": 4000.0
    },
    {
      "key": "hat_demon_horns",
      "itemId": "et_hat_demon_horns",
      "name": "Sừng Ác Quỷ Vô Tận",
      "category": "Mũ & Vương Miện 3D",
      "icon": "assets/icons/et_hat_demon_horns.png",
      "amount": 1,
      "buyable": true,
      "buyVault": 9500.0,
      "buyCoins": 26,
      "sellVault": 2500.0
    },
    {
      "key": "hat_witch",
      "itemId": "et_hat_witch",
      "name": "Mũ Phù Thủy Hắc Ám",
      "category": "Mũ & Vương Miện 3D",
      "icon": "assets/icons/et_hat_witch.png",
      "amount": 1,
      "buyable": true,
      "buyVault": 5200.0,
      "buyCoins": 14,
      "sellVault": 1400.0
    },
    {
      "key": "hat_chef",
      "itemId": "et_hat_chef",
      "name": "Mũ Đầu Bếp Hoàng Gia",
      "category": "Mũ & Vương Miện 3D",
      "icon": "assets/icons/et_hat_chef.png",
      "amount": 1,
      "buyable": true,
      "buyVault": 2800.0,
      "buyCoins": 8,
      "sellVault": 750.0
    },
    {
      "key": "boss_sell_upgrade_stone",
      "itemId": "et_upgrade_stone",
      "name": "Đá Tinh Luyện Dị Giới",
      "category": "Thu Mua Đồ Boss",
      "icon": "assets/icons/et_upgrade_stone.png",
      "amount": 1,
      "buyable": false,
      "buyVault": 0.0,
      "buyCoins": 0,
      "sellVault": 450.0
    },
    {
      "key": "boss_sell_blade_origin",
      "itemId": "et_blade_origin",
      "name": "Kiếm Khởi Nguyên Lữ Khách",
      "category": "Thu Mua Đồ Boss",
      "icon": "assets/icons/et_blade_origin.png",
      "amount": 1,
      "buyable": false,
      "buyVault": 0.0,
      "buyCoins": 0,
      "sellVault": 650.0
    },
    {
      "key": "boss_sell_blade_twilight",
      "itemId": "et_blade_twilight",
      "name": "Kiếm Huyết Nguyệt Mộ Quang",
      "category": "Thu Mua Đồ Boss",
      "icon": "assets/icons/et_blade_twilight.png",
      "amount": 1,
      "buyable": false,
      "buyVault": 0.0,
      "buyCoins": 0,
      "sellVault": 950.0
    },
    {
      "key": "boss_sell_staff_lich",
      "itemId": "et_staff_lich",
      "name": "Quyền Trượng Bất Tử",
      "category": "Thu Mua Đồ Boss",
      "icon": "assets/icons/et_staff_lich.png",
      "amount": 1,
      "buyable": false,
      "buyVault": 0.0,
      "buyCoins": 0,
      "sellVault": 1100.0
    },
    {
      "key": "boss_sell_dagger_shadow",
      "itemId": "et_dagger_shadow",
      "name": "Đoản Đao Hắc Ám",
      "category": "Thu Mua Đồ Boss",
      "icon": "assets/icons/et_dagger_shadow.png",
      "amount": 1,
      "buyable": false,
      "buyVault": 0.0,
      "buyCoins": 0,
      "sellVault": 1400.0
    },
    {
      "key": "boss_sell_shield_medusa",
      "itemId": "et_shield_medusa",
      "name": "Khiên Hóa Đá Medusa",
      "category": "Thu Mua Đồ Boss",
      "icon": "assets/icons/et_shield_medusa.png",
      "amount": 1,
      "buyable": false,
      "buyVault": 0.0,
      "buyCoins": 0,
      "sellVault": 1600.0
    },
    {
      "key": "boss_sell_scythe_reaper",
      "itemId": "et_scythe_reaper",
      "name": "Lưỡi Hái Tử Thần Hel",
      "category": "Thu Mua Đồ Boss",
      "icon": "assets/icons/et_scythe_reaper.png",
      "amount": 1,
      "buyable": false,
      "buyVault": 0.0,
      "buyCoins": 0,
      "sellVault": 1850.0
    },
    {
      "key": "boss_sell_trident_aegir",
      "itemId": "et_trident_aegir",
      "name": "Đinh Ba Hải Thần Aegir",
      "category": "Thu Mua Đồ Boss",
      "icon": "assets/icons/et_trident_aegir.png",
      "amount": 1,
      "buyable": false,
      "buyVault": 0.0,
      "buyCoins": 0,
      "sellVault": 2100.0
    },
    {
      "key": "boss_sell_spear_valkyrie",
      "itemId": "et_spear_valkyrie",
      "name": "Thương Thần Valkyrie",
      "category": "Thu Mua Đồ Boss",
      "icon": "assets/icons/et_spear_valkyrie.png",
      "amount": 1,
      "buyable": false,
      "buyVault": 0.0,
      "buyCoins": 0,
      "sellVault": 2400.0
    },
    {
      "key": "boss_sell_greatsword_surtr",
      "itemId": "et_greatsword_surtr",
      "name": "Hỏa Kiếm Surtr Luyện Ngục",
      "category": "Thu Mua Đồ Boss",
      "icon": "assets/icons/et_greatsword_surtr.png",
      "amount": 1,
      "buyable": false,
      "buyVault": 0.0,
      "buyCoins": 0,
      "sellVault": 2800.0
    },
    {
      "key": "boss_sell_shield_aether",
      "itemId": "et_shield_aether",
      "name": "Khiên Thánh Thiên Cảnh",
      "category": "Thu Mua Đồ Boss",
      "icon": "assets/icons/et_shield_aether.png",
      "amount": 1,
      "buyable": false,
      "buyVault": 0.0,
      "buyCoins": 0,
      "sellVault": 3000.0
    },
    {
      "key": "boss_sell_hammer_mjolnir",
      "itemId": "et_hammer_mjolnir",
      "name": "Thần Chùy Mjolnir",
      "category": "Thu Mua Đồ Boss",
      "icon": "assets/icons/et_hammer_mjolnir.png",
      "amount": 1,
      "buyable": false,
      "buyVault": 0.0,
      "buyCoins": 0,
      "sellVault": 3500.0
    },
    {
      "key": "boss_sell_greatsword_endless",
      "itemId": "et_greatsword_endless",
      "name": "Đại Kiếm Vô Tận Lữ Khách",
      "category": "Thu Mua Đồ Boss",
      "icon": "assets/icons/et_greatsword_endless.png",
      "amount": 1,
      "buyable": false,
      "buyVault": 0.0,
      "buyCoins": 0,
      "sellVault": 4500.0
    }
  ],
  "mechanics": {
    "combat": {
      "combo": [
        {
          "step": "Đòn 1",
          "multiplier": "100%",
          "desc": "Chém thường kèm hiệu ứng quét kiếm (khi thanh hồi chiêu ≥ 75%, trong cửa sổ 2.6 giây)."
        },
        {
          "step": "Đòn 2",
          "multiplier": "115%",
          "desc": "Chí mạng mạnh mẽ (+15% ST + âm thanh Strong Attack + tia Crit)."
        },
        {
          "step": "Đòn 3 (Kết liễu)",
          "multiplier": "135% + 60% AOE",
          "desc": "Bùng nổ AOE bán kính 3.2 block quét 60% sát thương sang mọi quái xung quanh (không đánh trúng Pet/đồng đội)."
        }
      ],
      "parry": {
        "window": "≤ 1.0 giây đầu tiên sau khi giơ khiên đỡ đòn",
        "damageReduction": "Giảm 85% sát thương nhận vào (chỉ chịu 15%)",
        "manaGain": "+10 / +15 / +20 Mana tùy loại khiên",
        "shields": [
          {
            "name": "Khiên Thường (Vanilla)",
            "reflect": "3.0 ST",
            "bonus": "Hồi +10 Mana & hất văng kẻ địch"
          },
          {
            "name": "Khiên Hóa Đá Medusa",
            "reflect": "4.0 ST",
            "bonus": "Hồi +15 Mana & hóa đá Chậm III trong 1.5s"
          },
          {
            "name": "Khiên Thánh Thiên Cảnh",
            "reflect": "6.0 ST",
            "bonus": "Hồi +20 Mana & phản sát thương cao nhất"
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
        "bonusMeleeDmg": 4.0,
        "bonusSpellPct": 4
      },
      {
        "targetLevel": 2,
        "stones": 1,
        "vault": 600,
        "coins": 0,
        "chancePct": 100,
        "bonusMeleeDmg": 8.0,
        "bonusSpellPct": 8
      },
      {
        "targetLevel": 3,
        "stones": 2,
        "vault": 900,
        "coins": 0,
        "chancePct": 90,
        "bonusMeleeDmg": 12.0,
        "bonusSpellPct": 12
      },
      {
        "targetLevel": 4,
        "stones": 3,
        "vault": 1200,
        "coins": 0,
        "chancePct": 80,
        "bonusMeleeDmg": 16.0,
        "bonusSpellPct": 16
      },
      {
        "targetLevel": 5,
        "stones": 4,
        "vault": 1500,
        "coins": 0,
        "chancePct": 70,
        "bonusMeleeDmg": 20.0,
        "bonusSpellPct": 20
      },
      {
        "targetLevel": 6,
        "stones": 6,
        "vault": 1800,
        "coins": 2,
        "chancePct": 60,
        "bonusMeleeDmg": 24.0,
        "bonusSpellPct": 24
      },
      {
        "targetLevel": 7,
        "stones": 8,
        "vault": 2100,
        "coins": 3,
        "chancePct": 50,
        "bonusMeleeDmg": 28.0,
        "bonusSpellPct": 28
      },
      {
        "targetLevel": 8,
        "stones": 10,
        "vault": 2400,
        "coins": 4,
        "chancePct": 40,
        "bonusMeleeDmg": 32.0,
        "bonusSpellPct": 32
      },
      {
        "targetLevel": 9,
        "stones": 14,
        "vault": 2700,
        "coins": 5,
        "chancePct": 30,
        "bonusMeleeDmg": 36.0,
        "bonusSpellPct": 36
      },
      {
        "targetLevel": 10,
        "stones": 20,
        "vault": 3000,
        "coins": 6,
        "chancePct": 25,
        "bonusMeleeDmg": 40.0,
        "bonusSpellPct": 40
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
            "name": "Cà Rốt",
            "icon": "",
            "amount": 2
          },
          {
            "itemId": "POTATO",
            "name": "Khoai Tây",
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
            "name": "Lúa Mì",
            "icon": "",
            "amount": 3
          },
          {
            "itemId": "SUGAR",
            "name": "Đường",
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
            "name": "Thịt Bò Nướng",
            "icon": "",
            "amount": 2
          },
          {
            "itemId": "BLAZE_POWDER",
            "name": "Bột Quỷ Lửa",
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
        "Mỗi Pet sở hữu thanh Máu thực (❤ hiện trên đầu) tăng dần từ Lv.1 đến Lv.5.",
        "Chủ nhân miễn nhiễm đánh nhầm Pet (Friendly-fire chặn 100%), Pet tự hồi nhẹ 0.5 HP/s khi ngoài giao tranh 6s.",
        "Nếu Pet bị Boss/Quái đánh hết máu, phải chờ 120 giây hồi sinh mới gọi lại được."
      ]
    },
    "fishing": {
      "rates": [
        {
          "itemId": "et_star_fish",
          "name": "Cá Ánh Sao (1.2–5.8 kg · Hiếm)",
          "icon": "assets/icons/et_star_fish.png",
          "chance": "22% gốc (+tối đa 60%)",
          "condition": "Mọi vùng nước · +10 Mana khi câu trúng · Mua/bán tại /et shop"
        },
        {
          "itemId": "et_twilight_carp",
          "name": "Cá Chép Mộ Quang (3.5–12.0 kg · Sử Thi)",
          "icon": "assets/icons/et_twilight_carp.png",
          "chance": "15% gốc (×1.5 ban đêm)",
          "condition": "Thưởng ngay +15 Mana & +40 Vault · Bán giá cao $160 ở /et shop"
        },
        {
          "itemId": "et_abyss_chest",
          "name": "Rương Kho Báu Vực Sâu (Huyền Thoại)",
          "icon": "assets/icons/et_abyss_chest.png",
          "chance": "8% gốc (+tối đa 60%)",
          "condition": "Biển/Deep/Y < 55/Nether/The End (hoặc Chuỗi câu ≥ 6 ở mọi vùng nước) · +25 Mana"
        },
        {
          "itemId": "et_herb_vital",
          "name": "Chuỗi Câu & Phần Thưởng Phụ",
          "icon": "assets/icons/et_herb_vital.png",
          "chance": "Chuỗi ×3/×5/×8 (+10%/+20%/+30%) + Trời Mưa (+15%) + May Mắn (+5%/cấp)",
          "condition": "Trời mưa hoặc Chuỗi ≥ 3 cắn câu nhanh hơn 20%; câu trượt/thường có cơ hội rớt Thảo Dược (10%) hoặc +1 Xu Lữ Khách (8%)"
        }
      ],
      "abyssChestLoot": "Chuột phải mở Rương Kho Báu Vực Sâu nhận ngay: 2–5 Xu Lữ Khách + 1–2x Đá Tinh Luyện / Linh Dịch Mana / Cá Ánh Sao / Bản Đồ Du Hành Thủ Lĩnh + 25% cơ hội rơi thẳng 1 Phụ Kiện Curios hiếm!"
    },
    "utilities": [
      {
        "name": "Ba Lô Vô Tận (9 → 54 Ô)",
        "cmd": "/et bp",
        "icon": "assets/icons/et_backpack.png",
        "desc": "Mặc định 9 ô; mua thêm Ba Lô tại Shop rồi chuột phải để nâng +9 ô mỗi lần tới tối đa 54 ô, Linh Hồn Gắn Kết."
      },
      {
        "name": "Đá Dịch Chuyển Waystones (2 → 12 Ô)",
        "cmd": "/et ws",
        "icon": "assets/icons/et_waystone_scroll.png",
        "desc": "Mặc định 2 điểm; dùng thêm Cuộn Đá Dịch Chuyển để mở +2 ô tới tối đa 12 điểm, mỗi lần dịch chuyển tốn 20 Mana (Cooldown 15s)."
      },
      {
        "name": "Thanh Mana Gọn Đẹp",
        "cmd": "/et hud",
        "icon": "assets/icons/et_mana_elixir.png",
        "desc": "100 Mana gốc (lên tới 210+ với Phụ Kiện), hồi 4.5 Mana/giây mặc định, thanh ActionBar 8 vạch nhỏ gọn."
      },
      {
        "name": "Thông Báo Vùng Biome",
        "cmd": "/et regiontitle",
        "icon": "assets/icons/et_handbook.png",
        "desc": "Hiển thị chữ nhỏ (Subtitle) duy nhất 1 lần khi khám phá mỗi Biome mới."
      },
      {
        "name": "Shop 2: Chợ Người Chơi (P2P)",
        "cmd": "/et market · /et sell <giá>",
        "icon": "assets/icons/et_abyss_chest.png",
        "desc": "Sàn giao dịch Vault trực tiếp giữa người chơi: tự đăng bán vật phẩm (tối đa 8 tin), hỗ trợ trả tiền tự động khi offline & gỡ tin hoàn trả."
      }
    ]
  },
  "datapackWikis": {
    "stellarity": {
      "id": "stellarity",
      "name": "Stellarity (v6.0.1)",
      "subtitle": "Đại Tu Toàn Bộ Chiều Không Gian The End — Phong Cách Huyền Ảo",
      "sourceName": "Prismatic Shards Wiki (wiki.gg)",
      "sourceUrl": "https://prismaticshards.wiki.gg/wiki/Stellarity",
      "media": {
        "logo": "assets/media/logo_stellarity.png",
        "hero": "assets/media/stellarity_central.jpg",
        "gallery": [
          {
            "src": "assets/media/stellarity_central.jpg",
            "caption": "Đảo Trung Tâm The End (Central Island)"
          },
          {
            "src": "assets/media/stellarity_dragon.jpg",
            "caption": "Rồng Ender Rework (Dragon's Den)"
          },
          {
            "src": "assets/media/stellarity_altar.jpg",
            "caption": "Bàn Thờ Nguyền Rủa (Altar of the Accursed)"
          },
          {
            "src": "assets/media/stellarity_structures.jpg",
            "caption": "Công Trình & Đền Tháp The End Mới"
          }
        ]
      },
      "infobox": {
        "Phiên bản trong Server": "6.0.1 (đã vá lỗi triệu hồi Rồng)",
        "Chiều không gian": "The End",
        "Số Biome tùy chỉnh": "24 quần xã (chia 4 nhóm)",
        "Công trình chính": "7 loại công trình & điểm khám phá",
        "Boss chính": "Ender Dragon (Rework), Empress of Light, Shulking",
        "Cơ chế đặc trưng": "Altar of the Accursed, Void Fishing, Cauldron Crafting",
        "Phù phép mới": "8 Enchantment",
        "Gói hình ảnh": "Stellarity-6.0.1-RP.zip (bắt buộc khi vào The End)"
      },
      "overview": "Stellarity biến The End từ vùng đất trống trải vanilla thành một thế giới huyền ảo đa tầng rực rỡ sắc màu với hơn 24 quần xã sinh học, nhiều lớp đảo bay, Bàn Thờ chế tạo không GUI, câu cá giữa Hư Vô và những trận đấu Boss kịch tính lấy cảm hứng từ Terraria.",
      "biomeGroups": {
        "Frozen (Vùng Băng Giá)": [
          {
            "id": "stellarity:flesh_tundra",
            "name": "Flesh Tundra"
          },
          {
            "id": "stellarity:frosted_hills",
            "name": "Frosted Hills"
          },
          {
            "id": "stellarity:frosted_valley",
            "name": "Frosted Valley"
          },
          {
            "id": "stellarity:frozen_marsh",
            "name": "Frozen Marsh"
          },
          {
            "id": "stellarity:frozen_shrubland",
            "name": "Frozen Shrubland"
          },
          {
            "id": "stellarity:frozen_spikes",
            "name": "Frozen Spikes"
          },
          {
            "id": "stellarity:hallowed_tundra",
            "name": "Hallowed Tundra"
          }
        ],
        "Forests (Rừng Dị Giới)": [
          {
            "id": "stellarity:amethyst_forest",
            "name": "Amethyst Forest"
          },
          {
            "id": "stellarity:prismarine_forest",
            "name": "Prismarine Forest"
          },
          {
            "id": "stellarity:sculk_growth",
            "name": "Sculk Growth"
          },
          {
            "id": "stellarity:the_hallow",
            "name": "The Hallow"
          },
          {
            "id": "stellarity:warped_marsh",
            "name": "Warped Marsh"
          }
        ],
        "Fields & Dunes (Đồng Bằng & Cồn Cát)": [
          {
            "id": "stellarity:blazing_dunes",
            "name": "Blazing Dunes"
          },
          {
            "id": "stellarity:end_shrubland",
            "name": "End Shrubland"
          },
          {
            "id": "stellarity:end_wilds",
            "name": "End Wilds"
          },
          {
            "id": "stellarity:endless_dunes",
            "name": "Endless Dunes"
          },
          {
            "id": "stellarity:fiery_hills",
            "name": "Fiery Hills"
          },
          {
            "id": "stellarity:prismatic_dunes",
            "name": "Prismatic Dunes"
          }
        ],
        "Barrens & Special (Vùng Hoang & Đấu Trường)": [
          {
            "id": "stellarity:ashfall_deltas",
            "name": "Ashfall Deltas"
          },
          {
            "id": "stellarity:crystal_crags",
            "name": "Crystal Crags"
          },
          {
            "id": "stellarity:dragons_den",
            "name": "Dragons Den"
          },
          {
            "id": "stellarity:ender_wastes",
            "name": "Ender Wastes"
          },
          {
            "id": "stellarity:the_nest",
            "name": "The Nest"
          },
          {
            "id": "stellarity:the_void",
            "name": "The Void"
          }
        ]
      },
      "bosses": [
        {
          "name": "Ender Dragon (Dragon's Den Rework)",
          "location": "Đảo trung tâm The End — Dragon's Den (0, 61, 0)",
          "desc": "Phiên bản Rồng Ender đại tu: mặc định 500 HP, có giáp tự nhiên (8 Armor), bất tử khi 10 trụ Hắc Diện Thạch vẫn còn End Crystal, và tung nhiều chiêu thức mới (Shulker Bullet, Ball of Blight, Chainfire).",
          "howToSummon": "Trên Bàn Thờ 13×13 tại tâm (0, 61, 0), lấy 4 End Crystal từ rương ở (7, 60, 0) và đặt lên 4 trụ Bedrock phát sáng cách tâm đúng ±4 block: Đông (4,62,0), Tây (-4,62,0), Nam (0,62,4), Bắc (0,62,-4).",
          "drops": [
            "Dragon Egg (lần đầu)",
            "Dragon's Eye (nguyên liệu Altar)",
            "Kích hoạt Altar of the Accursed & tối đa 20 End Gateway"
          ]
        },
        {
          "name": "Empress of Light (Nữ Hoàng Ánh Sáng)",
          "location": "Chapel of Light (Thánh Đường Ánh Sáng)",
          "desc": "Boss lấy cảm hứng từ Terraria với 3 dạng chiến đấu theo thời gian: Ban Đêm (Nighttime), Ban Ngày (Daytime — cực khó & sát thương chí mạng) và Radiant.",
          "howToSummon": "Tìm cấu trúc Chapel of Light ngoài các đảo End xa để khai chiến qua nghi thức Prismatic.",
          "drops": [
            "Ban ngày: Kaleidoscope, Fluffy Hammer of Justice, Radiant Jewel, Empress Wings",
            "Ban đêm: Prismember, Prismatic Punch, Starstruck Shield, Prismatic Pearl, Soaring Insignia"
          ]
        },
        {
          "name": "Shulking & Sinh Vật Voided",
          "location": "End City & các quần xã The End",
          "desc": "Các biến thể quái 'Voided' mạnh hơn cùng cơ chế Shulker & End City được cân bằng lại, bảo vệ kho báu Enderite và sách phép.",
          "howToSummon": "Xuất hiện tự nhiên tại các khu vực nguy hiểm & End City.",
          "drops": [
            "Vật liệu Enderite, Shulker Shells, vũ khí & sách phép End"
          ]
        }
      ],
      "mechanics": [
        {
          "name": "Altar of the Accursed (Bàn Thờ Nguyên Rủa)",
          "desc": "Thức tỉnh trên đảo trung tâm ngay sau khi đánh bại Ender Dragon lần đầu. Không có GUI — bạn chế tạo bằng cách ném trực tiếp đúng tổ hợp nguyên liệu lên mặt bàn thờ! Tra cứu công thức bằng sách Endonomicon."
        },
        {
          "name": "Void Fishing (Câu Cá Giữa Hư Vô)",
          "desc": "Chế tạo cần Fisher of Voids (hoặc cần câu phù phép), ném phao xuống khoảng không vô tận tại bất kỳ biome nào của The End (trừ Dragon's Den) để câu các loài cá đặc hữu theo từng vùng và kho báu."
        },
        {
          "name": "Cauldron Crafting (Chế Tạo Vạc)",
          "desc": "Một số nguyên liệu như Dragon's Breath pha loãng hoặc thuốc đặc biệt được chế bằng cách tương tác trực tiếp với Vạc (Cauldron)."
        }
      ],
      "enchantments": [
        {
          "id": "stellarity:ambush",
          "name": "Ambush",
          "enDesc": "Deals extra damage to mobs that aren't actively targetting you",
          "viDesc": "Gây thêm sát thương lên mục tiêu chưa nhắm vào bạn."
        },
        {
          "id": "stellarity:critical_strike",
          "name": "Critical Strike",
          "enDesc": "Chance to deal double damage",
          "viDesc": "Có tỷ lệ gây gấp đôi sát thương khi đánh trúng."
        },
        {
          "id": "stellarity:dune_speed",
          "name": "Dune Speed",
          "enDesc": "Increases movement speed on Sand",
          "viDesc": "Tăng mạnh tốc độ di chuyển trên Cát (Sand)."
        },
        {
          "id": "stellarity:levitation_shot",
          "name": "Levitation Shot",
          "enDesc": "Chance to shoot Levitation Arrows",
          "viDesc": "Mũi tên có tỷ lệ làm kẻ địch bay lơ lửng (Levitation)."
        },
        {
          "id": "stellarity:plated",
          "name": "Plated",
          "enDesc": "Increases defense, but slows down flight speed",
          "viDesc": "Tăng giáp khi mặc Elytra nhưng giảm nhẹ tốc độ bay."
        },
        {
          "id": "stellarity:soaring",
          "name": "Soaring",
          "enDesc": "Increases flight distance",
          "viDesc": "Tăng quãng đường lướt khi bay bằng Elytra."
        },
        {
          "id": "stellarity:void_shot",
          "name": "Void Shot",
          "enDesc": "Shots temporarily reduce enemy max HP",
          "viDesc": "Mũi tên tạm thời làm giảm Máu tối đa của mục tiêu."
        },
        {
          "id": "stellarity:void_strike",
          "name": "Void Strike",
          "enDesc": "Attacks temporarily reduce enemy max HP",
          "viDesc": "Đòn đánh cận chiến tạm thời làm giảm Máu tối đa của mục tiêu."
        }
      ],
      "structures": [
        {
          "name": "Dragon's Den (Đấu Trường Rồng)",
          "desc": "Hòn đảo trung tâm được đại tu với các trụ đá cao, obsidian & Bàn Thờ 13×13 ở (0, 61, 0)."
        },
        {
          "name": "Altar of the Accursed (Bàn Thờ Nguyên Rủa)",
          "desc": "Mở khóa ngay cạnh cổng sau khi hạ Ender Dragon — ném nguyên liệu lên bàn thờ để chế tạo đồ cuối."
        },
        {
          "name": "Chapel of Light (Thánh Đường Ánh Sáng)",
          "desc": "Công trình rực rỡ nơi triệu hồi & chiến đấu với Boss Empress of Light."
        },
        {
          "name": "Stronghold Overhaul",
          "desc": "Thành trì tìm End Portal được làm lại quy mô lớn với nhiều Illager và phòng Sculk Lab."
        },
        {
          "name": "End City & End Village",
          "desc": "Thành phố End mở rộng và Làng dân cư The End với rương kho báu & dân làng đặc biệt."
        },
        {
          "name": "Floating Treasure & Return Gateway",
          "desc": "Kho báu bay trên bầu trời End và các cổng Return Gateway quay về an toàn."
        },
        {
          "name": "Fishing Hut, Campsite, Fossil & Shipwreck",
          "desc": "Các điểm dừng chân câu cá Hư Vô, trại thám hiểm và tàu đắm vùng End."
        }
      ],
      "featuredItems": [
        {
          "id": "kaleidoscope",
          "name": "Kaleidoscope",
          "category": "Vũ Khí Boss",
          "icon": "assets/stellarity/kaleidoscope.png",
          "desc": "Roi ánh sáng đa sắc rơi từ Empress of Light (Ban ngày), tầm đánh xa và tỏa hạt cầu vồng."
        },
        {
          "id": "fluffy_hammer",
          "name": "Fluffy Hammer Of Justice",
          "category": "Vũ Khí Boss",
          "icon": "assets/stellarity/fluffy_hammer.png",
          "desc": "Búa Thánh Phán Quyết rơi từ Empress of Light (Ban ngày), giáng đòn AOE cực mạnh."
        },
        {
          "id": "prismember",
          "name": "Prismember",
          "category": "Vũ Khí Boss",
          "icon": "assets/stellarity/prismember.png",
          "desc": "Kiếm ánh sáng lăng kính từ Empress of Light (Ban đêm)."
        },
        {
          "id": "prismatic_punch",
          "name": "Prismatic Punch",
          "category": "Vũ Khí Boss",
          "icon": "assets/stellarity/prismatic_punch.png",
          "desc": "Vũ khí đấm ánh sáng từ Empress of Light."
        },
        {
          "id": "dragonblade",
          "name": "Dragonblade",
          "category": "Kiếm Hắc Long",
          "icon": "assets/stellarity/dragonblade.png",
          "desc": "Thánh kiếm rồng rèn qua Altar of the Accursed, tích năng lượng Dragonblade."
        },
        {
          "id": "call_of_the_void",
          "name": "Call of The Void",
          "category": "Cung Hư Vô",
          "icon": "assets/stellarity/call_of_the_void.png",
          "desc": "Cung bắn mảnh đạn Hư Vô xuyên phá mạnh mẽ."
        },
        {
          "id": "clockwork_crossbow",
          "name": "Clockwork Crossbow",
          "category": "Nỏ Cơ Khí",
          "icon": "assets/stellarity/clockwork_crossbow.png",
          "desc": "Nỏ bắn liên hoàn tốc độ cao tìm thấy tại các công trình End."
        },
        {
          "id": "chorus_dagger",
          "name": "Chorus Dagger",
          "category": "Đoản Đao",
          "icon": "assets/stellarity/chorus_dagger.png",
          "desc": "Đoản đao Chorus tấn công chớp nhoáng."
        },
        {
          "id": "tamaris",
          "name": "Tamaris",
          "category": "Vũ Khí End",
          "icon": "assets/stellarity/tamaris.png",
          "desc": "Vũ khí kết liễu mục tiêu thấp máu trong Stellarity."
        },
        {
          "id": "hallowed_repeater",
          "name": "Hallowed Repeater",
          "category": "Nỏ Thánh",
          "icon": "assets/stellarity/hallowed_repeater.png",
          "desc": "Nỏ bắn tên & pháo hoa của bộ trang bị Hallowed."
        },
        {
          "id": "book_of_light",
          "name": "Book of Light",
          "category": "Sách Phép",
          "icon": "assets/stellarity/book_of_light.png",
          "desc": "Tạo vòng hào quang Thánh Quang buff đồng minh trong phạm vi 7 block."
        },
        {
          "id": "book_of_conveyance",
          "name": "Book of Conveyance",
          "category": "Sách Phép",
          "icon": "assets/stellarity/book_of_conveyance.png",
          "desc": "Sách dịch chuyển & điều hướng không gian End."
        },
        {
          "id": "book_of_jinx",
          "name": "Book of Jinx",
          "category": "Sách Phép",
          "icon": "assets/stellarity/book_of_jinx.png",
          "desc": "Gieo lời nguyền Jinx làm suy yếu kẻ địch."
        },
        {
          "id": "book_of_obstruct",
          "name": "Book of Obstruct",
          "category": "Sách Phép",
          "icon": "assets/stellarity/book_of_obstruct.png",
          "desc": "Dựng chướng ngại vật ngăn chặn đòn tấn công."
        },
        {
          "id": "book_of_return",
          "name": "Book of Return",
          "category": "Sách Phép",
          "icon": "assets/stellarity/book_of_return.png",
          "desc": "Dịch chuyển tức thời về điểm hồi sinh cá nhân."
        },
        {
          "id": "book_of_updraft",
          "name": "Book of Updraft",
          "category": "Sách Phép",
          "icon": "assets/stellarity/book_of_updraft.png",
          "desc": "Tạo luồng gió đẩy bản thân vút lên bầu trời."
        },
        {
          "id": "empress_wings",
          "name": "Empress Wings",
          "category": "Đôi Cánh Elytra",
          "icon": "assets/stellarity/empress_wings.png",
          "desc": "Cánh Empress of Light rực rỡ ánh sáng."
        },
        {
          "id": "dragon_wings",
          "name": "Dragon Wings",
          "category": "Đôi Cánh Elytra",
          "icon": "assets/stellarity/dragon_wings.png",
          "desc": "Cánh Rồng Ender cho phép bay lượn bền bỉ."
        },
        {
          "id": "phantom_wings",
          "name": "Phantom Wings",
          "category": "Đôi Cánh Elytra",
          "icon": "assets/stellarity/phantom_wings.png",
          "desc": "Cánh Bóng Ma nhẹ nhàng xuyên màn đêm."
        },
        {
          "id": "champion_chestplate",
          "name": "Champion Chestplate",
          "category": "Giáp Champion",
          "icon": "assets/stellarity/champion_chestplate.png",
          "desc": "Bộ giáp chiến binh đỉnh cao rèn tại Altar of the Accursed."
        },
        {
          "id": "hallowed_chestplate",
          "name": "Hallowed Chestplate",
          "category": "Giáp Hallowed",
          "icon": "assets/stellarity/hallowed_chestplate.png",
          "desc": "Bộ giáp Thánh Quang (Hallowed) chế tạo từ Hallowed Ingot."
        },
        {
          "id": "floral_chestplate",
          "name": "Floral Chestplate",
          "category": "Giáp Floral",
          "icon": "assets/stellarity/floral_chestplate.png",
          "desc": "Bộ giáp hoa cỏ End mang sức mạnh tự nhiên."
        },
        {
          "id": "endonomicon",
          "name": "Endonomicon",
          "category": "Sách Công Thức",
          "icon": "assets/stellarity/endonomicon.png",
          "desc": "Cẩm nang ghi chép toàn bộ công thức Altar of the Accursed."
        },
        {
          "id": "fisher_of_voids",
          "name": "Fisher of Voids",
          "category": "Cần Câu Hư Vô",
          "icon": "assets/stellarity/fisher_of_voids.png",
          "desc": "Cần câu chuyên dụng cho tính năng Void Fishing trên khoảng không The End."
        },
        {
          "id": "prismatic_pearl",
          "name": "Prismatic Pearl",
          "category": "Ngọc Lăng Kính",
          "icon": "assets/stellarity/prismatic_pearl.png",
          "desc": "Ngọc dịch chuyển tái sử dụng rơi từ Empress of Light."
        },
        {
          "id": "dragons_eye",
          "name": "Dragons Eye",
          "category": "Nguyên Liệu Boss",
          "icon": "assets/stellarity/dragons_eye.png",
          "desc": "Mắt Rồng rơi từ Ender Dragon dùng mở khóa công thức Altar."
        },
        {
          "id": "enderite_shard",
          "name": "Enderite Shard",
          "category": "Khoáng Sản End",
          "icon": "assets/stellarity/enderite_shard.png",
          "desc": "Mảnh Enderite quý hiếm nâng cấp trang bị cấp tối thượng."
        },
        {
          "id": "amethyst_budfish",
          "name": "Amethyst Budfish",
          "category": "Cá Hư Vô",
          "icon": "assets/stellarity/amethyst_budfish.png",
          "desc": "Câu được bằng Void Fishing tại Amethyst Forest."
        },
        {
          "id": "crystal_heartfish",
          "name": "Crystal Heartfish",
          "category": "Cá Hư Vô",
          "icon": "assets/stellarity/crystal_heartfish.png",
          "desc": "Loài cá pha lê hồi phục đặc biệt khi câu ở The End."
        },
        {
          "id": "flarefin_koi",
          "name": "Flarefin Koi",
          "category": "Cá Hư Vô",
          "icon": "assets/stellarity/flarefin_koi.png",
          "desc": "Cá Koi lửa sinh sống tại vùng Blazing Dunes / Ashfall."
        },
        {
          "id": "prismatic_sushi",
          "name": "Prismatic Sushi",
          "category": "Ẩm Thực End",
          "icon": "assets/stellarity/prismatic_sushi.png",
          "desc": "Món ăn cao cấp chế biến từ cá Void Fishing."
        }
      ]
    },
    "incendium": {
      "id": "incendium",
      "name": "Incendium (Legacy v5.5.4)",
      "subtitle": "Đại Tu Toàn Bộ Chiều Không Gian Địa Ngục (The Nether)",
      "sourceName": "Stardust Labs Official Wiki (Miraheze)",
      "sourceUrl": "https://stardustlabs.miraheze.org/wiki/Incendium",
      "media": {
        "logo": "assets/media/logo_incendium.png",
        "hero": "assets/media/incendium_1.jpg",
        "gallery": [
          {
            "src": "assets/media/incendium_1.jpg",
            "caption": "Siêu Pháo Đài Forbidden Castle (Ash Barrens)"
          },
          {
            "src": "assets/media/incendium_2.jpg",
            "caption": "Địa Hình & Quần Xã 3D Tại The Nether"
          },
          {
            "src": "assets/media/incendium_3.jpg",
            "caption": "Cảnh Quan Địa Ngục Mở Rộng (Incendium)"
          }
        ]
      },
      "infobox": {
        "Nhà phát triển": "Stardust Labs",
        "Chiều không gian": "The Nether (trần cao tới 192 block)",
        "Quần xã mới": "8 Biome 3D đặc thù",
        "Công trình chính": "9 Cấu trúc đại tu & pháo đài",
        "Trùm Cuối": "Hovering Inferno (triệu hồi tại Infernal Altar)",
        "Phù phép mới": "Poison Protection (Chống Độc)"
      },
      "overview": "Incendium nâng trần Nether lên 192 block, bổ sung 8 hệ sinh thái 3D hùng vĩ cùng 9 công trình khổng lồ chứa đầy cạm bẫy, trang bị huyền thoại và Trùm Cuối Hovering Inferno.",
      "biomes": [
        {
          "id": "incendium:ash_barrens",
          "name": "Ash Barrens",
          "desc": "Vùng tro tàn xám xịt — nơi tọa lạc siêu pháo đài Forbidden Castle."
        },
        {
          "id": "incendium:infernal_dunes",
          "name": "Infernal Dunes",
          "desc": "Đồi cát địa ngục dốc đứng — nơi tìm Infernal Altar để gọi Trùm Cuối Hovering Inferno."
        },
        {
          "id": "incendium:inverted_forest",
          "name": "Inverted Forest",
          "desc": "Khu rừng kỳ dị với những thân cây mọc ngược độc đáo."
        },
        {
          "id": "incendium:quartz_flats",
          "name": "Quartz Flats",
          "desc": "Vùng thạch anh trắng chói lòa — nơi ẩn giấu thánh đường Sanctum."
        },
        {
          "id": "incendium:toxic_heap",
          "name": "Toxic Heap",
          "desc": "Bãi chất độc xanh rờn chứa đầy quái biến dị Slime độc & phóng xạ."
        },
        {
          "id": "incendium:volcanic_deltas",
          "name": "Volcanic Deltas",
          "desc": "Đồng bằng núi lửa phun trào dung nham và cột đá bazan khổng lồ."
        },
        {
          "id": "incendium:weeping_valley",
          "name": "Weeping Valley",
          "desc": "Thung lũng rễ khóc ma mị giăng kín bầu trời Nether."
        },
        {
          "id": "incendium:withered_forest",
          "name": "Withered Forest",
          "desc": "Khu rừng héo tàn với những vòm xương cá voi khổng lồ đầy Wither Skeleton."
        }
      ],
      "structures": [
        {
          "name": "Forbidden Castle",
          "biome": "Ash Barrens",
          "desc": "Một trong những pháo đài lớn và phức tạp nhất Minecraft — canh giữ bởi Piglin tinh nhuệ với phòng kho báu, phòng luyện thuốc & vũ khí huyền thoại."
        },
        {
          "name": "Sanctum",
          "biome": "Quartz Flats",
          "desc": "Nhà thờ đổ nát xây trên tàn tích Bastion, canh giữ bởi Illager & Illusioner. Có lời nguyền Mining Fatigue ngăn đập block buộc bạn phải chiến đấu trực diện!"
        },
        {
          "name": "Infernal Altar",
          "biome": "Infernal Dunes",
          "desc": "Bàn thờ triệu hồi Boss Hovering Inferno — ném 1 Nether Star lên bục Lectern ở tâm bàn thờ để khai chiến."
        },
        {
          "name": "Nether Reactor & Ruined Lab",
          "biome": "Nether / Toxic Heap",
          "desc": "Lò phản ứng cổ đại và phòng thí nghiệm hoang tàn chứa bộ giáp Hazmat Suit chống độc/bức xạ."
        },
        {
          "name": "Piglin Village, Pipeline, Quartz Kitchen & Abandoned Tower",
          "biome": "Đa quần xã",
          "desc": "Làng Piglin, đường ống magma, bếp thạch anh (nơi có Ghastling) và tháp canh bỏ hoang."
        }
      ],
      "boss": {
        "name": "The Hovering Inferno",
        "location": "Infernal Altar trong quần xã Infernal Dunes",
        "howToSummon": "Ném 1 Ngôi Sao Nether (Nether Star) lên bục đọc sách (Lectern) đặt giữa bàn thờ Infernal Altar.",
        "desc": "Trận đấu theo phong cách 'bullet-hell' với hàng loạt cơn mưa đạn lửa và giai đoạn 2 kịch tính.",
        "drops": [
          "Trailblazer (Cung bắn lửa huyền thoại) & chiến lợi phẩm hiếm"
        ]
      },
      "artifacts": [
        {
          "name": "Trailblazer",
          "source": "Rơi từ Boss Hovering Inferno",
          "desc": "Cây cung huyền thoại bắn ra luồng lửa địa ngục thiêu đốt diện rộng."
        },
        {
          "name": "Greatsword of Sacrifice",
          "source": "Forbidden Castle",
          "desc": "Đại kiếm sát thương cực đại đánh đổi bằng máu người sử dụng."
        },
        {
          "name": "Scarlet Dagger",
          "source": "Forbidden Castle",
          "desc": "Đoản đao tốc độ đánh siêu nhanh kèm khả năng hút huyết."
        },
        {
          "name": "Voltaic Trident & Blazing Hatchet",
          "source": "Forbidden Castle / Kho báu",
          "desc": "Đinh ba phóng sét điện từ và Rìu Lửa công phá mạnh mẽ."
        },
        {
          "name": "Daybreaker",
          "source": "Sanctum",
          "desc": "Thánh kiếm Netherite rực sáng giáng ánh sáng thiêu đốt kẻ thù."
        },
        {
          "name": "Firestorm, Ragnarok, Sentry's Wrath, Multiplex Crossbow",
          "source": "Rương Kho Báu Cấp Cao",
          "desc": "Bộ cung/nỏ đặc biệt với các cơ chế bắn liên hoàn & mưa tên."
        },
        {
          "name": "Hefty Pickaxe & Torch of Lunacy",
          "source": "Công cụ đặc biệt",
          "desc": "Cuốc Netherite siêu nặng đào cực nhanh và đuốc linh hồn tạo hiệu ứng kỳ bí."
        },
        {
          "name": "Hazmat Suit (4 món) & Necrotic/Prismatic/Radiation Shield",
          "source": "Ruined Lab / Nether Reactor",
          "desc": "Bộ đồ bảo hộ chống độc/hiệu ứng xấu cùng 3 loại khiên đặc biệt."
        }
      ]
    },
    "terralith": {
      "id": "terralith",
      "name": "Terralith (v2.6.5)",
      "subtitle": "Hơn 95 Quần Xã Mặt Đất & Hang Động Cho Overworld",
      "sourceName": "Stardust Labs Official Wiki (Miraheze)",
      "sourceUrl": "https://stardustlabs.miraheze.org/wiki/Terralith",
      "media": {
        "logo": "assets/media/logo_terralith.png",
        "hero": "assets/media/terralith_yellowstone.jpg",
        "gallery": [
          {
            "src": "assets/media/terralith_yellowstone.jpg",
            "caption": "Quần Xã Suối Khoáng Nóng Yellowstone"
          },
          {
            "src": "assets/media/terralith_volcano.jpg",
            "caption": "Đỉnh Núi Lửa Hùng Vĩ (Volcano)"
          },
          {
            "src": "assets/media/terralith_oasis.jpg",
            "caption": "Ốc Đảo Sa Mạc (Desert Oasis)"
          }
        ]
      },
      "infobox": {
        "Nhà phát triển": "Stardust Labs",
        "Chiều không gian": "Overworld",
        "Số Biome": "95 Biome (mặt đất & hang động)",
        "Cấu trúc": "29 cấu trúc hòa hợp vanilla",
        "Phong cách": "100% Block Vanilla — 0 xung đột với EndlessTraveler"
      },
      "overview": "Terralith tái tạo địa hình Overworld theo hướng chân thực lẫn kỳ ảo nhẹ (hẻm núi, vịnh hẹp, đảo bay Skylands, núi lửa, hang tinh thể, rừng anh đào/phong rực rỡ) nhưng vẫn chung sống hài hòa cùng các biome Vanilla.",
      "biomeGroups": {
        "Hẻm Núi & Đồi Đá (Canyons & Peaks)": [
          "Alpine Highlands",
          "Amethyst Canyon",
          "Arid Highlands",
          "Basalt Cliffs",
          "Bryce Canyon",
          "Caldera",
          "Desert Canyon",
          "Emerald Peaks",
          "Forested Highlands",
          "Frozen Cliffs",
          "Granite Cliffs",
          "Highlands",
          "Stony Spires",
          "Temperate Highlands",
          "Volcanic Crater",
          "Volcanic Peaks",
          "White Cliffs",
          "Yosemite Cliffs"
        ],
        "Rừng & Thung Lũng (Forests & Valleys)": [
          "Birch Taiga",
          "Cloud Forest",
          "Deep Warm Ocean",
          "Gravel Beach",
          "Haze Mountain",
          "Jungle Mountains",
          "Lavender Forest",
          "Lavender Valley",
          "Lush Valley",
          "Orchid Swamp",
          "Painted Mountains",
          "Red Oasis",
          "Rocky Jungle",
          "Rocky Mountains",
          "Sakura Grove",
          "Sakura Valley",
          "Scarlet Mountains",
          "Shield",
          "Shield Clearing",
          "Steppe",
          "Tropical Jungle",
          "Valley Clearing",
          "Warm River",
          "Windswept Spires",
          "Yellowstone",
          "Yosemite Lowlands"
        ],
        "Băng Tuyết & Lạnh (Frozen & Alpine)": [
          "Alpine Grove",
          "Glacial Chasm",
          "Ice Marsh",
          "Siberian Grove",
          "Siberian Taiga",
          "Snowy Badlands",
          "Snowy Cherry Grove",
          "Snowy Maple Forest",
          "Snowy Shield",
          "Wintry Forest",
          "Wintry Lowlands"
        ],
        "Sa Mạc & Thảo Nguyên (Arid & Savanna)": [
          "Ancient Sands",
          "Ashen Savanna",
          "Brushland",
          "Cold Shrubland",
          "Desert Oasis",
          "Desert Spires",
          "Fractured Savanna",
          "Gravel Desert",
          "Hot Shrubland",
          "Lush Desert",
          "Rocky Shrubland",
          "Sandstone Valley",
          "Savanna Badlands",
          "Savanna Slopes",
          "Shrubland",
          "Warped Mesa",
          "White Mesa"
        ],
        "Đảo & Kỳ Ảo (Islands & Sky)": [
          "Alpha Islands",
          "Alpha Islands Winter",
          "Amethyst Rainforest",
          "Blooming Plateau",
          "Blooming Valley",
          "Mirage Isles",
          "Moonlight Grove",
          "Moonlight Valley",
          "Skylands Autumn",
          "Skylands Spring",
          "Skylands Summer",
          "Skylands Winter"
        ],
        "Hang Động Ngầm (Caves)": [
          "Cave — Andesite Caves",
          "Cave — Deep Caves",
          "Cave — Diorite Caves",
          "Cave — Frostfire Caves",
          "Cave — Fungal Caves",
          "Cave — Granite Caves",
          "Cave — Infested Caves",
          "Cave — Mantle Caves",
          "Cave — Thermal Caves",
          "Cave — Tuff Caves",
          "Cave — Underground Jungle"
        ]
      },
      "structures": [
        {
          "name": "Fortified Village & Fortified Desert Village",
          "desc": "Làng có tường thành kiên cố, kho vũ khí và nhiều dân làng hơn."
        },
        {
          "name": "Mage Tower (4 Mùa) & Mage Complex",
          "desc": "Tháp Pháp Sư 4 mùa (Xuân/Hạ/Thu/Đông) và Khu Phức Hợp Pháp Sư chứa rương ma thuật."
        },
        {
          "name": "The Spire (Tháp Băng)",
          "desc": "Tháp băng khổng lồ chứa sách phù phép cao cấp (Mending...) nhưng được canh gác nghiêm ngặt."
        },
        {
          "name": "Underground Dungeon, Glacial Hut & Desert Outpost",
          "desc": "Hầm ngục dưới lòng đất, chòi tuyết và tiền đồn sa mạc."
        }
      ]
    },
    "dnt": {
      "id": "dnt",
      "name": "Dungeons and Taverns + 5 Overhauls",
      "subtitle": "Hơn 100 Hầm Ngục, Quán Rượu Thương Nhân & 5 Đại Công Trình Vanilla Làm Lại",
      "sourceName": "NovaWostra (Modrinth / Wiki)",
      "sourceUrl": "https://modrinth.com/datapack/dungeons-and-taverns",
      "media": {
        "logo": "assets/media/logo_dnt.png",
        "hero": "assets/media/dnt_taverns.jpg",
        "gallery": [
          {
            "src": "assets/media/dnt_taverns.jpg",
            "caption": "Quán Rượu Lữ Khách (Taverns — 12 Biến Thể Biome)"
          },
          {
            "src": "assets/media/dnt_firewatch.jpg",
            "caption": "Tháp Canh Rừng Rậm (Firewatch Towers)"
          },
          {
            "src": "assets/media/dnt_hideout.jpg",
            "caption": "Sào Huyệt Ngầm Illager (Illager Hideout)"
          },
          {
            "src": "assets/media/dnt_crypts.jpg",
            "caption": "Hầm Mộ Xác Sống (Undead Crypts)"
          }
        ]
      },
      "infobox": {
        "Tác giả": "NovaWostra",
        "Phạm vi": "Overworld, The Nether & The End",
        "Quán Rượu (Taverns)": "12 biến thể theo từng Biome",
        "Phù phép độc quyền": "14 Enchantments đặc biệt",
        "5 Gói Overhaul kèm theo": "Mansion, Monument, Nether Fortress, Pillager Outpost, Desert Temple"
      },
      "overview": "Dungeons and Taverns bổ sung hơn 100 hầm ngục và điểm nghỉ chân giữ nguyên chất liệu Minecraft Vanilla. Điểm nhấn là chuỗi Quán Rượu (Taverns) nơi Dân Làng Vẽ Bản Đồ (Cartographer) bán bản đồ chỉ đường tới các siêu hầm ngục chứa trang bị phù phép độc quyền.",
      "structures": [
        {
          "name": "Taverns (12 biến thể Biome)",
          "dim": "Overworld",
          "desc": "Quán rượu an toàn trong 12 vùng khí hậu — Cartographer bán Chart dẫn tới Toxic Lair, Lone Citadel, Creeping Crypt..."
        },
        {
          "name": "Lone Citadel & Toxic Lair",
          "dim": "Overworld",
          "desc": "Pháo đài băng tuyết khổng lồ (Stray/Breeze/Freeze) và hang độc đầm lầy của Spider Queen."
        },
        {
          "name": "Creeping Crypt, Illager Hideout & Badlands Miner Outpost",
          "dim": "Overworld",
          "desc": "Hầm mộ Creeper, căn cứ ngầm Illager và mỏ khoáng sản vùng Badlands."
        },
        {
          "name": "Nether Keeps & Piglin Donjons",
          "dim": "The Nether",
          "desc": "Pháo đài con của Piglin & sinh vật địa ngục tại Crimson/Soul Sand/Basalt."
        },
        {
          "name": "End Castles, End Lighthouses & Lone Endships",
          "dim": "The End",
          "desc": "Ngọn hải đăng End bán bản đồ kho báu, Lâu đài End kết hợp Stronghold và Thuyền End chứa Elytra Vault."
        }
      ],
      "overhauls": [
        {
          "name": "Woodland Mansion Overhaul (v2.2.1)",
          "desc": "Mở rộng Dinh Thự Rừng Rậm thành siêu kiến trúc với hơn 184 phòng khác nhau, 8 loại phòng đặc biệt và tầng hầm bí mật."
        },
        {
          "name": "Ocean Monument Overhaul (v2.3)",
          "desc": "Làm lại hoàn toàn Đền Thờ Đáy Biển bằng thuật toán Jigsaw với phòng ốc và kho báu ngẫu nhiên."
        },
        {
          "name": "Nether Fortress Overhaul (v3.2.1)",
          "desc": "Đại tu Pháo Đài Nether hoành tráng và thử thách hơn với nhiều hành lang ẩn."
        },
        {
          "name": "Pillager Outpost Overhaul (v3.4.2)",
          "desc": "Biến Tiền Đồn Kẻ Cướp thành căn cứ chiến thuật đa dạng biến thể."
        },
        {
          "name": "Desert Temple Overhaul (v2.2)",
          "desc": "Mở rộng Kim Tự Tháp Sa Mạc với bẫy cổ đại và hầm mộ nhiều tầng."
        }
      ],
      "enchantments": [
        {
          "id": "aerials_bane",
          "name": "Aerial's Bane",
          "maxLevel": 5,
          "supported": "combat_tools",
          "viDesc": "Tăng sát thương lên mục tiêu đang trên không (Breeze, Vex, Wither hoặc kẻ địch đang nhảy/bị hất tung). Xung khắc Sharpness/Power."
        },
        {
          "id": "antidote",
          "name": "Antidote",
          "maxLevel": 1,
          "supported": "chest_armor",
          "viDesc": "Triệt tiêu toàn bộ sát thương Độc & Héo Mòn (chuyển thành độ bền giáp ngực). Xung khắc Protection."
        },
        {
          "id": "conductivity_curse",
          "name": "Curse of Conductivity",
          "maxLevel": 1,
          "supported": "metal",
          "viDesc": "Nguyền rủa: tăng nguy cơ bị sét đánh khi mang trang bị kim loại."
        },
        {
          "id": "ghasted",
          "name": "Ghasted",
          "maxLevel": 3,
          "supported": "crossbow",
          "viDesc": "Tăng sức mạnh cầu lửa / hiệu ứng cho nỏ."
        },
        {
          "id": "gravity",
          "name": "Gravity",
          "maxLevel": 3,
          "supported": "crossbow",
          "viDesc": "Phù phép Nỏ: kéo kẻ địch và vật thể lại gần điểm mũi tên rơi trúng."
        },
        {
          "id": "hydro_veil",
          "name": "Hydro Veil",
          "maxLevel": 4,
          "supported": "#minecraft:harnesses",
          "viDesc": "Tăng khả năng di chuyển & bảo vệ khi lướt dưới nước."
        },
        {
          "id": "illagers_bane",
          "name": "Illagers Bane",
          "maxLevel": 5,
          "supported": "combat_weapons",
          "viDesc": "Tăng mạnh sát thương lên Illager (Pillager, Vindicator, Evoker), Witch, Ravager & Vex."
        },
        {
          "id": "outreach",
          "name": "Outreach",
          "maxLevel": 4,
          "supported": "chest_armor",
          "viDesc": "Phù phép Áo Giáp: tăng tầm với đặt/đập block."
        },
        {
          "id": "photosynthesis",
          "name": "Photosynthesis",
          "maxLevel": 1,
          "supported": "durability",
          "viDesc": "Tự động sửa chữa độ bền trang bị khi đứng dưới ánh nắng mặt trời (xung khắc Mending)."
        },
        {
          "id": "spiteful",
          "name": "Spiteful",
          "maxLevel": 3,
          "supported": "combat_weapons",
          "viDesc": "Gây thêm sát thương bạo kích phản công."
        },
        {
          "id": "swift_soar",
          "name": "Swift Soar",
          "maxLevel": 3,
          "supported": "#minecraft:harnesses",
          "viDesc": "Tăng tốc độ lướt trên không."
        },
        {
          "id": "traveler",
          "name": "Traveler",
          "maxLevel": 3,
          "supported": "foot_armor",
          "viDesc": "Phù phép Giày: chạy nhanh hơn và tự động bước lên block cao 1 ô."
        },
        {
          "id": "wax_wings",
          "name": "Wax Wings",
          "maxLevel": 1,
          "supported": "minecraft:elytra",
          "viDesc": "Phù phép Elytra: không tốn độ bền khi lướt chậm (lướt nhanh hao hơn 50%, xung khắc Unbreaking)."
        },
        {
          "id": "wither_coated",
          "name": "Wither Coated",
          "maxLevel": 3,
          "supported": "wither_coated",
          "viDesc": "Truyền hiệu ứng Héo Mòn (Wither) lên mục tiêu khi chém trúng (tốn gấp đôi độ bền, xung khắc Fire Aspect)."
        }
      ]
    },
    "structory_towers": {
      "id": "structory_towers",
      "name": "Structory: Towers (v1.0.19)",
      "subtitle": "21 Ngọn Tháp Thám Hiểm Theo Từng Quần Xã Sinh Học",
      "sourceName": "Stardust Labs Official Wiki (Miraheze)",
      "sourceUrl": "https://stardustlabs.miraheze.org/wiki/Structory:_Towers",
      "media": {
        "logo": "assets/media/logo_structory.png",
        "hero": "assets/media/structory_mirage.jpg",
        "gallery": [
          {
            "src": "assets/media/structory_mirage.jpg",
            "caption": "Tiền Đồn Ảo Ảnh (Mirage Outpost)"
          },
          {
            "src": "assets/media/structory_temple.jpg",
            "caption": "Đền Thánh Tích (Sacred Relic Temple)"
          },
          {
            "src": "assets/media/structory_lighthouse.jpg",
            "caption": "Hải Đăng Cổ (Lighthouse)"
          },
          {
            "src": "assets/media/structory_warped.jpg",
            "caption": "Tiền Đồn Rừng Dị Biến (Warped Outpost)"
          }
        ]
      },
      "infobox": {
        "Nhà phát triển": "Stardust Labs",
        "Phạm vi": "Overworld, The Nether & The End",
        "Số mẫu Tháp": "21 ngọn tháp đặc trưng",
        "Kiến trúc": "Tháp 5×5 gọn gàng hòa hợp với Terralith"
      },
      "overview": "Gói mở rộng của Structory rải khắp thế giới những ngọn tháp cổ, hải đăng, đài quan sát và đền thờ tháp cao theo đúng chất liệu của từng Biome.",
      "towers": [
        {
          "id": "ancient_temple",
          "name": "Ancient Temple",
          "dim": "Overworld"
        },
        {
          "id": "end/end_tower",
          "name": "End — End Tower",
          "dim": "The End"
        },
        {
          "id": "engineer_tower",
          "name": "Engineer Tower",
          "dim": "Overworld"
        },
        {
          "id": "farmer_outpost",
          "name": "Farmer Outpost",
          "dim": "Overworld"
        },
        {
          "id": "foraging_outpost",
          "name": "Foraging Outpost",
          "dim": "Overworld"
        },
        {
          "id": "great_toadstool",
          "name": "Great Toadstool",
          "dim": "Overworld"
        },
        {
          "id": "lighthouse",
          "name": "Lighthouse",
          "dim": "Overworld"
        },
        {
          "id": "mirage_outpost",
          "name": "Mirage Outpost",
          "dim": "Overworld"
        },
        {
          "id": "nether/fortress_tower",
          "name": "Nether — Fortress Tower",
          "dim": "The Nether"
        },
        {
          "id": "nether/strange_outpost",
          "name": "Nether — Strange Outpost",
          "dim": "The Nether"
        },
        {
          "id": "nether/warped_outpost",
          "name": "Nether — Warped Outpost",
          "dim": "The Nether"
        },
        {
          "id": "nomad_outpost",
          "name": "Nomad Outpost",
          "dim": "Overworld"
        },
        {
          "id": "ocean_pillar",
          "name": "Ocean Pillar",
          "dim": "Overworld"
        },
        {
          "id": "overgrown_mangrove",
          "name": "Overgrown Mangrove",
          "dim": "Overworld"
        },
        {
          "id": "pillager_lookout",
          "name": "Pillager Lookout",
          "dim": "Overworld"
        },
        {
          "id": "quarter_outpost",
          "name": "Quarter Outpost",
          "dim": "Overworld"
        },
        {
          "id": "sacred_relic_temple",
          "name": "Sacred Relic Temple",
          "dim": "Overworld"
        },
        {
          "id": "small_firetower",
          "name": "Small Firetower",
          "dim": "Overworld"
        },
        {
          "id": "taiga_outpost",
          "name": "Taiga Outpost",
          "dim": "Overworld"
        },
        {
          "id": "warped_greatsword",
          "name": "Warped Greatsword",
          "dim": "Overworld"
        },
        {
          "id": "wizard_tower",
          "name": "Wizard Tower",
          "dim": "Overworld"
        }
      ]
    }
  },
  "gameplayGuide": {
    "controls": [
      {
        "action": "Chuột phải vào Bản Đồ Du Hành Thủ Lĩnh (/et shop)",
        "desc": "Ngoài công trình: dò & đánh dấu tọa độ Boss kế tiếp theo cốt truyện (Shift+Chuột phải để đổi mục tiêu). Trong công trình: dâng lễ vật + Mana (hoặc /et ritual) để thức tỉnh Boss!"
      },
      {
        "action": "Chuột phải vào Sổ Tay Lữ Khách",
        "desc": "Mở Menu trung tâm để xem Nhiệm Vụ, Cửa Hàng, Phụ Kiện, Lò Rèn, Nồi Nấu, Pet, Ba Lô và Waystones."
      },
      {
        "action": "Phím Shift + F (Đổi tay)",
        "desc": "Kích hoạt Kỹ Năng Chủ Động của Chủng Tộc Origins đang chọn."
      },
      {
        "action": "Chuột phải với Vũ Khí 3D / Sách Phép",
        "desc": "Thi triển kỹ năng phép thuật (với Sách Phép, bấm Shift + Chuột phải để đổi qua lại giữa 3 chiêu)."
      },
      {
        "action": "Giơ Khiên đỡ đòn trong ≤ 1 giây đầu",
        "desc": "Thực hiện Phản Đòn (Parry): giảm 85% sát thương, phản sát thương, hất văng kẻ địch & hồi +15 Mana."
      },
      {
        "action": "Mở Bàn Chế Tạo (Crafting Table)",
        "desc": "Mở Sách Công Thức (nút xanh lá bên trái) để xem các công thức EndlessTraveler đã được mở khóa dần qua từng nhiệm vụ cốt truyện."
      },
      {
        "action": "Chuột phải Ngọc Luân Hồi / Đá Triệu Hồi / Rương Vực Sâu / Xu",
        "desc": "Mở giao diện Đổi Tộc & Hệ / Triệu hồi Boss sau 3s / Mở kho báu Vực Sâu / Nạp Xu vào ví."
      }
    ],
    "tips": [
      "Mua Bản Đồ Du Hành Thủ Lĩnh (150 Vault tại /et shop) để tìm tọa độ Boss tiếp theo đúng cốt truyện; đứng trong công trình + đủ lễ vật & Mana rồi chuột phải Bản Đồ (hoặc /et ritual) để đánh thức Boss.",
      "Nhiệm vụ không còn phát Đá Triệu Hồi và toàn bộ Đá Triệu Hồi cũ còn tồn được tự động thu hồi đổi sang Bản Đồ Du Hành Thủ Lĩnh + 150 Vault khi vào game.",
      "Vô Tận Lữ Quán (/et shop) có 234 mặt hàng (221 món sinh tồn/tiện ích/nông sản/khối xây dựng/khoáng sản/phụ kiện vừa mua vừa bán + 13 chiến lợi phẩm Boss chỉ thu mua): rê chuột xem thẳng chỉ số/lợi ích, Shift + Chuột trái xem chi tiết & nút chuyển Shop 2.",
      "Shop 2 — Chợ Người Chơi (/et market hoặc /et sell <giá>) cho phép tự rao bán đồ thu thập & chiến lợi phẩm lấy Tiền Vault trực tiếp cho nhau.",
      "12 Vương Miện & Mũ 3D có thể đội trực tiếp (Chuột phải hoặc kéo/Shift+Click vào ô Mũ) để nhận Giáp, Máu, Mana, Phép thuật & nội tại riêng biệt.",
      "Chủng tộc Nhân Loại (Human) sở hữu nội tại Tiềm Năng Song Hệ: viên Ngọc đầu tiên thức tỉnh ngẫu nhiên Hệ 2; từ viên thứ 2 chọn quay ngẫu nhiên Hệ 1, Hệ 2 hoặc cả 2.",
      "Lò Rèn (/et forge) mở trực tiếp từ Sổ Tay và hỗ trợ click thẳng vào Vũ khí hoặc Sách Phép trong túi đồ bên dưới để đặt lên đe cường hóa (không bắt buộc cầm tay chính).",
      "Chế độ Câu Cá hỗ trợ Chuỗi Combo (×3/×5/×8), Trời Mưa & May Mắn Của Biển tăng tới +60% tỉ lệ cá hiếm, Ban Đêm ×1.5 Cá Chép Mộ Quang (+40 Vault + cân nặng kg).",
      "12 Vũ khí & Khiên 3D chỉ rơi độc quyền từ 12 Boss riêng biệt (1 Boss = 1 món), không bán ở Shop.",
      "Thu thập đủ 5 Chứng Nhận hoàn thành Chương I–V hợp thành Thánh Ấn Biên Niên Lữ Khách (et_emblem_chronicle) tại /et acc hoặc Bàn Chế Tạo.",
      "Vũ khí Boss & Sách Phép bị khóa theo Chương cốt truyện; 5 vũ khí retire cũ tự động thu hồi + bồi hoàn khi đăng nhập; chuột phải không Shift luôn ưu tiên Rương/Bàn Chế Tạo."
    ]
  },
  "sources": [
    {
      "name": "Stellarity Official Wiki — Prismatic Shards Wiki",
      "url": "https://prismaticshards.wiki.gg/wiki/Stellarity",
      "scope": "Toàn bộ hệ thống The End: 24 Biomes, Ender Dragon Rework, Empress of Light, Altar of the Accursed, Void Fishing, Enchantments & Items."
    },
    {
      "name": "Stardust Labs Official Wiki (Terralith, Incendium, Structory: Towers)",
      "url": "https://stardustlabs.miraheze.org/wiki/Main_Page",
      "scope": "Dữ liệu chính thức về ~95 Biome Terralith, 8 Biome + 9 Công trình + Hovering Inferno của Incendium và 21 Tháp Structory: Towers."
    },
    {
      "name": "NovaWostra — Dungeons and Taverns & Vanilla Overhauls",
      "url": "https://modrinth.com/datapack/dungeons-and-taverns",
      "scope": "Danh sách Hầm ngục, Quán rượu 12 vùng, 5 gói Vanilla Overhaul và 14 Phù phép đặc biệt."
    },
    {
      "name": "Minecraft Assets & Models (EndlessTraveler v2.2.0)",
      "url": "https://www.minecraft.net/",
      "scope": "RoyalCrown (MIT), Royalty Crowns, Item Addon Pack (CC-BY-NC-SA-4.0), Allexio/Pixel-RPG-icons (CC0-1.0) & Stellarity-6.0.1-RP."
    }
  ]
};
