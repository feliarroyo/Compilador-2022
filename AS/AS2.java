package AS;
import java.io.IOException;

import Componentes.Token;

public class AS2 extends AccionSemantica{ // Inicializar string y agregar char
    /*
    Se inicializa un string, y se le coloca el caracter recibido.
    (Se utiliza también para números, total se pueden convertir luego al tipo de número que sean)
    */

    public Token ejecutar(char c) throws IOException{
        string.delete(0, string.length());
        string.append(c);
        return null;
    }
}