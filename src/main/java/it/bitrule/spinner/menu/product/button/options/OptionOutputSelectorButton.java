package it.bitrule.spinner.menu.product.button.options;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.item.Item;
import cn.nukkit.utils.TextFormat;
import it.bitrule.cyrus.server.event.inventory.InventoryClickEvent;
import it.bitrule.menuapi.object.buttons.Button;
import it.bitrule.menuapi.object.buttons.ButtonClickable;
import it.bitrule.menuapi.object.inventory.InventoryMenu;
import it.bitrule.menuapi.object.viewer.MenuViewer;
import it.bitrule.spinner.Spinner;
import it.bitrule.spinner.event.MarketProductUpdateEvent;
import it.bitrule.spinner.product.ProductOptions;
import it.bitrule.spuffer.OutputItem;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NonNull;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


@AllArgsConstructor @Data
public final class OptionOutputSelectorButton implements Button, ButtonClickable {

    /**
     * The id of the product
     */
    private final @NonNull UUID productId;
    /**
     * The options of the product
     */
    private final @NonNull ProductOptions productOptions;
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
        boolean selected = this.productOptions.getItemTypeValues().contains(this.outputItem.identifier());

        Item item = (selected ? this.outputItem.addedItem() : this.outputItem.defaultItem()).clone();

        List<String> lore = new ArrayList<>(List.of(item.getLore()));
        if (selected) {
            lore.add(TextFormat.colorize("&r&7&l&c"));
            lore.add(TextFormat.colorize("&r&u&lNOTE:&r &cThis item is already selected"));
        }

        lore.add(TextFormat.colorize("&r&7&l&c"));
        lore.add(TextFormat.colorize("&r&a&lActions:&r"));
        lore.add(TextFormat.colorize("&r&a- &fLeft Click: &a" + (selected ? "Uns" : "S") + "elect Item"));

        item.setLore(lore.toArray(new String[0]));

        return item;
    }

    @Override
    public boolean onClick(@NonNull MenuViewer viewer, @NonNull InventoryClickEvent ev) {
        Player source = viewer.toPlayer();
        if (source == null || !source.isOnline()) return false;

        boolean removed = this.productOptions.getItemTypeValues().remove(this.outputItem.identifier());
        if (!removed && this.maxAmountAllowed != -1 && this.productOptions.getItemTypeValues().size() >= this.maxAmountAllowed) {
            return false;
        }

        if (!removed) {
            this.productOptions.getItemTypeValues().add(this.outputItem.identifier());
        }

        Server.getInstance().getPluginManager().callEvent(new MarketProductUpdateEvent(source, this.productId));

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