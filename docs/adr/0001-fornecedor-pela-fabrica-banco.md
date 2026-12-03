# ADR 0001 — Fornecedor do banco escolhido pela interface `FabricaBanco`

## Contexto

Referente ao código inicial da atividade, o `AcessoDados.conectar` recebia uma `String` com o nome do fornecedor e, por meio de um `if/else`, criava a `Conexao` e o `Comando` com `new` separados (`new ConexaoMySQL()` e `new ComandoMySQL()`, ou os dois do PostgreSQL). Nisso o `AcessoDados` conhecia todas as classes concretas, fazendo com que cada fornecedor novo exigisse mexer no `conectar`, além de que nada impedia de, por engano, abrir uma conexão MySQL e criar um comando PostgreSQL, algo que só seria percebido em tempo de execução.

## Decisão

Eu criei a interface `FabricaBanco` com os métodos `criarConexao` e `criarComando`, e depois as duas implementações dela, sendo elas a `FabricaMySQL` e a `FabricaPostgreSQL`, cada uma criando somente os objetos do seu fornecedor. Com isso o `conectar` passou a receber uma `FabricaBanco` no lugar da `String` e a pedir a conexão e o comando para ela, logo quem escolhe o fornecedor é o `Main`, que passa a fábrica concreta como parâmetro.

## Consequências

Primeiro, como a conexão e o comando saem da mesma fábrica, a mistura de fornecedores deixou de ser possível pelo `AcessoDados`. Segundo, acrescentar um banco novo passou a ser criar outra implementação de `FabricaBanco` (mais a conexão e o comando dele), sem alterar o `AcessoDados`, visto que ele só conhece as interfaces.

Quanto ao custo, foram três arquivos a mais (a interface e as duas fábricas) e quem chama o `conectar` precisa criar e informar a fábrica. Algo interessante a se notar é que a garantia de coerência vale só dentro de cada fábrica, ou seja, quem implementar uma fábrica nova precisa devolver conexão e comando do mesmo fornecedor, pois o compilador não confere isso. Fora que as classes concretas continuam todas juntas no `ObjetosAcessoDados.java` como package-private e tanto a conexão quanto o comando continuam sendo só simulados com mensagens na tela.

## Alternativa descartada

De começo, eu pensei em manter o `if/else` e somente trocar a `String` por um `enum` com `switch`, o que de certa forma tiraria o risco de passar um nome de fornecedor escrito errado. Porém isso não resolveria o principal, visto que o `AcessoDados` continuaria criando as classes concretas com `new` e cada fornecedor novo ainda exigiria alterar o `conectar`, o que viola o princípio Aberto/Fechado apontado no `analise.md`.
