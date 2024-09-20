package it.bitrule.spinner.product;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.jetbrains.annotations.Nullable;

import lombok.Data;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor @Data
public class ProductTracker {

    /**
     * The category of the product
     */
    private @Nullable String category = null;

    /**
     * The key of the item type of this product
     */
    private @Nullable String itemTypeKey = null;
    /**
     * The values of the item type of this product
     * We allow many values because if is a type of 'Custom Enchants' we can have many values
     */
    private final @NonNull List<String> itemTypeValues = new ArrayList<>();
    /**
     * The cost in points of this product
     * If the cost is -1, the item is not buyable
     */
    private int cost = -1;
    /**
     * The slot of this product
     */
    private int slot = -1;

    /**
     * This method is used to serialize the tracker
     * @return The serialized tracker
     */
    public @NonNull Map<String, Object> serialize() {
        return Map.of(
            "type-key", this.itemTypeKey,
            "type-values", this.itemTypeValues,
            "cost", this.cost,
            "slot", this.slot
        );
    }
}