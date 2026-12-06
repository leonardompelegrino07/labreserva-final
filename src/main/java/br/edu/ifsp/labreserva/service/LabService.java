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

    public Sessao login(String email,String senha) {
        var usuario=executar(false,c->usuarios.porEmail(c,email==null?"":email.strip()));
        if(usuario==null || !Senhas.conferir(senha,usuario.senhaHash()))
            throw new Falha(401,"E-mail ou senha inválidos");
        return new Sessao(usuario.id(),usuario.nome(),usuario.perfil());
    }

    public static void admin(Sessao autor) {
        if(autor==null || autor.perfil()!=Perfil.ADMIN) throw new Falha(403,"Acesso restrito ao administrador");
    }

    public List<Laboratorio> laboratorios() { return executar(false,labs::todos); }

    public Laboratorio salvar(Sessao autor,Laboratorio lab) {
        admin(autor);
        validar(new LaboratorioValidator().validar(lab));
        return executar(true,c->{
            if(lab.id()!=0 && labs.porId(c,lab.id(),true)==null) throw new Falha(404,"Laboratório não encontrado");
            return labs.salvar(c,lab);
        });
    }

    public List<Reserva> agenda(long lab,LocalDate inicio) {
        return executar(false,c->{
            if(labs.porId(c,lab,false)==null) throw new Falha(404,"Laboratório não encontrado");
            return reservas.agenda(c,lab,inicio,inicio.plusDays(6));
        });
    }

    public List<Reserva> listar(Sessao autor,boolean minhas,String status,Long lab) {
        return executar(false,c->reservas.listar(c,minhas || autor.perfil()!=Perfil.ADMIN?autor.id():null,status,lab));
    }

    public List<Reserva> reservar(Sessao autor,Pedido pedido,int semanas,boolean recorrente) {
        if(recorrente && autor.perfil()==Perfil.ALUNO) throw new Falha(403,"Recorrência restrita a professor e administrador");
        if(recorrente && (semanas<2 || semanas>8)) throw new Falha(422,"Use de 2 a 8 semanas");
        validar(new ReservaValidator().validar(pedido));
        return executar(true,c->{
            var lab=labs.porId(c,pedido.laboratorioId(),true);
            if(lab==null) throw new Falha(404,"Laboratório não encontrado");
            var agora=LocalDateTime.now(relogio);
            boolean aluno=autor.perfil()==Perfil.ALUNO;
            if(aluno) {
                usuarios.bloquear(c,autor.id());
                if(reservas.futuras(c,autor.id(),agora)>=2) throw new Falha(422,"Limite de duas reservas futuras ativas");
            }
            List<String> erros=new ArrayList<>();
            List<Pedido> ocorrencias=new ArrayList<>();
            boolean conflito=false;
            boolean regra=false;
            for(int i=0;i<(recorrente?semanas:1);i++) {
                var data=pedido.data().plusWeeks(i);
                var p=new Pedido(lab.id(),data,pedido.inicio(),pedido.fim(),pedido.participantes(),pedido.finalidade().strip());
                List<String> motivos=new ArrayList<>();
                if(data.getDayOfWeek().getValue()>5) motivos.add("dia fora do funcionamento");
                if(!LocalDateTime.of(data,p.inicio()).isAfter(agora) || data.isAfter(agora.toLocalDate().plusDays(30)))
                    motivos.add("data fora da antecedência permitida");
                if(!lab.ativo() || p.participantes()>lab.capacidade()) motivos.add("laboratório inativo ou capacidade excedida");
                if(Duration.between(p.inicio(),p.fim()).toHours()>(aluno?2:4)) motivos.add("duração excedida");
                regra|=!motivos.isEmpty();
                if(reservas.conflito(c,p,0,false)) {
                    conflito=true;
                    motivos.add("conflito de horário");
                }
                if(!motivos.isEmpty()) erros.add(data+": "+String.join(", ",motivos));
                ocorrencias.add(p);
            }
            if(regra || conflito) throw new Falha(regra?422:409,String.join(" | ",erros));
            var grupo=recorrente?UUID.randomUUID().toString():null;
            var status=aluno?Status.PENDENTE:Status.CONFIRMADA;
            List<Reserva> criadas=new ArrayList<>();
            for(var p:ocorrencias) criadas.add(reservas.inserir(c,new Reserva(0,autor.id(),p,status,grupo)));
            return criadas;
        });
    }

    public boolean podeCancelar(Sessao autor,Reserva r) {
        if(r.status()!=Status.PENDENTE && r.status()!=Status.CONFIRMADA) return false;
        return autor.perfil()==Perfil.ADMIN || (autor.id()==r.usuarioId() &&
                !LocalDateTime.now(relogio).isAfter(LocalDateTime.of(r.pedido().data(),r.pedido().inicio()).minusHours(1)));
    }

    public void mudar(Sessao autor,long id,Status destino) {
        if(destino!=Status.CANCELADA) admin(autor);
        executar(true,c->{
            var original=reservas.porId(c,id,false);
            if(original==null) throw new Falha(404,"Reserva não encontrada");
            labs.porId(c,original.pedido().laboratorioId(),true);
            var r=reservas.porId(c,id,true);
            if(destino==Status.CANCELADA) {
                if(autor.perfil()!=Perfil.ADMIN && r.usuarioId()!=autor.id()) throw new Falha(403,"Reserva de outro usuário");
                if(!podeCancelar(autor,r)) throw new Falha(422,"Cancelamento indisponível");
            } else {
                if(r.status()!=Status.PENDENTE) throw new Falha(404,"Reserva pendente não encontrada");
                if(destino==Status.CONFIRMADA && reservas.conflito(c,r.pedido(),id,true))
                    throw new Falha(409,"Conflito com reserva confirmada");
            }
            reservas.mudarStatus(c,id,destino);
            return null;
        });
    }

    private static void validar(List<String> erros) {
        if(!erros.isEmpty()) throw new Falha(400,String.join(" | ",erros));
    }
}
