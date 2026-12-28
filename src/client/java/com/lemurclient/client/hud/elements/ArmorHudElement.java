
package com.lemurclient.client.hud.elements;

import com.lemurclient.client.hud.HudAnchor;
import com.lemurclient.client.hud.HudElement;
import com.lemurclient.client.hud.HudElementConfig;
import com.lemurclient.client.mixin.InventoryMenuAccessor;
import com.lemurclient.client.module.impl.ArmorHudModule;

import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class ArmorHudElement extends HudElement {

    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD,
            EquipmentSlot.CHEST,
            EquipmentSlot.LEGS,
            EquipmentSlot.FEET
    };

    private static final Identifier HOTBAR_TEXTURE =
            Identifier.fromNamespaceAndPath("minecraft", "hud/hotbar");

    private static final Identifier HOTBAR_OFFHAND_LEFT_TEXTURE =
            Identifier.fromNamespaceAndPath("minecraft", "hud/hotbar_offhand_left");

    private static final int STEP = 20;
    private static final int SIZE = 22;
    private static final int HOTBAR_OFFSET = 98;
    private static final int OFFHAND_OFFSET = 29;
    private static final int ATTACK_INDICATOR_OFFSET = 23;
    private static final int WARNING_SIZE = 8;

    private final ArmorHudModule armorModule;

    public ArmorHudElement(ArmorHudModule module) {
        super(module);
        this.armorModule = module;

        getConfig().setAnchor(HudAnchor.HOTBAR_LEFT);
        getConfig().setOffsetX(0);
        getConfig().setOffsetY(0);
        getConfig().setDisplayMode(HudElementConfig.DisplayMode.SINGLE_LINE);
    }

    private boolean isVerticalMode() {
        return !getConfig().isSingleLine();
    }

    private boolean isTopAnchor() {
        return switch (getConfig().getAnchor()) {
            case TOP_LEFT, TOP_CENTER, TOP_RIGHT -> true;
            default -> false;
        };
    }

    private boolean isHotbarAnchor() {
        return getConfig().getAnchor() == HudAnchor.HOTBAR_LEFT
                || getConfig().getAnchor() == HudAnchor.HOTBAR_RIGHT;
    }

    private List<ItemStack> getArmorItems() {
        Minecraft minecraft = Minecraft.getInstance();
        List<ItemStack> items = new ArrayList<>();

        if (minecraft.player == null) {
            return items;
        }

        boolean anyPresent = false;

        for (EquipmentSlot slot : ARMOR_SLOTS) {
            if (!minecraft.player.getItemBySlot(slot).isEmpty()) {
                anyPresent = true;
                break;
            }
        }

        if (armorModule.getWidgetShown() == ArmorHudModule.WidgetShown.IF_ANY_PRESENT
                && !anyPresent) {
            return items;
        }

        for (EquipmentSlot slot : ARMOR_SLOTS) {
            ItemStack stack = minecraft.player.getItemBySlot(slot);

            switch (armorModule.getWidgetShown()) {
                case ALWAYS, IF_ANY_PRESENT -> items.add(stack);
                case NOT_EMPTY -> {
                    if (!stack.isEmpty()) {
                        items.add(stack);
                    }
                }
                case DAMAGED_PIECES -> {
                    if (shouldShowWarning(stack)) {
                        items.add(stack);
                    }
                }
            }
        }

        if (armorModule.isReversed()) {
            Collections.reverse(items);
        }

        return items;
    }

    private int getArmorCount() {
        return getArmorItems().size();
    }

    private int getContentWidth() {
        int count = getArmorCount();

        if (count == 0) {
            return 0;
        }

        return isVerticalMode()
                ? SIZE
                : SIZE + (count - 1) * STEP;
    }

    private int getContentHeight() {
        int count = getArmorCount();

        if (count == 0) {
            return 0;
        }

        return isVerticalMode()
                ? SIZE + (count - 1) * STEP
                : SIZE;
    }

    private int getExtraHeight() {
        if (isVerticalMode()) {
            return 0;
        }

        int extra = 0;

        if (armorModule.isWarningEnabled()) {
            extra = Math.max(
                    extra,
                    WARNING_SIZE + 2 + armorModule.getWarningBobIntensity() / 2
            );
        }

        if (armorModule.getDurabilityDisplay()
                != ArmorHudModule.DurabilityDisplay.BAR) {
            extra = Math.max(
                    extra,
                    Minecraft.getInstance().font.lineHeight + 2
            );
        }

        return extra;
    }

    @Override
    public int getWidth() {
        return getContentWidth();
    }

    @Override
    public int getHeight() {
        return getContentHeight() + getExtraHeight();
    }

    private int getHotbarOffset() {
        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.player == null) {
            return 0;
        }

        HumanoidArm sideArm = getConfig().getAnchor() == HudAnchor.HOTBAR_LEFT
                ? HumanoidArm.LEFT
                : HumanoidArm.RIGHT;

        boolean mainArmOnHudSide =
                minecraft.player.getMainArm() == sideArm;

        if (mainArmOnHudSide
                && minecraft.options.attackIndicator().get()
                == AttackIndicatorStatus.HOTBAR
                && minecraft.player.getAttackStrengthScale(0) < 1.0F) {
            return ATTACK_INDICATOR_OFFSET;
        }

        if (!mainArmOnHudSide
                && !minecraft.player.getOffhandItem().isEmpty()) {
            return OFFHAND_OFFSET;
        }

        return 0;
    }

    @Override
    public int getRenderX(int screenWidth) {
        int width = getScaledWidth();
        int offsetX = getConfig().getOffsetX();
        int hotbarOffset = getHotbarOffset();

        return switch (getConfig().getAnchor()) {
            case HOTBAR_LEFT ->
                    screenWidth / 2 - HOTBAR_OFFSET - hotbarOffset - width - offsetX;
            case HOTBAR_RIGHT ->
                    screenWidth / 2 + HOTBAR_OFFSET + hotbarOffset + offsetX;
            case TOP_CENTER ->
                    (screenWidth - width) / 2 + offsetX;
            case TOP_RIGHT, BOTTOM_RIGHT ->
                    screenWidth - width - offsetX;
            default -> offsetX;
        };
    }

    @Override
    public int getRenderY(int screenHeight) {
        int height = getScaledHeight();

        return switch (getConfig().getAnchor()) {
            case BOTTOM_LEFT, BOTTOM_RIGHT, HOTBAR_LEFT, HOTBAR_RIGHT ->
                    screenHeight - height - getConfig().getOffsetY();
            default -> getConfig().getOffsetY();
        };
    }

    private void renderBackground(
            GuiGraphics graphics,
            int count,
            int yOffset
    ) {
        if (count <= 0 || armorModule.getStyle() == ArmorHudModule.Style.NONE) {
            return;
        }

        int textureWidth = SIZE + (count - 1) * STEP;

        graphics.pose().pushMatrix();

        if (yOffset != 0) {
            graphics.pose().translate(0, yOffset);
        }

        if (isVerticalMode()) {
            graphics.pose().rotate(Mth.HALF_PI);
            graphics.pose().translate(0, -SIZE);
        }

        int color = 0xFFFFFFFF;

        switch (armorModule.getStyle()) {
            case HOTBAR -> {
                graphics.blitSprite(
                        RenderPipelines.GUI_TEXTURED,
                        HOTBAR_TEXTURE,
                        182,
                        22,
                        0,
                        0,
                        0,
                        0,
                        textureWidth - 3,
                        SIZE,
                        color
                );

                graphics.blitSprite(
                        RenderPipelines.GUI_TEXTURED,
                        HOTBAR_TEXTURE,
                        182,
                        22,
                        179,
                        0,
                        textureWidth - 3,
                        0,
                        3,
                        SIZE,
                        color
                );
            }

            case ROUNDED_CORNERS -> {
                if (count > 1) {
                    graphics.blitSprite(
                            RenderPipelines.GUI_TEXTURED,
                            HOTBAR_OFFHAND_LEFT_TEXTURE,
                            29,
                            24,
                            0,
                            1,
                            0,
                            0,
                            3,
                            SIZE,
                            color
                    );

                    graphics.blitSprite(
                            RenderPipelines.GUI_TEXTURED,
                            HOTBAR_TEXTURE,
                            182,
                            22,
                            3,
                            0,
                            3,
                            0,
                            textureWidth - 6,
                            SIZE,
                            color
                    );

                    graphics.blitSprite(
                            RenderPipelines.GUI_TEXTURED,
                            HOTBAR_OFFHAND_LEFT_TEXTURE,
                            29,
                            24,
                            19,
                            1,
                            textureWidth - 3,
                            0,
                            3,
                            SIZE,
                            color
                    );
                } else {
                    graphics.blitSprite(
                            RenderPipelines.GUI_TEXTURED,
                            HOTBAR_OFFHAND_LEFT_TEXTURE,
                            29,
                            24,
                            0,
                            1,
                            0,
                            0,
                            SIZE,
                            SIZE,
                            color
                    );
                }
            }

            case ROUNDED -> {
                if (count > 1) {
                    int borderWidth = (SIZE - STEP) / 2;

                    graphics.blitSprite(
                            RenderPipelines.GUI_TEXTURED,
                            HOTBAR_OFFHAND_LEFT_TEXTURE,
                            29,
                            24,
                            0,
                            1,
                            0,
                            0,
                            SIZE - borderWidth,
                            SIZE,
                            color
                    );

                    for (int i = 1; i < count - 1; i++) {
                        graphics.blitSprite(
                                RenderPipelines.GUI_TEXTURED,
                                HOTBAR_OFFHAND_LEFT_TEXTURE,
                                29,
                                24,
                                borderWidth,
                                1,
                                borderWidth + i * STEP,
                                0,
                                STEP,
                                SIZE,
                                color
                        );
                    }

                    graphics.blitSprite(
                            RenderPipelines.GUI_TEXTURED,
                            HOTBAR_OFFHAND_LEFT_TEXTURE,
                            29,
                            24,
                            1,
                            1,
                            textureWidth - STEP - borderWidth,
                            0,
                            SIZE - borderWidth,
                            SIZE,
                            color
                    );
                } else {
                    graphics.blitSprite(
                            RenderPipelines.GUI_TEXTURED,
                            HOTBAR_OFFHAND_LEFT_TEXTURE,
                            29,
                            24,
                            0,
                            1,
                            0,
                            0,
                            SIZE,
                            SIZE,
                            color
                    );
                }
            }

            case NONE -> {
            }
        }

        graphics.pose().popMatrix();
    }

    private void renderEmptySlot(
            GuiGraphics graphics,
            EquipmentSlot slot,
            int x,
            int y
    ) {
        if (!armorModule.isIconsShown()) {
            return;
        }

        Map<EquipmentSlot, Identifier> textures =
                InventoryMenuAccessor.getEmptySlotTextures();

        Identifier texture = textures.get(slot);

        if (texture != null) {
            graphics.blitSprite(
                    RenderPipelines.GUI_TEXTURED,
                    texture,
                    x,
                    y,
                    16,
                    16
            );
        }
    }

    private int getRemainingPercentage(ItemStack stack) {
        if (!stack.isDamageableItem() || stack.getMaxDamage() <= 0) {
            return 100;
        }

        int remaining = stack.getMaxDamage() - stack.getDamageValue();

        return Math.max(0, remaining * 100 / stack.getMaxDamage());
    }

    private boolean shouldShowWarning(ItemStack stack) {
        return !stack.isEmpty()
                && stack.isDamageableItem()
                && getRemainingPercentage(stack) <= armorModule.getWarningThreshold();
    }

    private void renderDurabilityText(
            GuiGraphics graphics,
            ItemStack stack,
            int x,
            int y,
            boolean below
    ) {
        if (!stack.isDamageableItem()
                || armorModule.getDurabilityDisplay()
                == ArmorHudModule.DurabilityDisplay.BAR) {
            return;
        }

        int remaining = stack.getMaxDamage() - stack.getDamageValue();

        String value = armorModule.getDurabilityDisplay()
                == ArmorHudModule.DurabilityDisplay.PERCENTAGE
                ? getRemainingPercentage(stack) + "%"
                : String.valueOf(remaining);

        int textY = below
                ? y + SIZE + 2
                : y - Minecraft.getInstance().font.lineHeight - 2;

        graphics.drawCenteredString(
                Minecraft.getInstance().font,
                value,
                x + SIZE / 2,
                textY,
                stack.getBarColor()
        );
    }

    private void renderWarning(
            GuiGraphics graphics,
            ItemStack stack,
            int x,
            int y,
            boolean below
    ) {
        if (!armorModule.isWarningEnabled() || !shouldShowWarning(stack)) {
            return;
        }

        int bob = armorModule.getWarningBobIntensity() == 0
                ? 0
                : (int) (Math.abs(Math.sin(Util.getMillis() / 180.0))
                * armorModule.getWarningBobIntensity());

        int warningX = x + (SIZE - WARNING_SIZE) / 2;
        int warningY = below
                ? y + SIZE + 2 + bob
                : y - WARNING_SIZE - 2 - bob;

        graphics.fill(
                warningX,
                warningY,
                warningX + WARNING_SIZE,
                warningY + WARNING_SIZE,
                0xFFFF3030
        );

        graphics.drawCenteredString(
                Minecraft.getInstance().font,
                "!",
                warningX + WARNING_SIZE / 2,
                warningY,
                0xFFFFFFFF
        );
    }

    private void renderArmorPiece(
            GuiGraphics graphics,
            ItemStack stack,
            EquipmentSlot slot,
            int x,
            int y
    ) {
        Minecraft minecraft = Minecraft.getInstance();

        if (stack.isEmpty()) {
            renderEmptySlot(graphics, slot, x + 3, y + 3);
            return;
        }

        graphics.renderItem(stack, x + 3, y + 3);
        graphics.renderItemDecorations(minecraft.font, stack, x + 3, y + 3);

        if (isVerticalMode()) {
            renderDurabilityText(graphics, stack, x + 11, y, true);
            renderWarning(graphics, stack, x + 11, y, false);
        } else {
            boolean extrasBelow = isTopAnchor();

            renderDurabilityText(
                    graphics,
                    stack,
                    x,
                    y,
                    extrasBelow
            );

            renderWarning(
                    graphics,
                    stack,
                    x,
                    y,
                    extrasBelow
            );
        }
    }

    @Override
    protected void renderContent(GuiGraphics graphics) {
        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.player == null) {
            return;
        }

        List<ItemStack> items = getArmorItems();

        if (items.isEmpty()) {
            return;
        }

        int extraHeight = getExtraHeight();

        boolean extrasBelow = isTopAnchor();
        int contentOffsetY = !isVerticalMode() && !extrasBelow
                ? extraHeight
                : 0;

        renderBackground(
                graphics,
                items.size(),
                contentOffsetY
        );

        for (int index = 0; index < items.size(); index++) {
            ItemStack stack = items.get(index);

            EquipmentSlot slot = ARMOR_SLOTS[
                    armorModule.isReversed()
                            ? ARMOR_SLOTS.length - 1 - index
                            : index
                    ];

            int x = isVerticalMode() ? 0 : index * STEP;
            int y = isVerticalMode() ? index * STEP : contentOffsetY;

            renderArmorPiece(
                    graphics,
                    stack,
                    slot,
                    x,
                    y
            );
        }
    }
}
