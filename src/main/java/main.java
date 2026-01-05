import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PiglinBarterEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Logger;

public class main extends JavaPlugin implements Listener {
    public static Plugin plugin;
    public static FileConfiguration config;

    public void onEnable() {
        plugin = this;
        plugin.saveDefaultConfig();
        plugin.reloadConfig();
        config = this.getConfig();
        this.getServer().getPluginManager().registerEvents(this, this);
        Logger var10000 = this.getLogger();
        String var10001 = this.getDescription().getName();
        var10000.info("Enabled " + var10001 + " " + this.getDescription().getVersion());
    }

    public void onDisable() {
        Logger var10000 = this.getLogger();
        String var10001 = this.getDescription().getName();
        var10000.info("Disabled " + var10001 + " " + this.getDescription().getVersion());
    }

    @EventHandler
    public void onPiglinBarter(PiglinBarterEvent event) {
        List<ItemStack> drops = event.getOutcome();

        // Check if there is any vanilla pearl/obsidian in this drop
        boolean hasVanillaRare = drops.stream().anyMatch(item ->
                item.getType() == Material.ENDER_PEARL ||
                        item.getType() == Material.OBSIDIAN
        );

        // Roll for plugin ender pearl / obsidian
        double r = ThreadLocalRandom.current().nextDouble(100.0);
        double pearlChance = getConfig().getDouble("pearldropchance");
        double obsidianChance = getConfig().getDouble("obsidiandropchance");

        if (r < pearlChance) {
            int min = getConfig().getInt("minimum");
            int max = getConfig().getInt("maximum");
            drops.clear();
            // Add plugin pearls
            drops.add(new ItemStack(
                    Material.ENDER_PEARL,
                    ThreadLocalRandom.current().nextInt(min, max + 1)
            ));
        } else if (r < pearlChance + obsidianChance) {
            drops.clear();
            // Add plugin obsidian
            drops.add(new ItemStack(Material.OBSIDIAN));
        } else if (hasVanillaRare) {
            // Plugin roll failed but vanilla pearl/obsidian existed → compensate with iron nuggets
            drops.clear();
            int nuggets = ThreadLocalRandom.current().nextInt(10, 37); // 10–36 inclusive
            drops.add(new ItemStack(Material.IRON_NUGGET, nuggets));
            // Remove the vanilla pearl/obsidian
        }

        // All other vanilla drops (string, quartz, fire charges, etc.) remain untouched
    }



}