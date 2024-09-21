package it.bitrule.spinner.menu.options;

import cn.nukkit.Player;
import cn.nukkit.item.Item;
import it.bitrule.cyrus.server.event.inventory.InventoryClickEvent;
import it.bitrule.menuapi.object.buttons.Button;
import it.bitrule.menuapi.object.buttons.ButtonClickable;
import it.bitrule.menuapi.object.viewer.MenuViewer;
import it.bitrule.spinner.product.Product;
import lombok.Data;
import lombok.NonNull;

import java.util.List;

@Data
public final class OptionChooseCategoryButton implements Button, ButtonClickable {

    /**
     * The tracker of the product
     */
    private final @NonNull Product product;
    /**
     * The categories of the market
     */
    private final @NonNull List<String> categories;
    /**
     * The slot of the button
     */
    private final int slot;

    @Override
    public @NonNull Item toNukkitItem(@NonNull Player player) {
        return null;
    }

    @Override
    public boolean onClick(@NonNull MenuViewer viewer, @NonNull InventoryClickEvent ev) {
        return false;
    }
}