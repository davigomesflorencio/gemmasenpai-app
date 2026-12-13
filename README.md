![GemmaSenpai](docs/banner-v2.png)

# GemmaSenpai

App de animes em Kotlin Multiplatform + Compose Multiplatform (Android e iOS), construído com o [Kotlin Toolchain](https://kotlin-toolchain.org/dev/).

O usuário digita um pedido em linguagem natural (ex.: "animes cyberpunk curtos"). O back-end devolve a interface em JSON [A2UI](https://a2ui.org) v0.9 por SSE, e o app renderiza esse JSON com componentes Material 3. O botão "Onde assistir" abre um bottom sheet com os streamings disponíveis no Brasil.

Não há lógica de LLM no aparelho: o Gemma roda no back-end.

## Telas

| Claro | Escuro | Onde assistir |
|---|---|---|
| <img src="docs/screenshot-android-light.png" width="240"> | <img src="docs/screenshot-android-dark.png" width="240"> | <img src="docs/screenshot-android-streaming.png" width="240"> |

Capturas do Android (Pixel 9). Não há capturas novas do iOS.

## Estrutura

- [`androidApp`](./androidApp): app Android (`MainActivity`, manifest).
- [`iosApp`](./iosApp): app iOS (projeto Xcode, `Info.plist`).
- [`shared`](./shared): código compartilhado.
  - `src/data/Api.kt`: cliente SSE (`A2uiSseClient`), `AnimeApi` e modelos.
  - `src/ui/`: `MainViewModel` (StateFlow) e `MainScreen`.
  - `src/App.kt`: ponto de entrada Compose e configuração do Coil.
  - `src@android/`, `src@ios/`: código específico de plataforma (URL base e funções do catálogo A2UI).
  - `test/`, `test@ios/`: testes.

Versões ficam em [`libs.versions.toml`](./libs.versions.toml) e nos `module.yaml` de cada módulo.

## Stack

- Kotlin 2.4 e Compose Multiplatform 1.13 (Material 3).
- [a2ui-kmp](https://github.com/BinaryTape/a2ui-kmp) (`material3-a2ui` 1.0.0-alpha03) como renderer A2UI.
- Ktor Client (SSE, content negotiation, kotlinx.serialization). Engines: OkHttp no Android e Darwin no iOS.
- Coil 3 para imagens.
- `androidx.lifecycle` ViewModel multiplataforma.
- Fonte [PT Sans](https://fonts.google.com/specimen/PT+Sans) (Regular e Bold) empacotada como recurso do Compose, sob a licença OFL (veja [`licenses/`](./licenses)). A lib `ui-text-google-fonts` só existe no Android, por isso a fonte vai dentro do app.

A lib a2ui-kmp exige Compose 1.13, Kotlin 2.4 e `compileSdk` 37.1 no Android, por isso esses valores estão fixados no projeto.

## Back-end

A URL base é definida por plataforma (`baseUrl` em `Platform.*.kt`):

| Plataforma | URL |
|---|---|
| Android emulador | `http://10.0.2.2:8000` |
| iOS simulador | `http://localhost:8000` |

Endpoints esperados:

- `GET /chat?prompt=<texto>`: `text/event-stream`. Cada evento `data:` é uma mensagem A2UI v0.9 (`createSurface`, `updateComponents`). Em caso de falha vem `event: error`, e o app mostra uma mensagem com botão de tentar de novo.
- `GET /animes/{id}/streaming?region=BR`: JSON com `title`, `score`, `streaming` etc. A lista `streaming` vazia significa "sem informação", não erro.

A barra de busca fica na parte de baixo da tela, com um botão de microfone para falar o pedido: no Android abre o reconhecimento de voz do sistema (pt-BR) e no iOS usa `SFSpeechRecognizer` (toque de novo para parar). O texto reconhecido é enviado como busca.

O botão com `action.event.name == "detalhes_streaming"` chama o segundo endpoint a partir do app, já que o back-end não tem rota de ação.

Para HTTP local, o Android usa um `network_security_config` que libera HTTP só para `10.0.2.2` e `localhost` (todo o resto exige HTTPS), e o iOS usa `NSAllowsLocalNetworking` (ATS). No Android 17 (API 37), conectar em endereços de rede local (como `10.0.2.2`) exige a permissão de runtime `ACCESS_LOCAL_NETWORK`: sem ela a conexão dá timeout. O app a declara no manifest e a pede ao abrir (`MainActivity`).

O cliente usa timeouts longos (180 s) porque o back-end pode demorar para enviar o primeiro evento.

## Como rodar

Suba o back-end em `localhost:8000` e então:

```shell
./kotlin build                 # compila tudo
./kotlin run -m androidApp     # emulador/dispositivo Android
./kotlin run -m iosApp         # simulador iOS
./kotlin test                  # testes (JVM e simulador iOS)
```

O wrapper `./kotlin` (`kotlin.bat` no Windows) baixa o toolchain fixado na primeira execução.

## Testes

- Cliente de streaming com `MockEngine` e conversão de eventos SSE em mensagens (incluindo `event: error`).
- Parser A2UI, com o JSON de exemplo e componente desconhecido (só no iOS, porque no JVM do Android a lib precisa de `android.util.JsonReader`).

O `MockEngine` do Ktor não anuncia suporte a SSE, então o transporte SSE em si não é testado.

## Limitações conhecidas

- O HTTP em texto puro está liberado só para `10.0.2.2` e `localhost`, mas essa config também vai no build de release. Troque a `baseUrl` por HTTPS antes de publicar.
- O processador A2UI é recriado a cada envio.
- A busca por voz compila e o diálogo de voz do Android abre, mas o reconhecimento em si não foi testado (sem microfone nos emuladores). No iOS, negar a permissão de fala ou microfone não mostra mensagem.
- A lib a2ui-kmp está em alpha.
- Verificado em um emulador Android 17 contra o back-end local: busca, cards com imagem e bottom sheet de streaming. O iOS só foi compilado e testado, não executado no simulador.
