package com.supermartijn642.core.gui;

import net.minecraft.network.chat.Component;

/**
 * A named group of slots in a {@link WidgetContainerScreen}. Keyboard inventory control moves between groups with Tab,
 * in the order of their tab order, and within a group with the arrow keys. Narration reads the group's name.
 * <p>
 * Slots join a group through {@link CustomSlot.Builder#group(CustomSlotGroup)}; all slots given the same instance form one
 * group. Slots without a group are grouped by their {@link net.minecraft.world.inventory.Slot.Section} as in vanilla.
 * <p>
 * Created 04/12/2026 by SuperMartijn642
 */
public final class CustomSlotGroup {

    /**
     * The tab orders vanilla gives its slot groups, see {@code AbstractContainerScreen}.
     */
    public static final int TAB_ORDER_RECIPE_BOOK = 0;
    public static final int TAB_ORDER_EQUIPMENT = 1;
    public static final int TAB_ORDER_CONTAINER = 2;
    public static final int TAB_ORDER_BEFORE_INPUT = 3;
    public static final int TAB_ORDER_INPUT = 4;
    public static final int TAB_ORDER_SECOND_INPUT = 5;
    public static final int TAB_ORDER_FUEL = 6;
    public static final int TAB_ORDER_BETWEEN_INPUT_OUTPUT = 7;
    public static final int TAB_ORDER_RESULT = 8;
    public static final int TAB_ORDER_AFTER_RESULT = 9;
    public static final int TAB_ORDER_INVENTORY = 10;
    public static final int TAB_ORDER_HOTBAR = 11;

    /**
     * Creates a new slot group.
     * @param name     the name narration reads for the group
     * @param tabOrder the group's position in the Tab order, see the {@code TAB_ORDER_*} constants
     */
    public static CustomSlotGroup create(Component name, int tabOrder){
        return new CustomSlotGroup(name, tabOrder);
    }

    private final Component name;
    private final int tabOrder;

    private CustomSlotGroup(Component name, int tabOrder){
        if(name == null)
            throw new IllegalArgumentException("Slot group name must not be null!");
        this.name = name;
        this.tabOrder = tabOrder;
    }

    public Component getName(){
        return this.name;
    }

    public int getTabOrder(){
        return this.tabOrder;
    }
}
