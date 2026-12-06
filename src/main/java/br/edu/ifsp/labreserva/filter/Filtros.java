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
    public static final class Auditoria implements Filter {
        public void doFilter(ServletRequest q,ServletResponse r,FilterChain chain) throws IOException,ServletException {
            var req=(HttpServletRequest)q;
            var resp=(HttpServletResponse)r;
            var usuario=Web.usuario(req);
            long inicio=System.nanoTime();
            boolean falhou=true;
            try {
                chain.doFilter(q,r);
                falhou=false;
            } finally {
                req.getServletContext().log("%s usuario=%s %s %s status=%d tempo=%dms".formatted(
                        Instant.now(),usuario==null?"anonimo":usuario.id(),req.getMethod(),req.getRequestURI(),
                        falhou?500:resp.getStatus(),(System.nanoTime()-inicio)/1000000));
            }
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
    public static final class Autorizacao implements Filter {
        public void doFilter(ServletRequest q,ServletResponse r,FilterChain chain) throws IOException,ServletException {
            var req=(HttpServletRequest)q;
            var resp=(HttpServletResponse)r;
            String p=caminho(req);
            boolean api=p.equals("/api/dashboard") || p.matches("/api/reservas/[^/]+/(aprovar|recusar)")
                    || (p.matches("/api/laboratorios(/[^/]+)?") && !req.getMethod().equals("GET"));
            var usuario=Web.usuario(req);
            if((p.startsWith("/admin/") || api) && (usuario==null || usuario.perfil()!=Perfil.ADMIN)) {
                if(api) erro(resp,403,"Acesso restrito ao administrador");
                else resp.sendError(403);
            } else chain.doFilter(q,r);
        }
    }
    private static String caminho(HttpServletRequest q) { return q.getServletPath()+(q.getPathInfo()==null?"":q.getPathInfo()); }
    private static void erro(HttpServletResponse r,int status,String texto) throws IOException {
        r.setStatus(status);
        r.setContentType("application/json");
        r.getWriter().write("{\"erro\":\""+texto+"\"}");
    }
}
