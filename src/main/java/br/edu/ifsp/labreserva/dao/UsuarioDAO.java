package br.edu.ifsp.labreserva.dao;

import java.sql.*;
import br.edu.ifsp.labreserva.model.Model.*;

public final class UsuarioDAO {
    public Usuario porEmail(Connection c, String email) throws SQLException {
        try (var p = c.prepareStatement("SELECT id,nome,email,senha_hash,perfil FROM usuarios WHERE email=?")) {
            p.setString(1,email);
            try(var r=p.executeQuery()) {
                return r.next() ? new Usuario(r.getLong(1),r.getString(2),r.getString(3),
                        r.getString(4),Perfil.valueOf(r.getString(5))) : null;
            }
        }
    }

    public void bloquear(Connection c, long id) throws SQLException {
        try(var p=c.prepareStatement("SELECT id FROM usuarios WHERE id=? FOR UPDATE")) {
            p.setLong(1,id);
            try(var r=p.executeQuery()) {
                if(!r.next()) throw new SQLException("Usuário da sessão não existe");
            }
        }
    }
}
