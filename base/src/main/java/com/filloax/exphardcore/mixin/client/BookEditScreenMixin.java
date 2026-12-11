package com.filloax.exphardcore.mixin.client;

import com.filloax.exphardcore.item.ExpeditionersLogbookItem;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

// Hide sign button
@Mixin(BookEditScreen.class)
public class BookEditScreenMixin {
    @Shadow
    @Final
    private static Component SIGN_BOOK_LABEL;

    @Shadow
    @Final
    private ItemStack book;

    @WrapOperation(
            method = "init",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/screens/inventory/BookEditScreen;addRenderableWidget(Lnet/minecraft/client/gui/components/events/GuiEventListener;)Lnet/minecraft/client/gui/components/events/GuiEventListener;"
            )
    )
    GuiEventListener exphardcore$onAddSignButton(BookEditScreen instance, GuiEventListener widget, Operation<GuiEventListener> original) {
        if (
            widget instanceof Button button && button.getMessage().equals(SIGN_BOOK_LABEL)
            && ExpeditionersLogbookItem.shouldHideSignButton(book)
        ) {
            return null;
        }
        return original.call(instance, widget);
    }
}
