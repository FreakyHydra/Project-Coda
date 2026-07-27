package com.freakyhydra.coda.ranks;

import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import java.util.concurrent.CompletableFuture;

public class RankCommand extends AbstractCommand {

    private final CodaRanksPlugin plugin;

    public RankCommand(CodaRanksPlugin plugin) {
        super("rank", "Manage ranks");
        this.plugin = plugin;
    }

    @Override
    protected CompletableFuture<Void> execute(CommandContext context) {
        context.sender().sendMessage(Message.raw("Coda Ranks v" + plugin.getManifest().getVersion().toString()));
        context.sender().sendMessage(Message.raw("Use /rank <list|create|delete|info|prefix|suffix|color|weight|parent|permission|user|reload>"));
        return CompletableFuture.completedFuture(null);
    }
}