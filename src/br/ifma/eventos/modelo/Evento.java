package br.ifma.eventos.modelo;
import java.time.LocalDateTime;
import br.ifma.eventos.excecao.RegraNegocioException;

public abstract class Evento implements Cancelavel, Relatavel { 

    public static final String STATUS_AGENDADO = "AGENDADO";
    public static final String STATUS_ADIADO = "ADIADO"; 
    public static final String STATUS_CANCELADO = "CANCELADO";
    public static final String STATUS_REALIZADO = "REALIZADO";

    private int id;
    private String titulo;
    private LocalDateTime dataHora;
    private Local local;
    private double valorBase;
    private int classificacaoEtaria;
    private String status;
    public Evento(String titulo, LocalDateTime dataHora, Local local, double valorBase, int classificacaoEtaria) {
        
        setTitulo(titulo);
        setDataHora(dataHora);
        setLocal(local);
        setValorBase(valorBase);
        setClassificacaoEtaria(classificacaoEtaria);
        this.status = STATUS_AGENDADO;

    }

    public Evento(int id, String titulo, LocalDateTime dataHora, Local local, double valorBase, int classificacaoEtaria,String status) {
        this(titulo, dataHora, local, valorBase, classificacaoEtaria);
        this.id = id;
        setStatus(status);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new RegraNegocioException("O título do evento não pode ser vazio.");
        }
        this.titulo = titulo;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        if (dataHora == null) {
            throw new RegraNegocioException("A data e hora do evento não podem ser vazias.");
        }
        this.dataHora = dataHora;
    }

    public Local getLocal() {
        return local;
    }

    public void setLocal(Local local) {
        if (local == null) {
            throw new RegraNegocioException("O local do evento não pode ser vazio.");
        }
        this.local = local;
    }

    public double getValorBase() {
        return valorBase;
    }

    public void setValorBase(double valorBase) {
        if (valorBase < 0.0) {
            throw new RegraNegocioException("O valor base do evento não pode ser negativo.");
        }
        
        this.valorBase = valorBase;
    }

    public int getClassificacaoEtaria() {
        return classificacaoEtaria;
    }

    public void setClassificacaoEtaria(int classificacaoEtaria) {
        if (classificacaoEtaria < 0 || classificacaoEtaria > 18) {
            throw new RegraNegocioException("A classificação etária do evento não pode ser negativa ou maior que 18.");
        }
        this.classificacaoEtaria = classificacaoEtaria;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        if (!STATUS_AGENDADO.equals(status) && !STATUS_ADIADO.equals(status) && !STATUS_CANCELADO.equals(status) && !STATUS_REALIZADO.equals(status)) {
            throw new RegraNegocioException("Status inválido para o evento.");
        }
        this.status = status;
    }

    public boolean isCancelado() {
        return STATUS_CANCELADO.equals(this.status);
    }
    
    public double cancelar(LocalDateTime dataCancelamento) {
        if (isCancelado()) {
            throw new RegraNegocioException("O evento já está cancelado.");
        }
        if (STATUS_REALIZADO.equals(this.status)) {
            throw new RegraNegocioException("Não é possível cancelar um evento já realizado.");
        }
        this.status = STATUS_CANCELADO;
        return 0.0;
        }


    public String gerarResumo() {
        return getTipoEvento() + " : " + titulo + " | Local: " + local.getNome() + " | Status: " + status;
    }


    public abstract String getTipoEvento();
    public abstract int getCapacidadeMaxima();

    @Override 
    public String toString() {
        return titulo + " (" + getTipoEvento() + ")";
    }
}
