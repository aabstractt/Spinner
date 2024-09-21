package it.bitrule.spinner.event;

import cn.nukkit.event.Event;
import cn.nukkit.event.HandlerList;
import it.bitrule.spinner.product.Product;
import it.bitrule.spinner.product.ProductOptions;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;

import java.util.ArrayList;
import java.util.List;

@EqualsAndHashCode(callSuper = true) @Data
public final class MarketSearchProductsEvent extends Event {

    @Getter private static final HandlerList handlers = new HandlerList();

    /**
     * This is the results of the products
     */
    private @NonNull List<Product> results = new ArrayList<>();
}