package ru.magmabtw.eCore.modules.whitelist.listeners;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import ru.magmabtw.eCore.ECore;
import ru.magmabtw.eCore.modules.BaseListener;
import ru.magmabtw.eCore.modules.BaseModule;
import ru.magmabtw.eCore.modules.whitelist.Whitelist;
import ru.magmabtw.eCore.utils.database.impl.WhitelistManager;

public class WhitelistListener extends BaseListener {
    WhitelistManager manager;

    public WhitelistListener(ECore core, BaseModule module) {
        super(core, module);

        this.manager = ((Whitelist) module).getManager();
    }

    @EventHandler
    public void onAsyncLogin(AsyncPlayerPreLoginEvent event) {
        String username = event.getName();

        if (!this.manager.is(username) && ((Whitelist) getModule()).isEnabled()) {
            Component kickMessage = Component.text("You are not access")
                    .color(NamedTextColor.RED);

            event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_WHITELIST, kickMessage);
        }
    }
}
