package org.example;

import io.github.cdimascio.dotenv.Dotenv;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.entities.Activity;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.interactions.commands.build.CommandData;
import net.dv8tion.jda.api.requests.GatewayIntent;
import org.example.command.CommandManage;
import org.example.command.impl.PingCommand;
import org.example.command.impl.SetupCommand;
import org.example.event.AutoModListener;

import java.util.List;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        System.out.println("⏳ Iniciando bot...");

        Dotenv config = Dotenv.load();
        String token = config.get("TOKEN");
        String mode = config.get("MODE", "DEV");
        String guildId = config.get("GUILD_ID");

        // 1. Configura o Manager
        CommandManage manager = new CommandManage();
        manager.add(new PingCommand());
        manager.add(new SetupCommand());
        // manager.add(new OutroCommand());

        // DEBUG: Mostra quantos comandos foram carregados na memória
        List<CommandData> commandDataList = manager.getCommandData();
        System.out.println("✅ Comandos carregados no Java: " + commandDataList.size());
        if (commandDataList.isEmpty()) {
            System.err.println("❌ ERRO: Você esqueceu de dar manager.add() nos comandos!");
        }

        // 2. Inicia o JDA
        JDA bot = JDABuilder.createDefault(token)
                .enableIntents(GatewayIntent.GUILD_MEMBERS, GatewayIntent.MESSAGE_CONTENT)
                .addEventListeners(manager)
                .addEventListeners(new AutoModListener())
                .setActivity(Activity.playing("Moderando server Cyberpunk Brasil"))
                .build();

        // 3. Espera conectar
        bot.awaitReady();
        System.out.println("✅ Conectado como: " + bot.getSelfUser().getName());

        // 4. Registro dos Comandos (A PARTE CRÍTICA)
        if (mode.equalsIgnoreCase("DEV")) {
            System.out.println("🔧 Modo DEV detectado.");

            if (guildId == null || guildId.isEmpty()) {
                System.err.println("❌ ERRO: GUILD_ID está vazio no arquivo .env!");
                return;
            }

            Guild guild = bot.getGuildById(guildId);

            if (guild == null) {
                System.err.println("❌ ERRO CRÍTICO: O bot não encontrou o servidor com ID: " + guildId);
                System.err.println("   -> Verifique se o ID está certo.");
                System.err.println("   -> Verifique se o bot REALMENTE está dentro desse servidor.");
            } else {
                System.out.println("🔄 Registrando comandos no servidor: " + guild.getName());

                // Registra e imprime sucesso ou erro
                guild.updateCommands().addCommands(commandDataList).queue(
                        success -> System.out.println("✅ SUCESSO! Comandos enviados para o servidor."),
                        error -> System.err.println("❌ FALHA ao enviar comandos: " + error.getMessage())
                );
            }

        } else {
            System.out.println("🌍 Modo PROD: Registrando globalmente...");
            bot.updateCommands().addCommands(commandDataList).queue();
        }
    }
}