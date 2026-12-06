package me.pan_truskawka045.calculator.network.registry;

import java.util.List;

public final class MinimalRegistryTags {
    private static final List<TagRegistry> REGISTRIES = List.of(

            tagRegistry("minecraft:enchantment", List.of(
                    tag("minecraft:curse", 2, 41),
                    tag("minecraft:double_trade_price", 2, 41, 38, 36, 14, 23, 42),
                    tag("minecraft:exclusive_set/armor", 28, 3, 11, 27),
                    tag("minecraft:exclusive_set/boots", 14, 7),
                    tag("minecraft:exclusive_set/bow", 16, 23),
                    tag("minecraft:exclusive_set/crossbow", 24, 25),
                    tag("minecraft:exclusive_set/damage", 33, 35, 1, 15, 6, 4),
                    tag("minecraft:exclusive_set/mining", 13, 34),
                    tag("minecraft:exclusive_set/riptide", 19, 5),
                    tag("minecraft:in_enchanting_table", 28, 11, 9, 3, 27, 31, 0, 39, 7, 33, 35, 1, 17, 10, 18, 37, 8, 34, 40, 13, 26, 29, 12, 16, 20, 22, 19, 15, 32, 5, 24, 30, 25, 6, 4, 21),
                    tag("minecraft:non_treasure", 28, 11, 9, 3, 27, 31, 0, 39, 7, 33, 35, 1, 17, 10, 18, 37, 8, 34, 40, 13, 26, 29, 12, 16, 20, 22, 19, 15, 32, 5, 24, 30, 25, 6, 4, 21),
                    tag("minecraft:on_mob_spawn_equipment", 28, 11, 9, 3, 27, 31, 0, 39, 7, 33, 35, 1, 17, 10, 18, 37, 8, 34, 40, 13, 26, 29, 12, 16, 20, 22, 19, 15, 32, 5, 24, 30, 25, 6, 4, 21),
                    tag("minecraft:on_random_loot", 28, 11, 9, 3, 27, 31, 0, 39, 7, 33, 35, 1, 17, 10, 18, 37, 8, 34, 40, 13, 26, 29, 12, 16, 20, 22, 19, 15, 32, 5, 24, 30, 25, 6, 4, 21, 2, 41, 14, 23),
                    tag("minecraft:on_traded_equipment", 28, 11, 9, 3, 27, 31, 0, 39, 7, 33, 35, 1, 17, 10, 18, 37, 8, 34, 40, 13, 26, 29, 12, 16, 20, 22, 19, 15, 32, 5, 24, 30, 25, 6, 4, 21),
                    tag("minecraft:prevents_bee_spawns_when_mining", 34),
                    tag("minecraft:prevents_decorated_pot_shattering", 34),
                    tag("minecraft:prevents_ice_melting", 34),
                    tag("minecraft:prevents_infested_spawns", 34),
                    tag("minecraft:smelts_loot", 10),
                    tag("minecraft:tooltip_order", 2, 41, 32, 5, 42, 14, 21, 33, 35, 1, 15, 26, 6, 4, 25, 37, 24, 10, 12, 17, 29, 28, 3, 11, 27, 9, 13, 18, 34, 20, 8, 30, 22, 31, 0, 36, 38, 7, 39, 19, 40, 16, 23),
                    tag("minecraft:tradeable", 28, 11, 9, 3, 27, 31, 0, 39, 7, 33, 35, 1, 17, 10, 18, 37, 8, 34, 40, 13, 26, 29, 12, 16, 20, 22, 19, 15, 32, 5, 24, 30, 25, 6, 4, 21, 2, 41, 14, 23),
                    tag("minecraft:treasure", 2, 41, 38, 36, 14, 23, 42)
            )),
            tagRegistry("minecraft:dialog", List.of(
                    tag("minecraft:pause_screen_additions"),
                    tag("minecraft:quick_actions")
            )),
            tagRegistry("minecraft:timeline", List.of(
                    tag("minecraft:in_end", 3),
                    tag("minecraft:in_nether", 3),
                    tag("minecraft:in_overworld", 3, 0, 2, 1),
                    tag("minecraft:universal", 3)
            )),
            tagRegistry("minecraft:item", List.of(
                    tag("minecraft:foot_armor", 941, 945, 949, 961, 953, 957, 965),
                    tag("minecraft:enchantable/foot_armor", 941, 945, 949, 961, 953, 957, 965),
                    tag("minecraft:leg_armor", 940, 944, 948, 960, 952, 956, 964),
                    tag("minecraft:enchantable/leg_armor", 940, 944, 948, 960, 952, 956, 964),
                    tag("minecraft:chest_armor", 939, 943, 947, 959, 951, 955, 963),
                    tag("minecraft:enchantable/chest_armor", 939, 943, 947, 959, 951, 955, 963),
                    tag("minecraft:head_armor", 938, 942, 946, 958, 950, 954, 962, 871),
                    tag("minecraft:enchantable/head_armor", 938, 942, 946, 958, 950, 954, 962, 871),
                    tag("minecraft:enchantable/armor", 941, 945, 949, 961, 953, 957, 965, 940, 944, 948, 960, 952, 956, 964, 939, 943, 947, 959, 951, 955, 963, 938, 942, 946, 958, 950, 954, 962, 871),
                    tag("minecraft:enchantable/bow", 878),
                    tag("minecraft:arrows", 879, 1277, 1276),
                    tag("minecraft:enchantable/crossbow", 1323),
                    tag("minecraft:swords", 920, 905, 910, 925, 895, 915, 900),
                    tag("minecraft:axes", 923, 908, 913, 928, 898, 918, 903),
                    tag("minecraft:pickaxes", 922, 907, 912, 927, 897, 917, 902),
                    tag("minecraft:shovels", 921, 906, 911, 926, 896, 916, 901),
                    tag("minecraft:hoes", 924, 909, 914, 929, 899, 919, 904),
                    tag("minecraft:spears", 1285, 1281, 1284, 1286, 1280, 1283, 1282),
                    tag("minecraft:enchantable/durability", 941, 945, 949, 961, 953, 957, 965, 940, 944, 948, 960, 952, 956, 964, 939, 943, 947, 959, 951, 955, 963, 938, 942, 946, 958, 950, 954, 962, 871, 846, 1279, 920, 905, 910, 925, 895, 915, 900, 923, 908, 913, 928, 898, 918, 903, 922, 907, 912, 927, 897, 917, 902, 921, 906, 911, 926, 896, 916, 901, 924, 909, 914, 929, 899, 919, 904, 878, 1323, 1315, 875, 1089, 1401, 1037, 843, 844, 1207, 1285, 1281, 1284, 1286, 1280, 1283, 1282),
                    tag("minecraft:skulls", 1219, 1221, 1220, 1217, 1218, 1222, 1223),
                    tag("minecraft:enchantable/equippable", 941, 945, 949, 961, 953, 957, 965, 940, 944, 948, 960, 952, 956, 964, 939, 943, 947, 959, 951, 955, 963, 938, 942, 946, 958, 950, 954, 962, 871, 846, 1219, 1221, 1220, 1217, 1218, 1222, 1223, 357),
                    tag("minecraft:enchantable/melee_weapon", 920, 905, 910, 925, 895, 915, 900, 1285, 1281, 1284, 1286, 1280, 1283, 1282),
                    tag("minecraft:enchantable/fire_aspect", 920, 905, 910, 925, 895, 915, 900, 1285, 1281, 1284, 1286, 1280, 1283, 1282, 1207),
                    tag("minecraft:enchantable/fishing", 1037),
                    tag("minecraft:enchantable/lunge", 1285, 1281, 1284, 1286, 1280, 1283, 1282),
                    tag("minecraft:enchantable/mace", 1207),
                    tag("minecraft:enchantable/mining", 923, 908, 913, 928, 898, 918, 903, 922, 907, 912, 927, 897, 917, 902, 921, 906, 911, 926, 896, 916, 901, 924, 909, 914, 929, 899, 919, 904, 1089),
                    tag("minecraft:enchantable/mining_loot", 923, 908, 913, 928, 898, 918, 903, 922, 907, 912, 927, 897, 917, 902, 921, 906, 911, 926, 896, 916, 901, 924, 909, 914, 929, 899, 919, 904),
                    tag("minecraft:enchantable/sharp_weapon", 920, 905, 910, 925, 895, 915, 900, 1285, 1281, 1284, 1286, 1280, 1283, 1282, 923, 908, 913, 928, 898, 918, 903),
                    tag("minecraft:enchantable/sweeping", 920, 905, 910, 925, 895, 915, 900),
                    tag("minecraft:enchantable/trident", 1315),
                    tag("minecraft:enchantable/vanishing", 941, 945, 949, 961, 953, 957, 965, 940, 944, 948, 960, 952, 956, 964, 939, 943, 947, 959, 951, 955, 963, 938, 942, 946, 958, 950, 954, 962, 871, 846, 1279, 920, 905, 910, 925, 895, 915, 900, 923, 908, 913, 928, 898, 918, 903, 922, 907, 912, 927, 897, 917, 902, 921, 906, 911, 926, 896, 916, 901, 924, 909, 914, 929, 899, 919, 904, 878, 1323, 1315, 875, 1089, 1401, 1037, 843, 844, 1207, 1285, 1281, 1284, 1286, 1280, 1283, 1282, 1018, 357, 1219, 1221, 1220, 1217, 1218, 1222, 1223),
                    tag("minecraft:enchantable/weapon", 920, 905, 910, 925, 895, 915, 900, 1285, 1281, 1284, 1286, 1280, 1283, 1282, 923, 908, 913, 928, 898, 918, 903, 1207)
            )),
            tagRegistry("minecraft:block", List.of(
                    tag("minecraft:blocks_wind_charge_explosions", 506, 34),
                    tag("minecraft:lightning_rods", 1071, 1072, 1073, 1074, 1075, 1076, 1077, 1078),
                    tag("minecraft:soul_speed_blocks", 285, 286)
            )),
            tagRegistry("minecraft:entity_type", List.of(
                    tag("minecraft:arrows", 6, 123),
                    tag("minecraft:arthropod", 11, 42, 114, 124, 22),
                    tag("minecraft:sensitive_to_bane_of_arthropods", 11, 42, 114, 124, 22),
                    tag("minecraft:aquatic", 137, 7, 63, 40, 27, 107, 110, 136, 35, 127, 61, 130, 88, 152),
                    tag("minecraft:sensitive_to_impaling", 137, 7, 63, 40, 27, 107, 110, 136, 35, 127, 61, 130, 88, 152),
                    tag("minecraft:skeletons", 115, 128, 146, 116, 16, 97),
                    tag("minecraft:zombies", 151, 20, 150, 153, 154, 149, 38, 67, 152),
                    tag("minecraft:undead", 115, 128, 146, 116, 16, 97, 151, 20, 150, 153, 154, 149, 38, 67, 152, 145, 99),
                    tag("minecraft:sensitive_to_smite", 115, 128, 146, 116, 16, 97, 151, 20, 150, 153, 154, 149, 38, 67, 152, 145, 99)
            ))
    );

    private MinimalRegistryTags() {
    }

    public static List<TagRegistry> registries() {
        return REGISTRIES;
    }

    private static TagRegistry tagRegistry(String registry, List<TagPayload> tags) {
        return new TagRegistry(registry, tags);
    }

    private static TagPayload tag(String id, int... entryIds) {
        return new TagPayload(id, entryIds);
    }

    public record TagRegistry(String registry, List<TagPayload> tags) {
    }

    public record TagPayload(String id, int[] entryIds) {
    }
}
