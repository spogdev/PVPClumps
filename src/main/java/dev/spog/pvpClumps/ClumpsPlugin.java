package dev.spog.pvpClumps;

import dev.spog.stats.PlayerRef;
import dev.spog.stats.PluginStats;
import dev.spog.stats.SpogStats;
import org.bstats.bukkit.Metrics;
import org.bstats.charts.SimplePie;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntitySpawnEvent;
import org.bukkit.plugin.java.JavaPlugin;

public final class ClumpsPlugin extends JavaPlugin implements Listener {

    private PluginStats stats;

    @Override
    public void onEnable() {
        if (!initSpogStats()) {
            getLogger().warning("PVPClumps is not permitted to run on this server's address.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        getServer().getPluginManager().registerEvents(this, this);
        initBstats();
    }

    @Override
    public void onDisable() {
        if (stats != null) {
            stats.stop();
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onXP(EntitySpawnEvent event) {
        if (!(event.getEntity() instanceof ExperienceOrb orb)) return;
        int total = orb.getExperience();
        for (Entity e : orb.getNearbyEntities(3, 3, 3)) {
            if (!(e instanceof ExperienceOrb other)) continue;
            if (other == orb) continue;
            total += other.getExperience();
            other.remove();
        }
        orb.setExperience(total);
    }

    /** Reports to the SpogStats dashboard; false if the dashboard has blocked this server's IP. */
    private boolean initSpogStats() {
        stats = SpogStats.plugin("pvpclumps")
                .attr("pluginVersion", getPluginMeta().getVersion())
                .attr("mcVersion", Bukkit.getMinecraftVersion())
                .attr("serverSoftware", Bukkit.getName())
                .attr("onlineMode", String.valueOf(Bukkit.getOnlineMode()))
                .port(Bukkit.getPort())
                .players(() -> Bukkit.getOnlinePlayers().stream()
                        .map(p -> new PlayerRef(p.getUniqueId(), p.getName()))
                        .toList())
                .mainThread(r -> Bukkit.getScheduler().runTask(this, r))
                .cacheFile(getDataFolder().toPath().resolve("spogstats.json"))
                .onBlocked(() -> {
                    getLogger().warning("This server's address was blocked; disabling PVPClumps.");
                    Bukkit.getPluginManager().disablePlugin(this);
                })
                .start();
        return stats.allowed();
    }

    public void initBstats() {
        int pluginId = 30378;
        Metrics metrics = new Metrics(this, pluginId);

        metrics.addCustomChart(
                new SimplePie("chart_id", () -> "My value")
        );
        getLogger().info("Starting bStats instance using id: " + pluginId);
    }
}
