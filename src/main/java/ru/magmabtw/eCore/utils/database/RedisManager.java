package ru.magmabtw.eCore.utils.database;

import lombok.Getter;
import redis.clients.jedis.JedisPool;

public class RedisManager {
    @Getter
    private final JedisPool jedisPool;

    public RedisManager(String host, int port, String password) {
        if (password != null && !password.isEmpty()) {
            this.jedisPool = new JedisPool(host, port, null, password);
        } else {
            this.jedisPool = new JedisPool(host, port);
        }
    }

    public void close() {
        jedisPool.close();
    }
}
