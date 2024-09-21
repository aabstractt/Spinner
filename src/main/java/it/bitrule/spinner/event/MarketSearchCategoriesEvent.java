package it.bitrule.spinner.event;

import cn.nukkit.event.Event;
import cn.nukkit.event.HandlerList;
import it.bitrule.spinner.category.Category;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;

import java.util.ArrayList;
import java.util.List;

@EqualsAndHashCode(callSuper = true) @Data
public final class MarketSearchCategoriesEvent extends Event {

    @Getter private static final HandlerList handlers = new HandlerList();

    /**
     * This is the results of the categories
     * the key is the category name and the value is the inventory slot
     */
    private @NonNull List<Category> results = new ArrayList<>();
}