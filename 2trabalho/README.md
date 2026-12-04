## prog3 - batalha naval - traballho2
## Requisitos no Código

**RF01 (Menu Inicial):** `visao/BatalhaNavalGUI.java` -> método `criarTelaMenu()`.

**RF02 (Posicionamento):** `modelo/Tabuleiro.java` -> `posicionarNavio()` e `posicionarFrotaAleatoria()`.

**RF03 (Frota Mínima):** `modelo/Jogador.java` -> método `criarFrotaPadrao()`.

**RF04 (Tiros):** `modelo/Tabuleiro.java` -> `receberTiro()`.

**RF05 (Dificuldade):** `modelo/Jogador.java` -> classe interna `JogadorComputador` (`escolherAlvo`).

**RF06 (Fim de Jogo/Estatísticas):** `visao/BatalhaNavalGUI.java` -> `encerrarPartida()`.

**RF07 (Ranking):** `modelo/GerenciadorArquivos.java` -> `salvarRanking()` e `lerRanking()`.

**RF08 (Salvar/Retomar):** `modelo/GerenciadorArquivos.java` -> `salvarPartida()` e `carregarPartida()`.

**Requisitos Técnicos (POO):**
- *Abstratas/Herança/Polimorfismo:* `modelo/Navio.java` e `modelo/Jogador.java`.
- *Enums:* `modelo/Enums.java`.
- *Exceções:* `modelo/Excecoes.java`.
- *Interface Gráfica:* `visao/BatalhaNavalGUI.java` (GridLayout e classe `CelulaBotao`).

**Pontos Extras Implementados:**
- *Tema Claro/Escuro:* `visao/BatalhaNavalGUI.java` -> botão `btnTema` e método `alternarTema()`.
- *Efeitos Sonoros:* `