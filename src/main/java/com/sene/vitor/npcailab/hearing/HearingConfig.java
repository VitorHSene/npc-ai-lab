package com.sene.vitor.npcailab.hearing;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Tunables, read from hearing.properties in the mod's data folder. /aihearing reload applies changes live. */
public final class HearingConfig {

    public boolean debug = true;
    /** Below this the listener did not hear it (0..1). */
    public double minAudible = 0.05;
    /** Used when a block has no break sound of its own. */
    public double breakStartDistance = 4;
    public double breakMaxDistance = 15;
    /** Listener ear height above its feet. */
    public double earHeight = 1.5;
    /** Particle shown over a listener in debug mode, tinted green (faint) to red (loud). */
    public String heardParticle = "Alerted";
    /** How far off a barely audible noise can be placed, in blocks. A loud one is exact. */
    public double maxUncertainty = 6;
    /** An NPC forgets a heard noise after this many seconds. */
    public double forgetSeconds = 8;

    public static HearingConfig load(Path file) {
        HearingConfig config = new HearingConfig();
        Properties p = new Properties();
        try {
            if (Files.exists(file)) {
                try (Reader r = Files.newBufferedReader(file)) { p.load(r); }
            }
            config.debug = Boolean.parseBoolean(p.getProperty("debug", String.valueOf(config.debug)));
            config.minAudible = Double.parseDouble(p.getProperty("minAudible", String.valueOf(config.minAudible)));
            config.breakStartDistance = Double.parseDouble(p.getProperty("breakStartDistance", String.valueOf(config.breakStartDistance)));
            config.breakMaxDistance = Double.parseDouble(p.getProperty("breakMaxDistance", String.valueOf(config.breakMaxDistance)));
            config.earHeight = Double.parseDouble(p.getProperty("earHeight", String.valueOf(config.earHeight)));
            config.heardParticle = p.getProperty("heardParticle", config.heardParticle);
            config.maxUncertainty = Double.parseDouble(p.getProperty("maxUncertainty", String.valueOf(config.maxUncertainty)));
            config.forgetSeconds = Double.parseDouble(p.getProperty("forgetSeconds", String.valueOf(config.forgetSeconds)));
            if (!Files.exists(file)) config.save(file);
        } catch (IOException | NumberFormatException e) {
            throw new IllegalStateException("Bad hearing config " + file + ": " + e.getMessage(), e);
        }
        return config;
    }

    private void save(Path file) throws IOException {
        Properties p = new Properties();
        p.setProperty("debug", String.valueOf(debug));
        p.setProperty("minAudible", String.valueOf(minAudible));
        p.setProperty("breakStartDistance", String.valueOf(breakStartDistance));
        p.setProperty("breakMaxDistance", String.valueOf(breakMaxDistance));
        p.setProperty("earHeight", String.valueOf(earHeight));
        p.setProperty("heardParticle", heardParticle);
        p.setProperty("maxUncertainty", String.valueOf(maxUncertainty));
        p.setProperty("forgetSeconds", String.valueOf(forgetSeconds));
        Files.createDirectories(file.getParent());
        try (Writer w = Files.newBufferedWriter(file)) { p.store(w, "NPC hearing tunables"); }
    }
}
