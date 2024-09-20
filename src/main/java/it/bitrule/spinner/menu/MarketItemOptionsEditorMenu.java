package it.bitrule.spinner.menu;

import cn.nukkit.inventory.InventoryType;
import cn.nukkit.item.Item;
import cn.nukkit.item.enchantment.Enchantment;
import it.bitrule.menuapi.object.inventory.InventoryMenu;
import it.bitrule.spinner.Spinner;
import it.bitrule.spinner.item.MarketItem;
import it.bitrule.spinner.menu.options.OptionChooseItemTypeEditorButton;
import it.bitrule.spinner.menu.options.OptionChooseItemValueButton;
import it.bitrule.spinner.menu.options.OptionPriceEditorButton;
import it.bitrule.spuffer.SearchItemTypesEvent;
import lombok.NonNull;

public final class MarketItemOptionsEditorMenu extends InventoryMenu {

    public MarketItemOptionsEditorMenu() {
        super(InventoryType.DOUBLE_CHEST, "Market Item Options");
    }

    public void update(@NonNull MarketItem marketItem) {
        this.refresh(() -> {
            Item sorroundItem = Item.get(Item.STAINED_GLASS_PANE, 15);
            sorroundItem.setCustomName(" ");
            sorroundItem.addEnchantment(Enchantment.getEnchantment(Enchantment.ID_PROTECTION_ALL).setLevel(1));

            surroundInventory(this, sorroundItem);

            this.addButton(new OptionPriceEditorButton(Spinner.getSlotAtRow(2, 3)));

            SearchItemTypesEvent event = new SearchItemTypesEvent();
            event.call();

            this.addButton(new OptionChooseItemTypeEditorButton(
                    marketItem.getUniqueId(),
                    event.getResults(),
                    marketItem.getTracker().getItemTypeKey(),
                    Spinner.getSlotAtRow(2, 5)
            ));
            this.addButton(new OptionChooseItemValueButton(
                    marketItem.getUniqueId(),
                    marketItem.getTracker().getItemTypeKey(),
                    marketItem.getTracker().getItemTypeValues(),
                    Spinner.getSlotAtRow(3, 4)
            ));
        });
    }

    /**
     * Creates an empty market item options editor menu
     * @param marketItem the market item to edit
     * @return the empty market item options editor menu
     */
    public static @NonNull MarketItemOptionsEditorMenu empty(@NonNull MarketItem marketItem) {
        MarketItemOptionsEditorMenu menu = new MarketItemOptionsEditorMenu();
        menu.update(marketItem);

        return menu;
    }
}