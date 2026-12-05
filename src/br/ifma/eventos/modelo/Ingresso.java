package br.ifma.eventos.modelo;
import java.time.LocalDateTime;

import br.ifma.eventos.excecao.RegraNegocioException;

public abstract class Ingresso implements Cancelavel, Relatavel {

    public static final String STATUS_VALIDO = "VALIDO";
    public static final String STATUS_USADO = "USADO";
    public static final String STATUS_CANCELADO = "CANCELADO";

    private int id;
    private String codigo;
    private Evento evento;
    private Participante participante;
    private Setor setor;
    private LocalDateTime dataCompra;
    private String status;
    private double valorReembolso = 0.0;
    
    public Ingresso(String codigo, Evento evento,Participante participante, Setor setor) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new RegraNegocioException("O código do ingresso não pode ser vazio.");
        }
        if (evento == null ) {
            throw new RegraNegocioException("O evento não pode ser vazio.");
        }
        if (participante == null ) {
            throw new RegraNegocioException("O participante não pode ser vazio."); 
        } 
        if (!Evento.STATUS_AGENDADO.equals(evento.getStatus())) {
            throw new RegraNegocioException("Só é possível comprar ingressos para eventos agendados.");
        }
        if (participante.getIdade() < evento.getClassificacaoEtaria()) {
            throw new RegraNegocioException("O participante não atende à classificação etária do evento.");
        }
        this.codigo = codigo.trim();
        this.evento = evento;
        this.participante = participante;
        this.setor = setor;
        this.dataCompra = LocalDateTime.now();
        this.status = STATUS_VALIDO;
        this.valorReembolso = 0.0;


    }

    public Ingresso(int id, String codigo, Evento evento, Participante participante, Setor setor, LocalDateTime dataCompra, String status, double valorReembolso) {
        this.id = id;
        this.codigo = codigo;
        this.evento = evento;
        this.participante = participante;
        this.setor = setor;
        this.dataCompra = dataCompra;
        setStatus(status);
        this.valorReembolso = valorReembolso;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public Evento getEvento() {
        return evento;
    }

    public void setEvento(Evento evento) {
        this.evento = evento;
    }

    public Participante getParticipante() {
        return participante;
    }

    public void setParticipante(Participante participante) {
        this.participante = participante;
    }

    public Setor getSetor() {
        return setor;
    }

    public void setSetor(Setor setor) {
        this.setor = setor;
    }

    public LocalDateTime getDataCompra() {
        return dataCompra;
    }


    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        if (!STATUS_VALIDO.equals(status) && !STATUS_USADO.equals(status) && !STATUS_CANCELADO.equals(status)) {
            throw new RegraNegocioException("Status inválido para o ingresso.");
        }
        this.status = status;
    }

    public double getValorReembolso() {
        return valorReembolso;
    }


    public void realizarCheckIn(Evento eventoAtual) {
        if (eventoAtual == null || this.evento.getId() != eventoAtual.getId()) {
            throw new RegraNegocioException("Este ingresso pertence a outro evento.");
        }
        if (STATUS_USADO.equals(this.status)) {
            throw new RegraNegocioException("Este ingresso já foi utilizado.");
        }
        if (STATUS_CANCELADO.equals(this.status)) {
            throw new RegraNegocioException("Não é possível fazer check-in de um ingresso cancelado.");
        }
        this.status = STATUS_USADO;
    }
    
    @Override 
    public boolean isCancelado() {
        return STATUS_CANCELADO.equals(this.status);
    }
    
    @Override 
    public double cancelar(LocalDateTime dataCancelamento) {
        if (isCancelado()) {
            throw new RegraNegocioException("Este ingresso já está cancelado.");
        }
        if (STATUS_USADO.equals(this.status)) {
            throw new RegraNegocioException("Não é possível cancelar um ingresso já utilizado.");
        }
        if (dataCancelamento == null || !dataCancelamento.isBefore(evento.getDataHora()))
            throw new RegraNegocioException("Nao é possivel cancelar após o inicio do evento.");
        this.valorReembolso = calcularReembolso(dataCancelamento);
        this.status = STATUS_CANCELADO;
        return this.valorReembolso;
        }
    @Override 
    public String gerarResumo(){
        return getTipoIngresso() + " [" + codigo + "] - " + evento.getTitulo() + " | Comprador: " + participante.getNome() + " | Preço: R$ " + calcularPreco() + " | Status: " + status;
    }

    public abstract String getTipoIngresso();
    public abstract double calcularPreco();
    public abstract double calcularReembolso(LocalDateTime dataCancelamento);
    }
