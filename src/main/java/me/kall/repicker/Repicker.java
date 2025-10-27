package me.kall.repicker;

import me.kall.repicker.api.Pickable;
import me.kall.repicker.config.PickConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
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

    public Repicker(IEventBus modBus, Dist dist, ModContainer container) {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, this::onSpawn);
        container.registerConfig(ModConfig.Type.COMMON, PickConfig.INSTANCE);
        modBus.addListener(this::setup);
    }

    public static void addExpired(ItemStack stack) {
        while (EXPIRED.size() >= MAX) EXPIRED.pollFirst();
        EXPIRED.offerLast(stack.copy());
    }

    public void setup(@NotNull FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            for (Item item : BuiltInRegistries.ITEM) {
                boolean pickable = (ITEM_SUPPLIER.get().contains(item) || item.getDefaultInstance().getTags().anyMatch(TAGS_SUPPLIER.get()::contains)) != blacklist();
                ((Pickable) item).repicker$setPickable(pickable);
            }
        });
    }

    public void onSpawn(@NotNull FinalizeSpawnEvent event) {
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
