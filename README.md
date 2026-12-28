# Launcher Projetor

Tela inicial no estilo Google TV para o meu projetor **HY320**: leve, sem anúncios e feita para ser usada só com o controle remoto.

O launcher de fábrica é pesado para um aparelho com 2 GB de RAM. Este ocupa pouco mais de **200 KB** instalado, não usa internet e mostra o que interessa: os favoritos, os aplicativos, a entrada HDMI e os ajustes do projetor.

![Tela inicial](docs/inicio.png)

![Entradas e ajustes](docs/atalhos.png)

_Imagens feitas no emulador, com os aplicativos padrão do Android._

## Stack

- [Kotlin](https://kotlinlang.org/) com Views nativas e [RecyclerView](https://developer.android.com/develop/ui/views/layout/recyclerview)
- [dadb](https://github.com/mobile-dev-inc/dadb), um cliente ADB, para os ajustes que exigem root
- [JUnit 4](https://junit.org/junit4/) nos testes
- Gradle com Kotlin DSL e R8

## O que ele faz

- **Favoritos e apps** — fileiras navegáveis pelo controle; segurar **OK** favorita, reordena ou abre as informações do app.
- **Luz da projeção** — três níveis para o LED (econômico, equilibrado e máximo). Menos luz significa menos calor e menos ruído da ventoinha.
- **HDMI e ajustes** — entrada HDMI, Bluetooth, Wi-Fi, imagem e projeção, tudo em um cartão.
- **Protetor de tela** — relógio grande que muda de lugar de tempos em tempos, com a tela escurecida.
- **Sobre o projetor** — memória livre e nível do Widevine, que explica a qualidade dos apps de streaming.

## Destaques técnicos

- **Root sem root no app** — o firmware deixa o `adbd` rodando como root; o launcher conversa com ele em `127.0.0.1`, sem nada sair do aparelho.
- **Porta ADB protegida** — como qualquer um na mesma rede poderia controlar o projetor, o launcher fecha a porta 5555 com `iptables` a cada vez que inicia.
- **Botão Home do controle** — alguns firmwares enviam a categoria `HOME.JM`, que o manifesto também declara.

## Arquitetura

```
app/src/main/java/dev/claralivia/projector/
├── home/          tela inicial: fileiras, cartões, destaque e atalhos
├── apps/          aplicativos instalados e favoritos
├── system/        shell root, firewall do ADB e luz da projeção
└── screensaver/   relógio de descanso
```

## Compatibilidade

Testado em um HY320 com Android 13 (Amlogic T950S, 2 GB de RAM, 720p). Roda em Android 8.0 ou superior.

> Existem vários aparelhos vendidos como “HY320”, com chips diferentes. A tela inicial funciona em qualquer um com Android 8+, mas a **luz do LED** e o **firewall** dependem de um firmware com ADB root na porta 5555. Sem isso, o restante continua funcionando.

## Instalação

### 1. No computador

- **JDK 17**
- **Android SDK** com a plataforma 34 e o `adb` (Platform Tools)

```bash
git clone https://github.com/claralivia/launcher-projetor.git
cd launcher-projetor
./gradlew assembleRelease
```

No Windows, use `gradlew.bat`. Se o SDK não for encontrado, crie o arquivo `local.properties` com `sdk.dir=CAMINHO_DO_SDK`.

Opcionalmente, copie para o mesmo arquivo as linhas de [`local.example.properties`](local.example.properties), antes de compilar:

| Campo            | Descrição                                                       |
| ---------------- | --------------------------------------------------------------- |
| `owner.name`     | Nome usado na saudação. Vazio mostra só “Bom dia”.              |
| `adb.allowedMac` | MAC Wi-Fi do computador que continua com acesso ao ADB na rede. |

> Preencha o `adb.allowedMac` se você instala pela rede. Sem ele, a porta ADB fica fechada para todos os computadores depois que o launcher abre.

### 2. No projetor

1. Em **Configurações → Sobre**, pressione **OK** sete vezes em **Número da versão** para liberar as opções do desenvolvedor.
2. Ative a **Depuração USB** ou a **Depuração pela rede**.
3. Anote o IP em **Configurações → Wi-Fi**.

### 3. Instalar e definir como tela inicial

```bash
adb connect IP_DO_PROJETOR:5555
adb install -r app/build/outputs/apk/release/app-release.apk
adb shell cmd package set-home-activity dev.claralivia.projector/.home.HomeActivity
```

Na primeira vez, o projetor pergunta se permite a depuração: marque **Sempre permitir**. Essa permissão é do próprio launcher e é o que faz o controle da luz funcionar.

### 4. Protetor de tela (opcional)

```bash
adb shell settings put secure screensaver_components dev.claralivia.projector/.screensaver.ClockScreensaver
adb shell settings put secure screensaver_enabled 1
```

### Voltar ao launcher de fábrica

```bash
adb uninstall dev.claralivia.projector
adb reboot
```

Se o ADB pela rede estiver fechado, abra **Sobre o projetor → Liberar depuração (15 min)** antes, ou desinstale pelas configurações do próprio projetor.

## Dica

Se o Prime Video ficar sem áudio no seu projetor, force a saída em PCM:

```bash
adb shell settings put global encoded_surround_output 1
adb shell settings put global digital_audio_format 0
```

## Scripts

| Comando                       | Descrição                 |
| ----------------------------- | ------------------------- |
| `./gradlew assembleDebug`     | Gera o APK de depuração   |
| `./gradlew assembleRelease`   | Gera o APK de uso         |
| `./gradlew testDebugUnitTest` | Roda os testes unitários  |
| `./gradlew lintDebug`         | Roda a análise do Android |

## Autor & Contato

Clara Lívia M. de Oliveira. 🧡

<div>
  <a href="https://www.linkedin.com/in/claralivia" target="_blank"><img src="https://img.shields.io/badge/-LinkedIn-FF4500?style=for-the-badge&logo=linkedin&logoColor=white"></a>
  <a href="https://github.com/claralivia" target="_blank"><img src="https://img.shields.io/badge/-GitHub-FF4500?style=for-the-badge&logo=github&logoColor=white"></a>
  <a href="https://www.instagram.com/cclaralivia/" target="_blank"><img src="https://img.shields.io/badge/-Instagram-FF4500?style=for-the-badge&logo=instagram&logoColor=white"></a>
</div>

## Licença

Código sob a licença [MIT](LICENSE).

###### © Clara Lívia, 2026
