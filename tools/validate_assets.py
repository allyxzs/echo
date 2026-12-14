#!/usr/bin/env python3
"""
Validate that all expected asset files exist and have non-zero size.
"""
import os, sys

EXPECTED = [
    "assets/sprites/player_down_0.png",
    "assets/sprites/player_down_1.png",
    "assets/sprites/player_down_2.png",
    "assets/sprites/player_down_3.png",
    "assets/sprites/player_up_0.png",
    "assets/sprites/player_up_1.png",
    "assets/sprites/player_up_2.png",
    "assets/sprites/player_up_3.png",
    "assets/sprites/player_left_0.png",
    "assets/sprites/player_left_1.png",
    "assets/sprites/player_left_2.png",
    "assets/sprites/player_left_3.png",
    "assets/sprites/player_right_0.png",
    "assets/sprites/player_right_1.png",
    "assets/sprites/player_right_2.png",
    "assets/sprites/player_right_3.png",
    "assets/sprites/enemy_listener_0.png",
    "assets/sprites/enemy_listener_1.png",
    "assets/sprites/enemy_stalker.png",
    "assets/sprites/enemy_resonant.png",
    "assets/tilesets/floor_metal.png",
    "assets/tilesets/wall_cracked.png",
    "assets/tilesets/door_industrial.png",
    "assets/tilesets/water_puddle.png",
    "assets/tilesets/vegetation.png",
    "assets/tilesets/crate.png",
    "assets/sprites/prop_bed.png",
    "assets/sprites/prop_generator.png",
    "assets/sprites/prop_monitor.png",
    "assets/ui/icon_health.png",
    "assets/ui/icon_battery.png",
    "assets/ui/logo_echo.png",
    "assets/artwork/banner.png",
    "assets/artwork/cover.png",
    "assets/effects/pulse_0.png",
    "assets/effects/pulse_1.png",
    "assets/effects/pulse_2.png",
    "assets/effects/pulse_3.png",
    "assets/audio/echo_finger_snap.wav",
    "assets/audio/echo_footstep_concrete.wav",
    "assets/audio/echo_footstep_metal.wav",
    "assets/audio/echo_footstep_water.wav",
    "assets/audio/echo_whistle.wav",
    "assets/audio/echo_pulse_electronic.wav",
    "assets/audio/echo_scream.wav",
    "assets/audio/echo_thrown.wav",
    "assets/audio/echo_amplified.wav",
    "assets/audio/ui_hover.wav",
    "assets/audio/ui_click.wav",
    "assets/audio/ambient_drone.wav",
    "assets/audio/danger_heartbeat.wav",
    "assets/audio/danger_alarm.wav",
    "LICENSE",
    "Makefile",
]

def main():
    missing = []
    for f in EXPECTED:
        if not os.path.isfile(f):
            missing.append(f)
        elif os.path.getsize(f) == 0:
            missing.append(f + " (empty)")
    if missing:
        print("MISSING/INVALID:", file=sys.stderr)
        for m in missing: print(" -", m, file=sys.stderr)
        return 1
    print(f"All {len(EXPECTED)} assets present and non-empty.")
    return 0

if __name__ == "__main__":
    sys.exit(main())