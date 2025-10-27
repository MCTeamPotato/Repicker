package me.kall.repicker.config;

import com.google.common.base.Predicates;
import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import com.google.common.collect.Lists;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

public class PickConfig {
    public static final ForgeConfigSpec INSTANCE;
    public static final ForgeConfigSpec.BooleanValue MODE;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> ITEMS, TAGS;
    public static final ForgeConfigSpec.IntValue POSSIBILITY;

    static {
        List<String> items = Lists.newArrayList("minecraft:rotten_flesh", "minecraft:stick", "minecraft:bone");
        List<String> tags = Lists.newArrayList("minecraft:saplings");

        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.push("Repicker");
        MODE = builder.comment("True: the 'Items' and 'ItemTags' lists are blacklists. False: they're whitelists.").define("BlacklistMode", true);
        ITEMS = builder.defineListAllowEmpty("Items", items, Predicates.alwaysTrue());
        TAGS = builder.defineListAllowEmpty("ItemTags", tags, Predicates.alwaysTrue());
        POSSIBILITY = builder.comment("The possibility of mobs spawning with items that expired previously.").defineInRange("Possibility(%)", 100, 0, 100);
        builder.pop();
        INSTANCE = builder.build();
    }

    public static final Supplier<Set<Item>> ITEM_SUPPLIER = Suppliers.memoize(() -> ITEMS.get().stream().map(ResourceLocation::parse).map(ForgeRegistries.ITEMS::getValue).collect(Collectors.toSet()));
    public static final Supplier<Set<TagKey<Item>>> TAGS_SUPPLIER = Suppliers.memoize(() -> TAGS.get().stream().map(ResourceLocation::parse).map(resourceLocation -> TagKey.create(ForgeRegistries.ITEMS.getRegistryKey(), resourceLocation)).collect(Collectors.toSet()));

    public static boolean blacklist() {
        return MODE.get();
    }

    public static boolean pickable() {
        return ThreadLocalRandom.current().nextInt(1, 101) <= POSSIBILITY.get();
    }
}
