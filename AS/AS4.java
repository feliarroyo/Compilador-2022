package AS;
import Componentes.Tablas;
import Componentes.Token;
import Componentes.Mensajes;
import Componentes.Simbolo;

public class AS4 extends AccionSemantica{ // Verificar rango y generar número (Entero largo sin signo)
    /*
    Primero se verifica que caiga dentro del rango. 
    De ser así, se genera el número, convirtiendo el string al tipo deseado.
    Hay que colocarlo en la tabla de símbolos, de no haber sido ingresado previamente."
    */

    long max = 4294967295L; // 2^32 - 1;
    int min = 0;

    public Token ejecutar(char c){
        long number = Long.parseUnsignedLong(getStringBuilder());
        String lexema = getStringBuilder();
        // como manejo de errores, se le da el valor minimo o maximo permitido (en funcion de como se paso)
        if (max < number) {
            Mensajes.addError("(ERROR) El unsigned longint es mayor que 2^32-1");
            lexema = "4294967295";
        }
        if (min > number) {
            Mensajes.addError("(ERROR) El unsigned longint es menor a 0");
            lexema = "0";
        }
        if (!Tablas.tieneSimbolo(lexema))
            Tablas.addSimbolo(new Simbolo(lexema,"ui32","constante"));
        return new Token(Tablas.getToken("CTE_UI32"), lexema);
    }
}