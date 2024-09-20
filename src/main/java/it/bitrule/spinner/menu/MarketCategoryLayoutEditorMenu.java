package it.bitrule.spinner.menu;

import cn.nukkit.inventory.InventoryType;
import cn.nukkit.item.ItemArrow;
import it.bitrule.menuapi.object.buttons.impl.BackButton;
import it.bitrule.menuapi.object.inventory.InventoryMenu;
import it.bitrule.spinner.event.MarketSearchCategoriesEvent;

import java.util.Map;

public final class MarketCategoryLayoutEditorMenu extends InventoryMenu {

    public MarketCategoryLayoutEditorMenu() {
        super(InventoryType.DOUBLE_CHEST, MainMarketEditorMenu.DEFAULT_TITLE);
    }

    /**
     * Adjust the menu
     * This will refresh the menu and adjust the buttons accordingly
     * This will also call the MarketSearchCategoriesEvent
     * to get the latest categories
     * This will also add the back button
     */
    public void adjustIntern() {
        MarketSearchCategoriesEvent searchCategoriesEvent = new MarketSearchCategoriesEvent();
        searchCategoriesEvent.call();

        this.refresh(() -> {
            MarketCategorySelectorMenu.adjustIntern(this);

            int slot = 10;
            for (Map.Entry<String, Integer> entry : searchCategoriesEvent.getResults().entrySet()) {
                if (entry.getValue() != -1) slot = entry.getValue();

                slot = MarketCategorySelectorMenu.adaptSlot(this, slot);

                this.addButton(new BackButton(slot, new ItemArrow(), player -> {}));
            }
        });
    }
}