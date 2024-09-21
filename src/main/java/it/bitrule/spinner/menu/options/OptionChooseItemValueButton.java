package it.bitrule.spinner.menu.options;

import cn.nukkit.Player;
import cn.nukkit.inventory.InventoryType;
import cn.nukkit.item.Item;
import cn.nukkit.item.ItemBed;
import cn.nukkit.item.ItemEmerald;
import cn.nukkit.utils.DyeColor;
import cn.nukkit.utils.TextFormat;
import it.bitrule.cyrus.server.event.inventory.InventoryClickEvent;
import it.bitrule.menuapi.object.buttons.Button;
import it.bitrule.menuapi.object.buttons.ButtonClickable;
import it.bitrule.menuapi.object.buttons.impl.BackButton;
import it.bitrule.menuapi.object.inventory.DefaultInventoryMenu;
import it.bitrule.menuapi.object.inventory.InventoryMenu;
import it.bitrule.menuapi.object.viewer.MenuViewer;
import it.bitrule.spinner.Spinner;
import it.bitrule.spinner.event.MarketStartEditProductEvent;
import it.bitrule.spinner.product.Product;
import it.bitrule.spuffer.OutputItem;
import it.bitrule.spuffer.SearchItemTypeValuesEvent;
import lombok.Data;
import lombok.NonNull;

import java.util.concurrent.atomic.AtomicInteger;

@Data
public final class OptionChooseItemValueButton implements Button, ButtonClickable {

    /**
     * The tracker of the product
     */
    private final @NonNull Product product;
    /**
     * The slot of the button
     */
    private final int slot;

    @Override
    public @NonNull Item toNukkitItem(@NonNull Player player) {
        return new ItemEmerald()
                .setCustomName(TextFormat.colorize("&r&e&lItem Link Value"));
    }

    @Override
    public boolean onClick(@NonNull MenuViewer viewer, @NonNull InventoryClickEvent ev) {
        Player source = viewer.toPlayer();
        if (source == null || !source.isOnline()) return false;
        if (this.product.getItemTypeKey() == null) return true;

        SearchItemTypeValuesEvent event = new SearchItemTypeValuesEvent(this.product.getItemTypeKey());
        event.call();

        int maxAmountAllowed = event.getAllowedAmount();
        if (event.getOutputs().isEmpty()) return true;

        DefaultInventoryMenu defaultInventoryMenu = new DefaultInventoryMenu(InventoryType.DOUBLE_CHEST, "Output Selector");
        InventoryMenu.surroundInventory(defaultInventoryMenu, Item.get(Item.STAINED_GLASS_PANE, 15));

        AtomicInteger slotCounter = new AtomicInteger(10);
        for (OutputItem outputItem : event.getOutputs()) {
            while (defaultInventoryMenu.getButtonBySlot(slotCounter.get()) != null) {
                slotCounter.incrementAndGet();
            }

            defaultInventoryMenu.addButton(new OptionOutputSelectorButton(
                    identifier -> {
                        if (this.product.getItemTypeValues().remove(identifier)) {
                            return maxAmountAllowed == -1 || this.product.getItemTypeValues().size() < maxAmountAllowed;
                        }

                        return this.product.getItemTypeValues().add(identifier);
                    },
                    identifier -> this.product.getItemTypeValues().contains(identifier),
                    this.product.getUniqueId(),
                    outputItem ,
                    event.getAllowedAmount(),
                    slotCounter.get()
            ));
        }

        defaultInventoryMenu.addButton(new BackButton(
                Spinner.getSlotAtRow(5, 4),
                new ItemBed(DyeColor.RED.getWoolData())
                        .setCustomName(TextFormat.colorize("&r&c&lBack")),
                player -> new MarketStartEditProductEvent(player, this.product.getUniqueId()).call()
        ));

        defaultInventoryMenu.open(source, 1);

        return true;
    }
}