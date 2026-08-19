package AS;

import Componentes.Mensajes;
import Componentes.Simbolo;
import Componentes.Tablas;
import Componentes.Token;

public class AS6 extends AccionSemantica{
    /*  Se genera el string con lo ingresado hasta el momento. 
        Se coloca en la tabla de símbolos (de no estar allí)
        */

    public Token ejecutar(char c){
        string.append(c);
        String lexema = getStringBuilder();
        if (!Tablas.tieneSimbolo(lexema))
            Tablas.addSimbolo(new Simbolo(lexema,"cadena","mensaje"));
        if (c == '\n'){
            Mensajes.addError("(WARNING) No se cerro la cadena");
        }
        return new Token(Tablas.getToken("CADENA"),lexema);
    }
}