# Use the API

The API is on Maven Central, and needs Java 21. MoreChickens gives the classes at runtime, so do not put them in your jar.

## Add it to your project

Gradle:

```kotlin
repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:1.21.4-R0.1-SNAPSHOT")
    compileOnly("dev.traqueur.morechickens:api:1.0.0")
}
```

Maven, with the [Paper repository](https://docs.papermc.io/paper/dev/project-setup/):

```xml
<dependency>
    <groupId>dev.traqueur.morechickens</groupId>
    <artifactId>api</artifactId>
    <version>1.0.0</version>
    <scope>provided</scope>
</dependency>
```

And in the `plugin.yml` of your plugin, add:

```yaml
depend: [MoreChickens]
```

## Read a chicken

This plugin tells players the type of the chicken they click:

```java
import fr.traqueur.morechickens.api.ChickenManager;
import org.bukkit.entity.Chicken;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class ChickenInfoPlugin extends JavaPlugin implements Listener {

    private ChickenManager chickens;

    @Override
    public void onEnable() {
        this.chickens = getServer().getServicesManager().load(ChickenManager.class);
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler
    public void onClick(PlayerInteractEntityEvent event) {
        if (event.getRightClicked() instanceof Chicken chicken) {
            event.getPlayer().sendMessage(this.chickens.get(chicken).type().type());
        }
    }
}
```

`ChickenManager` also changes a chicken, creates one, and reads or builds its item. The Javadoc explains each method.

A type is replaced by `/morechickens reload`: ask for it each time, do not keep it in a field.

## Events

| Event | When | You can |
|-------|------|---------|
| `ChickenCatchEvent` | A player catches a chicken | Cancel it |
| `ChickenReleaseEvent` | A player puts a chicken back in the world | Cancel it |
| `ChickenBreedEvent` | Two chickens have a child, in the world or in a breeder | Cancel it, or change the child |

This listener refuses the diamond chickens:

```java
import fr.traqueur.morechickens.api.events.ChickenBreedEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class NoDiamondListener implements Listener {

    @EventHandler
    public void onBreed(ChickenBreedEvent event) {
        if (event.getChild().type().type().equals("diamond")) {
            event.setCancelled(true);
        }
    }
}
```

## Give your items to the files

A hook lets server owners write `gems:ruby` in all the files, as [the items of Nexo](custom-items.md). This one is for a plugin that writes the id of its items in their data:

```java
import fr.traqueur.morechickens.api.hooks.ItemProviderHook;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.Map;

public class GemsHook implements ItemProviderHook {

    private final NamespacedKey idKey;
    private final Map<String, ItemStack> items;

    public GemsHook(NamespacedKey idKey, Map<String, ItemStack> items) {
        this.idKey = idKey;
        this.items = items;
    }

    @Override
    public String name() {
        return "gems";
    }

    /** The item of an id, or null if there is none. */
    @Override
    public ItemStack item(String id) {
        ItemStack item = this.items.get(id);
        return item == null ? null : item.clone();
    }

    /** The id of an item, or null if it is not one of yours. */
    @Override
    public String id(ItemStack item) {
        return item.getPersistentDataContainer().get(this.idKey, PersistentDataType.STRING);
    }
}
```

Give it to `ChickenManager.registerHook` in your `onEnable`, once your items exist, and again each time they change. The machines and the recipes are then read again.

If your plugin has blocks, also write `id(Block)` and `remove(Block)`: they can be machines.
