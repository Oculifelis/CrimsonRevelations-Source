package com.sanguinerevelations.mixin.compat;

import com.leclowndu93150.thaumaturge.content.wands.WandParts;
import com.leclowndu93150.thaumaturge.content.wands.WandVisHelper;
import com.leclowndu93150.thaumaturge.registry.TTWandParts;
import com.sanguinerevelations.SanguineRevelations;
import com.sanguinerevelations.compat.GauntletCaps;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Caster's Gauntlet tints the trim only for its own metals; with Sanguine's crimson cap fitted the trim turns crimson. */
@Mixin(targets = "com.bocha.castersgauntlet.client.ClientItemModelRegistration$GauntletColor", remap = false)
public abstract class GauntletColorMixin {
    @Shadow
    @Final
    private int index;

    @Inject(method = "calculate", at = @At("RETURN"), cancellable = true)
    private void sanguinerevelations$crimson(ItemStack stack, ClientLevel level, LivingEntity entity, CallbackInfoReturnable<Integer> cir) {
        if (index != 1 && index != 2) {
            return;
        }
        WandParts parts = WandVisHelper.partsOf(stack);
        if (parts == null || parts.cap() == null) {
            return;
        }
        Identifier key = TTWandParts.caps().getKey(parts.cap());
        if (key != null && key.getNamespace().equals(SanguineRevelations.MODID) && key.getPath().equals(GauntletCaps.CAP_PATH)) {
            cir.setReturnValue(GauntletCaps.CRIMSON);
        }
    }
}
