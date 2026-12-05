package com.github.steven23334.maid_seeds.client.gui;

import com.github.steven23334.maid_seeds.network.SetMaidModelSelectionC2SPacket;
import com.github.tartaricacid.touhoulittlemaid.client.gui.entity.model.MaidModelGui;
import com.github.tartaricacid.touhoulittlemaid.client.resource.pojo.MaidModelInfo;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class MaidModelSelectorScreen extends MaidModelGui {
    private final Set<String> selectedModels = new LinkedHashSet<>();
    @Nullable
    private final Screen parent;
    private boolean dirty;

    private MaidModelSelectorScreen(EntityMaid previewMaid, List<String> currentModels, @Nullable Screen parent) {
        super(previewMaid);
        this.selectedModels.addAll(currentModels);
        this.parent = parent;
        if (!this.selectedModels.isEmpty()) {
            previewMaid.setModelId(this.selectedModels.iterator().next());
        }
    }

    public static void open(List<String> currentModels) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        EntityMaid preview = EntityMaid.TYPE.create(mc.level);
        if (preview != null) {
            // 记住打开前的界面（通常是 Steven 的配置书），关闭后返回
            mc.setScreen(new MaidModelSelectorScreen(preview, currentModels, mc.screen));
        }
    }

    @Override
    protected void notifyModelChange(EntityMaid maid, MaidModelInfo info) {
        String id = info.getModelId().toString();
        if (!selectedModels.add(id)) {
            selectedModels.remove(id);
        }
        maid.setIsYsmModel(false);
        maid.setModelId(id);
        this.dirty = true;
    }

    @Override
    protected void openDetailsGui(EntityMaid maid, MaidModelInfo info) {
        notifyModelChange(maid, info);
    }

    @Override
    protected void addModelCustomTips(MaidModelInfo info, List<Component> tooltips) {
        super.addModelCustomTips(info, tooltips);
        boolean selected = selectedModels.contains(info.getModelId().toString());
        tooltips.add(Component.translatable(selected
                        ? "gui.maid_seeds.model_selector.selected"
                        : "gui.maid_seeds.model_selector.unselected")
                .withStyle(selected ? ChatFormatting.GREEN : ChatFormatting.GRAY));
    }

    @Override
    protected void drawRightEntity(GuiGraphics graphics, int posX, int posY, MaidModelInfo info) {
        super.drawRightEntity(graphics, posX, posY, info);
        boolean selected = selectedModels.contains(info.getModelId().toString());
        int color = selected ? 0xFF39D36D : 0xFF7A4A4A;
        graphics.renderOutline(posX - 9, posY - 25, 18, 26, color);
        graphics.fill(posX + 2, posY - 25, posX + 10, posY - 16,
                selected ? 0xE0208A48 : 0xD04A3030);
        graphics.drawString(font, selected ? "✓" : "×", posX + 3, posY - 25,
                selected ? 0xFFFFFFFF : 0xFFFFB0B0, false);
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        int textX = 14;
        int textY = height / 2 - 24;
        graphics.fill(textX - 6, textY - 7, textX + 186, textY + 53, 0xA0181820);
        graphics.renderOutline(textX - 6, textY - 7, 192, 60, 0xFF6E91A7);
        graphics.drawString(font,
                Component.translatable("gui.maid_seeds.model_selector.title"),
                textX, textY, 0xFFFFFF, false);
        graphics.drawString(font,
                Component.translatable("gui.maid_seeds.model_selector.count", selectedModels.size()),
                textX, textY + 13, 0xA0E8FF, false);
        graphics.drawString(font,
                Component.translatable("gui.maid_seeds.model_selector.current",
                        selectedModels.isEmpty() ? "-" : String.join(", ", selectedModels)),
                textX, textY + 26, 0xE8E1A0, false);
        graphics.drawString(font,
                Component.translatable("gui.maid_seeds.model_selector.legend"),
                textX, textY + 39, 0xD8D8D8, false);
        graphics.drawCenteredString(font,
                Component.translatable("gui.maid_seeds.model_selector.help"),
                width / 2, height - 12, 0xB0B0B0);
    }

    @Override
    protected void onClickCloseButton() {
        closeAndReturn();
    }

    @Override
    public void onClose() {
        closeAndReturn();
    }

    private void closeAndReturn() {
        saveIfDirty();
        // 重新打开配置书；没有父界面时直接回到游戏
        Minecraft.getInstance().setScreen(parent);
    }

    @Override
    public void removed() {
        saveIfDirty();
        super.removed();
    }

    private void saveIfDirty() {
        if (dirty) {
            PacketDistributor.sendToServer(
                    new SetMaidModelSelectionC2SPacket(new ArrayList<>(selectedModels)));
            dirty = false;
        }
    }
}