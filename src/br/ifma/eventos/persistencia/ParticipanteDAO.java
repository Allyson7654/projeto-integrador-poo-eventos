package br.ifma.eventos.persistencia;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import br.ifma.eventos.excecao.PersistenciaException;
import br.ifma.eventos.modelo.Participante;

public class ParticipanteDAO {

    public void inserir(Participante participante) throws PersistenciaException{
        String sql = "INSERT INTO participantes (nome, cpf,idade) VALUES (?,?,?)";

        try (Connection conn = ConexaoSQLite.conectar();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, participante.getNome());
            ps.setString(2, participante.getCpf());
            ps.setInt(3, participante.getIdade());
            ps.executeUpdate();
            
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    participante.setId(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao salvar participante no banco de dados.", e);
        } 
    }

    public List<Participante> listarTodos() throws PersistenciaException {
        String sql = "SELECT id, nome, cpf, idade FROM participantes ORDER BY nome";
        List<Participante> lista = new ArrayList<>();

        try (Connection conn = ConexaoSQLite.conectar();
        PreparedStatement ps = conn. prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Participante p = new Participante(
                    rs.getInt("id"),
                    rs.getString("nome"),
                    rs.getString("cpf"),
                    rs.getInt("idade")
                );
                lista.add(p);
            }
        }catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar participantes.", e);
        }
        return lista;
    }
    public Participante buscarPorId(int id) throws PersistenciaException {
        String sql = "SELECT id, nome, cpf, idade FROM participantes WHERE id = ?";

        try (Connection conn = ConexaoSQLite.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Participante(
                            rs.getInt("id"),
                            rs.getString("nome"),
                            rs.getString("cpf"),
                            rs.getInt("idade")
                    );
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar participante por ID.", e);
        }
        return null;
    }
    
    public Participante buscarPorCpf(String cpf) throws PersistenciaException {
        String sql = "SELECT id, nome, cpf, idade FROM participantes WHERE cpf = ?";

        try (Connection conn = ConexaoSQLite.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, cpf);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Participante(
                            rs.getInt("id"),
                            rs.getString("nome"),
                            rs.getString("cpf"),
                            rs.getInt("idade")
                    );
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar participante por CPF.", e);
        }
        return null;

    }
}
