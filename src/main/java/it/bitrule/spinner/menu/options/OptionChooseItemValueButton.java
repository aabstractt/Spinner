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
     * The item type key
     */
    private final @Nullable String itemTypeKey;
    /**
     * The values of the item type
     */
    private final @NonNull List<String> itemTypeValues;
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
        if (this.itemTypeKey == null){
            System.out.println("Null");

            return true;
        }

        SearchItemTypeValuesEvent event = new SearchItemTypeValuesEvent(this.itemTypeKey);
        event.call();

        if (event.getOutputs().isEmpty()) {
            System.out.println("Empty for " + this.itemTypeKey);

            return true;
        }

        DefaultInventoryMenu defaultInventoryMenu = new DefaultInventoryMenu(InventoryType.DOUBLE_CHEST, "Output Selector");
        InventoryMenu.surroundInventory(defaultInventoryMenu, Item.get(Item.STAINED_GLASS_PANE, 15));

        AtomicInteger slotCounter = new AtomicInteger(10);
        for (OutputItem outputItem : event.getOutputs()) {
            while (defaultInventoryMenu.getButtonBySlot(slotCounter.get()) != null) {
                slotCounter.incrementAndGet();
            }

            defaultInventoryMenu.addButton(new OptionOutputSelectorButton(
                    this.marketItemId,
                    outputItem,
                    this.itemTypeValues.contains(outputItem.identifier()),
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