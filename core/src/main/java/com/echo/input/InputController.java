package com.echo.input;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.Vector2;
import com.echo.entities.Player;
import com.echo.graphics.EchoVision;
import com.echo.items.Inventory;
import com.echo.world.World;

/**
 * Keyboard controls. WASD/arrows move, Shift run, Ctrl crouch, Space snap,
 * E whistle, Q electronic pulse, F scream, G throw noisemaker,
 * R amplified pulse (after the generator), X interact, Tab inventory,
 * 1 medkit, 2 battery pack, Esc pause.
 */
public class InputController {
    public interface Host {
        void onPulse(EchoVision.PulseKind kind);
        void onPause();
        void onInteract();
        void onInventory();
        void onUseItem(Inventory.Item item);
    }

    private final Host host;
    private final Vector2 dir = new Vector2();

    public InputController(Host host) { this.host = host; }

    /** Polls held movement keys. Returns the (reused) input direction. */
    public Vector2 pollDirection() {
        dir.set(0, 0);
        if (Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.UP))    dir.y += 1;
        if (Gdx.input.isKeyPressed(Input.Keys.S) || Gdx.input.isKeyPressed(Input.Keys.DOWN))  dir.y -= 1;
        if (Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.LEFT))  dir.x -= 1;
        if (Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) dir.x += 1;
        return dir;
    }

    public Player.MoveMode pollMode() {
        if (Gdx.input.isKeyPressed(Input.Keys.CONTROL_LEFT)
                || Gdx.input.isKeyPressed(Input.Keys.CONTROL_RIGHT)) {
            return Player.MoveMode.CROUCH;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT)
                || Gdx.input.isKeyPressed(Input.Keys.SHIFT_RIGHT)) {
            return Player.MoveMode.RUN;
        }
        return Player.MoveMode.WALK;
    }

    /** Polls one-shot action keys and dispatches to the host. */
    public void pollActions() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) host.onPulse(EchoVision.PulseKind.FINGER_SNAP);
        if (Gdx.input.isKeyJustPressed(Input.Keys.E))     host.onPulse(EchoVision.PulseKind.WHISTLE);
        if (Gdx.input.isKeyJustPressed(Input.Keys.Q))     host.onPulse(EchoVision.PulseKind.ELECTRONIC);
        if (Gdx.input.isKeyJustPressed(Input.Keys.F))     host.onPulse(EchoVision.PulseKind.SCREAM);
        if (Gdx.input.isKeyJustPressed(Input.Keys.G))     host.onPulse(EchoVision.PulseKind.THROWN);
        if (Gdx.input.isKeyJustPressed(Input.Keys.R))     host.onPulse(EchoVision.PulseKind.AMPLIFIED);

        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1)) host.onUseItem(Inventory.Item.MEDKIT);
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_2)) host.onUseItem(Inventory.Item.BATTERY_PACK);

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) host.onPause();
        if (Gdx.input.isKeyJustPressed(Input.Keys.TAB))    host.onInventory();
        if (Gdx.input.isKeyJustPressed(Input.Keys.X))      host.onInteract();
    }

    // --- headless path used by automated tests ---
    public void apply(Player player, float dt, Vector2 inputDir, Player.MoveMode mode,
                      EchoVision vision, World world) {
        player.update(dt, inputDir, mode, world, vision);
    }
}
