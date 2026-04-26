package com.xiaoze_qwq_.sterile.egg.screen;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class SterilizerScreen extends HandledScreen<SterilizerScreenHandler> {
    private static final Identifier TEXTURE = Identifier.of("sterile-egg", "textures/gui/container/sterilizer.png");

    public SterilizerScreen(SterilizerScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
        this.backgroundWidth = 176;
        this.backgroundHeight = 166;
    }

    @Override
    protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
        context.drawTexture(TEXTURE, this.x, this.y, 0, 0, this.backgroundWidth, this.backgroundHeight);

        // 绘制单个进度条（位置根据你 GUI 上的箭头/火焰区域调整）
        int progress = handler.getProgress();
        if (progress > 0) {
            // 这里示例：箭头在三个输入槽右侧，例如 x=65, y=48，宽度 22 像素
            int progressX = this.x + 65;
            int progressY = this.y + 48;
            context.drawTexture(TEXTURE, progressX, progressY, 176, 0, progress, 16);
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);
        drawMouseoverTooltip(context, mouseX, mouseY);
    }

    @Override
    protected void init() {
        super.init();
        titleX = (backgroundWidth - textRenderer.getWidth(title)) / 2;
    }
}