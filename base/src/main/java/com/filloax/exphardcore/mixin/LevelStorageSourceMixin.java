package com.filloax.exphardcore.mixin;

import com.filloax.exphardcore.expedition.ExpeditionLevelSummary;
import com.mojang.serialization.Dynamic;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.LevelSummary;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LevelStorageSource.class)
public class LevelStorageSourceMixin {
    @Inject(method = "makeLevelSummary", at = @At("RETURN"))
    private void exphardcore$flagExpedition(
        Dynamic<?> dataTag, LevelStorageSource.LevelDirectory levelDirectory, boolean locked, int dataVersion,
        CallbackInfoReturnable<LevelSummary> cir
    ) {
        ((ExpeditionLevelSummary) cir.getReturnValue())
            .setExphardcore_isExpedition(ExpeditionLevelSummary.Companion.readExpeditionRule(levelDirectory.path()));
    }
}
