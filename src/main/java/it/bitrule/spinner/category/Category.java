package it.bitrule.spinner.category;

import cn.nukkit.item.Item;
import cn.nukkit.item.enchantment.Enchantment;
import cn.nukkit.utils.TextFormat;
import lombok.Data;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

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
    private @NonNull String itemId;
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
    private final @NonNull List<Map<String, Integer>> itemEnchantments = new ArrayList<>();

    /**
     * Adapt the fields to a nukkit item
     * @return the nukkit item
     */
    public @NonNull Item toNukkitItem() {
        Item item = Item.get(this.itemId, this.itemMeta, this.itemCount);

        for (Map<String, Integer> enchantment : this.itemEnchantments) {
            item.addEnchantment(Enchantment.getEnchantment(enchantment.get("id")).setLevel(enchantment.get("level")));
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