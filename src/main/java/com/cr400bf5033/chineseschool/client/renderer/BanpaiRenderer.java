package com.cr400bf5033.chineseschool.client.renderer;

import com.cr400bf5033.chineseschool.block.BanpaiBlock;
import com.cr400bf5033.chineseschool.block.BanpaiBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.phys.Vec3;

/**
 * 班牌渲染器：正反两面各自绘制自己的文字（与原版悬挂告示牌一致）。
 *
 * <p>关键点：原版告示牌用的是 {@link Font.DisplayMode#POLYGON_OFFSET}，
 * 这样字面不会和板面 z-fighting；每面都按两个相反朝向各提交一次，
 * 由背面剔除挑出朝向观察者的那一份。</p>
 */
public class BanpaiRenderer implements BlockEntityRenderer<BanpaiBlockEntity, BanpaiRenderer.State> {

    /** 文字占牌面高度的比例上限（牌高 14px = 0.875 格）。 */
    private static final float MAX_TEXT_HEIGHT = 0.82F;

    /** 常规字号。 */
    private static final float BASE_SCALE = 0.013F;

    /** 牌面两侧相对方块中心的 x 距离（含 0.0025 格外推）。 */
    private static final float SIDE_DISTANCE = 0.070F;

    /** 渲染状态。 */
    public static class State extends BlockEntityRenderState {
        public String front = "";
        public String back = "";
        public Direction facing = Direction.NORTH;
    }

    public BanpaiRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(BanpaiBlockEntity banpai, State state, float partialTick, Vec3 cameraPos,
                                   ModelFeatureRenderer.CrumblingOverlay overlay) {
        BlockEntityRenderer.super.extractRenderState(banpai, state, partialTick, cameraPos, overlay);
        state.front = banpai.getFrontText();
        state.back = banpai.getBackText();
        state.facing = banpai.getBlockState().getValue(BanpaiBlock.FACING);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        Font font = Minecraft.getInstance().font;
        pose.pushPose();
        pose.translate(0.5F, 0.5F, 0.5F);
        pose.mulPose(new org.joml.Matrix4f().rotateY((float) Math.toRadians(-state.facing.toYRot())));
        // 牌面法线沿 ±X：一面朝 +X，另一面朝 -X
        drawFace(pose, collector, font, state, state.front, SIDE_DISTANCE);
        drawFace(pose, collector, font, state, state.back, -SIDE_DISTANCE);
        pose.popPose();
    }

    /** 在距离方块中心 distance（沿 X 轴）的位置绘制该面的竖排文字。 */
    private static void drawFace(PoseStack pose, SubmitNodeCollector collector, Font font, State state,
                                 String text, float distance) {
        if (text == null || text.isEmpty()) {
            return;
        }
        float lineHeight = font.lineHeight;
        float scale = Math.min(BASE_SCALE, MAX_TEXT_HEIGHT / (text.length() * lineHeight));
        float totalHeight = text.length() * lineHeight;

        // 两个相反朝向各画一次，保证从这一侧总能看到正字
        for (float rotation : new float[]{90.0F, 270.0F}) {
            pose.pushPose();
            pose.translate(distance, 0.0F, 0.0F);
            pose.mulPose(new org.joml.Matrix4f().rotateY((float) Math.toRadians(rotation)));
            pose.scale(-scale, -scale, scale);
            for (int i = 0; i < text.length(); i++) {
                FormattedCharSequence piece = FormattedCharSequence.forward(String.valueOf(text.charAt(i)), Style.EMPTY);
                float width = font.width(piece);
                collector.submitText(pose, -width / 2.0F, i * lineHeight - totalHeight / 2.0F, piece,
                        false, Font.DisplayMode.POLYGON_OFFSET, state.lightCoords, 0xFF000000, 0, 0);
            }
            pose.popPose();
        }
    }
}
