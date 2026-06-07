package vanhauluonsuy.neyuCrystal;

import org.bukkit.entity.EnderCrystal;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;

/**
 * Lắng nghe sự kiện sát thương End Crystal và nhân hệ số damage.
 *
 * ✅ Tương thích Folia:
 *    - Chỉ dùng EventHandler — sự kiện được dispatch trên entity region thread.
 *    - Không dùng BukkitScheduler hay bất kỳ API không thread-safe nào.
 *    - setDamage() là thao tác đồng bộ trong event callback — an toàn hoàn toàn.
 *
 * ✅ Tương thích Paper / Spigot:
 *    - Sử dụng Paper API chuẩn, không dùng NMS.
 */
public class CrystalDamageListener implements Listener {

    private final NeyuCrystal plugin;

    public CrystalDamageListener(NeyuCrystal plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onCrystalDamage(EntityDamageByEntityEvent event) {
        // Chỉ xử lý khi nguồn gây sát thương là End Crystal
        Entity damager = event.getDamager();
        if (!(damager instanceof EnderCrystal)) return;

        // Chỉ áp dụng cho người chơi bị thương
        if (!(event.getEntity() instanceof Player player)) return;

        // Chỉ áp dụng khi nguyên nhân là vụ nổ
        if (event.getCause() != EntityDamageEvent.DamageCause.ENTITY_EXPLOSION) return;

        double originalDamage = event.getDamage();
        double multiplier = plugin.getCrystalDamageMultiplier();
        double newDamage = originalDamage * multiplier;

        event.setDamage(newDamage);

        // Debug log (bật trong config.yml -> debug: true)
        if (plugin.isDebugMode()) {
            plugin.getLogger().info(String.format(
                "[Debug] Crystal → %s | Gốc: %.2f | x%.2f | Mới: %.2f",
                player.getName(), originalDamage, multiplier, newDamage
            ));
        }
    }
}
