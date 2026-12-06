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
    public static final class Autenticacao implements Filter {
        public void doFilter(ServletRequest q,ServletResponse r,FilterChain chain) throws IOException,ServletException {
            var req=(HttpServletRequest)q;
            var resp=(HttpServletResponse)r;
            String p=caminho(req);
            if(p.equals("/login") || p.equals("/api/auth/login") || p.equals("/api/publico/agenda") || Web.usuario(req)!=null)
                chain.doFilter(q,r);
            else if(p.startsWith("/api/")) erro(resp,401,"Autenticação necessária");
            else resp.sendRedirect(req.getContextPath()+"/login");
        }
    }
    private static String caminho(HttpServletRequest q) { return q.getServletPath()+(q.getPathInfo()==null?"":q.getPathInfo()); }
    private static void erro(HttpServletResponse r,int status,String texto) throws IOException {
        r.setStatus(status);
        r.setContentType("application/json");
        r.getWriter().write("{\"erro\":\""+texto+"\"}");
    }
}
