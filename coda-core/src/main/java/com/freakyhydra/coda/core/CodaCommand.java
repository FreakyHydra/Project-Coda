package com.freakyhydra.coda.core;

import com.freakyhydra.coda.api.CodaAPI;
import com.freakyhydra.coda.api.ModuleInfo;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.OptionalArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.plugin.PluginBase;
import com.hypixel.hytale.server.core.plugin.PluginManager;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class CodaCommand extends AbstractCommand {

    private final CodaCorePlugin plugin;
    private final OptionalArg<String> subcommandArg;

    public CodaCommand(CodaCorePlugin plugin) {
        super("coda", "Coda server management command");
        this.plugin = plugin;
        this.subcommandArg = withOptionalArg("subcommand", "Subcommand to run", ArgTypes.STRING);
    }

    @Override
    protected CompletableFuture<Void> execute(CommandContext context) {
        if (!context.provided(subcommandArg)) {
            sendHelp(context);
            return CompletableFuture.completedFuture(null);
        }

        String sub = context.get(subcommandArg).toLowerCase();
        switch (sub) {
            case "version" -> handleVersion(context);
            case "modules" -> handleModules(context);
            case "plugins" -> handlePlugins(context);
            case "reload" -> handleReload(context);
            case "diagnostics" -> handleDiagnostics(context);
            default -> {
                context.sender().sendMessage(
                    Message.raw("Unknown subcommand: ").color("#FF5555")
                        .insert(Message.raw(sub).color("#FFAAAA"))
                );
                sendHelp(context);
            }
        }
        return CompletableFuture.completedFuture(null);
    }

    // ── /coda ────────────────────────────────────────────────

    private void sendHelp(CommandContext ctx) {
        ctx.sender().sendMessage(Message.raw(""));
        ctx.sender().sendMessage(
            Message.raw("  ⚡ Coda ").color("#65D66E").bold(true)
                .insert(Message.raw("v" + plugin.getManifest().getVersion().toString()).color("#AAAAAA").monospace(true))
        );
        ctx.sender().sendMessage(Message.raw("  ─────────────────────────────").color("#555555"));
        ctx.sender().sendMessage(
            Message.raw("  /coda version").color("#FFFFFF")
                .insert(Message.raw(" — Show version info").color("#888888"))
        );
        ctx.sender().sendMessage(
            Message.raw("  /coda modules").color("#FFFFFF")
                .insert(Message.raw(" — List Coda modules").color("#888888"))
        );
        ctx.sender().sendMessage(
            Message.raw("  /coda plugins").color("#FFFFFF")
                .insert(Message.raw(" — List all server plugins").color("#888888"))
        );
        ctx.sender().sendMessage(
            Message.raw("  /coda diagnostics").color("#FFFFFF")
                .insert(Message.raw(" — System diagnostics").color("#888888"))
        );
        ctx.sender().sendMessage(Message.raw(""));
    }

    // ── /coda version ────────────────────────────────────────

    private void handleVersion(CommandContext ctx) {
        String coreVersion = plugin.getManifest().getVersion().toString();
        String apiVersion = CodaAPI.getInstance().getApiVersion().toSemver();

        ctx.sender().sendMessage(Message.raw(""));
        ctx.sender().sendMessage(
            Message.raw("  Coda Core").color("#65D66E").bold(true)
                .insert(Message.raw(" v" + coreVersion).color("#AAAAAA").monospace(true))
        );
        ctx.sender().sendMessage(
            Message.raw("  Coda API").color("#65D66E")
                .insert(Message.raw(" v" + apiVersion).color("#AAAAAA").monospace(true))
        );
        ctx.sender().sendMessage(Message.raw(""));
    }

    // ── /coda modules ────────────────────────────────────────

    private void handleModules(CommandContext ctx) {
        var modules = plugin.getModuleDetector().getDetectedModules();

        ctx.sender().sendMessage(Message.raw(""));
        ctx.sender().sendMessage(
            Message.raw("  Coda Modules").color("#65D66E").bold(true)
                .insert(Message.raw(" (" + (modules.size() + 1) + ")").color("#888888"))
        );
        ctx.sender().sendMessage(Message.raw("  ─────────────────────────────").color("#555555"));

        // Core is always present
        ctx.sender().sendMessage(
            Message.raw("  ● CodaCore").color("#65D66E")
                .insert(Message.raw(" v" + plugin.getManifest().getVersion().toString()).color("#AAAAAA").monospace(true))
                .insert(Message.raw(" [parent]").color("#555555").italic(true))
        );

        if (modules.isEmpty()) {
            ctx.sender().sendMessage(
                Message.raw("  No additional modules detected.").color("#888888").italic(true)
            );
        } else {
            for (ModuleInfo info : modules.values()) {
                ctx.sender().sendMessage(
                    Message.raw("  ● " + info.name()).color("#65D66E")
                        .insert(Message.raw(" v" + info.version()).color("#AAAAAA").monospace(true))
                        .insert(Message.raw(" [" + info.state() + "]").color("#555555").italic(true))
                );
            }
        }
        ctx.sender().sendMessage(Message.raw(""));
    }

    // ── /coda plugins ────────────────────────────────────────

    private void handlePlugins(CommandContext ctx) {
        List<PluginBase> allPlugins = PluginManager.get().getPlugins();

        // Separate Coda plugins from others
        var codaPlugins = allPlugins.stream()
            .filter(p -> p.getIdentifier().getGroup().equals("com.freakyhydra"))
            .sorted((a, b) -> a.getName().compareToIgnoreCase(b.getName()))
            .toList();

        var hytalePlugins = allPlugins.stream()
            .filter(p -> p.getIdentifier().getGroup().equals("Hytale"))
            .sorted((a, b) -> a.getName().compareToIgnoreCase(b.getName()))
            .toList();

        var otherPlugins = allPlugins.stream()
            .filter(p -> !p.getIdentifier().getGroup().equals("com.freakyhydra")
                      && !p.getIdentifier().getGroup().equals("Hytale"))
            .sorted((a, b) -> a.getName().compareToIgnoreCase(b.getName()))
            .toList();

        ctx.sender().sendMessage(Message.raw(""));
        ctx.sender().sendMessage(
            Message.raw("  ⚡ Server Plugins").color("#65D66E").bold(true)
                .insert(Message.raw(" (" + allPlugins.size() + " total)").color("#888888"))
        );
        ctx.sender().sendMessage(Message.raw("  ═══════════════════════════════════════").color("#555555"));

        // Coda plugins section
        if (!codaPlugins.isEmpty()) {
            ctx.sender().sendMessage(Message.raw(""));
            ctx.sender().sendMessage(
                Message.raw("  ⬢ CODA").color("#65D66E").bold(true)
                    .insert(Message.raw(" (" + codaPlugins.size() + ")").color("#888888"))
            );
            ctx.sender().sendMessage(Message.raw("  ─────────────────────────────").color("#555555"));
            for (PluginBase p : codaPlugins) {
                sendPluginEntry(ctx, p, "#65D66E");
            }
        }

        // Third-party plugins section
        if (!otherPlugins.isEmpty()) {
            ctx.sender().sendMessage(Message.raw(""));
            ctx.sender().sendMessage(
                Message.raw("  ⬡ PLUGINS").color("#FFAA00").bold(true)
                    .insert(Message.raw(" (" + otherPlugins.size() + ")").color("#888888"))
            );
            ctx.sender().sendMessage(Message.raw("  ─────────────────────────────").color("#555555"));
            for (PluginBase p : otherPlugins) {
                sendPluginEntry(ctx, p, "#FFAA00");
            }
        }

        // Hytale built-in section (collapsed)
        if (!hytalePlugins.isEmpty()) {
            ctx.sender().sendMessage(Message.raw(""));
            ctx.sender().sendMessage(
                Message.raw("  ◆ HYTALE").color("#55AAAA").bold(true)
                    .insert(Message.raw(" (" + hytalePlugins.size() + " built-in)").color("#888888"))
            );
            ctx.sender().sendMessage(Message.raw("  ─────────────────────────────").color("#555555"));
            for (PluginBase p : hytalePlugins) {
                sendPluginEntry(ctx, p, "#55AAAA");
            }
        }

        ctx.sender().sendMessage(Message.raw(""));
        ctx.sender().sendMessage(
            Message.raw("  ═══════════════════════════════════════").color("#555555")
        );
        ctx.sender().sendMessage(
            Message.raw("  " + allPlugins.size() + " plugins loaded").color("#888888")
                .insert(Message.raw(" • ").color("#555555"))
                .insert(Message.raw(codaPlugins.size() + " Coda").color("#65D66E"))
                .insert(Message.raw(" • ").color("#555555"))
                .insert(Message.raw(otherPlugins.size() + " third-party").color("#FFAA00"))
                .insert(Message.raw(" • ").color("#555555"))
                .insert(Message.raw(hytalePlugins.size() + " built-in").color("#55AAAA"))
        );
        ctx.sender().sendMessage(Message.raw(""));
    }

    private void sendPluginEntry(CommandContext ctx, PluginBase plugin, String color) {
        String name = plugin.getName();
        String version = plugin.getManifest() != null
            ? plugin.getManifest().getVersion().toString()
            : "?";
        String state = plugin.isEnabled() ? "●" : "○";
        String stateColor = plugin.isEnabled() ? color : "#666666";

        ctx.sender().sendMessage(
            Message.raw("  " + state + " ").color(stateColor)
                .insert(Message.raw(name).color(stateColor))
                .insert(Message.raw(" v" + version).color("#777777").monospace(true))
        );
    }

    // ── /coda reload ─────────────────────────────────────────

    private void handleReload(CommandContext ctx) {
        ctx.sender().sendMessage(
            Message.raw("  Coda reload is not yet implemented.").color("#FFAA00").italic(true)
        );
    }

    // ── /coda diagnostics ────────────────────────────────────

    private void handleDiagnostics(CommandContext ctx) {
        String coreVersion = plugin.getManifest().getVersion().toString();
        String apiVersion = CodaAPI.getInstance().getApiVersion().toSemver();
        int pluginCount = PluginManager.get().getPlugins().size();
        int moduleCount = plugin.getModuleDetector().getDetectedModules().size();

        ctx.sender().sendMessage(Message.raw(""));
        ctx.sender().sendMessage(
            Message.raw("  Coda Diagnostics").color("#65D66E").bold(true)
        );
        ctx.sender().sendMessage(Message.raw("  ─────────────────────────────").color("#555555"));
        ctx.sender().sendMessage(
            Message.raw("  Core version:  ").color("#AAAAAA")
                .insert(Message.raw(coreVersion).color("#FFFFFF").monospace(true))
        );
        ctx.sender().sendMessage(
            Message.raw("  API version:   ").color("#AAAAAA")
                .insert(Message.raw(apiVersion).color("#FFFFFF").monospace(true))
        );
        ctx.sender().sendMessage(
            Message.raw("  API status:    ").color("#AAAAAA")
                .insert(Message.raw("INITIALIZED").color("#65D66E").bold(true))
        );
        ctx.sender().sendMessage(
            Message.raw("  Server plugins:").color("#AAAAAA")
                .insert(Message.raw(" " + pluginCount).color("#FFFFFF").monospace(true))
        );
        ctx.sender().sendMessage(
            Message.raw("  Coda modules:  ").color("#AAAAAA")
                .insert(Message.raw(" " + (moduleCount + 1)).color("#FFFFFF").monospace(true))
        );
        ctx.sender().sendMessage(Message.raw(""));
    }
}