package br.ifma.eventos.modelo;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class IngressoInteira extends Ingresso {

    public IngressoInteira(String codigo, Evento evento, Participante participante, Setor setor) {
        super(codigo, evento, participante, setor);
    }

    public IngressoInteira(int id, String codigo, Evento evento, Participante participante, Setor setor,LocalDateTime dataCompra, String status, double valorReembolso) {
        super(id, codigo, evento, participante, setor, dataCompra, status, valorReembolso);
    }

    @Override 
    public String getTipoIngresso() {
        return "INTEIRA";
    }

    @Override 
    public double calcularPreco() {
        double preco = getEvento().getValorBase();
        if (getSetor() != null)
             preco += getSetor().getAdicionalPreco();
            return preco;
    }
   
    @Override 
    public double calcularReembolso(LocalDateTime dataCancelamento) {
        long horasAntecedencia = ChronoUnit.HOURS.between(dataCancelamento,getEvento().getDataHora());
        if (horasAntecedencia >= 48)
            return calcularPreco();
        if (horasAntecedencia >= 24)
            return calcularPreco() * 0.5;
        else
            return 0.0;
    }
}
