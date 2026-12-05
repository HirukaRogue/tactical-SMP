package net.hirukarogue.tacticalSMP.datacontainer;

import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.plugin.Plugin;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class LightningRodFactory {
    private final NamespacedKey isPowered;
    private final Set<Location> poweredRods = new HashSet<>();

    public LightningRodFactory(Plugin plugin) {
        this.isPowered = new NamespacedKey(plugin, "is_powered");
    }

    public NamespacedKey getIsPowered() {
        return isPowered;
    }

    public boolean isPowered(Location loc) {
        if (loc == null) return false;
        return poweredRods.contains(loc.toBlockLocation());
    }

    public void setPowered(Location loc, boolean powered) {
        if (loc == null) return;
        Location normalized = loc.toBlockLocation();
        if (powered) {
            poweredRods.add(normalized);
        } else {
            poweredRods.remove(normalized);
        }
    }

    public Set<Location> getPoweredRods() {
        return Collections.unmodifiableSet(poweredRods);
    }
}
