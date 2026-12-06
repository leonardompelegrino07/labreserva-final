package br.edu.ifsp.labreserva.web.page;

import java.io.IOException;
import java.net.URLEncoder;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import br.edu.ifsp.labreserva.model.Model.*;
import br.edu.ifsp.labreserva.service.Falha;
import br.edu.ifsp.labreserva.web.Web;
import br.edu.ifsp.labreserva.web.api.Dashboard;

public final class Paginas {
    public abstract static class Pagina extends HttpServlet {
        protected abstract String tela();
        protected void carregar(HttpServletRequest q,HttpServletResponse r) {}
        protected String gravar(HttpServletRequest q,HttpServletResponse r) { throw new Falha(405,"Método não permitido"); }
        protected String destino(HttpServletRequest q) { return q.getServletPath(); }
        private void render(HttpServletRequest q,HttpServletResponse r) throws ServletException,IOException {
            q.setAttribute("tela",tela());
            q.setAttribute("usuario",Web.usuario(q));
            q.getRequestDispatcher("/WEB-INF/jsp/layout.jsp").forward(q,r);
        }
        protected void doGet(HttpServletRequest q,HttpServletResponse r) throws IOException,ServletException {
            var s=q.getSession(false);
            if(s!=null) {
                q.setAttribute("sucesso",s.getAttribute("sucesso"));
                s.removeAttribute("sucesso");
            }
            try { carregar(q,r); }
            catch(Falha e) { r.sendError(e.status()); return; }
            catch(DateTimeException | NumberFormatException e) { r.sendError(400); return; }
            render(q,r);
        }
        protected void doPost(HttpServletRequest q,HttpServletResponse r) throws IOException,ServletException {
            try {
                String mensagem=gravar(q,r);
                var s=q.getSession(false);
                if(s!=null) s.setAttribute("sucesso",mensagem);
                r.setStatus(303);
                r.setHeader("Location",q.getContextPath()+destino(q));
                return;
            } catch(Falha e) {
                q.setAttribute("erro",e.getMessage().split(" \\| "));
                r.setStatus(e.status());
            } catch(DateTimeException | NumberFormatException e) {
                q.setAttribute("erro",List.of("Confira os campos numéricos, data e horários."));
                r.setStatus(400);
            }
            carregar(q,r);
            render(q,r);
        }
        protected long id(HttpServletRequest q) { return Long.parseLong(q.getParameter("id")); }
    }
}
