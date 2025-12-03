package org.example.event;

import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.example.service.AutoModService;

import java.util.concurrent.TimeUnit;

public class AutoModListener extends ListenerAdapter{
    @Override
    public void onMessageReceived(MessageReceivedEvent event) {
        if (event.getAuthor().isBot() || !event.isFromGuild()) {
            return;
        }
        Member member = event.getMember();

        // if (member.hasPermission(Permission.ADMINISTRATOR)) return;

        String guildId = event.getGuild().getId();
        String channelId = event.getChannel().getId();
        String rawMessage = event.getMessage().getContentRaw();
        String canalProtegidoId = AutoModService.getCanalLog(guildId);

        if (canalProtegidoId == null)
            return;

        if (!canalProtegidoId.equals(channelId))
            return;

        if (AutoModService.isAntiLinkAtivo(guildId)) {
            if (rawMessage.contains("http://") || rawMessage.contains("https://")
                    || rawMessage.contains("discord.gg/")) {
                deletarEAvisar(event, "🔗 **Links não são permetidos aqui!**");
                return;
            }
        }

        if (AutoModService.isAntiCapsAtivo(guildId)) {
            if (rawMessage.length() > 5 && isCapsExcessivo(rawMessage)) {
                deletarEAvisar(event, "📢 **Não grite! Desligue o Caps Lock.**");
                return;
            }
        }

        if (AutoModService.isSpam(member)) {
            deletarEAvisar(event, "⛔ **Pare de fazer Spam!** Aguarde um pouco.");
            System.out.println("🔨 Spam punido no canal: " + event.getChannel().getName());
        }
    }

    private void deletarEAvisar(MessageReceivedEvent event, String motivo) {
        event.getMessage().delete().queue();
        event.getChannel().sendMessage(event.getAuthor().getAsMention() + " " + motivo)
                .queue(msg -> msg.delete().queueAfter(3, TimeUnit.SECONDS));
    }
    
    private boolean isCapsExcessivo(String mensagem) {
        int maiusculas = 0;
        int letrasTotais = 0;

        for (char c : mensagem.toCharArray()) {
            if (Character.isLetter(c)) {
                letrasTotais++;
                if (Character.isUpperCase(c)) {
                    maiusculas++;
                }
            }
        }
        return letrasTotais > 0 && ((double) maiusculas / letrasTotais) > 0.7; 
    }
}