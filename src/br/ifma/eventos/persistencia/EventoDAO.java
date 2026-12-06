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
import br.ifma.eventos.modelo.Local;
import br.ifma.eventos.modelo.Oficina;
import br.ifma.eventos.modelo.Palestra;
import br.ifma.eventos.modelo.Show;

    public class EventoDAO {

    private LocalDAO localDAO = new LocalDAO();

    public void inserir(Evento evento) throws PersistenciaException {
        String sql = "INSERT INTO eventos ("
        + "tipo, titulo, data_hora, local_id, valor_base, classificacao_etaria, status, "
        + "atracao_principal, instrutor, limite_vagas, palestrante"
        + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexaoSQLite.conectar();
        PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            ps.setString(1, evento.getTipoEvento());
            ps.setString(2, evento.getTitulo());
            ps.setString(3, evento.getDataHora().toString());
            ps.setInt(4, evento.getLocal().getId());
            ps.setDouble(5, evento.getValorBase());
            ps.setInt(6, evento.getClassificacaoEtaria());
            ps.setString(7, evento.getStatus());

            if (evento instanceof Show) {
                Show show = (Show) evento;
                ps.setString(8, show.getAtracaoPrincipal());
                ps.setNull(9, Types.VARCHAR);
                ps.setNull(10, Types.INTEGER);
                ps.setNull(11, Types.VARCHAR);
            }else if (evento instanceof Oficina) {
                Oficina oficina = (Oficina) evento;
                ps.setNull(8, Types.VARCHAR);
                ps.setString(9, oficina.getInstrutor());
                ps.setInt(10, oficina.getLimiteVagas());
                ps.setNull(11, Types.VARCHAR);
            }else if (evento instanceof Palestra) {
                Palestra palestra = (Palestra) evento;
                ps.setNull(8, Types.VARCHAR);
                ps.setNull(9, Types.VARCHAR);
                ps.setNull(10, Types.INTEGER);
                ps.setString(11, palestra.getPalestrante());
            }else {
                ps.setNull(8, Types.VARCHAR);
                ps.setNull(9, Types.VARCHAR);
                ps.setNull(10, Types.INTEGER);
                ps.setNull(11, Types.VARCHAR);
            }
            
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    evento.setId(rs.getInt(1));
                }
            }
        }catch (SQLException e) {
            throw new PersistenciaException("Erro ao salvar evento no banco de dados.", e);
        }
    }

    public void atualizar(Evento evento) throws PersistenciaException {
        String sql = "UPDATE eventos SET data_hora = ?, status = ? WHERE id = ?";

        try (Connection conn = ConexaoSQLite.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, evento.getDataHora().toString());
            ps.setString(2, evento.getStatus());
            ps.setInt(3, evento.getId());
            ps.executeUpdate();
         } catch  (SQLException e) {
                throw new PersistenciaException("Erro ao atualizar evento no banco de dados.", e);
            }
        }

        public List<Evento> listarTodos() throws PersistenciaException {
        String sql = "SELECT * FROM eventos ORDER BY data_hora";
        List<Evento> eventos = new ArrayList<>();

        try (Connection conn = ConexaoSQLite.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                eventos.add(montarEvento(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar eventos.", e);
        }
        return eventos;
    }

    public Evento buscarPorId(int id) throws PersistenciaException {
        String sql = "SELECT * FROM eventos WHERE id = ?";

        try (Connection conn = ConexaoSQLite.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return montarEvento(rs);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar evento por ID.", e);
        }
        return null;
    }
    
    public boolean existeConflitoHorario(int localId, LocalDateTime dataHora) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM eventos WHERE local_id = ? AND data_hora = ? AND status != ?";

        try (Connection conn = ConexaoSQLite.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, localId);
            ps.setString(2, dataHora.toString());
            ps.setString(3, Evento.STATUS_CANCELADO);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao verificar conflito de horário no local.", e);
        }
        return false;
    }

    private Evento montarEvento(ResultSet rs) throws SQLException, PersistenciaException {
        int id = rs.getInt("id");
        String tipo = rs.getString("tipo");
        String titulo = rs.getString("titulo");
        LocalDateTime dataHora = LocalDateTime.parse(rs.getString("data_hora"));
        Local local = localDAO.buscarPorId(rs.getInt("local_id"));
        double valorBase = rs.getDouble("valor_base");
        int classificacaoEtaria = rs.getInt("classificacao_etaria");
        String status = rs.getString("status");

        if ("SHOW".equals(tipo)) {
            return new Show(id, titulo, dataHora, local, valorBase, classificacaoEtaria, status,
                    rs.getString("atracao_principal"));
        } else if ("OFICINA".equals(tipo)) {
            return new Oficina(id, titulo, dataHora, local, valorBase, classificacaoEtaria, status,
                    rs.getString("instrutor"), rs.getInt("limite_vagas"));
        } else if ("PALESTRA".equals(tipo)) {
            return new Palestra(id, titulo, dataHora, local, valorBase, classificacaoEtaria, status,
                    rs.getString("palestrante"));
        } else {
            throw new PersistenciaException("Tipo de evento desconhecido no banco: " + tipo);
        }
      
    }
}
