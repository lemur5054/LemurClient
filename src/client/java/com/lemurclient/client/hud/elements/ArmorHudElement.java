
package com.lemurclient.client.hud.elements;

import com.lemurclient.client.hud.HudAnchor;
import com.lemurclient.client.hud.HudElement;
import com.lemurclient.client.hud.HudElementConfig;
import com.lemurclient.client.module.impl.ArmorHudModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class ArmorHudElement extends HudElement {

    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD,
            EquipmentSlot.CHEST,
            EquipmentSlot.LEGS,
            EquipmentSlot.FEET
    };

    private static final Identifier HOTBAR_TEXTURE =
            Identifier.fromNamespaceAndPath("minecraft", "hud/hotbar");

    private static final int SLOT_SIZE = 20;
    private static final int HEIGHT = 22;
    private static final int PADDING = 2;
    private static final int OFFHAND_SLOT_WIDTH = 29;
    private static final int OFFHAND_GAP = 4;
    private static final int VERTICAL_ICON_OFFSET = 2;

    public ArmorHudElement(ArmorHudModule module) {
        super(module);

        getConfig().setAnchor(HudAnchor.HOTBAR_LEFT);
        getConfig().setOffsetX(0);
        getConfig().setOffsetY(0);
        getConfig().setDisplayMode(HudElementConfig.DisplayMode.SINGLE_LINE);
    }

    private boolean isVerticalMode() {
        return !getConfig().isSingleLine();
    }

    private List<ItemStack> getEquippedArmor() {
        Minecraft minecraft = Minecraft.getInstance();
        List<ItemStack> equipped = new ArrayList<>();

        if (minecraft.player == null) {
            return equipped;
        }

        for (EquipmentSlot slot : ARMOR_SLOTS) {
            ItemStack stack = minecraft.player.getItemBySlot(slot);

            if (!stack.isEmpty()) {
                equipped.add(stack);
            }
        }

        return equipped;
    }

    @Override
    public int getWidth() {
        int count = getEquippedArmor().size();

        if (isVerticalMode()) {
            return HEIGHT;
        }

        return Math.max(1, count) * SLOT_SIZE + PADDING;
    }

    @Override
    public int getHeight() {
        int count = getEquippedArmor().size();

        if (isVerticalMode()) {
            return Math.max(1, count) * SLOT_SIZE + PADDING;
        }

        return HEIGHT;
    }

    @Override
    public int getRenderX(int screenWidth) {
        int x = super.getRenderX(screenWidth);
        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.player != null
                && !minecraft.player.getOffhandItem().isEmpty()
                && getConfig().getAnchor() == HudAnchor.HOTBAR_LEFT) {
            x -= OFFHAND_SLOT_WIDTH + OFFHAND_GAP;
        }

        return x;
    }

    private void renderBackground(GuiGraphics graphics, int width, int height) {
        if (!isVerticalMode()) {
            graphics.blitSprite(
                    RenderPipelines.GUI_TEXTURED,
                    HOTBAR_TEXTURE,
                    0,
                    0,
                    width,
                    height
            );
            return;
        }

        graphics.pose().pushMatrix();
        graphics.pose().translate(width / 2.0f, height / 2.0f);
        graphics.pose().rotate((float) (Math.PI / 2.0));

        graphics.blitSprite(
                RenderPipelines.GUI_TEXTURED,
                HOTBAR_TEXTURE,
                -height / 2,
                -width / 2,
                height,
                width
        );

        graphics.pose().popMatrix();
    }

    @Override
    protected void renderContent(GuiGraphics graphics) {
        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.player == null) {
            return;
        }

        List<ItemStack> equipped = getEquippedArmor();

        if (equipped.isEmpty()) {
            return;
        }

        int width = getWidth();
        int height = getHeight();

        renderBackground(graphics, width, height);

        for (int index = 0; index < equipped.size(); index++) {
            ItemStack stack = equipped.get(index);

            int x = isVerticalMode()
                    ? PADDING / 2 + VERTICAL_ICON_OFFSET
                    : PADDING / 2 + index * SLOT_SIZE;

            int y = isVerticalMode()
                    ? PADDING / 2 + index * SLOT_SIZE
                    : 3;

            graphics.renderItem(stack, x, y);
            graphics.renderItemDecorations(minecraft.font, stack, x, y);
        }
    }
}
