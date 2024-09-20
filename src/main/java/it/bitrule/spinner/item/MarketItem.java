package it.bitrule.spinner.item;

import cn.nukkit.item.Item;
import it.bitrule.spinner.menu.MarketItemOptionsEditorMenu;
import lombok.Data;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

@Data
public final class MarketItem {

    /**
     * The unique id of this market item
     */
    private final @NonNull UUID uniqueId;
    /**
     * The nukkit item of this market item
     */
    private final @NonNull Item nukkitItem;

    /**
     * The item type key of this market item
     */
    private @Nullable String itemTypeKey = null;
    /**
     * The item type value of this market item
     */
    private @Nullable String itemTypeValue = null;

    /**
     * The options editor menu for this market item
     */
    private @Nullable MarketItemOptionsEditorMenu optionsEditorMenu;

    /**
     * The cost in points of this market item
     */
    private int pointsCost = -1;
    /**
     * The slot of this market item
     */
    private int slot = -1;
}