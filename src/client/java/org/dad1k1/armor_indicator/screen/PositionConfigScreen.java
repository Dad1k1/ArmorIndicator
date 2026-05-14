package org.dad1k1.armor_indicator.screen;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.dad1k1.armor_indicator.config.ModConfig;
import org.dad1k1.armor_indicator.hud.ArmorHudRenderer;

public class PositionConfigScreen extends Screen {

    private final Screen parent;
    private boolean draggingMy = false;
    private boolean draggingOpp = false;
    private int dragOffsetX = 0;
    private int dragOffsetY = 0;

    public PositionConfigScreen(Screen parent) {
        super(Text.literal("Setup"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int cx = width / 2;
        int sy = height - 30;

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Done"),
            btn -> {
                ModConfig.save();
                assert client != null;
                client.setScreen(parent);
            }
        ).dimensions(cx - 55, sy, 110, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.renderBackground(context, mouseX, mouseY, delta);

        ModConfig cfg = ModConfig.getInstance();
        MinecraftClient mc = MinecraftClient.getInstance();

        if (cfg.showMyArmor) {
            boolean hover = isMouseOver(mouseX, mouseY, cfg.myArmorX, cfg.myArmorY);
            drawPreview(context, mc, cfg.myArmorX, cfg.myArmorY, "My", hover || draggingMy);
        }

        if (cfg.showOpponentArmor) {
            String name = ArmorHudRenderer.getOpponentName(mc);
            boolean hover = isMouseOver(mouseX, mouseY, cfg.opponentArmorX, cfg.opponentArmorY);
            drawPreview(context, mc, cfg.opponentArmorX, cfg.opponentArmorY, name, hover || draggingOpp);
        }

        context.drawCenteredTextWithShadow(textRenderer, this.title, width / 2, 20, 0xFFFFFF);

        context.drawCenteredTextWithShadow(textRenderer,
            Text.literal("Drag"),
            width / 2, 40, 0x888888);

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);

        ModConfig cfg = ModConfig.getInstance();

        if (cfg.showMyArmor && isMouseOver((int)mouseX, (int)mouseY, cfg.myArmorX, cfg.myArmorY)) {
            draggingMy = true;
            dragOffsetX = (int)mouseX - cfg.myArmorX;
            dragOffsetY = (int)mouseY - cfg.myArmorY;
            return true;
        }

        if (cfg.showOpponentArmor && isMouseOver((int)mouseX, (int)mouseY, cfg.opponentArmorX, cfg.opponentArmorY)) {
            draggingOpp = true;
            dragOffsetX = (int)mouseX - cfg.opponentArmorX;
            dragOffsetY = (int)mouseY - cfg.opponentArmorY;
            return true;
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) {
            draggingMy = false;
            draggingOpp = false;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (button != 0) return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);

        ModConfig cfg = ModConfig.getInstance();

        if (draggingMy) {
            cfg.myArmorX = Math.max(0, Math.min(width - ArmorHudRenderer.BOX_WIDTH, (int)mouseX - dragOffsetX));
            cfg.myArmorY = Math.max(0, Math.min(height - ArmorHudRenderer.BOX_HEIGHT, (int)mouseY - dragOffsetY));
            return true;
        }

        if (draggingOpp) {
            cfg.opponentArmorX = Math.max(0, Math.min(width - ArmorHudRenderer.BOX_WIDTH, (int)mouseX - dragOffsetX));
            cfg.opponentArmorY = Math.max(0, Math.min(height - ArmorHudRenderer.BOX_HEIGHT, (int)mouseY - dragOffsetY));
            return true;
        }

        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    private boolean isMouseOver(int mouseX, int mouseY, int x, int y) {
        int w = ArmorHudRenderer.BOX_WIDTH;
        int h = ArmorHudRenderer.BOX_HEIGHT;
        return mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
    }

    private void drawPreview(DrawContext ctx, MinecraftClient mc, int x, int y, String label, boolean highlight) {
        int w = ArmorHudRenderer.BOX_WIDTH;
        int h = ArmorHudRenderer.BOX_HEIGHT;
        int c = highlight ? 0xFFFFAA00 : 0xAAFFFFFF;

        ctx.fill(x, y, x + w, y + h, 0x80000000);

        ctx.fill(x - 1, y - 1, x + w + 1, y, c);
        ctx.fill(x - 1, y + h, x + w + 1, y + h + 1, c);
        ctx.fill(x - 1, y, x, y + h, c);
        ctx.fill(x + w, y, x + w + 1, y + h, c);

        if (label != null && !label.isEmpty()) {
            ctx.drawTextWithShadow(mc.textRenderer, label, x + 2, y - 10, 0xFFFFFFFF);
        }

        ctx.drawCenteredTextWithShadow(mc.textRenderer, "Preview", x + w / 2, y + h / 2 - 4, 0xFFFFFFFF);
    }
}
