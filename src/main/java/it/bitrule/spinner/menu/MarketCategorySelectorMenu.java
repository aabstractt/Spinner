package it.bitrule.spinner.menu;

import cn.nukkit.inventory.InventoryType;
import it.bitrule.menuapi.object.inventory.InventoryMenu;
import it.bitrule.spinner.event.MarketRetrieveProductsEvent;

public final class MarketCategorySelectorMenu extends InventoryMenu {

    public MarketCategorySelectorMenu() {
        super(InventoryType.DOUBLE_CHEST, "Black Market");
    }

    public void update() {
        MarketRetrieveProductsEvent ev = new MarketRetrieveProductsEvent();
        ev.call();

        this.refresh(() -> {
            // TODO: Fill with the item specified at config

            // TODO: Filter all products by category so only retrieve one product per category

        });
    }
}