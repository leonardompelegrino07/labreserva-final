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
}
