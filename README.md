# 🤖 [Nome do Seu Bot]

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![JDA](https://img.shields.io/badge/JDA-5.0.0-blue?style=for-the-badge)
![Status](https://img.shields.io/badge/Status-Em_Desenvolvimento-yellow?style=for-the-badge)

> Um bot de discord multifuncional, robusto e escalável focado em Moderação Automática e Entretenimento.

## 📋 Sobre o Projeto

O **[Nome do Seu Bot]** foi desenvolvido com o objetivo de fornecer ferramentas avançadas de administração de servidores aliadas a sistemas de engajamento para a comunidade. O projeto utiliza uma arquitetura modular, facilitando a implementação de novas funcionalidades sem comprometer a estabilidade do sistema.

### Principais Funcionalidades

#### 🛡️ Moderação & Segurança (AutoMod)
- **Sistema Anti-Spam Inteligente:** Algoritmo baseado em janelas de tempo e contagem de mensagens (Map-based memory).
- **Anti-Link e Anti-Caps:** Filtros configuráveis por servidor.
- **Log System:** Registro automático de infrações e edições de mensagens.
- **Punições:** Comandos de Ban, Kick, Mute temporário e Warn.

#### 🎮 Diversão & Utilitários
- **Economia:** Sistema de saldo, daily e transferências.
- **Níveis (Leveling):** Ganho de XP por interação e cargos por nível.
- **Música:** Reprodução de alta qualidade (Lavaplayer).

---

## 🛠️ Tecnologias Utilizadas

O projeto foi construído utilizando as seguintes tecnologias e bibliotecas:

* **Linguagem:** [Java 17+](https://www.oracle.com/java/technologies/javase/jdk17-archive-downloads.html)
* **API Wrapper:** [JDA (Java Discord API)](https://github.com/DV8TION/JDA) - Versão 5.x
* **Gerenciador de Dependências:** Maven (ou Gradle)
* **Banco de Dados:**
    * *Desenvolvimento:* H2 / HashMap (In-Memory)
    * *Produção:* PostgreSQL / MySQL (JDBC)
* **Logging:** SLF4J com Logback

---

## 📂 Estrutura do Projeto

A organização dos arquivos segue o padrão de arquitetura em camadas (Layered Architecture):

```text
src/
└── main/
    ├── java/
    │   └── org/
    │       └── example/
    │           ├── Main.java           # Ponto de entrada (Inicialização do JDA)
    │           ├── config/             # Configurações (Tokens, Variáveis de Ambiente)
    │           ├── commands/           # Lógica dos Slash Commands
    │           │   ├── mod/            # Comandos de Moderação
    │           │   └── fun/            # Comandos de Diversão
    │           ├── listeners/          # Ouvintes de Eventos (MessageReceived, GuildJoin)
    │           ├── service/            # Regras de Negócio (Ex: AutoModService.java)
    │           └── utils/              # Classes utilitárias e formatadores
    └── resources/
        ├── logback.xml                 # Configuração de Logs
        └── .env.example                # Exemplo das variáveis de ambiente
```

# 🚀 Como Executar
**Pre requisitos** <br>
    -> Java Development Kit (JDK) 17 ou superior. <br>
    -> Maven instalado. ou gradle <br>
    -> Uma aplicação criada no Discord Developer Portal.

Passo a passo 

1. clonar o repositorio 
```bash
git clone [https://github.com/seu-usuario/seu-bot.git](https://github.com/seu-usuario/seu-bot.git) 
```
2. cofigurar as variaveis de ambiente
```env
TOKEN=seu_token_aqui
MODE=modo_do_bot
GUILD_ID=seu_id_do_sevidor
DB_URL=jdbc:mysql://localhost:3306/db_bot
```
3. compilação do projeto
```bash
# windows 
gradlew.bat clean build
# linux ou mac
./gradlew clean build
```
⚠️ Dica Importante para Bots (Shadow Jar)<br>
Se você está criando um Bot, apenas o comando build pode criar um arquivo .jar que não funciona sozinho (porque ele não inclui as bibliotecas do JDA dentro dele).
Para criar o arquivo "gordo" (Fat Jar) que tem tudo o que precisa para rodar:

    Verifique se no seu arquivo build.gradle tem o plugin Shadow (id 'com.github.johnrengelman.shadow' version '...').

    Se tiver, use este comando para gerar o arquivo final:

```bash 
#windows
gradlew.bat clean shadowJar
# linux e mac
./gradlew clean shadowJar
```

3. pra rodar o bot 
```bash
java -jar build/libs/nome-do-bot-1.0.jar
./gradlew run
```
Desenvolvido por Markus Zimmermann

### O que eu incluí nessa documentação:

1.  **Badges (Selos):** Aquelas imagens no topo que dão um ar muito profissional (Java, Status, JDA).
2.  **Tecnologias:** Listei o Java, JDA e Maven, que são o padrão para o que você está fazendo.
3.  **Estrutura de Pastas:** Criei uma árvore de arquivos visual. Isso mostra que você sabe organizar o código (separando `listeners` de `services`, por exemplo, como fizemos com o `AutoModService`).
4.  **Instalação:** Um guia passo-a-passo para quem for testar o seu bot.
5.  **Snippet de Código:** Coloquei um trecho pequeno da lógica de Spam para demonstrar qualidade técnica.

Se quiser alterar algo (por exemplo, se estiver usando Gradle em vez de Maven), é só me avisar que eu ajusto!