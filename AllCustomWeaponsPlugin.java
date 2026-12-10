package com.example.customweapons;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public final class AllCustomWeaponsPlugin extends JavaPlugin implements Listener {
    private NamespacedKey weaponKey;
    private final Map<UUID, Long> cooldowns = new HashMap<>();

    private enum Weapon {
        FIRE(1, "§c§lFIRE SWORD", Particle.FLAME, Particle.LAVA, Sound.ITEM_FIRECHARGE_USE),
        ICE(2, "§b§lICE SWORD", Particle.SNOWFLAKE, Particle.END_ROD, Sound.BLOCK_GLASS_BREAK),
        THUNDER(3, "§e§lTHUNDER SWORD", Particle.ELECTRIC_SPARK, Particle.END_ROD, Sound.BLOCK_BEACON_POWER_SELECT),
        POISON(4, "§2§lPOISON SWORD", Particle.SPORE_BLOSSOM_AIR, Particle.WITCH, Sound.BLOCK_BREWING_STAND_BREW),
        SHADOW(5, "§5§lSHADOW SWORD", Particle.PORTAL, Particle.DRAGON_BREATH, Sound.ENTITY_ENDERMAN_TELEPORT),
        GOD(6, "§6§l✦ GOD SWORD ✦", Particle.END_ROD, Particle.WAX_ON, Sound.UI_TOAST_CHALLENGE_COMPLETE);

        final int modelData;
        final String displayName;
        final Particle primary;
        final Particle secondary;
        final Sound sound;

        Weapon(int modelData, String displayName, Particle primary, Particle secondary, Sound sound) {
            this.modelData = modelData;
            this.displayName = displayName;
            this.primary = primary;
            this.secondary = secondary;
            this.sound = sound;
        }

        static Weapon from(String name) {
            try {
                return valueOf(name.toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException ex) {
                return null;
            }
        }
    }

    @Override
    public void onEnable() {
        weaponKey = new NamespacedKey(this, "custom_weapon");
        Bukkit.getPluginManager().registerEvents(this, this);
        startAuraTask();
        getLogger().info("AllCustomWeapons enabled.");
    }

    private ItemStack createWeapon(Weapon weapon) {
        ItemStack item = new ItemStack(Material.NETHERITE_SWORD);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(weapon.displayName);
        meta.setLore(List.of(
                "§7A custom cosmetic weapon.",
                "§eHold it to show its themed aura.",
                "§bRight-click for a particle burst.",
                "§8Cosmetic effects only; no extra damage."
        ));
        meta.setCustomModelData(weapon.modelData);
        meta.getPersistentDataContainer().set(weaponKey, PersistentDataType.STRING, weapon.name());
        meta.setUnbreakable(true);
        item.setItemMeta(meta);
        return item;
    }

    private Weapon getWeapon(ItemStack item) {
        if (item == null || item.getType() != Material.NETHERITE_SWORD || !item.hasItemMeta()) return null;
        String id = item.getItemMeta().getPersistentDataContainer().get(weaponKey, PersistentDataType.STRING);
        return id == null ? null : Weapon.from(id);
    }

    private void give(Player player, Weapon weapon) {
        Map<Integer, ItemStack> leftovers = player.getInventory().addItem(createWeapon(weapon));
        leftovers.values().forEach(item -> player.getWorld().dropItemNaturally(player.getLocation(), item));
    }

    @EventHandler
    public void onFirstJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (!player.hasPlayedBefore()) {
            for (Weapon weapon : Weapon.values()) give(player, weapon);
            player.sendMessage("§6§lCUSTOM WEAPONS §8» §eYou received all six cosmetic swords!");
        }
    }

    @EventHandler
    public void onWeaponUse(PlayerInteractEvent event) {
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) return;

        Weapon weapon = getWeapon(event.getItem());
        if (weapon == null) return;

        Player player = event.getPlayer();
        long now = System.currentTimeMillis();
        long readyAt = cooldowns.getOrDefault(player.getUniqueId(), 0L);
        if (now < readyAt) {
            player.sendActionBar(Component.text("§7Particle burst cooling down..."));
            return;
        }

        cooldowns.put(player.getUniqueId(), now + 2500L);
        Location center = player.getLocation().add(0, 1.0, 0);
        player.getWorld().playSound(center, weapon.sound, 0.8f, 1.35f);
        player.getWorld().spawnParticle(Particle.FLASH, center, 1);

        switch (weapon) {
            case FIRE -> {
                player.getWorld().spawnParticle(Particle.FLAME, center, 100, 1.0, 0.8, 1.0, 0.04);
                player.getWorld().spawnParticle(Particle.LAVA, center, 12, 0.8, 0.6, 0.8, 0);
            }
            case ICE -> {
                player.getWorld().spawnParticle(Particle.SNOWFLAKE, center, 100, 1.2, 0.9, 1.2, 0.02);
                player.getWorld().spawnParticle(Particle.END_ROD, center, 35, 0.8, 0.7, 0.8, 0.03);
            }
            case THUNDER -> {
                player.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, center, 120, 1.4, 1.0, 1.4, 0.12);
                player.getWorld().spawnParticle(Particle.END_ROD, center, 35, 0.7, 0.7, 0.7, 0.05);
            }
            case POISON -> {
                player.getWorld().spawnParticle(Particle.WITCH, center, 100, 1.0, 0.8, 1.0, 0.04);
                player.getWorld().spawnParticle(Particle.SPORE_BLOSSOM_AIR, center, 45, 0.9, 0.7, 0.9, 0.02);
            }
            case SHADOW -> {
                player.getWorld().spawnParticle(Particle.PORTAL, center, 140, 1.0, 0.9, 1.0, 0.8);
                player.getWorld().spawnParticle(Particle.DRAGON_BREATH, center, 55, 0.8, 0.6, 0.8, 0.02);
            }
            case GOD -> {
                player.getWorld().spawnParticle(Particle.END_ROD, center, 180, 1.4, 1.0, 1.4, 0.08);
                player.getWorld().spawnParticle(Particle.WAX_ON, center, 130, 1.2, 0.9, 1.2, 0.03);
                player.getWorld().spawnParticle(Particle.SOUL_FIRE_FLAME, center, 80, 1.0, 0.8, 1.0, 0.04);
            }
        }
        player.sendMessage("§6✦ §e" + weapon.name() + " particle burst! §6✦");
    }

    private void startAuraTask() {
        new BukkitRunnable() {
            double angle = 0;

            @Override
            public void run() {
                angle += Math.PI / 10.0;
                for (Player player : Bukkit.getOnlinePlayers()) {
                    Weapon weapon = getWeapon(player.getInventory().getItemInMainHand());
                    if (weapon == null) continue;

                    Location base = player.getLocation().add(0, 0.15, 0);
                    for (int i = 0; i < 3; i++) {
                        double a = angle + (Math.PI * 2 * i / 3.0);
                        Location point = base.clone().add(Math.cos(a) * 0.72, 0.25 + i * 0.16,
                                Math.sin(a) * 0.72);
                        player.getWorld().spawnParticle(weapon.primary, point, 1, 0, 0, 0, 0);
                        player.getWorld().spawnParticle(weapon.secondary,
                                point.clone().add(0, 0.18, 0), 1, 0, 0, 0, 0);
                    }
                }
            }
        }.runTaskTimer(this, 1L, 2L);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("weapons")) return false;
        if (!sender.hasPermission("customweapons.admin")) {
            sender.sendMessage("§cYou don't have permission.");
            return true;
        }
        if (args.length != 3 || !args[0].equalsIgnoreCase("give")) {
            sender.sendMessage("§eUsage: /weapons give <player> <fire|ice|thunder|poison|shadow|god|all>");
            return true;
        }

        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            sender.sendMessage("§cPlayer is not online.");
            return true;
        }

        if (args[2].equalsIgnoreCase("all")) {
            for (Weapon weapon : Weapon.values()) give(target, weapon);
            sender.sendMessage("§aGave all six custom weapons to " + target.getName() + ".");
            target.sendMessage("§6§lCUSTOM WEAPONS §8» §eYou received all six swords!");
            return true;
        }

        Weapon weapon = Weapon.from(args[2]);
        if (weapon == null) {
            sender.sendMessage("§cUnknown weapon. Choose fire, ice, thunder, poison, shadow, god, or all.");
            return true;
        }

        give(target, weapon);
        sender.sendMessage("§aGave " + weapon.name() + " SWORD to " + target.getName() + ".");
        target.sendMessage("§6§lCUSTOM WEAPONS §8» §eYou received " + weapon.name() + " SWORD!");
        return true;
    }
}
