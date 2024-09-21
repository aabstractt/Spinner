package it.bitrule.spinner.event.category;

import cn.nukkit.Player;
import cn.nukkit.event.Cancellable;
import cn.nukkit.event.Event;
import cn.nukkit.event.HandlerList;
import cn.nukkit.item.Item;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;

@EqualsAndHashCode(callSuper = true) @Data
public final class MarketCreateCategoryEvent extends Event implements Cancellable {

    @Getter private static final HandlerList handlers = new HandlerList();

    /**
     * The player that is creating the category
     */
    private final @NonNull Player source;
    /**
     * The name of the category
     */
    private final @NonNull String name;
    /**
     * The item that represents the category
     */
    private final @NonNull Item item;
}