package com.freakyhydra.coda.homes;

import com.freakyhydra.coda.api.Home;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.math.vector.Transform;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.DefaultArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import java.util.List;

public class SetHomeCommand extends AbstractPlayerCommand {

    private final CodaHomesPlugin plugin;
    private final DefaultArg<String> nameArg;

    public SetHomeCommand(CodaHomesPlugin plugin) {
        super("sethome", "Set a home at your current location");
        this.plugin = plugin;
        this.nameArg = withDefaultArg("name", "Name of the home", ArgTypes.STRING, "home", "Default home name");
    }

    @Override
    protected void execute(
            CommandContext context,
            Store<EntityStore> store,
            Ref<EntityStore> ref,
            PlayerRef playerRef,
            World world) {

        String name = context.get(nameArg);
        List<Home> existingHomes = plugin.getHomeService().getHomes(playerRef.getUuid());
        boolean isUpdate = existingHomes.stream().anyMatch(h -> h.name().equalsIgnoreCase(name));

        if (!isUpdate && existingHomes.size() >= plugin.getHomeService().getMaxHomes(playerRef.getUuid())) {
            playerRef.sendMessage(Message.raw("You have reached your maximum number of homes (" + existingHomes.size() + ").").color("#FF5555"));
            return;
        }

        Transform transform = playerRef.getTransform();
        plugin.getHomeService().setHome(
            playerRef.getUuid(),
            name,
            world.getName(),
            transform.getPosition().x(),
            transform.getPosition().y(),
            transform.getPosition().z(),
            transform.getRotation().yaw(),
            transform.getRotation().pitch()
        );

        playerRef.sendMessage(Message.raw("Home '" + name + "' set at your current location.").color("#65D66E"));
    }
}