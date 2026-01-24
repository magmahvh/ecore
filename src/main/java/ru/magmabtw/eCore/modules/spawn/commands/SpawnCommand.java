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

public class SpawnCommand extends BaseCommand {
    public SpawnCommand(ECore core, BaseModule module) {
        super(core, module);
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Config.getTranslate(getCore(), "modules.spawn.messages.notPlayer"));
            return true;
        }
        World world = Bukkit.getWorld(Objects.requireNonNull(getCore().getConfig().getString("modules.spawn.world")));
        double x = getCore().getConfig().getDouble("modules.spawn.x");
        double y = getCore().getConfig().getDouble("modules.spawn.y");
        double z = getCore().getConfig().getDouble("modules.spawn.z");
        float yaw = getCore().getConfig().getInt("modules.spawn.yaw");
        float pitch = getCore().getConfig().getInt("modules.spawn.pitch");

        player.teleport(new Location(
                world, x, y, z, yaw, pitch
        ));
        sender.sendMessage(Config.getTranslate(getCore(), "modules.spawn.messages.success"));
        return true;
    }
}
