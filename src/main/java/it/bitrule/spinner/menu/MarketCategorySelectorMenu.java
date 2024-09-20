package it.bitrule.spinner.menu;

import cn.nukkit.inventory.InventoryType;
import cn.nukkit.item.Item;
import cn.nukkit.item.enchantment.Enchantment;
import it.bitrule.menuapi.object.buttons.Button;
import it.bitrule.menuapi.object.inventory.InventoryMenu;
import it.bitrule.spinner.event.MarketSearchProductsEvent;
import lombok.NonNull;

public final class MarketCategorySelectorMenu extends InventoryMenu {

    public MarketCategorySelectorMenu() {
        super(InventoryType.DOUBLE_CHEST, "Black Market");
    }

    public void update() {
        MarketSearchProductsEvent ev = new MarketSearchProductsEvent();
        ev.call();

        this.refresh(() -> {
            // TODO: Fill with the item specified at config

            // TODO: Filter all products by category so only retrieve one product per category

        });
    }

    /**
     * Applies the adjustments to the inventory.
     * Both GUIs use the same adjustments.
     *
     * @param inventoryMenu the inventory to adjust
     */
    public static void adjustIntern(InventoryMenu inventoryMenu) {
        Item sorroundItem = Item.get(Item.STAINED_GLASS_PANE, 15);
        sorroundItem.setCustomName(" ");
        sorroundItem.addEnchantment(Enchantment.getEnchantment(Enchantment.ID_PROTECTION_ALL).setLevel(1));

        surroundInventory(inventoryMenu, sorroundItem);
    }

    /**
     * Adapts the slot to the next available slot.
     * @param inventoryMenu the inventory to adjust
     * @param expectedSlot the expected slot
     * @return the next available slot
     */
    public static int adaptSlot(@NonNull InventoryMenu inventoryMenu, int expectedSlot) {
        while (inventoryMenu.getButtonBySlot(expectedSlot) != null) {
            expectedSlot++;
        }

        return expectedSlot;
    }
}