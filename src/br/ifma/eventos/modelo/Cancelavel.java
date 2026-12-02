package br.ifma.eventos.modelo;

import java.time.LocalDateTime;

public interface Cancelavel {
    double cancelar(LocalDateTime dataCancelamento);
    boolean isCancelado();
}