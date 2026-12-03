package siga;

/**
 * Produto da família de acesso a dados: comando. (Código inicial — pronto.)
 *
 * <p>Junto com a {@link Conexao}, forma a família de objetos de um mesmo
 * fornecedor, logo um {@code Comando} sempre deve ser obtido pela mesma
 * {@link FabricaBanco} que criou a conexão em uso.</p>
 */
public interface Comando {

    /**
     * Executa uma instrução SQL no banco do fornecedor.
     *
     * <p>Nas implementações atuais a execução é só simulada: elas imprimem na
     * tela o nome do fornecedor e o texto recebido, sem acessar banco nenhum e
     * sem devolver resultado.</p>
     *
     * @param sql instrução já montada, repassada como está; não é validada,
     *            então um texto vazio ou com erro de sintaxe é aceito e
     *            impresso normalmente(um {@code null} aparece como
     *            {@code "null"} na tela)
     */
    void executar(String sql);
}
