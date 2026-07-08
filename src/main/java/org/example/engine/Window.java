package org.example.engine;

import org.lwjgl.opengl.GL;
import org.lwjgl.sdl.*;
import org.lwjgl.system.MemoryStack;

import static org.lwjgl.opengl.GL33.*;
import static org.lwjgl.sdl.SDLInit.*;
import static org.lwjgl.sdl.SDLVideo.*;
import static org.lwjgl.sdl.SDLEvents.*;
import static org.lwjgl.sdl.SDLKeycode.*;
import static org.lwjgl.sdl.SDLError.*;
import static org.lwjgl.system.MemoryStack.*;

/**
 * SDL3 窗口封装 — 管理窗口、OpenGL 上下文、事件轮询。
 *
 * <pre>
 * 生命周期：
 *   new Window("标题", 800, 600)
 *   → 循环: pollEvents() / swapBuffers()
 *   → destroy()
 * </pre>
 */
public class Window {

    /** SDL 窗口指针 */
    private long windowHandle;

    /** OpenGL 上下文指针 */
    private long glContext;

    /** 窗口尺寸 */
    private int width, height;

    /** 是否请求关闭 */
    private boolean shouldClose;

    public Window(String title, int width, int height) {
        this.width = width;
        this.height = height;
        initSDL();
        setGLAttributes();
        createWindow(title);
        createGLContext();
        GL.createCapabilities();   // ★ LWJGL：加载 OpenGL 函数指针
        glViewport(0, 0, width, height);

        // 设置垂直同步，检查返回值
        boolean vsync = SDLVideo.SDL_GL_SetSwapInterval(0);
        if (!vsync) {
            System.out.println("[Window] 当前帧率: " + 0);
            System.out.println("[Window] 警告: 垂直同步设置失败，FPS 将不受限制");
            System.out.println("[Window] 提示: 检查显卡驱动面板中的 VSync 设置");
        } else {
            System.out.println("[Window] 垂直同步已启用");
        }
    }

    // ── 初始化子步骤 ──

    private void initSDL() {
        if (!SDLInit.SDL_Init(SDL_INIT_VIDEO)) {
            throw new IllegalStateException("SDL 初始化失败: " + SDLError.SDL_GetError());
        }
    }

    private void setGLAttributes() {
        SDLVideo.SDL_GL_SetAttribute(SDL_GL_CONTEXT_MAJOR_VERSION, 3);
        SDLVideo.SDL_GL_SetAttribute(SDL_GL_CONTEXT_MINOR_VERSION, 3);
        SDLVideo.SDL_GL_SetAttribute(SDL_GL_CONTEXT_PROFILE_MASK, SDL_GL_CONTEXT_PROFILE_CORE);
        SDLVideo.SDL_GL_SetAttribute(SDL_GL_RED_SIZE, 8);
        SDLVideo.SDL_GL_SetAttribute(SDL_GL_GREEN_SIZE, 8);
        SDLVideo.SDL_GL_SetAttribute(SDL_GL_BLUE_SIZE, 8);
        SDLVideo.SDL_GL_SetAttribute(SDL_GL_DEPTH_SIZE, 24);
        SDLVideo.SDL_GL_SetAttribute(SDL_GL_STENCIL_SIZE, 8);
    }

    private void createWindow(String title) {
        windowHandle = SDLVideo.SDL_CreateWindow(
                title,
                width, height,
                SDL_WINDOW_OPENGL | SDL_WINDOW_RESIZABLE
        );
        if (windowHandle == 0) {
            throw new RuntimeException("窗口创建失败: " + SDLError.SDL_GetError());
        }
    }

    private void createGLContext() {
        glContext = SDLVideo.SDL_GL_CreateContext(windowHandle);
        if (glContext == 0) {
            throw new RuntimeException("OpenGL 上下文创建失败: " + SDLError.SDL_GetError());
        }
    }

    // ── 帧循环方法 ──

    /**
     * 轮询 SDL 事件。每帧调用一次。
     * 处理：窗口关闭、ESC 键、窗口 resize。
     */
    public void pollEvents() {
        try (MemoryStack stack = stackPush()) {
            SDL_Event event = SDL_Event.malloc(stack);

            while (SDLEvents.SDL_PollEvent(event)) {
                switch (event.type()) {
                    case SDL_EVENT_QUIT -> shouldClose = true;
                    case SDL_EVENT_KEY_DOWN -> {
                        if (event.key().key() == SDLK_ESCAPE) {
                            shouldClose = true;
                        }
                    }
                    case SDL_EVENT_WINDOW_RESIZED -> {
                        width = event.window().data1();
                        height = event.window().data2();
                        glViewport(0, 0, width, height);
                    }
                }
            }
        }
    }

    /** 交换缓冲区，显示渲染结果 */
    public void swapBuffers() {
        SDLVideo.SDL_GL_SwapWindow(windowHandle);
    }

    public boolean shouldClose() { return shouldClose; }

    // ── 访问器 ──

    public long getWindowHandle() { return windowHandle; }
    public int  getWidth()         { return width; }
    public int  getHeight()        { return height; }

    public float getAspectRatio() {
        return height == 0 ? 1.0f : (float) width / (float) height;
    }

    // ── 清理 ──

    public void destroy() {
        if (glContext != 0) {
            SDLVideo.SDL_GL_DestroyContext(glContext);
            glContext = 0;
        }
        if (windowHandle != 0) {
            SDLVideo.SDL_DestroyWindow(windowHandle);
            windowHandle = 0;
        }
        SDLInit.SDL_Quit();
    }
}
