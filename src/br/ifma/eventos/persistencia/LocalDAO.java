package br.ifma.eventos.persistencia;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import br.ifma.eventos.excecao.PersistenciaException;
import br.ifma.eventos.modelo.Local;
import br.ifma.eventos.modelo.Setor;

public class LocalDAO {
    public void inserir(Local local) throws PersistenciaException {
        String sqlLocal = "INSERT INTO locais (nome, endereco, capacidade_total) VALUES (?,?,?)";
        String sqlSetor = "INSERT INTO setores (local_id, nome, capacidade, adicional_preco) VALUES (?,?,?,?)";

        try (Connection conn = ConexaoSQLite.conectar()) {
            try (PreparedStatement psLocal = conn.prepareStatement(sqlLocal, Statement.RETURN_GENERATED_KEYS)) {
                psLocal.setString(1,local.getNome());
                psLocal.setString(2, local.getEndereco());
                psLocal.setInt(3, local.getCapacidadeTotal());
                psLocal.executeUpdate();

                try (ResultSet rs = psLocal.getGeneratedKeys()) {
                    if (rs.next()) {
                        local.setId(rs.getInt(1));
                    }
                }
            }
            for (Setor setor : local.getSetores()) {
                try (PreparedStatement psSetor = conn.prepareStatement(sqlSetor, Statement.RETURN_GENERATED_KEYS)) {
                    psSetor.setInt(1, local.getId());
                    psSetor.setString(2, setor.getNome());
                    psSetor.setInt(3, setor.getCapacidade());
                    psSetor.setDouble(4, setor.getAdicionalPreco());
                    psSetor.executeUpdate();

                try (ResultSet rs = psSetor.getGeneratedKeys()) {
                    if (rs.next()) {
                        setor.setId(rs.getInt(1));
                    }
                }
            }
        }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao salvar local e seus setores no banco de dados.", e);

        } 
    }

    public List<Local> listarTodos() throws PersistenciaException {
        String sql = "SELECT id, nome, endereco, capacidade_total FROM locais ORDER BY nome";
        List<Local> locais = new ArrayList<>();

        try (Connection conn = ConexaoSQLite.conectar();
        PreparedStatement ps = conn.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Local local = new Local(
                    rs.getInt("id"),
                    rs.getString("nome"),
                    rs.getString("endereco"),
                    rs.getInt("capacidade_total")
                );
                carregarSetores(conn, local);
                locais.add(local);
            }
        }catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar locais.", e);
        }
        return locais;
    }

    public Local buscarPorId(int id) throws PersistenciaException {
        String sql = "SELECT id, nome, endereco, capacidade_total FROM locais WHERE id = ?";

        try (Connection conn = ConexaoSQLite.conectar();
            PreparedStatement ps = conn.prepareStatement(sql)) {
                
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        Local local = new Local(
                            rs.getInt("id"),
                            rs.getString("nome"),
                            rs.getString("endereco"),
                            rs.getInt("capacidade_total")
                    );
                    carregarSetores(conn, local);
                    return local;
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar local por ID.", e);
        }
        return null;
    }

    public Setor buscarSetorPorId(int setorId) throws PersistenciaException {
        String sql = "SELECT id, nome, capacidade, adicional_preco FROM setores WHERE id = ?";

        try (Connection conn = ConexaoSQLite.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, setorId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Setor(
                            rs.getInt("id"),
                            rs.getString("nome"),
                            rs.getInt("capacidade"),
                            rs.getDouble("adicional_preco")
                    );
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar setor por ID.", e);
        }
        return null;
    }
        
    private void carregarSetores(Connection conn, Local local) throws SQLException {
        String sql = "SELECT id, nome, capacidade, adicional_preco FROM setores WHERE local_id = ? ORDER BY nome";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, local.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Setor setor = new Setor(
                            rs.getInt("id"),
                            rs.getString("nome"),
                            rs.getInt("capacidade"),
                            rs.getDouble("adicional_preco")
                    );
                    local.adicionarSetor(setor);
                }
            }
        }
    }
}