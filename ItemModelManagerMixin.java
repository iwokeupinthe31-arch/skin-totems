package com.example.skintotems.mixin;

import com.example.skintotems.SkinData;
import com.example.skintotems.SkinTotemRenderer;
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

    /**
     * Let the game build the normal totem render state (so positioning/scale/transforms stay correct),
     * then swap the totem's flat sprite for our skin-textured square.
     */
    @WrapMethod(method = "update")
    private void skintotems$swapTotem(ItemRenderState renderState, ItemStack stack, ItemDisplayContext displayContext,
                                      @Nullable World world, @Nullable HeldItemContext holder, int seed,
                                      Operation<Void> original) {
        original.call(renderState, stack, displayContext, world, holder, seed);

        SkinData skin = SkinTotems.skinFor(stack, displayContext, holder);
        if (skin == null) return;

        ItemRenderStateAccessor acc = (ItemRenderStateAccessor) renderState;
        ItemRenderState.LayerRenderState[] layers = acc.skintotems$getLayers();
        int count = acc.skintotems$getLayerCount();
        for (int i = 0; i < count; i++) {
            layers[i].setSpecialModel(SkinTotemRenderer.INSTANCE, skin);
        }
    }
}
