package br.ifma.eventos.modelo;
import java.time.LocalDateTime;

public class IngressoCortesia extends Ingresso {

    public IngressoCortesia(String codigo, Evento evento, Participante participante, Setor setor) {
        super(codigo, evento, participante, setor);
    }

    public IngressoCortesia(int id, String codigo, Evento evento, Participante participante, Setor setor,LocalDateTime dataCompra, String status, double valorReembolso) {
        super(id, codigo, evento, participante, setor, dataCompra, status, valorReembolso);
    }

    @Override 
    public String getTipoIngresso() {
        return "CORTESIA";
    }

    @Override 
    public double calcularPreco() {
        return 0.0;
    }

    @Override 
    public double calcularReembolso(LocalDateTime dataCancelamento) {
        return 0.0;
    }
}
