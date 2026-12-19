package com.example.skintotems.mixin;

import com.example.skintotems.SkinTotems;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.item.ItemModelManager;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.util.HeldItemContext;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ItemModelManager.class)
public class ItemModelManagerMixin {

    /** Every item render funnels through update(); swap the totem for a player head with the holder's skin. */
    @WrapMethod(method = "update")
    private void skintotems$swapTotem(ItemRenderState renderState, ItemStack stack, ItemDisplayContext displayContext,
                                      @Nullable World world, @Nullable HeldItemContext holder, int seed,
                                      Operation<Void> original) {
        ItemStack replacement = SkinTotems.replacementFor(stack, displayContext, holder);
        original.call(renderState, replacement != null ? replacement : stack, displayContext, world, holder, seed);
    }
}
