package ru.magmabtw.eCore.modules.god.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import ru.magmabtw.eCore.ECore;
import ru.magmabtw.eCore.modules.BaseCommand;
import ru.magmabtw.eCore.modules.BaseModule;
import ru.magmabtw.eCore.modules.god.God;
import ru.magmabtw.eCore.utils.config.Config;

public class GodCommand extends BaseCommand {
    public GodCommand(ECore core, BaseModule module) {
        super(core, module);
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {
        Player target;

        if (args.length >= 1 && sender.hasPermission("ecore.god.other")) {
            target = Bukkit.getPlayer(args[0]);
            if (target == null) {
                sender.sendMessage(Config.getTranslate(getCore(), "messages.errorPlayer"));
                return true;
            }
        } else {
            if (!(sender instanceof Player player)) return true;
            target = player;
        }

        boolean enabled = ((God) getModule()).toggleGod(target.getUniqueId());
        String status = enabled ? "enabled" : "disabled";

        if (target.equals(sender)) {
            sender.sendMessage(Config.getTranslate(getCore(), "modules.god.messages." + status));
        } else {
            sender.sendMessage(Config.getTranslate(getCore(), "modules.god.messages." + status + "Other")
                    .replace("%player%", target.getName()));
        }

        return true;
    }
}