package it.bitrule.spinner.menu.product.button;

import cn.nukkit.Player;
import cn.nukkit.item.Item;
import cn.nukkit.item.ItemClock;
import cn.nukkit.utils.TextFormat;
import it.bitrule.cyrus.server.event.inventory.InventoryClickEvent;
import it.bitrule.menuapi.object.buttons.Button;
import it.bitrule.menuapi.object.buttons.ButtonClickable;
import it.bitrule.menuapi.object.viewer.MenuViewer;
import it.bitrule.spinner.menu.category.MarketCategoriesEditorMenu;
import lombok.Data;
import lombok.NonNull;

@Data
public final class MarketEditCategoriesButton implements Button, ButtonClickable {

    private final int slot;

    @Override
    public @NonNull Item toNukkitItem(@NonNull Player player) {
        return new ItemClock()
                .setCustomName(TextFormat.colorize("&r&2&lEdit Categories"))
                .setLore(
                        TextFormat.colorize("&r&7Click to open the categories editor"),
                        TextFormat.colorize("&r&7that menu contains the list of the"),
                        TextFormat.colorize("&r&7categories that are available in the market"),
                        TextFormat.colorize("&r&7"),
                        TextFormat.colorize("&r&a&lActions:&r"),
                        TextFormat.colorize("&r&a- &fLeft Click: &aOpen Categories Editor")
                );
    }

    @Override
    public boolean onClick(@NonNull MenuViewer viewer, @NonNull InventoryClickEvent ev) {
        Player source = viewer.toPlayer();
        if (source == null || !source.isOnline()) return false;

        MarketCategoriesEditorMenu menu = new MarketCategoriesEditorMenu();
        menu.adjustIntern();

        menu.open(source, 1);

        return true;
    }
}