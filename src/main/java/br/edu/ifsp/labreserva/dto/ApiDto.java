package br.edu.ifsp.labreserva.dto;

import br.edu.ifsp.labreserva.model.Model.*;

public final class ApiDto {
    private ApiDto() {}
    public record Login(String email,String senha) {}
    public record UsuarioDto(long id,String nome,String perfil) {}
    public record Lab(long id,String codigo,String nome,int capacidade,String recursos,boolean ativo) {}
    public record PedidoDto(long laboratorioId,String data,String inicio,String fim,int participantes,String finalidade,int semanas) {}
    public record ReservaDto(long id,long usuarioId,long laboratorioId,String data,String inicio,String fim,
                             int participantes,String finalidade,String status,String grupoRecorrencia) {}
    public record Faixa(String data,String inicio,String fim) {}
    public record Erro(String erro) {}
    public static Faixa faixa(Reserva r) {
        var p=r.pedido();
        return new Faixa(p.data().toString(),p.inicio().toString(),p.fim().toString());
    }
}
