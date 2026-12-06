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
    public Laboratorio salvar(Connection c,Laboratorio l) throws SQLException {
        String sql=l.id()==0 ? "INSERT INTO laboratorios(codigo,nome,capacidade,recursos,ativo) VALUES(?,?,?,?,?)" :
                "UPDATE laboratorios SET codigo=?,nome=?,capacidade=?,recursos=?,ativo=? WHERE id=?";
        try(var p=c.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)) {
            p.setString(1,l.codigo());
            p.setString(2,l.nome());
            p.setInt(3,l.capacidade());
            p.setString(4,l.recursos());
            p.setBoolean(5,l.ativo());
            if(l.id()!=0) p.setLong(6,l.id());
            p.executeUpdate();
            if(l.id()!=0) return l;
            try(var r=p.getGeneratedKeys()) {
                if(!r.next()) throw new SQLException("ID de laboratório ausente");
                return new Laboratorio(r.getLong(1),l.codigo(),l.nome(),l.capacidade(),l.recursos(),l.ativo());
            }
        }
    }
}
