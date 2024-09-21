package it.bitrule.spinner.menu.category.button;

import cn.nukkit.Player;
import cn.nukkit.item.Item;
import it.bitrule.cyrus.server.event.inventory.InventoryClickEvent;
import it.bitrule.menuapi.object.buttons.Button;
import it.bitrule.menuapi.object.buttons.ButtonClickable;
import it.bitrule.menuapi.object.buttons.ButtonViewable;
import it.bitrule.menuapi.object.viewer.MenuViewer;
import it.bitrule.spinner.category.Category;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NonNull;

@AllArgsConstructor @Data
public final class EmptyCategoryLayoutButton implements Button, ButtonClickable, ButtonViewable {

    private final @NonNull Category category;

    private int slot;
    private boolean showing;

    @Override
    public @NonNull Item toNukkitItem(@NonNull Player player) {
        if (!player.isOnline()) {
            throw new NullPointerException("Player is not online.");
        }

        return this.category.toNukkitItem().clone();
    }

    @Override
    public boolean onClick(@NonNull MenuViewer viewer, @NonNull InventoryClickEvent ev) {
        return false;
    }
}