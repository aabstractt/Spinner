package it.bitrule.spinner.menu.options;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.item.Item;
import it.bitrule.cyrus.server.event.inventory.InventoryClickEvent;
import it.bitrule.menuapi.object.buttons.Button;
import it.bitrule.menuapi.object.buttons.ButtonClickable;
import it.bitrule.menuapi.object.inventory.InventoryMenu;
import it.bitrule.menuapi.object.viewer.MenuViewer;
import it.bitrule.spinner.Spinner;
import it.bitrule.spinner.event.editor.MarketItemUpdateEvent;
import it.bitrule.spinner.item.MarketItemTracker;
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
     * The tracker of the market item
     */
    private final @NonNull MarketItemTracker tracker;
    /**
     * The output item
     */
    private final @NonNull OutputItem outputItem;
    /**
     * The max amount of values allowed
     */
    private final int maxAmountAllowed;
    /**
     * The slot of the button
     */
    private final int slot;

    @Override
    public @NonNull Item toNukkitItem(@NonNull Player player) {
        return (this.tracker.getItemTypeValues().contains(this.outputItem.identifier()) ? this.outputItem.addedItem() : this.outputItem.defaultItem()).clone();
    }

    @Override
    public boolean onClick(@NonNull MenuViewer viewer, @NonNull InventoryClickEvent ev) {
        Player source = viewer.toPlayer();
        if (source == null || !source.isOnline()) return false;

        // TODO: Fix the values because for Abilities we only can have one value
        // So when search the values, I need let know the amount of values allowed

        boolean removed = this.tracker.getItemTypeValues().remove(this.outputItem.identifier());
        if (!removed && this.tracker.getItemTypeValues().size() >= this.maxAmountAllowed) return true; // The max amount of values allowed has been reached and the value is not removed

        if (!removed) this.tracker.getItemTypeValues().add(this.outputItem.identifier());

        // TODO: Fix this because I dont need update the market item again
        // So only I need dispatch the event to update the storage and menu
        new MarketItemUpdateEvent<>(source, this.marketItemId, "item-key-value", this.outputItem.identifier()).call();

        return true;
    }

    @Override
    public void onUpdateAfterClick(
            @NonNull MenuViewer menuViewer,
            @NonNull InventoryMenu inventoryMenu,
            boolean clickCancelled,
            int sot,
            @NonNull InventoryClickEvent.ClickType clickType
    ) {
        Server.getInstance().getScheduler().scheduleDelayedTask(
                Spinner.instance,
                () -> Spinner.updateSlot(
                        inventoryMenu,
                        slot,
                        this::toNukkitItem
                ),
                3
        );
    }
}