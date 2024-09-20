package it.bitrule.spinner.item;

import cn.nukkit.item.Item;
import cn.nukkit.item.enchantment.Enchantment;
import it.bitrule.spinner.menu.MarketItemOptionsEditorMenu;
import lombok.Data;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.UUID;

@Data
public final class MarketItem {

    /**
     * The unique id of this market item
     */
    private final @NonNull UUID uniqueId;
    /**
     * The item id of this market item
     */
    private final int itemId;
    /**
     * The item meta of this market item
     */
    private final int itemMeta;
    /**
     * The item count of this market item
     */
    private final int itemCount;
    /**
     * The item name of this market item
     */
    private final @NonNull Map<Integer, Integer> itemEnchantments;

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

    /**
     * Adapt the fields to a nukkit item
     * @return the nukkit item
     */
    public @NonNull Item toNukkitItem() {
        Item item = Item.get(this.itemId, this.itemMeta, this.itemCount);

        for (Map.Entry<Integer, Integer> entry : this.itemEnchantments.entrySet()) {
            item.addEnchantment(Enchantment.getEnchantment(entry.getKey()).setLevel(entry.getValue()));
        }

        return item;
    }
}