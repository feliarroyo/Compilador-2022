package AS;

import java.io.IOException;
import Componentes.Tablas;
import Componentes.Token;

public class AS10 extends AccionSemantica {
    /*  Si lo que le sigue a un < es un =, se envía el token de "<=". 
        Caso contrario, se envía el token de > solamente. */

    public Token ejecutar(char c) throws IOException{
        if (c == '=')
            return new Token(Tablas.getToken("<="));
        else
            return new Token(Tablas.getToken("<"));
    }
    
}