package com.filloax.exphardcore.mixin.client;

import com.filloax.exphardcore.client.DeathScreenHelpers;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(DeathScreen.class)
public class DeathScreenMixin {
    @Definition(id = "translatable", method = "Lnet/minecraft/network/chat/Component;translatable(Ljava/lang/String;)Lnet/minecraft/network/chat/MutableComponent;")
    @Expression("translatable('deathScreen.respawn')")
    @ModifyExpressionValue(method = "init", at = @At("MIXINEXTRAS:EXPRESSION"))
    private MutableComponent expeditionaryhardcore$replaceRespawnText(MutableComponent original) {
        return DeathScreenHelpers.getCustomDeathScreenRespawnText(original);
    }
}
