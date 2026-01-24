package ru.magmabtw.eCore.utils.database.impl;

import ru.magmabtw.eCore.ECore;
import ru.magmabtw.eCore.modules.whitelist.Whitelist;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CompletableFuture;

public class WhitelistManager {
    private final ECore core;
    private final Set<String> cache = ConcurrentHashMap.newKeySet();

    public WhitelistManager(ECore core) {
        this.core = core;
    }

    public void loadCache() {
        CompletableFuture.runAsync(() -> {
            String sql = "SELECT username FROM whitelist";
            try (Connection conn = core.getDatabase().getConnection();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {

                while (rs.next()) {
                    cache.add(rs.getString("username").toLowerCase());
                }
                core.getLogger().info("Загружено " + cache.size() + " игроков в кэш вайтлиста.");
            } catch (SQLException e) {
                e.printStackTrace();
            }
        });
    }

    public boolean is(String username) {
        return cache.contains(username.toLowerCase());
    }

    public List<String> getList() {
        return cache.stream().toList();
    }

    public boolean add(String username) {
        String name = username.toLowerCase();
        if (cache.contains(name)) return false;
        cache.add(name);

        CompletableFuture.runAsync(() -> {
            String sql = "INSERT OR IGNORE INTO whitelist(username) VALUES(?)";
            try (Connection conn = core.getDatabase().getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, name);
                pstmt.executeUpdate();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        });
        return true;
    }

    public boolean remove(String username) {
        String name = username.toLowerCase();
        if (!cache.contains(name)) return false;
        cache.remove(name);

        CompletableFuture.runAsync(() -> {
            String sql = "DELETE FROM whitelist WHERE username = ?";
            try (Connection conn = core.getDatabase().getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, name);
                pstmt.executeUpdate();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        });
        return true;
    }
}