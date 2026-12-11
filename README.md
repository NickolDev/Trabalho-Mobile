# Catálogo de Livros

Aplicativo Android para consultar um catálogo de livros e montar uma lista de favoritos.
O usuário pode buscar livros por título, autor ou gênero, ver os detalhes de cada um
e marcar ou desmarcar favoritos. Os favoritos continuam salvos depois que o app é fechado.

Toda a interface é feita em **Jetpack Compose** (não há layouts XML), com uma única `Activity`
e navegação feita com **Navigation 3**.

## Telas

1. **Catálogo**: lista de livros (`LazyColumn`) com campo de busca e contador de livros.
2. **Detalhes**: capa, subtítulo, autor, gênero, ano, páginas, avaliação, sinopse e botão de favoritar.
3. **Favoritos**: lista só com os livros favoritados.

## Como o app funciona

| Item | Como foi feito |
|---|---|
| Telas em Compose | `ui/list`, `ui/detail` e `ui/favorites`, sem nenhum layout XML |
| Lista | `LazyColumn` nas telas de catálogo e de favoritos |
| ViewModel | `BookListViewModel`, `BookDetailViewModel` e `FavoritesViewModel` expõem um `StateFlow` com o estado da tela |
| Coroutines | O `BookRepository` lê o catálogo e grava os favoritos com `withContext(Dispatchers.IO)`. A carga simula uma demora de rede com `delay` |
| Estados da operação | `ListUiState` e `DetailUiState`: carregando, erro (com botão "Tentar novamente"), lista vazia/livro não encontrado, e sucesso |
| Navigation 3 | `navigation/AppNavigation.kt` usa `NavDisplay` e `rememberNavBackStack`, com rotas `@Serializable` em `navigation/Routes.kt` |
| Valores opcionais | `Book` tem `pages: Int?`, `subtitle: String?`, `synopsis: String?` e `rating: Double?`, tratados com `?.let`, `?:` e textos padrão |
| kotlinx.serialization | O catálogo é desserializado de `assets/books.json`, e os favoritos são serializados em JSON em um arquivo interno (`favorites.json`) |

Para ver o estado de erro, abra o menu (⋮) da tela inicial e toque em **Simular erro de conexão**.

## Dados sensíveis

O app **não usa** chaves de API, senhas ou outras credenciais: os dados ficam em
`app/src/main/assets/books.json`. Por isso não é preciso configurar nenhum `secrets.properties`.
Mesmo assim, esse arquivo já está no `.gitignore`. O app não grava nada no Logcat.

## Pré-requisitos

- Android Studio recente (Narwhal 2025.1.3 ou mais novo)
- JDK 17 ou mais novo (o Android Studio já vem com um)
- Android SDK Platform 36 (o Android Studio instala automaticamente ao sincronizar)
- Emulador ou celular com Android 7.0 (API 24) ou superior

## Como compilar e executar

### Pelo Android Studio

1. Clone o repositório:
   ```bash
   git clone https://github.com/NickolDev/Trabalho-Mobile.git
   ```
2. No Android Studio, escolha **File > Open** e selecione a pasta `Trabalho-Mobile`.
3. Espere o Gradle sincronizar.
4. Escolha um emulador ou celular e clique em **Run ▶** (configuração `app`).

### Pela linha de comando

Com o Android SDK configurado (variável `ANDROID_HOME` ou arquivo `local.properties` com `sdk.dir`):

```bash
./gradlew assembleDebug
```

O APK é gerado em `app/build/outputs/apk/debug/app-debug.apk`. Para instalar em um aparelho conectado:

```bash
./gradlew installDebug
```

### Testes

Os testes rodam na JVM com Robolectric, sem precisar de emulador:

```bash
./gradlew testDebugUnitTest
```

Eles verificam a serialização do modelo `Book` e percorrem o fluxo do app: lista, busca,
detalhes, favoritar, tela de favoritos e o estado de erro com nova tentativa.

## Estrutura

```
app/src/main/
├── assets/books.json                 # dados simulados do catálogo
└── java/com/example/catalogolivros/
    ├── MainActivity.kt                # única Activity
    ├── CatalogoApp.kt                 # Application que guarda o repositório
    ├── data/                          # Book (modelo) e BookRepository
    ├── navigation/                    # rotas e NavDisplay (Navigation 3)
    └── ui/
        ├── components/                # BookCard e telas de carregando/erro/vazio
        ├── list/ detail/ favorites/   # telas e ViewModels
        └── theme/                     # cores e tema Material 3
```
