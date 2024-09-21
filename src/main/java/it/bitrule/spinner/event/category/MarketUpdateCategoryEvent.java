package it.bitrule.spinner.event.category;

import cn.nukkit.event.Event;
import cn.nukkit.event.HandlerList;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;

@EqualsAndHashCode(callSuper = true) @Data
public final class MarketUpdateCategoryEvent<T> extends Event {

    @Getter private static final HandlerList handlers = new HandlerList();

    /**
     * The name of the category that was updated
     */
    private final @NonNull String name;
    /**
     * The key of the category that was updated
     */
    private final @NonNull String key;
    /**
     * The value of the category that was updated
     */
    private final @NonNull T value;
}