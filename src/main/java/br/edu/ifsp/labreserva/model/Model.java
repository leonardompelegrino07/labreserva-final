package br.edu.ifsp.labreserva.model;

import java.time.LocalDate;
import java.time.LocalTime;

public final class Model {
    private Model() {}
    public enum Perfil { ALUNO, PROFESSOR, ADMIN }
    public enum Status { PENDENTE, CONFIRMADA, RECUSADA, CANCELADA }
    public record Usuario(long id, String nome, String email, String senhaHash, Perfil perfil) {}
    public record Sessao(long id, String nome, Perfil perfil) {}
    public record Laboratorio(long id, String codigo, String nome, int capacidade, String recursos, boolean ativo) {}
    public record Pedido(long laboratorioId, LocalDate data, LocalTime inicio, LocalTime fim,
                         int participantes, String finalidade) {}
    public record Reserva(long id, long usuarioId, Pedido pedido, Status status, String grupo) {}
}
