# siga-criacionais

## 1. O que é isto

Neste projeto, eu apliquei três padrões criacionais em cima de um código inicial. O programa abre a conexão com o banco de um fornecedor (MySQL ou PostgreSQL), executa uma consulta e monta o texto de uma consulta SQL a partir de opções nomeadas.

## 2. Como eu executo?

Requer **JDK 17 ou superior**. Nada além disso: sem Maven, sem internet.

```bash
javac -encoding UTF-8 -d bin src/siga/*.java
java -cp bin siga.Main
```

Saída esperada:

```
=== SIGA - Atividade de Padrões Criacionais (código inicial) ===

[MySQL] conexão aberta
[MySQL] executando: SELECT * FROM aluno

[PostgreSQL] conexão aberta
[PostgreSQL] executando: SELECT * FROM aluno

Consulta montada: SELECT * FROM null WHERE curso = 'DSM' ORDER BY nome LIMIT 50 OFFSET 0 AND ativo = 1

Observe: nada garante que conexão e comando sejam do mesmo
fornecedor (Abstract Factory resolve); o método de consulta tem
parâmetros demais (Builder resolve); e não há controle de
instância única do acesso ao banco (Singleton resolve).
```

Para gerar a documentação navegável:

```bash
javadoc -d docs/api -sourcepath src -encoding UTF-8 siga
```

## 3. Como está organizado?

```
siga-criacionais/
├── README.md                      este documento (explica o projeto e como rodar)
├── exercicios.md                  enunciado da atividade com os três problemas e as etapas
├── analise.md                     minha resposta da etapa 1 sobre os problemas do código inicial
├── diagrama.md                    diagrama de classes completo da solução (etapa 5)
├── docs/adr/                      registros das duas principais decisões da refatoração
└── src/siga/
    ├── AcessoDados.java           ponto único de acesso ao banco (Singleton) com o builder da consulta
    ├── FabricaBanco.java          interface da fábrica abstrata de conexão e comando
    ├── FabricaMySQL.java          fábrica que só cria conexão e comando do MySQL
    ├── FabricaPostgreSQL.java     fábrica que só cria conexão e comando do PostgreSQL
    ├── Conexao.java               interface da conexão (pronta no código inicial)
    ├── Comando.java               interface do comando (pronta no código inicial)
    ├── ObjetosAcessoDados.java    conexões e comandos concretos dos dois bancos (simulados)
    └── Main.java                  demonstração que roda tudo em sequência
```

Como o `AcessoDados` consegue usar uma conexão e um comando sempre do mesmo fornecedor sem conhecer as classes concretas de nenhum banco?

```mermaid
classDiagram
    class AcessoDados {
        +getInstancia()$ AcessoDados
        +conectar(FabricaBanco) void
    }
    class FabricaBanco {
        <<interface>>
        +criarConexao() Conexao
        +criarComando() Comando
    }
    class Conexao {
        <<interface>>
        +abrir() void
    }
    class Comando {
        <<interface>>
        +executar(String) void
    }
    AcessoDados ..> FabricaBanco : recebe no conectar
    AcessoDados --> Conexao : guarda e abre
    AcessoDados --> Comando : guarda e executa
    FabricaBanco <|.. FabricaMySQL
    FabricaBanco <|.. FabricaPostgreSQL
    FabricaMySQL ..> ConexaoMySQL : cria
    FabricaMySQL ..> ComandoMySQL : cria
    FabricaPostgreSQL ..> ConexaoPostgreSQL : cria
    FabricaPostgreSQL ..> ComandoPostgreSQL : cria
    Conexao <|.. ConexaoMySQL
    Conexao <|.. ConexaoPostgreSQL
    Comando <|.. ComandoMySQL
    Comando <|.. ComandoPostgreSQL
```

## 4. Quais decisões de projeto foram tomadas?

| Decisão | Por quê | Registro |
|---|---|---|
| Fornecedor escolhido pela interface `FabricaBanco`, com uma fábrica por banco | antes o `conectar` criava conexão e comando por `if` e `new` separados, logo dava para misturar MySQL com PostgreSQL e cada banco novo mexia no `AcessoDados` | [ADR 0001](docs/adr/0001-fornecedor-pela-fabrica-banco.md) |
| Consulta montada pelo `MontarConsultaBuilder` no lugar do método com sete parâmetros | a chamada antiga não deixava claro o que era cada valor e trocar a ordem de dois `int` passava sem erro | [ADR 0002](docs/adr/0002-consulta-pelo-builder.md) |
| `AcessoDados` como Singleton (construtor privado e `getInstancia`) | nada impedia que cada parte do sistema criasse o seu próprio acesso ao banco | `exercicios.md`, etapa 4 (commit `8870f4c`) |

## 5. O que ainda não está pronto?

- A conexão e os comandos são só simulados, visto que as classes do `ObjetosAcessoDados.java` só imprimem mensagens na tela; também não existe um método para fechar a conexão.
- A consulta montada pelo builder sai com `FROM null`, pois o `StringBuilder` do `MontarConsultaBuilder` é criado antes do construtor guardar a tabela (registrado no ADR 0002).
- O builder escreve cada cláusula na ordem em que o método é chamado, então o `comSomenteAtivos` chamado por último no `Main` gera `... OFFSET 0 AND ativo = 1`, que é uma SQL inválida (registrado no ADR 0002).
- O `comLimite` e o `comOffset` não validam o valor (um negativo também entra no texto) e o filtro e a ordenação entram na consulta sem nenhum tratamento.
- O `conectar` sempre executa o `SELECT * FROM aluno` fixo no código, e a consulta montada pelo builder só é impressa, ou seja, ela não passa pelo `Comando`.

## 6. Sobre o 1 aviso do Javadoc

- `main` do `Main` (é a demonstração que roda tudo em sequência)
