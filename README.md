# Baubles for Fabric

A Fabric port of **Baubles**: seven extra equipment slots for rings, amulets, belts and more.
Baubles itself adds no items. It is a library that other mods and datapacks use to make their items wearable.

---

## For players

### Opening the Baubles inventory
- Press **B** (rebindable under *Options → Controls → Key Binds → Miscellaneous*), or
- click the small **Baubles** button at the top of your survival inventory.

The Baubles inventory replaces the normal inventory screen and still has your armour, offhand, main inventory,
2×2 crafting grid and recipe book. Click **Normal** to go back to the vanilla inventory (in creative mode this
opens the creative *Inventory* tab).

### The slots

| Slot   | Tag               | Typical items              |
|--------|-------------------|----------------------------|
| Amulet | `baubles:amulet`  | necklaces, pendants        |
| Ring ×2| `baubles:ring`    | rings (left and right hand)|
| Belt   | `baubles:belt`    | belts, sashes              |
| Head   | `baubles:head`    | circlets, masks            |
| Body   | `baubles:body`    | capes, cloaks              |
| Charm  | `baubles:charm`   | charms, trinkets           |

Items tagged `baubles:any` fit in **every** slot.
Shift-click a bauble in your inventory to put it into a free matching slot, and shift-click it again to take it off.
Hovering over a bauble shows which slots it fits in.

Equipped baubles are saved with your player, stay on you when you die and respawn, and are visible to other players.

---

## For modpack and datapack makers

Any item can become a bauble through **item tags**, no code needed. Create
`data/baubles/tags/item/<slot>.json` in a datapack, for example `data/baubles/tags/item/ring.json`:

```json
{
  "values": [
    "minecraft:gold_nugget",
    "somemod:fancy_ring"
  ]
}
```

Valid slot tags are `amulet`, `ring`, `belt`, `head`, `body`, `charm` and `any`.
If you reload datapacks and an equipped item is no longer allowed in its slot, it is moved back into the player's inventory.

A single item stack can also be made a bauble with the `baubles:bauble` data component, a list of slot numbers
(0 = amulet, 1 = right ring, 2 = left ring, 3 = belt, 4 = head, 5 = body, 6 = charm):

```
/give @s minecraft:stick[baubles:bauble=[0,5]]
```

---

## For mod developers

### Adding the dependency

Baubles is available from the Modrinth Maven repository.
Add it to your `build.gradle.kts`:

```kotlin
repositories {
    maven("https://api.modrinth.com/maven") {
        name = "Modrinth"
        content { includeGroup("maven.modrinth") }
    }
}

dependencies {
    implementation("maven.modrinth:689v3cv5:1.0.0")
}
```

`689v3cv5` is the [Baubles project on Modrinth](https://modrinth.com/project/689v3cv5). Replace `1.0.0` with the
version number of the Baubles release you want, as listed on its Modrinth *Versions* page.

Then declare the dependency in your `fabric.mod.json`:

```json
"depends": {
    "baubles": "*"
}
```

Players of your mod need to install Baubles too, so link to the Modrinth page and mark it as a required dependency
when you upload your own mod there.

### Making an item a bauble

The simplest way is to implement `IBauble` on your item and add it to one of the slot tags above:

```java
public class SpeedRingItem extends Item implements IBauble {

    public SpeedRingItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public void onWornTick(BaubleType type, ItemStack stack, Player player) {
        // Runs every tick on both client and server while the ring is worn.
    }

    @Override
    public void onEquipped(BaubleType type, ItemStack stack, Player player) { }

    @Override
    public void onUnequipped(BaubleType type, ItemStack stack, Player player) { }

    @Override
    public boolean canUnequip(BaubleType type, ItemStack stack, Player player) {
        return true; // return false for cursed items that cannot be taken off
    }
}
```

Instead of tags, you can choose the slots in code with the data component:

```java
new Item(new Item.Properties()
        .setId(key)
        .stacksTo(1)
        .component(Baubles.COMPONENT_BAUBLE, List.of(BaubleType.BODY, BaubleType.AMULET)));
```

For items you do not own (vanilla items or other mods' items), register an implementation with the Fabric API lookup:

```java
Baubles.LOOKUP_BAUBLE.registerForItems((stack, context) -> MY_BAUBLE_IMPL, Items.GOLD_NUGGET);
```

### Reading a player's baubles

```java
IBaublesHolder baubles = Baubles.API.getBaublesInventory(player);
ItemStack amulet = baubles.getBaubleInSlot(BaubleType.AMULET);
baubles.setBaubleInSlot(BaubleType.CHARM, new ItemStack(MyItems.LUCKY_CHARM)); // false if the item does not fit
```

Other helpers on `Baubles.API`: `isBaubleItem(stack)`, `getBaubleTypes(stack)` and `getBaubleImplementation(stack)`.

### Events

`BaublesEvents` (server side, side-effect free permission checks, plus a tick event on both sides):

```java
BaublesEvents.EQUIP.register((type, stack, player) -> !player.isSpectator()); // return false to deny
BaublesEvents.UNEQUIP.register((type, stack, player) -> true);
BaublesEvents.WORN_TICK.register((type, stack, player) -> { /* every tick, for every worn bauble */ });
```

### Rendering a bauble on the player

Register an `IBaubleRenderer` for your item from your `ClientModInitializer`. The pose stack is already moved onto the
matching body part, so you only draw relative to it:

```java
BaublesClientAPI.registerRenderer(MyItems.SPEED_RING_ID, new IBaubleRenderer<BaubleRenderContext>() {
    @Override
    public BaubleRenderContext prepareRenderState(ItemStack stack, BaubleType slot, Avatar avatar, Level level) {
        return BaubleRenderContext.create(stack, slot);
    }

    @Override
    public void renderArm(PoseStack pose, SubmitNodeCollector collector, AvatarRenderState state,
                          BaubleRenderContext context, HumanoidArm arm, boolean isThinModel) {
        // draw your ring here
    }
});
```

There are also `renderHead`, `renderBody` and `renderLeg`. If you need extra data while rendering, extend
`BaubleRenderContext` and fill it in `prepareRenderState`. `IBaubleRenderer.Helper` has small drawing helpers.
In a development environment, **F8** toggles red markers that show where each body part's origin is.

A complete example (two test rings with placeholder renderers) lives in `src/example`.

---

## Building from source

You need **JDK 25**.

```bash
./gradlew build
```

The mod jar ends up in `build/libs/`. To start a test game with the example rings loaded
(find them in the creative *Tools & Utilities* tab):

```bash
./gradlew runClient
```

---

## License
[CC BY-NC-SA 3.0](https://creativecommons.org/licenses/by-nc-sa/3.0/).
