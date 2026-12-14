package com.echo;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.echo.screens.ScreenManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Stack operations apply in order. 2.5.0 kept one pending slot, so
 * pop();pop();push(retry) disposed the new screen and kept the dead run.
 */
public class ScreenManagerTest {

    private static final class Stub implements ScreenManager.Screen {
        final String name;
        final List<String> events;
        Stub(String name, List<String> events) { this.name = name; this.events = events; }
        public void show() { events.add(name + ":show"); }
        public void resume() { events.add(name + ":resume"); }
        public void update(float dt) { }
        public void render(SpriteBatch b, OrthographicCamera c) { }
        public void resize(int w, int h) { }
        public void dispose() { events.add(name + ":dispose"); }
        public String toString() { return name; }
    }

    @Test
    @DisplayName("pop, pop, push lands on the new screen (retry flow)")
    void retryFlow() {
        List<String> events = new ArrayList<>();
        ScreenManager sm = new ScreenManager();
        Stub menu = new Stub("menu", events);
        Stub game = new Stub("game", events);
        Stub over = new Stub("over", events);
        Stub retry = new Stub("retry", events);
        sm.push(menu); sm.update(0.016f);
        sm.push(game); sm.update(0.016f);
        sm.push(over); sm.update(0.016f);
        assertSame(over, sm.top());

        sm.pop(); sm.pop(); sm.push(retry); sm.update(0.016f);
        assertSame(retry, sm.top(), "retry screen must be on top");
        assertEquals(2, sm.depth(), "menu + retry only");
        assertTrue(events.contains("over:dispose"));
        assertTrue(events.contains("game:dispose"));
        assertTrue(events.contains("retry:show"));
        assertFalse(events.contains("retry:dispose"));
    }

    @Test
    @DisplayName("Returning to a screen resumes it, never re-shows it")
    void resumeNotReshow() {
        List<String> events = new ArrayList<>();
        ScreenManager sm = new ScreenManager();
        Stub game = new Stub("game", events);
        Stub pause = new Stub("pause", events);
        sm.push(game); sm.update(0.016f);
        sm.push(pause); sm.update(0.016f);
        sm.pop(); sm.update(0.016f);
        assertSame(game, sm.top());
        assertEquals(1, events.stream().filter("game:show"::equals).count(),
                "show() builds the world; pause must not rebuild it");
        assertTrue(events.contains("game:resume"));
    }

    @Test
    @DisplayName("Popping an empty stack is a no-op")
    void popEmpty() {
        ScreenManager sm = new ScreenManager();
        sm.pop(); sm.pop();
        assertDoesNotThrow(() -> sm.update(0.016f));
        assertNull(sm.top());
        assertEquals(0, sm.depth());
    }
}
