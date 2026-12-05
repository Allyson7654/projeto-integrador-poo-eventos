package br.ifma.eventos.modelo;
import java.time.LocalDateTime;
import br.ifma.eventos.excecao.RegraNegocioException;

public class Show extends Evento {

    private String atracaoPrincipal;

    public Show(String titulo, LocalDateTime dataHora, Local local, double valorBase, int classificacaoEtaria, String atracaoPrincipal) {
        super(titulo, dataHora, local, valorBase, classificacaoEtaria);
        setAtracaoPrincipal(atracaoPrincipal);
    }

    public Show(int id, String titulo, LocalDateTime dataHora, Local local, double valorBase, int classificacaoEtaria, String status, String atracaoPrincipal) {
        super(id, titulo, dataHora, local, valorBase, classificacaoEtaria, status);
        setAtracaoPrincipal(atracaoPrincipal);
    }

    public String getAtracaoPrincipal() {
        return atracaoPrincipal;
    }

    public void setAtracaoPrincipal(String atracaoPrincipal) {
        if (atracaoPrincipal == null || atracaoPrincipal.trim().isEmpty()) {
            throw new RegraNegocioException("A atração principal do show não pode ser vazia.");
        }
        this.atracaoPrincipal = atracaoPrincipal.trim();
    }

    @Override 
    public String getTipoEvento() {
        return "SHOW";
    }

    @Override 
    public int getCapacidadeMaxima() {
        if (getLocal().getSetores().isEmpty()) {
            return getLocal().getCapacidadeTotal();
        } else {
            int capacidadeMaxima = 0;
            for (Setor setor : getLocal().getSetores()) {
                capacidadeMaxima += setor.getCapacidade();
            }
            return capacidadeMaxima;
        }
    }

    @Override
    public String gerarResumo() {
        return super.gerarResumo() + " | Atração Principal: " + atracaoPrincipal;
    }
}
