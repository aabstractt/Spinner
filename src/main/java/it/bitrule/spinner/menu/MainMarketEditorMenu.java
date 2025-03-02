package it.bitrule.spinner.menu;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.inventory.HumanInventory;
import cn.nukkit.inventory.fake.FakeInventoryType;
import it.bitrule.cyrus.server.event.inventory.InventoryClickEvent;
import it.bitrule.menuapi.object.inventory.InventoryClickable;
import it.bitrule.menuapi.object.inventory.InventoryClosable;
import it.bitrule.menuapi.object.inventory.InventoryMenu;
import it.bitrule.menuapi.object.viewer.MenuViewer;
import it.bitrule.spinner.Spinner;
import it.bitrule.spinner.category.Category;
import it.bitrule.spinner.event.MarketCreateProductEvent;
import it.bitrule.spinner.event.MarketSearchCategoriesEvent;
import it.bitrule.spinner.event.MarketSearchProductsEvent;
import it.bitrule.spinner.menu.product.button.*;
import it.bitrule.spinner.menu.product.button.options.OptionChooseCategoryButton;
import it.bitrule.spinner.menu.product.button.options.OptionChooseItemTypeButton;
import it.bitrule.spinner.product.Product;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class MainMarketEditorMenu extends InventoryMenu implements InventoryClickable, InventoryClosable {

    public MainMarketEditorMenu() {
        super(FakeInventoryType.DOUBLE_CHEST, Spinner.DEFAULT_TITLE);
    }

    /**
     * Adjust the menu
     * This will refresh the menu and adjust the buttons accordingly
     * This will also call the MarketSearchProductsEvent and MarketSearchCategoriesEvent
     * to get the latest products and categories
     * This will also add the buttons to create a new category and edit the layout
     */
    public void adjustIntern(@Nullable String categoryName) {
        MarketSearchProductsEvent searchProductsEvent = new MarketSearchProductsEvent();
        Server.getInstance().getPluginManager().callEvent(searchProductsEvent);

        MarketSearchCategoriesEvent searchCategoriesEvent = new MarketSearchCategoriesEvent();
        Server.getInstance().getPluginManager().callEvent(searchCategoriesEvent);

        List<String> categoriesName = searchCategoriesEvent.getResults().stream()
                .map(Category::getName)
                .toList();

        this.refresh(() -> {
//            Spinner.adjustIntern(this);

            this.addButton(new MarketEditProductLayoutButton(
                    categoriesName,
                    3
            ));
            this.addButton(new MarketEditCategoriesButton(4));
            this.addButton(new MarketEditCategoriesLayoutButton(5));

            this.addButton(new FilterProductsButton(
                    categoriesName,
                    Spinner.getSlotAtRow(5, 4)
            ));

            for (Product product : searchProductsEvent.getResults()) {
                String productCategory = product.getProductOptions().getCategory();
                if (productCategory != null && categoryName != null && !productCategory.equals(categoryName)) continue;

                this.addButton(new MarketProductEditorButton(
                        product.getUniqueId(),
                        categoriesName,
                        product.toNukkitItem(),
                        product.getProductOptions().getCost(),
                        Spinner.safeSlot(this, 9)
                ));
            }
        });
    }

    @Override
    public void onInventoryClickEvent(@NonNull InventoryClickEvent ev) {
        if (!ev.getClick().isShiftClick()) return;
        if (!(ev.getSourceInventory() instanceof HumanInventory)) return;

        MarketCreateProductEvent event = new MarketCreateProductEvent(ev.getPlayer(), ev.getSourceItem());
        Server.getInstance().getPluginManager().callEvent(event);

        this.adjustIntern(null);
    }

    @Override
    public void onClose(@NonNull Player source, @NonNull MenuViewer viewer, boolean literal) {
        MarketEditProductLayoutButton.TYPE_SELECTION.remove(source.getLoginChainData().getXUID());
        OptionChooseItemTypeButton.TYPE_SELECTION.remove(source.getLoginChainData().getXUID());
        OptionChooseCategoryButton.TYPE_SELECTION.remove(source.getLoginChainData().getXUID());
        FilterProductsButton.TYPE_SELECTION.remove(source.getLoginChainData().getXUID());
    }
}