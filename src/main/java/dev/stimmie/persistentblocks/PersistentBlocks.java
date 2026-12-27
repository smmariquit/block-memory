package dev.stimmie.persistentblocks;

import dev.stimmie.persistentblocks.listeners.BlockListener;
import dev.stimmie.persistentblocks.listeners.BlockProtectionListener;
import org.bukkit.plugin.java.JavaPlugin;

public final class PersistentBlocks extends JavaPlugin {

    @Override
    public void onEnable() {
        var manager = getServer().getPluginManager();
        manager.registerEvents(new BlockListener(this), this);
        manager.registerEvents(new BlockProtectionListener(this), this);
    }
}
