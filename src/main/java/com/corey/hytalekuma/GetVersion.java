package com.corey.hytalekuma;

import com.hypixel.hytale.protocol.GameMode;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.CommandBase;

import javax.annotation.Nonnull;

public class GetVersion extends CommandBase {
    private final String pluginName;
    private final String pluginVersion;

    public GetVersion(String pluginName, String pluginVersion) {
        super("hytalekuma", "Prints the version of " + pluginName);
        this.setPermissionGroup(GameMode.Adventure); // Allows the command to be used by anyone, not just OP
        this.pluginName = pluginName;
        this.pluginVersion = pluginVersion;
    }

    @Override
    protected void executeSync(@Nonnull CommandContext ctx) {
        ctx.sendMessage(Message.raw("HytaleKuma is on v" + pluginVersion + "."));
    }
}
