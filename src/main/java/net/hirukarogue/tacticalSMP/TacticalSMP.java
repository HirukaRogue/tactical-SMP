package net.hirukarogue.tacticalSMP;

import net.hirukarogue.tacticalSMP.datacontainer.LightningRodFactory;
import net.hirukarogue.tacticalSMP.datacontainer.ManequimFactory;
import net.hirukarogue.tacticalSMP.datacontainer.ThrusterFactory;
import net.hirukarogue.tacticalSMP.listeners.AttributeSwapping;
import net.hirukarogue.tacticalSMP.listeners.LightningRodElectrocute;
import net.hirukarogue.tacticalSMP.listeners.chargesandcooldown.blocks.BedAndAnchorCooldown;
import net.hirukarogue.tacticalSMP.listeners.chargesandcooldown.items.TotemCooldown;
import net.hirukarogue.tacticalSMP.listeners.customitemsandblocks.ManequimArmor;
import net.hirukarogue.tacticalSMP.listeners.SprintExhaustion;
import net.hirukarogue.tacticalSMP.listeners.customitemsandblocks.thruster.Thruster;
import net.hirukarogue.tacticalSMP.listeners.customitemsandblocks.thruster.ThrusterConfig;
import net.hirukarogue.tacticalSMP.listeners.recipes.ManequinRecipe;
import net.hirukarogue.tacticalSMP.listeners.recipes.ThrusterRecipe;
import net.hirukarogue.tacticalSMP.listeners.recipes.TippedArrowRevamp;
import net.hirukarogue.tacticalSMP.listeners.chargesandcooldown.blocks.CobWebCharges;
import net.hirukarogue.tacticalSMP.listeners.chargesandcooldown.blocks.SweetBerryCharges;
import net.hirukarogue.tacticalSMP.listeners.chargesandcooldown.blocks.TNTCharges;
import net.hirukarogue.tacticalSMP.listeners.chargesandcooldown.entity.EndCrystalCooldown;
import net.hirukarogue.tacticalSMP.listeners.chargesandcooldown.entity.MinecartCooldown;
import net.hirukarogue.tacticalSMP.listeners.chargesandcooldown.items.EnderpearlCooldown;
import net.hirukarogue.tacticalSMP.listeners.chargesandcooldown.items.GoldenAppleCooldown;
import net.hirukarogue.tacticalSMP.listeners.potionstuff.PotionChargesAndCooldown;
import net.hirukarogue.tacticalSMP.listeners.potionstuff.PotionQuickDrink;
import net.hirukarogue.tacticalSMP.listeners.potionstuff.PotionStack;
import net.hirukarogue.tacticalSMP.listeners.potionstuff.PotionThrow;
import net.hirukarogue.tacticalSMP.listeners.weaponinteraction.Backstab;
import net.hirukarogue.tacticalSMP.listeners.weaponinteraction.Headshot;
import net.hirukarogue.tacticalSMP.listeners.weaponinteraction.ShieldBlock;
import net.hirukarogue.tacticalSMP.listeners.weaponinteraction.SprintAttack;
import net.hirukarogue.tacticalSMP.miscelaneous.cooldownandcharge.ChargeStorage;
import net.hirukarogue.tacticalSMP.miscelaneous.cooldownandcharge.CooldownChargeManager;
import net.hirukarogue.tacticalSMP.miscelaneous.stamina.StaminaStorage;
import net.hirukarogue.tacticalSMP.miscelaneous.stamina.StaminaSystem;
import net.hirukarogue.tacticalSMP.runnables.ShieldDrain;
import net.hirukarogue.tacticalSMP.runnables.stamina.StaminaDisplay;
import net.hirukarogue.tacticalSMP.runnables.stamina.StaminaRegen;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Tag;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;
import java.util.UUID;

public final class TacticalSMP extends JavaPlugin implements Listener {
    private CooldownChargeManager cooldownChargeManager;
    private ChargeStorage chargeStorage;
    private StaminaSystem staminaSystem;
    private StaminaStorage staminaStorage;

    private LightningRodFactory lightningRodFactory;
    private ManequimFactory manequimFactory;
    private ThrusterFactory thrusterFactory;

    @Override
    public void onEnable() {
        // Plugin startup logic
        //
        // Generic Stuffs
        //
        System.out.println("Loading TacticalSMP Generic stuffs...");

        //Cooldown stuff
        this.cooldownChargeManager = new CooldownChargeManager();
        this.chargeStorage = new ChargeStorage(this);

        //Stamina stuff
        this.staminaSystem = new StaminaSystem(this);
        this.staminaStorage = new StaminaStorage(this, this.staminaSystem);

        Map<UUID, StaminaStorage.PlayerStaminaData> savedStamina = staminaStorage.loadAll();

        for (Player player : Bukkit.getOnlinePlayers()) {
            StaminaStorage.PlayerStaminaData data = savedStamina.get(player.getUniqueId());
            if (data != null) {
                staminaSystem.restorePlayer(player, data.stamina(), data.exhausted());
            } else {
                staminaSystem.initPlayer(player);
            }
        }

        //Remove tiped arrow old recipe
        NamespacedKey vanillaTippedArrow = NamespacedKey.minecraft("tipped_arrow");
        Bukkit.removeRecipe(vanillaTippedArrow);

        System.out.println("Generic stuff loaded!");

        //Factory
        this.lightningRodFactory = new LightningRodFactory(this);
        this.manequimFactory = new ManequimFactory(this);
        this.thrusterFactory = new ThrusterFactory(this);

        //
        // Listeners
        //
        System.out.println("Loading TacticalSMP Listeners...");
        getServer().getPluginManager().registerEvents(this, this);

        //Potion Stuff
        getServer().getPluginManager().registerEvents(new PotionStack(this), this);
        getServer().getPluginManager().registerEvents(new PotionThrow(this), this);
        getServer().getPluginManager().registerEvents(new PotionQuickDrink(), this);
        getServer().getPluginManager().registerEvents(new PotionChargesAndCooldown(this, cooldownChargeManager), this);

        //Recipes
        registerTippedArrowRecipe();
        getServer().getPluginManager().registerEvents(new TippedArrowRevamp(), this);
        registerThrusterRecipe(thrusterFactory);
        getServer().getPluginManager().registerEvents(new ThrusterRecipe(thrusterFactory), this);
        registerManequinRecipe(manequimFactory);
        getServer().getPluginManager().registerEvents(new ManequinRecipe(manequimFactory), this);

        //Thruster
        getServer().getPluginManager().registerEvents(new Thruster(this, thrusterFactory), this);
        getServer().getPluginManager().registerEvents(new ThrusterConfig(thrusterFactory), this);

        //Manequin
        getServer().getPluginManager().registerEvents(new ManequimArmor(manequimFactory), this);

        //Attribute Swapping
        getServer().getPluginManager().registerEvents(new AttributeSwapping(this), this);

        //Backstab and Headshot
        getServer().getPluginManager().registerEvents(new Backstab(this), this);
        getServer().getPluginManager().registerEvents(new Headshot(this), this);

        //Item Cooldown
        getServer().getPluginManager().registerEvents(new GoldenAppleCooldown(this, cooldownChargeManager), this);
        getServer().getPluginManager().registerEvents(new EnderpearlCooldown(this, cooldownChargeManager), this);
        getServer().getPluginManager().registerEvents(new TotemCooldown(this, cooldownChargeManager), this);

        //Block Cooldown
        getServer().getPluginManager().registerEvents(new CobWebCharges(this, cooldownChargeManager), this);
        getServer().getPluginManager().registerEvents(new SweetBerryCharges(this, cooldownChargeManager), this);
        getServer().getPluginManager().registerEvents(new TNTCharges(this, cooldownChargeManager), this);
        getServer().getPluginManager().registerEvents(new BedAndAnchorCooldown(this, cooldownChargeManager), this);

        //Entity Cooldown
        getServer().getPluginManager().registerEvents(new EndCrystalCooldown(this, cooldownChargeManager), this);
        getServer().getPluginManager().registerEvents(new MinecartCooldown(this, cooldownChargeManager), this);

        //Stamina Stuff
        getServer().getPluginManager().registerEvents(new SprintExhaustion(staminaSystem), this);
        getServer().getPluginManager().registerEvents(new ShieldBlock(this, staminaSystem), this);
        getServer().getPluginManager().registerEvents(new SprintAttack(this, staminaSystem), this);

        //Miscelaneous
        getServer().getPluginManager().registerEvents(new ManequimArmor(new ManequimFactory(this)), this);
        getServer().getPluginManager().registerEvents(new LightningRodElectrocute(this, lightningRodFactory), this);

        //
        // Runnables
        //

        //Stamina
        new StaminaRegen(this.staminaSystem).runTaskTimer(TacticalSMP.this, 0L, 20L);
        new StaminaDisplay(this.staminaSystem).runTaskTimer(TacticalSMP.this, 0L, 5L);

        //Combat
        new ShieldDrain(this.staminaSystem).runTaskTimer(TacticalSMP.this, 0L, 20L);

        System.out.println("Listeners loaded!");
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
        System.out.println("Saving stuffs...");
        if (chargeStorage != null && cooldownChargeManager != null) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                UUID uuid = player.getUniqueId();
                chargeStorage.savePlayer(uuid, cooldownChargeManager);
                cooldownChargeManager.removePlayer(uuid);
            }
        }
        if (staminaStorage != null && staminaSystem != null) {
            staminaStorage.saveAll(
                    staminaSystem.getStaminaSnapshot(),
                    staminaSystem.getExhaustedSnapshot()
            );
        }
        System.out.println("Cya");
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        //Charges
        chargeStorage.loadPlayer(player.getUniqueId(), cooldownChargeManager);
        applyVisualCooldowns(player);

        //Stamina
        StaminaStorage.PlayerStaminaData data = staminaStorage.loadPlayer(player.getUniqueId());
        staminaSystem.restorePlayer(player, data.stamina(), data.exhausted());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        UUID playerID = event.getPlayer().getUniqueId();
        chargeStorage.savePlayer(playerID, cooldownChargeManager);
        cooldownChargeManager.removePlayer(playerID);

        double stamina = staminaSystem.getStamina(event.getPlayer());
        boolean exhausted = staminaSystem.isExhausted(event.getPlayer());

        staminaStorage.savePlayer(event.getPlayer().getUniqueId(), stamina, exhausted);
        staminaSystem.removePlayer(event.getPlayer());
    }

    private void applyVisualCooldowns(Player player) {
        long nowMs = System.currentTimeMillis();
        Map<String, CooldownChargeManager.PlayerResourceState> playerStates =
                cooldownChargeManager.getAllForPlayer(player.getUniqueId(), nowMs);

        for (CooldownChargeManager.PlayerResourceState state : playerStates.values()) {
            if (state.visualMaterial == null) {
                continue;
            }

            long remainingMs = Math.max(
                    state.intervalReadyAt > nowMs ? state.intervalReadyAt - nowMs : 0L,
                    !state.pendingChargeReadyAt.isEmpty() && state.pendingChargeReadyAt.peekFirst() > nowMs
                            ? state.pendingChargeReadyAt.peekFirst() - nowMs
                            : 0L
            );

            if (remainingMs > 0L) {
                player.setCooldown(state.visualMaterial, CooldownChargeManager.msToTicks(remainingMs));
            }
        }
    }

    private void registerTippedArrowRecipe() {
        NamespacedKey key = new NamespacedKey(this, "tipped_arrow_revamp");
        Bukkit.removeRecipe(key);

        ItemStack defaultResult = new ItemStack(Material.TIPPED_ARROW, 8);
        ShapedRecipe recipe = new ShapedRecipe(key, defaultResult);

        recipe.shape("AAA", "APA", "AAA");
        recipe.setIngredient('A', Material.ARROW);
        recipe.setIngredient('P', new RecipeChoice.MaterialChoice(Material.POTION));

        Bukkit.addRecipe(recipe);
    }

    private void registerThrusterRecipe(ThrusterFactory factory) {
        NamespacedKey key = new NamespacedKey(this, "thruster");
        Bukkit.removeRecipe(key);

        ItemStack defaultResult = factory.createThrusterItem(1);
        ShapedRecipe recipe = new ShapedRecipe(key, defaultResult);

        recipe.shape("WW", "WR");
        recipe.setIngredient('W', new RecipeChoice.MaterialChoice(Tag.PLANKS));
        recipe.setIngredient('R', Material.REDSTONE);

        Bukkit.addRecipe(recipe);
    }

    private void registerManequinRecipe(ManequimFactory factory) {
        NamespacedKey key = new NamespacedKey(this, "manequin");
        Bukkit.removeRecipe(key);

        ItemStack defaultResult = factory.createManequinItem(1);
        ShapedRecipe recipe = new ShapedRecipe(key, defaultResult);

        recipe.shape("R", "S", "C");
        recipe.setIngredient('R', Material.REDSTONE);
        recipe.setIngredient('S', Material.ARMOR_STAND);
        recipe.setIngredient('C', Material.IRON_CHESTPLATE);

        Bukkit.addRecipe(recipe);
    }
}

