package dev.whysodiddy;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.math.MathHelper;
import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    public boolean highlighter, fullbright, autoSprint, trialEsp, infoHud = true;
    public boolean aurora = true;
    public float hue = 0.45f, saturation = 0.75f, brightness = 1f;

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("whysodiddy.json");
    private static Config instance;

    public static Config get() {
        if (instance == null) {
            try { instance = new Gson().fromJson(Files.readString(FILE), Config.class); }
            catch (Exception ignored) { }
            if (instance == null) instance = new Config();
        }
        return instance;
    }

    public void save() {
        try { Files.writeString(FILE, new Gson().toJson(this)); }
        catch (Exception e) { e.printStackTrace(); }
    }

    /** RGB. Aurora drifts smoothly from the chosen hue (mint) toward violet and back. */
    public int color() {
        float h = hue;
        if (aurora) {
            double wave = (Math.sin(System.currentTimeMillis() / 900.0) + 1) / 2;
            h = (hue + (float) wave * 0.27f) % 1f;
        }
        return MathHelper.hsvToRgb(Math.min(h, 0.999f), saturation, brightness) & 0xFFFFFF;
    }
}
