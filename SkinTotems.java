package com.example.skintotems;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.HeldItemContext;
import org.jetbrains.annotations.Nullable;

public final class SkinTotems {
    private SkinTotems() {}

    /** The skin to draw on this totem, or null to keep the vanilla totem. Dropped totems stay vanilla. */
    @Nullable
    public static SkinData skinFor(ItemStack stack, ItemDisplayContext context, @Nullable HeldItemContext holder) {
        if (!stack.isOf(Items.TOTEM_OF_UNDYING)) return null;
        if (context == ItemDisplayContext.GROUND) return null;

        AbstractClientPlayerEntity player;
        if (holder == null) {
            player = MinecraftClient.getInstance().player;       // pop animation etc.: your own totem
        } else if (holder instanceof AbstractClientPlayerEntity p) {
            player = p;                                          // GUI/storage (you), or another player's hand
        } else {
            return null;                                         // mobs, item frames, etc.: vanilla
        }
        if (player == null) return null;

        SkinTextures skin = player.getSkin();
        boolean slim = String.valueOf(skin.model()).toLowerCase().contains("slim");
        return new SkinData(skin.body().texturePath(), slim);
    }
}
