package it.bitrule.spinner.menu.category;

import cn.nukkit.inventory.InventoryType;
import cn.nukkit.item.ItemArrow;
import it.bitrule.menuapi.object.buttons.impl.BackButton;
import it.bitrule.menuapi.object.inventory.InventoryMenu;
import it.bitrule.spinner.Spinner;
import it.bitrule.spinner.category.Category;
import it.bitrule.spinner.event.MarketSearchCategoriesEvent;


public final class MarketCategoryLayoutEditorMenu extends InventoryMenu {

    public MarketCategoryLayoutEditorMenu() {
        super(InventoryType.DOUBLE_CHEST, Spinner.DEFAULT_TITLE);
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
            Spinner.adjustIntern(this);

            for (Category category : searchCategoriesEvent.getResults()) {
                this.addButton(new BackButton(
                        category.getSlot() != -1 ? category.getSlot() : Spinner.safeSlot(this, 10),
                        new ItemArrow(),
                        player -> {}
                ));
            }
        });
    }
}