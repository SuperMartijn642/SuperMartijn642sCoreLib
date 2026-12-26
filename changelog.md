### SuperMartijn642's Core Lib 1.1.30
- Fixed crash in `TextFieldWidget` when selection starts left of the visible text
- Fixed cursor and text behind it being drawn too far to the right in `TextFieldWidget`
- Fixed tooltips in `WidgetScreen` and `WidgetContainerScreen` running off the edge of the screen
- Fixed energy amounts showing a box instead of a space in some languages

### SuperMartijn642's Core Lib 1.1.29
- Added `CustomBlockEntityRenderer#shouldRenderOffScreen` to let renderers draw when their block is out of view

### SuperMartijn642's Core Lib 1.1.28.1
- Fixed `CustomSlot` ignoring the room left on the cursor when picking up items

### SuperMartijn642's Core Lib 1.1.28
- Fixed custom slots in `WidgetContainerScreen` ignoring their size and display settings

### SuperMartijn642's Core Lib 1.1.27.1
- Fixed model overwrites not being applied with ModernFix's dynamic resources

### SuperMartijn642's Core Lib 1.1.27
- Fixed `Teleporter` keeping the velocity of non-player entities teleported to another dimension
- Fixed `Teleporter#includeMount` not leaving other passengers of the mount behind
- Fixed `Teleporter` not applying target yaw to non-player entities in the same dimension
- Fixed passengers getting dismounted by `Teleporter` when teleporting their vehicle fails
- Fixed model overwrites not being applied with ModernFix's dynamic resources on Fabric

### SuperMartijn642's Core Library 1.1.26a
- Added z-axis rotation option for variants in `BlockStateGenerator`
- Added block loaded check when handling `BlockEntityBasePacket`s

### SuperMartijn642's Core Library 1.1.26
- Added `PlayerProfileCache` for looking up player names, uuids, and skins
- Added `Teleporter` for handling teleporting entities
- Added `StackedWidget` to layer multiple widgets and separate interaction between them
- Added options to set size and position of `ScissorWidget`
- Added more text styling option to `TextFieldWidget`
- Fixed `WidgetScreen` not using widget cursor type
- Fixed widget cursor type not being maintained whilst dragging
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
- `TextComponents#block` now lets the block create the text component rather than using its translation key

### SuperMartijn642's Core Library 1.1.24
- Fixed `CustomSlot` hover check area being 2 pixels too large

### SuperMartijn642's Core Library 1.1.23a
- Fixed code for adding items to creative groups scaling with #total items * #total groups, thus being extremely slow when there's many mods

### SuperMartijn642's Core Library 1.1.23
- Added `#getWidget` method for `WidgetScreen` and `WidgetContainerScreen`
- Fixed multipart conditions not being flattened correctly in `BlockStateGenerator`

### SuperMartijn642's Core Library 1.1.22
- Fixed `InteractionFeedback#pass` using `SUCCESS` instead of `PASS`
- Fixed `ElementBuilder#shape` having one parameter as an int instead of float
- Fixed `BaseBlockItem#useOn` returning `CONSUME` instead of `FAIL` when a block cannot be placed

### SuperMartijn642's Core Library 1.1.21
- Fixed client not being updated when `BaseBlockEntity#writeClientData` returns empty tag
- Fixed datagen not working when mods have their own `datagen` entrypoint and use `GeneratorRegistrationHandler`

### SuperMartijn642's Core Library 1.1.20
- Added `Widget#cursor` to change the cursor when hovering a widget
- Added `ScrollbarWidget` for creating a configurable scrollbar
- Added `ScissorWidet` that restricts rendering and input handling of child widgets to its bounds
- Added `CustomSlot` for creating container slots
- Added `AbstractButtonWidget#isClickable` and `AbstractButtonWidget#setActive`
- Improved `BaseWidget` focus handling
- Fixed `GuiGraphicsHelper#submitCustomRendering` not respecting active scissor
- Fixed child widgets not getting unfocused when focused widget changes
- `RegistryEntryAcceptor` now only applies to mods that have core library as a dependency
- Fixed output from `BlockStateGenerator`, `ModelGenerator`, and `TagGenerator` not being consistent

### SuperMartijn642's Core Library 1.1.19
- Added additional properties to `BlockProperties` to match vanilla

### SuperMartijn642's Core Library 1.1.18a
- Fixed `BaseBlockItem#useOn` ignoring some parameters leading to issues when interacting with other mods
- Added ModMenu library badge integration

### SuperMartijn642's Core Library 1.1.18
- Fixed `TextFieldWidget` allowing one more character than the max length

### SuperMartijn642's Core Library 1.1.17a
- Added `CommonUtils#getRegistryAccess`
- Added `CodecHelper`

### SuperMartijn642's Core Library 1.1.17
- Added support for custom tag entry types
- Added a namespace tag entry type

### SuperMartijn642's Core Library 1.1.16
- Allow `ClientRegistrationHandler#registerAtlasSprite` to accept a different namespace
- Fixed `AtlasSourceGenerator` using the default resource generator name

### SuperMartijn642's Core Library 1.1.15
- Added `ConditionalRecipeSerializer#wrapRecipe` to serialize conditional recipes

### SuperMartijn642's Core Library 1.1.14
- Fixed error when a `BaseBlockEntity` returns null client data

### SuperMartijn642's Core Library 1.1.13
- Improved `LootTableGenerator.LootPoolBuilder` with additional helpers
- `BaseBlockEntity#dataChanged` will now be true initially to avoid issues with Create contraptions

### SuperMartijn642's Core Library 1.1.12c
- Prevent other mod's mixin errors from showing up in Core Lib's pre-launch entrypoint

### SuperMartijn642's Core Library 1.1.12b
- Added calls to Architectury's client events in `WidgetContainerScreen`

### SuperMartijn642's Core Library 1.1.12a
- Fixed crash caused by Fabric API 0.86.0

### SuperMartijn642's Core Library 1.1.12
- Added `CommonUtils#getLogger`

### SuperMartijn642's Core Library 1.1.11
- Initialization of `TextureAtlases` will no longer load the `Sheets` class

### SuperMartijn642's Core Library 1.1.10c
- Added compatibility for Quilt loader

### SuperMartijn642's Core Library 1.1.10b
- Fixed crash when Plant In A Jar is installed

### SuperMartijn642's Core Library 1.1.10a
- Item registry overrides will now also override the block->item map

### SuperMartijn642's Core Library 1.1.10
- `RegistrationHandler` will now register entries in the same order as they are submitted in

### SuperMartijn642's Core Library 1.1.9c
- Registry overrides now replace values in vanilla fields

### SuperMartijn642's Core Library 1.1.9b
- Improved registry overrides

### SuperMartijn642's Core Library 1.1.9a
- Prevent crashes when scanning for `RegistryEntryAcceptor` entries

### SuperMartijn642's Core Library 1.1.9
- Fixed crash when `null` is passed into `BlockProperties#lootTableFrom`

### SuperMartijn642's Core Library 1.1.8
- Added `ResourceAggregator` to allow multiple data generators to write to the same file
- All data generators will now generate before anything gets saved
- Entries in json files from data generators will now always generate in the same order
- Fixed `ClientUtils#getPartialTicks` returning the wrong value when the game is paused
- Fixed `ItemProperties#toUnderlying` causing an exception when durability is set
- Fixed loot table handling in `BlockProperties`

### SuperMartijn642's Core Library 1.1.7
- Initial release of SuperMartijn642's Core Library for Fabric
