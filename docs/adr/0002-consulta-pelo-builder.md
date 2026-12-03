# ADR 0002 — Montagem da consulta pelo `MontarConsultaBuilder`

## Contexto

No código inicial a consulta era montada pelo `AcessoDados.montarConsulta`, um método telescópico com sete parâmetros (`tabela`, `filtro`, `ordenacao`, `limite`, `offset`, `timeoutSegundos` e `somenteAtivos`), no qual a maioria era opcional e precisava receber `null`, `0` ou `false` quando não fosse usada. Nisso uma chamada como `montarConsulta("aluno", "curso = 'DSM'", "nome", 50, 0, 30, true)` não deixava claro o que era cada valor, além de que trocar a ordem de dois `int` passava pelo compilador sem nenhum erro.

## Decisão

Eu troquei esse método pela classe interna estática `MontarConsultaBuilder`, dentro do `AcessoDados`, que recebe só a tabela no construtor e tem um método nomeado e encadeável para cada parte opcional:

- `comFiltro` (acrescenta o `WHERE`)
- `comSomenteAtivos` (acrescenta `ativo = 1` com `AND` ou `WHERE`)
- `comOrdenacao`, `comLimite` e `comOffset`
- `montarConsulta` (devolve o texto montado)

O `AcessoDados` ganhou o método `montarConsultaBuilder(tabela)`, que somente devolve um builder novo, e o `Main` passou a encadear as chamadas no lugar de passar os sete valores. O `timeoutSegundos` não entrou no builder, visto que ele não era usado na montagem do texto.

## Consequências

Primeiro, a chamada no `Main` ficou legível, pois cada valor aparece junto do nome do que ele é, e o que não é usado simplesmente não é chamado. Segundo, acrescentar uma cláusula nova passou a ser criar mais um método no builder, sem mudar a assinatura de nada que já existe.

Porém, infelizmente, a forma como eu implementei trouxe dois problemas que o método antigo não tinha. O texto é montado no `StringBuilder` conforme cada método é chamado, logo a ordem das chamadas é a ordem das cláusulas; e como o `Main` chama o `comSomenteAtivos` por último, o `AND ativo = 1` sai depois do `OFFSET`. Fora que o `StringBuilder` é criado antes do construtor guardar a tabela, então a consulta sai como `SELECT * FROM null`. O `LIMIT` e o `OFFSET` também passaram a entrar sempre que são chamados, mesmo com `0`, algo que o método antigo ignorava. Os três pontos estão na seção 5 do README.

## Alternativa descartada

Eu considerei manter o `montarConsulta` e criar sobrecargas com menos parâmetros (uma só com a tabela, outra com tabela e filtro, e assim por diante). Em tese isso diminuiria os `null` nas chamadas mais simples, mas não resolveria o problema principal, visto que as combinações de opcionais são muitas e as sobrecargas com vários `int` e `String` seguidos continuariam sujeitas ao erro de ordem dos argumentos.
