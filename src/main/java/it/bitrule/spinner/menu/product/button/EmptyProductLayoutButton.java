package it.bitrule.spinner.menu.product.button;

import cn.nukkit.Player;
import cn.nukkit.item.Item;
import it.bitrule.cyrus.server.event.inventory.InventoryClickEvent;
import it.bitrule.menuapi.object.buttons.Button;
import it.bitrule.menuapi.object.buttons.ButtonClickable;
import it.bitrule.menuapi.object.buttons.ButtonViewable;
import it.bitrule.menuapi.object.viewer.MenuViewer;
import it.bitrule.spinner.product.Product;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NonNull;

@AllArgsConstructor @Data
public final class EmptyProductLayoutButton implements Button, ButtonClickable, ButtonViewable {

    private final @NonNull Product product;

    private int slot;
    private boolean showing;

    @Override
    public @NonNull Item toNukkitItem(@NonNull Player player) {
        if (!player.isOnline()) {
            throw new NullPointerException("Player is not online.");
        }

        return this.product.toNukkitItem().clone();
    }

    @Override
    public boolean onClick(@NonNull MenuViewer viewer, @NonNull InventoryClickEvent ev) {
        return false;
    }
}