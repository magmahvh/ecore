package ru.magmabtw.eCore.modules.perms.core;

import ru.magmabtw.eCore.utils.database.Database;

import java.sql.*;
import java.util.*;

public class PermissionStorage {
    private final Database db;

    public PermissionStorage(Database globalDb) {
        this.db = globalDb;
        ensureSchema();
    }

    private void exec(String sql) throws SQLException {
        try (Statement st = db.getConnection().createStatement()) {
            st.execute(sql);
        }
    }

    private void ensureSchema() {
        try {
            exec("""
                CREATE TABLE IF NOT EXISTS lp_users (
                    uuid TEXT PRIMARY KEY,
                    username TEXT,
                    primary_group TEXT
                )
            """);
            exec("""
                CREATE TABLE IF NOT EXISTS lp_groups (
                    name TEXT PRIMARY KEY,
                    weight INTEGER DEFAULT 0,
                    prefix TEXT,
                    suffix TEXT
                )
            """);
            exec("""
                CREATE TABLE IF NOT EXISTS lp_user_permissions (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    uuid TEXT NOT NULL,
                    permission TEXT NOT NULL,
                    value INTEGER NOT NULL DEFAULT 1,
                    server TEXT,
                    world TEXT,
                    expiry INTEGER
                )
            """);
            exec("""
                CREATE TABLE IF NOT EXISTS lp_group_permissions (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    group_name TEXT NOT NULL,
                    permission TEXT NOT NULL,
                    value INTEGER NOT NULL DEFAULT 1,
                    server TEXT,
                    world TEXT,
                    expiry INTEGER
                )
            """);
            exec("""
                CREATE TABLE IF NOT EXISTS lp_group_inherit (
                    parent TEXT NOT NULL,
                    child TEXT NOT NULL,
                    PRIMARY KEY (parent, child)
                )
            """);
            exec("CREATE INDEX IF NOT EXISTS idx_user_perm_uuid ON lp_user_permissions(uuid)");
            exec("CREATE INDEX IF NOT EXISTS idx_group_perm_group ON lp_group_permissions(group_name)");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void ensureDefaultGroup() {
        try (PreparedStatement ps = db.getConnection().prepareStatement("SELECT name FROM lp_groups WHERE name=?")) {
            ps.setString(1, "default");
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    try (PreparedStatement ins = db.getConnection().prepareStatement(
                            "INSERT INTO lp_groups(name, weight, prefix, suffix) VALUES(?, ?, ?, ?)")
                    ) {
                        ins.setString(1, "default");
                        ins.setInt(2, 0);
                        ins.setString(3, null);
                        ins.setString(4, null);
                        ins.executeUpdate();
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void ensureUser(UUID uuid, String username) {
        try (PreparedStatement ps = db.getConnection().prepareStatement("SELECT uuid FROM lp_users WHERE uuid=?")) {
            ps.setString(1, uuid.toString());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    try (PreparedStatement ins = db.getConnection().prepareStatement(
                            "INSERT INTO lp_users(uuid, username, primary_group) VALUES(?, ?, ?)")
                    ) {
                        ins.setString(1, uuid.toString());
                        ins.setString(2, username);
                        ins.setString(3, "default");
                        ins.executeUpdate();
                    }
                } else {
                    try (PreparedStatement upd = db.getConnection().prepareStatement(
                            "UPDATE lp_users SET username=? WHERE uuid=?")) {
                        upd.setString(1, username);
                        upd.setString(2, uuid.toString());
                        upd.executeUpdate();
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public Optional<String> getPrimaryGroup(UUID uuid) {
        try (PreparedStatement ps = db.getConnection().prepareStatement("SELECT primary_group FROM lp_users WHERE uuid=?")) {
            ps.setString(1, uuid.toString());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.ofNullable(rs.getString(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    public boolean setPrimaryGroup(UUID uuid, String group) {
        try (PreparedStatement ps = db.getConnection().prepareStatement("UPDATE lp_users SET primary_group=? WHERE uuid=?")) {
            ps.setString(1, group);
            ps.setString(2, uuid.toString());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean createGroup(String name) {
        try (PreparedStatement ps = db.getConnection().prepareStatement("INSERT OR IGNORE INTO lp_groups(name) VALUES(?)")) {
            ps.setString(1, name);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteGroup(String name) {
        try {
            try (PreparedStatement ps = db.getConnection().prepareStatement("DELETE FROM lp_groups WHERE name=?")) {
                ps.setString(1, name);
                int updated = ps.executeUpdate();
                try (PreparedStatement gp = db.getConnection().prepareStatement("DELETE FROM lp_group_permissions WHERE group_name=?")) {
                    gp.setString(1, name);
                    gp.executeUpdate();
                }
                try (PreparedStatement inh1 = db.getConnection().prepareStatement("DELETE FROM lp_group_inherit WHERE parent=? OR child=?")) {
                    inh1.setString(1, name);
                    inh1.setString(2, name);
                    inh1.executeUpdate();
                }
                return updated > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean addUserPermission(UUID uuid, String permission, boolean value, String server, String world, Long expiryEpochSeconds) {
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "INSERT INTO lp_user_permissions(uuid, permission, value, server, world, expiry) VALUES(?, ?, ?, ?, ?, ?)")) {
            ps.setString(1, uuid.toString());
            ps.setString(2, permission.toLowerCase(Locale.ROOT));
            ps.setInt(3, value ? 1 : 0);
            ps.setString(4, server);
            ps.setString(5, world);
            if (expiryEpochSeconds == null) ps.setNull(6, Types.INTEGER); else ps.setLong(6, expiryEpochSeconds);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean removeUserPermission(UUID uuid, String permission, String server, String world) {
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "DELETE FROM lp_user_permissions WHERE uuid=? AND permission=? AND IFNULL(server,'')=IFNULL(?,IFNULL(server,'')) AND IFNULL(world,'')=IFNULL(?,IFNULL(world,''))")) {
            ps.setString(1, uuid.toString());
            ps.setString(2, permission.toLowerCase(Locale.ROOT));
            ps.setString(3, server);
            ps.setString(4, world);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean addGroupPermission(String group, String permission, boolean value, String server, String world, Long expiryEpochSeconds) {
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "INSERT INTO lp_group_permissions(group_name, permission, value, server, world, expiry) VALUES(?, ?, ?, ?, ?, ?)")) {
            ps.setString(1, group);
            ps.setString(2, permission.toLowerCase(Locale.ROOT));
            ps.setInt(3, value ? 1 : 0);
            ps.setString(4, server);
            ps.setString(5, world);
            if (expiryEpochSeconds == null) ps.setNull(6, Types.INTEGER); else ps.setLong(6, expiryEpochSeconds);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean removeGroupPermission(String group, String permission, String server, String world) {
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "DELETE FROM lp_group_permissions WHERE group_name=? AND permission=? AND IFNULL(server,'')=IFNULL(?,IFNULL(server,'')) AND IFNULL(world,'')=IFNULL(?,IFNULL(world,''))")) {
            ps.setString(1, group);
            ps.setString(2, permission.toLowerCase(Locale.ROOT));
            ps.setString(3, server);
            ps.setString(4, world);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public void setGroupParent(String child, String parent, boolean add) {
        try {
            if (add) {
                try (PreparedStatement ps = db.getConnection().prepareStatement(
                        "INSERT OR IGNORE INTO lp_group_inherit(parent, child) VALUES(?, ?)")) {
                    ps.setString(1, parent);
                    ps.setString(2, child);
                    ps.executeUpdate();
                }
            } else {
                try (PreparedStatement ps = db.getConnection().prepareStatement(
                        "DELETE FROM lp_group_inherit WHERE parent=? AND child=?")) {
                    ps.setString(1, parent);
                    ps.setString(2, child);
                    ps.executeUpdate();
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public Map<String, Boolean> getUserPermissions(UUID uuid, String server, String world, long nowEpoch) {
        Map<String, Boolean> map = new LinkedHashMap<>();
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT permission, value, expiry FROM lp_user_permissions WHERE uuid=? AND (server IS NULL OR server=?) AND (world IS NULL OR world=?)")) {
            ps.setString(1, uuid.toString());
            ps.setString(2, server);
            ps.setString(3, world);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Long expiry = (Long) rs.getObject("expiry");
                    if (expiry != null && expiry > 0 && expiry < nowEpoch) continue;
                    map.put(rs.getString("permission"), rs.getInt("value") == 1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return map;
    }

    public Set<String> getAllParentsRecursive(String group) {
        Set<String> res = new LinkedHashSet<>();
        Deque<String> dq = new ArrayDeque<>();
        dq.add(group);
        try (PreparedStatement ps = db.getConnection().prepareStatement("SELECT parent FROM lp_group_inherit WHERE child=?")) {
            while (!dq.isEmpty()) {
                String g = dq.poll();
                ps.setString(1, g);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String p = rs.getString(1);
                        if (res.add(p)) dq.add(p);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return res;
    }

    public Map<String, Boolean> getGroupPermissions(String group, String server, String world, long nowEpoch) {
        Map<String, Boolean> map = new LinkedHashMap<>();
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT permission, value, expiry FROM lp_group_permissions WHERE group_name=? AND (server IS NULL OR server=?) AND (world IS NULL OR world=?)")) {
            ps.setString(1, group);
            ps.setString(2, server);
            ps.setString(3, world);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Long expiry = (Long) rs.getObject("expiry");
                    if (expiry != null && expiry > 0 && expiry < nowEpoch) continue;
                    map.put(rs.getString("permission"), rs.getInt("value") == 1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return map;
    }

    public Optional<GroupMeta> getGroupMeta(String group) {
        try (PreparedStatement ps = db.getConnection().prepareStatement("SELECT prefix, suffix, weight FROM lp_groups WHERE name=?")) {
            ps.setString(1, group);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new GroupMeta(group, rs.getString("prefix"), rs.getString("suffix"), rs.getInt("weight")));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    public boolean setGroupMeta(String group, String key, String value) {
        String col = switch (key.toLowerCase(Locale.ROOT)) {
            case "prefix" -> "prefix";
            case "suffix" -> "suffix";
            case "weight" -> "weight";
            default -> null;
        };
        if (col == null) return false;
        String sql = "UPDATE lp_groups SET "+col+"=? WHERE name=?";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            if (col.equals("weight")) {
                ps.setInt(1, Integer.parseInt(value));
            } else {
                ps.setString(1, value);
            }
            ps.setString(2, group);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public record GroupMeta(String name, String prefix, String suffix, int weight) {}

    // Listing helpers
    public List<String> listGroups() {
        List<String> res = new ArrayList<>();
        try (PreparedStatement ps = db.getConnection().prepareStatement("SELECT name FROM lp_groups ORDER BY weight ASC, name ASC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) res.add(rs.getString(1));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return res;
    }

    public List<String> listGroupParents(String child) {
        List<String> res = new ArrayList<>();
        try (PreparedStatement ps = db.getConnection().prepareStatement("SELECT parent FROM lp_group_inherit WHERE child=? ORDER BY parent ASC")) {
            ps.setString(1, child);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) res.add(rs.getString(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return res;
    }

    public List<String> listGroupPermissions(String group) {
        List<String> res = new ArrayList<>();
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT permission, value, server, world, expiry FROM lp_group_permissions WHERE group_name=? ORDER BY permission ASC")) {
            ps.setString(1, group);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String perm = rs.getString("permission");
                    boolean val = rs.getInt("value") == 1;
                    String server = rs.getString("server");
                    String world = rs.getString("world");
                    Long expiry = (Long) rs.getObject("expiry");
                    StringBuilder sb = new StringBuilder()
                            .append(perm)
                            .append("=")
                            .append(val);
                    if (server != null) sb.append(" @").append(server);
                    if (world != null) sb.append(":").append(world);
                    if (expiry != null) sb.append(" until ").append(expiry);
                    res.add(sb.toString());
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return res;
    }

    public List<String> listUserPermissions(UUID uuid) {
        List<String> res = new ArrayList<>();
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT permission, value, server, world, expiry FROM lp_user_permissions WHERE uuid=? ORDER BY permission ASC")) {
            ps.setString(1, uuid.toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String perm = rs.getString("permission");
                    boolean val = rs.getInt("value") == 1;
                    String server = rs.getString("server");
                    String world = rs.getString("world");
                    Long expiry = (Long) rs.getObject("expiry");
                    StringBuilder sb = new StringBuilder()
                            .append(perm)
                            .append("=")
                            .append(val);
                    if (server != null) sb.append(" @").append(server);
                    if (world != null) sb.append(":").append(world);
                    if (expiry != null) sb.append(" until ").append(expiry);
                    res.add(sb.toString());
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return res;
    }
}
