package ru.magmabtw.eCore.modules.gamemode.commands;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import ru.magmabtw.eCore.ECore;
import ru.magmabtw.eCore.modules.BaseCommand;
import ru.magmabtw.eCore.modules.BaseModule;
import ru.magmabtw.eCore.utils.config.Config;

import java.util.HashMap;
import java.util.Map;

public class GamemodeCommand extends BaseCommand {
    private final Map<String, GameMode> gmMap = new HashMap<>();

    public GamemodeCommand(ECore core, BaseModule module) {
        super(core, module);
        setupModes();
    }

    private void setupModes() {
        gmMap.put("0", GameMode.SURVIVAL);
        gmMap.put("s", GameMode.SURVIVAL);
        gmMap.put("survival", GameMode.SURVIVAL);

        gmMap.put("1", GameMode.CREATIVE);
        gmMap.put("c", GameMode.CREATIVE);
        gmMap.put("creative", GameMode.CREATIVE);

        gmMap.put("2", GameMode.ADVENTURE);
        gmMap.put("a", GameMode.ADVENTURE);
        gmMap.put("adventure", GameMode.ADVENTURE);

        gmMap.put("3", GameMode.SPECTATOR);
        gmMap.put("sp", GameMode.SPECTATOR);
        gmMap.put("spectator", GameMode.SPECTATOR);
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {
        if (args.length < 1) {
            sender.sendMessage(Config.getTranslate(getCore(), "modules.gamemode.messages.use"));
            return true;
        }

        GameMode mode = gmMap.get(args[0].toLowerCase());
        if (mode == null) {
            sender.sendMessage(Config.getTranslate(getCore(), "modules.gamemode.messages.errorMode"));
            return true;
        }

        String modeName = mode.name().toLowerCase();
        if (!sender.hasPermission("ecore.gamemode." + modeName) && !sender.hasPermission("ecore.gamemode.*")) {
            sender.sendMessage(Config.getTranslate(getCore(), "messages.noPermission"));
            return true;
        }

        // 3. Определение цели
        Player target;
        if (args.length >= 2) {
            if (!sender.hasPermission("ecore.gamemode.other")) {
                sender.sendMessage(Config.getTranslate(getCore(), "messages.noPermission"));
                return true;
            }
            target = Bukkit.getPlayer(args[1]);
            if (target == null) {
                sender.sendMessage(Config.getTranslate(getCore(), "messages.errorPlayer"));
                return true;
            }
        } else {
            if (!(sender instanceof Player)) {
                sender.sendMessage(Config.getTranslate(getCore(), "modules.gamemode.messages.consoleUse"));
                return true;
            }
            target = (Player) sender;
        }

        // 4. Смена режима
        target.setGameMode(mode);

        // 5. Сообщения
        if (target.equals(sender)) {
            sender.sendMessage(Config.getTranslate(getCore(), "modules.gamemode.messages.success")
                    .replace("%mode%", modeName));
        } else {
            sender.sendMessage(Config.getTranslate(getCore(), "modules.gamemode.messages.successOther")
                    .replace("%mode%", modeName)
                    .replace("%player%", target.getName()));

            target.sendMessage(Config.getTranslate(getCore(), "modules.gamemode.messages.targetNotify")
                    .replace("%mode%", modeName));
        }

        return true;
    }
}