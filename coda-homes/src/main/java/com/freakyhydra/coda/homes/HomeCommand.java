package com.freakyhydra.coda.homes;

import com.freakyhydra.coda.api.Home;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.math.vector.Rotation3f;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.DefaultArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.modules.entity.teleport.Teleport;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.joml.Vector3d;

public class HomeCommand extends AbstractPlayerCommand {

    private final CodaHomesPlugin plugin;
    private final DefaultArg<String> nameArg;

    public HomeCommand(CodaHomesPlugin plugin) {
        super("home", "Teleport to a home");
        this.plugin = plugin;
        this.nameArg = withDefaultArg("name", "Name of the home", ArgTypes.STRING, "", "List your homes");
    }

    @Override
    protected void execute(
            CommandContext context,
            Store<EntityStore> store,
            Ref<EntityStore> ref,
            PlayerRef playerRef,
            World world) {

        String name = context.get(nameArg);

        if (name.isBlank()) {
            List<Home> homes = plugin.getHomeService().getHomes(playerRef.getUuid());
            if (homes.isEmpty()) {
                playerRef.sendMessage(Message.raw("You have no homes set. Use /sethome <name> to set one.").color("#FF5555"));
            } else if (homes.size() == 1) {
                teleportToHome(store, ref, playerRef, homes.get(0));
            } else {
                String homeList = homes.stream().map(Home::name).collect(Collectors.joining(", "));
                playerRef.sendMessage(Message.raw("Your homes: ").color("#65D66E")
                    .insert(Message.raw(homeList).color("#FFFFFF")));
                playerRef.sendMessage(Message.raw("Use /home <name> to teleport.").color("#888888"));
            }
            return;
        }

        Optional<Home> homeOpt = plugin.getHomeService().getHome(playerRef.getUuid(), name);
        if (homeOpt.isPresent()) {
            teleportToHome(store, ref, playerRef, homeOpt.get());
        } else {
            playerRef.sendMessage(Message.raw("Home not found: " + name).color("#FF5555"));
        }
    }

    private void teleportToHome(Store<EntityStore> store, Ref<EntityStore> ref, PlayerRef playerRef, Home home) {
        World targetWorld = Universe.get().getWorld(home.worldId());
        if (targetWorld == null) {
            playerRef.sendMessage(Message.raw("The world for this home is not loaded.").color("#FF5555"));
            return;
        }

        store.addComponent(ref, Teleport.getComponentType(),
            Teleport.createForPlayer(targetWorld,
                new Vector3d(home.x(), home.y(), home.z()),
                new Rotation3f(home.pitch(), home.yaw(), 0)));

        playerRef.sendMessage(Message.raw("Teleported to home: ").color("#65D66E")
            .insert(Message.raw(home.name()).color("#FFFFFF")));
    }
}