package ru.magmabtw.eCore.modules.perms.commands;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import ru.magmabtw.eCore.ECore;
import ru.magmabtw.eCore.modules.BaseCommand;
import ru.magmabtw.eCore.modules.BaseModule;
import ru.magmabtw.eCore.modules.perms.Perms;
import ru.magmabtw.eCore.utils.config.Config;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PermsCommand extends BaseCommand {
    private final Perms perms;

    public PermsCommand(ECore core, BaseModule module) {
        super(core, module);
        this.perms = (Perms) module;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {
        if (args.length == 0) {
            sender.sendMessage(msg("use"));
            return true;
        }
        try {
            switch (args[0].toLowerCase(Locale.ROOT)) {
                case "refresh" -> {
                    if (args.length >= 2) {
                        UUID uuid = resolveUuid(args[1]);
                        if (uuid == null) { sender.sendMessage(msg("playerNotFound")); return true; }
                        Player p = Bukkit.getPlayer(uuid);
                        if (p != null) perms.getService().refreshPlayer(p);
                        sender.sendMessage(msg("refreshOne").replace("%player%", args[1]));
                    } else {
                        perms.getService().refreshOnline();
                        sender.sendMessage(msg("refreshAll"));
                    }
                }
                case "group" -> handleGroup(sender, Arrays.copyOfRange(args, 1, args.length));
                case "user" -> handleUser(sender, Arrays.copyOfRange(args, 1, args.length));
                default -> sender.sendMessage(msg("unknownSubcommand"));
            }
        } catch (Exception e) {
            sender.sendMessage(msg("error").replace("%error%", String.valueOf(e.getMessage())));
        }
        return true;
    }

    private void handleGroup(CommandSender sender, String[] args) {
        if (args.length == 0) { sender.sendMessage(msg("groupUse")); return; }
        String sub = args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "create" -> {
                if (args.length < 2) { sender.sendMessage(msg("groupUse")); return; }
                boolean ok = perms.getStorage().createGroup(args[1]);
                sender.sendMessage(ok ? msg("groupCreated").replace("%group%", args[1]) : msg("groupCreateError"));
                if (ok) perms.getService().refreshOnline();
            }
            case "delete" -> {
                if (args.length < 2) { sender.sendMessage(msg("groupUse")); return; }
                boolean ok = perms.getStorage().deleteGroup(args[1]);
                sender.sendMessage(ok ? msg("groupDeleted").replace("%group%", args[1]) : msg("groupDeleteError"));
                if (ok) perms.getService().refreshOnline();
            }
            case "list" -> {
                List<String> groups = perms.getStorage().listGroups();
                sender.sendMessage(msg("groupList").replace("%list%", String.join(", ", groups)));
            }
            case "perm" -> {
                if (args.length < 2) { sender.sendMessage(msg("groupPermUse")); return; }
                String action = args[1].toLowerCase(Locale.ROOT);
                if (action.equals("list")) {
                    if (args.length < 3) { sender.sendMessage(msg("groupPermUse")); return; }
                    String group = args[2];
                    List<String> list = perms.getStorage().listGroupPermissions(group);
                    sender.sendMessage(msg("groupPermList").replace("%group%", group).replace("%list%", String.join(", ", list)));
                    return;
                }
                if (args.length < 3) { sender.sendMessage(msg("groupPermUse")); return; }
                String group = args[2];
                if (action.equals("add")) {
                    if (args.length < 4) { sender.sendMessage(msg("groupPermUse")); return; }
                    String perm = args[3];
                    boolean value = args.length >= 5 ? Boolean.parseBoolean(args[4]) : true;
                    Long time = args.length >= 6 ? parseDuration(args[5]) : null;
                    String server = args.length >= 7 ? emptyToNull(args[6]) : null;
                    String world = args.length >= 8 ? emptyToNull(args[7]) : null;
                    boolean ok = perms.getStorage().addGroupPermission(group, perm, value, server, world, time == null ? null : (System.currentTimeMillis()/1000L + time));
                    sender.sendMessage(ok ? msg("groupPermAdded").replace("%group%", group).replace("%permission%", perm) : msg("error").replace("%error%", "failed"));
                    if (ok) perms.getService().refreshOnline();
                } else if (action.equals("remove")) {
                    if (args.length < 4) { sender.sendMessage(msg("groupPermUse")); return; }
                    String perm = args[3];
                    String server = args.length >= 5 ? emptyToNull(args[4]) : null;
                    String world = args.length >= 6 ? emptyToNull(args[5]) : null;
                    boolean ok = perms.getStorage().removeGroupPermission(group, perm, server, world);
                    sender.sendMessage(ok ? msg("groupPermRemoved").replace("%group%", group).replace("%permission%", perm) : msg("error").replace("%error%", "failed"));
                    if (ok) perms.getService().refreshOnline();
                } else {
                    sender.sendMessage(msg("unknownSubcommand"));
                }
            }
            case "parent" -> {
                if (args.length < 2) { sender.sendMessage(msg("groupParentUse")); return; }
                if (args[1].equalsIgnoreCase("list")) {
                    if (args.length < 3) { sender.sendMessage(msg("groupParentUse")); return; }
                    String child = args[2];
                    List<String> parents = perms.getStorage().listGroupParents(child);
                    sender.sendMessage(msg("groupParentList").replace("%group%", child).replace("%list%", String.join(", ", parents)));
                    return;
                }
                if (args.length < 4) { sender.sendMessage(msg("groupParentUse")); return; }
                String act = args[1].toLowerCase(Locale.ROOT);
                String child = args[2];
                String parent = args[3];
                perms.getStorage().setGroupParent(child, parent, act.equals("add"));
                sender.sendMessage(msg("groupParentDone"));
                perms.getService().refreshOnline();
            }
            case "meta" -> {
                if (args.length < 4) { sender.sendMessage(msg("groupMetaUse")); return; }
                if (!args[1].equalsIgnoreCase("set")) { sender.sendMessage(msg("groupMetaUse")); return; }
                String group = args[2];
                String key = args[3];
                String value = args.length >= 5 ? String.join(" ", Arrays.copyOfRange(args, 4, args.length)) : "";
                boolean ok = perms.getStorage().setGroupMeta(group, key, value);
                sender.sendMessage(ok ? msg("groupMetaUpdated") : msg("error").replace("%error%", "failed"));
                if (ok) perms.getService().refreshOnline();
            }
            default -> sender.sendMessage(msg("unknownSubcommand"));
        }
    }

    private void handleUser(CommandSender sender, String[] args) {
        if (args.length == 0) { sender.sendMessage(msg("userUse")); return; }
        UUID uuid = resolveUuid(args[0]);
        if (uuid == null) { sender.sendMessage(msg("playerNotFound")); return; }
        String name = args[0];
        if (args.length >= 2) {
            switch (args[1].toLowerCase(Locale.ROOT)) {
                case "parent", "group" -> {
                    if (args.length < 4 || !args[2].equalsIgnoreCase("set")) { sender.sendMessage(msg("userUse")); return; }
                    boolean ok = perms.getStorage().setPrimaryGroup(uuid, args[3]);
                    if (ok) {
                        Player p = Bukkit.getPlayer(uuid);
                        if (p != null) perms.getService().refreshPlayer(p);
                    }
                    sender.sendMessage(ok ? msg("userGroupUpdated") : msg("error").replace("%error%", "failed"));
                }
                case "perm" -> {
                    if (args.length < 3) { sender.sendMessage(msg("userPermUse")); return; }
                    String act = args[2].toLowerCase(Locale.ROOT);
                    if (act.equals("list")) {
                        List<String> list = perms.getStorage().listUserPermissions(uuid);
                        sender.sendMessage(msg("userPermList").replace("%player%", name).replace("%list%", String.join(", ", list)));
                        return;
                    }
                    if (args.length < 4) { sender.sendMessage(msg("userPermUse")); return; }
                    if (act.equals("add")) {
                        String perm = args[3];
                        boolean value = args.length >= 5 ? Boolean.parseBoolean(args[4]) : true;
                        Long time = args.length >= 6 ? parseDuration(args[5]) : null;
                        String server = args.length >= 7 ? emptyToNull(args[6]) : null;
                        String world = args.length >= 8 ? emptyToNull(args[7]) : null;
                        boolean ok = perms.getStorage().addUserPermission(uuid, perm, value, server, world, time == null ? null : (System.currentTimeMillis()/1000L + time));
                        if (ok) {
                            Player p = Bukkit.getPlayer(uuid);
                            if (p != null) perms.getService().refreshPlayer(p);
                        }
                        sender.sendMessage(ok ? msg("userPermAdded").replace("%permission%", perm) : msg("error").replace("%error%", "failed"));
                    } else if (act.equals("remove")) {
                        String perm = args[3];
                        String server = args.length >= 5 ? emptyToNull(args[4]) : null;
                        String world = args.length >= 6 ? emptyToNull(args[5]) : null;
                        boolean ok = perms.getStorage().removeUserPermission(uuid, perm, server, world);
                        if (ok) {
                            Player p = Bukkit.getPlayer(uuid);
                            if (p != null) perms.getService().refreshPlayer(p);
                        }
                        sender.sendMessage(ok ? msg("userPermRemoved").replace("%permission%", perm) : msg("error").replace("%error%", "failed"));
                    } else {
                        sender.sendMessage(msg("unknownSubcommand"));
                    }
                }
                case "info" -> {
                    String primary = perms.getStorage().getPrimaryGroup(uuid).orElse("default");
                    Map<String, Boolean> eff = perms.getService().computeEffective(uuid, null, null, System.currentTimeMillis()/1000L);
                    sender.sendMessage(msg("userInfo").replace("%player%", name).replace("%group%", primary).replace("%count%", String.valueOf(eff.size())));
                }
                default -> sender.sendMessage(msg("unknownSubcommand"));
            }
        } else {
            sender.sendMessage(msg("userUse"));
        }
    }

    private static UUID resolveUuid(String nameOrUuid) {
        try { return UUID.fromString(nameOrUuid); } catch (IllegalArgumentException ignore) {}
        Player p = Bukkit.getPlayerExact(nameOrUuid);
        if (p != null) return p.getUniqueId();
        OfflinePlayer off = Bukkit.getOfflinePlayer(nameOrUuid);
        return off != null && off.getUniqueId() != null ? off.getUniqueId() : null;
    }

    private static String emptyToNull(String s) { return (s == null || s.isEmpty() || s.equals("*")) ? null : s; }

    private static final Pattern DUR = Pattern.compile("^([0-9]+)([smhdw])$");
    private static Long parseDuration(String s) {
        if (s == null || s.isEmpty()) return null;
        if (s.equalsIgnoreCase("permanent") || s.equalsIgnoreCase("perm") || s.equalsIgnoreCase("forever")) return null;
        Matcher m = DUR.matcher(s.toLowerCase(Locale.ROOT));
        if (!m.matches()) return null;
        long num = Long.parseLong(m.group(1));
        return switch (m.group(2)) {
            case "s" -> num;
            case "m" -> num * 60;
            case "h" -> num * 3600;
            case "d" -> num * 86400;
            case "w" -> num * 604800;
            default -> null;
        };
    }

    private String msg(String key) {
        String path = "modules.perms.messages." + key;
        String s = Config.getTranslate(getCore(), path);
        if (s == null) s = key;
        return s;
    }
}
