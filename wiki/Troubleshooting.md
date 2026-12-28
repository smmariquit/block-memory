# Troubleshooting

## The plugin didn't load

Check `logs/latest.log` for the first error that mentions BlockMemory. Confirm that the server uses Paper and that there's only one BlockMemory JAR in `plugins/`. Check the Java version in the server startup log, especially if your hosting panel lets you choose between versions.

## The block lost its name

Try the [named dirt test](Installation.md#test-in-survival) in an area where you can build. If it works, check [which blocks qualify](Behavior.md). A block that drops a different material won't return its original name.

If you see `Can't restore item at` in the log, BlockMemory couldn't read the saved item. It kept the original drop and cleared the record. Keep the warning and the server version for a bug report.

## Nothing dropped

Check your game mode and tool. If a plugin changes mining rewards or sends drops directly to your inventory, repeat the test on a separate Paper server with only BlockMemory installed.

## A piston stopped moving

Check every block the piston would push or pull. One tracked block stops the whole movement. Mine it with a tool that returns the block itself and replace it with an ordinary block.

## Report a bug

[Open an issue](https://github.com/smmariquit/block-memory/issues/new) with your Paper build and the versions of Java and BlockMemory you used. Describe how you customized the item and what dropped when you broke the block. Include your tool and game mode. Mention whether you could reproduce it with only BlockMemory installed.
