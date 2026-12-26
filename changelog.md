### SuperMartijn642's Core Lib 1.1.30
- Fixed `AdvancementGenerator` not finding reward loot tables
- Fixed crash in `TextFieldWidget` when selection starts left of the visible text
- Fixed `FaceBuilder#emissivity` not having any effect in generated models
- Fixed tooltips in `WidgetScreen` and `WidgetContainerScreen` running off the edge of the screen
- Fixed energy amounts showing a box instead of a space in some languages

### SuperMartijn642's Core Lib 1.1.29
- Added `CustomBlockEntityRenderer#shouldRenderOffScreen` to let renderers draw when their block is out of view

### SuperMartijn642's Core Lib 1.1.28.1
- Fixed `CustomSlot` ignoring the room left on the cursor when picking up items

### SuperMartijn642's Core Lib 1.1.28
- Added `BaseBlock`, `BaseItem` and `BaseBlockItem` constructors which take the registry identifier
- `BaseBlock`, `BaseItem` and `BaseBlockItem` now put their registry id in their properties rather than a dummy id
- Fixed custom slots in `WidgetContainerScreen` ignoring their size and display settings
- Fixed outlines from `RenderUtils` not showing with Iris shader packs

### SuperMartijn642's Core Lib 1.1.27.1
- Fixed model overwrites not being applied with ModernFix's dynamic resources
- Fixed crash on startup with Meteor Client

### SuperMartijn642's Core Lib 1.1.27
- Fixed `Teleporter#includeMount` not leaving other passengers of the mount behind
- Fixed `Teleporter` not applying target yaw to non-player entities in the same dimension
- Fixed passengers getting dismounted by `Teleporter` when teleporting their vehicle fails
- Fixed model overwrites not being applied with ModernFix's dynamic resources on Fabric

### SuperMartijn642's Core Library 1.1.26b
- Added z-axis rotation option for variants in `BlockStateGenerator`
- Added block loaded check when handling `BlockEntityBasePacket`s

### SuperMartijn642's Core Library 1.1.26a
- Fixed `AdvancementGenerator` generating incorrect advancement background location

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
- Fixed error from `GuiGraphicsHelper#submitFeatures` when scissor area is empty
- Fixed `ScrollbarWidget` accepting scroll input when not focused
- Fixed `ArbitraryPictureInPictureRenderer` render state bounds calculation
- Fixed `ClientUtils#closeScreen` not closing screens without a container
- Fixed focused child widget state not being updated correctly when setting focus for `BaseWidget`
- Fixed line spacing for wrapped text in `GuiGraphicsHelper#submitText`

### SuperMartijn642's Core Library 1.1.25
- Main widget for `WidgetScreen` and `WidgetContainerScreen` can now be offset rather than always centered
- Added `Widget#right` and `#bottom`
- Fixed `ObjectBaseWidget#left` and `ObjectBaseContainerWidget#left` returning width instead of left

### SuperMartijn642's Core Library 1.1.24b
- `TextComponents#block` now lets the block create the text component rather than using its translation key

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

### SuperMartijn642's Core Library 1.1.22
- Fixed `ElementBuilder#shape` having one parameter as an int instead of float
- Fixed datagen not working when mods have their own `datagen` entrypoint and use `GeneratorRegistrationHandler`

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
- `RegistryEntryAcceptor` now only applies to mods that have core library as a dependency
- Fixed output from `BlockStateGenerator`, `ModelGenerator`, and `TagGenerator` not being consistent

### SuperMartijn642's Core Library 1.1.19a
- Fixed custom geometry renderer pooled by Fabric API's picture-in-picture render pool never getting cleared

### SuperMartijn642's Core Library 1.1.19
- Added additional properties to `BlockProperties` to match vanilla

### SuperMartijn642's Core Library 1.1.18f
- Fixed `Widget` screens using horizontal instead of vertical scrolling

### SuperMartijn642's Core Library 1.1.18e
- Fixed crash with Fabric API 0.131.0+1.21.8 when testing `tag_populated` resource condition

### SuperMartijn642's Core Library 1.1.18d
- Fixed custom rendering in guis not showing when Iris is installed

### SuperMartijn642's Core Library 1.1.18c
- Fixed vanilla tooltips being offset in `ContainerWidgetScreen`

### SuperMartijn642's Core Library 1.1.18b
- Added picture in picture renderer registration through `ClientRegistrationHandler`
- Added picture in picture state submission in `GuiGraphicsHelper`
- Added method to submit arbitrary rendering to `GuiGraphicsHelper`
- Fixed `GuiGraphicsHelper#submitTooltipForTopStratum` not using matrix stack transformations

### SuperMartijn642's Core Library 1.1.18a
- Fixed mixin failing outside of development environment

### SuperMartijn642's Core Library 1.1.18
- Initial release of SuperMartijn642's Core Library for Minecraft 1.21.7
