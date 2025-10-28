package me.kall.repicker.mixin;

import me.kall.repicker.Repicker;
import me.kall.repicker.api.Pickable;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin {
    @Shadow public abstract ItemStack getItem();

    @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/item/ItemEntity;discard()V", ordinal = 1))
    private void onItemExpire(CallbackInfo ci) {
        ItemStack itemStack = this.getItem();
        if (((Pickable)itemStack.getItem()).repicker$pickable()) Repicker.addExpired(itemStack);
    }

    @Inject(method = "hurt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/item/ItemEntity;discard()V"))
    private void onItemHurt(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        ItemStack itemStack = this.getItem();
        if (((Pickable)itemStack.getItem()).repicker$pickable()) Repicker.addExpired(itemStack);
    }
}
