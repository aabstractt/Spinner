package it.bitrule.spinner.menu.options;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.item.Item;
import cn.nukkit.utils.TextFormat;
import it.bitrule.cyrus.server.event.inventory.InventoryClickEvent;
import it.bitrule.menuapi.object.buttons.Button;
import it.bitrule.menuapi.object.buttons.ButtonClickable;
import it.bitrule.menuapi.object.inventory.InventoryMenu;
import it.bitrule.menuapi.object.viewer.MenuViewer;
import it.bitrule.menuapi.object.viewer.SessionMenu;
import it.bitrule.spinner.Spinner;
import it.bitrule.spinner.event.editor.RetrieveLinkTypesEvent;
import it.bitrule.spinner.item.MarketItem;
import it.bitrule.spinner.menu.MarketItemOptionsEditorMenu;
import it.bitrule.spuffer.SearchItemTypesEvent;
import lombok.Data;
import lombok.NonNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Data
public final class OptionLinkTypeEditorButton implements Button, ButtonClickable {

    /**
     * This is the map that contains the selection of the link types from the player
     */
    private final static @NonNull Map<String, Integer> TYPE_SELECTION = new HashMap<>();

    /**
     * The market item that is being edited
     */
    private final @NonNull MarketItem marketItem;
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
        return null;
    }

    @Override
    public boolean onClick(@NonNull MenuViewer viewer, @NonNull InventoryClickEvent ev) {
        Player source = viewer.toPlayer();
        if (source == null || !source.isOnline()) return false;

        MarketItemOptionsEditorMenu menu = Optional.ofNullable(viewer.getCurrentSessionMenu())
                .map(SessionMenu::getInventoryMenu)
                .map(MarketItemOptionsEditorMenu.class::cast)
                .orElse(null);
        if (menu == null) return true;

        if (ev.getClick().isShiftClick()) {
            if (this.outputItemTypes.isEmpty()) return true;

            TYPE_SELECTION.compute(
                    source.getLoginChainData().getXUID(),
                    (k, v) -> v != null
                    ? v >= this.outputItemTypes.size() - 1 ? -1 : v + 1
                    : 0
            );

            return true;
        }

        Integer selectedType = TYPE_SELECTION.get(source.getLoginChainData().getXUID());
        if (selectedType == null) return true;

        try {
            this.marketItem.setItemTypeKey(this.outputItemTypes.get(selectedType));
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
        if (!clickType.isShiftClick()) return;

        Server.getInstance().getScheduler().scheduleDelayedTask(
                Spinner.instance,
                () -> MainCrateEditorMenu.updateSlot(
                        inventoryMenu,
                        slot,
                        this::toNukkitItem
                ),
                3
        );
    }
}