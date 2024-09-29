package it.bitrule.spinner.command;

import cn.nukkit.utils.TextFormat;
import it.bitrule.plorex.commands.abstraction.argument.Argument;
import it.bitrule.plorex.commands.abstraction.argument.spec.ArgumentSpec;
import it.bitrule.plorex.commands.abstraction.argument.spec.PermissionSpec;
import it.bitrule.plorex.commands.actor.CommandActor;
import it.bitrule.plorex.commands.util.Predicates;
import it.bitrule.spinner.menu.MainMarketEditorMenu;
import lombok.NonNull;

public final class BlackMarketEditorArgument extends Argument {

    public BlackMarketEditorArgument() {
        super(
                "editor",
                new String[]{"edit"},
                ArgumentSpec.of(
                        "Use /<label>> help",
                        Predicates.alwaysTrue()
                ),
                new PermissionSpec(
                        "spinner.command.blackmarket.editor",
                        "You do not have permission to use this command"
                )
        );
    }

    @Override
    public void execute(@NonNull CommandActor commandActor, @NonNull String s, @NonNull String[] strings) {
        commandActor.toPlayer().ifPresentOrElse(
                source -> {
                    MainMarketEditorMenu menu = new MainMarketEditorMenu();
                    menu.adjustIntern(null);

                    menu.open(source, 1);
                },
                () -> commandActor.sendMessage(TextFormat.RED + "You must be a player to use this command")
        );
    }
}