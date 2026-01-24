package ru.magmabtw.eCore.modules.broadcast.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;
import ru.magmabtw.eCore.ECore;
import ru.magmabtw.eCore.modules.BaseCommand;
import ru.magmabtw.eCore.modules.BaseModule;
import ru.magmabtw.eCore.utils.config.Config;

import java.util.Arrays;
import java.util.stream.Collectors;

public class BroadcastCommand extends BaseCommand {
    public BroadcastCommand(ECore core, BaseModule module) {
        super(core, module);
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {
        if (args.length == 0) {
            sender.sendMessage(Config.getTranslate(getCore(), "modules.broadcast.messages.use"));
            return true;
        }

        sender.sendMessage(Config.getTranslate(getCore(), "modules.broadcast.messages.success"));
        getCore().getServer().getOnlinePlayers().forEach(player -> {
            player.sendMessage("§f");
            player.sendMessage(Config.getTranslate(getCore(), "modules.broadcast.messages.messageTitle"));
            player.sendMessage(Config.getTranslate(getCore(), "modules.broadcast.messages.messagePrefix") + Arrays.stream(args).map(Object::toString).collect(Collectors.joining(" ")));
            player.sendMessage("§f");
        });

        return true;
    }
}
