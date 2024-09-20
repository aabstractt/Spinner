package it.bitrule.spinner.menu;

import cn.nukkit.inventory.InventoryType;
import cn.nukkit.item.Item;
import cn.nukkit.item.enchantment.Enchantment;
import it.bitrule.menuapi.object.inventory.InventoryMenu;
import it.bitrule.spinner.Spinner;
import it.bitrule.spinner.menu.options.OptionPriceEditorButton;
import lombok.NonNull;

public final class MarketItemOptionsEditorMenu extends InventoryMenu {

    public MarketItemOptionsEditorMenu() {
        super(InventoryType.DOUBLE_CHEST, "Market Item Options");
    }

    public void update() {
        this.refresh(() -> {
            Item sorroundItem = Item.get(Item.STAINED_GLASS_PANE, 15);
            sorroundItem.setCustomName(" ");
            sorroundItem.addEnchantment(Enchantment.getEnchantment(Enchantment.ID_PROTECTION_ALL).setLevel(1));

            surroundInventory(this, sorroundItem);

            this.addButton(new OptionPriceEditorButton(Spinner.getSlotAtRow(3, 4)));
        });
    }

    /**
     * Creates an empty market item options editor menu
     * @return the empty market item options editor menu
     */
    public static @NonNull MarketItemOptionsEditorMenu empty() {
        MarketItemOptionsEditorMenu menu = new MarketItemOptionsEditorMenu();
        menu.update();

        return menu;
    }
}