package br.ifma.eventos.modelo;
import br.ifma.eventos.excecao.RegraNegocioException;
import java.time.LocalDateTime;

public class Oficina extends Evento {

    private String instrutor;
    private int limiteVagas;

    public Oficina(String titulo, LocalDateTime dataHora, Local local, double valorBase, int classificacaoEtaria, String instrutor, int limiteVagas) {
        super(titulo, dataHora, local, valorBase, classificacaoEtaria);
        setInstrutor(instrutor);
        setLimiteVagas(limiteVagas);
    }

    public Oficina(int id, String titulo, LocalDateTime dataHora, Local local, double valorBase, int classificacaoEtaria, String status, String instrutor, int limiteVagas) {
        super(id, titulo, dataHora, local, valorBase, classificacaoEtaria, status);
        setInstrutor(instrutor);
        setLimiteVagas(limiteVagas);
    }

    public String getInstrutor() {
        return instrutor;
    }

    public void setInstrutor(String instrutor) {
        if (instrutor == null || instrutor.trim().isEmpty()) {
            throw new RegraNegocioException("O instrutor da oficina não pode ser vazio.");
        }
        this.instrutor = instrutor.trim();
    }

    public int getLimiteVagas() {
        return limiteVagas;
    }

    public void setLimiteVagas(int limiteVagas) {
        if (limiteVagas <= 0) {
            throw new RegraNegocioException("O limite de vagas deve ser maior que zero.");
        }
        if (limiteVagas > getLocal().getCapacidadeTotal()) {
            throw new RegraNegocioException("O limite de vagas não pode ser maior que a capacidade total do local.");
        }
        this.limiteVagas = limiteVagas;
    }

    @Override 
    public String getTipoEvento() {
        return "OFICINA";
    }

    @Override 
    public int getCapacidadeMaxima() {
        return limiteVagas;
    }

    @Override
    public String gerarResumo() {
        return super.gerarResumo() + " | Instrutor: " + instrutor + " | Limite de Vagas: " + limiteVagas;
    }
}

