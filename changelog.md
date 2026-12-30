### SuperMartijn642's Core Lib 1.1.30.1
- Fixed items using `BaseBlockItem` not appearing in the creative search tab

### SuperMartijn642's Core Lib 1.1.30
- Added `TextComponents#dimension(int)`
- Deprecated `TextComponents#dimension(DimensionType)`
- Fixed crash on startup with MixinBooter 10.7 and older
- Fixed `BaseBlock` not saving block entity data to the dropped item when mined in survival
- Fixed select all, copy, paste, and cut shortcuts not working in `TextFieldWidget`
- Fixed crash in `TextFieldWidget` when selection starts left of the visible text
- Fixed tooltips in `WidgetScreen` and `WidgetContainerScreen` running off the edge of the screen
- Fixed energy amounts showing a box instead of a space in some languages

### SuperMartijn642's Core Lib 1.1.29
- Added `CustomBlockEntityRenderer#shouldRenderOffScreen` to let renderers draw when their block is out of view

### SuperMartijn642's Core Lib 1.1.28
- Fixed custom slots in `WidgetContainerScreen` ignoring their size and display settings

### SuperMartijn642's Core Lib 1.1.27
- Fixed block entities getting reset when their block's state changes
- Fixed crash on dedicated server when teleporting entities with `Teleporter`
- Fixed `Teleporter#includeMount` not leaving other passengers of the mount behind
- Fixed `Teleporter#teleport` reporting success when a player's dimension change is cancelled
- Fixed `Teleporter` not applying target yaw to non-player entities in the same dimension
- Fixed passengers getting dismounted by `Teleporter` when teleporting their vehicle fails

### SuperMartijn642's Core Library 1.1.26b
- Added z-axis rotation option for variants in `BlockStateGenerator`
- Added block loaded check when handling `BlockEntityBasePacket`s

### SuperMartijn642's Core Library 1.1.26a
- Fixed crash from missing mixin

### SuperMartijn642's Core Library 1.1.26
- Added `PlayerProfileCache` for looking up player names, uuids, and skins
- Added `Teleporter` for handling teleporting entities
- Added `StackedWidget` to layer multiple widgets and separate interaction between them
- Added options to set size and position of `ScissorWidget`
- Added more text styling option to `TextFieldWidget`
- Fixed child widgets of `AbstractButtonWidget` not receiving `#mousePressed` call
- Fixed widgets not being unfocused when removed
- Fixed `ScrollbarWidget` accepting scroll input when not focused
- Fixed `ClientUtils#closeScreen` not closing screens without a container
- Fixed focused child widget state not being updated correctly when setting focus for `BaseWidget`

### SuperMartijn642's Core Library 1.1.25
- Main widget for `WidgetScreen` and `WidgetContainerScreen` can now be offset rather than always centered
- Added `Widget#right` and `#bottom`
- Fixed `ObjectBaseWidget#left` and `ObjectBaseContainerWidget#left` returning width instead of left

### SuperMartijn642's Core Library 1.1.24a
- Fixed `CustomSlot#isActive` being obfuscated by ForgeGradle

### SuperMartijn642's Core Library 1.1.24
- Fixed `CustomSlot` hover check area being 2 pixels too large

### SuperMartijn642's Core Library 1.1.23
- Added `#getWidget` method for `WidgetScreen` and `WidgetContainerScreen`
- Fixed multipart conditions not being flattened correctly in `BlockStateGenerator`

### SuperMartijn642's Core Library 1.1.22
- Fixed `InteractionFeedback#pass` using `SUCCESS` instead of `PASS`
- Fixed `ElementBuilder#shape` having one parameter as an int instead of float
- Fixed `BaseBlockItem#useOn` returning `CONSUME` instead of `FAIL` when a block cannot be placed

### SuperMartijn642's Core Library 1.1.21
- Fixed client not being updated when `BaseBlockEntity#writeClientData` returns empty tag

### SuperMartijn642's Core Library 1.1.20a
- Update `CustomSlot` stack when if the size of the slot's returned stack is modified

### SuperMartijn642's Core Library 1.1.20
- Added `Widget#cursor` to change the cursor when hovering a widget
- Added `ScrollbarWidget` for creating a configurable scrollbar
- Added `ScissorWidet` that restricts rendering and input handling of child widgets to its bounds
- Added `CustomSlot` for creating container slots
- Added `AbstractButtonWidget#isClickable` and `AbstractButtonWidget#setActive`
- Improved `BaseWidget` focus handling
- Fixed `GuiGraphicsHelper#submitCustomRendering` not respecting active scissor
- Fixed child widgets not getting unfocused when focused widget changes
- Fixed output from `BlockStateGenerator`, `ModelGenerator`, and `TagGenerator` not being consistent

### SuperMartijn642's Core Library 1.1.19
- Added additional properties to `BlockProperties` to match vanilla

### SuperMartijn642's Core Library 1.1.18a
- Fixed `OredictItemPredicate` mixin overwriting ore dictionary key to `null`

### SuperMartijn642's Core Library 1.1.18
- Fixed `TextFieldWidget` allowing one more character than the max length

### SuperMartijn642's Core Library 1.1.17a
- Fixed `RecipeGenerator` not applying resource conditions

### SuperMartijn642's Core Library 1.1.17
- Added support for custom tag entry types
- Added a namespace tag entry type
- Added workaround for side `BUKKIT` related errors
- Updated tag loading behaviour to match newer Minecraft versions

### SuperMartijn642's Core Library 1.1.16a
- Fixed crash with Tool Progression

### SuperMartijn642's Core Library 1.1.16
- Allow `ClientRegistrationHandler#registerAtlasSprite` to accept a different namespace

### SuperMartijn642's Core Library 1.1.15
- Added `ConditionalRecipeSerializer#wrapRecipe` to serialize conditional recipes

### SuperMartijn642's Core Library 1.1.14
- Fixed error when a `BaseBlockEntity` returns null client data

### SuperMartijn642's Core Library 1.1.13
- Improved `LootTableGenerator.LootPoolBuilder` with additional helpers
- `BaseBlockEntity#dataChanged` will now be true initially to avoid issues with Create contraptions

### SuperMartijn642's Core Library 1.1.12c
- Fixed crash when translating block names on the server

### SuperMartijn642's Core Library 1.1.12b
- Add workarounds for SpongeForge using unnecessary Overwrite mixins

### SuperMartijn642's Core Library 1.1.12a
- Added workaround for when Tool Progression is installed
- Added workaround for when RealBench is installed
- Renamed jar-file so it gets loaded before Phosphor and VanillaFix

### SuperMartijn642's Core Library 1.1.12
- Added `CommonUtils#getLogger`

### SuperMartijn642's Core Library 1.1.11
- Initialization of `TextureAtlases` will no longer load the `Sheets` class

### SuperMartijn642's Core Library 1.1.10
- `RegistrationHandler` will now register entries in the same order as they are submitted in

### SuperMartijn642's Core Library 1.1.9b
- Fixed `ResourceCache#getExistingResource` checking incorrect files

### SuperMartijn642's Core Library 1.1.9a
- Fixed packet error when opening a container on a dedicated server

### SuperMartijn642's Core Library 1.1.9
- Fixed crash when `null` is passed into `BlockProperties#lootTableFrom`

### SuperMartijn642's Core Library 1.1.8
- Added `ResourceAggregator` to allow multiple data generators to write to the same file
- All data generators will now generate before anything gets saved
- Entries in json files from data generators will now always generate in the same order
- Fixed `ClientUtils#getPartialTicks` returning the wrong value when the game is paused
- Fixed loot table handling in `BlockProperties`

### SuperMartijn642's Core Library 1.1.7a
- Fix items not appearing in the creative search tab

### SuperMartijn642's Core Library 1.1.7
- Fix `RecipeGenerator`'s smelting smelting recipes not working for multiple smelting types
- Fix `ModelGenerator#itemHandheld` using wrong parent model

### SuperMartijn642's Core Library 1.1.6a
- Fix `PacketChannel#sendToDimension` using incorrect dimension id

### SuperMartijn642's Core Library 1.1.6
- Fix `ModelGenerator#cube` methods ignoring parameters

### SuperMartijn642's Core Library 1.1.5
- Fix performance issues with model overwrites in ClientRegistrationHandler

### SuperMartijn642's Core Library 1.1.4
- Fix crash on startup

### SuperMartijn642's Core Library 1.1.3
- Fix crash on dedicated servers when certain containers get forcibly closed
- Fix `CommonUtils#getServer` always returning `null`

### SuperMartijn642's Core Library 1.1.2
- Use the given block's namespace for blockstate files in `BlockStateGenerator`
- Fix crash when loading ore dictionary recipe ingredients

### SuperMartijn642's Core Library 1.1.1a
- Fix rare crash well loading recipe ingredients
- Fix crash when both Hammer Lib and ColorUtility are installed

### SuperMartijn642's Core Library 1.1.1
- Fix crash when a recipe condition is registered as `RecipeConditionSerializerRegistry` gets initialized

### SuperMartijn642's Core Library 1.1.0a
- Fix crash on dedicated servers in certain scenarios

### SuperMartijn642's Core Library 1.1.0
- All gui functionality has been extracted into `Widget`s
- Added `RegistrationHandler`, `ClientRegistrationHandler`, and `GeneratorRegistrationHandler` for registering everything
- Added `CreativeItemGroup` abstraction for dealing with creative tabs
- Added abstractions for opening `BaseContainer`s with `CommonUtils#openContainer`
- Improved caching for `Object` dependent containers and guis
- Added abstractions for registries in `Registries`
- Added `RenderConfiguration` for setting up OpenGL properties
- Added `ResourceCondition` abstraction for use in recipes and advancements
- Added `RegistryEntryAcceptor` annotation for getting entries from registries
- Added interaction methods in `BaseBlock`, `BaseItem`, and `BaseBlockItem`
- Added methods to `EnergyFormat` to format text
- Added custom item and block entity renderers
- Added `BaseContainerType` to synchronize container data
- Added `TextureAtlases` to obtain locations of all default atlases
- Improved information in packet errors
- Renamed all 'TileEntity' classes to 'BlockEntity'
- Backported mining tags for use with `BaseBlock`
- Added `ResourceGenerator`s to generate all assets
- Added `BaseBlockEntityType`s to allow for multiple block entities from a single class
- Added json language files
