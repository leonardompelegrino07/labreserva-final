package br.edu.ifsp.labreserva.service;

import java.sql.*;
import java.time.*;
import java.util.*;
import javax.sql.DataSource;
import br.edu.ifsp.labreserva.dao.*;
import br.edu.ifsp.labreserva.model.Model.*;
import br.edu.ifsp.labreserva.validator.*;

public final class LabService {
    @FunctionalInterface public interface Conexao { Connection abrir() throws SQLException; }
    @FunctionalInterface private interface Trabalho<T> { T executar(Connection c) throws SQLException; }

    private final Conexao fonte;
    private final UsuarioDAO usuarios=new UsuarioDAO();
    private final LaboratorioDAO labs=new LaboratorioDAO();
    private final ReservaDAO reservas=new ReservaDAO();
    private final Clock relogio=Clock.system(ZoneId.of("America/Sao_Paulo"));

    public LabService(DataSource fonte) { this(fonte::getConnection); }
    public LabService(Conexao fonte) { this.fonte=fonte; }

    private <T> T executar(boolean transacao, Trabalho<T> operacao) {
        Connection c=null;
        try {
            c=fonte.abrir();
            if(!transacao) return operacao.executar(c);
            c.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            c.setAutoCommit(false);
            try {
                T resultado=operacao.executar(c);
                c.commit();
                return resultado;
            } catch(SQLException | RuntimeException e) {
                try { c.rollback(); } catch(SQLException erro) { e.addSuppressed(erro); }
                throw e;
            }
        } catch(SQLIntegrityConstraintViolationException e) {
            throw new Falha(400,"Os dados violam uma restrição do cadastro");
        } catch(SQLException e) {
            throw new IllegalStateException("Falha de persistência",e);
        } finally {
            if(c!=null) try { c.close(); } catch(SQLException ignorada) {}
        }
    }

    public List<Reserva> reservar(Sessao autor,Pedido pedido,int semanas,boolean recorrente) {
        validar(new ReservaValidator().validar(pedido));
        return executar(true,c->{
            var lab=labs.porId(c,pedido.laboratorioId(),true);
            if(lab==null) throw new Falha(404,"Laboratório não encontrado");
            if(reservas.conflito(c,pedido,0,false)) throw new Falha(409,"conflito de horário");
            var status=autor.perfil()==Perfil.ALUNO?Status.PENDENTE:Status.CONFIRMADA;
            return List.of(reservas.inserir(c,new Reserva(0,autor.id(),pedido,status,null)));
        });
    }

    private static void validar(List<String> erros) {
        if(!erros.isEmpty()) throw new Falha(400,String.join(" | ",erros));
    }
}
