### SuperMartijn642's Core Lib 1.1.30.1
- Fixed item tooltips and other mods' buttons being misplaced in container screens when Inventory Profiles Next is installed

### SuperMartijn642's Core Lib 1.1.30
- Fixed conditions and functions from `LootTableGenerator` being ignored in generated loot tables
- Fixed `AdvancementGenerator` not finding reward loot tables
- Fixed load conditions from `AdvancementGenerator` being ignored
- Fixed crash in `TextFieldWidget` when selection starts left of the visible text
- Fixed `ModelGenerator$FaceBuilder#emissivity` not having any effect
- Fixed `ElementBuilder#shading` and `#noShading` not having any effect for generated models
- Fixed crash in `TextFieldWidget` when moving, deleting, or selecting by word at the end of the text
- Fixed double-clicking a word in `TextFieldWidget` not selecting it
- Fixed `TextFieldWidget` getting stuck on spaces when moving or deleting to the left by word
- Fixed tooltips in `WidgetScreen` and `WidgetContainerScreen` running off the edge of the screen
- Fixed energy amounts showing a box instead of a space in some languages
- Fixed `TooltipProperties#noExtraSpaceAfterFirstLine` in `GuiGraphicsHelper` also applying to later tooltips
- Fixed `ModelGenerator` adding item textures to the blocks atlas

### SuperMartijn642's Core Lib 1.1.29.1
- Fixed crash with NeoForge 26.4.0.2-beta and newer

### SuperMartijn642's Core Lib 1.1.29
- Added `CustomBlockEntityRenderer#shouldRenderOffScreen` to let renderers draw when their block is out of view
- Added `CustomBlockEntityRenderer#getRenderBoundingBox` to set a renderer's render bounds

### SuperMartijn642's Core Lib 1.1.28.1
- Fixed `CustomSlot` ignoring the room left on the cursor when picking up items

### SuperMartijn642's Core Lib 1.1.28
- Added `BaseBlock`, `BaseItem` and `BaseBlockItem` constructors which take the registry identifier
- `BaseBlock`, `BaseItem` and `BaseBlockItem` now put their registry id in their properties rather than a dummy id

## Update to Minecraft 26.4

### SuperMartijn642's Core Lib 1.1.27
- Fixed `Teleporter#includeMount` not leaving other passengers of the mount behind
- Fixed `Teleporter` not applying target yaw to non-player entities in the same dimension
- Fixed passengers getting dismounted by `Teleporter` when teleporting their vehicle fails

### SuperMartijn642's Core Library 1.1.26d
- Added block loaded check when handling `BlockEntityBasePacket`s

### SuperMartijn642's Core Library 1.1.26c
- Fixed `AdvancementGenerator` generating incorrect advancement background location

### SuperMartijn642's Core Library 1.1.26b
- Fixed crash on dedicated server

### SuperMartijn642's Core Library 1.1.26a
- Fixed `TextFieldWidget` not checking for new SDL keycodes

### SuperMartijn642's Core Library 1.1.26
- Added `PlayerProfileCache` for looking up player names, uuids, and skins
- Added `Teleporter` for handling teleporting entities
- Added `StackedWidget` to layer multiple widgets and separate interaction between them
- Added options to set size and position of `ScissorWidget`
- Added more text styling option to `TextFieldWidget`
- Changed `CompositeModelBuilder#setTransform` in `ItemInfoGenerator` to return itself
- Fixed `WidgetScreen` not using widget cursor type
- Fixed widget cursor type not being maintained whilst dragging
- Fixed child widgets of `AbstractButtonWidget` not receiving `#mousePressed` call
- Fixed widgets not being unfocused when removed
- Fixed error from `GuiGraphicsHelper#submitFeatures` when scissor area is empty
- Fixed `ScrollbarWidget` accepting scroll input when not focused
- Fixed `ArbitraryPictureInPictureRenderer` render state bounds calculation
- Fixed `ArbitraryPictureInPictureRenderer` projection not scaling to the actual texture size
- Fixed `ClientUtils#closeScreen` not closing screens without a container
- Fixed focused child widget state not being updated correctly when setting focus for `BaseWidget`
- Fixed line spacing for wrapped text in `GuiGraphicsHelper#submitText`

### SuperMartijn642's Core Library 1.1.25
- Main widget for `WidgetScreen` and `WidgetContainerScreen` can now be offset rather than always centered
- Added `Widget#right` and `#bottom`
- Fixed `ObjectBaseWidget#left` and `ObjectBaseContainerWidget#left` returning width instead of left

### SuperMartijn642's Core Library 1.1.24c
- Fixed items not always being added to creative search
- Fixed missing reference map warning

### SuperMartijn642's Core Library 1.1.24b
- Account for breaking changes in NeoForge 26.3.0.36-beta

### SuperMartijn642's Core Library 1.1.24a
- `TextComponents#block` now lets the block create the text component rather than using its translation key

## Update to Minecraft 26.3

### SuperMartijn642's Core Library 1.1.24b
- Added icon and banner images for new NeoForge 26.2.0.50-beta mod list

### SuperMartijn642's Core Library 1.1.24a
- Fixed `tag_populated` resource condition always failing on first resource reload

### SuperMartijn642's Core Library 1.1.24
- Fixed `CustomSlot` hover check area being 2 pixels too large

### SuperMartijn642's Core Library 1.1.23a
- Fixed code for adding items to creative groups scaling with #total items * #total groups, thus being extremely slow when there's many mods

### SuperMartijn642's Core Library 1.1.23
- Added `#getWidget` method for `WidgetScreen` and `WidgetContainerScreen`
- `Widget` backgrounds are now rendered earlier, in the same way as vanilla menu background, for improved mod compatibility
- Fixed multipart conditions not being flattened correctly in `BlockStateGenerator`

### SuperMartijn642's Core Library 1.1.22a
- Account for breaking changes in NeoForge 26.2.0.40-beta

### SuperMartijn642's Core Library 1.1.22
- Added support for vanilla z rotation in `BlockStateGenerator`
- Added support for material `force_translucent` property in `ModelGenerator`
- Fixed `ElementBuilder#shape` having one parameter as an int instead of float

### SuperMartijn642's Core Library 1.1.21b
- Fixed `ClientRegistrationHandler` item model overwrites not working due to accessing item components too early
- Completely bypass NeoForge's picture-in-picture rendering pool for ArbitraryPictureInPictureRenderer as it keeps breaking it

### SuperMartijn642's Core Library 1.1.21a
- Fixed crash on dedicated server when receiving a packet through `PacketChannel`

## Update to Minecraft 26.2

## Update to Minecraft 26.1

### SuperMartijn642's Core Library 1.1.21
- Fixed client not being updated when `BaseBlockEntity#writeClientData` returns empty tag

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

### SuperMartijn642's Core Library 1.1.18
- Initial release of SuperMartijn642's Core Library for Minecraft 1.21.11
