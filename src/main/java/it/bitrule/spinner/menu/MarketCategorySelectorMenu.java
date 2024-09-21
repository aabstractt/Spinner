package it.bitrule.spinner.menu;

import cn.nukkit.inventory.InventoryType;
import cn.nukkit.item.Item;
import cn.nukkit.item.enchantment.Enchantment;
import it.bitrule.menuapi.object.inventory.InventoryMenu;
import it.bitrule.spinner.Spinner;
import it.bitrule.spinner.category.Category;
import it.bitrule.spinner.event.MarketSearchCategoriesEvent;
import it.bitrule.spinner.menu.button.DefaultCategoryButton;

public final class MarketCategorySelectorMenu extends InventoryMenu {

    public MarketCategorySelectorMenu() {
        super(InventoryType.DOUBLE_CHEST, "Black Market");
    }

    public void adjustIntern() {
        MarketSearchCategoriesEvent ev = new MarketSearchCategoriesEvent();
        ev.call();

        this.refresh(() -> {
            for (Category category : ev.getResults()) {
                this.addButton(new DefaultCategoryButton(
                        category,
                        category.getSlot() != -1 ? category.getSlot() : Spinner.safeSlot(this, 10)
                ));
            }

            Item sorroundItem = Item.get(Item.STAINED_GLASS_PANE, 15);
            sorroundItem.setCustomName(" ");
            sorroundItem.addEnchantment(Enchantment.getEnchantment(Enchantment.ID_PROTECTION_ALL).setLevel(1));

            InventoryMenu.fillInventory(this, sorroundItem);
        });
    }

}