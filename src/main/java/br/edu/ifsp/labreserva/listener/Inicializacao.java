package br.edu.ifsp.labreserva.listener;

import java.util.concurrent.atomic.AtomicInteger;
import java.sql.DriverManager;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import br.edu.ifsp.labreserva.service.LabService;

public final class Inicializacao implements ServletContextListener, HttpSessionListener {
    public void contextInitialized(ServletContextEvent e) {
        var ctx=e.getServletContext();
        ctx.setAttribute("online",new AtomicInteger());
        try {
            LabService.Conexao fonte=()->DriverManager.getConnection("jdbc:mysql://localhost:3306/labreserva","labreserva",System.getProperty("labreserva.db.password"));
            ctx.setAttribute("service",new LabService(fonte));
            try(var c=fonte.abrir()) { ctx.log("Banco disponível: "+c.isValid(3)); }
        } catch(Exception ex) { ctx.log("Falha ao testar banco de dados",ex); }
    }
    public void contextDestroyed(ServletContextEvent e) { e.getServletContext().log("LabReserva encerrado"); }
    public void sessionCreated(HttpSessionEvent e) { contador(e).incrementAndGet(); }
    public void sessionDestroyed(HttpSessionEvent e) { contador(e).decrementAndGet(); }
    private AtomicInteger contador(HttpSessionEvent e) {
        return (AtomicInteger)e.getSession().getServletContext().getAttribute("online");
    }
}
