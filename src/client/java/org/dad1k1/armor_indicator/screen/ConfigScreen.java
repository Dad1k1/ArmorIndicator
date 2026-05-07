package org.dad1k1.armor_indicator.screen;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.dad1k1.armor_indicator.config.ModConfig;

public class ConfigScreen extends Screen {

    private final Screen parent;

    public ConfigScreen(Screen parent) {
        super(Text.literal("Armor Indicator — Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        ModConfig cfg = ModConfig.getInstance();
        int cx = width / 2;
        int sy = height / 2 - 70;

        addDrawableChild(ButtonWidget.builder(
            makeToggle("Show Top (color compare)", cfg.showTop),
            btn -> {
                cfg.showTop = !cfg.showTop;
                btn.setMessage(makeToggle("Show Top (color compare)", cfg.showTop));
                ModConfig.save();
            }
        ).dimensions(cx - 110, sy, 220, 20).build());

        addDrawableChild(ButtonWidget.builder(
            makeToggle("Show My Armor", cfg.showMyArmor),
            btn -> {
                cfg.showMyArmor = !cfg.showMyArmor;
                btn.setMessage(makeToggle("Show My Armor", cfg.showMyArmor));
                ModConfig.save();
            }
        ).dimensions(cx - 110, sy + 26, 220, 20).build());

        addDrawableChild(ButtonWidget.builder(
            makeToggle("Show Opponent Armor", cfg.showOpponentArmor),
            btn -> {
                cfg.showOpponentArmor = !cfg.showOpponentArmor;
                btn.setMessage(makeToggle("Show Opponent Armor", cfg.showOpponentArmor));
                ModConfig.save();
            }
        ).dimensions(cx - 110, sy + 52, 220, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Position Setup"),
            btn -> { assert client != null; client.setScreen(new PositionConfigScreen(this)); }
        ).dimensions(cx - 110, sy + 78, 220, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Done"),
            btn -> { assert client != null; client.setScreen(parent); }
        ).dimensions(cx - 55, sy + 120, 110, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.renderBackground(context, mouseX, mouseY, delta);

        context.drawCenteredTextWithShadow(textRenderer, this.title, width / 2, 20, 0xFFFFFF);


        super.render(context, mouseX, mouseY, delta);
    }

    private static Text makeToggle(String label, boolean value) {
        String state = value ? "§aON" : "§cOFF";
        return Text.literal(label + ": " + state);
    }
}
