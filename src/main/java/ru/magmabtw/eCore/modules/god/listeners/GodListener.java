package ru.magmabtw.eCore.modules.god.listeners;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageEvent;
import ru.magmabtw.eCore.ECore;
import ru.magmabtw.eCore.modules.BaseListener;
import ru.magmabtw.eCore.modules.BaseModule;
import ru.magmabtw.eCore.modules.god.God;

public class GodListener extends BaseListener {
    public GodListener(ECore core, BaseModule module) {
        super(core, module);
    }

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player player) {
            if (((God) getModule()).getGodPlayers().contains(player.getUniqueId())) {
                player.setFireTicks(0);
                player.setFoodLevel(20);
                player.setSaturation(20);
                event.setCancelled(true);
            }
        }
    }
}