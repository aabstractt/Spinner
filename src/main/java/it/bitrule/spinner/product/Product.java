package it.bitrule.spinner.product;

import cn.nukkit.Server;
import cn.nukkit.item.Item;
import cn.nukkit.item.enchantment.Enchantment;
import cn.nukkit.utils.TextFormat;
import it.bitrule.spinner.menu.product.MarketProductOptionsEditorMenu;
import it.bitrule.spuffer.ResolverItemTypeEvent;
import lombok.Data;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

@Data
public final class Product {

    /**
     * The unique id of this product
     */
    private final @NonNull UUID uniqueId;
    /**
     * The options of this product
     */
    private final @NonNull ProductOptions productOptions;
    /**
     * The display name of this product
     */
    private final @Nullable String displayName;
    /**
     * The lore of this product
     */
    private final @NonNull List<String> lore;
    /**
     * The item id of this product
     */
    private final @NonNull String itemId;
    /**
     * The item meta of this product
     */
    private final int itemMeta;
    /**
     * The item count of this product
     */
    private final int itemCount;
    /**
     * The item name of this product
     */
    private final @NonNull List<Map<String, Integer>> itemEnchantments;

    /**
     * The options editor menu for this product
     */
    private @Nullable MarketProductOptionsEditorMenu optionsEditorMenu;

    /**
     * Adapt the fields to a nukkit item
     * @return the nukkit item
     */
    public @NonNull Item toNukkitItem() {
        Item item = Item.get(this.itemId, this.itemMeta, this.itemCount);

        for (Map<String, Integer> enchantment : this.itemEnchantments) {
            item.addEnchantment(Enchantment.getEnchantment(enchantment.get("id")).setLevel(enchantment.get("level")));
        }

        item.setLore(this.lore.toArray(new String[0]));

        if (this.displayName != null) item.setCustomName(TextFormat.colorize("&r" + this.displayName));

        String itemTypeKey = this.productOptions.getItemTypeKey();
        if (itemTypeKey == null) return item;

        ResolverItemTypeEvent event = new ResolverItemTypeEvent(itemTypeKey, this.productOptions.getItemTypeValues());
        event.setOutput(item);

        Server.getInstance().getPluginManager().callEvent(event);

        return Optional.ofNullable(event.getOutput()).orElse(item);
    }

    /**
     * This method is used to serialize the product info
     * @return The serialized product info
     */
    public @NonNull Map<String, Object> serialize() {
        return Map.of(
                "id", this.itemId,
                "meta", this.itemMeta,
                "count", this.itemCount,
                "enchantments", this.itemEnchantments,
                "options", this.productOptions.serialize()
        );
    }
}