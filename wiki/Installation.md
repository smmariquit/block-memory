# Installation

BlockMemory 1.1.0 targets Paper 1.21.4 and Java 21. Players don't need to install anything.

1. Download [BlockMemory-1.1.0.jar](https://github.com/smmariquit/block-memory/releases/download/v1.1.0/BlockMemory-1.1.0.jar).
2. Stop the server and back up your worlds and plugins.
3. Put the JAR in the server's `plugins/` folder. If you're updating, move the old JAR out of that folder first.
4. Start the server. Check the console for `Enabling BlockMemory v1.1.0` and any errors that follow.

There are no commands, permissions or settings to configure.

## Test in Survival

Rename one block of dirt to `Keepsake` at an anvil. Place it and dig it up right away. When you pick up the drop, you should have one block of dirt named `Keepsake`.

If you get plain dirt or nothing at all, see [Troubleshooting](Troubleshooting.md).

## Verify the download

On Linux, save the [checksum file](https://github.com/smmariquit/block-memory/releases/download/v1.1.0/BlockMemory-1.1.0.jar.sha256) beside the JAR. Run this command in the download folder before installation.

```sh
sha256sum -c BlockMemory-1.1.0.jar.sha256
```

If the check fails, download both files again before you install the plugin.

## Upgrading from 0.1.0

Version 0.1.0 declared Paper API 1.20. Check that your server supports the 1.21.4 API before replacing the JAR.

Both releases use the same coordinate keys in the chunk. Version 1.1.0 doesn't migrate old entries at startup. Try the upgrade on a copy of your world. Mine a named block you placed with the old version and check its name and quantity. A fresh placement alone won't test your old data.
