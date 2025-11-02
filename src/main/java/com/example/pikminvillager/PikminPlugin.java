package com.example.pikminvillager;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.*;

public class PikminPlugin extends JavaPlugin {

    private final Map<Player, List<Villager>> playerPikminMap = new HashMap<>();

    @Override
    public void onEnable() {
        getLogger().info("ピクミン村人プラグイン起動！");

        // /pikmin コマンド：近くの村人をピクミン化して列に追加
        getCommand("pikmin").setExecutor((sender, command, label, args) -> {
            if (!(sender instanceof Player player)) return false;

            Villager nearby = player.getWorld()
                    .getNearbyEntitiesByType(Villager.class, player.getLocation(), 5, 5, 5)
                    .stream().findFirst().orElse(null);

            if (nearby == null) {
                player.sendMessage("§c近くに村人がいないよ！");
                return true;
            }

            playerPikminMap.computeIfAbsent(player, p -> new ArrayList<>()).add(nearby);
            player.sendMessage("§a村人がピクミンになった！");

            nearby.setAI(true);
            nearby.setCustomName("§aピクミン村人");
            nearby.setCustomNameVisible(true);
            return true;
        });

        // ピクミンの追従AI（2ティックごとに更新）
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Map.Entry<Player, List<Villager>> entry : playerPikminMap.entrySet()) {
                    Player player = entry.getKey();
                    List<Villager> pikmins = entry.getValue();

                    for (int i = 0; i < pikmins.size(); i++) {
                        Villager v = pikmins.get(i);
                        if (!v.isValid()) continue;

                        // プレイヤーの後ろに列を作る
                        double spacing = 1.5; // 村人同士の間隔
                        Vector backOffset = player.getLocation().getDirection().normalize().multiply(-spacing * (i + 1));
                        Location targetLoc = player.getLocation().add(backOffset);

                        // 目標を向かせる
                        lookAt(v, player.getLocation());

                        // 目標地点までの距離が一定以上なら歩かせる
                        double distance = v.getLocation().distance(targetLoc);
                        if (distance > 1.2) {
                            v.getPathfinder().moveTo(targetLoc);
                        } else {
                            v.getPathfinder().stopPathfinding();
                        }
                    }
                }
            }
        }.runTaskTimer(this, 0L, 2L);
    }

    private void lookAt(Villager villager, Location target) {
        Location loc = villager.getLocation();
        Vector dir = target.toVector().subtract(loc.toVector()).normalize();
        loc.setDirection(dir);
        villager.teleport(loc);
    }
}
