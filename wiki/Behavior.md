# Which blocks work?

## Placement

BlockMemory skips blocks placed in Creative. Grass and mycelium can't spread onto tracked dirt.

Paper must classify the block as occluding (`isOccluding()`). The item must have custom data and match the material of the placed block. If you place one block from a stack, BlockMemory saves a copy of just that item.

BlockMemory skips block entities such as chests and shulker boxes, items with `BlockStateMeta` and placements that change multiple blocks. It can't recover names from blocks you placed before installation.

## Drops

BlockMemory replaces the first plain drop that matches both the saved item and the block you broke. That drop must contain exactly one item. It leaves other drops alone.

- Mining named stone with a Silk Touch pickaxe gives you the named stone. Without Silk Touch, you get ordinary cobblestone.
- If another plugin provides a drop with its own metadata, BlockMemory leaves that item alone.
- Breaking a block in Creative or with drops disabled clears the saved item. BlockMemory never creates an extra drop.

If a protection plugin cancels the break, the block keeps its saved data. If the break succeeds but a plugin cancels the drop, the data is gone.

## Movement and destruction

BlockMemory cancels piston movement if any block in the moving group has saved data. It also cancels entity attempts to change a tracked block.

If fire or an explosion destroys a tracked block, the normal drop rules apply. You lose the saved data.

## World edits

BlockMemory stores the item in the chunk's persistent data at the block's coordinates. A world editor can replace a block without triggering Paper's placement or break events. The old item data can then survive at those coordinates and apply to a later drop of the same material.
