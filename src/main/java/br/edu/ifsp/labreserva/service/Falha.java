package br.edu.ifsp.labreserva.service;

public final class Falha extends RuntimeException {
    private final int status;
    public Falha(int status,String mensagem) { super(mensagem); this.status=status; }
    public int status() { return status; }
}
