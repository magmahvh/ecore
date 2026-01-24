package ru.magmabtw.eCore.modules.perms.core;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.permissions.PermissionAttachment;
import ru.magmabtw.eCore.ECore;

import java.util.*;

public class PermissionService {
    private final ECore core;
    private final PermissionStorage storage;
    private final Map<UUID, PermissionAttachment> attachments = new HashMap<>();

    public PermissionService(ECore core, PermissionStorage storage) {
        this.core = core;
        this.storage = storage;
    }

    public void refreshOnline() {
        for (Player p : Bukkit.getOnlinePlayers()) {
            refreshPlayer(p);
        }
    }

    public void removeAttachment(UUID uuid) {
        PermissionAttachment at = attachments.remove(uuid);
        if (at != null) {
            try { at.remove(); } catch (Throwable ignored) {}
        }
    }

    public void refreshPlayer(Player player) {
        UUID uuid = player.getUniqueId();
        removeAttachment(uuid);
        storage.ensureUser(uuid, player.getName());

        String world = player.getWorld() != null ? player.getWorld().getName() : null;
        String server = null; // global unless specified by commands
        long now = System.currentTimeMillis() / 1000L;

        Map<String, Boolean> effective = computeEffective(uuid, server, world, now);

        PermissionAttachment attachment = player.addAttachment(core);
        // apply computed permissions
        for (Map.Entry<String, Boolean> e : effective.entrySet()) {
            attachment.setPermission(e.getKey(), e.getValue());
        }
        attachments.put(uuid, attachment);
    }

    public Map<String, Boolean> computeEffective(UUID uuid, String server, String world, long nowEpoch) {
        Map<String, Boolean> result = new LinkedHashMap<>();

        // groups via primary group and its parents ordered by weight asc (parent first), then child, then user perms
        String primary = storage.getPrimaryGroup(uuid).orElse("default");
        List<String> chain = new ArrayList<>();

        // collect parents recursively
        Set<String> parents = storage.getAllParentsRecursive(primary);
        // sort parents by weight ascending
        List<String> parentsOrdered = new ArrayList<>(parents);
        parentsOrdered.sort(Comparator.comparingInt(g -> storage.getGroupMeta(g).map(PermissionStorage.GroupMeta::weight).orElse(0)));
        chain.addAll(parentsOrdered);
        chain.add(primary);

        // group perms
        for (String g : chain) {
            Map<String, Boolean> gp = storage.getGroupPermissions(g, server, world, nowEpoch);
            for (Map.Entry<String, Boolean> e : gp.entrySet()) {
                result.put(e.getKey(), e.getValue()); // later groups override earlier
            }
        }

        // user perms override group perms
        Map<String, Boolean> up = storage.getUserPermissions(uuid, server, world, nowEpoch);
        for (Map.Entry<String, Boolean> e : up.entrySet()) {
            result.put(e.getKey(), e.getValue());
        }
        return result;
    }
}
