package com.example.aimassist;

import net.minecraftforge.fml.loading.FMLPaths;
import java.io.*;
import java.util.Properties;

public class Config {
    public boolean aimEnabled = false;
    public double aimRange = 3.0;
    public double aimFov = 90.0;
    public float aimSmooth = 3.0f;

    public boolean triggerEnabled = false;
    public double triggerRange = 4.0;
    public boolean smartMode = true;
    public long clickDelay = 150;

    private final File file = new File(FMLPaths.CONFIGDIR.get().toFile(), "aimassist.properties");

    public void load() {
        if (!file.exists()) { save(); return; }
        Properties p = new Properties();
        try (FileReader r = new FileReader(file)) { p.load(r); } catch (IOException e) { return; }
        aimEnabled = Boolean.parseBoolean(p.getProperty("aimEnabled", "false"));
        aimRange = Double.parseDouble(p.getProperty("aimRange", "3.0"));
        aimFov = Double.parseDouble(p.getProperty("aimFov", "90"));
        aimSmooth = Float.parseFloat(p.getProperty("aimSmooth", "3.0"));
        triggerEnabled = Boolean.parseBoolean(p.getProperty("triggerEnabled", "false"));
        triggerRange = Double.parseDouble(p.getProperty("triggerRange", "4.0"));
        smartMode = Boolean.parseBoolean(p.getProperty("smartMode", "true"));
        clickDelay = Long.parseLong(p.getProperty("clickDelay", "150"));
    }

    public void save() {
        Properties p = new Properties();
        p.setProperty("aimEnabled", String.valueOf(aimEnabled));
        p.setProperty("aimRange", String.valueOf(aimRange));
        p.setProperty("aimFov", String.valueOf(aimFov));
        p.setProperty("aimSmooth", String.valueOf(aimSmooth));
        p.setProperty("triggerEnabled", String.valueOf(triggerEnabled));
        p.setProperty("triggerRange", String.valueOf(triggerRange));
        p.setProperty("smartMode", String.valueOf(smartMode));
        p.setProperty("clickDelay", String.valueOf(clickDelay));
        try (FileWriter w = new FileWriter(file)) { p.store(w, "AimAssist Config"); }
        catch (IOException ignored) {}
    }
}
