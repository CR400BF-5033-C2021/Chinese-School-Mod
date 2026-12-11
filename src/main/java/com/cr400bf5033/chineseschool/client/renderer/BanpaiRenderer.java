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
 * 班牌渲染器：把班级名称竖排画在牌面中央（正反两面都画）。
 */
public class BanpaiRenderer implements BlockEntityRenderer<BanpaiBlockEntity, BanpaiRenderer.State> {

    /** 文字占牌面高度的比例上限（牌高 14px = 0.875 格）。 */
    private static final float MAX_TEXT_HEIGHT = 0.82F;

    /** 常规字号。 */
    private static final float BASE_SCALE = 0.013F;

    /** 渲染状态。 */
    public static class State extends BlockEntityRenderState {
        public String text = "";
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
        state.text = banpai.getText();
        state.facing = banpai.getBlockState().getValue(BanpaiBlock.FACING);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.text == null || state.text.isEmpty()) {
            return;
        }
        Font font = Minecraft.getInstance().font;

        pose.pushPose();
        pose.translate(0.5F, 0.5F, 0.5F);
        pose.mulPose(new org.joml.Matrix4f().rotateY((float) Math.toRadians(-state.facing.toYRot())));
        // 牌面垂直于墙面：两侧各画一份，沿各自法线（+Z 方向）推到板面外侧
        // 牌面在 x 6.9~8.9（相对方块中心为 -0.0688 ~ +0.0563），两侧偏移不同
        drawSide(pose, collector, font, state, 90.0F, 0.0583F);
        drawSide(pose, collector, font, state, 270.0F, 0.0708F);
        pose.popPose();
    }

    /** 在牌面的一侧绘制竖排文字；distance 为沿该侧法线推出的距离。 */
    private static void drawSide(PoseStack pose, SubmitNodeCollector collector, Font font, State state,
                                 float rotation, float distance) {
        String text = state.text;
        if (text.isEmpty()) {
            return;
        }
        float lineHeight = font.lineHeight;
        // 字数多时自动缩小，避免超出牌面
        float scale = Math.min(BASE_SCALE, MAX_TEXT_HEIGHT / (text.length() * lineHeight));

        pose.pushPose();
        pose.mulPose(new org.joml.Matrix4f().rotateY((float) Math.toRadians(rotation)));
        pose.translate(0.0F, 0.0F, distance);
        pose.scale(-scale, -scale, scale);

        float totalHeight = text.length() * lineHeight;
        for (int i = 0; i < text.length(); i++) {
            FormattedCharSequence piece = FormattedCharSequence.forward(String.valueOf(text.charAt(i)), Style.EMPTY);
            float width = font.width(piece);
            collector.submitText(pose, -width / 2.0F, i * lineHeight - totalHeight / 2.0F, piece,
                    false, Font.DisplayMode.NORMAL, state.lightCoords, 0xFF000000, 0, 0);
        }
        pose.popPose();
    }
}
