package it.bitrule.spinner.menu.button;

import cn.nukkit.Player;
import cn.nukkit.item.Item;
import it.bitrule.cyrus.server.event.inventory.InventoryClickEvent;
import it.bitrule.menuapi.object.buttons.Button;
import it.bitrule.menuapi.object.buttons.ButtonClickable;
import it.bitrule.menuapi.object.viewer.MenuViewer;
import it.bitrule.spinner.category.Category;
import it.bitrule.spinner.menu.MarketProductSelectorMenu;
import lombok.Data;
import lombok.NonNull;

@Data
public final class DefaultCategoryButton implements Button, ButtonClickable {

    /**
     * The category of the button
     */
    private final @NonNull Category category;

    private final int slot;

    @Override
    public @NonNull Item toNukkitItem(@NonNull Player player) {
        return this.category.toNukkitItem();
    }

    @Override
    public boolean onClick(@NonNull MenuViewer viewer, @NonNull InventoryClickEvent ev) {
        Player source = viewer.toPlayer();
        if (source == null || !source.isOnline()) return false;

        MarketProductSelectorMenu menu = new MarketProductSelectorMenu();

        menu.adjustIntern(this.category.getName());
        menu.open(source, 1);

        return true;
    }
}