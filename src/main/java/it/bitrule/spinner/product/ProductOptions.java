package it.bitrule.spinner.product;

import java.util.*;

import lombok.EqualsAndHashCode;
import org.jetbrains.annotations.Nullable;

import lombok.Data;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor @Data @EqualsAndHashCode
public class ProductOptions {

    /**
     * The category of the product
     */
    private @Nullable String category = null;

    /**
     * The key of the item type of the product
     */
    private @Nullable String itemTypeKey = null;
    /**
     * The values of the item type of the product
     * We allow many values because if is a type of 'Custom Enchants' we can have many values
     */
    private final @NonNull List<String> itemTypeValues = new ArrayList<>();
    /**
     * The cost in points of the product
     * If the cost is -1, the item is not buyable
     */
    private int cost = -1;
    /**
     * The slot of the product
     */
    private int slot = -1;

    /**
     * This method is used to serialize the options
     * @return The serialized options
     */
    public @NonNull Map<String, Object> serialize() {
        return Map.of(
                "type-key", Objects.requireNonNullElse(this.itemTypeKey, ""),
                "type-values", this.itemTypeValues,
                "cost", this.cost,
                "slot", this.slot,
                "category", Objects.requireNonNullElse(this.category, "")
        );
    }
}