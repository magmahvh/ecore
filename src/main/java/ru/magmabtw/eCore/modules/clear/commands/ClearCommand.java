package ru.magmabtw.eCore.modules.clear.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import ru.magmabtw.eCore.ECore;
import ru.magmabtw.eCore.modules.BaseCommand;
import ru.magmabtw.eCore.modules.BaseModule;
import ru.magmabtw.eCore.modules.whitelist.Whitelist;
import ru.magmabtw.eCore.utils.config.Config;

public class ClearCommand extends BaseCommand {
    public ClearCommand(ECore core, BaseModule module) {
        super(core, module);
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {
        if (sender instanceof ConsoleCommandSender && args.length == 0) {
            sender.sendMessage(Config.getTranslate(getCore(), "modules.clear.messages.use"));
            return true;
        }

        if (args.length >= 1 && sender.hasPermission("ecore.clear.other")) {
            Player player = Bukkit.getServer().getPlayer(args[0]);
            if (player == null) {
                sender.sendMessage(Config.getTranslate(getCore(), "modules.clear.messages.notFound"));
                return true;
            }
            player.getInventory().clear();
            sender.sendMessage(Config.getTranslate(getCore(), "modules.clear.messages.successOther")
                    .replace("%player%", player.getName()));
        }
        else {
            if (sender instanceof Player player) {
                player.getInventory().clear();
                sender.sendMessage(Config.getTranslate(getCore(), "modules.clear.messages.success"));
            }
        }
        return true;
    }
}
