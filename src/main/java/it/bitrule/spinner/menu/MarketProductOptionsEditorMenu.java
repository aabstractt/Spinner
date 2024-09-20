package it.bitrule.spinner.menu;

import cn.nukkit.inventory.InventoryType;
import cn.nukkit.item.Item;
import cn.nukkit.item.enchantment.Enchantment;
import it.bitrule.menuapi.object.inventory.InventoryMenu;
import it.bitrule.spinner.Spinner;
import it.bitrule.spinner.product.Product;
import it.bitrule.spinner.menu.options.OptionChooseItemTypeEditorButton;
import it.bitrule.spinner.menu.options.OptionChooseItemValueButton;
import it.bitrule.spinner.menu.options.OptionPriceEditorButton;
import it.bitrule.spuffer.SearchItemTypesEvent;
import lombok.NonNull;

public final class MarketProductOptionsEditorMenu extends InventoryMenu {

    public MarketProductOptionsEditorMenu() {
        super(InventoryType.DOUBLE_CHEST, MainMarketEditorMenu.DEFAULT_TITLE);
    }

    /**
     * Adjust the menu
     * This will refresh the menu and adjust the buttons accordingly
     * This will also add the buttons to edit the item type, value and price
     *
     * @param product the product to edit
     */
    public void adjustIntern(@NonNull Product product) {
        SearchItemTypesEvent event = new SearchItemTypesEvent();
        event.call();

        this.refresh(() -> {
            Item sorroundItem = Item.get(Item.STAINED_GLASS_PANE, 15);
            sorroundItem.setCustomName(" ");
            sorroundItem.addEnchantment(Enchantment.getEnchantment(Enchantment.ID_PROTECTION_ALL).setLevel(1));

            surroundInventory(this, sorroundItem);

            this.addButton(new OptionPriceEditorButton(Spinner.getSlotAtRow(2, 3)));

            this.addButton(new OptionChooseItemTypeEditorButton(
                    product.getUniqueId(),
                    product.getTracker(),
                    event.getResults(),
                    Spinner.getSlotAtRow(2, 5)
            ));
            this.addButton(new OptionChooseItemValueButton(
                    product.getUniqueId(),
                    product.getTracker(),
                    Spinner.getSlotAtRow(3, 4)
            ));
        });
    }

    /**
     * Creates an empty product options editor menu
     * @param product the product to edit
     * @return the empty product options editor menu
     */
    public static @NonNull MarketProductOptionsEditorMenu empty(@NonNull Product product) {
        MarketProductOptionsEditorMenu menu = new MarketProductOptionsEditorMenu();
        menu.adjustIntern(product);

        return menu;
    }
}