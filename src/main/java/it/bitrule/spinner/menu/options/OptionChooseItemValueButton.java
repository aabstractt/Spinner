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
import it.bitrule.spinner.event.editor.StartEditMarketItemEvent;
import it.bitrule.spinner.item.MarketItemTracker;
import it.bitrule.spuffer.OutputItem;
import it.bitrule.spuffer.SearchItemTypeValuesEvent;
import lombok.Data;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

@Data
public final class OptionChooseItemValueButton implements Button, ButtonClickable {

    /**
     * The unique identifier of the market item
     */
    private final @NonNull UUID marketItemId;
    /**
     * The tracker of the market item
     */
    private final @NonNull MarketItemTracker tracker;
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
        if (this.tracker.getItemTypeKey() == null) return true;

        SearchItemTypeValuesEvent event = new SearchItemTypeValuesEvent(this.tracker.getItemTypeKey());
        event.call();

        if (event.getOutputs().isEmpty()) return true;

        DefaultInventoryMenu defaultInventoryMenu = new DefaultInventoryMenu(InventoryType.DOUBLE_CHEST, "Output Selector");
        InventoryMenu.surroundInventory(defaultInventoryMenu, Item.get(Item.STAINED_GLASS_PANE, 15));

        AtomicInteger slotCounter = new AtomicInteger(10);
        for (OutputItem outputItem : event.getOutputs()) {
            while (defaultInventoryMenu.getButtonBySlot(slotCounter.get()) != null) {
                slotCounter.incrementAndGet();
            }

            defaultInventoryMenu.addButton(new OptionOutputSelectorButton(
                    this.marketItemId,
                    this.tracker,
                    outputItem ,
                    slotCounter.get()
            ));
        }

        defaultInventoryMenu.addButton(new BackButton(
                Spinner.getSlotAtRow(5, 4),
                new ItemBed(DyeColor.RED.getWoolData())
                        .setCustomName(TextFormat.colorize("&r&c&lBack")),
                player -> new StartEditMarketItemEvent(player, this.marketItemId).call()
        ));

        defaultInventoryMenu.open(source, 1);

        return true;
    }
}