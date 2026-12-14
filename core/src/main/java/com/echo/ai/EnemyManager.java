package com.echo.ai;

import com.badlogic.gdx.utils.Array;
import com.echo.entities.Player;
import com.echo.graphics.EchoVision;
import com.echo.world.World;

/** Owns all enemies, drains world sound events once per frame, dispatches to each. */
public class EnemyManager {
    private final Array<Enemy> enemies = new Array<>();
    private final World world;

    public EnemyManager(World world) { this.world = world; }

    public void add(Enemy e) { if (e != null) enemies.add(e); }
    public Array<Enemy> all() { return enemies; }

    public void update(float dt, Player player, EchoVision vision) {
        Array<World.SoundEvent> events = world.drainSoundEvents();
        for (Enemy e : enemies) {
            e.receiveEvents(events);
            e.update(dt, player, vision);
        }
        // Only now may the pool reuse these instances.
        world.recycleSoundEvents(events);
    }

    public void reset() { enemies.clear(); }
}
