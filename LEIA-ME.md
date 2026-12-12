# Gabriel&Maria 💙 (app para Android)

Um app de amor que toca uma notificação com a mensagem em dois horários, todo dia:

| Horário | Mensagem |
|---|---|
| 16:47 | 16:47 eu te amo porque tu é tu. 💙 |
| 04:47 | 4:47 eu te amo porque tu é tu. 💙 |

Dentro do app tem um painel para **ligar ou desligar** as notificações (tudo, ou cada horário) e a lista
**Mensagens recebidas**, com o dia e o horário em que cada uma chegou.

- Funciona **sem internet, sem conta e sem custo** (nada de X, WhatsApp ou servidor).
- Só para **Android 8.0 ou mais novo**. Em iPhone não dá para instalar APK.
- O app é pequeno e não usa quase nada de bateria: o Android acorda ele só nos dois horários.

---

## Parte 1: gerar o APK (pelo navegador, uns 10 minutos, grátis)

Você não instala nada no PC. O GitHub monta o app para você.

1. Crie uma conta grátis em **github.com**. Clique em **+ → New repository**, dê o nome `gabriel-maria`,
   marque **Private** (as mensagens são de vocês) e clique em **Create repository**.
2. Descompacte o arquivo `Gabriel-Maria.zip` no seu computador (clique direito → Extrair).
3. Na página do repositório, clique em **uploading an existing file** e arraste para lá **todo o conteúdo**
   da pasta descompactada (a pasta `app`, `settings.gradle`, `build.gradle`, `gradle.properties` etc.).
   Clique em **Commit changes**.
4. **Pasta `.github`:** arquivos que começam com ponto às vezes ficam escondidos e não sobem. Para garantir,
   clique em **Add file → Create new file**, no nome digite exatamente `.github/workflows/build-apk.yml`,
   cole o conteúdo do arquivo `workflow-build-apk.yml` e clique em **Commit changes**.
5. Abra a aba **Actions**. Deve aparecer a execução **Gerar APK** rodando. Se não aparecer, clique em
   **Gerar APK → Run workflow**. Leva de 3 a 6 minutos. Quando ficar com ✅ verde, clique nela.
6. Role até **Artifacts**, clique em **Gabriel-Maria-APK** e salve o zip. Extraia: dentro está o
   **Gabriel-Maria.apk**.

Se ficar ❌: abra a execução que falhou, copie o texto do erro (aparece em vermelho) e me envie.
Eu não consegui rodar a compilação do Android no meu ambiente, então é possível que precise de um ajuste.

## Parte 2: instalar no celular dela

1. Mande o `Gabriel-Maria.apk` para o celular (WhatsApp, Telegram, e-mail, Google Drive ou cabo).
2. Toque no arquivo. O Android vai pedir para permitir "instalar apps desconhecidos" para o app de onde você
   abriu (por exemplo, o WhatsApp ou o Chrome). Permita. O Play Protect pode avisar que o app não é verificado,
   porque ele não está na Play Store: escolha **Instalar mesmo assim**.
3. Abra o **Gabriel&Maria** e **permita as notificações**.
4. Toque em **Ver como a mensagem chega** para testar.
5. Toque em **libere o app da economia de bateria** e escolha **Não otimizar** (ou "Sem restrições").
   Em celulares Xiaomi, Samsung, Motorola, Oppo e similares, vale também liberar a "inicialização
   automática" do app nas configurações. Sem isso, alguns celulares atrasam ou cancelam o alarme.

## Bom saber

- As notificações tocam **no celular onde o app está instalado**. Vocês dois podem instalar, e cada um
  vê o próprio histórico.
- Se o celular estiver **desligado** na hora, aquela mensagem não é entregue depois. Ao ligar, o app volta
  a agendar as próximas sozinho.
- O som da madrugada (04:47) pode acordar. Ela pode desligar só esse horário no painel, ou silenciar o canal
  "Madrugada" nas configurações de notificação do app.
- **Mudar mensagens ou horários:** edite as duas linhas marcadas com `>>> ... <<<` no arquivo
  `app/src/main/java/com/gabrielmaria/amor/Amor.java` (no próprio site do GitHub, pelo lápis) e confirme.
  O GitHub gera um APK novo, que você instala por cima.
- Desinstalar o app apaga o histórico.
