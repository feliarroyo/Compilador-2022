package AS;

import Componentes.Token;

public class AS3 extends AccionSemantica{ 
    // En esta accion semantica se agrega un caracter al string que se ha inicializado previamente
    
    public Token ejecutar(char c){
        string.append(c);
        return null;
    }
}