package me.pan_truskawka045.calculator.network.registry;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.codec.NbtCodec;
import me.pan_truskawka045.calculator.network.packet.clientbound.ClientBoundRegistryDataPacket;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class MinimalRegistryData {
    private static final List<RegistryPacket> PACKETS = List.of(
            new RegistryPacket("minecraft:worldgen/biome", vanillaEntries(
                    "minecraft:badlands", "minecraft:bamboo_jungle", "minecraft:basalt_deltas", "minecraft:beach",
                    "minecraft:birch_forest", "minecraft:cherry_grove", "minecraft:cold_ocean", "minecraft:crimson_forest",
                    "minecraft:dark_forest", "minecraft:deep_cold_ocean", "minecraft:deep_dark", "minecraft:deep_frozen_ocean",
                    "minecraft:deep_lukewarm_ocean", "minecraft:deep_ocean", "minecraft:desert", "minecraft:dripstone_caves",
                    "minecraft:end_barrens", "minecraft:end_highlands", "minecraft:end_midlands", "minecraft:eroded_badlands",
                    "minecraft:flower_forest", "minecraft:forest", "minecraft:frozen_ocean", "minecraft:frozen_peaks",
                    "minecraft:frozen_river", "minecraft:grove", "minecraft:ice_spikes", "minecraft:jagged_peaks",
                    "minecraft:jungle", "minecraft:lukewarm_ocean", "minecraft:lush_caves", "minecraft:mangrove_swamp",
                    "minecraft:meadow", "minecraft:mushroom_fields", "minecraft:nether_wastes", "minecraft:ocean",
                    "minecraft:old_growth_birch_forest", "minecraft:old_growth_pine_taiga", "minecraft:old_growth_spruce_taiga", "minecraft:pale_garden",
                    "minecraft:plains", "minecraft:river", "minecraft:savanna", "minecraft:savanna_plateau",
                    "minecraft:small_end_islands", "minecraft:snowy_beach", "minecraft:snowy_plains", "minecraft:snowy_slopes",
                    "minecraft:snowy_taiga", "minecraft:soul_sand_valley", "minecraft:sparse_jungle", "minecraft:stony_peaks",
                    "minecraft:stony_shore", "minecraft:sunflower_plains", "minecraft:swamp", "minecraft:taiga",
                    "minecraft:the_end", "minecraft:the_void", "minecraft:warm_ocean", "minecraft:warped_forest",
                    "minecraft:windswept_forest", "minecraft:windswept_gravelly_hills", "minecraft:windswept_hills", "minecraft:windswept_savanna",
                    "minecraft:wooded_badlands"
            )),
            new RegistryPacket("minecraft:chat_type", vanillaEntries(
                    "minecraft:chat", "minecraft:emote_command", "minecraft:msg_command_incoming", "minecraft:msg_command_outgoing",
                    "minecraft:say_command", "minecraft:team_msg_command_incoming", "minecraft:team_msg_command_outgoing"
            )),
            new RegistryPacket("minecraft:trim_pattern", vanillaEntries(
                    "minecraft:bolt", "minecraft:coast", "minecraft:dune", "minecraft:eye",
                    "minecraft:flow", "minecraft:host", "minecraft:raiser", "minecraft:rib",
                    "minecraft:sentry", "minecraft:shaper", "minecraft:silence", "minecraft:snout",
                    "minecraft:spire", "minecraft:tide", "minecraft:vex", "minecraft:ward",
                    "minecraft:wayfinder", "minecraft:wild"
            )),
            new RegistryPacket("minecraft:trim_material", vanillaEntries(
                    "minecraft:amethyst", "minecraft:copper", "minecraft:diamond", "minecraft:emerald",
                    "minecraft:gold", "minecraft:iron", "minecraft:lapis", "minecraft:netherite",
                    "minecraft:quartz", "minecraft:redstone", "minecraft:resin"
            )),
            new RegistryPacket("minecraft:wolf_variant", vanillaEntries(
                    "minecraft:ashen", "minecraft:black", "minecraft:chestnut", "minecraft:pale",
                    "minecraft:rusty", "minecraft:snowy", "minecraft:spotted", "minecraft:striped",
                    "minecraft:woods"
            )),
            new RegistryPacket("minecraft:wolf_sound_variant", vanillaEntries(
                    "minecraft:angry", "minecraft:big", "minecraft:classic", "minecraft:cute",
                    "minecraft:grumpy", "minecraft:puglin", "minecraft:sad"
            )),
            new RegistryPacket("minecraft:pig_variant", vanillaEntries(
                    "minecraft:cold", "minecraft:temperate", "minecraft:warm"
            )),
            new RegistryPacket("minecraft:frog_variant", vanillaEntries(
                    "minecraft:cold", "minecraft:temperate", "minecraft:warm"
            )),
            new RegistryPacket("minecraft:cat_variant", vanillaEntries(
                    "minecraft:all_black", "minecraft:black", "minecraft:british_shorthair", "minecraft:calico",
                    "minecraft:jellie", "minecraft:persian", "minecraft:ragdoll", "minecraft:red",
                    "minecraft:siamese", "minecraft:tabby", "minecraft:white"
            )),
            new RegistryPacket("minecraft:cow_variant", vanillaEntries(
                    "minecraft:cold", "minecraft:temperate", "minecraft:warm"
            )),
            new RegistryPacket("minecraft:chicken_variant", vanillaEntries(
                    "minecraft:cold", "minecraft:temperate", "minecraft:warm"
            )),
            new RegistryPacket("minecraft:zombie_nautilus_variant", vanillaEntries(
                    "minecraft:temperate", "minecraft:warm"
            )),
            new RegistryPacket("minecraft:painting_variant", vanillaEntries(
                    "minecraft:alban", "minecraft:aztec", "minecraft:aztec2", "minecraft:backyard",
                    "minecraft:baroque", "minecraft:bomb", "minecraft:bouquet", "minecraft:burning_skull",
                    "minecraft:bust", "minecraft:cavebird", "minecraft:changing", "minecraft:cotan",
                    "minecraft:courbet", "minecraft:creebet", "minecraft:dennis", "minecraft:donkey_kong",
                    "minecraft:earth", "minecraft:endboss", "minecraft:fern", "minecraft:fighters",
                    "minecraft:finding", "minecraft:fire", "minecraft:graham", "minecraft:humble",
                    "minecraft:kebab", "minecraft:lowmist", "minecraft:match", "minecraft:meditative",
                    "minecraft:orb", "minecraft:owlemons", "minecraft:passage", "minecraft:pigscene",
                    "minecraft:plant", "minecraft:pointer", "minecraft:pond", "minecraft:pool",
                    "minecraft:prairie_ride", "minecraft:sea", "minecraft:skeleton", "minecraft:skull_and_roses",
                    "minecraft:stage", "minecraft:sunflowers", "minecraft:sunset", "minecraft:tides",
                    "minecraft:unpacked", "minecraft:void", "minecraft:wanderer", "minecraft:wasteland",
                    "minecraft:water", "minecraft:wind", "minecraft:wither"
            )),
            new RegistryPacket("minecraft:dimension_type", dimensionTypeEntries()),
            new RegistryPacket("minecraft:damage_type", vanillaEntries(
                    "minecraft:arrow", "minecraft:bad_respawn_point", "minecraft:cactus", "minecraft:campfire",
                    "minecraft:cramming", "minecraft:dragon_breath", "minecraft:drown", "minecraft:dry_out",
                    "minecraft:ender_pearl", "minecraft:explosion", "minecraft:fall", "minecraft:falling_anvil",
                    "minecraft:falling_block", "minecraft:falling_stalactite", "minecraft:fireball", "minecraft:fireworks",
                    "minecraft:fly_into_wall", "minecraft:freeze", "minecraft:generic", "minecraft:generic_kill",
                    "minecraft:hot_floor", "minecraft:in_fire", "minecraft:in_wall", "minecraft:indirect_magic",
                    "minecraft:lava", "minecraft:lightning_bolt", "minecraft:mace_smash", "minecraft:magic",
                    "minecraft:mob_attack", "minecraft:mob_attack_no_aggro", "minecraft:mob_projectile", "minecraft:on_fire",
                    "minecraft:out_of_world", "minecraft:outside_border", "minecraft:player_attack", "minecraft:player_explosion",
                    "minecraft:sonic_boom", "minecraft:spear", "minecraft:spit", "minecraft:stalagmite",
                    "minecraft:starve", "minecraft:sting", "minecraft:sweet_berry_bush", "minecraft:thorns",
                    "minecraft:thrown", "minecraft:trident", "minecraft:unattributed_fireball", "minecraft:wind_charge",
                    "minecraft:wither", "minecraft:wither_skull"
            )),
            new RegistryPacket("minecraft:banner_pattern", vanillaEntries(
                    "minecraft:base", "minecraft:border", "minecraft:bricks", "minecraft:circle",
                    "minecraft:creeper", "minecraft:cross", "minecraft:curly_border", "minecraft:diagonal_left",
                    "minecraft:diagonal_right", "minecraft:diagonal_up_left", "minecraft:diagonal_up_right", "minecraft:flow",
                    "minecraft:flower", "minecraft:globe", "minecraft:gradient", "minecraft:gradient_up",
                    "minecraft:guster", "minecraft:half_horizontal", "minecraft:half_horizontal_bottom", "minecraft:half_vertical",
                    "minecraft:half_vertical_right", "minecraft:mojang", "minecraft:piglin", "minecraft:rhombus",
                    "minecraft:skull", "minecraft:small_stripes", "minecraft:square_bottom_left", "minecraft:square_bottom_right",
                    "minecraft:square_top_left", "minecraft:square_top_right", "minecraft:straight_cross", "minecraft:stripe_bottom",
                    "minecraft:stripe_center", "minecraft:stripe_downleft", "minecraft:stripe_downright", "minecraft:stripe_left",
                    "minecraft:stripe_middle", "minecraft:stripe_right", "minecraft:stripe_top", "minecraft:triangle_bottom",
                    "minecraft:triangle_top", "minecraft:triangles_bottom", "minecraft:triangles_top"
            )),
            new RegistryPacket("minecraft:enchantment", vanillaEntries(
                    "minecraft:aqua_affinity", "minecraft:bane_of_arthropods", "minecraft:binding_curse", "minecraft:blast_protection",
                    "minecraft:breach", "minecraft:channeling", "minecraft:density", "minecraft:depth_strider",
                    "minecraft:efficiency", "minecraft:feather_falling", "minecraft:fire_aspect", "minecraft:fire_protection",
                    "minecraft:flame", "minecraft:fortune", "minecraft:frost_walker", "minecraft:impaling",
                    "minecraft:infinity", "minecraft:knockback", "minecraft:looting", "minecraft:loyalty",
                    "minecraft:luck_of_the_sea", "minecraft:lunge", "minecraft:lure", "minecraft:mending",
                    "minecraft:multishot", "minecraft:piercing", "minecraft:power", "minecraft:projectile_protection",
                    "minecraft:protection", "minecraft:punch", "minecraft:quick_charge", "minecraft:respiration",
                    "minecraft:riptide", "minecraft:sharpness", "minecraft:silk_touch", "minecraft:smite",
                    "minecraft:soul_speed", "minecraft:sweeping_edge", "minecraft:swift_sneak", "minecraft:thorns",
                    "minecraft:unbreaking", "minecraft:vanishing_curse", "minecraft:wind_burst"
            )),
            new RegistryPacket("minecraft:jukebox_song", vanillaEntries(
                    "minecraft:11", "minecraft:13", "minecraft:5", "minecraft:blocks",
                    "minecraft:cat", "minecraft:chirp", "minecraft:creator", "minecraft:creator_music_box",
                    "minecraft:far", "minecraft:lava_chicken", "minecraft:mall", "minecraft:mellohi",
                    "minecraft:otherside", "minecraft:pigstep", "minecraft:precipice", "minecraft:relic",
                    "minecraft:stal", "minecraft:strad", "minecraft:tears", "minecraft:wait",
                    "minecraft:ward"
            )),
            new RegistryPacket("minecraft:instrument", vanillaEntries(
                    "minecraft:admire_goat_horn", "minecraft:call_goat_horn", "minecraft:dream_goat_horn", "minecraft:feel_goat_horn",
                    "minecraft:ponder_goat_horn", "minecraft:seek_goat_horn", "minecraft:sing_goat_horn", "minecraft:yearn_goat_horn"
            )),
            new RegistryPacket("minecraft:test_environment", vanillaEntries(
                    "minecraft:default"
            )),
            new RegistryPacket("minecraft:test_instance", vanillaEntries(
                    "minecraft:always_pass"
            )),
            new RegistryPacket("minecraft:dialog", vanillaEntries(
                    "minecraft:custom_options", "minecraft:quick_actions", "minecraft:server_links"
            )),
            new RegistryPacket("minecraft:timeline", vanillaEntries(
                    "minecraft:day", "minecraft:early_game", "minecraft:moon", "minecraft:villager_schedule"
            ))
    );

    private MinimalRegistryData() {
    }

    public static List<RegistryPacket> packets() {
        return PACKETS;
    }

    public static List<ByteBuf> encodedPackets() {
        return PACKETS.stream()
                .map(packet -> new ClientBoundRegistryDataPacket(packet.registry(), packet.entries()).toByteBuf())
                .toList();
    }

    private static List<RegistryDataEntry> vanillaEntries(String... ids) {
        return java.util.Arrays.stream(ids)
                .map(RegistryDataEntry::knownVanilla)
                .toList();
    }

    private static List<RegistryDataEntry> dimensionTypeEntries() {
        return List.of(
                RegistryDataEntry.withData("minecraft:overworld", overworldDimensionType()),
                RegistryDataEntry.knownVanilla("minecraft:overworld_caves"),
                RegistryDataEntry.knownVanilla("minecraft:the_end"),
                RegistryDataEntry.knownVanilla("minecraft:the_nether")
        );
    }

    private static NbtCodec.Compound overworldDimensionType() {
        Map<String, NbtCodec.Tag> values = new LinkedHashMap<>();
        values.put("ambient_light", NbtCodec.floatValue(0.0F));
        values.put("attributes", NbtCodec.compound(Map.of(
                "minecraft:audio/ambient_sounds", NbtCodec.compound(Map.of(
                        "mood", NbtCodec.compound(Map.of(
                                "block_search_extent", NbtCodec.intValue(8),
                                "offset", NbtCodec.doubleValue(2.0),
                                "sound", NbtCodec.string("minecraft:ambient.cave"),
                                "tick_delay", NbtCodec.intValue(6000)
                        ))
                )),
                "minecraft:audio/background_music", NbtCodec.compound(Map.of(
                        "creative", NbtCodec.compound(Map.of(
                                "max_delay", NbtCodec.intValue(24000),
                                "min_delay", NbtCodec.intValue(12000),
                                "sound", NbtCodec.string("minecraft:music.creative")
                        )),
                        "default", NbtCodec.compound(Map.of(
                                "max_delay", NbtCodec.intValue(24000),
                                "min_delay", NbtCodec.intValue(12000),
                                "sound", NbtCodec.string("minecraft:music.game")
                        ))
                )),
                "minecraft:gameplay/bed_rule", NbtCodec.compound(Map.of(
                        "can_set_spawn", NbtCodec.string("always"),
                        "can_sleep", NbtCodec.string("when_dark"),
                        "error_message", NbtCodec.compound(Map.of("translate", NbtCodec.string("block.minecraft.bed.no_sleep")))
                )),
                "minecraft:gameplay/nether_portal_spawns_piglin", NbtCodec.byteValue(true),
                "minecraft:gameplay/respawn_anchor_works", NbtCodec.byteValue(false),
                "minecraft:visual/cloud_color", NbtCodec.string("#ccffffff"),
                "minecraft:visual/cloud_height", NbtCodec.doubleValue(192.33),
                "minecraft:visual/fog_color", NbtCodec.string("#c0d8ff"),
                "minecraft:visual/sky_color", NbtCodec.string("#78a7ff")
        )));
        values.put("coordinate_scale", NbtCodec.doubleValue(1.0));
        values.put("has_ceiling", NbtCodec.byteValue(false));
        values.put("has_skylight", NbtCodec.byteValue(true));
        values.put("height", NbtCodec.intValue(384));
        values.put("infiniburn", NbtCodec.string("#minecraft:infiniburn_overworld"));
        values.put("logical_height", NbtCodec.intValue(384));
        values.put("min_y", NbtCodec.intValue(-64));
        values.put("monster_spawn_block_light_limit", NbtCodec.intValue(0));
        values.put("monster_spawn_light_level", NbtCodec.compound(Map.of(
                "type", NbtCodec.string("minecraft:uniform"),
                "max_inclusive", NbtCodec.intValue(7),
                "min_inclusive", NbtCodec.intValue(0)
        )));
        values.put("timelines", NbtCodec.string("#minecraft:in_overworld"));
        return NbtCodec.compound(values);
    }

    public record RegistryPacket(String registry, List<RegistryDataEntry> entries) {
    }
}
