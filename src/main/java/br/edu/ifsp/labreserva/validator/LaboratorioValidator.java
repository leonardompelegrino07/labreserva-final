package br.edu.ifsp.labreserva.validator;

import java.util.*;
import br.edu.ifsp.labreserva.model.Model.Laboratorio;

public final class LaboratorioValidator {
    public List<String> validar(Laboratorio l) {
        List<String> erros=new ArrayList<>();
        if(l.codigo()==null || !l.codigo().matches("[A-Z0-9-]{1,20}")) erros.add("Código inválido");
        if(l.nome()==null || l.nome().isBlank() || l.nome().length()>120) erros.add("Nome inválido");
        if(l.capacidade()<1) erros.add("Capacidade deve ser positiva");
        if(l.recursos()==null || l.recursos().length()>500) erros.add("Recursos inválidos");
        return erros;
    }
}
