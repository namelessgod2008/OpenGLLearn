package org.example.engine;

/**
 * 游戏引擎 — 固定步长更新，解耦渲染，可选帧率上限。
 */
public class GameEngine implements Runnable {

    private static final double FIXED_DT = 1.0 / 60.0;
    private static final float  MAX_FRAME_DELTA = 0.25f;

    private final Window window;
    private final IGameLogic gameLogic;
    private final Timer timer;

    /** 最大 FPS，0 = 不限（默认），设为 60/144 等值手动限帧 */
    private int maxFPS;

    public GameEngine(Window window, IGameLogic gameLogic) {
        this.window = window;
        this.gameLogic = gameLogic;
        this.timer = new Timer();
    }

    /** 设置最大 FPS，0 = 不限制 */
    public void setMaxFPS(int fps) {
        this.maxFPS = fps;
    }

    @Override
    public void run() {
        try {
            gameLogic.init(window);
            loop();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            gameLogic.cleanup();
            window.destroy();
        }
    }

    private void loop() {
        double accumulator = 0.0;

        // 帧率限制相关
        final double minFrameTime = (maxFPS > 0) ? (1.0 / maxFPS) : 0.0;
        double frameStart;

        timer.tick(); // 跳过首帧尖峰

        while (!window.shouldClose()) {
            frameStart = System.nanoTime();

            // ── 输入 ──
            window.pollEvents();
            gameLogic.input(window);

            // ── 帧间隔 ──
            float frameDelta = timer.tick();
            if (frameDelta > MAX_FRAME_DELTA) {
                frameDelta = MAX_FRAME_DELTA;
            }
            accumulator += frameDelta;

            // ── 固定步长更新 ──
            while (accumulator >= FIXED_DT) {
                gameLogic.update((float) FIXED_DT);
                accumulator -= FIXED_DT;
            }

            // ── 渲染 ──
            float alpha = (float) (accumulator / FIXED_DT);
            gameLogic.render(window, alpha);
            window.swapBuffers();

            // ── FPS 输出 ──
            if (timer.fpsJustUpdated()) {
                System.out.println("FPS: " + timer.getFPS());
                System.out.println("maxFPS=" + maxFPS + " minFrameTime=" + minFrameTime);
            }

            // ── 手动帧率限制 ──
            if (minFrameTime > 0) {
                double elapsed = (System.nanoTime() - frameStart) / 1_000_000_000.0;
                double sleepTime = minFrameTime - elapsed;
                if (sleepTime > 0) {
                    try {
                        Thread.sleep((long) (sleepTime * 1000));
                    } catch (InterruptedException ignored) {
                        Thread.currentThread().interrupt();
                    }
                }
            }
        }
    }
}
