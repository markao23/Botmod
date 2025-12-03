package org.example.command;

import net.dv8tion.jda.api.EmbedBuilder; // Importe para o Embed
import net.dv8tion.jda.api.entities.channel.Channel;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.EntitySelectInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.interactions.commands.build.CommandData;
import net.dv8tion.jda.api.interactions.commands.build.Commands;
import org.example.service.AutoModService; // Importe o Serviço
import org.jetbrains.annotations.NotNull;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

public class CommandManage extends ListenerAdapter {
    private final List<ICommand> commands = new ArrayList<>();

    public void add(ICommand command) {
        commands.add(command);
    }

    public List<CommandData> getCommandData() {
        List<CommandData> commandDataList = new ArrayList<>();
        for (ICommand command : commands) {
            if (command.getOptions() == null || command.getOptions().isEmpty()) {
                commandDataList.add(Commands.slash(command.getName(), command.getDescription()));
            } else {
                commandDataList.add(Commands.slash(command.getName(), command.getDescription())
                        .addOptions(command.getOptions()));
            }
        }
        return commandDataList;
    }

    @Override
    public void onSlashCommandInteraction(@NotNull SlashCommandInteractionEvent event) {
        for (ICommand command : commands) {
            if (command.getName().equals(event.getName())) {
                command.execute(event);
                return;
            }
        }
    }

    @Override
    public void onEntitySelectInteraction(EntitySelectInteractionEvent event) {
        if (!event.getComponentId().equals("menu_conectar_canal")) return;

        try {
            Channel canalSelecionado = event.getMentions().getChannels().get(0);
            String idDoCanal = canalSelecionado.getId();
            String idDoServidor = event.getGuild().getId();

            // Salva na memória
            AutoModService.setCanalLog(idDoServidor, idDoCanal);

            // Atualiza o Embed para VERDE (Ativado)
            EmbedBuilder novoEmbed = new EmbedBuilder();
            novoEmbed.setTitle("🛡️ Painel de Segurança");
            novoEmbed.setDescription("✅ **Configurado!**\n\n" +
                    "**Status Atual:**\n" +
                    "> 🟢 **Sistema:** `ATIVADO`\n" +
                    "> 🔗 **Canal:** " + canalSelecionado.getAsMention());
            novoEmbed.setColor(Color.GREEN);

            if (event.getGuild().getIconUrl() != null) novoEmbed.setThumbnail(event.getGuild().getIconUrl());

            event.editMessageEmbeds(novoEmbed.build()).queue();
            System.out.println("✅ ATIVADO: Canal " + canalSelecionado.getName() + " salvo na memória.");

        } catch (Exception e) {
            event.reply("❌ Erro ao salvar.").setEphemeral(true).queue();
        }
    }

    // --- AQUI ESTÁ A CORREÇÃO DO BOTÃO ---
    @Override
    public void onButtonInteraction(ButtonInteractionEvent event) {
        if (event.getComponentId().equals("btn_reset_mod")) {

            String serverId = event.getGuild().getId();

            // 1. FORÇA A REMOÇÃO DA MEMÓRIA
            AutoModService.removeConfig(serverId);

            System.out.println("🗑️ LIMPANDO MEMÓRIA: Configuração removida para o servidor " + serverId);

            // 2. Cria Embed de "Desativado" (Vermelho)
            EmbedBuilder embedReset = new EmbedBuilder();
            embedReset.setTitle("🛡️ Painel de Segurança");
            embedReset.setDescription("🗑️ **Configuração Apagada!**\n\n" +
                    "**Status Atual:**\n" +
                    "> 🔴 **Sistema:** `Desativado` (O Bot não vai mais punir)\n" +
                    "> 🔗 **Canal:** `Nenhum`\n\n" +
                    "🔽 Selecione um canal se quiser ligar novamente:");
            embedReset.setColor(Color.decode("#2f3136")); // Cinza/Vermelho escuro

            // 3. Edita a mensagem para confirmar visualmente
            event.editMessageEmbeds(embedReset.build()).queue();
        }
    }
}