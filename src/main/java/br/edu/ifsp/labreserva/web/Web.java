package br.edu.ifsp.labreserva.web;

import java.time.*;
import jakarta.servlet.http.*;
import br.edu.ifsp.labreserva.model.Model.*;
import br.edu.ifsp.labreserva.service.*;

public final class Web {
    private Web() {}
    public static LabService service(HttpServletRequest q) {
        return (LabService)q.getServletContext().getAttribute("service");
    }
    public static Sessao usuario(HttpServletRequest q) {
        var sessao=q.getSession(false);
        return sessao==null?null:(Sessao)sessao.getAttribute("usuario");
    }
    public static void entrar(HttpServletRequest q,Sessao usuario) {
        q.getSession(true);
        q.changeSessionId();
        q.getSession(false).setAttribute("usuario",usuario);
    }
    public static void sair(HttpServletRequest q) { q.getSession(false).invalidate(); }
    public static LocalDate segunda(LocalDate data) { return data.minusDays(data.getDayOfWeek().getValue()-1); }
    public static LocalDate hoje() { return LocalDate.now(ZoneId.of("America/Sao_Paulo")); }
}
