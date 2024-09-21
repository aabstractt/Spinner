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
import it.bitrule.spinner.event.MarketProductUpdateEvent;
import it.bitrule.spuffer.OutputItem;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NonNull;

import java.util.UUID;
import java.util.function.Predicate;


@AllArgsConstructor @Data
public final class OptionOutputSelectorButton implements Button, ButtonClickable {
    /**
     * The selector predicate
     */
    private final @NonNull Predicate<String> selectPredicate;
    /**
     * The contains predicate
     */
    private final @NonNull Predicate<String> containsPredicate;

    /**
     * The id of the product
     */
    private final @NonNull UUID productId;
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
        return (this.containsPredicate.test(this.outputItem.identifier()) ? this.outputItem.addedItem() : this.outputItem.defaultItem()).clone();
    }

    @Override
    public boolean onClick(@NonNull MenuViewer viewer, @NonNull InventoryClickEvent ev) {
        Player source = viewer.toPlayer();
        if (source == null || !source.isOnline()) return false;

        // TODO: Fix the values because for Abilities we only can have one value
        // So when search the values, I need let know the amount of values allowed
        if (!this.selectPredicate.test(this.outputItem.identifier())) return true;

        new MarketProductUpdateEvent(source, this.productId).call();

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