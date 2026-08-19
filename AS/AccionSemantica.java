package AS;
import java.io.IOException;

import Componentes.Token;

public abstract class AccionSemantica {
    public static StringBuilder string = new StringBuilder();

    public static String getStringBuilder(){
        return string.toString();
    }
    public abstract Token ejecutar (char c) throws IOException;

}