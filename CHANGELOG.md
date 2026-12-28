# BlockMemory releases

## [1.1.0](https://github.com/smmariquit/block-memory/releases/tag/v1.1.0)

- Grass and mycelium can't spread onto tracked blocks. BlockMemory also stops form and fade events that would change a tracked block's material.
- Creative placements no longer save a copy of the item. A Survival player who mines the block gets the normal drop.
- BlockMemory compares item components directly on placement and pickup. It keeps the normal drop if it can't read saved item bytes.
- BlockMemory now supports Folia.

## [1.0.0](https://github.com/smmariquit/block-memory/releases/tag/v1.0.0)

BlockMemory now targets Paper 1.21.4 and Java 21. Version 0.1.0 declared API version 1.20. If you're upgrading, [test on a copy of your world](wiki/Installation.md#upgrading-from-010) first.

- Placing a block from a stack now saves one item. Breaking the block restores at most one matching plain drop.
- Mining named stone without Silk Touch gives you cobblestone. A custom drop from another plugin keeps its own data.
- If a protection plugin cancels a break, the saved item stays with the block.
- BlockMemory skips block entities and items with stored block state. It only tracks single-block placements.

[Compare 0.1.0 with 1.0.0](https://github.com/smmariquit/block-memory/compare/v0.1.0...v1.0.0)
