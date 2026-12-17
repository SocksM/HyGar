package dev.socksm.hygar.client.mixin.lowestitemcost;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractContainerScreen.class)
public interface AbstractContainerScreenAccessor {
    @Accessor("leftPos")
    int hygar$getLeftPos();

    @Accessor("topPos")
    int hygar$getTopPos();
}
