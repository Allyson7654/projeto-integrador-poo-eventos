package br.ifma.eventos.servico;

import br.ifma.eventos.excecao.PersistenciaException;
import br.ifma.eventos.excecao.RegraNegocioException;
import br.ifma.eventos.modelo.Cancelavel;
import br.ifma.eventos.modelo.Evento;
import br.ifma.eventos.modelo.Ingresso;
import br.ifma.eventos.modelo.IngressoCortesia;
import br.ifma.eventos.modelo.IngressoInteira;
import br.ifma.eventos.modelo.IngressoMeia;
import br.ifma.eventos.modelo.Local;
import br.ifma.eventos.modelo.Oficina;
import br.ifma.eventos.modelo.Participante;
import br.ifma.eventos.modelo.Relatavel;
import br.ifma.eventos.modelo.Setor;
import br.ifma.eventos.persistencia.ConexaoSQLite;
import br.ifma.eventos.persistencia.EventoDAO;
import br.ifma.eventos.persistencia.IngressoDAO;
import br.ifma.eventos.persistencia.LocalDAO;
import br.ifma.eventos.persistencia.ParticipanteDAO;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class AgendaCulturalService {

    private LocalDAO localDAO = new LocalDAO();
    private ParticipanteDAO participanteDAO = new ParticipanteDAO();
    private EventoDAO eventoDAO = new EventoDAO();
    private IngressoDAO ingressoDAO = new IngressoDAO();

    public AgendaCulturalService() throws PersistenciaException {
        ConexaoSQLite.inicializarBanco();
    }

    public void cadastrarLocal(Local local) throws PersistenciaException {
        if (local == null) {
            throw new RegraNegocioException("O local não pode ser nulo.");
        }
        localDAO.inserir(local);
    }

    public List<Local> listarLocais() throws PersistenciaException {
        return localDAO.listarTodos();
    }


    public void cadastrarParticipante(Participante participante) throws PersistenciaException {
        if (participante == null) {
            throw new RegraNegocioException("O participante não pode ser nulo.");
        }
        if(participanteDAO.buscarPorCpf(participante.getCpf()) != null) {
            throw new RegraNegocioException("Já existe um participante cadastrado com este CPF.");
        }
        participanteDAO.inserir(participante);
    }

    public List<Participante> listarParticipantes() throws PersistenciaException {
        return participanteDAO.listarTodos();
    }

    public Participante buscarParticipantePorCpf(String cpf) throws PersistenciaException {
        return participanteDAO.buscarPorCpf(cpf);
    }

    public void cadastrarEvento(Evento evento) throws PersistenciaException {
        if (evento == null || evento.getLocal() == null) {
            throw new RegraNegocioException("Evento e local são obrigatórios.");
        }
        if (eventoDAO.existeConflitoHorario(evento.getLocal().getId(), evento.getDataHora())) {
            throw new RegraNegocioException("Já existe um evento agendado neste local e horário.");
        }
        if (evento instanceof Oficina) {
            Oficina oficina = (Oficina) evento;
            if (oficina.getLimiteVagas() > evento.getLocal().getCapacidadeTotal()) {
                throw new RegraNegocioException("O limite de vagas da oficina excede a capacidade do local.");
            }
        }
        eventoDAO.inserir(evento);
    }

    public List<Evento> listarEventos() throws PersistenciaException {
        return eventoDAO.listarTodos();
    }

    public Evento buscarEventoPorId(int id) throws PersistenciaException {
        return eventoDAO.buscarPorId(id);
    }

    public void cancelarEvento(int eventoId) throws PersistenciaException {
        Evento evento = eventoDAO.buscarPorId(eventoId);
        if (evento == null) {
            throw new RegraNegocioException("Evento não encontrado.");
        }
        Cancelavel cancelavel = evento;
        cancelavel.cancelar(LocalDateTime.now());
        eventoDAO.atualizar(evento);
    }

    public Ingresso venderIngresso(int eventoId, int participanteId, Integer setorId, String tipoIngresso)
            throws PersistenciaException {

        Evento evento = eventoDAO.buscarPorId(eventoId);
        if (evento == null) {
            throw new RegraNegocioException("Evento não encontrado.");
        }

        Participante participante = participanteDAO.buscarPorId(participanteId);
        if (participante == null) {
            throw new RegraNegocioException("Participante não encontrado.");
        }

        Setor setor = null;
        if (setorId != null) {
            setor = localDAO.buscarSetorPorId(setorId);
            if (setor == null) {
                throw new RegraNegocioException("Setor não encontrado.");
            }
        }

        int capacidadeMaxima = evento.getLocal().getCapacidadeTotal();
        if (evento instanceof Oficina) {
            capacidadeMaxima = Math.min(capacidadeMaxima, ((Oficina) evento).getLimiteVagas());
        }

        int vendidosEvento = ingressoDAO.contarAtivosPorEvento(eventoId);
        if (vendidosEvento >= capacidadeMaxima) {
            throw new RegraNegocioException("Lotação máxima do evento atingida!");
        }

        if (setor != null) {
            int vendidosSetor = ingressoDAO.contarAtivosPorSetor(eventoId, setor.getId());
            if (vendidosSetor >= setor.getCapacidade()) {
                throw new RegraNegocioException("Lotação máxima do setor " + setor.getNome() + " atingida!");
            }
        }

        String codigo = "ING-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Ingresso ingresso;

        if ("INTEIRA".equalsIgnoreCase(tipoIngresso)) {
            ingresso = new IngressoInteira(codigo, evento, participante, setor);
        } else if ("MEIA".equalsIgnoreCase(tipoIngresso)) {
            ingresso = new IngressoMeia(codigo, evento, participante, setor);
        } else if ("CORTESIA".equalsIgnoreCase(tipoIngresso)) {
            ingresso = new IngressoCortesia(codigo, evento, participante, setor);
        } else {
            throw new RegraNegocioException("Tipo de ingresso inválido: " + tipoIngresso);
        }

        ingressoDAO.inserir(ingresso);
        return ingresso;
    }

    public double cancelarIngresso(String codigo, LocalDateTime dataCancelamento) throws PersistenciaException {
        Ingresso ingresso = ingressoDAO.buscarPorCodigo(codigo);
        if (ingresso == null) {
            throw new RegraNegocioException("Ingresso não encontrado para o código informado.");
        }
        Cancelavel cancelavel = ingresso;
        double reembolso = cancelavel.cancelar(dataCancelamento);
        ingressoDAO.atualizar(ingresso);
        return reembolso;
    }

    public List<Ingresso> listarIngressosPorEvento(int eventoId) throws PersistenciaException {
        return ingressoDAO.listarPorEvento(eventoId);
    }

    public List<Ingresso> listarTodosIngressos() throws PersistenciaException {
        return ingressoDAO.listarTodos();
    }


    public Ingresso realizarCheckIn(String codigoIngresso, int eventoId) throws PersistenciaException {
        Evento evento = eventoDAO.buscarPorId(eventoId);
        if (evento == null) {
            throw new RegraNegocioException("Evento não encontrado.");
        }
        Ingresso ingresso = ingressoDAO.buscarPorCodigo(codigoIngresso);
        if (ingresso == null) {
            throw new RegraNegocioException("Ingresso não encontrado.");
        }
        ingresso.realizarCheckIn(evento);
        ingressoDAO.atualizar(ingresso);
        return ingresso;
    }

    public String gerarResumo(Relatavel objeto) {
        return objeto.gerarResumo();
    }

    public String gerarRelatorioEvento(int eventoId) throws PersistenciaException {
        Evento evento = eventoDAO.buscarPorId(eventoId);
        if (evento == null) {
            throw new RegraNegocioException("Evento não encontrado.");
        }

        List<Ingresso> ingressos = ingressoDAO.listarPorEvento(eventoId);
        int capacidadeMaxima = evento.getLocal().getCapacidadeTotal();
        if (evento instanceof Oficina) {
            capacidadeMaxima = Math.min(capacidadeMaxima, ((Oficina) evento).getLimiteVagas());
        }

        int ativos = 0;
        int usados = 0;
        int cancelados = 0;
        double arrecadacaoBruta = 0.0;
        double totalReembolsos = 0.0;

        for (Ingresso ing : ingressos) {
            double preco = ing.calcularPreco(); 
            arrecadacaoBruta += preco;

            if (Ingresso.STATUS_CANCELADO.equals(ing.getStatus())) {
                cancelados++;
                totalReembolsos += ing.getValorReembolso();
            } else {
                ativos++;
                if (Ingresso.STATUS_USADO.equals(ing.getStatus())) {
                    usados++;
                }
            }
        }

        double receitaLiquida = arrecadacaoBruta - totalReembolsos;
        double ocupacao = (capacidadeMaxima > 0) ? (ativos * 100.0 / capacidadeMaxima) : 0.0;

        return "=== RELATÓRIO DO EVENTO ===\n"
                + gerarResumo(evento) + "\n"
                + String.format("Ocupação: %d / %d (%.1f%%)\n", ativos, capacidadeMaxima, ocupacao)
                + String.format("Check-ins realizados: %d | Cancelados: %d\n", usados, cancelados)
                + String.format("Arrecadação Bruta: R$ %.2f\n", arrecadacaoBruta)
                + String.format("Total em Reembolsos: R$ %.2f\n", totalReembolsos)
                + String.format("Receita Líquida: R$ %.2f", receitaLiquida);
    }

    public String gerarRelatorioPeriodo(LocalDateTime inicio, LocalDateTime fim) throws PersistenciaException {
        if (inicio == null || fim == null || fim.isBefore(inicio)) {
            throw new RegraNegocioException("Período inválido para o relatório.");
        }

        List<Evento> todosEventos = eventoDAO.listarTodos();
        int totalEventos = 0;
        int totalIngressosAtivos = 0;
        double receitaLiquidaTotal = 0.0;
        StringBuilder sb = new StringBuilder("=== RELATÓRIO POR PERÍODO ===\n");

        for (Evento evento : todosEventos) {
            LocalDateTime data = evento.getDataHora();
            if (!data.isBefore(inicio) && !data.isAfter(fim)) {
                totalEventos++;
                List<Ingresso> ingressos = ingressoDAO.listarPorEvento(evento.getId());
                int ativosEvento = 0;
                double receitaEvento = 0.0;

                for (Ingresso ing : ingressos) {
                    receitaEvento += ing.calcularPreco();
                    if (Ingresso.STATUS_CANCELADO.equals(ing.getStatus())) {
                        receitaEvento -= ing.getValorReembolso();
                    } else {
                        ativosEvento++;
                    }
                }

                totalIngressosAtivos += ativosEvento;
                receitaLiquidaTotal += receitaEvento;
                sb.append(String.format("- %s (%s) | Ingressos ativos: %d | Receita: R$ %.2f\n",
                        evento.getTitulo(), evento.getTipoEvento(), ativosEvento, receitaEvento));
            }
        }

        sb.append(String.format("\nTotal de eventos no período: %d\n", totalEventos));
        sb.append(String.format("Total de ingressos ativos: %d\n", totalIngressosAtivos));
        sb.append(String.format("Receita Líquida Geral: R$ %.2f", receitaLiquidaTotal));
        return sb.toString();
    }
}