package it.bitrule.spinner.menu.product.button.options;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.inventory.fake.FakeInventoryType;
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
import it.bitrule.spinner.product.ProductOptions;
import it.bitrule.spuffer.OutputItem;
import it.bitrule.spuffer.SearchItemTypeValuesEvent;
import lombok.Data;
import lombok.NonNull;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Data
public final class OptionChooseItemValueButton implements Button, ButtonClickable {

    private final static @NonNull String[] LORE = new String[] {
            "&7Choose an output item",
            "&7that will be linked to this product",
            "&7",
            "<values>",
            "&a",
            "&a&lActions:&r",
            "&a- &fLeft Click: &aSelect Type"
    };

    /**
     * The id of the product
     */
    private final @NonNull UUID productId;
    /**
     * The options of the product
     */
    private final @NonNull ProductOptions productOptions;
    /**
     * The slot of the button
     */
    private final int slot;

    @Override
    public @NonNull Item toNukkitItem(@NonNull Player player) {
        List<String> values = this.productOptions.getItemTypeValues();

        return new ItemEmerald()
                .setCustomName(TextFormat.colorize("&r&b&lItem Link Value"))
                .setLore(TextFormat.colorize("&r" + String.join("\n", LORE)
                        .replace("<values>", values.isEmpty() ? "&4- &cNo values available" : values
                                .stream()
                                .map(string -> "&u&l- &r&e" + string)
                                .collect(Collectors.joining("\n"))
                        )
                ));
    }

    @Override
    public boolean onClick(@NonNull MenuViewer viewer, @NonNull InventoryClickEvent ev) {
        Player source = viewer.toPlayer();
        if (source == null || !source.isOnline()) return false;
        if (this.productOptions.getItemTypeKey() == null) return true;

        SearchItemTypeValuesEvent event = new SearchItemTypeValuesEvent(this.productOptions.getItemTypeKey());
        Server.getInstance().getPluginManager().callEvent(event);

        if (event.getOutputs().isEmpty()) return true;

        DefaultInventoryMenu defaultInventoryMenu = new DefaultInventoryMenu(FakeInventoryType.DOUBLE_CHEST, "Output Selector");
        InventoryMenu.surroundInventory(defaultInventoryMenu, Item.get(Item.STAINED_GLASS_PANE, 15));

        AtomicInteger slotCounter = new AtomicInteger(10);
        for (OutputItem outputItem : event.getOutputs()) {
            while (defaultInventoryMenu.getButtonBySlot(slotCounter.get()) != null) {
                slotCounter.incrementAndGet();
            }

            defaultInventoryMenu.addButton(new OptionOutputSelectorButton(
                    this.productId,
                    this.productOptions,
                    outputItem ,
                    event.getAllowedAmount(),
                    slotCounter.get()
            ));
        }

        defaultInventoryMenu.addButton(new BackButton(
                Spinner.getSlotAtRow(5, 4),
                new ItemBed(DyeColor.RED.getWoolData())
                        .setCustomName(TextFormat.colorize("&r&c&lBack")),
                player -> Server.getInstance().getPluginManager().callEvent(new MarketStartEditProductEvent(player, this.productId))
        ));

        defaultInventoryMenu.open(source, 1);

        return true;
    }
}