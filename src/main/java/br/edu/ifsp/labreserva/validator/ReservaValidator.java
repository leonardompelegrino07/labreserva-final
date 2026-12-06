package br.edu.ifsp.labreserva.validator;

import java.time.LocalTime;
import java.util.*;
import br.edu.ifsp.labreserva.model.Model.Pedido;

public final class ReservaValidator {
    public List<String> validar(Pedido p) {
        List<String> erros=new ArrayList<>();
        if(p.laboratorioId()<1) erros.add("Informe o laboratório");
        if(p.data()==null) erros.add("Informe a data");
        if(p.inicio()==null || p.fim()==null) {
            erros.add("Informe início e fim");
        } else if(p.inicio().isBefore(LocalTime.of(7,0)) || p.fim().isAfter(LocalTime.of(23,0))
                || !p.inicio().isBefore(p.fim()) || p.inicio().toNanoOfDay()%3600000000000L!=0
                || p.fim().toNanoOfDay()%3600000000000L!=0) {
            erros.add("Use horas cheias entre 07:00 e 23:00, com fim após o início");
        }
        if(p.participantes()<1) erros.add("Informe ao menos um participante");
        if(p.finalidade()==null || p.finalidade().strip().length()<5 || p.finalidade().strip().length()>200)
            erros.add("Finalidade deve ter de 5 a 200 caracteres");
        return erros;
    }
}
