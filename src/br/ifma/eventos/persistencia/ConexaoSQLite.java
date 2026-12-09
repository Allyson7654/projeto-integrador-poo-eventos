package br.ifma.eventos.persistencia;
import br.ifma.eventos.excecao.PersistenciaException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class ConexaoSQLite {

    private static final String URL = "jdbc:sqlite:agenda_cultural.db";
    
    public static Connection conectar() throws PersistenciaException {
        try {
            Connection conn = DriverManager.getConnection(URL);

            try (Statement stmt = conn.createStatement()) {
                stmt.execute("PRAGMA foreign_keys = ON;");
            } catch (SQLException e) {
                conn.close();
                throw e;
            }

            return conn;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao conectar ao banco de dados SQLite.", e);
        }
    }

    public static void inicializarBanco() throws PersistenciaException {
        
        String sqlLocais = "CREATE TABLE IF NOT EXISTS locais ("
            + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
            + "nome TEXT NOT NULL, "
            + "endereco TEXT NOT NULL, "
            + "capacidade_total INTEGER NOT NULL"
            + ");";

        String sqlSetores = "CREATE TABLE IF NOT EXISTS setores ("
            + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
            + "local_id INTEGER NOT NULL, "
            + "nome TEXT NOT NULL, "
            + "capacidade INTEGER NOT NULL, "
            + "adicional_preco REAL NOT NULL, "
            + "FOREIGN KEY (local_id) REFERENCES locais(id) ON DELETE CASCADE"
            + ");";
    
        String sqlParticipantes = "CREATE TABLE IF NOT EXISTS participantes ("
            + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
            + "nome TEXT NOT NULL, "
            + "cpf TEXT NOT NULL UNIQUE, "
            + "idade INTEGER NOT NULL"
            + ");";

        String sqlEventos = "CREATE TABLE IF NOT EXISTS eventos ("
            + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
            + "tipo TEXT NOT NULL, "
            + "titulo TEXT NOT NULL, "
            + "data_hora TEXT NOT NULL, "
            + "local_id INTEGER NOT NULL, "
            + "valor_base REAL NOT NULL, "
            + "classificacao_etaria INTEGER NOT NULL, "
            + "status TEXT NOT NULL, "
            + "atracao_principal TEXT, "
            + "instrutor TEXT, "
            + "limite_vagas INTEGER, "
            + "palestrante TEXT, "
            + "FOREIGN KEY (local_id) REFERENCES locais(id)"
            + ");";

        String sqlIngressos = "CREATE TABLE IF NOT EXISTS ingressos ("
            + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
            + "tipo TEXT NOT NULL, "
            + "codigo TEXT NOT NULL UNIQUE, "
            + "evento_id INTEGER NOT NULL, "
            + "participante_id INTEGER NOT NULL, "
            + "setor_id INTEGER, "
            + "data_compra TEXT NOT NULL, "
            + "status TEXT NOT NULL, "
            + "valor_reembolso REAL NOT NULL, "
            + "FOREIGN KEY (evento_id) REFERENCES eventos(id), "
            + "FOREIGN KEY (participante_id) REFERENCES participantes(id), "
            + "FOREIGN KEY (setor_id) REFERENCES setores(id)"
            + ");";

        try (Connection conn = conectar(); Statement stmt = conn.createStatement()) {
            stmt.execute(sqlLocais);
            stmt.execute(sqlSetores);
            stmt.execute(sqlParticipantes);
            stmt.execute(sqlEventos);
            stmt.execute(sqlIngressos);
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao inicializar as tabelas do banco de dados.", e);
        }
    }
}

