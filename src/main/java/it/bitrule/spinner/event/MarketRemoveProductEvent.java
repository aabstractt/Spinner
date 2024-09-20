package it.bitrule.spinner.event;

import cn.nukkit.Player;
import cn.nukkit.event.Cancellable;
import cn.nukkit.event.Event;
import cn.nukkit.event.HandlerList;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;

import java.util.UUID;

@EqualsAndHashCode(callSuper = true) @Data
public final class MarketRemoveProductEvent extends Event implements Cancellable {

    @Getter private static final HandlerList handlers = new HandlerList();

    /**
     * This is the player that removed the item
     */
    private final @NonNull Player source;
    /**
     * This is the unique identifier of the item that was removed
     */
    private final @NonNull UUID productId;
}