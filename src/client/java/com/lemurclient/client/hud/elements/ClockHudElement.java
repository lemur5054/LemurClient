package com.lemurclient.client.hud.elements;

import com.lemurclient.client.hud.HudElement;
import com.lemurclient.client.module.impl.ClockModule;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.npc.villager.Villager;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class ClockHudElement extends HudElement {

    private static final int WHITE = 0xFFFFFFFF;
    private static final int GREEN = 0xFF55FF55;
    private static final int YELLOW = 0xFFFFFF55;
    private static final int SEPARATOR_COLOR = 0xFFAAAAAA;
    private static final String SEPARATOR = " | ";

    private final ClockModule clockModule;

    private record HudLine(String text, int color) {
    }

    public ClockHudElement(ClockModule module) {
        super(module);
        this.clockModule = module;
    }

    private String formatTime(int hour, int minute) {
        if (clockModule.isUse24HourTime()) {
            return String.format("%02d:%02d", hour, minute);
        }

        String suffix = hour >= 12 ? "PM" : "AM";
        int displayHour = hour % 12;

        if (displayHour == 0) {
            displayHour = 12;
        }

        return String.format("%d:%02d %s", displayHour, minute, suffix);
    }

    private String getRealTime() {
        LocalTime time = LocalTime.now();
        return formatTime(time.getHour(), time.getMinute());
    }

    private long getDayTicks() {
        Minecraft client = Minecraft.getInstance();

        if (client.level == null) {
            return 0;
        }

        return Math.floorMod(client.level.getDayTime(), 24000L);
    }

    private String getMinecraftTime() {
        long ticks = getDayTicks();
        int totalMinutes = (int) (360 + ticks * 60 / 1000) % 1440;

        return formatTime(totalMinutes / 60, totalMinutes % 60);
    }

    private boolean isVillagerTrading() {
        Minecraft client = Minecraft.getInstance();

        if (client.level == null || client.player == null) {
            return false;
        }

        List<Villager> villagers = client.level.getEntitiesOfClass(
                Villager.class,
                client.player.getBoundingBox().inflate(16)
        );

        for (Villager villager : villagers) {
            if (villager.getTradingPlayer() != null) {
                return true;
            }
        }

        return false;
    }

    private HudLine getVillagerStatus() {
        if (isVillagerTrading()) {
            return new HudLine("Villagers: Trading", GREEN);
        }

        long ticks = getDayTicks();

        if (ticks < 2000) {
            return new HudLine("Villagers: Waking up", YELLOW);
        }

        if (ticks < 9000) {
            return new HudLine("Villagers: Trading", GREEN);
        }

        if (ticks < 11000) {
            return new HudLine("Villagers: Loitering", YELLOW);
        }

        if (ticks < 12000) {
            return new HudLine("Villagers: Going to sleep", YELLOW);
        }

        return new HudLine("Villagers: Sleeping", WHITE);
    }

    private List<HudLine> getLines() {
        List<HudLine> lines = new ArrayList<>();

        if (clockModule.isShowRealTime()) {
            lines.add(new HudLine("IRL: " + getRealTime(), WHITE));
        }

        if (clockModule.isShowMinecraftTime()) {
            lines.add(new HudLine("MC: " + getMinecraftTime(), WHITE));
        }

        if (clockModule.isShowVillagerStatus()) {
            lines.add(getVillagerStatus());
        }

        return lines;
    }

    @Override
    public int getWidth() {
        Minecraft client = Minecraft.getInstance();
        List<HudLine> lines = getLines();

        if (getConfig().isSingleLine()) {
            int width = 0;

            for (int i = 0; i < lines.size(); i++) {
                width += client.font.width(lines.get(i).text());

                if (i < lines.size() - 1) {
                    width += client.font.width(SEPARATOR);
                }
            }

            return width;
        }

        int width = 0;

        for (HudLine line : lines) {
            width = Math.max(width, client.font.width(line.text()));
        }

        return width;
    }

    @Override
    public int getHeight() {
        int lineHeight = Minecraft.getInstance().font.lineHeight;

        if (getConfig().isSingleLine()) {
            return getLines().isEmpty() ? 0 : lineHeight;
        }

        return getLines().size() * lineHeight;
    }

    @Override
    protected void renderContent(GuiGraphics graphics) {
        Minecraft client = Minecraft.getInstance();
        List<HudLine> lines = getLines();

        if (getConfig().isSingleLine()) {
            int x = 0;

            for (int i = 0; i < lines.size(); i++) {
                HudLine line = lines.get(i);

                graphics.drawString(
                        client.font,
                        line.text(),
                        x,
                        0,
                        line.color(),
                        true
                );

                x += client.font.width(line.text());

                if (i < lines.size() - 1) {
                    graphics.drawString(
                            client.font,
                            SEPARATOR,
                            x,
                            0,
                            SEPARATOR_COLOR,
                            true
                    );

                    x += client.font.width(SEPARATOR);
                }
            }

            return;
        }

        for (int i = 0; i < lines.size(); i++) {
            HudLine line = lines.get(i);

            graphics.drawString(
                    client.font,
                    line.text(),
                    0,
                    i * client.font.lineHeight,
                    line.color(),
                    true
            );
        }
    }
}
