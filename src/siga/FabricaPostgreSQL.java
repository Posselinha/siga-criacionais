package siga;

// Membro da Familia da Farica Abstrata que cuidará da implementação
// da conexão e dos comandos PostGreSQL
/**
 * Fábrica da família PostgreSQL: só cria conexão e comando do PostgreSQL,
 * ambos simulados com mensagens na tela.
 */
public class FabricaPostgreSQL implements FabricaBanco {

    /**
     * Cria uma conexão PostgreSQL nova(simulada, só imprime ao abrir).
     *
     * @return uma conexão PostgreSQL nova a cada chamada, ainda não aberta
     */
    @Override
    public Conexao criarConexao() {
        return new ConexaoPostgreSQL();
    }

    /**
     * Cria um comando PostgreSQL novo(simulado, só imprime a instrução
     * recebida).
     *
     * @return um comando PostgreSQL novo a cada chamada
     */
    @Override
    public Comando criarComando() {
        return new ComandoPostgreSQL();
    }
}
