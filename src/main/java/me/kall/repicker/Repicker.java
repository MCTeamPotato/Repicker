package me.kall.repicker;

import me.kall.repicker.api.Pickable;
import me.kall.repicker.config.PickConfig;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

import java.util.Deque;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.ThreadLocalRandom;

import static me.kall.repicker.config.PickConfig.*;

@Mod(Repicker.MOD_ID)
public final class Repicker {
    public static final String MOD_ID = "repicker";

    public static final Deque<ItemStack> EXPIRED = new ConcurrentLinkedDeque<>();
    private static final int MAX = 100;

    public Repicker(@NotNull FMLJavaModLoadingContext context) {
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, this::onSpawn);
        context.registerConfig(ModConfig.Type.COMMON, PickConfig.INSTANCE);
        context.getModEventBus().addListener(this::setup);
    }

    public static void addExpired(ItemStack stack) {
        while (EXPIRED.size() >= MAX) EXPIRED.pollFirst();
        EXPIRED.offerLast(stack.copy());
    }

    public void setup(@NotNull FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            for (Item item : ForgeRegistries.ITEMS.getValues()) {
                boolean pickable = (ITEM_SUPPLIER.get().contains(item) || item.getDefaultInstance().getTags().anyMatch(TAGS_SUPPLIER.get()::contains)) != blacklist();
                ((Pickable) item).repicker$setPickable(pickable);
            }
        });
    }

    public void onSpawn(MobSpawnEvent.@NotNull FinalizeSpawn event) {
        if (event.isSpawnCancelled()) return;
        if (event.isCanceled()) return;

        if (PickConfig.pickable()) {
            Mob mob = event.getEntity();
            EquipmentSlot slot = ThreadLocalRandom.current().nextBoolean() ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
            if (!mob.getItemBySlot(slot).isEmpty()) return;

            ItemStack expired = EXPIRED.pollLast();
            if (expired == null) return;
            mob.setItemSlot(slot, expired);
        }
    }
}
