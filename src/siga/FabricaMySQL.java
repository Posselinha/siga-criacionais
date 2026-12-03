package siga;

// Membro da Familia da Farica Abstrata que cuidará da implementação
// da conexão e dos comandos MySQL
/**
 * Fábrica da família MySQL: só cria conexão e comando do MySQL, ambos
 * simulados com mensagens na tela.
 */
public class FabricaMySQL implements FabricaBanco {

    /**
     * Cria uma conexão MySQL nova(simulada, só imprime ao abrir).
     *
     * @return uma conexão MySQL nova a cada chamada, ainda não aberta
     */
    @Override
    public Conexao criarConexao() {
        return new ConexaoMySQL();
    }

    /**
     * Cria um comando MySQL novo(simulado, só imprime a instrução recebida).
     *
     * @return um comando MySQL novo a cada chamada
     */
    @Override
    public Comando criarComando() {
        return new ComandoMySQL();
    }
}
