package br.edu.ifsp.labreserva.web.api;

import java.util.concurrent.atomic.AtomicInteger;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import jakarta.servlet.http.HttpServletRequest;
import br.edu.ifsp.labreserva.service.DashboardService;
import br.edu.ifsp.labreserva.web.Web;

public final class Dashboard {
    private Dashboard() {}
    public static DashboardService.DashboardDto ler(HttpServletRequest q) {
        try {
            var fonte=(DataSource)InitialContext.doLookup("java:comp/env/jdbc/LabReservaDB");
            var online=(AtomicInteger)q.getServletContext().getAttribute("online");
            return new DashboardService(fonte).consultar(Web.usuario(q),Web.segunda(Web.hoje()),online.get());
        } catch(NamingException e) { throw new IllegalStateException("DataSource indisponível",e); }
    }
}
