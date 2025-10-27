package me.kall.repicker.mixin;

import me.kall.repicker.api.Pickable;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Item.class)
public class ItemMixin implements Pickable {
    @Unique private boolean repicker$pickable;

    @Override
    public boolean repicker$pickable() {
        return this.repicker$pickable;
    }

    @Override
    public void repicker$setPickable(boolean pickable) {
        this.repicker$pickable = pickable;
    }
}
