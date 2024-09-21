package it.bitrule.spinner.menu.category;

import cn.nukkit.inventory.InventoryType;
import it.bitrule.menuapi.object.inventory.InventoryMenu;
import it.bitrule.spinner.event.MarketSearchProductsEvent;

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

}