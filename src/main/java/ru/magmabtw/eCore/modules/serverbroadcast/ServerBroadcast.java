package ru.magmabtw.eCore.modules.serverbroadcast;

import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPubSub;
import ru.magmabtw.eCore.ECore;
import ru.magmabtw.eCore.modules.BaseModule;
import ru.magmabtw.eCore.modules.serverbroadcast.commands.ServerBroadcastCommand;
import ru.magmabtw.eCore.utils.config.Config;

import java.util.Arrays;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

public class ServerBroadcast extends BaseModule {
    Thread thread;

    public ServerBroadcast(ECore core) {
        super(core);
    }

    @Override
    public void onEnable() {
        getCore().getCommand("serverbroadcast").setExecutor(new ServerBroadcastCommand(getCore(), this));

        this.startListening();
    }

    @Override
    public void onDisable() {
        getCore().getCommand("serverbroadcast").setExecutor(new ServerBroadcastCommand(getCore(), this));

        if (this.thread != null)
            this.thread.interrupt();
    }

    public void publishBroadcast(String message) {
        CompletableFuture.runAsync(() -> {
            try (Jedis jedis = getCore().getRedisManager().getJedisPool().getResource()) {
                jedis.publish("ecore:broadcast", message);
            }
        });
    }

    public void startListening() {
        Thread thread = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                try (Jedis jedis = getCore().getRedisManager().getJedisPool().getResource()) {
                    jedis.subscribe(new JedisPubSub() {
                        @Override
                        public void onMessage(String channel, String message) {
                            getCore().getServer().getOnlinePlayers().forEach(player -> {
                                player.sendMessage("§f");
                                player.sendMessage(Config.getTranslate(getCore(), "modules.serverbroadcast.messages.messageTitle"));
                                player.sendMessage(Config.getTranslate(getCore(), "modules.serverbroadcast.messages.messagePrefix") + message);
                                player.sendMessage("§f");
                            });
                        }
                    }, "ecore:broadcast");
                } catch (Exception e) {
                    try {
                        Thread.sleep(5000);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                    }
                }
            }
        });
        thread.setDaemon(true);
        thread.start();
    }
}
