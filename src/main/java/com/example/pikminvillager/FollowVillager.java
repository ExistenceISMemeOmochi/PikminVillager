package com.example.PikminVillager;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.List;

public final class FollowVillager extends JavaPlugin {

    private final List<Villager> villagers = new ArrayList<>();

    @Override
    public void onEnable() {
        getLogger().info("PikminVillager enabled!");

        // サーバーにログインしている全プレイヤーに1体ずつ村人スポーン
        Bukkit.getScheduler().runTaskLater(this, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                spawnFollower(player);
            }
        }, 20L); // 1秒後に実行
    }

    private void spawnFollower(Player player) {
        Location spawnLoc = player.getLocation().add(1, 0, 1);
        Villager villager = player.getWorld().spawn(spawnLoc, Villager.class);
        villagers.add(villager);

        // 10ティックごとにプレイヤーに追従させる
        new BukkitRunnable() {
            @Override
            public void run() {
                if (!player.isOnline() || villager.isDead()) {
                    cancel();
                    return;
                }
                Location target = player.getLocation().clone().add(Math.random() - 0.5, 0, Math.random() - 0.5);
                villager.teleport(target);
            }
        }.runTaskTimer(this, 0L, 10L);
    }

    @Override
    public void onDisable() {
        getLogger().info("PikminVillager disabled!");
        // サーバー終了時にスポーンした村人を消す
        for (Villager v : villagers) {
            if (!v.isDead()) v.remove();
        }
    }
}
