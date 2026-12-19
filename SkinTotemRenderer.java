package com.example.skintotems;

import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.model.special.SpecialModelRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.function.Consumer;

/**
 * Draws a flat little figure of the player's skin (front view: head, body, arms, legs, plus the
 * outer layers) on a 16x16 grid, where the totem sprite would be.
 */
public class SkinTotemRenderer implements SpecialModelRenderer<SkinData> {
    public static final SkinTotemRenderer INSTANCE = new SkinTotemRenderer();

    private static final float Z = 0.5f;          // middle of the item cube
    private static final float OVERLAY_Z = 0.002f; // outer layers sit just in front of the base layer

    @Override
    public void render(@Nullable SkinData data, ItemDisplayContext context, MatrixStack matrices,
                       OrderedRenderCommandQueue queue, int light, int overlay, boolean glint, int outlineColor) {
        if (data == null) return;

        queue.submitCustom(matrices, RenderLayers.entityCutoutNoCull(data.texture()), (e, vc) -> {
            int arm = data.slim() ? 3 : 4; // arm width in skin pixels

            // part(grid x0, y0, x1, y1 in 16x16 item pixels, skin u0, v0, u1, v1 in skin pixels, z)
            // ---- base layer ----
            part(vc, e, 4, 0, 12, 8,   8, 8, 16, 16, Z, light, overlay);                 // head (face)
            part(vc, e, 4, 8, 12, 12,  20, 20, 28, 32, Z, light, overlay);               // body
            part(vc, e, 2, 8, 4, 12,   44, 20, 44 + arm, 32, Z, light, overlay);         // right arm (viewer's left)
            part(vc, e, 12, 8, 14, 12, 36, 52, 36 + arm, 64, Z, light, overlay);         // left arm
            part(vc, e, 4, 12, 8, 16,  4, 20, 8, 32, Z, light, overlay);                 // right leg
            part(vc, e, 8, 12, 12, 16, 20, 52, 24, 64, Z, light, overlay);               // left leg
            // ---- outer layer (hat, jacket, sleeves, pants) ----
            float z2 = Z + OVERLAY_Z;
            part(vc, e, 4, 0, 12, 8,   40, 8, 48, 16, z2, light, overlay);
            part(vc, e, 4, 8, 12, 12,  20, 36, 28, 48, z2, light, overlay);
            part(vc, e, 2, 8, 4, 12,   44, 36, 44 + arm, 48, z2, light, overlay);
            part(vc, e, 12, 8, 14, 12, 52, 52, 52 + arm, 64, z2, light, overlay);
            part(vc, e, 4, 12, 8, 16,  4, 36, 8, 48, z2, light, overlay);
            part(vc, e, 8, 12, 12, 16, 4, 52, 8, 64, z2, light, overlay);
        });
    }

    /** One rectangle: grid coords are 0..16 with y=0 at the TOP; skin coords are pixels of the 64x64 skin. */
    private static void part(VertexConsumer vc, MatrixStack.Entry e,
                             float gx0, float gy0, float gx1, float gy1,
                             float su0, float sv0, float su1, float sv1,
                             float z, int light, int overlay) {
        float x0 = gx0 / 16f, x1 = gx1 / 16f;
        float y0 = 1f - gy1 / 16f, y1 = 1f - gy0 / 16f; // flip: item space has y up
        float u0 = su0 / 64f, u1 = su1 / 64f, v0 = sv0 / 64f, v1 = sv1 / 64f;
        vc.vertex(e, x0, y0, z).color(255, 255, 255, 255).texture(u0, v1).overlay(overlay).light(light).normal(e, 0, 0, 1);
        vc.vertex(e, x1, y0, z).color(255, 255, 255, 255).texture(u1, v1).overlay(overlay).light(light).normal(e, 0, 0, 1);
        vc.vertex(e, x1, y1, z).color(255, 255, 255, 255).texture(u1, v0).overlay(overlay).light(light).normal(e, 0, 0, 1);
        vc.vertex(e, x0, y1, z).color(255, 255, 255, 255).texture(u0, v0).overlay(overlay).light(light).normal(e, 0, 0, 1);
    }

    @Override
    public void collectVertices(Consumer<Vector3fc> consumer) {
        consumer.accept(new Vector3f(0.125f, 0, Z));
        consumer.accept(new Vector3f(0.875f, 0, Z));
        consumer.accept(new Vector3f(0.875f, 1, Z));
        consumer.accept(new Vector3f(0.125f, 1, Z));
    }

    @Nullable
    @Override
    public SkinData getData(ItemStack stack) {
        return null; // supplied by ItemModelManagerMixin
    }
}
