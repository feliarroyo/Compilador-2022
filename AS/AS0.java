package AS;
import java.util.Arrays;
import java.util.HashSet;
import Componentes.Mensajes;
import Componentes.Token;

public class AS0 extends AccionSemantica{ 
    // devuelve el codigo ASCII del caracter si es valido, lo descarta si no lo es
    private HashSet<Character> caracteres = new HashSet<>(Arrays.asList('<','>','=',',','+','-','(',')','{','}','.',':',';','/','*','\''));

    public boolean verificarCaracter(Character c){
        return ( Character.toString(c).matches("[a-zA-Z0-9]*") || caracteres.contains(c) );
    }

    private boolean debeInformar(char c){
        switch (c){
        case '\t':
        case '\n':
        case '\r':
        case ' ':
            return false;
        default:
            return true;
        }
    }

    public Token ejecutar(char c){
        if (verificarCaracter(c))
            return new Token((int) c);
        else{
            if (debeInformar(c))
                Mensajes.addError("(ERROR) El caracter '" + (char) c + "' no es valido");
            return null;
        }        
    }
}