package br.edu.ifsp.labreserva.filter;

import java.io.IOException;
import java.time.Instant;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import br.edu.ifsp.labreserva.web.Web;
import br.edu.ifsp.labreserva.model.Model.Perfil;

public final class Filtros {
    public static final class Encoding implements Filter {
        public void doFilter(ServletRequest q,ServletResponse r,FilterChain chain) throws IOException,ServletException {
            q.setCharacterEncoding("UTF-8");
            r.setCharacterEncoding("UTF-8");
            chain.doFilter(q,r);
        }
    }
}
