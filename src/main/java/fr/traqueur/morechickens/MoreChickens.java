package fr.traqueur.morechickens;

import fr.traqueur.commands.CommandManager;
import fr.traqueur.commands.brigadier.Brigadier;
import fr.traqueur.commands.bukkit.BukkitCommands;
import fr.traqueur.ingenia.api.MachineType;
import fr.traqueur.morechickens.api.ChickenManager;
import fr.traqueur.morechickens.api.ChickenType;
import fr.traqueur.morechickens.chickens.ChickenManagerImpl;
import fr.traqueur.morechickens.commands.ChickenTypeArgument;
import fr.traqueur.morechickens.commands.MachineTypeArgument;
import fr.traqueur.morechickens.commands.MoreChickensRootCommand;
import fr.traqueur.morechickens.hooks.items.Items;
import fr.traqueur.morechickens.hooks.models.Models;
import fr.traqueur.morechickens.listeners.ChickenListener;
import fr.traqueur.morechickens.listeners.CraftingListener;
import fr.traqueur.morechickens.listeners.RecipeBookListener;
import fr.traqueur.morechickens.listeners.SpawnListener;
import fr.traqueur.morechickens.machines.ChickenMachines;
import fr.traqueur.morechickens.recipes.ItemProviderRecipeHook;
import fr.traqueur.morechickens.recipes.MoreChickensHook;
import fr.traqueur.morechickens.settings.ChickensSettings;
import fr.traqueur.morechickens.settings.GlobalSettings;
import fr.traqueur.morechickens.settings.MessagesFile;
import fr.traqueur.recipes.api.RecipeLoader;
import fr.traqueur.recipes.api.RecipesAPI;
import fr.traqueur.structura.api.Loadable;
import fr.traqueur.structura.api.Structura;
import fr.traqueur.structura.exceptions.StructuraException;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.core.config.Configurator;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public final class MoreChickens extends JavaPlugin {

    private static final long ITEMS_TIMEOUT = 600;

    private ChickenManagerImpl chickens;
    private ChickenMachines machines;
    private RecipesAPI recipesAPI;
    private RecipeLoader recipeLoader;
    private RecipeBookListener recipeBook;
    private boolean filesLoaded;
    private CommandManager<CommandSender> commandManager;

    @Override
    public void onEnable() {
        long startTime = System.currentTimeMillis();

        Models models = new Models(this.getSLF4JLogger());
        Items items = new Items(this.getSLF4JLogger());
        this.chickens = new ChickenManagerImpl(this.getSLF4JLogger(), models, items);
        this.saveDefaultConfig();
        this.reloadConfig();
        this.getServer().getServicesManager().register(ChickenManager.class, this.chickens, this, ServicePriority.Normal);

        this.machines = new ChickenMachines(this, this.chickens, items);
        this.recipesAPI = new RecipesAPI(this, this.chickens.settings().debug());
        this.recipesAPI.registerHook(new MoreChickensHook(this.chickens, this.machines));
        this.recipeBook = new RecipeBookListener(this.getServer(), this.recipesAPI::recipes);
        this.recipeLoader = this.recipesAPI.createLoader().addFolder("recipes");
        items.enable(this, hook -> {
            this.recipesAPI.registerHook(new ItemProviderRecipeHook(hook));
            this.machines.registerHook(hook);
        }, this::reloadFiles);
        if (items.areLoaded()) {
            this.loadFiles();
        } else {
            // The hooks do it once the items are there. If they never come, the console has to say what is missing
            Bukkit.getScheduler().runTaskLater(this, () -> {
                if (!this.filesLoaded) {
                    this.loadFiles();
                }
            }, ITEMS_TIMEOUT);
        }

        this.getServer().getPluginManager().registerEvents(new ChickenListener(this), this);
        this.getServer().getPluginManager().registerEvents(new SpawnListener(this), this);
        // After RecipesAPI, which has to choose its recipe first
        this.getServer().getPluginManager().registerEvents(new CraftingListener(this.chickens, this.machines), this);
        this.getServer().getPluginManager().registerEvents(this.recipeBook, this);
        models.enable(this, this.chickens::refreshAll);
        this.chickens.refreshAll();

        this.commandManager = BukkitCommands.builder(this)
                .install(Brigadier.addon())
                .argumentType(ChickenType.class, new ChickenTypeArgument(this.chickens))
                .argumentType(MachineType.class, new MachineTypeArgument(this.machines))
                .build();
        this.commandManager.register(new MoreChickensRootCommand(this));

        this.getSLF4JLogger().info("MoreChickens has been enabled in {}ms", System.currentTimeMillis() - startTime);
    }

    @Override
    public void onDisable() {
        // Null when the startup failed before the commands
        if (this.commandManager != null) {
            this.commandManager.unregisterAll();
        }
        if (this.machines != null) {
            this.machines.close();
        }
    }

    public ChickenManagerImpl chickens() {
        return this.chickens;
    }

    /**
     * Reads the machines and the recipes again.
     */
    public void reloadFiles() {
        this.recipesAPI.unregisterAll();
        this.loadFiles();
    }

    private void loadFiles() {
        // Before the recipes, which give the machines
        this.machines.load();
        this.recipeLoader.load();
        this.chickens.checkItems();
        this.recipeBook.unlockForOnlinePlayers();
        this.filesLoaded = true;
    }

    @Override
    public void saveDefaultConfig() {
        for (String path : List.of("config.yml", "chickens.yml", "messages.yml")) {
            if (!this.getDataPath().resolve(path).toFile().exists()) {
                this.saveResource(path, false);
            }
        }
    }

    /**
     * Reads config.yml, chickens.yml and messages.yml again. The first two are applied together, or not at all when one of
     * them is wrong. A wrong messages.yml only leaves some messages to their default.
     *
     * @throws IllegalStateException with the file and the reason as message
     */
    @Override
    public void reloadConfig() {
        GlobalSettings settings = this.loadSettings("config.yml", GlobalSettings.class);
        ChickensSettings types = this.loadSettings("chickens.yml", ChickensSettings.class);
        try {
            this.chickens.load(settings, types);
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("Could not load " + e.getMessage(), e);
        }
        // The console only shows INFO and above, debug messages go to logs/latest.log
        Configurator.setLevel(this.getSLF4JLogger().getName(), settings.debug() ? Level.DEBUG : Level.INFO);
        this.loadMessages();
    }

    private void loadMessages() {
        MessagesFile file = new MessagesFile(this.getDataPath().resolve("messages.yml"));
        try {
            file.load();
            List<String> missing = file.missingKeys();
            if (!missing.isEmpty()) {
                this.getSLF4JLogger().warn("Missing in messages.yml, the default text is used: {}", String.join(", ", missing));
            }
        } catch (StructuraException e) {
            this.getSLF4JLogger().error("Some messages could not be loaded. {}", e.getMessage());
        }
    }

    private <T extends Loadable> T loadSettings(String path, Class<T> clazz) {
        try {
            return Structura.load(this.getDataPath().resolve(path), clazz);
        } catch (RuntimeException e) {
            // Structura already names the file and the line, except when it could not read the file at all
            String reason = e instanceof StructuraException error && error.source().isPresent()
                    ? error.getMessage()
                    : path + ": " + e.getMessage();
            throw new IllegalStateException("Could not load " + reason, e);
        }
    }

    /**
     * Gives an item to a player. What does not fit falls at their feet, and only they can take it.
     */
    public void give(Player player, ItemStack item) {
        player.getInventory().addItem(item).values().forEach(left ->
                player.getWorld().dropItem(player.getLocation(), left).setOwner(player.getUniqueId()));
    }
}
