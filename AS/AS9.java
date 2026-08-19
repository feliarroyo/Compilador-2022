package AS;

import java.io.IOException;
import Componentes.Tablas;
import Componentes.Token;

public class AS9 extends AccionSemantica {

    /*  Si lo que le sigue a un = es un : o un !, se envía el respectivo token a dicha operación.
        Caso contrario, se envía el token de = solamente. */

    public Token ejecutar(char c)throws IOException{
        switch (c){
            case ':':
                return new Token (Tablas.getToken("=:"));
            case '!':
                return new Token (Tablas.getToken("=!"));
            default:
                return new Token(Tablas.getToken("="));
        }
    }
}
