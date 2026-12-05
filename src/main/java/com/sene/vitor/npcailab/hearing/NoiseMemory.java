package com.sene.vitor.npcailab.hearing;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import org.joml.Vector3d;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** The most important noise each NPC heard recently. A louder noise replaces a quieter one; an old one fades out. */
public final class NoiseMemory {

    public record Heard(Vector3d estimatedPosition, double uncertainty, double volume, long heardAtMillis) {
        double ageSeconds(long now) {
            return (now - heardAtMillis) / 1000.0;
        }
    }

    // ponytail: keyed by Ref, entries die with the NPC on the next read; a component on the NPC if this needs to persist
    private static final Map<Ref<EntityStore>, Heard> HEARD = new ConcurrentHashMap<>();

    private NoiseMemory() {}

    /** Keeps the new noise only if it is louder than what the listener still remembers. */
    static void remember(Ref<EntityStore> listener, Heard heard, double forgetSeconds) {
        long now = heard.heardAtMillis();
        HEARD.merge(listener, heard, (old, fresh) ->
                old.ageSeconds(now) > forgetSeconds || fresh.volume() >= old.volume() ? fresh : old);
    }

    /** Returns and forgets the noise, so one noise triggers one reaction. Null when nothing fresh enough. */
    public static Heard take(Ref<EntityStore> listener, double minVolume, double maxAgeSeconds) {
        if (!listener.isValid()) {
            HEARD.remove(listener);
            return null;
        }
        Heard heard = HEARD.get(listener);
        if (heard == null) return null;
        if (heard.ageSeconds(System.currentTimeMillis()) > maxAgeSeconds) {
            HEARD.remove(listener);
            return null;
        }
        if (heard.volume() < minVolume) return null;
        HEARD.remove(listener);
        return heard;
    }

    public static Heard peek(Ref<EntityStore> listener) {
        return HEARD.get(listener);
    }
}
