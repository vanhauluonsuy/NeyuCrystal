package vanhauluonsuy.neyuCrystal;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

/**
 * NeyuCrystal — Plugin tăng sát thương End Crystal.
 *
 * Mặc định: nhân 1.2x (tức +20% so với mặc định của game).
 * Có thể chỉnh qua config.yml -> crystal-damage-multiplier.
 *
 * Lệnh:
 *   /neyucrystal reload  — Tải lại config không cần restart server.
 */
public final class NeyuCrystal extends JavaPlugin {

    private double crystalDamageMultiplier;
    private boolean debugMode;

    @Override
    public void onEnable() {
        // Tạo config.yml mặc định nếu chưa tồn tại
        saveDefaultConfig();
        loadConfigValues();

        // Đăng ký listener sát thương
        getServer().getPluginManager().registerEvents(new CrystalDamageListener(this), this);

        getLogger().info("NeyuCrystal đã bật! Hệ số nhân sát thương: x" + crystalDamageMultiplier);
    }

    @Override
    public void onDisable() {
        getLogger().info("NeyuCrystal đã tắt.");
    }

    // -------------------------------------------------------------------------
    // Config
    // -------------------------------------------------------------------------

    /**
     * Đọc các giá trị từ config.yml vào bộ nhớ.
     * Gọi lại khi reload để áp dụng thay đổi ngay lập tức.
     */
    private void loadConfigValues() {
        reloadConfig();
        crystalDamageMultiplier = getConfig().getDouble("crystal-damage-multiplier", 1.2);
        debugMode = getConfig().getBoolean("debug", false);

        // Chống giá trị vô nghĩa
        if (crystalDamageMultiplier <= 0) {
            getLogger().warning("crystal-damage-multiplier phải > 0. Đặt lại về 1.2.");
            crystalDamageMultiplier = 1.2;
        }
    }

    // -------------------------------------------------------------------------
    // Lệnh /neyucrystal
    // -------------------------------------------------------------------------

    @Override
    public boolean onCommand(@NotNull CommandSender sender,
                             @NotNull Command command,
                             @NotNull String label,
                             @NotNull String[] args) {

        if (!command.getName().equalsIgnoreCase("neyucrystal")) return false;

        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "reload" -> {
                if (!sender.hasPermission("neyucrystal.reload")) {
                    sender.sendMessage("§cBạn không có quyền dùng lệnh này.");
                    return true;
                }
                loadConfigValues();
                sender.sendMessage("§a[NeyuCrystal] §fĐã tải lại config! Hệ số nhân: §ex" + crystalDamageMultiplier);
            }
            case "info" -> {
                sender.sendMessage("§a[NeyuCrystal] §fHệ số nhân sát thương End Crystal: §ex" + crystalDamageMultiplier);
                sender.sendMessage("§a[NeyuCrystal] §fDebug mode: §e" + debugMode);
            }
            default -> sendHelp(sender);
        }
        return true;
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage("§6=== NeyuCrystal Help ===");
        sender.sendMessage("§e/neyucrystal reload §7- Tải lại config");
        sender.sendMessage("§e/neyucrystal info §7- Xem hệ số nhân hiện tại");
    }

    // -------------------------------------------------------------------------
    // Getters cho listener
    // -------------------------------------------------------------------------

    public double getCrystalDamageMultiplier() {
        return crystalDamageMultiplier;
    }

    public boolean isDebugMode() {
        return debugMode;
    }
}
