package org.example.command.impl;

import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.build.OptionData;
import org.example.command.ICommand;

import java.util.List;

public class PingCommand implements ICommand {

    @Override
    public String getName() {
        return "ping";
    }

    @Override
    public String getDescription() {
        return "calcula a latencia do bot";
    }

    @Override
    public List<OptionData> getOptions() {
        return null;
    }

    @Override
    public void execute(SlashCommandInteractionEvent event) {
        long latencia = event.getJDA().getGatewayPing();
        event.reply("🏓 Pong! Latência: " + latencia + "ms").queue();
    }
}