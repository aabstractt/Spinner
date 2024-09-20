package it.bitrule.spinner.event;

import cn.nukkit.event.Event;
import cn.nukkit.event.HandlerList;
import it.bitrule.spinner.product.Product;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@EqualsAndHashCode(callSuper = true) @Data
public final class MarketRetrieveProductsEvent extends Event {

    @Getter private static final HandlerList handlers = new HandlerList();

    /**
     * This is the results of the products
     */
    private @NonNull List<Product> results = new ArrayList<>();
    /**
     * This is the categories of the products
     */
    private @NonNull Map<String, Integer> categories = new HashMap<>();
}