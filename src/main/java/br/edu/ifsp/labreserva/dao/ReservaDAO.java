package br.edu.ifsp.labreserva.dao;

import java.sql.*;
import java.time.*;
import java.util.*;
import br.edu.ifsp.labreserva.model.Model.*;

public final class ReservaDAO {
    private static Reserva ler(ResultSet r) throws SQLException {
        var pedido = new Pedido(r.getLong("laboratorio_id"),r.getObject("data",LocalDate.class),
                r.getObject("hora_inicio",LocalTime.class),r.getObject("hora_fim",LocalTime.class),
                r.getInt("participantes"),r.getString("finalidade"));
        return new Reserva(r.getLong("id"),r.getLong("usuario_id"),pedido,
                Status.valueOf(r.getString("status")),r.getString("grupo_recorrencia"));
    }

    private List<Reserva> buscar(Connection c,String sql,Object... valores) throws SQLException {
        try(var p=c.prepareStatement(sql)) {
            for(int i=0;i<valores.length;i++) p.setObject(i+1,valores[i]);
            try(var r=p.executeQuery()) {
                List<Reserva> lista=new ArrayList<>();
                while(r.next()) lista.add(ler(r));
                return lista;
            }
        }
    }

    public Reserva porId(Connection c,long id,boolean bloquear) throws SQLException {
        var lista=buscar(c,bloquear?"SELECT * FROM reservas WHERE id=? FOR UPDATE":
                "SELECT * FROM reservas WHERE id=?",id);
        return lista.isEmpty()?null:lista.get(0);
    }

    public List<Reserva> agenda(Connection c,long lab,LocalDate de,LocalDate ate) throws SQLException {
        return buscar(c,"SELECT * FROM reservas WHERE laboratorio_id=? AND data BETWEEN ? AND ? AND status IN ('PENDENTE','CONFIRMADA') ORDER BY data,hora_inicio",lab,de,ate);
    }

    public List<Reserva> listar(Connection c,Long usuario,String status,Long lab) throws SQLException {
        return buscar(c,"SELECT * FROM reservas WHERE (? IS NULL OR usuario_id=?) AND (? IS NULL OR status=?) AND (? IS NULL OR laboratorio_id=?) ORDER BY data,hora_inicio",
                usuario,usuario,status,status,lab,lab);
    }

    public boolean conflito(Connection c,Pedido p,long ignorar,boolean apenasConfirmadas) throws SQLException {
        return !buscar(c,"SELECT * FROM reservas WHERE laboratorio_id=? AND data=? AND hora_inicio<? AND hora_fim>? AND id<>? AND (status='CONFIRMADA' OR (?=FALSE AND status='PENDENTE')) FOR UPDATE",
                p.laboratorioId(),p.data(),p.fim(),p.inicio(),ignorar,apenasConfirmadas).isEmpty();
    }

    public int futuras(Connection c,long usuario,LocalDateTime agora) throws SQLException {
        try(var p=c.prepareStatement("SELECT COUNT(*) FROM reservas WHERE usuario_id=? AND TIMESTAMP(data,hora_inicio)>? AND status IN ('PENDENTE','CONFIRMADA')")) {
            p.setLong(1,usuario);
            p.setObject(2,agora);
            try(var r=p.executeQuery()) { r.next(); return r.getInt(1); }
        }
    }

    public Reserva inserir(Connection c,Reserva r) throws SQLException {
        var pedido=r.pedido();
        try(var p=c.prepareStatement("INSERT INTO reservas(laboratorio_id,usuario_id,data,hora_inicio,hora_fim,participantes,finalidade,status,grupo_recorrencia) VALUES(?,?,?,?,?,?,?,?,?)",Statement.RETURN_GENERATED_KEYS)) {
            Object[] valores={pedido.laboratorioId(),r.usuarioId(),pedido.data(),pedido.inicio(),pedido.fim(),
                    pedido.participantes(),pedido.finalidade(),r.status().name(),r.grupo()};
            for(int i=0;i<valores.length;i++) p.setObject(i+1,valores[i]);
            p.executeUpdate();
            try(var ids=p.getGeneratedKeys()) {
                if(!ids.next()) throw new SQLException("ID de reserva ausente");
                return new Reserva(ids.getLong(1),r.usuarioId(),pedido,r.status(),r.grupo());
            }
        }
    }

    public void mudarStatus(Connection c,long id,Status status) throws SQLException {
        try(var p=c.prepareStatement("UPDATE reservas SET status=? WHERE id=?")) {
            p.setString(1,status.name());
            p.setLong(2,id);
            p.executeUpdate();
        }
    }
}
