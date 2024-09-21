package it.bitrule.spinner.menu;

import cn.nukkit.inventory.InventoryType;
import cn.nukkit.item.Item;
import cn.nukkit.item.enchantment.Enchantment;
import it.bitrule.menuapi.object.inventory.InventoryMenu;
import it.bitrule.spinner.Spinner;
import it.bitrule.spinner.event.MarketSearchProductsEvent;
import it.bitrule.spinner.menu.button.DefaultProductButton;
import it.bitrule.spinner.product.Product;
import lombok.NonNull;

import java.util.Objects;

public final class MarketProductSelectorMenu extends InventoryMenu {

    public MarketProductSelectorMenu() {
        super(InventoryType.DOUBLE_CHEST, "Black Market");
    }

    public void adjustIntern(@NonNull String categoryName) {
        MarketSearchProductsEvent ev = new MarketSearchProductsEvent();
        ev.call();

        this.refresh(() -> {
            for (Product product : ev.getResults()) {
                if (!Objects.equals(product.getProductOptions().getCategory(), categoryName)) continue;

                this.addButton(new DefaultProductButton(
                        product,
                        product.getProductOptions().getSlot() != -1 ? product.getProductOptions().getSlot() : Spinner.safeSlot(this, 10)
                ));
            }

            Item sorroundItem = Item.get(Item.STAINED_GLASS_PANE, 15);
            sorroundItem.setCustomName(" ");
            sorroundItem.addEnchantment(Enchantment.getEnchantment(Enchantment.ID_PROTECTION_ALL).setLevel(1));

            InventoryMenu.fillInventory(this, sorroundItem);
        });
    }

}