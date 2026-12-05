package net.hirukarogue.tacticalSMP.datacontainer;

import net.hirukarogue.tacticalSMP.miscelaneous.Propulsor26D;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;

import java.util.*;

public class ThrusterFactory {
    private final NamespacedKey thrusterKey;
    private final Set<Location> poweredThrusters = new HashSet<>();
    private final Set<Location> placedThrusters = new HashSet<>();
    private final Map<Location, Integer> directionIndices = new HashMap<>();

    public ThrusterFactory(Plugin plugin) {
        this.thrusterKey = new NamespacedKey(plugin, "is_thruster");
    }

    public NamespacedKey getThrusterKey() {
        return thrusterKey;
    }

    public ItemStack createThrusterItem(int amount) {
        ItemStack item = new ItemStack(Material.NOTE_BLOCK, amount);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName("§bPropulsor 26D");
            meta.setLore(List.of(
                    "§7Activatable by redstone signal.",
                    "§7Click: next direction | Shift+Click: previous direction"
            ));
            meta.getPersistentDataContainer().set(thrusterKey, PersistentDataType.BYTE, (byte) 1);
            item.setItemMeta(meta);
        }
        return item;
    }

    public boolean isThrusterItem(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        Byte tag = item.getItemMeta().getPersistentDataContainer()
                .get(thrusterKey, PersistentDataType.BYTE);
        return tag != null && tag == (byte) 1;
    }

    public void registerPlacedThruster(Location loc) {
        if (loc == null) return;
        Location blockLoc = loc.toBlockLocation();
        placedThrusters.add(blockLoc);
        directionIndices.putIfAbsent(blockLoc, 0);
    }

    public void unregisterPlacedThruster(Location loc) {
        if (loc == null) return;
        Location blockLoc = loc.toBlockLocation();
        placedThrusters.remove(blockLoc);
        poweredThrusters.remove(blockLoc);
        directionIndices.remove(blockLoc);
    }

    public boolean isPlacedThruster(Location loc) {
        if (loc == null) return false;
        return placedThrusters.contains(loc.toBlockLocation());
    }

    public int getDirectionIndex(Location loc) {
        if (loc == null) return 0;
        return directionIndices.getOrDefault(loc.toBlockLocation(), 0);
    }

    public @NotNull Vector getDirectionVector(Location loc) {
        List<org.bukkit.util.Vector> all = Propulsor26D.getAll();
        int idx = Math.floorMod(getDirectionIndex(loc), all.size());
        return all.get(idx).clone();
    }

    public int cycleDirection(Location loc, int delta) {
        if (loc == null) return 0;
        Location blockLoc = loc.toBlockLocation();
        placedThrusters.add(blockLoc);

        int size = Propulsor26D.getAll().size();
        int current = directionIndices.getOrDefault(blockLoc, 0);
        int next = Math.floorMod(current + delta, size);
        directionIndices.put(blockLoc, next);
        return next;
    }

    public void setPowered(Location loc, boolean powered) {
        if (loc == null) return;
        Location blockLoc = loc.toBlockLocation();
        if (powered) {
            poweredThrusters.add(blockLoc);
        } else {
            poweredThrusters.remove(blockLoc);
        }
    }

    public Set<Location> getPoweredThrusters() {
        return Collections.unmodifiableSet(poweredThrusters);
    }
}
