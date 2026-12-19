package com.example.skintotems;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ProfileComponent;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.HeldItemContext;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class SkinTotems {
    // One cached head stack per player, so the skin lookup isn't redone every frame.
    private static final Map<UUID, ItemStack> HEADS = new HashMap<>();

    private SkinTotems() {}

    /** Returns the stack to render instead of the totem, or null to keep the vanilla totem. */
    public static ItemStack replacementFor(ItemStack original, ItemDisplayContext context, HeldItemContext holder) {
        if (!original.isOf(Items.TOTEM_OF_UNDYING)) return null;
        if (context == ItemDisplayContext.GROUND) return null; // dropped totems stay regular

        MinecraftClient mc = MinecraftClient.getInstance();
        AbstractClientPlayerEntity player;
        if (holder == null) {
            player = mc.player;                    // floating pop animation etc.: the local player's totem
        } else if (holder instanceof AbstractClientPlayerEntity p) {
            player = p;                            // GUI, first person, or another player's hand
        } else {
            return null;                           // mobs, item frames, dropped items: vanilla totem
        }
        if (player == null) return null;

        return HEADS.computeIfAbsent(player.getUuid(), id -> makeHead(player));
    }

    private static ItemStack makeHead(AbstractClientPlayerEntity player) {
        GameProfile profile = null;
        if (mcHandlerHasEntry(player)) {
            PlayerListEntry entry = MinecraftClient.getInstance().getNetworkHandler().getPlayerListEntry(player.getUuid());
            profile = entry.getProfile(); // carries the skin (textures) property
        }
        if (profile == null) profile = player.getGameProfile();

        ItemStack head = new ItemStack(Items.PLAYER_HEAD);
        head.set(DataComponentTypes.PROFILE, ProfileComponent.ofStatic(profile));
        return head;
    }

    private static boolean mcHandlerHasEntry(AbstractClientPlayerEntity player) {
        var handler = MinecraftClient.getInstance().getNetworkHandler();
        return handler != null && handler.getPlayerListEntry(player.getUuid()) != null;
    }

    public static void clearCache() { HEADS.clear(); }
}
