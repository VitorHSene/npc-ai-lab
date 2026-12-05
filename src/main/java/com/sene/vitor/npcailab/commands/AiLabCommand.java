package com.sene.vitor.npcailab.commands;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.math.vector.Rotation3f;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.modules.entity.teleport.Teleport;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import org.joml.Vector3d;

/** /ailab: go to the flat test world (the "lab" world of the local server). */
public class AiLabCommand extends AbstractPlayerCommand {

    private static final String LAB_WORLD = "lab";

    public AiLabCommand() {
        super("ailab", "Teleports you to the flat NPC AI lab world");
    }

    @Override
    protected void execute(CommandContext ctx, Store<EntityStore> store, Ref<EntityStore> ref,
                           PlayerRef playerRef, World world) {
        World lab = Universe.get().getWorld(LAB_WORLD);
        if (lab == null) {
            playerRef.sendMessage(Message.raw("No world named '" + LAB_WORLD + "' on this server."));
            return;
        }
        // The flat world's grass is at y 63.
        store.addComponent(ref, Teleport.getComponentType(),
                Teleport.createForPlayer(lab, new Vector3d(0.5, 64, 0.5), new Rotation3f(0f, 0f, 0f)));
        playerRef.sendMessage(Message.raw("Off to the lab."));
    }
}
