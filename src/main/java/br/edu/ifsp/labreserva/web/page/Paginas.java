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

    @WebServlet({"/login","/logout"})
    public static final class Login extends Pagina {
        protected String tela() { return "login"; }
        protected void carregar(HttpServletRequest q,HttpServletResponse r) {
            q.setAttribute("email",URLDecoder.decode(Web.cookie(q,"email"),StandardCharsets.UTF_8));
        }
        protected String destino(HttpServletRequest q) { return q.getServletPath().equals("/logout")?"/login":"/agenda"; }
        protected String gravar(HttpServletRequest q,HttpServletResponse r) {
            if(q.getServletPath().equals("/logout")) { Web.sair(q); return null; }
            String email=q.getParameter("email");
            var u=Web.service(q).login(email,q.getParameter("senha"));
            Web.entrar(q,u);
            boolean lembrar=q.getParameter("lembrar")!=null;
            Web.cookie(q,r,"email",lembrar?URLEncoder.encode(email,StandardCharsets.UTF_8):"",lembrar?2592000:0);
            return "Sessão iniciada.";
        }
    }

    @WebServlet("/agenda")
    public static final class Agenda extends Pagina {
        protected String tela() { return "agenda"; }
        protected void carregar(HttpServletRequest q,HttpServletResponse r) {
            var service=Web.service(q);
            var labs=service.laboratorios();
            q.setAttribute("labs",labs);
            if(labs.isEmpty()) return;
            String lab=q.getParameter("lab");
            if(lab==null) lab=Web.cookie(q,"lab");
            long id=lab.matches("[0-9]+")?Long.parseLong(lab):labs.get(0).id();
            if(labs.stream().noneMatch(l->l.id()==id)) throw new Falha(404,"Laboratório não encontrado");
            var data=q.getParameter("data");
            var inicio=Web.segunda(data==null?Web.hoje():LocalDate.parse(data));
            var reservas=service.agenda(id,inicio);
            var dias=inicio.datesUntil(inicio.plusDays(5)).toList();
            List<Map<String,Object>> linhas=new ArrayList<>();
            for(int hora=7;hora<23;hora++) {
                var faixa=LocalTime.of(hora,0);
                List<String> celulas=new ArrayList<>();
                for(var dia:dias) {
                    String status="Livre";
                    for(var reserva:reservas) {
                        var p=reserva.pedido();
                        if(p.data().equals(dia) && !faixa.isBefore(p.inicio()) && faixa.isBefore(p.fim())) {
                            status=reserva.status().name();
                            break;
                        }
                    }
                    celulas.add(status);
                }
                linhas.add(Map.of("hora",faixa,"celulas",celulas));
            }
            Web.cookie(q,r,"lab",Long.toString(id),2592000);
            q.setAttribute("lab",id);
            q.setAttribute("dias",dias);
            q.setAttribute("linhas",linhas);
            q.setAttribute("anterior",inicio.minusWeeks(1));
            q.setAttribute("proxima",inicio.plusWeeks(1));
        }
    }

    @WebServlet("/reservas/nova")
    public static final class Nova extends Pagina {
        protected String tela() { return "nova"; }
        protected void carregar(HttpServletRequest q,HttpServletResponse r) { q.setAttribute("labs",Web.service(q).laboratorios()); }
        protected String destino(HttpServletRequest q) { return "/minhas-reservas"; }
        protected String gravar(HttpServletRequest q,HttpServletResponse r) {
            int semanas=Integer.parseInt(q.getParameter("semanas"));
            var p=new Pedido(Long.parseLong(q.getParameter("lab")),LocalDate.parse(q.getParameter("data")),
                    LocalTime.parse(q.getParameter("inicio")),LocalTime.parse(q.getParameter("fim")),
                    Integer.parseInt(q.getParameter("participantes")),q.getParameter("finalidade"));
            Web.service(q).reservar(Web.usuario(q),p,semanas,semanas!=1);
            return "Reserva registrada.";
        }
    }

    @WebServlet("/minhas-reservas")
    public static final class Minhas extends Pagina {
        protected String tela() { return "minhas"; }
        protected void carregar(HttpServletRequest q,HttpServletResponse r) {
            var service=Web.service(q);
            var u=Web.usuario(q);
            q.setAttribute("reservas",service.listar(u,true,null,null).stream()
                    .map(reserva->Map.of("reserva",reserva,"cancelar",service.podeCancelar(u,reserva))).toList());
        }
        protected String gravar(HttpServletRequest q,HttpServletResponse r) {
            Web.service(q).mudar(Web.usuario(q),id(q),Status.CANCELADA);
            return "Reserva cancelada.";
        }
    }

    @WebServlet("/admin/pendentes")
    public static final class Pendentes extends Pagina {
        protected String tela() { return "pendentes"; }
        protected void carregar(HttpServletRequest q,HttpServletResponse r) {
            q.setAttribute("reservas",Web.service(q).listar(Web.usuario(q),false,"PENDENTE",null).stream()
                    .map(reserva->Map.of("reserva",reserva)).toList());
        }
        protected String gravar(HttpServletRequest q,HttpServletResponse r) {
            var status=switch(q.getParameter("acao")) {
                case "aprovar" -> Status.CONFIRMADA;
                case "recusar" -> Status.RECUSADA;
                default -> throw new Falha(400,"Ação inválida");
            };
            Web.service(q).mudar(Web.usuario(q),id(q),status);
            return "Solicitação atualizada.";
        }
    }

    @WebServlet("/admin/laboratorios")
    public static final class Laboratorios extends Pagina {
        protected String tela() { return "laboratorios"; }
        protected void carregar(HttpServletRequest q,HttpServletResponse r) {
            var labs=Web.service(q).laboratorios();
            q.setAttribute("labs",labs);
            String id=q.getParameter("id");
            if(id!=null) labs.stream().filter(l->Long.toString(l.id()).equals(id)).findFirst()
                    .ifPresent(l->q.setAttribute("edicao",l));
        }
        protected String gravar(HttpServletRequest q,HttpServletResponse r) {
            var lab=new Laboratorio(id(q),q.getParameter("codigo"),q.getParameter("nome"),
                    Integer.parseInt(q.getParameter("capacidade")),q.getParameter("recursos"),
                    q.getParameter("ativo")!=null);
            Web.service(q).salvar(Web.usuario(q),lab);
            return "Laboratório salvo.";
        }
    }

    @WebServlet("/admin/dashboard")
    public static final class Painel extends Pagina {
        protected String tela() { return "dashboard"; }
        protected void carregar(HttpServletRequest q,HttpServletResponse r) { q.setAttribute("dashboard",Dashboard.ler(q)); }
    }
}
