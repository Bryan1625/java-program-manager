package io.github.bryan1625.common.error;

import lombok.Getter;

@Getter
public class NegocioException extends RuntimeException{
    private final int status;
    public NegocioException(int status, String mensaje){
        super(mensaje);
        this.status = status;
    }
    public static NegocioException noEncontrado(String m){ return new NegocioException(404, m);}
    public static NegocioException conflicto(String m){ return new NegocioException(409, m);}
    public static NegocioException prohibido(String m){ return new NegocioException(403, m);}
    public static NegocioException invalido(String m){ return new NegocioException(400, m);}
    public static NegocioException noAutenticado(String m) { return new NegocioException(401, m);}
    public static NegocioException tantasSolicitudes(String m) { return new NegocioException(429, m);}
}
