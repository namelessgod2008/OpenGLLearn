package org.example.engine;

/**
 * 游戏逻辑接口。
 *
 * <p>update 和 render 已解耦：</p>
 * <pre>
 *   update()   → 固定时间步长调用（如每秒 60 次），保证物理确定性
 *   render(α)  → 每帧调用一次，α 用于在两个物理状态之间插值
 * </pre>
 */
public interface IGameLogic {

    /** OpenGL 上下文就绪后调用一次 */
    void init(Window window) throws Exception;

    /** 处理输入，每帧一次 */
    void input(Window window);

    /**
     * 固定步长的逻辑更新。
     *
     * @param delta 固定值（1/60 秒），不随帧率波动
     */
    void update(float delta);

    /**
     * 渲染，每帧调用一次。
     *
     * @param window 窗口对象
     * @param alpha  插值因子 [0, 1)。0 = 上一个状态，接近 1 = 当前状态。
     *               用于在两个 update 状态之间平滑过渡。
     */
    void render(Window window, float alpha);

    /** 清理 GPU 资源 */
    void cleanup();
}
