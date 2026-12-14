package com.ultramega.refinedtypes.type.soul;

import com.ultramega.refinedtypes.type.Type;

import com.refinedmods.refinedstorage.api.resource.ResourceKey;
import com.refinedmods.refinedstorage.common.api.support.resource.ResourceRendering;
import com.refinedmods.refinedstorage.common.util.IdentifierUtil;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class SoulResourceRendering implements ResourceRendering {
    private static final DecimalFormat FORMATTER = new DecimalFormat(
        "#,###.###",
        DecimalFormatSymbols.getInstance(Locale.US)
    );

    private static final Identifier WARDEN = Identifier.withDefaultNamespace("textures/entity/warden/warden.png");
    private static final Identifier HEART = Identifier.withDefaultNamespace("textures/entity/warden/warden_heart.png");
    private static final List<Identifier> PARTICLES = IntStream.rangeClosed(0, 10)
        .mapToObj(i -> Identifier.withDefaultNamespace("textures/particle/sculk_soul_" + i + ".png"))
        .toList();

    @Override
    public String formatAmount(final long amount, final boolean withUnits) {
        return (!withUnits ? format(amount) : IdentifierUtil.formatWithUnits(amount));
    }

    @Override
    public Component getDisplayName(final ResourceKey resourceKey) {
        if (resourceKey instanceof SoulResource(Type type)) {
            return type.getDisplayName();
        }
        return Component.empty();
    }

    @Override
    public List<Component> getTooltip(final ResourceKey resourceKey) {
        if (resourceKey instanceof SoulResource(Type type)) {
            return List.of(type.getDisplayName());
        }
        return Collections.emptyList();
    }

    @Override
    public void render(final ResourceKey resource, final GuiGraphicsExtractor graphics, final int x, final int y) {
        if (resource instanceof SoulResource) {
            renderLayers((texture, size, dx, dy, u, v, width, height, srcWidth, srcHeight, color) ->
                graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x + dx, y + dy, u, v, width, height,
                    srcWidth, srcHeight, size, size, color));
        }
    }

    @Override
    public void render(final ResourceKey resource,
                       final PoseStack poseStack,
                       final SubmitNodeCollector nodes,
                       final int light,
                       final long seed) {
        if (!(resource instanceof SoulResource)) {
            return;
        }
        poseStack.pushPose();
        poseStack.scale(0.3F / 16F, 0.3F / 16F, 0.3F / 16F);
        renderLayers((texture, size, dx, dy, u, v, width, height, srcWidth, srcHeight, color) -> {
            nodes.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(texture), (pose, buffer) -> {
                final float x = dx - 8;
                final float y = 8 - dy;
                vertex(buffer, pose, x, y - height, u, v + srcHeight, size, light, color);
                vertex(buffer, pose, x + width, y - height, u + srcWidth, v + srcHeight, size, light, color);
                vertex(buffer, pose, x + width, y, u + srcWidth, v, size, light, color);
                vertex(buffer, pose, x, y, u, v, size, light, color);
            });
            poseStack.translate(0, 0, 0.05F);
        });
        poseStack.popPose();
    }

    /**
     * Adapted from <a href="https://github.com/InnovativeOnlineIndustries/Soulplied-Energistics/blob/3ba158d730c35e6b7b7e1d403659f0a1e621d0af/src/main/java/com/buuz135/soulplied_energistics/client/SoulKeyRenderHandler.java#L31">SoulKeyRenderHandler</a>.
     */
    private static void renderLayers(final LayerRenderer renderer) {
        final var level = Minecraft.getInstance().level;
        final long time = level == null ? 0 : level.getGameTime();
        final int alpha = 255 - (int) (time % 30) * 8;
        renderer.draw(WARDEN, 128, 0, 0, 12, 14, 16, 16, 16, 16, 0xFFFFFFFF);
        renderer.draw(HEART, 128, -1, -1, 11, 13, 18, 18, 18, 18, (alpha << 24) | 0xFFFFFF);
        final int ribs = 11 + (int) (5 * Math.cos((time % 80) * Math.PI / 40));
        renderer.draw(WARDEN, 128, 0, -1, 91, 13, ribs, 18, 17, 18, 0xFFFFFFFF);
        renderer.draw(WARDEN, 128, 16 - ribs, -1, 108, 31, ribs, 18, -17, -18, 0xFFFFFFFF);
        final int age = (int) (time % 48);
        if (age < PARTICLES.size() * 3) {
            renderer.draw(PARTICLES.get(age / 3), 16, 0, 3 - age / 3, 0, 0, 16, 16, 16, 16, 0xFFFFFFFF);
        }
    }

    private static void vertex(final VertexConsumer buffer,
                               final PoseStack.Pose pose,
                               final float x,
                               final float y,
                               final float u,
                               final float v,
                               final int size,
                               final int light,
                               final int color) {
        buffer.addVertex(pose, x, y, 0)
            .setColor(color)
            .setUv(u / size, v / size)
            .setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(light)
            .setNormal(pose, 0, 0, 1);
    }

    public static String format(final long amount) {
        return FORMATTER.format(amount);
    }

    @FunctionalInterface
    private interface LayerRenderer {
        void draw(Identifier texture, int size, int x, int y, int u, int v, int width, int height, int srcWidth, int srcHeight, int color);
    }
}
