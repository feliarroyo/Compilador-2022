package AS;
import Componentes.Tablas;
import Componentes.Token;
import Componentes.Mensajes;

//NOTA: hay que definir los "ID", es la key de la tabla de tokens

public class AS1 extends AccionSemantica{ 
    // En esta accion semantica se verifican las palabras reservadas y truncan identificadores

    @Override
    public Token ejecutar(char c) {
        String palabra = getStringBuilder();
        int esPR = Tablas.tokenPR(palabra);
        if (esPR != -1)           //si es palabra reservada retorno el token
            return new Token(Tablas.tokenPR(palabra));
        else {
            if (palabra.length() > 25){
                Mensajes.addError("(WARNING) El identificador tiene " + palabra.length() + " caracteres cuando el máximo son 25, se truncara su nombre");
                palabra = palabra.substring(0,25);
            }
            return new Token(Tablas.getToken("ID"), palabra);
        }
    }
}

