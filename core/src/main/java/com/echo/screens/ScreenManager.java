package com.echo.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;

/**
 * Stack-based screen manager. Only the top screen updates (except during
 * transitions, when the lower one keeps rendering as a backdrop).
 */
public class ScreenManager implements Disposable {
    public interface Screen extends Disposable {
        void show();
        void update(float dt);
        void render(SpriteBatch batch, OrthographicCamera camera);
        void resize(int w, int h);
    }

    private final Array<Screen> stack = new Array<>();
    private Screen pendingPush, pendingPop;
    private float fade = 0f;          // 0..1 transition fade
    private boolean fadingIn;

    public void push(Screen s) {
        pendingPush = s;
        fade = 0f; fadingIn = true;
    }

    public void pop() {
        pendingPop = stack.peek();
        fade = 0f; fadingIn = false;
    }

    public Screen top() { return stack.size == 0 ? null : stack.peek(); }

    public void update(float dt) {
        // process transitions instantly here; fade is cosmetic
        if (pendingPush != null) {
            if (stack.size > 0) { /* keep below for backdrop */ }
            stack.add(pendingPush);
            pendingPush.show();
            pendingPush = null;
        }
        if (pendingPop != null) {
            stack.pop().dispose();
            pendingPop = null;
            if (stack.size > 0) stack.peek().show();
        }
        if (stack.size > 0) stack.peek().update(dt);
    }

    public void render(SpriteBatch batch, OrthographicCamera camera) {
        // render from bottom of visible stack (current + backdrop)
        int start = Math.max(0, stack.size - 2);
        for (int i = start; i < stack.size; i++) {
            stack.get(i).render(batch, camera);
        }
    }

    public void resize(int w, int h) {
        for (Screen s : stack) s.resize(w, h);
    }

    @Override public void dispose() {
        while (stack.size > 0) stack.pop().dispose();
    }
}
