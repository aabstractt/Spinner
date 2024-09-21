package it.bitrule.spinner.event.category;

import cn.nukkit.Player;
import cn.nukkit.event.Cancellable;
import cn.nukkit.event.Event;
import cn.nukkit.event.HandlerList;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;

@EqualsAndHashCode(callSuper = true) @Data
public final class MarketDeleteCategoryEvent extends Event implements Cancellable {

    @Getter private static final HandlerList handlers = new HandlerList();

    /**
     * This is the player that removed the item
     */
    private final @NonNull Player source;
    /**
     * This is the name of the category that was removed
     */
    private final String name;
}