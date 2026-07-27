package com.freakyhydra.coda.homes;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.DefaultArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

public class DelHomeCommand extends AbstractPlayerCommand {

    private final CodaHomesPlugin plugin;
    private final DefaultArg<String> nameArg;

    public DelHomeCommand(CodaHomesPlugin plugin) {
        super("delhome", "Delete a home");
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
        if (plugin.getHomeService().getHome(playerRef.getUuid(), name).isPresent()) {
            plugin.getHomeService().deleteHome(playerRef.getUuid(), name);
            playerRef.sendMessage(Message.raw("Home '" + name + "' has been deleted.").color("#65D66E"));
        } else {
            playerRef.sendMessage(Message.raw("Home not found: " + name).color("#FF5555"));
        }
    }
}