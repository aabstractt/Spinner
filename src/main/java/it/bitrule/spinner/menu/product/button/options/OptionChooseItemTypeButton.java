package it.bitrule.spinner.menu.product.button.options;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.item.Item;
import cn.nukkit.item.ItemHopper;
import cn.nukkit.utils.TextFormat;
import it.bitrule.cyrus.server.event.inventory.InventoryClickEvent;
import it.bitrule.menuapi.object.buttons.Button;
import it.bitrule.menuapi.object.buttons.ButtonClickable;
import it.bitrule.menuapi.object.inventory.InventoryMenu;
import it.bitrule.menuapi.object.viewer.MenuViewer;
import it.bitrule.spinner.Spinner;
import it.bitrule.spinner.event.MarketProductUpdateEvent;
import it.bitrule.spinner.product.ProductOptions;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NonNull;

import java.util.*;

@AllArgsConstructor @Data
public final class OptionChooseItemTypeButton implements Button, ButtonClickable {

    private final static @NonNull String[] LORE = new String[] {
            "&7Choose the type of the item",
            "&7that will be linked to this item",
            "&7",
            "<values>",
            "&a",
            "&a&lActions:&r",
            "&a- &fShift + Left Click: &aToggle Line",
            "&a- &fLeft Click: &aSelect Type"
    };

    /**
     * This is the map that contains the selection of the link types from the player
     */
    public final static @NonNull Map<String, Integer> TYPE_SELECTION = new HashMap<>();

    /**
     * The id of the product
     */
    private final @NonNull UUID productId;
    /**
     * The tracker of the market item
     */
    private final @NonNull ProductOptions productOptions;
    /**
     * The output item types
     */
    private final @NonNull List<String> outputItemTypes;

    /**
     * The slot of the button
     */
    private final int slot;

    @Override
    public @NonNull Item toNukkitItem(@NonNull Player player) {
        return new ItemHopper()
                .setCustomName(TextFormat.colorize("&r&b&lItem Link Type"))
                .setLore(TextFormat.colorize("&r" + String.join("\n", LORE).replace("<values>", adaptLore(
                        this.outputItemTypes,
                        TYPE_SELECTION.getOrDefault(
                                player.getLoginChainData().getXUID(),
                                Optional.ofNullable(this.productOptions.getItemTypeKey())
                                        .map(this.outputItemTypes::indexOf)
                                        .filter(i -> i != -1)
                                        .orElse(0)
                        ),
                        Optional.ofNullable(this.productOptions.getItemTypeKey())
                                .map(this.outputItemTypes::indexOf)
                                .orElse(-1)
                ))));
    }

    @Override
    public boolean onClick(@NonNull MenuViewer viewer, @NonNull InventoryClickEvent ev) {
        Player source = viewer.toPlayer();
        if (source == null || !source.isOnline()) return false;

        if (this.outputItemTypes.isEmpty()) return true;

        if (ev.getClick().isShiftClick()) {
            TYPE_SELECTION.compute(
                    source.getLoginChainData().getXUID(),
                    (k, v) -> v == null ? 1 : (v + 1) % this.outputItemTypes.size()
            );

            return true;
        }

        Integer selectedType = TYPE_SELECTION.get(source.getLoginChainData().getXUID());
        if (selectedType == null) return true;

        try {
            String selectedTypeKey = this.outputItemTypes.get(selectedType);
            if (Objects.equals(selectedTypeKey, this.productOptions.getItemTypeKey())) return true;

            System.out.println("Setting item type key to " + selectedTypeKey);
            this.productOptions.setItemTypeKey(selectedTypeKey);

            System.out.println("Calling MarketProductUpdateEvent");

            new MarketProductUpdateEvent(source, this.productId).call();
        } catch (Exception e) {
            source.kick(TextFormat.RED + "An error occurred while setting the item type identifier");
        }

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

    public static @NonNull String adaptLore(@NonNull List<String> lines, int selected, int current) {
        if (lines.isEmpty()) return TextFormat.colorize("&4None");

        System.out.println("Lines: " + lines);
        System.out.println("Selected: " + selected);
        System.out.println("Current: " + current);

        StringBuilder stringBuilder = new StringBuilder();
        for (int i = 0; i < lines.size(); i++) {
            if (i != 0) stringBuilder.append("\n");

            if (i == selected) stringBuilder.append("&l&7- ");

            stringBuilder.append("&r").append(lines.get(i));
            if (i == current) stringBuilder.append(" &a&l*&r");
        }

        System.out.println("Result: " + stringBuilder);

        return TextFormat.colorize(stringBuilder.toString());
    }
}