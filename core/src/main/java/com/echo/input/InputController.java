package com.echo.input;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.Vector2;
import com.echo.entities.Player;
import com.echo.graphics.EchoVision;
import com.echo.world.World;

/**
 * Keyboard controls. WASD move, Shift run, Ctrl/S crouch, Space snap,
 * E whistle, Q electronic pulse, F scream, G throw, R amplified (late game),
 * Esc pause. Also exposes an interface seam for tests (apply(dt, inputDir, mode)).
 */
public class InputController {
    public interface Host {
        void onPulse(EchoVision.PulseKind kind);
        void onPause();
        void onInteract();
        void onInventory();
    }

    private final Host host;
    private final Vector2 dir = new Vector2();

    public InputController(Host host) { this.host = host; }

    /** Polls input and applies to player. Returns the input direction for reuse. */
    public Vector2 poll(Player player, float dt) {
        dir.set(0, 0);
        if (Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.UP))    dir.y += 1;
        if (Gdx.input.isKeyPressed(Input.Keys.S) || Gdx.input.isKeyPressed(Input.Keys.DOWN))  dir.y -= 1;
        if (Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.LEFT))  dir.x -= 1;
        if (Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) dir.x += 1;

        Player.MoveMode mode = Player.MoveMode.WALK;
        if (Gdx.input.isKeyPressed(Input.Keys.CONTROL_LEFT)) mode = Player.MoveMode.CROUCH;
        else if (Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT) || Gdx.input.isKeyPressed(Input.Keys.SHIFT_RIGHT)) mode = Player.MoveMode.RUN;

        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) host.onPulse(EchoVision.PulseKind.FINGER_SNAP);
        if (Gdx.input.isKeyJustPressed(Input.Keys.E))     host.onPulse(EchoVision.PulseKind.WHISTLE);
        if (Gdx.input.isKeyJustPressed(Input.Keys.Q))     host.onPulse(EchoVision.PulseKind.ELECTRONIC);
        if (Gdx.input.isKeyJustPressed(Input.Keys.F))     host.onPulse(EchoVision.PulseKind.SCREAM);
        if (Gdx.input.isKeyJustPressed(Input.Keys.G))     host.onPulse(EchoVision.PulseKind.THROWN);
        if (Gdx.input.isKeyJustPressed(Input.Keys.R))     host.onPulse(EchoVision.PulseKind.AMPLIFIED);

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) host.onPause();
        if (Gdx.input.isKeyJustPressed(Input.Keys.TAB))    host.onInventory();
        if (Gdx.input.isKeyJustPressed(Input.Keys.X))      host.onInteract();

        return dir;
    }

    // --- headless path used by automated tests ---
    public void apply(Player player, float dt, Vector2 inputDir, Player.MoveMode mode,
                      EchoVision vision, World world) {
        player.update(dt, inputDir, mode, world, vision);
    }
}
