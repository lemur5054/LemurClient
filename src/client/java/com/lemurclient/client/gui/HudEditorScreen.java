
package com.lemurclient.client.gui;

import com.lemurclient.client.config.ClientConfig;
import com.lemurclient.client.hud.HudAnchor;
import com.lemurclient.client.hud.HudElement;
import com.lemurclient.client.hud.HudManager;
import com.lemurclient.client.module.ClientModule;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

public class HudEditorScreen extends Screen {

    private static final int ELEMENT_GAP = 5;
    private static final int SCREEN_MARGIN = 5;
    private static final int POSITION_STEP = 4;
    private static final float SCALE_STEP = 0.1f;
    private static final float MIN_SCALE = 0.5f;
    private static final float MAX_SCALE = 3.0f;

    private final ClientModule targetModule;

    private HudElement selectedElement;
    private boolean dragging;
    private boolean pushOthers;
    private boolean useSavedPositions;

    private double grabOffsetX;
    private double grabOffsetY;

    private Map<HudElement, Placement> fixedPlacements = new IdentityHashMap<>();

    private record Placement(int x, int y, int width, int height) {
    }

    public HudEditorScreen() {
        this(null);
    }

    public HudEditorScreen(ClientModule targetModule) {
        super(Component.literal("Lemur Client HUD Editor"));
        this.targetModule = targetModule;
    }

    private boolean isArmorHud(HudElement element) {
        return element.getModule().getName().equalsIgnoreCase("Armor HUD");
    }

    private boolean isVisible(HudElement element) {
        return !isArmorHud(element)
                && element.getModule().isEnabled()
                && (targetModule == null || element.getModule() == targetModule);
    }

    private boolean overlaps(Placement candidate, List<Placement> placed) {
        for (Placement existing : placed) {
            boolean separated =
                    candidate.x() + candidate.width() + ELEMENT_GAP <= existing.x()
                            || existing.x() + existing.width() + ELEMENT_GAP <= candidate.x()
                            || candidate.y() + candidate.height() + ELEMENT_GAP <= existing.y()
                            || existing.y() + existing.height() + ELEMENT_GAP <= candidate.y();

            if (!separated) {
                return true;
            }
        }

        return false;
    }

    private boolean isInsideScreen(Placement placement) {
        return placement.x() >= SCREEN_MARGIN
                && placement.y() >= SCREEN_MARGIN
                && placement.x() + placement.width() <= width - SCREEN_MARGIN
                && placement.y() + placement.height() <= height - SCREEN_MARGIN;
    }

    private int clampX(int x, int elementWidth) {
        int maxX = Math.max(SCREEN_MARGIN, width - SCREEN_MARGIN - elementWidth);
        return Math.max(SCREEN_MARGIN, Math.min(maxX, x));
    }

    private int clampY(int y, int elementHeight) {
        int maxY = Math.max(SCREEN_MARGIN, height - SCREEN_MARGIN - elementHeight);
        return Math.max(SCREEN_MARGIN, Math.min(maxY, y));
    }

    private Map<HudElement, Placement> calculateSavedLayout() {
        Map<HudElement, Placement> positions = new IdentityHashMap<>();

        for (HudElement element : HudManager.getElements()) {
            if (!isVisible(element)) {
                continue;
            }

            positions.put(
                    element,
                    new Placement(
                            element.getRenderX(width),
                            element.getRenderY(height),
                            Math.max(1, element.getScaledWidth()),
                            Math.max(1, element.getScaledHeight())
                    )
            );
        }

        return positions;
    }

    private Placement findFreePosition(HudElement element, List<Placement> placed) {
        int elementWidth = Math.max(1, element.getScaledWidth());
        int elementHeight = Math.max(1, element.getScaledHeight());

        int preferredX = clampX(element.getRenderX(width), elementWidth);
        int preferredY = clampY(element.getRenderY(height), elementHeight);

        Placement preferred = new Placement(
                preferredX,
                preferredY,
                elementWidth,
                elementHeight
        );

        if (isInsideScreen(preferred) && !overlaps(preferred, placed)) {
            return preferred;
        }

        int maxRadius = width + height;

        for (int radius = 8; radius <= maxRadius; radius += 8) {
            for (int offsetX = -radius; offsetX <= radius; offsetX += 8) {
                int offsetY = radius - Math.abs(offsetX);

                Placement candidate = new Placement(
                        preferredX + offsetX,
                        preferredY + offsetY,
                        elementWidth,
                        elementHeight
                );

                if (isInsideScreen(candidate) && !overlaps(candidate, placed)) {
                    return candidate;
                }

                if (offsetY != 0) {
                    candidate = new Placement(
                            preferredX + offsetX,
                            preferredY - offsetY,
                            elementWidth,
                            elementHeight
                    );

                    if (isInsideScreen(candidate) && !overlaps(candidate, placed)) {
                        return candidate;
                    }
                }
            }
        }

        return preferred;
    }

    private Map<HudElement, Placement> calculateLayout() {
        Map<HudElement, Placement> positions = new IdentityHashMap<>();
        List<Placement> placed = new ArrayList<>();

        for (HudElement element : HudManager.getElements()) {
            if (!isVisible(element)) {
                continue;
            }

            Placement position = findFreePosition(element, placed);
            positions.put(element, position);
            placed.add(position);
        }

        return positions;
    }

    private Placement findPushedDownPosition(
            Placement original,
            List<Placement> placed
    ) {
        int x = clampX(original.x(), original.width());
        int y = clampY(original.y(), original.height());

        boolean wrapped = false;
        int maxAttempts = placed.size() * 2 + 4;

        for (int attempt = 0; attempt < maxAttempts; attempt++) {
            Placement candidate = new Placement(
                    x,
                    y,
                    original.width(),
                    original.height()
            );

            if (!overlaps(candidate, placed) && isInsideScreen(candidate)) {
                return candidate;
            }

            int nextY = y;

            for (Placement existing : placed) {
                boolean horizontalOverlap =
                        candidate.x() < existing.x() + existing.width() + ELEMENT_GAP
                                && candidate.x() + candidate.width() + ELEMENT_GAP > existing.x();

                boolean verticalOverlap =
                        candidate.y() < existing.y() + existing.height() + ELEMENT_GAP
                                && candidate.y() + candidate.height() + ELEMENT_GAP > existing.y();

                if (horizontalOverlap && verticalOverlap) {
                    nextY = Math.max(
                            nextY,
                            existing.y() + existing.height() + ELEMENT_GAP
                    );
                }
            }

            int maxY = height - SCREEN_MARGIN - original.height();

            if (nextY > maxY) {
                if (wrapped) {
                    break;
                }

                y = SCREEN_MARGIN;
                wrapped = true;
            } else {
                y = nextY;
            }
        }

        return new Placement(
                x,
                clampY(y, original.height()),
                original.width(),
                original.height()
        );
    }

    private Placement getSelectedPosition() {
        return new Placement(
                clampX(selectedElement.getRenderX(width), selectedElement.getScaledWidth()),
                clampY(selectedElement.getRenderY(height), selectedElement.getScaledHeight()),
                selectedElement.getScaledWidth(),
                selectedElement.getScaledHeight()
        );
    }

    private Placement findNearestAvailablePosition(Placement desired) {
        List<Placement> occupied = new ArrayList<>();

        for (Map.Entry<HudElement, Placement> entry : fixedPlacements.entrySet()) {
            if (entry.getKey() != selectedElement && isVisible(entry.getKey())) {
                occupied.add(entry.getValue());
            }
        }

        int maxX = Math.max(
                SCREEN_MARGIN,
                width - SCREEN_MARGIN - desired.width()
        );

        int maxY = Math.max(
                SCREEN_MARGIN,
                height - SCREEN_MARGIN - desired.height()
        );

        Placement best = null;
        long bestDistance = Long.MAX_VALUE;

        for (int y = SCREEN_MARGIN; y <= maxY; y += POSITION_STEP) {
            for (int x = SCREEN_MARGIN; x <= maxX; x += POSITION_STEP) {
                Placement candidate = new Placement(
                        x,
                        y,
                        desired.width(),
                        desired.height()
                );

                if (overlaps(candidate, occupied)) {
                    continue;
                }

                long dx = (long) x - desired.x();
                long dy = (long) y - desired.y();
                long distance = dx * dx + dy * dy;

                if (distance < bestDistance) {
                    bestDistance = distance;
                    best = candidate;
                }
            }
        }

        Placement edgeCandidate = new Placement(
                maxX,
                maxY,
                desired.width(),
                desired.height()
        );

        if (!overlaps(edgeCandidate, occupied)) {
            long dx = (long) maxX - desired.x();
            long dy = (long) maxY - desired.y();
            long distance = dx * dx + dy * dy;

            if (distance < bestDistance) {
                best = edgeCandidate;
            }
        }

        return best != null ? best : desired;
    }

    private Map<HudElement, Placement> calculateIndependentDragLayout() {
        Map<HudElement, Placement> positions = new IdentityHashMap<>(fixedPlacements);

        if (selectedElement != null) {
            positions.put(selectedElement, getSelectedPosition());
        }

        return positions;
    }

    private Map<HudElement, Placement> calculatePushDragLayout() {
        Map<HudElement, Placement> positions = new IdentityHashMap<>();
        List<Placement> placed = new ArrayList<>();

        if (selectedElement == null) {
            return positions;
        }

        Placement selectedPosition = getSelectedPosition();

        positions.put(selectedElement, selectedPosition);
        placed.add(selectedPosition);

        List<Map.Entry<HudElement, Placement>> remaining =
                new ArrayList<>(fixedPlacements.entrySet());

        remaining.sort(
                Comparator.comparingInt((Map.Entry<HudElement, Placement> entry) ->
                                entry.getValue().y())
                        .thenComparingInt(entry -> entry.getValue().x())
        );

        for (Map.Entry<HudElement, Placement> entry : remaining) {
            HudElement element = entry.getKey();

            if (!isVisible(element)) {
                continue;
            }

            Placement pushed = findPushedDownPosition(entry.getValue(), placed);

            positions.put(element, pushed);
            placed.add(pushed);
        }

        return positions;
    }

    private Map<HudElement, Placement> calculateDragLayout() {
        return pushOthers
                ? calculatePushDragLayout()
                : calculateIndependentDragLayout();
    }

    private void moveSelectedToMouse(double mouseX, double mouseY) {
        if (selectedElement == null || isArmorHud(selectedElement)) {
            return;
        }

        int elementWidth = selectedElement.getScaledWidth();
        int elementHeight = selectedElement.getScaledHeight();

        int x = clampX((int) Math.round(mouseX - grabOffsetX), elementWidth);
        int y = clampY((int) Math.round(mouseY - grabOffsetY), elementHeight);

        selectedElement.getConfig().setAnchor(HudAnchor.TOP_LEFT);
        selectedElement.getConfig().setOffsetX(x);
        selectedElement.getConfig().setOffsetY(y);
    }

    private void beginDragging(
            HudElement element,
            Placement position,
            double mouseX,
            double mouseY,
            boolean push
    ) {
        Map<HudElement, Placement> basePositions;

        if (push) {
            basePositions = calculateLayout();
        } else if (useSavedPositions && !fixedPlacements.isEmpty()) {
            basePositions = new IdentityHashMap<>(fixedPlacements);
        } else {
            basePositions = calculateLayout();
        }

        selectedElement = element;
        grabOffsetX = mouseX - position.x();
        grabOffsetY = mouseY - position.y();

        selectedElement.getConfig().setAnchor(HudAnchor.TOP_LEFT);
        selectedElement.getConfig().setOffsetX(position.x());
        selectedElement.getConfig().setOffsetY(position.y());

        fixedPlacements = new IdentityHashMap<>();

        for (Map.Entry<HudElement, Placement> entry : basePositions.entrySet()) {
            if (entry.getKey() != selectedElement) {
                fixedPlacements.put(entry.getKey(), entry.getValue());
            }
        }

        pushOthers = push;
        useSavedPositions = !push;
        dragging = true;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        graphics.fill(0, 0, width, height, 0x30000000);

        Map<HudElement, Placement> positions;

        if (dragging) {
            positions = calculateDragLayout();
        } else if (useSavedPositions) {
            positions = new IdentityHashMap<>(fixedPlacements);
        } else {
            positions = calculateLayout();
        }

        for (HudElement element : HudManager.getElements()) {
            if (!isVisible(element)) {
                continue;
            }

            Placement position = positions.get(element);

            if (position != null) {
                element.renderAt(graphics, position.x(), position.y());
            }
        }

        if (selectedElement != null && isVisible(selectedElement)) {
            Placement position = positions.get(selectedElement);

            if (position != null) {
                int x = position.x();
                int y = position.y();
                int w = position.width();
                int h = position.height();

                graphics.fill(x - 1, y - 1, x + w + 1, y, 0xFFFFFFFF);
                graphics.fill(x - 1, y + h, x + w + 1, y + h + 1, 0xFFFFFFFF);
                graphics.fill(x - 1, y, x, y + h, 0xFFFFFFFF);
                graphics.fill(x + w, y, x + w + 1, y + h, 0xFFFFFFFF);
            }
        }

        graphics.drawCenteredString(
                font,
                "Right-click + drag: Move HUD freely without moving other HUDs",
                width / 2,
                12,
                0xFF999999
        );

        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseScrolled(
            double mouseX,
            double mouseY,
            double horizontalAmount,
            double verticalAmount
    ) {
        if (verticalAmount == 0 || selectedElement == null
                || !isVisible(selectedElement)) {
            return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
        }

        Map<HudElement, Placement> positions;

        if (dragging) {
            positions = calculateDragLayout();
        } else if (useSavedPositions) {
            positions = new IdentityHashMap<>(fixedPlacements);
        } else {
            positions = calculateLayout();
        }

        Placement position = positions.get(selectedElement);

        if (position == null
                || mouseX < position.x()
                || mouseX > position.x() + position.width()
                || mouseY < position.y()
                || mouseY > position.y() + position.height()) {
            return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
        }

        float currentScale = selectedElement.getConfig().getScale();

        float newScale = currentScale
                + (verticalAmount > 0 ? SCALE_STEP : -SCALE_STEP);

        newScale = Math.max(MIN_SCALE, Math.min(MAX_SCALE, newScale));

        if (newScale != currentScale) {
            selectedElement.getConfig().setScale(newScale);

            if (useSavedPositions && !dragging) {
                fixedPlacements.put(selectedElement, getSelectedPosition());
            }

            ClientConfig.save();
        }

        return true;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubleClick) {
        if (click.button() == 0 || click.button() == 1) {
            boolean rightClick = click.button() == 1;

            Map<HudElement, Placement> positions;

            if (rightClick && useSavedPositions && !fixedPlacements.isEmpty()) {
                positions = new IdentityHashMap<>(fixedPlacements);
            } else {
                positions = calculateLayout();
            }

            for (int i = HudManager.getElements().size() - 1; i >= 0; i--) {
                HudElement element = HudManager.getElements().get(i);

                if (!isVisible(element)) {
                    continue;
                }

                Placement position = positions.get(element);

                if (position == null) {
                    continue;
                }

                if (click.x() >= position.x()
                        && click.x() <= position.x() + position.width()
                        && click.y() >= position.y()
                        && click.y() <= position.y() + position.height()) {

                    beginDragging(
                            element,
                            position,
                            click.x(),
                            click.y(),
                            !rightClick
                    );

                    return true;
                }
            }

            selectedElement = null;
            dragging = false;
            pushOthers = false;
        }

        return super.mouseClicked(click, doubleClick);
    }

    @Override
    public boolean mouseDragged(
            MouseButtonEvent click,
            double dragX,
            double dragY
    ) {
        if (dragging && selectedElement != null
                && (click.button() == 0 || click.button() == 1)) {
            moveSelectedToMouse(click.x(), click.y());
            return true;
        }

        return super.mouseDragged(click, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent click) {
        if ((click.button() == 0 || click.button() == 1)
                && dragging && selectedElement != null) {

            moveSelectedToMouse(click.x(), click.y());

            if (pushOthers) {
                Map<HudElement, Placement> finalPositions = calculatePushDragLayout();

                for (Map.Entry<HudElement, Placement> entry : finalPositions.entrySet()) {
                    HudElement element = entry.getKey();
                    Placement position = entry.getValue();

                    element.getConfig().setAnchor(HudAnchor.TOP_LEFT);
                    element.getConfig().setOffsetX(position.x());
                    element.getConfig().setOffsetY(position.y());
                }

                fixedPlacements.clear();
                useSavedPositions = false;
            } else {
                Placement desired = getSelectedPosition();
                Placement available = findNearestAvailablePosition(desired);

                selectedElement.getConfig().setAnchor(HudAnchor.TOP_LEFT);
                selectedElement.getConfig().setOffsetX(available.x());
                selectedElement.getConfig().setOffsetY(available.y());

                fixedPlacements.put(selectedElement, available);
                useSavedPositions = true;
            }

            dragging = false;
            pushOthers = false;

            ClientConfig.save();

            return true;
        }

        dragging = false;
        pushOthers = false;

        return super.mouseReleased(click);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
