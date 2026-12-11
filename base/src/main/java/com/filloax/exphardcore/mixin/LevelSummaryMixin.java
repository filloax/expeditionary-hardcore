package com.filloax.exphardcore.mixin;

import com.filloax.exphardcore.expedition.ExpeditionLevelSummary;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.storage.LevelSummary;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LevelSummary.class)
public class LevelSummaryMixin implements ExpeditionLevelSummary {
    @Unique
    private boolean exphardcore$isExpedition;

    @Override
    public boolean getExphardcore_isExpedition() {
        return exphardcore$isExpedition;
    }

    @Override
    public void setExphardcore_isExpedition(boolean value) {
        exphardcore$isExpedition = value;
    }

    @WrapOperation(method = "createInfo", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/GameType;getName()Ljava/lang/String;"))
    private String exphardcore$expeditionGameModeName(GameType instance, Operation<String> original) {
        return exphardcore$isExpedition ? "exphardcore.expedition" : original.call(instance);
    }
}
