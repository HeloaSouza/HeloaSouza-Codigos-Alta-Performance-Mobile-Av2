# HeloaSouza-Codigos-Alta-Performance-Mobile-Av2
# Fornada — pedidos de padaria artesanal

Aplicativo Android desenvolvido para a disciplina **Códigos de Alta Performance** (Sistemas de Informação).

**Aluno(s):** Heloá dos Santos Souza · **Professor:** David Tahim · **Semestre:** 4º semestre

## Funcionalidades
- Cardápio com busca (ignora acentos), filtro por categoria e favoritos
- Detalhe do produto com escolha de quantidade
- Carrinho salvo no SQLite (permanece após fechar o app); entrega grátis a partir de R$ 60,00
- Entrega com preenchimento do endereço pela API **ViaCEP** e validação dos campos
- Histórico de pedidos com status atualizado em segundo plano e notificações

> A entrega é **simulada**: Recebido → No forno (10 s) → Saiu para entrega (25 s) → Entregue (45 s).
> Não há servidor da padaria nem pagamento real. O catálogo é uma carga local de exemplo.

## Tecnologias
Kotlin, Jetpack Compose (Material 3), MVVM + Repository, Coroutines/Flow,
SQLite (`SQLiteOpenHelper`), `HttpURLConnection` + `org.json`.

| Dependência | Uso |
|---|---|
| Android Gradle Plugin 9.3.3 / Kotlin 2.2.10 | build |
| Compose BOM 2026.02.01 (ui, foundation, material3) | interface |
| activity-compose 1.13.0 | Activity, botão voltar, permissão |
| lifecycle 2.11.0 (runtime, runtime-compose, viewmodel-compose) | ViewModel e estado |
| core-ktx 1.19.1 | notificações compatíveis |
| kotlinx-coroutines-android 1.10.2 | tarefas assíncronas |
| JUnit 4.13.2 | testes unitários |

SQLite, HTTP e JSON são do próprio Android.

## Como executar
Requisitos: Android Studio atualizado, compatível com AGP 9.3.3 (a mesma versão do projeto de exemplo da aula), e Android SDK 37.
O app roda em Android 7.0 (API 24) ou superior.

1. `git clone <URL-DO-SEU-REPOSITORIO>`
2. Android Studio → **Open** → selecione a pasta do projeto → aguarde o *Gradle Sync* (a primeira vez exige internet).
3. No celular: *Configurações → Sobre o telefone* → toque 7 vezes em **Número da versão** → ative **Depuração USB** nas Opções do desenvolvedor.
4. Conecte o cabo USB, aceite a autorização no celular e clique em **Run ▶**.

Testes: `./gradlew testDebugUnitTest` (Windows: `gradlew.bat testDebugUnitTest`).

## Arquitetura
```
Screen (Compose) → ViewModel → Repository (interface) → DAO → SQLite
                                                     → ViaCepApi → REST/JSON
```
```
app/src/main/java/br/edu/fornada/
├── domain/        modelos, regras, validações e contratos (Kotlin puro)
├── data/local/    DDL, DAOs (DML), carga inicial
├── data/remote/   cliente da API ViaCEP
├── data/repository/  implementações (troca de thread, cache)
├── notification/  tarefa em segundo plano e notificações
├── di/            montagem das dependências
└── ui/            tema, navegação, componentes, telas e ViewModels
```
A `MainActivity` apenas inicia a interface.

## Banco de dados
```
produtos 1──0..1 carrinho_itens
pedidos  1──N    pedido_itens
```
`pedido_itens` copia nome e preço para o histórico não mudar com o catálogo.

| Operação | Onde |
|---|---|
| CREATE TABLE / INDEX | `data/local/Esquema.kt` |
| INSERT | carga inicial, carrinho (`INSERT OR REPLACE`), pedidos |
| SELECT (WHERE, LIKE, JOIN) | `ProdutoDao`, `CarrinhoDao`, `PedidoDao` |
| UPDATE | favorito, quantidade, status do pedido |
| DELETE | item do carrinho e esvaziamento após o pedido |

## Pontos de alta performance
| Técnica | Arquivo | Benefício |
|---|---|---|
| I/O em `Dispatchers.IO` | `RepositoriosImpl.kt` | interface não trava com disco ou rede |
| WAL | `FornadaDbHelper.kt` | leitura não é bloqueada pela escrita |
| `SQLiteStatement` reutilizado | `FornadaDbHelper.kt` | SQL da carga é compilado uma só vez |
| Transações atômicas | `PedidoDao.kt` | pedido completo ou nada |
| Índices | `Esquema.kt` | apoiam filtro por categoria e junção dos itens |
| JOIN único (sem N+1) | `PedidoDao.listar` | uma consulta para todo o histórico |
| `debounce` + `mapLatest` | `CatalogoViewModel.kt` | menos consultas durante a digitação |
| Cache de CEP em memória | `CepRepositoryImpl` | evita requisição repetida |
| `LazyColumn` com `key` | telas de lista | compõe os itens sob demanda |
| `Mutex` | repositórios | leitura antiga não sobrescreve a nova |

Observação: não foram feitas medições de desempenho (benchmarks). Com o catálogo pequeno,
o ganho dos índices não é perceptível, e a busca `LIKE '%texto%'` não usa índice.

## Atendimento à rubrica
| Critério | Evidência |
|---|---|
| 1. Arquitetura (2,0) | camadas `domain`, `data`, `ui`; MVVM e Repository |
| 2. SQLite (2,5) | 4 tabelas, chaves estrangeiras, `CHECK`, índices, DML completo |
| 3. Rede / segundo plano (2,5) | ViaCEP, coroutines, notificações |
| 4. Interface e validações (1,5) | 5 telas, estados vazios e de carregamento, erros por campo, uso sem internet |

## Limitações conhecidas
- Se o Android encerrar o processo, as notificações param; o status é atualizado na próxima abertura. Evolução possível: WorkManager com backend real.
- O banco está na versão 1, sem migrações.
- Navegação própria e simples; a pilha não é restaurada se o processo for encerrado.
- Os dados de entrega ficam só no aparelho (backup desativado); apenas o CEP é enviado ao ViaCEP.

## Referências
- Projeto de exemplo da disciplina (stack e versões): https://github.com/davidtahim/My-Coffee-App-Manha
- Vídeo de referência (Neat Roots): https://www.youtube.com/watch?v=0CPqFDo4rwU
- API ViaCEP: https://viacep.com.br
