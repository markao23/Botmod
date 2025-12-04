package org.example.service;

import net.dv8tion.jda.api.entities.Member;

import java.util.HashMap;
import java.util.Map;

public class AutoModService {

    // BANCO DE DADOS NA MEMÓRIA (Se reiniciar o bot, perde os dados)
    // É essencial ter o "= new HashMap<>();" no final, senão dá o erro que você viu.
    private static final Map<String, String> canalLogMap = new HashMap<>();
    private static final Map<String, String> cargoMuteMap = new HashMap<>();
    private static final Map<String, Boolean> antiLinkMap = new HashMap<>();
    private static final Map<String, Boolean> antiCapsMap = new HashMap<>();
    private static final Map<String, UserSpamData> spamMap = new HashMap<>();
    private static final int LIMITE_MENSAGENS = 5;
    private static final long TEMPO_LIMITE_MS = 5000;
    private static class UserSpamData {
        long timestampPrimeiraMensagem;
        int contagem;

        public UserSpamData(long timestamp) {
            this.timestampPrimeiraMensagem = timestamp;
            this.contagem = 1;
        }
    }

    // --- GETTERS E SETTERS (Canal e Cargo) ---

    public static void setCanalLog(String guildId, String channelId) {
        canalLogMap.put(guildId, channelId);
    }

    public static String getCanalLog(String guildId) {
        return canalLogMap.get(guildId);
    }

    public static void setCargoMute(String guildId, String roleId) {
        cargoMuteMap.put(guildId, roleId);
    }

    public static String getCargoMute(String guildId) {
        return cargoMuteMap.get(guildId);
    }

    // --- LOGICA DOS BOOLEANS (Ligado/Desligado) ---

    public static void setAntiLink(String guildId, boolean ativo) {
        antiLinkMap.put(guildId, ativo);
    }

    public static boolean isAntiLinkAtivo(String guildId) {
        // Se não tiver nada salvo, retorna false (padrão)
        return antiLinkMap.getOrDefault(guildId, false);
    }

    public static void setAntiCaps(String guildId, boolean ativo) {
        antiCapsMap.put(guildId, ativo);
    }

    public static boolean isAntiCapsAtivo(String guildId) {
        return antiCapsMap.getOrDefault(guildId, false);
    }

    public static void removeConfig(String guildId) {
        canalLogMap.remove(guildId);
        cargoMuteMap.remove(guildId);
        antiLinkMap.remove(guildId);
        antiCapsMap.remove(guildId);
    }

    // --- LÓGICA DE SPAM (Simplificada para exemplo) ---
    public static boolean isSpam(Member member) {
        if (member.getUser().isBot()) {
            return false;
        }

        String guildid = member.getGuild().getId();
        String userId = member.getId();
        String key = guildid + ":" + userId;
        long agora = System.currentTimeMillis();

        if (spamMap.containsKey(key)) {
            UserSpamData dados = spamMap.get(key);
            if (agora - dados.timestampPrimeiraMensagem < TEMPO_LIMITE_MS) {
                dados.contagem++;
                if (dados.contagem > LIMITE_MENSAGENS) {
                    return true;
                }
            } else {
                dados.timestampPrimeiraMensagem = agora;
                dados.contagem = 1;
            }
        } else {
            spamMap.put(key, new UserSpamData(agora));
        }
        return false;
    }
}