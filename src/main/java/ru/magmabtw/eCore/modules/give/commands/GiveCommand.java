package ru.magmabtw.eCore.modules.give.commands;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import ru.magmabtw.eCore.ECore;
import ru.magmabtw.eCore.modules.BaseCommand;
import ru.magmabtw.eCore.modules.BaseModule;
import ru.magmabtw.eCore.utils.config.Config;

import java.util.List;

public class GiveCommand extends BaseCommand {
    public GiveCommand(ECore core, BaseModule module) {
        super(core, module);
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {
        // Минимальная проверка аргументов
        if (args.length < 1) {
            sender.sendMessage(Config.getTranslate(getCore(), "modules.give.messages.use"));
            return false; // Вернет usage из plugin.yml
        }

        // 1. Поиск предмета
        Material material = Material.matchMaterial(args[0].toUpperCase());
        if (material == null) {
            sender.sendMessage(Config.getTranslate(getCore(), "modules.give.messages.error"));
            return true;
        }

        String materialName = material.name().toLowerCase();
        if (!sender.hasPermission("ecore.give.bypass")) {
            List<String> blacklist = getCore().getConfig().getStringList("modules.give.blacklist-mask");

            for (String mask : blacklist) {
                if (materialName.contains(mask.toLowerCase())) {
                    sender.sendMessage(Config.getTranslate(getCore(), "modules.give.messages.blacklisted"));
                    return true;
                }
            }
        }

        // 2. Определение количества
        int amount = 1;
        if (args.length >= 2) {
            try {
                amount = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                amount = 1;
            }
        }

        // 3. Определение цели (Target)
        Player target;
        boolean selfGive = true;

        if (args.length >= 3 && sender.hasPermission("ecore.give.other")) {
            target = Bukkit.getPlayer(args[2]);
            if (target == null) {
                sender.sendMessage(Config.getTranslate(getCore(), "messages.errorPlayer"));
                return true;
            }
            selfGive = false;
        } else {
            if (!(sender instanceof Player)) {
                sender.sendMessage(Config.getTranslate(getCore(), "modules.give.messages.notPlayer"));
                return true;
            }
            target = (Player) sender;
        }

        // 4. Выдача предмета
        ItemStack itemStack = new ItemStack(material, amount);
        target.getInventory().addItem(itemStack);

        // 5. Отправка сообщения
        String itemName = material.name().toLowerCase().replace("_", " ");
        if (selfGive) {
            sender.sendMessage(Config.getTranslate(getCore(), "modules.give.messages.success")
                    .replace("%item%", itemName)
                    .replace("%count%", String.valueOf(amount)));
        } else {
            sender.sendMessage(Config.getTranslate(getCore(), "modules.give.messages.successOther")
                    .replace("%item%", itemName)
                    .replace("%count%", String.valueOf(amount))
                    .replace("%player%", target.getName()));
        }

        return true;
    }
}