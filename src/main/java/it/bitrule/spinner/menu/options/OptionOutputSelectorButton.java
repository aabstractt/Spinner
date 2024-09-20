package it.bitrule.spinner.menu.options;

import cn.nukkit.Player;
import cn.nukkit.item.Item;
import it.bitrule.cyrus.server.event.inventory.InventoryClickEvent;
import it.bitrule.menuapi.object.buttons.Button;
import it.bitrule.menuapi.object.buttons.ButtonClickable;
import it.bitrule.menuapi.object.viewer.MenuViewer;
import it.bitrule.spinner.event.editor.MarketItemUpdateEvent;
import it.bitrule.spuffer.OutputItem;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NonNull;

import java.util.UUID;

@AllArgsConstructor @Data
public final class OptionOutputSelectorButton implements Button, ButtonClickable {

    /**
     * The unique identifier of the market item
     */
    private final @NonNull UUID marketItemId;
    /**
     * The output item
     */
    private final @NonNull OutputItem outputItem;
    /**
     * If the button has been added to the menu
     */
    private boolean added;
    /**
     * The slot of the button
     */
    private final int slot;

    @Override
    public @NonNull Item toNukkitItem(@NonNull Player player) {
        return this.outputItem.item().clone();
    }

    @Override
    public boolean onClick(@NonNull MenuViewer viewer, @NonNull InventoryClickEvent ev) {
        Player source = viewer.toPlayer();
        if (source == null || !source.isOnline()) return false;

        this.added = !this.added;

        new MarketItemUpdateEvent<>(source, this.marketItemId, "item-key-value", this.outputItem.identifier()).call();

        return true;
    }
}