package ru.magmabtw.eCore.modules;

import lombok.Getter;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;
import ru.magmabtw.eCore.ECore;

public class BaseCommand implements CommandExecutor {
    @Getter
    private ECore core;
    @Getter
    private BaseModule module;

    public BaseCommand(ECore core, BaseModule module) {
        this.core = core;
        this.module = module;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {
        return false;
    }
}
