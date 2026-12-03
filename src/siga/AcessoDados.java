package siga;

/**
 * Ponto único de acesso ao banco de dados do SIGA.
 *
 * <p>É um Singleton: o construtor é privado e a única instância é obtida por
 * {@link #getInstancia()}. O fornecedor do banco não fica fixo aqui dentro,
 * visto que ele chega por uma {@link FabricaBanco} no {@link #conectar}; e a
 * montagem de consultas é feita pelo {@link MontarConsultaBuilder}.</p>
 *
 * <p>A instância guarda a última conexão e o último comando criados, logo
 * ela tem estado compartilhado e não tem nenhum controle de concorrência.</p>
 */
public class AcessoDados {

    // Salvar a instancia
    private static final AcessoDados INSTANCIA = new AcessoDados();
    private Conexao conexao;
    private Comando comando;

    // Construtor privado para impedir new externo
    private AcessoDados() {
    }

    // Acessar a instancia de forma externa
    /**
     * Devolve a instância única do acesso a dados.
     *
     * @return sempre o mesmo objeto, criado quando a classe é carregada(antes
     *         da primeira chamada); nunca {@code null}
     */
    public static AcessoDados getInstancia() {
        return INSTANCIA;
    }

    // Utilização da interface de abstract Factory para receber a fabrica correta
    /**
     * Cria a conexão e o comando pela fábrica recebida, abre a conexão e
     * executa uma consulta de teste.
     *
     * <p>A consulta executada é sempre {@code SELECT * FROM aluno}, fixa no
     * código. Cada chamada troca a conexão e o comando guardados pelos da nova
     * fábrica, sem fechar os anteriores(a {@link Conexao} não tem método para
     * fechar).</p>
     *
     * @param fabrica fábrica do fornecedor que vai ser usado; a conexão e o
     *                comando saem os dois dela, logo são sempre do mesmo
     *                fornecedor
     * @throws NullPointerException se {@code fabrica} for nula, ou se ela
     *                              devolver uma conexão ou um comando nulo
     */
    public void conectar(FabricaBanco fabrica) {
        // Salvando a instancia de conexão e comando da fabrica recebida
        this.conexao = fabrica.criarConexao();
        this.comando = fabrica.criarComando();
        conexao.abrir();
        comando.executar("SELECT * FROM aluno");
    }

    // método para chamar o builder
    /**
     * Começa a montagem de uma consulta {@code SELECT *} sobre uma tabela.
     *
     * <p>Atenção: na versão atual o nome da tabela não chega no texto da
     * consulta, que sai como {@code SELECT * FROM null}, pois o texto inicial
     * é montado antes do construtor do builder guardar a tabela(veja a seção 5
     * do README).</p>
     *
     * @param tabela nome da tabela consultada; não é validado
     * @return um builder novo a cada chamada, independente dos anteriores
     */
    public MontarConsultaBuilder montarConsultaBuilder(String tabela) {
        return new MontarConsultaBuilder(tabela);
    }

    // Utilização de classe Builder para evitar método telescopico
    /**
     * Monta o texto de uma consulta SQL com métodos nomeados e encadeáveis, no
     * lugar do antigo método com vários parâmetros opcionais.
     *
     * <p>Cada método acrescenta o seu trecho no fim do texto, na ordem em que é
     * chamado, e devolve o próprio builder. Ou seja, a ordem das chamadas é a
     * ordem das cláusulas na consulta: para sair uma SQL válida a sequência
     * precisa ser {@code comFiltro}, {@code comSomenteAtivos},
     * {@code comOrdenacao}, {@code comLimite} e {@code comOffset}. Nenhum
     * valor recebido é validado ou escapado; eles entram no texto como
     * estão.</p>
     */
    public static class MontarConsultaBuilder {

        // Unicas duas variaveis que vi a necessidade de salvar
        private String tabela;
        private String filtro;
        StringBuilder sb = new StringBuilder("SELECT * FROM ").append(this.tabela);

        // Construtor que pede a tabela
        /**
         * Cria o builder para uma tabela.
         *
         * @param tabela nome da tabela consultada; na versão atual ele é
         *               guardado mas não aparece no texto montado(sai
         *               {@code null} no lugar)
         */
        public MontarConsultaBuilder(String tabela) {
            this.tabela = tabela;
        }

        // Caso tenha filtro
        /**
         * Acrescenta {@code " WHERE " + filtro} no fim da consulta.
         *
         * <p>Deve ser chamado no máximo uma vez e antes das outras cláusulas,
         * pois chamar de novo acrescenta um segundo {@code WHERE}.</p>
         *
         * @param filtro condição SQL já escrita, por exemplo
         *               {@code curso = 'DSM'}; entra no texto sem tratamento
         * @return este mesmo builder, para encadear a próxima chamada
         */
        public MontarConsultaBuilder comFiltro(String filtro) {
            this.filtro = filtro;
            sb.append(" WHERE ").append(this.filtro);
            return this;
        }

        // Caso seja somente ativos
        /**
         * Restringe a consulta aos registros com {@code ativo = 1}.
         *
         * <p>Se o {@link #comFiltro} já foi chamado acrescenta
         * {@code " AND ativo = 1"}, se não acrescenta
         * {@code " WHERE ativo = 1"}. Como o trecho vai para o fim do texto,
         * chamar depois de {@code comOrdenacao}, {@code comLimite} ou
         * {@code comOffset} gera uma SQL inválida.</p>
         *
         * @return este mesmo builder, para encadear a próxima chamada
         */
        public MontarConsultaBuilder comSomenteAtivos() {
            sb.append(this.filtro != null ? " AND ativo = 1" : " WHERE ativo = 1");
            return this;
        }

        // caso queira ordenacao
        /**
         * Acrescenta {@code " ORDER BY " + ordenacao} no fim da consulta.
         *
         * @param ordenacao coluna(ou colunas separadas por vírgula, com
         *                  {@code ASC}/{@code DESC} se quiser) usada para
         *                  ordenar; entra no texto sem tratamento
         * @return este mesmo builder, para encadear a próxima chamada
         */
        public MontarConsultaBuilder comOrdenacao(String ordenacao) {
            sb.append(" ORDER BY ").append(ordenacao);
            return this;
        }

        /**
         * Acrescenta {@code " LIMIT " + limite} no fim da consulta.
         *
         * @param limite quantidade máxima de linhas devolvidas; não é validado,
         *               logo um valor negativo também entra no texto
         * @return este mesmo builder, para encadear a próxima chamada
         */
        public MontarConsultaBuilder comLimite(int limite) {
            sb.append(" LIMIT ").append(limite);
            return this;
        }

        // Caso queira offset
        /**
         * Acrescenta {@code " OFFSET " + offset} no fim da consulta.
         *
         * @param offset quantidade de linhas puladas antes da primeira devolvida
         *               ({@code 0} começa do início); não é validado
         * @return este mesmo builder, para encadear a próxima chamada
         */
        public MontarConsultaBuilder comOffset(int offset) {
            sb.append(" OFFSET ").append(offset);
            return this;
        }

        // retornar a string
        /**
         * Devolve o texto da consulta montado até agora.
         *
         * <p>Não encerra o builder: dá para chamar mais de uma vez e continuar
         * acrescentando cláusulas depois, e cada chamada devolve o texto com
         * tudo o que foi acrescentado até ela.</p>
         *
         * @return a consulta começando por {@code SELECT * FROM}; nunca
         *         {@code null}
         */
        public String montarConsulta() {
            return this.sb.toString();
        }
    }
}
