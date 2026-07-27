package com.freakyhydra.coda.permissions;

import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import java.util.concurrent.CompletableFuture;

public class PermissionsCommand extends AbstractCommand {

    private final CodaPermissionsPlugin plugin;

    public PermissionsCommand(CodaPermissionsPlugin plugin) {
        super("codaperm", "Manage permissions");
        this.plugin = plugin;
    }

    @Override
    protected CompletableFuture<Void> execute(CommandContext context) {
        context.sender().sendMessage(Message.raw("Coda Permissions v" + plugin.getManifest().getVersion().toString()));
        context.sender().sendMessage(Message.raw("Use: /codaperm <view|check|list>"));
        return CompletableFuture.completedFuture(null);
    }
}