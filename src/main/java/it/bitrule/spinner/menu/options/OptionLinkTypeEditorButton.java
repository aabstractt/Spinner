package it.bitrule.spinner.menu.options;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.item.Item;
import it.bitrule.cyrus.server.event.inventory.InventoryClickEvent;
import it.bitrule.menuapi.object.buttons.Button;
import it.bitrule.menuapi.object.buttons.ButtonClickable;
import it.bitrule.menuapi.object.viewer.MenuViewer;
import it.bitrule.menuapi.object.viewer.SessionMenu;
import it.bitrule.spinner.event.editor.RetrieveLinkTypesEvent;
import it.bitrule.spinner.item.MarketItem;
import it.bitrule.spinner.menu.MarketItemOptionsEditorMenu;
import lombok.Data;
import lombok.NonNull;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Data
public final class OptionLinkTypeEditorButton implements Button, ButtonClickable {

    /**
     * This is the map that contains the selection of the link types from the player
     */
    private final static @NonNull Map<String, String> TYPE_SELECTION = new HashMap<>();

    /**
     * The market item that is being edited
     */
    private final @NonNull MarketItem marketItem;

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
            RetrieveLinkTypesEvent event = new RetrieveLinkTypesEvent();
            Server.getInstance().getPluginManager().callEvent(event);

            // TODO: Implement the logic to change the link type if their are using shift + click
        }

        String selectedType = TYPE_SELECTION.get(source.getLoginChainData().getXUID());
        if (selectedType == null) return true;

//        this.currentLinkType = selectedType;

        // TODO: Implement the logic to update the item menu from all viewers

        return false;
    }
}