package br.edu.ifsp.labreserva.web.api;

import java.io.*;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.regex.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import com.google.gson.*;
import br.edu.ifsp.labreserva.dto.ApiDto;
import br.edu.ifsp.labreserva.model.Model.*;
import br.edu.ifsp.labreserva.service.*;
import br.edu.ifsp.labreserva.web.Web;

@WebServlet("/api/*")
public final class FrontController extends HttpServlet {
    @FunctionalInterface private interface Command { Saida executar(Entrada e) throws IOException; }
    private record Rota(String metodo,Pattern caminho,Command command) {}
    private record Saida(int status,Object corpo) {}
    private record Entrada(HttpServletRequest q,Matcher caminho) {
        LabService service() { return Web.service(q); }
        Sessao usuario() { return Web.usuario(q); }
        long id() { return Long.parseLong(caminho.group(1)); }
        <T> T corpo(Class<T> tipo) throws IOException {
            var corpo=JSON.fromJson(q.getReader(),tipo);
            if(corpo==null) throw new Falha(400,"Envie um objeto JSON");
            return corpo;
        }
    }
    private static final Gson JSON=new Gson();
    private final List<Rota> rotas=new ArrayList<>();
    private void rota(String metodo,String caminho,Command command) {
        rotas.add(new Rota(metodo,Pattern.compile(caminho),command));
    }
    public void init() {
        rota("POST","/auth/login",e->{
            var login=e.corpo(ApiDto.Login.class);
            var usuario=e.service().login(login.email(),login.senha());
            Web.entrar(e.q(),usuario);
            return new Saida(200,ApiDto.usuario(usuario));
        });
        rota("POST","/auth/logout",e->{Web.sair(e.q()); return new Saida(204,null);});
        rota("GET","/auth/me",e->new Saida(200,ApiDto.usuario(e.usuario())));
        rota("GET","/laboratorios",e->new Saida(200,e.service().laboratorios().stream().map(ApiDto::lab).toList()));
        rota("POST","/laboratorios",e->salvarLab(e,0));
        rota("PUT","/laboratorios/([0-9]+)",e->salvarLab(e,e.id()));
        rota("GET","/reservas",e->{
            String status=e.q().getParameter("status");
            String lab=e.q().getParameter("lab");
            if(status!=null) Status.valueOf(status);
            return new Saida(200,e.service().listar(e.usuario(),false,status,lab==null?null:Long.valueOf(lab))
                    .stream().map(ApiDto::reserva).toList());
        });
        rota("POST","/reservas",e->reservar(e,false));
        rota("POST","/reservas/recorrentes",e->reservar(e,true));
        rota("DELETE","/reservas/([0-9]+)",e->mudar(e,Status.CANCELADA));
        rota("PATCH","/reservas/([0-9]+)/aprovar",e->mudar(e,Status.CONFIRMADA));
        rota("PATCH","/reservas/([0-9]+)/recusar",e->mudar(e,Status.RECUSADA));
        rota("GET","/publico/agenda",e->{
            String codigo=e.q().getParameter("lab");
            var lab=e.service().laboratorios().stream().filter(l->l.codigo().equals(codigo)).findFirst()
                    .orElseThrow(()->new Falha(404,"Laboratório não encontrado"));
            String data=e.q().getParameter("data");
            return new Saida(200,e.service().agenda(lab.id(),Web.segunda(data==null?Web.hoje():LocalDate.parse(data)))
                    .stream().map(ApiDto::faixa).toList());
        });
        rota("GET","/dashboard",e->new Saida(200,Dashboard.ler(e.q())));
    }
    private Saida salvarLab(Entrada e,long id) throws IOException {
        var lab=e.service().salvar(e.usuario(),ApiDto.entidade(id,e.corpo(ApiDto.Lab.class)));
        return new Saida(id==0?201:200,ApiDto.lab(lab));
    }
    private Saida reservar(Entrada e,boolean recorrente) throws IOException {
        var p=e.corpo(ApiDto.PedidoDto.class);
        var pedido=new Pedido(p.laboratorioId(),p.data()==null?null:LocalDate.parse(p.data()),
                p.inicio()==null?null:LocalTime.parse(p.inicio()),p.fim()==null?null:LocalTime.parse(p.fim()),
                p.participantes(),p.finalidade());
        var criadas=e.service().reservar(e.usuario(),pedido,p.semanas(),recorrente);
        return new Saida(201,recorrente?criadas.stream().map(ApiDto::reserva).toList():ApiDto.reserva(criadas.get(0)));
    }
    private Saida mudar(Entrada e,Status destino) {
        e.service().mudar(e.usuario(),e.id(),destino);
        return new Saida(204,null);
    }
    private Saida despachar(HttpServletRequest q) throws IOException {
        String caminho=Objects.toString(q.getPathInfo(),"/");
        boolean conhecido=false;
        for(var rota:rotas) {
            var match=rota.caminho().matcher(caminho);
            if(!match.matches()) continue;
            conhecido=true;
            if(rota.metodo().equals(q.getMethod())) return rota.command().executar(new Entrada(q,match));
        }
        throw new Falha(conhecido?405:404,conhecido?"Método não permitido":"Rota não encontrada");
    }
    @Override protected void service(HttpServletRequest q,HttpServletResponse r) throws IOException {
        Saida saida;
        try { saida=despachar(q); }
        catch(Falha e) { saida=new Saida(e.status(),new ApiDto.Erro(e.getMessage())); }
        catch(JsonParseException | IllegalArgumentException | DateTimeParseException e) {
            saida=new Saida(400,new ApiDto.Erro("Dados inválidos"));
        } catch(RuntimeException e) {
            getServletContext().log("Falha na API",e);
            saida=new Saida(500,new ApiDto.Erro("Erro interno"));
        }
        r.setStatus(saida.status());
        if(saida.corpo()!=null) {
            r.setContentType("application/json");
            JSON.toJson(saida.corpo(),r.getWriter());
        }
    }
}
