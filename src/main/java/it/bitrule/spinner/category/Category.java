package it.bitrule.spinner.category;

import cn.nukkit.item.Item;
import cn.nukkit.item.enchantment.Enchantment;
import cn.nukkit.utils.TextFormat;
import lombok.Data;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Data
public final class Category {

    /**
     * The name of the category
     */
    private final @NonNull String name;
    /**
     * The display name of the category
     */
    private @Nullable String displayName;
    /**
     * The slot where the category is located
     */
    private int slot = -1;
    /**
     * The item id of this product
     */
    private int itemId;
    /**
     * The item meta of this product
     */
    private int itemMeta;
    /**
     * The item count of this product
     */
    private int itemCount;
    /**
     * The item name of this product
     */
    private final @NonNull Map<Integer, Integer> itemEnchantments = new HashMap<>();

    /**
     * Adapt the fields to a nukkit item
     * @return the nukkit item
     */
    public @NonNull Item toNukkitItem() {
        Item item = Item.get(this.itemId, this.itemMeta, this.itemCount);

        for (Map.Entry<Integer, Integer> entry : this.itemEnchantments.entrySet()) {
            item.addEnchantment(Enchantment.getEnchantment(entry.getKey()).setLevel(entry.getValue()));
        }

        item.setCustomName(TextFormat.colorize("&r&9" + Objects.requireNonNullElse(this.displayName, this.name)));

        return item;
    }

    /**
     * Serialize the category to a map
     * @return the map
     */
    public @NonNull Map<String, Object> serialize() {
        return Map.of(
                "item", Map.of(
                        "id", this.itemId,
                        "meta", this.itemMeta,
                        "count", this.itemCount,
                        "enchantments", this.itemEnchantments
                ),
                "display-name", Objects.requireNonNullElse(this.displayName, ""),
                "slot", this.slot
        );
    }
}