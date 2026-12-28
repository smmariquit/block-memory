package dev.stimmie.persistentblocks.listeners;

import dev.stimmie.persistentblocks.PersistentBlocks;
import org.bukkit.Chunk;
import org.bukkit.ExplosionResult;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.TileState;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockBurnEvent;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockFadeEvent;
import org.bukkit.event.block.BlockFormEvent;
import org.bukkit.event.block.BlockMultiPlaceEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.BlockSpreadEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.logging.Logger;

import static org.bukkit.persistence.PersistentDataType.BYTE_ARRAY;
import static org.mockito.Mockito.*;

class BlockListenerTest {
    private final PersistentBlocks plugin = mock(PersistentBlocks.class);
    private final BlockListener listener = new BlockListener(plugin);
    private final BlockProtectionListener protection = new BlockProtectionListener(plugin);
    private final Block block = mock(Block.class);
    private final BlockState state = mock(BlockState.class);
    private final Player player = mock(Player.class);
    private final PersistentDataContainer data = mock(PersistentDataContainer.class);
    private final ItemStack saved = mock(ItemStack.class);
    private final byte[] bytes = {1, 2};
    private NamespacedKey key;

    @BeforeEach
    void setUp() {
        when(plugin.getName()).thenReturn("BlockMemory");
        Chunk chunk = mock(Chunk.class);
        when(block.getChunk()).thenReturn(chunk);
        when(chunk.getPersistentDataContainer()).thenReturn(data);
        when(block.getY()).thenReturn(-20);
        key = new NamespacedKey("blockmemory", "block_0_-20_0");
        when(data.has(key, BYTE_ARRAY)).thenReturn(true);
        when(data.get(key, BYTE_ARRAY)).thenReturn(bytes);
        when(state.getType()).thenReturn(Material.DIRT);
        when(state.getBlock()).thenReturn(block);
        when(block.getType()).thenReturn(Material.AIR);
        when(player.getGameMode()).thenReturn(GameMode.SURVIVAL);
        when(saved.getType()).thenReturn(Material.DIRT);
    }

    private BlockPlaceEvent placement() {
        BlockPlaceEvent event = mock(BlockPlaceEvent.class);
        when(event.canBuild()).thenReturn(true);
        when(event.getBlockPlaced()).thenReturn(block);
        when(block.getType()).thenReturn(Material.DIRT);
        BlockData blockData = mock(BlockData.class);
        when(block.getBlockData()).thenReturn(blockData);
        when(blockData.isOccluding()).thenReturn(true);
        when(event.getItemInHand()).thenReturn(saved);
        when(event.getPlayer()).thenReturn(player);
        return event;
    }

    @Test
    void storesOneItemFromStack() {
        BlockPlaceEvent event = placement();
        ItemStack single = mock(ItemStack.class);
        when(saved.asOne()).thenReturn(single);
        when(single.serializeAsBytes()).thenReturn(bytes);
        listener.onBlockPlace(event);
        verify(data).set(key, BYTE_ARRAY, bytes);
    }

    @Test
    void ordinaryReplacementInvalidatesOldItem() {
        BlockPlaceEvent event = placement();
        when(plugin.isPlain(saved)).thenReturn(true);
        listener.onBlockPlace(event);
        verify(data).remove(key);
        verify(saved, never()).asOne();
    }

    @Test
    void failedPlacementKeepsOldItem() {
        BlockPlaceEvent event = placement();
        when(event.canBuild()).thenReturn(false);
        listener.onBlockPlace(event);
        verifyNoInteractions(data);
    }

    @Test
    void skipsTilesAndBlockStateItems() {
        BlockPlaceEvent event = placement();
        when(block.getState()).thenReturn(mock(TileState.class), state);
        listener.onBlockPlace(event);
        when(plugin.hasBlockState(Material.DIRT)).thenReturn(true);
        listener.onBlockPlace(event);
        verify(saved, never()).asOne();
    }

    @Test
    void skipsMultiPlacement() {
        BlockMultiPlaceEvent event = mock(BlockMultiPlaceEvent.class);
        when(event.canBuild()).thenReturn(true);
        when(event.getReplacedBlockStates()).thenReturn(List.of(state));
        listener.onBlockPlace(event);
        verify(data).remove(key);
        verify(event, never()).getItemInHand();
    }

    @Test
    void cancelledBreakKeepsItemEvenWhenDropsWereSuppressed() {
        BlockBreakEvent event = mock(BlockBreakEvent.class);
        when(event.isCancelled()).thenReturn(true);
        listener.onBlockBreak(event);
        verifyNoInteractions(data);
    }

    @Test
    void successfulBreakWithSuppressedDropsClearsItem() {
        BlockBreakEvent event = mock(BlockBreakEvent.class);
        when(event.getBlock()).thenReturn(block);
        when(event.isDropItems()).thenReturn(false);
        listener.onBlockBreak(event);
        verify(data).remove(key);
        verify(block, never()).getWorld();
    }

    private Item drop(Material type) {
        Item entity = mock(Item.class);
        ItemStack stack = mock(ItemStack.class);
        when(stack.getType()).thenReturn(type);
        when(stack.getAmount()).thenReturn(1);
        when(plugin.isPlain(stack)).thenReturn(true);
        when(entity.getItemStack()).thenReturn(stack);
        return entity;
    }

    private BlockDropItemEvent drops(Item... items) {
        BlockDropItemEvent event = mock(BlockDropItemEvent.class);
        when(event.getBlock()).thenReturn(block);
        when(event.getBlockState()).thenReturn(state);
        when(event.getPlayer()).thenReturn(player);
        when(event.getItems()).thenReturn(List.of(items));
        return event;
    }

    @Test
    void restoresOnlyOneMatchingDropFromPreBreakSnapshot() {
        Item other = drop(Material.STICK);
        Item first = drop(Material.DIRT);
        Item second = drop(Material.DIRT);
        try (var items = mockStatic(ItemStack.class)) {
            items.when(() -> ItemStack.deserializeBytes(bytes)).thenReturn(saved);
            listener.onBlockDropItem(drops(other, first, second));
        }
        verify(data).remove(key);
        verify(saved).setAmount(1);
        verify(first).setItemStack(saved);
        verify(second, never()).setItemStack(any());
        verify(other, never()).setItemStack(any());
        verify(block, never()).getWorld();
    }

    @Test
    void cancelledDropCleansUpWithoutSpawning() {
        Item drop = drop(Material.DIRT);
        BlockDropItemEvent event = drops(drop);
        when(event.isCancelled()).thenReturn(true);
        listener.onBlockDropItem(event);
        verify(data).remove(key);
        verifyNoInteractions(drop);
    }

    @Test
    void creativeNeverRestoresDrops() {
        when(player.getGameMode()).thenReturn(GameMode.CREATIVE);
        Item drop = drop(Material.DIRT);
        listener.onBlockDropItem(drops(drop));
        verify(data).remove(key);
        verifyNoInteractions(drop);
    }

    @Test
    void noDropOrTransformedDropDoesNotCreateAnItem() {
        listener.onBlockDropItem(drops());
        Item other = drop(Material.COBBLESTONE);
        listener.onBlockDropItem(drops(other));
        verify(other, never()).setItemStack(any());
        verify(block, never()).getWorld();
    }

    @Test
    void onlyDestructiveUncancelledExplosionClearsData() {
        EntityExplodeEvent event = mock(EntityExplodeEvent.class);
        when(event.blockList()).thenReturn(List.of(block));
        when(event.getExplosionResult()).thenReturn(ExplosionResult.KEEP, ExplosionResult.DESTROY);
        when(event.isCancelled()).thenReturn(true, false, false);
        protection.onEntityExplode(event);
        protection.onEntityExplode(event);
        verifyNoInteractions(data);
        protection.onEntityExplode(event);
        verify(data).remove(key);
        verify(block, never()).getWorld();
        verify(block, never()).setType(any());
    }

    @Test
    void burnNeverSpawnsExtraItems() {
        BlockBurnEvent event = mock(BlockBurnEvent.class);
        when(event.getBlock()).thenReturn(block);
        when(event.isCancelled()).thenReturn(true, false);
        protection.onBlockBurn(event);
        verifyNoInteractions(data);
        protection.onBlockBurn(event);
        verify(data).remove(key);
        verify(block, never()).getWorld();
    }
    @Test
    void grassCannotReplaceNamedDirtButCanSpreadFromIt() {
        BlockSpreadEvent event = mock(BlockSpreadEvent.class);
        when(block.getType()).thenReturn(Material.DIRT);
        when(state.getType()).thenReturn(Material.GRASS_BLOCK);
        when(event.getNewState()).thenReturn(state);
        when(event.getBlock()).thenReturn(block);
        protection.onSpread(event);
        verify(event).setCancelled(true);
        verify(event, never()).getSource();
        when(data.has(key, BYTE_ARRAY)).thenReturn(false);
        protection.onSpread(event);
        verify(event, times(1)).setCancelled(true);
    }

    @Test
    void fadingCannotChangeTrackedMaterial() {
        BlockFadeEvent event = mock(BlockFadeEvent.class);
        when(block.getType()).thenReturn(Material.GRASS_BLOCK);
        when(event.getBlock()).thenReturn(block);
        when(event.getNewState()).thenReturn(state);
        protection.onFade(event);
        verify(event).setCancelled(true);
    }

    @Test
    void sameMaterialFormStillWorks() {
        BlockFormEvent event = mock(BlockFormEvent.class);
        when(block.getType()).thenReturn(Material.DIRT);
        when(event.getBlock()).thenReturn(block);
        when(event.getNewState()).thenReturn(state);
        protection.onForm(event);
        verify(event, never()).setCancelled(anyBoolean());
    }

    @Test
    void creativePlacementClearsOldDataWithoutSavingACopy() {
        BlockPlaceEvent event = placement();
        when(player.getGameMode()).thenReturn(GameMode.CREATIVE);
        listener.onBlockPlace(event);
        verify(data).remove(key);
        verify(saved, never()).asOne();
    }

    @Test
    void ignoresWrongStorageType() {
        when(data.has(key, BYTE_ARRAY)).thenReturn(false);
        listener.onBlockDropItem(drops(drop(Material.DIRT)));
        verify(data, never()).get(key, BYTE_ARRAY);
        verify(data, never()).remove(key);
    }

    @Test
    void malformedDataKeepsTheVanillaDrop() {
        Item item = drop(Material.DIRT);
        Logger log = mock(Logger.class);
        when(plugin.getLogger()).thenReturn(log);
        try (var stacks = mockStatic(ItemStack.class)) {
            stacks.when(() -> ItemStack.deserializeBytes(bytes)).thenThrow(new RuntimeException("Invalid NBT"));
            listener.onBlockDropItem(drops(item));
        }
        verify(data).remove(key);
        verify(log).warning(contains(key.toString()));
        verify(item, never()).setItemStack(any());
    }

    @Test
    void ignoresCustomAndStackedDrops() {
        Item custom = drop(Material.DIRT);
        Item stacked = drop(Material.DIRT);
        ItemStack customStack = custom.getItemStack();
        when(plugin.isPlain(customStack)).thenReturn(false);
        when(stacked.getItemStack().getAmount()).thenReturn(2);
        listener.onBlockDropItem(drops(custom, stacked));
        verify(data).remove(key);
        verify(custom, never()).setItemStack(any());
        verify(stacked, never()).setItemStack(any());
    }

    @Test
    void oldRecordCannotReplaceAnotherMaterial() {
        Item stone = drop(Material.STONE);
        when(state.getType()).thenReturn(Material.STONE);
        try (var stacks = mockStatic(ItemStack.class)) {
            stacks.when(() -> ItemStack.deserializeBytes(bytes)).thenReturn(saved);
            listener.onBlockDropItem(drops(stone));
        }
        verify(data).remove(key);
        verify(stone, never()).setItemStack(any());
    }

    @Test
    void preventsMovementInBothDirectionsAndEntityChanges() {
        BlockPistonExtendEvent push = mock(BlockPistonExtendEvent.class);
        BlockPistonRetractEvent pull = mock(BlockPistonRetractEvent.class);
        EntityChangeBlockEvent change = mock(EntityChangeBlockEvent.class);
        when(push.getBlocks()).thenReturn(List.of(block));
        when(pull.getBlocks()).thenReturn(List.of(block));
        when(change.getBlock()).thenReturn(block);
        protection.onPistonExtend(push);
        protection.onPistonRetract(pull);
        protection.onEntityChangeBlock(change);
        verify(push).setCancelled(true);
        verify(pull).setCancelled(true);
        verify(change).setCancelled(true);
    }
    @Test
    void cancelledPlacementLeavesOldDataAlone() {
        BlockPlaceEvent event = placement();
        when(event.isCancelled()).thenReturn(true);
        listener.onBlockPlace(event);
        verifyNoInteractions(data);
    }

    @Test
    void skipsTransparentAndMismatchedBlocks() {
        BlockPlaceEvent event = placement();
        when(block.getBlockData().isOccluding()).thenReturn(false);
        listener.onBlockPlace(event);
        when(block.getBlockData().isOccluding()).thenReturn(true);
        when(block.getType()).thenReturn(Material.GRASS_BLOCK);
        listener.onBlockPlace(event);
        verify(saved, never()).asOne();
        verify(data, times(2)).remove(key);
    }

    @Test
    void oldBlockStateItemsCannotBeRestored() {
        when(plugin.hasBlockState(Material.DIRT)).thenReturn(true);
        Item item = drop(Material.DIRT);
        try (var stacks = mockStatic(ItemStack.class)) {
            stacks.when(() -> ItemStack.deserializeBytes(bytes)).thenReturn(saved);
            listener.onBlockDropItem(drops(item));
        }
        verify(item, never()).setItemStack(any());
        verify(data).remove(key);
    }

    @Test
    void blockExplosionWithDecayOnlyClearsDestroyedBlocks() {
        BlockExplodeEvent event = mock(BlockExplodeEvent.class);
        when(event.getExplosionResult()).thenReturn(ExplosionResult.DESTROY_WITH_DECAY);
        when(event.blockList()).thenReturn(List.of(block));
        when(event.isCancelled()).thenReturn(true, false);
        protection.onBlockExplode(event);
        verifyNoInteractions(data);
        protection.onBlockExplode(event);
        verify(data).remove(key);
    }
}
