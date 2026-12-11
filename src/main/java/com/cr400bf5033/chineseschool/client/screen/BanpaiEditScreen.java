package com.cr400bf5033.chineseschool.client.screen;

import com.cr400bf5033.chineseschool.block.BanpaiBlockEntity;
import com.cr400bf5033.chineseschool.network.BanpaiTextPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;

/**
 * 班牌文字编辑界面：正反两面各一个输入框，分别对应牌子两侧。
 */
public class BanpaiEditScreen extends Screen {

    private final BanpaiBlockEntity banpai;
    private EditBox frontInput;
    private EditBox backInput;

    public BanpaiEditScreen(BanpaiBlockEntity banpai) {
        super(Component.translatable("container.chinese_school.banpai"));
        this.banpai = banpai;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int cy = this.height / 2;

        this.frontInput = new EditBox(this.font, cx - 90, cy - 40, 180, 20,
                Component.translatable("container.chinese_school.banpai.front"));
        this.frontInput.setMaxLength(BanpaiBlockEntity.MAX_LENGTH);
        this.frontInput.setValue(this.banpai.getFrontText());
        this.addRenderableWidget(this.frontInput);

        this.backInput = new EditBox(this.font, cx - 90, cy - 10, 180, 20,
                Component.translatable("container.chinese_school.banpai.back"));
        this.backInput.setMaxLength(BanpaiBlockEntity.MAX_LENGTH);
        this.backInput.setValue(this.banpai.getBackText());
        this.addRenderableWidget(this.backInput);

        this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> this.saveAndClose())
                .bounds(cx - 60, cy + 30, 120, 20).build());
    }

    private void saveAndClose() {
        Minecraft.getInstance().getConnection().send(new ServerboundCustomPayloadPacket(
                new BanpaiTextPayload(this.banpai.getBlockPos(), this.frontInput.getValue(), this.backInput.getValue())));
        this.onClose();
    }
}
