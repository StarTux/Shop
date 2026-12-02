package com.winthier.shop.listener;

import com.cavetale.core.event.block.PlayerBlockAbilityQuery;
import com.cavetale.core.event.block.PlayerBreakBlockEvent;
import com.cavetale.core.event.entity.PlayerEntityAbilityQuery;
import com.destroystokyo.paper.event.entity.EntityKnockbackByEntityEvent;
import com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent;
import com.winthier.shop.Plot;
import com.winthier.shop.ShopPlugin;
import io.papermc.paper.event.entity.EntityBreakByEntityEvent;
import io.papermc.paper.event.entity.EntityPushedByEntityAttackEvent;
import lombok.RequiredArgsConstructor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.type.RespawnAnchor;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.FallingBlock;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDamageEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockFromToEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.EntityBlockFormEvent;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.hanging.HangingBreakByEntityEvent;
import org.bukkit.event.hanging.HangingPlaceEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.BlockInventoryHolder;
import org.bukkit.inventory.InventoryHolder;

@RequiredArgsConstructor
public final class MarketListener implements Listener {
    private final ShopPlugin plugin;

    public void onMarketEvent(Player player, Block block, Cancellable event) {
        if (block == null) return;
        if (!block.getWorld().getName().equals(plugin.getMarket().getWorld())) return;
        if (player.hasPermission("shop.market.override")) return;
        Plot plot = plugin.getMarket().plotAt(block);
        if (plot != null && plot.isAllowed(player)) return;
        // plot == null
        if (!plugin.getMarket().isProtect()) return;
        if (event instanceof PlayerInteractEvent) {
            PlayerInteractEvent pie = (PlayerInteractEvent) event;
            if (pie.getAction() == Action.RIGHT_CLICK_BLOCK) {
                Material mat = block.getType();
                if (Tag.DOORS.isTagged(mat)) return;
                if (Tag.BUTTONS.isTagged(mat)) return;
                if (Tag.FENCE_GATES.isTagged(mat)) return;
                switch (mat) {
                case ENCHANTING_TABLE:
                case ENDER_CHEST:
                case CRAFTING_TABLE:
                    return;
                default:
                    pie.setUseInteractedBlock(Event.Result.DENY);
                }
            }
            return;
        }
        event.setCancelled(true);
        return;
    }

    public boolean isMarketWorld(World world) {
        return world.getName().equals(plugin.getMarket().getWorld());
    }

    public void onMarketEvent(Player player, Location location, Cancellable event) {
        onMarketEvent(player, location.getBlock(), event);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getAction() == Action.PHYSICAL) return;
        if (!event.hasBlock()) return;
        Block block = event.getClickedBlock();
        if (!block.getWorld().getName().equals(plugin.getMarket().getWorld())) return;
        if (!plugin.getMarket().isProtect()) return;
        if (block.getType() == Material.RESPAWN_ANCHOR
            && block.getWorld().getEnvironment() != World.Environment.NETHER
            && event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            RespawnAnchor data = (RespawnAnchor) block.getBlockData();
            if (data.getCharges() >= data.getMaximumCharges()) {
                event.setCancelled(true);
                return;
            }
        }
        onMarketEvent(event.getPlayer(), event.getClickedBlock(), event);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onBlockPlace(BlockPlaceEvent event) {
        onMarketEvent(event.getPlayer(), event.getBlock(), event);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onBlockBreak(BlockBreakEvent event) {
        onMarketEvent(event.getPlayer(), event.getBlock(), event);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onBlockDamage(BlockDamageEvent event) {
        onMarketEvent(event.getPlayer(), event.getBlock(), event);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onPlayerBucketEmpty(PlayerBucketEmptyEvent event) {
        onMarketEvent(event.getPlayer(), event.getBlock(), event);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onPlayerBucketFill(PlayerBucketFillEvent event) {
        onMarketEvent(event.getPlayer(), event.getBlock(), event);
    }

    // Frost Walker
    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onEntityBlockForm(EntityBlockFormEvent event) {
        Player player = event.getEntity() instanceof Player ? (Player) event.getEntity() : null;
        if (player == null) return;
        onMarketEvent(player, event.getBlock(), event);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onPlayerInteractEntity(PlayerInteractEntityEvent event) {
        onMarketEvent(event.getPlayer(), event.getRightClicked().getLocation(), event);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onPlayerInteractAtEntity(PlayerInteractAtEntityEvent event) {
        onMarketEvent(event.getPlayer(), event.getRightClicked().getLocation(), event);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onEntityDamage(EntityDamageEvent event) {
        if (!event.getEntity().getWorld().getName().equals(plugin.getMarket().getWorld())) return;
        if (!plugin.getMarket().isProtect()) return;
        switch (event.getCause()) {
        case BLOCK_EXPLOSION:
        case ENTITY_EXPLOSION:
        case LIGHTNING:
        case MELTING:
            event.setCancelled(true);
        default: return;
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        final Player player = getPlayerDamager(event.getDamager());
        if (player == null) return;
        onMarketEvent(player, event.getEntity().getLocation(), event);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.NORMAL)
    private void onEntityKnockbackByEntity(EntityKnockbackByEntityEvent event) {
        final Player player = getPlayerDamager(event.getHitBy());
        if (player == null) return;
        onMarketEvent(player, event.getEntity().getLocation(), event);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.NORMAL)
    private void onEntityPushedByEntityAttack(EntityPushedByEntityAttackEvent event) {
        final Player player = getPlayerDamager(event.getPushedBy());
        if (player == null) return;
        onMarketEvent(player, event.getEntity().getLocation(), event);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onEntityExplode(EntityExplodeEvent event) {
        if (!event.getEntity().getWorld().getName().equals(plugin.getMarket().getWorld())) return;
        if (!plugin.getMarket().isProtect()) return;
        event.setCancelled(true);
        event.blockList().clear();
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onBlockExplode(BlockExplodeEvent event) {
        if (!event.getBlock().getWorld().getName().equals(plugin.getMarket().getWorld())) return;
        if (!plugin.getMarket().isProtect()) return;
        event.setCancelled(true);
        event.blockList().clear();
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onBlockPistonExtend(BlockPistonExtendEvent event) {
        if (!event.getBlock().getWorld().getName().equals(plugin.getMarket().getWorld())) return;
        if (!plugin.getMarket().isProtect()) return;
        for (Block block: event.getBlocks()) {
            if (block != null && block.getType() != Material.AIR) {
                event.setCancelled(true);
                return;
            }
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onBlockPistonRetract(BlockPistonRetractEvent event) {
        if (!event.getBlock().getWorld().getName().equals(plugin.getMarket().getWorld())) return;
        if (!plugin.getMarket().isProtect()) return;
        event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onEntityBreakByEntity(final EntityBreakByEntityEvent event) {
        final Location location = event.getEntity().getLocation();
        if (event.getDamageSource().getCausingEntity() instanceof Player player) {
            onMarketEvent(player, location, event);
        } else if (plugin.getMarket().isProtect() && isMarketWorld(location.getWorld())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onHangingBreakByEntity(HangingBreakByEntityEvent event) {
        if (!event.getEntity().getWorld().getName().equals(plugin.getMarket().getWorld())) return;
        if (event.getRemover() instanceof Player) {
            onMarketEvent((Player) event.getRemover(), event.getEntity().getLocation(), event);
        } else {
            if (!plugin.getMarket().isProtect()) return;
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onHangingPlace(HangingPlaceEvent event) {
        onMarketEvent(event.getPlayer(), event.getEntity().getLocation(), event);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onBlockFromTo(BlockFromToEvent event) {
        if (!plugin.getMarket().isProtect()) return;
        Block block = event.getBlock();
        if (!block.getWorld().getName().equals(plugin.getMarket().getWorld())) return;
        Plot fromPlot = plugin.getMarket().plotAt(block);
        Plot toPlot = plugin.getMarket().plotAt(event.getToBlock());
        if (fromPlot != toPlot) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerBreakblock(PlayerBreakBlockEvent event) {
        onMarketEvent(event.getPlayer(), event.getBlock(), event);
    }

    @EventHandler(ignoreCancelled = true)
    public void onInventoryOpen(InventoryOpenEvent event) {
        if (!(event.getPlayer() instanceof Player)) return;
        Player player = (Player) event.getPlayer();
        InventoryHolder holder = event.getInventory().getHolder();
        if (holder instanceof BlockInventoryHolder bih) {
            onMarketEvent(player, bih.getBlock(), event);
        } else if (holder instanceof Entity entity) {
            if (player.equals(entity)) return;
            onMarketEvent(player, entity.getLocation().getBlock(), event);
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    void onCreatureSpawn(CreatureSpawnEvent event) {
        onCreatureSpawn(event, event.getSpawnReason(), event.getEntityType(), event.getLocation());
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    void onPreCreatureSpawn(PreCreatureSpawnEvent event) {
        onCreatureSpawn(event, event.getReason(), event.getType(), event.getSpawnLocation());
    }

    @EventHandler(ignoreCancelled = true)
    void onPlayerBlockAbility(PlayerBlockAbilityQuery query) {
        switch (query.getAction()) {
        case USE: // Buttons: Doors
        case READ: // Lectern
        case FLY:
            return;
        case OPEN: // Chests
        case INVENTORY:
        case BUILD:
        case PLACE_ENTITY:
        case SPAWN_MOB: // PocketMob
        default:
            onMarketEvent(query.getPlayer(), query.getBlock(), query);
        }
    }

    @EventHandler(ignoreCancelled = true)
    void onPlayerEntityAbility(PlayerEntityAbilityQuery query) {
        switch (query.getAction()) {
        case MOUNT:
        case DISMOUNT:
        case SIT:
        case SHEAR:
        case FEED:
        case BREED:
        case LEASH:
        case PICKUP:
        case INVENTORY:
        case DAMAGE:
        case POTION:
        case CATCH:
        case OPEN:
        case MOVE:
        case PLACE:
        case GIMMICK:
        default:
            onMarketEvent(query.getPlayer(), query.getEntity().getLocation().getBlock(), query);
        }
    }

    void onCreatureSpawn(Cancellable event, SpawnReason reason, EntityType entityType, Location location) {
        if (!plugin.getMarket().isProtect()) return;
        if (!isMarketWorld(location.getWorld())) return;
        switch (reason) {
        case CUSTOM:
        case DEFAULT:
            // We assume these are commands or plugins which is always
            // allowed.
        case SPAWNER_EGG:
            return;
        default:
            event.setCancelled(true);
            return;
        }
    }

    @EventHandler
    void onEntityChangeBlock(EntityChangeBlockEvent event) {
        if (event.getEntity() instanceof Player) {
            onMarketEvent((Player) event.getEntity(), event.getBlock(), event);
        } else if (event.getEntity() instanceof FallingBlock) {
            return;
        } else {
            if (!plugin.getMarket().isProtect()) return;
            if (!isMarketWorld(event.getBlock().getWorld())) return;
            event.setCancelled(true);
        }
    }

    private Player getPlayerDamager(Entity damager) {
        if (damager instanceof Player) {
            return (Player) damager;
        }
        if (damager instanceof Projectile) {
            Projectile proj = (Projectile) damager;
            if (!(proj.getShooter() instanceof Player)) return null;
            return (Player) proj.getShooter();
        }
        return null;
    }
}
