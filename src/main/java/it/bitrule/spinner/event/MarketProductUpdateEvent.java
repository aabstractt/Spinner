package it.bitrule.spinner.event;

import cn.nukkit.Player;
import cn.nukkit.event.Event;
import cn.nukkit.event.HandlerList;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;

import java.util.UUID;

@EqualsAndHashCode(callSuper = true) @Data
public final class MarketProductUpdateEvent extends Event {

    @Getter private static final @NonNull HandlerList handlers = new HandlerList();

    /**
     * The player that is updating the market item
     */
    private final @NonNull Player source;
    /**
     * The unique identifier of the product
     */
    private final @NonNull UUID productId;
}