package com.supermartijn642.core.gui;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.supermartijn642.core.ClientUtils;
import com.supermartijn642.core.TextComponents;
import com.supermartijn642.core.gui.widget.ContainerWidget;
import com.supermartijn642.core.gui.widget.Widget;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.ContainerScreenEvent;
import net.minecraftforge.common.MinecraftForge;

/**
 * Created 14/07/2022 by SuperMartijn642
 */
public class WidgetContainerScreen<T extends Widget, X extends BaseContainer> extends AbstractContainerScreen<X> {

    private static final ResourceLocation SLOT_TEXTURE = new ResourceLocation("supermartijn642corelib", "textures/gui/slot.png");

    public static <T extends Widget, X extends BaseContainer> WidgetContainerScreen<T,X> of(T widget, X container, boolean drawSlots, boolean isPauseScreen){
        return new WidgetContainerScreen<>(widget, container, drawSlots, isPauseScreen);
    }

    public static <T extends Widget, X extends BaseContainer> WidgetContainerScreen<T,X> of(T widget, X container, boolean drawSlots){
        return new WidgetContainerScreen<>(widget, container, drawSlots);
    }

    protected final X container;
    protected final T widget;
    private boolean initialized = false;
    private final boolean drawSlots;
    private final boolean isPauseScreen;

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
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTicks){
        this.renderBackground(poseStack);

        int offsetX = this.getWidgetX(), offsetY = this.getWidgetY();
        int offsetMouseX = mouseX - offsetX;
        int offsetMouseY = mouseY - offsetY;

        RenderSystem.getModelViewStack().pushPose();
        RenderSystem.getModelViewStack().translate(offsetX, offsetY, 0);
        RenderSystem.applyModelViewMatrix();
        RenderSystem.disableDepthTest();

        // Update whether the widget is focused
        this.widget.setFocused(offsetMouseX >= 0 && offsetMouseX < this.widget.width() && offsetMouseY >= 0 && offsetMouseY < this.widget.height());

        // Update cursor
        CursorType curser = this.widget.curser(offsetMouseX, offsetMouseY);
        if(curser != null)
            ScreenUtils.requestCursor(curser);

        // Render the widget background
        this.widget.renderBackground(poseStack, offsetMouseX, offsetMouseY);

        if(this.drawSlots){
            for(Slot slot : this.container.slots){
                if(!slot.isActive())
                    continue;
                CustomSlot customSlot = CustomSlotImpl.fromSlot(slot);
                if(customSlot != null){
                    if(customSlot.showBackground()){
                        ScreenUtils.bindTexture(SLOT_TEXTURE);
                        ScreenUtils.drawTexture(poseStack, slot.x - 1, slot.y - 1, customSlot.getWidth(), customSlot.getHeight());
                    }
                }else{
                    ScreenUtils.bindTexture(SLOT_TEXTURE);
                    ScreenUtils.drawTexture(poseStack, slot.x - 1, slot.y - 1, 18, 18);
                }
            }
        }

        RenderSystem.getModelViewStack().popPose();
        RenderSystem.applyModelViewMatrix();

        MinecraftForge.EVENT_BUS.post(new ContainerScreenEvent.Render.Background(this, poseStack, mouseX, mouseY));

        RenderSystem.getModelViewStack().pushPose();
        RenderSystem.getModelViewStack().translate(offsetX, offsetY, 0);
        RenderSystem.applyModelViewMatrix();

        // Render the widget
        this.widget.render(poseStack, offsetMouseX, offsetMouseY);

        this.hoveredSlot = null;
        for(Slot slot : this.container.slots){
            if(!slot.isActive())
                continue;

            CustomSlot customSlot = CustomSlotImpl.fromSlot(slot);
            if(customSlot != null){
                // Custom slot
                int slotWidth = customSlot.getWidth();
                int slotHeight = customSlot.getHeight();
                if(customSlot.showItem()){
                    float scale = Math.min(slotWidth / 18f, slotHeight / 18f);

                    RenderSystem.getModelViewStack().pushPose();
                    if(customSlot.scaleItemToSize() && scale != 1){
                        RenderSystem.getModelViewStack().translate(slot.x, slot.y, 0);
                        RenderSystem.getModelViewStack().scale(scale, scale, 1);
                        RenderSystem.getModelViewStack().translate(-slot.x, -slot.y, 0);
                        RenderSystem.applyModelViewMatrix();
                        this.renderSlot(poseStack, slot);
                    }else{
                        RenderSystem.getModelViewStack().translate((customSlot.getWidth() - 18) / 2f, (customSlot.getHeight() - 18) / 2f, 0);
                        RenderSystem.applyModelViewMatrix();
                        this.renderSlot(poseStack, slot);
                    }
                    RenderSystem.getModelViewStack().popPose();
                    RenderSystem.applyModelViewMatrix();
                }
                if(this.isHovering(slot.x, slot.y, slotWidth - 2, slotHeight - 2, mouseX, mouseY) && customSlot.showHighlight()){
                    this.hoveredSlot = slot;
                    int slotColor = this.getSlotColor(0);
                    RenderSystem.disableDepthTest();
                    RenderSystem.colorMask(true, true, true, false);
                    fillGradient(poseStack, slot.x, slot.y, slot.x + slotWidth - 2, slot.y + slotHeight - 2, slotColor, slotColor, this.getBlitOffset());
                    RenderSystem.colorMask(true, true, true, true);
                    RenderSystem.enableDepthTest();
                }
            }else{
                // Regular slot
                this.renderSlot(poseStack, slot);
                if(this.isHovering(slot.x, slot.y, 16, 16, mouseX, mouseY)){
                    this.hoveredSlot = slot;
                    renderSlotHighlight(poseStack, slot.x, slot.y, this.getBlitOffset(), this.getSlotColor(0));
                }
            }
        }

        // Render the widget's foreground
        this.widget.renderForeground(poseStack, offsetMouseX, offsetMouseY);

        RenderSystem.getModelViewStack().popPose();
        RenderSystem.applyModelViewMatrix();

        this.renderTooltip(poseStack, mouseX, mouseY);

        RenderSystem.getModelViewStack().pushPose();
        RenderSystem.getModelViewStack().translate(offsetX, offsetY, 0);
        RenderSystem.applyModelViewMatrix();

        MinecraftForge.EVENT_BUS.post(new ContainerScreenEvent.Render.Foreground(this, poseStack, mouseX, mouseY));

        ItemStack cursorStack = this.draggingItem.isEmpty() ? this.menu.getCarried() : this.draggingItem;
        if(!cursorStack.isEmpty()){
            int offset = this.draggingItem.isEmpty() ? 8 : 16;
            String s = null;
            if(!this.draggingItem.isEmpty() && this.isSplittingStack){
                cursorStack = cursorStack.copy();
                cursorStack.setCount(Mth.ceil(cursorStack.getCount() / 2f));
            }else if(this.isQuickCrafting && this.quickCraftSlots.size() > 1){
                cursorStack = cursorStack.copy();
                cursorStack.setCount(this.quickCraftingRemainder);
                if(cursorStack.isEmpty())
                    s = ChatFormatting.YELLOW + "0";
            }

            this.renderFloatingItem(cursorStack, offsetMouseX - 8, offsetMouseY - offset, s);
        }

        if(!this.snapbackItem.isEmpty()){
            float f = (float)(Util.getMillis() - this.snapbackTime) / 100.0F;
            if(f >= 1.0F){
                f = 1.0F;
                this.snapbackItem = ItemStack.EMPTY;
            }

            int j2 = this.snapbackEnd.x - this.snapbackStartX;
            int k2 = this.snapbackEnd.y - this.snapbackStartY;
            int j1 = this.snapbackStartX + (int)(j2 * f);
            int k1 = this.snapbackStartY + (int)(k2 * f);
            this.renderFloatingItem(this.snapbackItem, j1, k1, null);
        }

        // Render the widget's overlay
        this.widget.renderOverlay(poseStack, offsetMouseX, offsetMouseY);
        // Render the widget's tooltips
        this.widget.renderTooltips(poseStack, offsetMouseX, offsetMouseY);

        RenderSystem.getModelViewStack().popPose();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.enableDepthTest();
    }

    @Override
    protected void renderBg(PoseStack poseStack, float partialTicks, int mouseX, int mouseY){
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button){
        return this.widget.mousePressed((int)mouseX - this.getWidgetX(), (int)mouseY - this.getWidgetY(), button, false)
            || super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button){
        return this.widget.mouseReleased((int)mouseX - this.getWidgetX(), (int)mouseY - this.getWidgetY(), button, false)
            || super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount){
        return this.widget.mouseScrolled((int)mouseX - this.getWidgetX(), (int)mouseY - this.getWidgetY(), amount, false)
            || super.mouseScrolled(mouseX, mouseY, amount);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers){
        if(this.widget.keyPressed(keyCode, false))
            return true;

        InputConstants.Key key = InputConstants.getKey(keyCode, scanCode);
        if(ClientUtils.getMinecraft().options.keyInventory.isActiveAndMatches(key)){
            this.onClose();
            return true;
        }

        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers){
        return this.widget.keyReleased(keyCode, false) || super.keyReleased(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char character, int modifiers){
        return this.widget.charTyped(character, false) || super.charTyped(character, modifiers);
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
}
