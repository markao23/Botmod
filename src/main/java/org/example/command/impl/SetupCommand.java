package org.example.command.impl;

import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.components.buttons.Button;
import net.dv8tion.jda.api.interactions.components.buttons.ButtonStyle;
import net.dv8tion.jda.api.interactions.components.selections.EntitySelectMenu;
import net.dv8tion.jda.api.interactions.commands.build.OptionData;
import org.example.command.ICommand;
import org.example.service.AutoModService;

import java.awt.Color;
import java.util.List;

public class SetupCommand implements ICommand {

    @Override
    public String getName() {
        return "setup";
    }

    @Override
    public String getDescription() {
        return "Painel avançado de configuração do AutoMod";
    }

    @Override
    public List<OptionData> getOptions() {
        return null; 
    }

    @Override
    public void execute(SlashCommandInteractionEvent event) {
        // 1. Segurança: Verifica se é Admin
        if (!event.getMember().hasPermission(Permission.ADMINISTRATOR)) {
            event.reply("⛔ **Acesso Negado:** Apenas administradores podem configurar o sistema.")
                    .setEphemeral(true)
                    .queue();
            return;
        }

        String guildId = event.getGuild().getId();
        
        // --- Recuperando dados do Banco/Service ---
        String canalLogId = AutoModService.getCanalLog(guildId);
        String cargoMuteId = AutoModService.getCargoMute(guildId); // Imagine que você criou esse método
        boolean isAntiLinkOn = AutoModService.isAntiLinkAtivo(guildId); // Imagine que você criou esse método
        boolean isAntiCapsOn = AutoModService.isAntiCapsAtivo(guildId); // Imagine que você criou esse método

        // --- Lógica Visual do Embed ---
        String statusTexto = (canalLogId != null) ? "\uD83D\uDFE2 **Sistema Ativo**" : "\uD83D\uDD34 **Sistema Parcialmente Inativo**";
        Color corEmbed = (canalLogId != null) ? Color.GREEN : Color.decode("#2f3136");

        // Formatação das Strings (Correção do seu bug de duplicação)
        String canalLogTexto = (canalLogId != null) ? "<#" + canalLogId + ">" : "`Não definido`";
        String cargoMuteTexto = (cargoMuteId != null) ? "<@&" + cargoMuteId + ">" : "`Não definido`";
        
        // Ícones para os módulos
        String statusAntiLink = isAntiLinkOn ? "✅ Ativado" : "❌ Desativado";
        String statusAntiCaps = isAntiCapsOn ? "✅ Ativado" : "❌ Desativado";

        EmbedBuilder embed = new EmbedBuilder();
        embed.setTitle("\uD83D\uDEE1\uFE0F Painel de Controle - AutoMod");
        embed.setDescription("Use os menus abaixo para configurar a segurança do servidor.\n\n" +
                "**Estado Atual:**\n" +
                "> Status Geral: " + statusTexto + "\n" +
                "> \uD83D\uDCDD Canal de Logs: " + canalLogTexto + "\n" +
                "> \uD83D\uDD07 Cargo de Mute: " + cargoMuteTexto + "\n\n" +
                "**Módulos de Proteção:**\n" +
                "> \uD83D\uDD17 Anti-Link: " + statusAntiLink + "\n" +
                "> \uD83D\uDD20 Anti-Caps: " + statusAntiCaps);
        
        embed.setColor(corEmbed);

        if (event.getGuild().getIconUrl() != null) {
            embed.setThumbnail(event.getGuild().getIconUrl());
        }
        embed.setFooter("Configure clicando abaixo • AutoMod v2.0", event.getJDA().getSelfUser().getAvatarUrl());

        // 

        // --- COMPONENTES (Botões e Menus) ---

        // 1. Menu para selecionar Canal de LOGS
        EntitySelectMenu channelSelect = EntitySelectMenu.create("menu_setup_canal", EntitySelectMenu.SelectTarget.CHANNEL)
                .setPlaceholder("\uD83D\uDCDD Selecione o Canal de Logs")
                .setChannelTypes(net.dv8tion.jda.api.entities.channel.ChannelType.TEXT) // Filtra apenas texto
                .setMaxValues(1)
                .build();

        // 2. Menu para selecionar Cargo de MUTE (NOVIDADE)
        EntitySelectMenu roleSelect = EntitySelectMenu.create("menu_setup_role", EntitySelectMenu.SelectTarget.ROLE)
                .setPlaceholder("\uD83D\uDD07 Selecione o Cargo de Mute")
                .setMaxValues(1)
                .build();

        // 3. Botões de Toggle (NOVIDADE)
        // Definimos a cor do botão baseada no estado atual (Verde se ativo, Cinza se inativo)
        Button btnAntiLink = isAntiLinkOn ? 
                Button.success("btn_toggle_antilink", "Anti-Link: ON") : 
                Button.secondary("btn_toggle_antilink", "Anti-Link: OFF");

        Button btnAntiCaps = isAntiCapsOn ? 
                Button.success("btn_toggle_anticaps", "Anti-Caps: ON") : 
                Button.secondary("btn_toggle_anticaps", "Anti-Caps: OFF");
        
        Button btnReset = Button.danger("btn_reset_mod", "\uD83D\uDDD1\uFE0F Resetar Tudo");

        // 4. Envia tudo
        event.replyEmbeds(embed.build())
                .addActionRow(channelSelect) // Linha 1: Canais
                .addActionRow(roleSelect)    // Linha 2: Cargos
                .addActionRow(btnAntiLink, btnAntiCaps, btnReset) // Linha 3: Botões
                .setEphemeral(true)
                .queue();
    }
}