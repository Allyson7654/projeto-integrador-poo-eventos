package br.ifma.eventos.modelo;
import java.time.LocalDateTime;
import br.ifma.eventos.excecao.RegraNegocioException;

public class Palestra extends Evento {

    private String palestrante;

    public Palestra(String titulo, LocalDateTime dataHora, Local local, double valorBase, int classificacaoEtaria, String palestrante) {
        super(titulo, dataHora, local, valorBase, classificacaoEtaria);
        setPalestrante(palestrante);
    }

    public Palestra(int id, String titulo, LocalDateTime dataHora, Local local, double valorBase,int classificacaoEtaria, String status, String palestrante) {
        super(id, titulo, dataHora, local, valorBase, classificacaoEtaria, status);
        setPalestrante(palestrante); 
   
    }

    public String getPalestrante() {
        return palestrante;
    }

    public void setPalestrante(String palestrante) {
        if (palestrante == null || palestrante.trim().isEmpty()) {
            throw new RegraNegocioException("O palestrante não pode ser vazio.");
        }
        this.palestrante = palestrante.trim();
    }

    @Override 
    public String getTipoEvento() {
        return "PALESTRA";
    }

    @Override
    public int getCapacidadeMaxima() {
        return getLocal().getCapacidadeTotal();

    }

    @Override 
    public String gerarResumo() {
        return super.gerarResumo() + " | Palestrante: " + palestrante;
    }


    

    
    
}
