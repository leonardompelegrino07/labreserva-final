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
    public static String cookie(HttpServletRequest q,String nome) {
        var cookies=q.getCookies();
        if(cookies!=null) for(var c:cookies) if(c.getName().equals(nome)) return c.getValue();
        return "";
    }
    public static void cookie(HttpServletRequest q,HttpServletResponse r,String nome,String valor,int prazo) {
        var c=new Cookie(nome,valor);
        c.setHttpOnly(true);
        c.setSecure(q.isSecure());
        c.setAttribute("SameSite","Lax");
        c.setPath(q.getContextPath().isEmpty()?"/":q.getContextPath());
        c.setMaxAge(prazo);
        r.addCookie(c);
    }
    public static LocalDate segunda(LocalDate data) { return data.minusDays(data.getDayOfWeek().getValue()-1); }
    public static LocalDate hoje() { return LocalDate.now(ZoneId.of("America/Sao_Paulo")); }
}
