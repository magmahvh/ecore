package ru.magmabtw.eCore.modules.whitelist.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;
import ru.magmabtw.eCore.ECore;
import ru.magmabtw.eCore.modules.BaseCommand;
import ru.magmabtw.eCore.modules.BaseModule;
import ru.magmabtw.eCore.modules.whitelist.Whitelist;
import ru.magmabtw.eCore.utils.config.Config;
import ru.magmabtw.eCore.utils.database.impl.WhitelistManager;

import java.util.stream.Collectors;

public class WhitelistCommand extends BaseCommand {
    WhitelistManager manager;

    public WhitelistCommand(ECore core, BaseModule module) {
        super(core, module);
        this.manager = ((Whitelist) module).getManager();
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {
        if (args.length == 0) {
            sender.sendMessage(Config.getTranslate(getCore(), "modules.whitelist.messages.use"));
            return true;
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "add":
                if (args.length < 2) {
                    sender.sendMessage(Config.getTranslate(getCore(), "modules.whitelist.messages.player"));
                    return false;
                }
                if (this.manager.add(args[1])) {
                    sender.sendMessage(Config.getTranslate(getCore(), "modules.whitelist.messages.add").replace("%player%", args[1]));
                }
                else {
                    sender.sendMessage(Config.getTranslate(getCore(), "modules.whitelist.messages.addError"));
                }
                break;
            case "remove":
                if (args.length < 2) {
                    sender.sendMessage(Config.getTranslate(getCore(), "modules.whitelist.messages.player"));
                    return false;
                }
                if (this.manager.remove(args[1])) {
                    sender.sendMessage(Config.getTranslate(getCore(), "modules.whitelist.messages.remove").replace("%player%", args[1]));
                }
                else {
                    sender.sendMessage(Config.getTranslate(getCore(), "modules.whitelist.messages.removeError"));
                }
                break;
            case "list":
                sender.sendMessage(
                        Config.getTranslate(getCore(), "modules.whitelist.messages.listStatus")
                        .replace("%status%", String.valueOf(((Whitelist) this.getModule()).isEnabled()))
                );
                sender.sendMessage(
                        Config.getTranslate(getCore(), "modules.whitelist.messages.list")
                                .replace("%list%", this.manager.getList().stream().map(Object::toString).collect(Collectors.joining(", ")))
                );
                break;
            case "on":
                ((Whitelist) this.getModule()).setStatus(true);
                sender.sendMessage(Config.getTranslate(getCore(), "modules.whitelist.messages.enabled"));
                break;
            case "off":
                ((Whitelist) this.getModule()).setStatus(false);
                sender.sendMessage(Config.getTranslate(getCore(), "modules.whitelist.messages.disabled"));
                break;
            default:
                sender.sendMessage(Config.getTranslate(getCore(), "messages.unknownSubcommand"));
                break;
        }

        return true;
    }
}
