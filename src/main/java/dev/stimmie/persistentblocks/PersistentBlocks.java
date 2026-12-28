package dev.stimmie.persistentblocks;

import dev.stimmie.persistentblocks.listeners.BlockListener;
import dev.stimmie.persistentblocks.listeners.BlockProtectionListener;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.plugin.java.JavaPlugin;

public final class PersistentBlocks extends JavaPlugin {

    public boolean hasBlockState(Material type) {
        return BlockStateMeta.class.isAssignableFrom(type.asItemType().getItemMetaClass());
    }

    public boolean isPlain(ItemStack item) {
        return item.isSimilar(ItemStack.of(item.getType()));
    }

    @Override
    public void onEnable() {
        var manager = getServer().getPluginManager();
        manager.registerEvents(new BlockListener(this), this);
        manager.registerEvents(new BlockProtectionListener(this), this);
    }
}
