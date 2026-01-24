package ru.magmabtw.eCore.modules.spawn.commands;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import ru.magmabtw.eCore.ECore;
import ru.magmabtw.eCore.modules.BaseCommand;
import ru.magmabtw.eCore.modules.BaseModule;
import ru.magmabtw.eCore.utils.config.Config;

import java.util.Objects;

public class SetSpawnCommand extends BaseCommand {
    public SetSpawnCommand(ECore core, BaseModule module) {
        super(core, module);
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Config.getTranslate(getCore(), "modules.setspawn.messages.notPlayer"));
            return true;
        }

        getCore().getConfig().set("modules.spawn.world", player.getWorld().getName());
        getCore().getConfig().set("modules.spawn.x", player.getX());
        getCore().getConfig().set("modules.spawn.y", player.getY());
        getCore().getConfig().set("modules.spawn.z", player.getZ());
        getCore().getConfig().set("modules.spawn.yaw", player.getYaw());
        getCore().getConfig().set("modules.spawn.pitch", player.getPitch());
        getCore().saveConfig();

        sender.sendMessage(Config.getTranslate(getCore(), "modules.setspawn.messages.success")
                .replace("%x%", String.valueOf(Math.round(player.getX())))
                .replace("%y%", String.valueOf(Math.round(player.getY())))
                .replace("%z%", String.valueOf(Math.round(player.getZ())))
                .replace("%yaw%", String.valueOf(Math.round(player.getYaw())))
                .replace("%pitch%", String.valueOf(Math.round(player.getPitch())))
        );
        return true;
    }
}
