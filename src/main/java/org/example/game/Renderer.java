package org.example.game;

import org.example.engine.Window;

import static org.lwjgl.opengl.GL33.*;

/**
 * 渲染器 — 封装 OpenGL 绘制命令。
 *
 * <p>持有窗口引用以获取视口尺寸。</p>
 */
public class Renderer {

    /** 清屏颜色 RGBA（深蓝灰） */
    private float clearR = 0.1f, clearG = 0.15f, clearB = 0.2f, clearA = 1.0f;

    public Renderer() {
        // 开启深度测试（3D 渲染标配）
        glEnable(GL_DEPTH_TEST);
        // 背面剔除（性能优化）
        glEnable(GL_CULL_FACE);
        glCullFace(GL_BACK);
    }

    /**
     * 清空颜色缓冲和深度缓冲。
     * 每帧 render() 的第一步。
     */
    public void clear() {
        glClearColor(clearR, clearG, clearB, clearA);
        glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
    }

    /** 修改清屏颜色 */
    public void setClearColor(float r, float g, float b, float a) {
        this.clearR = r;
        this.clearG = g;
        this.clearB = b;
        this.clearA = a;
    }

    /**
     * 响应窗口 resize（更新视口）。
     * 在 Window.pollEvents 检测到 resize 时会自动处理，
     * 此处提供手动触发入口。
     */
    public void onResize(Window window) {
        glViewport(0, 0, window.getWidth(), window.getHeight());
    }
}
