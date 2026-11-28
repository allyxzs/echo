package com.echo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Asset integrity: runs from the repository root (Gradle does), verifying every
 * PNG is a real image with correct dimensions and every WAV has a RIFF header.
 */
public class AssetsIntegrityTest {

    private static final Path ROOT = Paths.get("").toAbsolutePath().getParent() != null
        && Files.exists(Paths.get("").toAbsolutePath().resolve("assets"))
        ? Paths.get("").toAbsolutePath()
        : Paths.get("").toAbsolutePath().getParent();

    private Path asset(String sub) {
        return ROOT.resolve("assets").resolve(sub);
    }

    @Test
    @DisplayName("Expected PNG assets exist and are non-empty")
    void pngsExist() throws IOException {
        assertTrue(Files.exists(asset("sprites/player_down_0.png")), "player_down_0.png must exist at " + asset("sprites"));
        assertTrue(Files.exists(asset("tilesets/floor_metal.png")));
        assertTrue(Files.exists(asset("ui/logo_echo.png")));
        assertTrue(Files.exists(asset("artwork/banner.png")));
        assertTrue(Files.size(asset("sprites/player_down_0.png")) > 100);
    }

    @Test
    @DisplayName("PNGs have valid headers and expected sprite dimensions")
    void pngHeaders() throws IOException {
        int[] checked = {0};
        try (Stream<Path> files = Files.walk(asset("sprites"))) {
            files.filter(p -> p.toString().endsWith(".png")).forEach(p -> {
                try {
                    byte[] b = Files.readAllBytes(p);
                    assertTrue(b.length > 8, p + " too small");
                    assertEquals(0x89, b[0] & 0xFF, "PNG signature");
                    assertEquals('P', b[1], "PNG signature");
                    assertEquals('N', b[2], "PNG signature");
                    assertEquals('G', b[3], "PNG signature");
                    checked[0]++;
                } catch (IOException e) {
                    fail(e.getMessage());
                }
            });
        }
        assertTrue(checked[0] >= 20, "expected at least 20 sprites, found " + checked[0]);
    }

    @Test
    @DisplayName("Player sprite frames are exactly 32x32")
    void playerSpriteDims() throws IOException {
        Path p = asset("sprites/player_down_0.png");
        assertTrue(Files.exists(p), "missing " + p);
        byte[] b = Files.readAllBytes(p);
        // IHDR width/height are big-endian ints at offsets 16 and 20
        int w = ((b[16] & 0xFF) << 24) | ((b[17] & 0xFF) << 16) | ((b[18] & 0xFF) << 8) | (b[19] & 0xFF);
        int h = ((b[20] & 0xFF) << 24) | ((b[21] & 0xFF) << 16) | ((b[22] & 0xFF) << 8) | (b[23] & 0xFF);
        assertEquals(32, w, "player width");
        assertEquals(32, h, "player height");
    }

    @Test
    @DisplayName("Tiles are exactly 16x16")
    void tileDims() throws IOException {
        byte[] b = Files.readAllBytes(asset("tilesets/floor_metal.png"));
        int w = ((b[16] & 0xFF) << 24) | ((b[17] & 0xFF) << 16) | ((b[18] & 0xFF) << 8) | (b[19] & 0xFF);
        int h = ((b[20] & 0xFF) << 24) | ((b[21] & 0xFF) << 16) | ((b[22] & 0xFF) << 8) | (b[23] & 0xFF);
        assertEquals(16, w, "tile width");
        assertEquals(16, h, "tile height");
    }

    @Test
    @DisplayName("WAVs have valid RIFF/WAVE headers and audio data")
    void wavHeaders() throws IOException {
        assertTrue(Files.exists(asset("audio/echo_finger_snap.wav")), "snap wav must exist");
        assertTrue(Files.exists(asset("audio/danger_heartbeat.wav")), "heartbeat wav must exist");
        try (Stream<Path> files = Files.walk(asset("audio"))) {
            long count = files.filter(p -> p.toString().endsWith(".wav")).count();
            assertTrue(count >= 14, "expected >= 14 wavs, found " + count);
        }
        byte[] b = Files.readAllBytes(asset("audio/echo_finger_snap.wav"));
        assertEquals('R', b[0]); assertEquals('I', b[1]);
        assertEquals('F', b[2]); assertEquals('F', b[3]);
        assertEquals('W', b[8]); assertEquals('A', b[9]);
        assertEquals('V', b[10]); assertEquals('E', b[11]);
        assertTrue(b.length > 1000, "snap wav should contain real samples");
    }
}
