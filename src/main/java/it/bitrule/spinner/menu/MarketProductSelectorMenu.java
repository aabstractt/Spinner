package it.bitrule.spinner.menu;

import cn.nukkit.Server;
import cn.nukkit.inventory.fake.FakeInventoryType;
import cn.nukkit.item.ItemBed;
import cn.nukkit.utils.DyeColor;
import cn.nukkit.utils.TextFormat;
import it.bitrule.menuapi.object.buttons.impl.BackButton;
import it.bitrule.menuapi.object.inventory.InventoryMenu;
import it.bitrule.spinner.Spinner;
import it.bitrule.spinner.event.MarketSearchProductsEvent;
import it.bitrule.spinner.menu.button.DefaultProductButton;
import it.bitrule.spinner.product.Product;
import lombok.NonNull;

import java.util.Objects;

public final class MarketProductSelectorMenu extends InventoryMenu {

    public MarketProductSelectorMenu() {
        super(FakeInventoryType.DOUBLE_CHEST, "Black Market");
    }

    public void adjustIntern(@NonNull String categoryName) {
        MarketSearchProductsEvent ev = new MarketSearchProductsEvent();
        Server.getInstance().getPluginManager().callEvent(ev);

        this.refresh(() -> {
            for (Product product : ev.getResults()) {
                if (!Objects.equals(product.getProductOptions().getCategory(), categoryName)) continue;

                this.addButton(new DefaultProductButton(
                        product,
                        product.getProductOptions().getSlot() != -1 ? product.getProductOptions().getSlot() : Spinner.safeSlot(this, 0)
                ));
            }

            this.addButton(new BackButton(
                    Spinner.getSlotAtRow(5, 4),
                    new ItemBed(DyeColor.RED.getWoolData())
                            .setCustomName(TextFormat.colorize("&r&c&lBack")),
                    player -> Server.getInstance().executeCommand(Server.getInstance().getConsoleSender(), "spinner show " + player.getName())
            ));
        });
    }
}