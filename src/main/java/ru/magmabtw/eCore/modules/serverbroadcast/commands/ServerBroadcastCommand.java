package ru.magmabtw.eCore.modules.serverbroadcast.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;
import ru.magmabtw.eCore.ECore;
import ru.magmabtw.eCore.modules.BaseCommand;
import ru.magmabtw.eCore.modules.BaseModule;
import ru.magmabtw.eCore.modules.serverbroadcast.ServerBroadcast;
import ru.magmabtw.eCore.utils.config.Config;

import java.util.Arrays;
import java.util.stream.Collectors;

public class ServerBroadcastCommand extends BaseCommand {
    public ServerBroadcastCommand(ECore core, BaseModule module) {
        super(core, module);
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {
        if (args.length == 0) {
            sender.sendMessage(Config.getTranslate(getCore(), "modules.serverbroadcast.messages.use"));
            return true;
        }

        ((ServerBroadcast)getModule()).publishBroadcast(Arrays.stream(args).map(Object::toString).collect(Collectors.joining(" ")));
        sender.sendMessage(Config.getTranslate(getCore(), "modules.serverbroadcast.messages.success"));

        return true;
    }
}
