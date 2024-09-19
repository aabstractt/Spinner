package it.bitrule.spinner.event;

import cn.nukkit.Player;
import cn.nukkit.event.Event;
import cn.nukkit.item.Item;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NonNull;

@EqualsAndHashCode(callSuper = true) @Data
public final class MarketCreateItemEvent extends Event {

    /**
     * This is the player that created the item
     */
    private final @NonNull Player source;
    /**
     * This is the item that was created
     */
    private final @NonNull Item item;
}