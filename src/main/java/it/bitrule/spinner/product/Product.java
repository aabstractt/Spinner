package it.bitrule.spinner.product;

import java.util.*;

import lombok.EqualsAndHashCode;
import org.jetbrains.annotations.Nullable;

import lombok.Data;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor @Data @EqualsAndHashCode
public class Product {

    /**
     * The unique id of this product
     */
    private final @NonNull UUID uniqueId;
    /**
     * The product info of this product
     */
    private final @NonNull ProductInfo productInfo;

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
                "type-key", Objects.requireNonNullElse(this.itemTypeKey, ""),
                "type-values", this.itemTypeValues,
                "cost", this.cost,
                "slot", this.slot,
                "category", Objects.requireNonNullElse(this.category, ""),
                "item", this.productInfo.serialize()
        );
    }
}