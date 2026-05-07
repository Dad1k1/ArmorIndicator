package org.dad1k1.armor_indicator.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import org.dad1k1.armor_indicator.config.ModConfig;

public class ArmorHudRenderer {

    public static final int BOX_WIDTH  = 50;
    public static final int ROW_H      = 18;
    public static final int BOX_HEIGHT = ROW_H * 4;

    public static final EquipmentSlot[] ARMOR_SLOTS = {
        EquipmentSlot.HEAD, EquipmentSlot.CHEST,
        EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    public static void render(DrawContext ctx, RenderTickCounter tc) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;
        if (mc.options.hudHidden) return;

        ModConfig cfg = ModConfig.getInstance();
        PlayerEntity me  = mc.player;
        PlayerEntity opp = findOpponent(mc, me);

        if (cfg.showMyArmor) {
            renderPanel(ctx, mc, cfg.myArmorX, cfg.myArmorY, me, opp, cfg.showTop);
        }
        if (cfg.showOpponentArmor && opp != null) {
            renderPanel(ctx, mc, cfg.opponentArmorX, cfg.opponentArmorY, opp, null, false);
        }
    }

    public static void renderPanel(DrawContext ctx, MinecraftClient mc,
                                    int x, int y,
                                    PlayerEntity player, PlayerEntity opponent,
                                    boolean showTop) {
        String label = (player == mc.player) ? "My" : player.getName().getString();

        drawFrame(ctx, mc, x, y, label);

        int rowY = y;
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            ItemStack stack = player.getEquippedStack(slot);
            if (stack.isEmpty()) {
                rowY += ROW_H;
                continue;
            }

            ctx.drawItem(stack, x, rowY);

            int cur = stack.getMaxDamage() - stack.getDamage();
            int color = 0xFFFFFFFF;

            if (showTop && opponent != null) {
                ItemStack oppStack = opponent.getEquippedStack(slot);
                if (!oppStack.isEmpty() && oppStack.isDamageable()) {
                    int oppCur = oppStack.getMaxDamage() - oppStack.getDamage();
                    if      (cur < oppCur) color = 0xFFFF5555;
                    else if (cur > oppCur) color = 0xFF55FF88;
                }
            }

            ctx.drawText(mc.textRenderer, String.valueOf(cur), x + 18, rowY + 4, color, true);
            rowY += ROW_H;
        }
    }

    private static void drawFrame(DrawContext ctx, MinecraftClient mc, int x, int y, String label) {
        int w = BOX_WIDTH;
        int h = BOX_HEIGHT;
        int c = 0x80FFFFFF;

        ctx.fill(x - 1, y - 1, x + w + 1, y, c);
        ctx.fill(x - 1, y + h, x + w + 1, y + h + 1, c);
        ctx.fill(x - 1, y, x, y + h, c);
        ctx.fill(x + w, y, x + w + 1, y + h, c);

        if (label != null && !label.isEmpty()) {
            ctx.drawTextWithShadow(mc.textRenderer, label, x + 2, y - 10, 0xFFFFFFFF);
        }
    }

    public static PlayerEntity findOpponent(MinecraftClient mc, PlayerEntity me) {
        if (mc.targetedEntity instanceof PlayerEntity p && p != me) return p;
        PlayerEntity nearest = null;
        double minDist = Double.MAX_VALUE;
        for (PlayerEntity p : mc.world.getPlayers()) {
            if (p == me) continue;
            double d = me.squaredDistanceTo(p);
            if (d < minDist) { minDist = d; nearest = p; }
        }
        return nearest;
    }

    public static String getOpponentName(MinecraftClient mc) {
        if (mc.player == null || mc.world == null) return "Opponent";
        PlayerEntity opp = findOpponent(mc, mc.player);
        return opp != null ? opp.getName().getString() : "Opponent";
    }
}
