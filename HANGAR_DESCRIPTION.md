# BlockMemory

When you mine a diamond block you named at an anvil, you get the named block back. BlockMemory keeps the item's lore and enchantments too.

BlockMemory targets Paper 1.21.4 and Java 21. Place the jar in `plugins/` and restart the server.

BlockMemory only restores data when the player would get one plain item of the same material. Stone still needs Silk Touch. BlockMemory skips block entities such as chests and shulker boxes.

Fire and explosions follow vanilla rules. They don't restore the saved item. Pistons can't move tracked blocks.

Read the [supported block rules](https://github.com/smmariquit/block-memory#which-blocks-work) or [report an issue](https://github.com/smmariquit/block-memory/issues).
