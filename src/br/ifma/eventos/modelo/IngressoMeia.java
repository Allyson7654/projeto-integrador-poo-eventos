package br.ifma.eventos.modelo;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class IngressoMeia extends Ingresso {

    public IngressoMeia(String codigo, Evento evento, Participante participante, Setor setor) {
        super(codigo, evento, participante, setor);
    }

    public IngressoMeia(int id, String codigo, Evento evento, Participante participante, Setor setor,LocalDateTime dataCompra, String status, double valorReembolso) {
        super(id, codigo, evento, participante, setor, dataCompra, status, valorReembolso);
    }

    @Override 
    public String getTipoIngresso() {
        return "MEIA";
    }
    
    @Override 
    public double calcularPreco() {
        double preco = getEvento().getValorBase() * 0.5;
        if (getSetor() != null)
             preco += getSetor().getAdicionalPreco();
            return preco;
    }

    @Override 
    public double calcularReembolso(LocalDateTime dataCancelamento) {
        long horasAntecedencia = ChronoUnit.HOURS.between(dataCancelamento,getEvento().getDataHora());
        if (horasAntecedencia >= 48)
            return calcularPreco() * 0.8;
        if (horasAntecedencia >= 24)
            return calcularPreco() * 0.4;
        else
            return 0.0;
    }
}
