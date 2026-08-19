package AS;

import Componentes.Token;

public class AS7 extends AccionSemantica{ 
    /* Como ya se leyó todo el comentario, se vacían los contenidos del string builder. */

    public Token ejecutar(char c){
        string.delete(0, string.length());
        return null;
    }
}
