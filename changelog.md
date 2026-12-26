### SuperMartijn642's Core Lib 1.1.30
- Fixed `AdvancementGenerator` not finding reward loot tables
- Fixed load conditions from `AdvancementGenerator` being ignored
- Fixed crash in `TextFieldWidget` when selection starts left of the visible text
- Fixed `ModelGenerator$FaceBuilder#emissivity` not having any effect
- Fixed tooltips in `WidgetScreen` and `WidgetContainerScreen` running off the edge of the screen
- Fixed energy amounts showing a box instead of a space in some languages

### SuperMartijn642's Core Lib 1.1.29.1
- Fixed `StackedWidget` drawing an opaque black background

### SuperMartijn642's Core Lib 1.1.29
- Added `CustomBlockEntityRenderer#shouldRenderOffScreen` to let renderers draw when their block is out of view
- Added `CustomBlockEntityRenderer#getRenderBoundingBox` to set a renderer's render bounds

### SuperMartijn642's Core Lib 1.1.28.1
- Fixed `CustomSlot` ignoring the room left on the cursor when picking up items

### SuperMartijn642's Core Lib 1.1.28
- Fixed custom slots in `WidgetContainerScreen` ignoring their size and display settings

### SuperMartijn642's Core Lib 1.1.27
- Fixed `Teleporter#includeMount` not leaving other passengers of the mount behind
- Fixed `Teleporter` not applying target yaw to non-player entities in the same dimension
- Fixed passengers getting dismounted by `Teleporter` when teleporting their vehicle fails

### SuperMartijn642's Core Lib 1.1.26b
- Fixed `ScreenUtils#withScissor` ignoring model view stack translation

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

### SuperMartijn642's Core Library 1.1.24b
- Fixed items not always being added to creative search
- Fixed missing reference map warning

### SuperMartijn642's Core Library 1.1.24a
- `TextComponents#block` now lets the block create the text component rather than using its translation key

### SuperMartijn642's Core Library 1.1.24
- Fixed `CustomSlot` hover check area being 2 pixels too large

### SuperMartijn642's Core Library 1.1.23b
- Added workaround for guis not rendering correctly when ImmediatelyFast is present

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

### SuperMartijn642's Core Library 1.1.18b
- Fixed `Widget` screens using horizontal instead of vertical scrolling

### SuperMartijn642's Core Library 1.1.18a
- Fixed `BaseBlockItem#useOn` ignoring some parameters leading to issues when interacting with other mods

### SuperMartijn642's Core Library 1.1.18
- Fixed `TextFieldWidget` allowing one more character than the max length

### SuperMartijn642's Core Library 1.1.17i
- Added registry wrapper for criterion trigger types

### SuperMartijn642's Core Library 1.1.17h
- Fixed tag-dependent recipe conditions not working

### SuperMartijn642's Core Library 1.1.17g
- Fixed `RecipeGenerator` not applying resource conditions

### SuperMartijn642's Core Library 1.1.17f
- Fixed registry overrides not working

### SuperMartijn642's Core Library 1.1.17e
- Fixed `LootTableGenerator` errors with custom enchant functions

### SuperMartijn642's Core Library 1.1.17d
- Fixed `CommonUtils#getRegistryAccess` returning nothing when in a multiplayer world

### SuperMartijn642's Core Library 1.1.17c
- Fixed items not appearing in creative menu search tab

### SuperMartijn642's Core Library 1.1.17b
- Fixed custom model registration through `ClientRegistrationHandler`

### SuperMartijn642's Core Library 1.1.17a
- Fixed crash with NeoForge 21.0.102

### SuperMartijn642's Core Library 1.1.17
- Initial release of SuperMartijn642's Core Library for NeoForge 1.20.6
