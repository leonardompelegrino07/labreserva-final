package br.edu.ifsp.labreserva.service;

import java.security.*;
import java.util.HexFormat;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class Senhas {
    private Senhas() {}

    public static boolean conferir(String senha,String hash) {
        if(senha==null || senha.length()>512) return false;
        try {
            var partes=hash.split(":");
            var hex=HexFormat.of();
            var spec=new PBEKeySpec(senha.toCharArray(),hex.parseHex(partes[0]),210000,256);
            try {
                byte[] derivado=SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
                return MessageDigest.isEqual(derivado,hex.parseHex(partes[1]));
            } finally {
                spec.clearPassword();
            }
        } catch(GeneralSecurityException e) {
            throw new IllegalStateException("Erro ao verificar a senha",e);
        }
    }
}
