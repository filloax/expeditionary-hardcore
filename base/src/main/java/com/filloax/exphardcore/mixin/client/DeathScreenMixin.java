package com.filloax.exphardcore.mixin.client;

import com.filloax.exphardcore.client.DeathScreenHelpers;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.TextAlignment;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.network.chat.MutableComponent;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Mixin(DeathScreen.class)
public class DeathScreenMixin {
    @Shadow @Final
    private boolean hardcore;

    @Shadow @Final
    private List<Button> exitButtons;

    @Shadow
    private @Nullable Button exitToTitleButton;

    @Definition(id = "translatable", method = "Lnet/minecraft/network/chat/Component;translatable(Ljava/lang/String;)Lnet/minecraft/network/chat/MutableComponent;")
    @Expression("translatable('deathScreen.respawn')")
    @ModifyExpressionValue(method = "init", at = @At("MIXINEXTRAS:EXPRESSION"))
    private MutableComponent expeditionaryhardcore$replaceRespawnText(MutableComponent original) {
        if (hardcore) return original;

        return DeathScreenHelpers.getCustomDeathScreenRespawnText(original);
    }

    @Inject(method = "visitText", at = @At("TAIL"))
    private void expeditionaryhardcore$afterVisitText(ActiveTextCollector output, CallbackInfo ci, @Local(name = "middleLine") int middleLine) {
        AtomicInteger ay = new AtomicInteger(100);
        DeathScreenHelpers.addDeathScreenText(component -> {
            int y = ay.addAndGet(15);
            output.accept(TextAlignment.CENTER, middleLine, y, component);
        });
    }

    @ModifyVariable(method = "<init>", at = @At("HEAD"), argsOnly = true)
    private static boolean expeditionaryhardcore$setIsHardcore(boolean hardcore) {
        if (DeathScreenHelpers.hasFinishedLives()) {
            return true;
        }
        return hardcore;
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void expeditionaryhardcore$removeSpectate(CallbackInfo ci) {
        if (!DeathScreenHelpers.shouldDisableSpectate() || exitToTitleButton == null) return;

        Button spectateButton = exitButtons.removeFirst();
        spectateButton.setVisible(false);
        spectateButton.active = false;
        exitToTitleButton.setY(spectateButton.getY());
    }
}
