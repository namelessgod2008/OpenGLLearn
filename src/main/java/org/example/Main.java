package org.example;

import org.example.engine.GameEngine;
import org.example.engine.Window;
import org.example.game.ToyGame;

/**
 * 程序入口。
 */
public class Main {

    public static void main(String[] args) {
        Window window = new Window("OpenGL — 固定步长解耦", 800, 600);
        ToyGame game = new ToyGame();
        GameEngine engine = new GameEngine(window, game);
        engine.setMaxFPS(0);  // 防止无意义的高帧率空转
        engine.run();           // 阻塞直到窗口关闭
    }
}
