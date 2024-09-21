package it.bitrule.spinner.menu;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.inventory.InventoryType;
import cn.nukkit.inventory.PlayerInventory;
import it.bitrule.cyrus.server.event.inventory.InventoryClickEvent;
import it.bitrule.menuapi.object.inventory.InventoryClickable;
import it.bitrule.menuapi.object.inventory.InventoryClosable;
import it.bitrule.menuapi.object.inventory.InventoryMenu;
import it.bitrule.menuapi.object.viewer.MenuViewer;
import it.bitrule.spinner.event.MarketCreateProductEvent;
import it.bitrule.spinner.event.MarketSearchCategoriesEvent;
import it.bitrule.spinner.event.MarketSearchProductsEvent;
import it.bitrule.spinner.menu.button.MarketCreateCategoryButton;
import it.bitrule.spinner.menu.button.MarketEditCategoriesLayoutButton;
import it.bitrule.spinner.menu.button.MarketEditLayoutButton;
import it.bitrule.spinner.menu.options.OptionChooseCategoryButton;
import it.bitrule.spinner.menu.options.OptionChooseItemTypeButton;
import it.bitrule.spinner.product.Product;
import it.bitrule.spinner.menu.button.MarketItemEditorButton;
import lombok.NonNull;

import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicInteger;

public final class MainMarketEditorMenu extends InventoryMenu implements InventoryClickable, InventoryClosable {

    public final static @NonNull String DEFAULT_TITLE = "Black Market (Editor)";

    public MainMarketEditorMenu() {
        super(InventoryType.DOUBLE_CHEST, DEFAULT_TITLE);
    }

    /**
     * Adjust the menu
     * This will refresh the menu and adjust the buttons accordingly
     * This will also call the MarketSearchProductsEvent and MarketSearchCategoriesEvent
     * to get the latest products and categories
     * This will also add the buttons to create a new category and edit the layout
     */
    public void adjustIntern() {
        MarketSearchProductsEvent searchProductsEvent = new MarketSearchProductsEvent();
        searchProductsEvent.call();

        MarketSearchCategoriesEvent searchCategoriesEvent = new MarketSearchCategoriesEvent();
        searchCategoriesEvent.call();

        this.refresh(() -> {
            MarketCategorySelectorMenu.adjustIntern(this);

            this.addButton(new MarketEditCategoriesLayoutButton(3));
            this.addButton(new MarketCreateCategoryButton(4));
            this.addButton(new MarketEditLayoutButton(new ArrayList<>(searchCategoriesEvent.getResults().keySet()), 5));

            AtomicInteger slotCounter = new AtomicInteger(0);
            for (Product product : searchProductsEvent.getResults()) {
                int sourceSlot = product.getProductOptions().getSlot();
                if (sourceSlot != -1) slotCounter.set(sourceSlot);

                slotCounter.set(MarketCategorySelectorMenu.adaptSlot(this, slotCounter.get()));

                this.addButton(new MarketItemEditorButton(
                        product.getUniqueId(),
                        product.toNukkitItem(),
                        slotCounter.getAndIncrement()
                ));
            }
        });
    }

    @Override
    public void onInventoryClickEvent(@NonNull InventoryClickEvent ev) {
        if (!ev.getClick().isShiftClick()) return;
        if (!(ev.getSourceInventory() instanceof PlayerInventory)) return;

        MarketCreateProductEvent event = new MarketCreateProductEvent(ev.getPlayer(), ev.getSourceItem());
        Server.getInstance().getPluginManager().callEvent(event);

        this.adjustIntern();
    }

    @Override
    public void onClose(@NonNull Player source, @NonNull MenuViewer viewer, boolean literal) {
        OptionChooseItemTypeButton.TYPE_SELECTION.remove(source.getLoginChainData().getXUID());
        OptionChooseCategoryButton.TYPE_SELECTION.remove(source.getLoginChainData().getXUID());
        MarketEditLayoutButton.TYPE_SELECTION.remove(source.getLoginChainData().getXUID());
    }
}