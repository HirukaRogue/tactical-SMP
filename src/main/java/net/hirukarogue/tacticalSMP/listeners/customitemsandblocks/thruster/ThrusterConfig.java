package net.hirukarogue.tacticalSMP.listeners.customitemsandblocks.thruster;

import net.hirukarogue.tacticalSMP.datacontainer.ThrusterFactory;
import net.hirukarogue.tacticalSMP.miscelaneous.Propulsor26D;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.util.Vector;

import javax.swing.*;

public class ThrusterConfig implements Listener {
    private final ThrusterFactory factory;

    public ThrusterConfig(ThrusterFactory factory) {
        this.factory = factory;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }

        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_BLOCK && action != Action.LEFT_CLICK_BLOCK) {
            return;
        }

        Block clicked = event.getClickedBlock();
        if (clicked == null || !factory.isPlacedThruster(clicked.getLocation())) {
            return;
        }

        Player player = event.getPlayer();
        event.setCancelled(true);

        int delta = player.isSneaking() ? -1 : 1;
        int newIndex = factory.cycleDirection(clicked.getLocation(), delta);
        Vector dir = Propulsor26D.getAll().get(newIndex);

        spawnDirectionParticles(clicked.getLocation(), dir);
        player.playSound(clicked.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, player.isSneaking() ? 0.85f : 1.15f);
        player.sendActionBar(String.format("§bDireção 26D [%d/26]: §f(%.0f, %.0f, %.0f)",
                newIndex + 1,
                Math.signum(dir.getX()),
                Math.signum(dir.getY()),
                Math.signum(dir.getZ())));
    }

    public static void spawnDirectionParticles(Location blockLoc, Vector direction) {
        if (blockLoc == null || blockLoc.getWorld() == null || direction == null) return;

        Location origin = blockLoc.toBlockLocation().add(0.5, 0.5, 0.5);
        Vector unit = direction.clone().normalize();

        // Desenha 5 pontos indicando o sentido do impulso a partir do centro do bloco
        for (int i = 1; i <= 5; i++) {
            double dist = i * 0.25;
            Location point = origin.clone().add(unit.clone().multiply(dist));
            blockLoc.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, point, 1, 0, 0, 0, 0);
        }
    }
}
