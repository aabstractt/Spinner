package it.bitrule.spinner.menu.options;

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
import it.bitrule.menuapi.object.viewer.SessionMenu;
import it.bitrule.spinner.Spinner;
import it.bitrule.spinner.event.editor.MarketItemUpdateEvent;
import it.bitrule.spinner.item.MarketItemTracker;
import it.bitrule.spinner.menu.MarketItemOptionsEditorMenu;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NonNull;

import java.util.*;

@AllArgsConstructor @Data
public final class OptionChooseItemTypeEditorButton implements Button, ButtonClickable {

    private final static @NonNull String[] LORE = new String[] {
            "&7Choose the type of the item",
            "&7that will be linked to this item",
            "&7",
            "<values>",
            "&a",
            "&a&lActions:&r",
            "&a- &fShift + Left Click: &aToggle Line",
            "&a- &f[Q/Drop] Key: &aSee the available values",
            "&a- &fLeft Click: &aSelect Type"
    };

    /**
     * This is the map that contains the selection of the link types from the player
     */
    private final static @NonNull Map<String, Integer> TYPE_SELECTION = new HashMap<>();

    /**
     * The unique identifier of the market item
     */
    private final @NonNull UUID marketItemId;
    /**
     * The tracker of the market item
     */
    private final @NonNull MarketItemTracker tracker;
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
                .setCustomName(TextFormat.colorize("&r&e&lItem Link Type"))
                .setLore(TextFormat.colorize("&r" + String.join("\n", LORE).replace("<values>", adaptLore(
                        this.outputItemTypes,
                        TYPE_SELECTION.getOrDefault(
                                player.getLoginChainData().getXUID(),
                                Optional.ofNullable(this.tracker.getItemTypeKey())
                                        .map(this.outputItemTypes::indexOf)
                                        .orElse(0)
                        )
                ))));
    }

    @Override
    public boolean onClick(@NonNull MenuViewer viewer, @NonNull InventoryClickEvent ev) {
        Player source = viewer.toPlayer();
        if (source == null || !source.isOnline()) return false;

        if (this.outputItemTypes.isEmpty()) return true;

        MarketItemOptionsEditorMenu menu = Optional.ofNullable(viewer.getCurrentSessionMenu())
                .map(SessionMenu::getInventoryMenu)
                .map(MarketItemOptionsEditorMenu.class::cast)
                .orElse(null);
        if (menu == null) return true;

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
            if (Objects.equals(selectedTypeKey, this.tracker.getItemTypeKey())) return true;

            this.tracker.setItemTypeKey(selectedTypeKey);

            new MarketItemUpdateEvent<>(source, this.marketItemId, "item-type-key", selectedTypeKey).call();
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

    public static @NonNull String adaptLore(@NonNull List<String> lines, int index) {
        if (lines.isEmpty()) return TextFormat.colorize("&7None");

        StringBuilder stringBuilder = new StringBuilder();
        for (int i = 0; i < lines.size(); i++) {
            if (i != 0) stringBuilder.append("\n");

            if (i == index) stringBuilder.append("&7- ");

            stringBuilder.append("&r").append(lines.get(i));
        }

        return TextFormat.colorize(stringBuilder.toString());
    }
}