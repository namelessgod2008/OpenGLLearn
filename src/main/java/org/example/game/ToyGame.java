package org.example.game;

import org.example.engine.IGameLogic;
import org.example.engine.Window;

/**
 * 空游戏实现 — 仅清屏，不绘制任何几何体。
 */
public class ToyGame implements IGameLogic {

    private Renderer renderer;

    @Override
    public void init(Window window) throws Exception {
        renderer = new Renderer();
        System.out.println("[ToyGame] 初始化完成");
    }

    @Override
    public void input(Window window) {
    }

    @Override
    public void update(float delta) {
    }

    @Override
    public void render(Window window, float alpha) {
        renderer.clear();   // 只清屏，不绘制
    }

    @Override
    public void cleanup() {
        System.out.println("[ToyGame] 资源已清理");
    }
}
