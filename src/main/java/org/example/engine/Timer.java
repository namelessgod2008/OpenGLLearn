package org.example.engine;

/**
 * 高精度帧计时器，提供 delta 时间和 FPS 统计。
 */
public class Timer {

    private double lastTime;
    private final double startTime;
    private int frameCount;
    private double fpsTime;
    private int fps;                // ← 恢复为实例字段

    public Timer() {
        this.startTime = now();
        this.lastTime = startTime;
        this.fpsTime = startTime;
    }

    /**
     * 每帧调用一次。
     * @return 距离上一帧的秒数
     */
    public float tick() {
        double current = now();
        float delta = (float) (current - lastTime);
        lastTime = current;

        frameCount++;
        if (current - fpsTime >= 1.0) {
            fps = frameCount;
            frameCount = 0;
            fpsTime = current;
        }

        return delta;
    }

    /** 当前 FPS，每秒更新一次。首秒内返回 0 */
    public int getFPS() {           // ← 恢复为实例方法
        return fps;
    }

    public double getElapsedTime() {
        return now() - startTime;
    }

    /** 是否刚完成了新的 FPS 采样（每秒 true 一次，用于打印） */
    public boolean fpsJustUpdated() {
        return fps > 0 && frameCount == 0;
    }

    private static double now() {
        return System.nanoTime() / 1_000_000_000.0;
    }
}
