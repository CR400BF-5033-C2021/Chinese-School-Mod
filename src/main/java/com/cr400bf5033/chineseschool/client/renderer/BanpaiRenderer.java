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
 * 班牌渲染器：把班级名称竖排画在牌面中央，牌子的两面都能看到。
 *
 * <p>牌面垂直于墙面，板身位于 x 6.9~8.9（相对方块中心 -0.0688 ~ +0.0563）。
 * 每一侧都会用两个相反朝向各画一次，由背面剔除决定哪一份可见，
 * 这样不必依赖「文字平面法线是 +Z 还是 -Z」的判断。</p>
 */
public class BanpaiRenderer implements BlockEntityRenderer<BanpaiBlockEntity, BanpaiRenderer.State> {

    /** 文字占牌面高度的比例上限（牌高 14px = 0.875 格）。 */
    private static final float MAX_TEXT_HEIGHT = 0.82F;

    /** 常规字号。 */
    private static final float BASE_SCALE = 0.013F;

    /** 牌面两侧相对方块中心的 x 偏移（再各外推 0.0025 格避免与板面共面）。 */
    private static final float EAST_OFFSET = 0.0563F + 0.0025F;
    private static final float WEST_OFFSET = -(0.0688F + 0.0025F);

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
        String text = state.text;
        // 字数多时自动缩小，避免超出牌面
        float lineHeight = font.lineHeight;
        float scale = Math.min(BASE_SCALE, MAX_TEXT_HEIGHT / (text.length() * lineHeight));
        float totalHeight = text.length() * lineHeight;

        pose.pushPose();
        pose.translate(0.5F, 0.5F, 0.5F);
        pose.mulPose(new org.joml.Matrix4f().rotateY((float) Math.toRadians(-state.facing.toYRot())));
        // 牌面垂直于墙面（法线沿 ±X）：文字转 90 度让字面与板面平行
        pose.mulPose(new org.joml.Matrix4f().rotateY((float) Math.toRadians(90.0)));
        pose.scale(-scale, -scale, scale);

        for (int i = 0; i < text.length(); i++) {
            FormattedCharSequence piece = FormattedCharSequence.forward(String.valueOf(text.charAt(i)), Style.EMPTY);
            float width = font.width(piece);
            // SEE_THROUGH：关闭深度测试，从牌子的任意一侧都能看到
            collector.submitText(pose, -width / 2.0F, i * lineHeight - totalHeight / 2.0F, piece,
                    false, Font.DisplayMode.SEE_THROUGH, state.lightCoords, 0xFF000000, 0, 0);
        }
        pose.popPose();
    }
}
