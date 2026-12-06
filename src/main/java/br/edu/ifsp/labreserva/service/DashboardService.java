package br.edu.ifsp.labreserva.service;

import java.sql.*;
import java.time.LocalDate;
import java.util.*;
import javax.sql.DataSource;
import br.edu.ifsp.labreserva.model.Model.Sessao;

public record DashboardService(DataSource fonte) {
    public record Medida(String nome,double valor) {}
    public record DashboardDto(List<Medida> ocupacao,List<Medida> status,List<Medida> maisUsados,
                               String horarioPico,int online) {}

    public DashboardDto consultar(Sessao autor,LocalDate inicio,int online) {
        LabService.admin(autor);
        var fim=inicio.plusDays(4);
        try(var c=fonte.getConnection()) {
            var ocupacao=consultar(c,"""
                SELECT l.codigo, ROUND(COALESCE(SUM(TIMESTAMPDIFF(MINUTE,r.hora_inicio,r.hora_fim)),0)*100/4800,2)
                FROM laboratorios l LEFT JOIN reservas r ON r.laboratorio_id=l.id AND r.data BETWEEN ? AND ?
                AND r.status IN ('PENDENTE','CONFIRMADA') GROUP BY l.id,l.codigo ORDER BY l.codigo
                """,inicio,fim);
            var status=consultar(c,"SELECT status, COUNT(*) FROM reservas GROUP BY status");
            var maisUsados=consultar(c,"""
                SELECT l.codigo, COUNT(*) AS total FROM reservas r JOIN laboratorios l ON l.id=r.laboratorio_id
                WHERE r.status='CONFIRMADA' GROUP BY l.id,l.codigo ORDER BY total DESC,l.codigo LIMIT 3
                """);
            var pico=consultar(c,"""
                WITH RECURSIVE horas(h) AS (SELECT 7 UNION ALL SELECT h+1 FROM horas WHERE h<22)
                SELECT CONCAT(LPAD(h,2,'0'),':00'), COUNT(*) AS total FROM horas
                JOIN reservas ON HOUR(hora_inicio)<=h AND HOUR(hora_fim)>h
                WHERE status IN ('PENDENTE','CONFIRMADA') GROUP BY h ORDER BY total DESC,h LIMIT 1
                """);
            return new DashboardDto(ocupacao,status,maisUsados,pico.isEmpty()?"Sem reservas":pico.get(0).nome(),online);
        } catch(SQLException e) { throw new IllegalStateException("Falha ao consultar dashboard",e); }
    }

    private List<Medida> consultar(Connection c,String sql,Object... args) throws SQLException {
        try(var p=c.prepareStatement(sql)) {
            for(int i=0;i<args.length;i++) p.setObject(i+1,args[i]);
            try(var r=p.executeQuery()) {
                List<Medida> linhas=new ArrayList<>();
                while(r.next()) linhas.add(new Medida(r.getString(1),r.getDouble(2)));
                return linhas;
            }
        }
    }
}
