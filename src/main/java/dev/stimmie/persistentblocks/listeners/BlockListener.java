package dev.stimmie.persistentblocks.listeners;

import dev.stimmie.persistentblocks.PersistentBlocks;
import org.bukkit.GameMode;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.TileState;
import org.bukkit.entity.Item;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.event.block.BlockMultiPlaceEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

public final class BlockListener implements Listener {

    private final PersistentBlocks plugin;

    public BlockListener(PersistentBlocks plugin) {
        this.plugin = plugin;
    }

    static NamespacedKey key(PersistentBlocks plugin, Block block) {
        return new NamespacedKey(plugin, "block_" + block.getX() + "_" + block.getY() + "_" + block.getZ());
    }

    private void forget(Block block) {
        PersistentDataContainer data = block.getChunk().getPersistentDataContainer();
        NamespacedKey key = key(plugin, block);
        if (data.has(key, PersistentDataType.BYTE_ARRAY)) {
            data.remove(key);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        if (event.isCancelled() || !event.canBuild()) {
            return;
        }
        if (event instanceof BlockMultiPlaceEvent multi) {
            multi.getReplacedBlockStates().forEach(state -> forget(state.getBlock()));
            return;
        }

        Block block = event.getBlockPlaced();
        ItemStack item = event.getItemInHand();
        forget(block);
        if (event.getPlayer().getGameMode() == GameMode.CREATIVE || item.getType() != block.getType()
                || !block.getBlockData().isOccluding() || plugin.isPlain(item)
                || block.getState() instanceof TileState || plugin.hasBlockState(item.getType())) {
            return;
        }
        block.getChunk().getPersistentDataContainer().set(key(plugin, block),
                PersistentDataType.BYTE_ARRAY, item.asOne().serializeAsBytes());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        // Paper skips the drop event when another plugin suppresses drops.
        if (!event.isCancelled() && (!event.isDropItems() || event.getPlayer().getGameMode() == GameMode.CREATIVE)) {
            forget(event.getBlock());
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onBlockDropItem(BlockDropItemEvent event) {
        Block block = event.getBlock();
        PersistentDataContainer data = block.getChunk().getPersistentDataContainer();
        NamespacedKey key = key(plugin, block);
        if (!data.has(key, PersistentDataType.BYTE_ARRAY)) {
            return;
        }
        byte[] bytes = data.get(key, PersistentDataType.BYTE_ARRAY);
        if (bytes == null) {
            return;
        }
        // The block has gone even if the item spawn is cancelled.
        data.remove(key);
        if (event.isCancelled() || event.getPlayer().getGameMode() == GameMode.CREATIVE
                || event.getBlockState() instanceof TileState) {
            return;
        }

        for (Item drop : event.getItems()) {
            ItemStack stack = drop.getItemStack();
            if (stack.getType() != event.getBlockState().getType() || stack.getAmount() != 1 || !plugin.isPlain(stack)) {
                continue;
            }
            ItemStack saved;
            try {
                saved = ItemStack.deserializeBytes(bytes);
            } catch (RuntimeException ex) {
                plugin.getLogger().warning("Can't restore item at " + key + ". Keeping the original drop.");
                return;
            }
            if (saved != null && saved.getType() == stack.getType() && !plugin.hasBlockState(saved.getType())) {
                saved.setAmount(1);
                drop.setItemStack(saved);
            }
            return;
        }
    }
}
