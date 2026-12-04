package com.supermartijn642.core.gui;

import com.mojang.blaze3d.platform.cursor.CursorType;
import com.supermartijn642.core.ClientUtils;
import com.supermartijn642.core.CoreLib;
import com.supermartijn642.core.TextComponents;
import com.supermartijn642.core.gui.widget.ContainerWidget;
import com.supermartijn642.core.gui.widget.MutableWidgetRenderContext;
import com.supermartijn642.core.gui.widget.Widget;
import dev.architectury.event.events.client.ClientGuiEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.inventory.SlotGroup;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Created 14/07/2022 by SuperMartijn642
 */
public class WidgetContainerScreen<T extends Widget, X extends BaseContainer> extends AbstractContainerScreen<X> {

    public static <T extends Widget, X extends BaseContainer> WidgetContainerScreen<T,X> of(T widget, X container, boolean drawSlots, boolean isPauseScreen){
        return new WidgetContainerScreen<>(widget, container, drawSlots, isPauseScreen);
    }

    public static <T extends Widget, X extends BaseContainer> WidgetContainerScreen<T,X> of(T widget, X container, boolean drawSlots){
        return new WidgetContainerScreen<>(widget, container, drawSlots);
    }

    private final MutableWidgetRenderContext widgetRenderContext = MutableWidgetRenderContext.create(this::getWidgetX, this::getWidgetY);
    protected final X container;
    protected final T widget;
    private boolean initialized = false;
    private final boolean drawSlots;
    private final boolean isPauseScreen;
    private boolean dragging = false;
    private List<SlotWidget> slotWidgets = List.of();

    public WidgetContainerScreen(T widget, X container, boolean drawSlots, boolean isPauseScreen){
        super(container, container.player.getInventory(), TextComponents.empty().get());
        this.widget = widget;
        this.container = container;
        this.drawSlots = drawSlots;
        this.isPauseScreen = isPauseScreen;
    }

    public WidgetContainerScreen(T widget, X container, boolean drawSlots){
        this(widget, container, drawSlots, false);
    }

    public T getWidget(){
        return this.widget;
    }

    private int getWidgetX(){
        return (this.width - this.widget.width()) / 2 + this.widget.left();
    }

    private int getWidgetY(){
        return (this.height - this.widget.height()) / 2 + this.widget.top();
    }

    @Override
    public void init(){
        if(!this.initialized){
            if(this.widget instanceof ContainerWidget<?>)
                //noinspection unchecked,rawtypes
                ((ContainerWidget)this.widget).initialize(this.container);
            else
                this.widget.initialize();
            this.initialized = true;
        }

        this.imageWidth = this.widget.width();
        this.imageHeight = this.widget.height();
        super.init();
        this.leftPos = this.getWidgetX();
        this.topPos = this.getWidgetY();
        this.updateSlotWidgetPositions();
    }

    @Override
    public void onClose(){
        this.widget.discard();
        super.onClose();
    }

    @Override
    protected void containerTick(){
        this.widget.update();
    }

    @Override
    protected void updateSlotWidgets(){
        List<SlotWidget> widgets = new ArrayList<>(this.container.slots.size());
        List<SlotWidget> ungroupedWidgets = new ArrayList<>(this.container.slots.size());
        Map<CustomSlotGroup,List<SlotWidget>> groupedWidgets = new LinkedHashMap<>();
        for(Slot slot : this.container.slots){
            SlotWidget widget;
            if(slot instanceof CustomSlot)
                widget = new CustomSlotWidget(slot, this.minecraft, this.imageWidth, this.leftPos, this.topPos);
            else
                widget = new SlotWidget(slot, this.minecraft, this.imageWidth, this.leftPos, this.topPos, SlotWidget.defaultTooltip(this.minecraft));
            widgets.add(widget);
            CustomSlotGroup group = slot instanceof CustomSlot customSlot ? customSlot.getGroup() : null;
            if(group == null)
                ungroupedWidgets.add(widget);
            else
                groupedWidgets.computeIfAbsent(group, g -> new ArrayList<>()).add(widget);
        }
        this.slotWidgets = widgets;
        // Vanilla groups the slots without a custom group by their section, and removes the previous groups
        this.setSlotWidgets(ungroupedWidgets);
        // Add a slot group for each custom group
        groupedWidgets.forEach((customGroup, groupWidgets) -> {
            SlotGroup group = this.addWidget(new SlotGroup(customGroup.getName(), groupWidgets));
            group.setTabOrderGroup(customGroup.getTabOrder());
            this.slotGroups.add(group);
        });
    }

    /**
     * Moves the slot widgets along with their slots, as slots may be moved after the screen is initialized
     */
    private void updateSlotWidgetPositions(){
        boolean changed = false;
        for(SlotWidget widget : this.slotWidgets){
            Slot slot = widget.slot();
            if(widget.getX() != slot.x + this.leftPos - 1 || widget.getY() != slot.y + this.topPos - 1){
                widget.setPosition(slot.x + this.leftPos - 1, slot.y + this.topPos - 1);
                changed = true;
            }
        }
        if(changed)
            this.updateScreenPositions();
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics){
        super.extractBackground(guiGraphics);
        int mouseX = guiGraphics.mouseX(), mouseY = guiGraphics.mouseY();
        float partialTicks = guiGraphics.partialTicks();

        this.widgetRenderContext.update(guiGraphics, partialTicks, this.font, this.minecraft, this.width, this.height);
        GuiGraphicsHelper helper = GuiGraphicsHelper.of(guiGraphics);

        // Call Architectury's client events
        if(CoreLib.isArchitecturyLoaded)
            ClientGuiEvent.RENDER_CONTAINER_BACKGROUND.invoker().render(this, guiGraphics, mouseX, mouseY, partialTicks);

        int offsetX = this.getWidgetX(), offsetY = this.getWidgetY();
        int offsetMouseX = mouseX - offsetX;
        int offsetMouseY = mouseY - offsetY;

        guiGraphics.pose().pushMatrix();
        guiGraphics.pose().translate(offsetX, offsetY);

        // Update whether the widget is focused
        if(!this.dragging)
            this.widget.setFocused(offsetMouseX >= 0 && offsetMouseX < this.widget.width() && offsetMouseY >= 0 && offsetMouseY < this.widget.height());

        // Update cursor
        CursorType curser = this.widget.curser(offsetMouseX, offsetMouseY);
        if(curser != null)
            guiGraphics.requestCursor(curser);

        // Render the widget background
        this.widget.renderBackground(this.widgetRenderContext, helper, offsetMouseX, offsetMouseY);

        if(this.drawSlots){
            for(Slot slot : this.container.slots){
                if(!slot.isActive())
                    continue;
                if(slot instanceof CustomSlot customSlot){
                    if(customSlot.showBackground())
                        helper.submitDefaultSlot(slot.x - 1, slot.y - 1, customSlot.getWidth(), customSlot.getHeight());
                }else
                    helper.submitDefaultSlot(slot.x - 1, slot.y - 1);
            }
        }

        guiGraphics.pose().popMatrix();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics){
        int mouseX = guiGraphics.mouseX(), mouseY = guiGraphics.mouseY();
        float partialTicks = guiGraphics.partialTicks();
        this.widgetRenderContext.update(guiGraphics, partialTicks, this.font, this.minecraft, this.width, this.height);
        GuiGraphicsHelper helper = GuiGraphicsHelper.of(guiGraphics);

        int offsetX = this.getWidgetX(), offsetY = this.getWidgetY();
        int offsetMouseX = mouseX - offsetX;
        int offsetMouseY = mouseY - offsetY;

        guiGraphics.pose().pushMatrix();
        guiGraphics.pose().translate(offsetX, offsetY);

        // Render the widget
        this.widget.render(this.widgetRenderContext, helper, offsetMouseX, offsetMouseY);

        guiGraphics.pose().popMatrix();

        // Render the slots, slot widgets use absolute coordinates
        this.updateSlotWidgetPositions();
        this.extractSlots(guiGraphics);

        guiGraphics.pose().pushMatrix();
        guiGraphics.pose().translate(offsetX, offsetY);

        // Render the widget's foreground
        this.widget.renderForeground(this.widgetRenderContext, helper, offsetMouseX, offsetMouseY);

        guiGraphics.pose().popMatrix();

        // Call Architectury's client events
        if(CoreLib.isArchitecturyLoaded)
            ClientGuiEvent.RENDER_CONTAINER_FOREGROUND.invoker().render(this, guiGraphics, mouseX, mouseY, partialTicks);

        this.extractCarriedItem(guiGraphics);

        guiGraphics.pose().pushMatrix();
        guiGraphics.pose().translate(offsetX, offsetY);

        // Render the widget's overlay
        this.widget.renderOverlay(this.widgetRenderContext, helper, offsetMouseX, offsetMouseY);
        // Render the widget's tooltips
        this.widget.renderTooltips(this.widgetRenderContext, helper, offsetMouseX, offsetMouseY);

        guiGraphics.pose().popMatrix();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean isDoubleClick){
        this.dragging = true;
        int mouseX = (int)event.x() - this.getWidgetX();
        int mouseY = (int)event.y() - this.getWidgetY();
        return this.widget.mousePressed(mouseX, mouseY, event.buttonInfo(), isDoubleClick, false) || super.mouseClicked(event, isDoubleClick);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event){
        this.dragging = false;
        int mouseX = (int)event.x() - this.getWidgetX();
        int mouseY = (int)event.y() - this.getWidgetY();
        return this.widget.mouseReleased(mouseX, mouseY, event.buttonInfo(), false) || super.mouseReleased(event);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY){
        int mouseX = (int)event.x() - this.getWidgetX();
        int mouseY = (int)event.y() - this.getWidgetY();
        return this.widget.mouseDragged(mouseX, mouseY, event.buttonInfo(), deltaX, deltaY, false) || super.mouseDragged(event, deltaX, deltaY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount){
        int offsetMouseX = (int)mouseX - this.getWidgetX();
        int offsetMouseY = (int)mouseY - this.getWidgetY();
        return this.widget.mouseScrolled(offsetMouseX, offsetMouseY, verticalAmount, false) || super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean keyPressed(KeyEvent event){
        if(this.widget.keyPressed(event, false))
            return true;

        if(ClientUtils.getMinecraft().options.keyInventory.matches(event)){
            this.onClose();
            return true;
        }

        return super.keyPressed(event);
    }

    @Override
    public boolean keyReleased(KeyEvent event){
        return this.widget.keyReleased(event, false) || super.keyReleased(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event){
        return this.widget.charTyped((char)event.codepoint(), false) || super.charTyped(event);
    }

    @Override
    public boolean isPauseScreen(){
        return this.isPauseScreen;
    }

    @Override
    public Component getNarrationMessage(){
        Component message = this.widget.getNarrationMessage();
        return message == null ? TextComponents.empty().get() : message;
    }

    /**
     * The widget draws its own title, so the screen's title stays empty. Vanilla names the group of
     * {@link Slot.Section#CONTAINER} slots after the screen's title, so return the widget's narration message here.
     */
    @Override
    public Component getTitle(){
        // Object widgets need the container from initialization to find their object
        return this.initialized ? this.getNarrationMessage() : super.getTitle();
    }

    private static class CustomSlotWidget extends SlotWidget {

        private final CustomSlot customSlot;
        private boolean extractingItem = false;

        public CustomSlotWidget(Slot slot, Minecraft minecraft, int containerWidth, int leftPos, int topPos){
            super(slot, minecraft, containerWidth, leftPos, topPos, SlotWidget.defaultTooltip(minecraft));
            this.customSlot = (CustomSlot)slot;
            this.setSize(this.customSlot.getWidth(), this.customSlot.getHeight());
        }

        @Override
        protected void extractWidgetRenderState(GuiGraphicsExtractor graphics){
            if(!this.slot().isActive())
                return;

            if(this.customSlot.showHighlight())
                this.extractSlotHighlight(graphics, SLOT_HIGHLIGHT_BACK_SPRITE);
            if(this.customSlot.showItem()){
                float scale = Math.min(this.width / 18f, this.height / 18f);
                graphics.pose().pushMatrix();
                if(this.customSlot.scaleItemToSize() && scale != 1){
                    int itemX = this.getX() + 1, itemY = this.getY() + 1;
                    graphics.pose().translate(itemX, itemY);
                    graphics.pose().scale(scale);
                    graphics.pose().translate(-itemX, -itemY);
                }else
                    graphics.pose().translate((this.width - 18) / 2f, (this.height - 18) / 2f);
                this.extractingItem = true;
                super.extractWidgetRenderState(graphics);
                this.extractingItem = false;
                graphics.pose().popMatrix();
            }
            this.extractSlotHighlight(graphics, SLOT_HIGHLIGHT_FRONT_SPRITE);
        }

        @Override
        protected void extractSlotHighlight(GuiGraphicsExtractor graphics, Identifier highlightSprite){
            if(this.extractingItem)
                return;
            boolean keyboardFocused = this.isFocused() && this.minecraft.getLastInputType().isKeyboard();
            if(keyboardFocused || this.isHovered() && this.slot().isHighlightable())
                graphics.blitSprite(GuiPipeline.TEXTURED, highlightSprite, this.getX() - 3, this.getY() - 3, this.width + 6, this.height + 6);
        }
    }
}
