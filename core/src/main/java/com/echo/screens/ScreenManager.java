package com.echo.screens;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Stack-based screen manager. Only the top screen updates; the screen below
 * keeps rendering as a backdrop (pause/game-over overlays).
 *
 * Push/pop requests are queued and applied in order at the start of the
 * next update. 2.5.0 kept a single pendingPush/pendingPop slot, so the
 * classic "pop(); pop(); push(retry)" sequence silently dropped operations
 * and disposed the freshly pushed screen — retry/quit never worked.
 * Returning to a screen calls resume(), never show() again (show() builds
 * the world; re-calling it after pause reset the whole run).
 */
public class ScreenManager implements Disposable {
    public interface Screen extends Disposable {
        void show();
        /** Called when a screen above this one is popped. Default: nothing. */
        default void resume() {}
        void update(float dt);
        void render(SpriteBatch batch, OrthographicCamera camera);
        void resize(int w, int h);
    }

    private sealed interface Op permits Op.Push, Op.Pop {
        record Push(Screen screen) implements Op {}
        record Pop() implements Op {}
    }

    private final Array<Screen> stack = new Array<>();
    private final Deque<Op> queue = new ArrayDeque<>();

    public void push(Screen s) {
        if (s != null) queue.addLast(new Op.Push(s));
    }

    public void pop() {
        queue.addLast(new Op.Pop());
    }

    public Screen top() { return stack.size == 0 ? null : stack.peek(); }
    public int depth() { return stack.size; }

    public void update(float dt) {
        while (!queue.isEmpty()) {
            Op op = queue.pollFirst();
            if (op instanceof Op.Push push) {
                stack.add(push.screen());
                push.screen().show();
            } else if (stack.size > 0) {
                stack.pop().dispose();
                if (stack.size > 0) stack.peek().resume();
            }
            // Popping an empty stack is a no-op, never a crash.
        }
        if (stack.size > 0) stack.peek().update(dt);
    }

    public void render(SpriteBatch batch, OrthographicCamera camera) {
        int start = Math.max(0, stack.size - 2);
        for (int i = start; i < stack.size; i++) {
            stack.get(i).render(batch, camera);
        }
    }

    public void resize(int w, int h) {
        for (Screen s : stack) s.resize(w, h);
    }

    @Override public void dispose() {
        queue.clear();
        while (stack.size > 0) stack.pop().dispose();
    }
}
