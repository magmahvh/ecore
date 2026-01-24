package ru.magmabtw.eCore.modules.heal.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import ru.magmabtw.eCore.ECore;
import ru.magmabtw.eCore.modules.BaseCommand;
import ru.magmabtw.eCore.modules.BaseModule;
import ru.magmabtw.eCore.utils.config.Config;

public class HealCommand extends BaseCommand {
    public HealCommand(ECore core, BaseModule module) {
        super(core, module);
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {
        Player target;

        if (args.length >= 1 && sender.hasPermission("ecore.heal.other")) {
            target = Bukkit.getPlayer(args[0]);
            if (target == null) {
                sender.sendMessage(Config.getTranslate(getCore(), "messages.errorPlayer"));
                return true;
            }
        } else {
            if (!(sender instanceof Player player)) return true;
            target = player;
        }

        target.setHealth(target.getMaxHealth());
        target.setFireTicks(0);
        target.getActivePotionEffects().forEach(effect -> target.removePotionEffect(effect.getType()));

        if (target.equals(sender)) {
            sender.sendMessage(Config.getTranslate(getCore(), "modules.heal.messages.success"));
        } else {
            sender.sendMessage(Config.getTranslate(getCore(), "modules.heal.messages.successOther").replace("%player%", target.getName()));
        }

        return true;
    }
}