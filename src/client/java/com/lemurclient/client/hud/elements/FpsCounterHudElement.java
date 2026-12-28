package com.lemurclient.client.hud.elements;

import com.lemurclient.client.hud.HudElement;
import com.lemurclient.client.module.impl.FpsCounterModule;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FpsCounterHudElement extends HudElement {

    private static final long SAMPLE_WINDOW = 5_000_000_000L;
    private static final long UPDATE_INTERVAL = 250_000_000L;
    private static final String SEPARATOR = " | ";
    private static final int TEXT_COLOR = 0xFFFFFFFF;
    private static final int SEPARATOR_COLOR = 0xFFAAAAAA;

    private final FpsCounterModule module;
    private final ArrayDeque<FrameSample> samples = new ArrayDeque<>();

    private long lastFrameTime;
    private long lastCalculationTime;

    private int averageFps;
    private int onePercentLow;
    private int halfPercentLow;

    public FpsCounterHudElement(FpsCounterModule module) {
        super(module);
        this.module = module;
    }

    private record FrameSample(long timestamp, long duration) {}

    private void updateSamples() {
        long now = System.nanoTime();

        if (lastFrameTime != 0) {
            long duration = now - lastFrameTime;
            if (duration > 0) {
                samples.addLast(new FrameSample(now, duration));
            }
        }

        lastFrameTime = now;

        while (!samples.isEmpty()
                && now - samples.peekFirst().timestamp() > SAMPLE_WINDOW) {
            samples.removeFirst();
        }

        if (now - lastCalculationTime >= UPDATE_INTERVAL) {
            calculateStatistics();
            lastCalculationTime = now;
        }
    }

    private void calculateStatistics() {
        if (samples.isEmpty()) {
            averageFps = 0;
            onePercentLow = 0;
            halfPercentLow = 0;
            return;
        }

        long totalDuration = 0;
        List<Long> durations = new ArrayList<>(samples.size());

        for (FrameSample sample : samples) {
            totalDuration += sample.duration();
            durations.add(sample.duration());
        }

        if (totalDuration > 0) {
            averageFps = (int) Math.round(
                    samples.size() * 1_000_000_000.0 / totalDuration
            );
        }

        durations.sort(Collections.reverseOrder());

        onePercentLow = calculateLow(durations, 0.001);
        halfPercentLow = calculateLow(durations, 0.0005);
    }

    private int calculateLow(List<Long> durations, double percentage) {
        if (durations.isEmpty()) {
            return 0;
        }

        int count = Math.max(
                1,
                (int) Math.ceil(durations.size() * percentage)
        );

        long total = 0;

        for (int i = 0; i < count; i++) {
            total += durations.get(i);
        }

        double averageDuration = total / (double) count;

        return (int) Math.round(
                1_000_000_000.0 / averageDuration
        );
    }

    private List<String> getLines() {
        Minecraft client = Minecraft.getInstance();
        List<String> lines = new ArrayList<>();

        lines.add("FPS: " + client.getFps());

        if (module.isShowAverageFps()) {
            lines.add("Avg: " + averageFps);
        }

        if (module.isShowOnePercentLow()) {
            lines.add("0.1: " + onePercentLow);
        }

        if (module.isShowHalfPercentLow()) {
            lines.add("0.05: " + halfPercentLow);
        }

        return lines;
    }

    @Override
    public int getWidth() {
        Minecraft client = Minecraft.getInstance();
        List<String> lines = getLines();

        if (getConfig().isSingleLine()) {
            int width = 0;

            for (int i = 0; i < lines.size(); i++) {
                width += client.font.width(lines.get(i));

                if (i < lines.size() - 1) {
                    width += client.font.width(SEPARATOR);
                }
            }

            return width;
        }

        int width = 0;

        for (String line : lines) {
            width = Math.max(width, client.font.width(line));
        }

        return width;
    }

    @Override
    public int getHeight() {
        int lineHeight = Minecraft.getInstance().font.lineHeight;

        if (getConfig().isSingleLine()) {
            return lineHeight;
        }

        return lineHeight * getLines().size();
    }

    @Override
    protected void renderContent(GuiGraphics graphics) {
        if (module.isShowAverageFps()
                || module.isShowOnePercentLow()
                || module.isShowHalfPercentLow()) {
            updateSamples();
        }

        Minecraft client = Minecraft.getInstance();
        List<String> lines = getLines();

        if (getConfig().isSingleLine()) {
            int x = 0;

            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i);

                graphics.drawString(
                        client.font,
                        line,
                        x,
                        0,
                        TEXT_COLOR,
                        true
                );

                x += client.font.width(line);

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
            graphics.drawString(
                    client.font,
                    lines.get(i),
                    0,
                    i * client.font.lineHeight,
                    TEXT_COLOR,
                    true
            );
        }
    }
}