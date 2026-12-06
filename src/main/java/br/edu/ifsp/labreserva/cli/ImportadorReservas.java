package br.edu.ifsp.labreserva.cli;

import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.sql.DriverManager;
import java.time.*;
import java.util.*;
import br.edu.ifsp.labreserva.model.Model.Pedido;
import br.edu.ifsp.labreserva.service.LabService;

public final class ImportadorReservas {
    private ImportadorReservas() {}

    public static void main(String[] args) throws Exception {
        if(args.length!=2) {
            System.err.println("Uso: ImportadorReservas arquivo.csv email-admin");
            return;
        }
        String senha=System.getenv("LABRESERVA_ADMIN_PASSWORD");
        if(senha==null && System.console()!=null)
            senha=new String(System.console().readPassword("Senha do administrador: "));
        var service=new LabService(()->DriverManager.getConnection(
                System.getenv().getOrDefault("LABRESERVA_DB_URL","jdbc:mysql://localhost:3306/labreserva"),
                System.getenv().getOrDefault("LABRESERVA_DB_USER","labreserva"),
                System.getenv("LABRESERVA_DB_PASSWORD")));
        var admin=service.login(args[1],senha);
        LabService.admin(admin);
        try(var leitor=Files.newBufferedReader(Path.of(args[0]),StandardCharsets.UTF_8)) {
            String cabecalho=leitor.readLine();
            if(cabecalho==null || !cabecalho.replace("\uFEFF","").equals("laboratorioId,data,inicio,fim,participantes,finalidade"))
                throw new IllegalArgumentException("Cabeçalho CSV inválido");
            String linha;
            int numero=1;
            while((linha=leitor.readLine())!=null) {
                numero++;
                try {
                    List<String> campos=separar(linha);
                    if(campos.size()!=6) throw new IllegalArgumentException("Esperados seis campos");
                    var p=new Pedido(Long.parseLong(campos.get(0)),LocalDate.parse(campos.get(1)),
                            LocalTime.parse(campos.get(2)),LocalTime.parse(campos.get(3)),
                            Integer.parseInt(campos.get(4)),campos.get(5));
                    var reserva=service.reservar(admin,p,1,false).get(0);
                    System.out.printf("Linha %d: reserva %d criada%n",numero,reserva.id());
                } catch(RuntimeException e) {
                    System.err.printf("Linha %d: %s%n",numero,e.getMessage());
                }
            }
        }
    }

    private static List<String> separar(String linha) {
        List<String> campos=new ArrayList<>();
        StringBuilder campo=new StringBuilder();
        boolean aspas=false;
        for(int i=0;i<linha.length();i++) {
            char c=linha.charAt(i);
            if(c=='"') {
                if(aspas && i+1<linha.length() && linha.charAt(i+1)=='"') {
                    campo.append('"');
                    i++;
                } else aspas=!aspas;
            } else if(c==',' && !aspas) {
                campos.add(campo.toString().strip());
                campo.setLength(0);
            } else campo.append(c);
        }
        if(aspas) throw new IllegalArgumentException("Aspas sem fechamento");
        campos.add(campo.toString().strip());
        return campos;
    }
}
