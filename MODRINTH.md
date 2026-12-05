# Baubles 2 for Fabric

**Seven extra equipment slots for rings, amulets, belts and more, now on Fabric.**

Baubles 2 gives every player a second equipment bar for accessories: an amulet, two rings, a belt, a head slot,
a body slot and a charm. It is a **library mod**: on its own it adds no items, but it lets other mods, modpacks and
datapacks turn any item into something you can wear.

This is a Fabric port of the original NeoForge mod by Tom Tanticle.

---

## Features

- **7 new slots:** Amulet, 2× Ring (left and right hand), Belt, Head, Body and Charm
- **Its own inventory screen** with your armour, offhand, inventory, 2×2 crafting grid and recipe book, opened with
  **B** or the small button on the survival inventory
- **Shift-click** baubles in and out, just like armour
- **Tooltips** show which slots an item fits in
- **Saved with your player** and kept through death and respawn
- **Multiplayer ready:** worn baubles are synced and can be drawn on players for everyone to see
- **Datapack friendly:** make any item a bauble with a simple item tag, no code required

---

## For modpack and datapack makers

Put items into the slot tags in a datapack, for example `data/baubles/tags/item/ring.json`:

```json
{
  "values": [
    "minecraft:gold_nugget"
  ]
}
```

Slot tags: `baubles:amulet`, `baubles:ring`, `baubles:belt`, `baubles:head`, `baubles:body`, `baubles:charm`,
and `baubles:any` for items that fit everywhere.

## For mod developers

Implement `IBauble` on your item to react when it is equipped, worn every tick or taken off (or to block taking off
a cursed item), register an `IBaubleRenderer` to draw it on the player, and listen to `BaublesEvents` to allow or deny
equipping. Full documentation and examples are in the
[README on GitHub](https://github.com/GalaxiesChaos/blaublesFabric#readme).

---

## Requirements

- Minecraft **26.3**
- [Fabric Loader](https://fabricmc.net/) 0.20.1 or newer
- [Fabric API](https://modrinth.com/mod/fabric-api)

Required on **both the client and the server**.

## Credits and license

Original Baubles 2 by **Tom Tanticle**. Fabric port by **Chaos**.
Licensed under [CC BY-NC-SA 3.0](https://creativecommons.org/licenses/by-nc-sa/3.0/).

Found a bug? Report it on the [issue tracker](https://github.com/GalaxiesChaos/blaublesFabric/issues).
