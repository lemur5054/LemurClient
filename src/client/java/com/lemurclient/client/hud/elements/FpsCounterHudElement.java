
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

        int width = client.font.width("FPS: 9999");

        if (module.isShowAverageFps()) {
            width = Math.max(width, client.font.width("Avg: 9999"));
        }

        if (module.isShowOnePercentLow()) {
            width = Math.max(width, client.font.width("0.1: 9999"));
        }

        if (module.isShowHalfPercentLow()) {
            width = Math.max(width, client.font.width("0.05: 9999"));
        }

        return width;
    }

    @Override
    public int getHeight() {
        int lines = 1;

        if (module.isShowAverageFps()) {
            lines++;
        }

        if (module.isShowOnePercentLow()) {
            lines++;
        }

        if (module.isShowHalfPercentLow()) {
            lines++;
        }

        return Minecraft.getInstance().font.lineHeight * lines;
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

        for (int i = 0; i < lines.size(); i++) {
            graphics.drawString(
                    client.font,
                    lines.get(i),
                    0,
                    i * client.font.lineHeight,
                    0xFFFFFFFF,
                    true
            );
        }
    }
}
