package com.freakyhydra.coda.core;

import com.freakyhydra.coda.api.CodaAPI;
import com.freakyhydra.coda.api.ModuleInfo;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import java.util.concurrent.CompletableFuture;

public class CodaCommand extends AbstractCommand {

    private final CodaCorePlugin plugin;

    public CodaCommand(CodaCorePlugin plugin) {
        super("coda", "Coda server management command");
        this.plugin = plugin;
    }

    @Override
    protected CompletableFuture<Void> execute(CommandContext context) {
        context.sender().sendMessage(Message.raw("Coda v" + plugin.getManifest().getVersion().toString()));
        context.sender().sendMessage(Message.raw("Subcommands: version, modules, reload, diagnostics"));
        return CompletableFuture.completedFuture(null);
    }
}