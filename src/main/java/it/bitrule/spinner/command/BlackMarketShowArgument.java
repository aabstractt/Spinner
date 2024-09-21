package it.bitrule.spinner.command;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.utils.TextFormat;
import it.bitrule.plorex.commands.abstraction.argument.Argument;
import it.bitrule.plorex.commands.abstraction.argument.spec.ArgumentSpec;
import it.bitrule.plorex.commands.abstraction.argument.spec.PermissionSpec;
import it.bitrule.plorex.commands.actor.CommandActor;
import it.bitrule.plorex.commands.util.Predicates;
import it.bitrule.spinner.menu.MarketCategorySelectorMenu;
import lombok.NonNull;

public final class BlackMarketShowArgument extends Argument {

    public BlackMarketShowArgument() {
        super(
                "show",
                new String[0],
                ArgumentSpec.of(
                        "Use /<label>> help",
                        Predicates.is(1),
                        ArgumentSpec.string("player")
                ),
                new PermissionSpec(
                        "spinner.command.blackmarket.show",
                        "You do not have permission to use this command"
                )
        );
    }

    @Override
    public void execute(@NonNull CommandActor commandActor, @NonNull String s, @NonNull String[] args) {
        if (commandActor.toPlayer().isPresent()) {
            commandActor.sendMessage(TextFormat.RED + "This command can only be executed by the console");

            return;
        }

        Player target = Server.getInstance().getPlayer(args[0]);
        if (target == null) {
            commandActor.sendMessage(TextFormat.RED + "Player not found");

            return;
        }

        MarketCategorySelectorMenu menu = new MarketCategorySelectorMenu();

        menu.adjustIntern();
        menu.open(target, 1);
    }
}