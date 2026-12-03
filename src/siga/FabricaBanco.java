package siga;

// Criação da fabrica abstrata FabricaBanco e definidindo o contrato
// de metodos que os membros de sua familia deverão seguir
/**
 * Fábrica abstrata da família de acesso a dados de um fornecedor de banco.
 *
 * <p>Cada implementação corresponde a um fornecedor e só cria objetos dele,
 * visto que o objetivo é impedir que uma {@link Conexao} de um banco seja usada
 * com um {@link Comando} de outro. Acrescentar um fornecedor novo é criar
 * outra implementação desta interface, sem alterar o {@link AcessoDados}
 * (veja o ADR 0001).</p>
 */
public interface FabricaBanco {

    /**
     * Cria a conexão do fornecedor desta fábrica.
     *
     * @return uma conexão nova a cada chamada, ainda não aberta(quem recebe
     *         precisa chamar {@link Conexao#abrir()}); nunca {@code null}
     */
    Conexao criarConexao();

    /**
     * Cria o comando do fornecedor desta fábrica, compatível com a conexão
     * devolvida por {@link #criarConexao()} desta mesma fábrica.
     *
     * @return um comando novo a cada chamada; nunca {@code null}
     */
    Comando criarComando();
}
