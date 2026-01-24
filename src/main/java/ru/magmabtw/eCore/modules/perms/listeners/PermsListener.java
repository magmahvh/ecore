package ru.magmabtw.eCore.modules.perms.listeners;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import ru.magmabtw.eCore.ECore;
import ru.magmabtw.eCore.modules.BaseListener;
import ru.magmabtw.eCore.modules.perms.Perms;

import java.util.UUID;

public class PermsListener extends BaseListener {
    private final Perms module;

    public PermsListener(ECore core, Perms module) {
        super(core, module);
        this.module = module;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        module.getStorage().ensureUser(p.getUniqueId(), p.getName());
        module.getService().refreshPlayer(p);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        UUID id = e.getPlayer().getUniqueId();
        module.getService().removeAttachment(id);
    }

    @EventHandler
    public void onWorldChange(PlayerChangedWorldEvent e) {
        module.getService().refreshPlayer(e.getPlayer());
    }
}
