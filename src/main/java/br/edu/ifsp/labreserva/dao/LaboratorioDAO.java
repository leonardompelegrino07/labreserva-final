package br.edu.ifsp.labreserva.dao;

import java.sql.*;
import java.util.*;
import br.edu.ifsp.labreserva.model.Model.Laboratorio;

public final class LaboratorioDAO {
    private static Laboratorio ler(ResultSet r) throws SQLException {
        return new Laboratorio(r.getLong("id"),r.getString("codigo"),r.getString("nome"),
                r.getInt("capacidade"),r.getString("recursos"),r.getBoolean("ativo"));
    }
    public Laboratorio porId(Connection c,long id,boolean bloquear) throws SQLException {
        String sql = bloquear ? "SELECT * FROM laboratorios WHERE id=? FOR UPDATE" :
                "SELECT * FROM laboratorios WHERE id=?";
        try(var p=c.prepareStatement(sql)) {
            p.setLong(1,id);
            try(var r=p.executeQuery()) { return r.next()?ler(r):null; }
        }
    }
    public List<Laboratorio> todos(Connection c) throws SQLException {
        try(var p=c.prepareStatement("SELECT * FROM laboratorios ORDER BY codigo");var r=p.executeQuery()) {
            List<Laboratorio> lista=new ArrayList<>();
            while(r.next()) lista.add(ler(r));
            return lista;
        }
    }
}
