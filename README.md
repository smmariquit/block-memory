# <img src="docs/logo.png" alt="" width="64" height="64"> BlockMemory

Rename a block of dirt at an anvil. Place it and dig it up in Survival. You'll get the named dirt back.

BlockMemory works around Mojang bug [MC-209](https://bugs.mojang.com/browse/MC-209) on Paper when a supported block drops itself.

BlockMemory also keeps lore and enchantments. If another plugin stores data on the item, you get that back too.

[Download 1.1.0](https://github.com/smmariquit/block-memory/releases/download/v1.1.0/BlockMemory-1.1.0.jar) | [Wiki](wiki/Home.md) | [Changes](CHANGELOG.md) | [Report a bug](https://github.com/smmariquit/block-memory/issues/new?template=bug_report.md)

## Installation

BlockMemory targets Paper 1.21.4 and Java 21. Put `BlockMemory-1.1.0.jar` in your server's `plugins/` folder and restart the server. There's nothing to configure.

## Which blocks work?

Try mining named stone with and without Silk Touch. With Silk Touch, you get your named stone back. Without it, you get ordinary cobblestone.

BlockMemory restores the first plain drop that matches the block material and has a stack size of one. It leaves other drops alone. If you break the block in Creative or another plugin suppresses drops, BlockMemory won't create an item.

BlockMemory skips blocks placed in Creative. Grass and mycelium can't spread onto tracked dirt.

Paper must treat the placed block as occluding. BlockMemory skips block entities such as chests and items with stored block state. It only tracks placements that change a single block.

Pistons can't move tracked blocks, and mobs can't change them. If a block burns or an explosion destroys it, you lose the saved data.

## Where does the data go?

BlockMemory saves one copy of the item in the chunk at the block's coordinates. World editors that bypass Paper's placement and break events can leave old data at those coordinates.

## Building from source

Run `./gradlew clean build` with JDK 21 to run the tests and build `build/libs/BlockMemory-1.1.0.jar`.

The [project page source](docs/index.html) and [wiki pages](wiki/) live in this repository.

## Editing the wiki

Edit the Markdown files in `wiki/`. With Python 3 and Mistune 3 installed, run `python3 scripts/wiki.py` to rebuild the web copy. Serve `docs/` as a static site with `python3 -m http.server 4367 --bind 127.0.0.1 --directory docs`.

## License

BlockMemory 1.1.0 is available under the [MIT License](LICENSE). The fonts in [docs/fonts](docs/fonts/) retain their own licenses.
