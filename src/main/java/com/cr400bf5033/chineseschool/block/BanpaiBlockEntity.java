package com.cr400bf5033.chineseschool.block;

import com.cr400bf5033.chineseschool.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * 班牌的方块实体：正反两面各存一份班级名称（与原版告示牌一致），并同步给客户端渲染。
 */
public class BanpaiBlockEntity extends BlockEntity {

    /** 单面名称最大长度。 */
    public static final int MAX_LENGTH = 12;

    private String frontText = "";
    private String backText = "";

    public BanpaiBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BANPAI.get(), pos, state);
    }

    public String getFrontText() {
        return this.frontText;
    }

    public String getBackText() {
        return this.backText;
    }

    /** 同时设置两面文字。 */
    public void setTexts(String front, String back) {
        this.frontText = sanitize(front);
        this.backText = sanitize(back);
        this.setChanged();
        if (this.level != null && !this.level.isClientSide()) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_ALL);
        }
    }

    private static String sanitize(String text) {
        String trimmed = text == null ? "" : text.strip();
        if (trimmed.length() > MAX_LENGTH) {
            trimmed = trimmed.substring(0, MAX_LENGTH);
        }
        return trimmed;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putString("FrontText", this.frontText);
        output.putString("BackText", this.backText);
    }

    @Override
    public void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.frontText = input.getStringOr("FrontText", "");
        this.backText = input.getStringOr("BackText", "");
    }

    /** 让客户端在区块加载/更新时拿到两面的文字。 */
    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putString("FrontText", this.frontText);
        tag.putString("BackText", this.backText);
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
