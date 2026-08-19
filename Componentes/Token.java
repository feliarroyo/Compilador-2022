package Componentes;
public class Token{

    private int numeroToken;
    private String lexema;

    public Token() {
    }

    public Token(int numeroToken){
        this.numeroToken = numeroToken;
        lexema = null;
    }
    
    public Token(int numeroToken, String lexema){
        this.numeroToken = numeroToken;
        this.lexema = lexema;
    }

    public int getNumeroToken() {
        return numeroToken;
    }

    public String getLexema() {
        if (lexema == null)
            return Tablas.getNombre(getNumeroToken());
        return lexema;
    }
}
