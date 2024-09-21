package it.bitrule.spinner.product;

import cn.nukkit.item.Item;
import cn.nukkit.item.enchantment.Enchantment;
import it.bitrule.spinner.menu.product.MarketProductOptionsEditorMenu;
import it.bitrule.spuffer.ResolverItemTypeEvent;
import lombok.Data;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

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
    private final int itemId;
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
    private final @NonNull Map<Integer, Integer> itemEnchantments;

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

        for (Map.Entry<Integer, Integer> entry : this.itemEnchantments.entrySet()) {
            item.addEnchantment(Enchantment.getEnchantment(entry.getKey()).setLevel(entry.getValue()));
        }

        String itemTypeKey = this.productOptions.getItemTypeKey();
        if (itemTypeKey == null) return item;

        ResolverItemTypeEvent event = new ResolverItemTypeEvent(itemTypeKey, this.productOptions.getItemTypeValues());
        event.setOutput(item);

        event.call();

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