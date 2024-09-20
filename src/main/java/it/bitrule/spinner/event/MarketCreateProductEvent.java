package it.bitrule.spinner.event;

import cn.nukkit.Player;
import cn.nukkit.event.Event;
import cn.nukkit.event.HandlerList;
import cn.nukkit.item.Item;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;

@EqualsAndHashCode(callSuper = true) @Data
public final class MarketCreateProductEvent extends Event {

    @Getter private static final HandlerList handlers = new HandlerList();

    /**
     * This is the player that created the item
     */
    private final @NonNull Player source;
    /**
     * This is the item that was created
     */
    private final @NonNull Item item;
}