package br.ifma.eventos.persistencia;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import br.ifma.eventos.excecao.PersistenciaException;
import br.ifma.eventos.modelo.Evento;
import br.ifma.eventos.modelo.Ingresso;
import br.ifma.eventos.modelo.IngressoCortesia;
import br.ifma.eventos.modelo.IngressoInteira;
import br.ifma.eventos.modelo.IngressoMeia;
import br.ifma.eventos.modelo.Participante;
import br.ifma.eventos.modelo.Setor;

public class IngressoDAO {

    private EventoDAO eventoDAO = new EventoDAO();
    private ParticipanteDAO participanteDAO = new ParticipanteDAO();
    private LocalDAO localDAO = new LocalDAO();

    public void inserir(Ingresso ingresso) throws PersistenciaException {
        String sql = "INSERT INTO ingressos ("
                + "tipo, codigo, evento_id, participante_id, setor_id, data_compra, status, valor_reembolso"
                + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try  (Connection conn = ConexaoSQLite.conectar();
              PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

                ps.setString(1, ingresso.getTipoIngresso());
                ps.setString(2, ingresso.getCodigo());
                ps.setInt(3, ingresso.getEvento().getId());
                ps.setInt(4, ingresso.getParticipante().getId());

                if (ingresso.getSetor() != null) {
                    ps.setInt(5, ingresso.getSetor().getId());
                }else {
                    ps.setNull(5, Types.INTEGER);
                }

                ps.setString(6, ingresso.getDataCompra().toString());
                ps.setString(7, ingresso.getStatus());
                ps.setDouble(8, ingresso.getValorReembolso());
                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        ingresso.setId(rs.getInt(1));
                    }
                }
              } catch (SQLException e) {
                throw new PersistenciaException("Erro ao salvar ingresso no banco de dados.", e);
            }
        }
    public void atualizar(Ingresso ingresso) throws PersistenciaException {
        String sql = "UPDATE ingressos SET status = ?, valor_reembolso = ? WHERE id = ?";

        try (Connection conn = ConexaoSQLite.conectar();
            PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, ingresso.getStatus());
            ps.setDouble(2, ingresso.getValorReembolso());
            ps.setInt(3, ingresso.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar ingresso no banco de dados.", e);
        }
    }

    public Ingresso buscarPorCodigo(String codigo) throws PersistenciaException {
        String sql = "SELECT * FROM ingressos WHERE codigo = ?";

        try (Connection conn = ConexaoSQLite.conectar();
            PreparedStatement ps = conn.prepareStatement(sql)) {
        
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if ( rs.next()) {
                    return montarIngresso(rs);
                }
            }
       }catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar ingresso por código.", e);
       }
       return null;
    }

    public List<Ingresso> listarPorEvento(int eventoId) throws PersistenciaException {
        String sql = "SELECT * FROM ingressos WHERE evento_id = ? ORDER BY data_compra";
        List<Ingresso> ingressos = new ArrayList<>();

        try (Connection conn = ConexaoSQLite.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, eventoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ingressos.add(montarIngresso(rs));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar ingressos do evento.", e);
        }
        return ingressos;
    }

    public List<Ingresso> listarTodos() throws PersistenciaException {
        String sql = "SELECT * FROM ingressos ORDER BY data_compra DESC";
        List<Ingresso> ingressos = new ArrayList<>();

        try (Connection conn = ConexaoSQLite.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ingressos.add(montarIngresso(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar todos os ingressos.", e);
        }
        return ingressos;
    }

    public int contarAtivosPorEvento(int eventoId) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM ingressos WHERE evento_id = ? AND status != ?";

        try (Connection conn = ConexaoSQLite.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, eventoId);
            ps.setString(2, Ingresso.STATUS_CANCELADO);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao contar ingressos ativos do evento.", e);
        }
        return 0;
    }

    public int contarAtivosPorSetor(int eventoId, int setorId) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM ingressos WHERE evento_id = ? AND setor_id = ? AND status != ?";

        try (Connection conn = ConexaoSQLite.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, eventoId);
            ps.setInt(2, setorId);
            ps.setString(3, Ingresso.STATUS_CANCELADO);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao contar ingressos ativos do setor.", e);
        }
        return 0;
    }
    
    private Ingresso montarIngresso(ResultSet rs) throws SQLException, PersistenciaException {
        int id = rs.getInt("id");
        String tipo = rs.getString("tipo");
        String codigo = rs.getString("codigo");
        Evento evento = eventoDAO.buscarPorId(rs.getInt("evento_id"));
        Participante participante = participanteDAO.buscarPorId(rs.getInt("participante_id"));

        int setorId = rs.getInt("setor_id");
        Setor setor = rs.wasNull() ? null : localDAO.buscarSetorPorId(setorId);

        LocalDateTime dataCompra = LocalDateTime.parse(rs.getString("data_compra"));
        String status = rs.getString("status");
        double valorReembolso = rs.getDouble("valor_reembolso");

        if ("INTEIRA".equals(tipo)) {
            return new IngressoInteira(id, codigo, evento, participante, setor, dataCompra, status, valorReembolso);
        } else if ("MEIA".equals(tipo)) {
            return new IngressoMeia(id, codigo, evento, participante, setor, dataCompra, status, valorReembolso);
        } else if ("CORTESIA".equals(tipo)) {
            return new IngressoCortesia(id, codigo, evento, participante, setor, dataCompra, status, valorReembolso);
        } else {
            throw new PersistenciaException("Tipo de ingresso desconhecido no banco: " + tipo);
        }
    }
}
