package AS;

import Componentes.Tablas;
import Componentes.Token;
import Componentes.Mensajes;
import Componentes.Simbolo;

public class AS5 extends AccionSemantica{ // Verificar rango y generar número (Doble)
    /*
    Primero se verifica que caiga dentro del rango. 
    De ser así, se genera el número, convirtiendo el string al tipo deseado.
    Hay que colocarlo en la tabla de símbolos, de no haber sido ingresado previamente."
    */
    double max = 1.7976931348623157E+308;
    double min = 2.2250738585072014E-308;
    
    public Token ejecutar(char c){
        if ((string.charAt(string.length()-1)=='+') || (string.charAt(string.length()-1)=='-'))
            string.deleteCharAt(string.length()-1);
        if (string.charAt(string.length()-1)=='D')
            string.deleteCharAt(string.length()-1);
        
        String lexema = getStringBuilder();
        
        if (lexema.equals(".")){
            Mensajes.addError("(WARNING) No hay parte entera ni decimal, se tomara 0 como parte entera");
            lexema = "0.";
        }
        if (lexema.length() > 2){
            String aux = lexema.substring(0,3);
            if ((aux.equals(".D+")) || (aux.equals(".D-"))){ // equals .D+ o .D- -> meterle 0 al principio
                Mensajes.addError("(WARNING) No hay parte entera ni decimal, se tomara 0 como parte entera");
                lexema = "0" + lexema;
            }
        }
        // buscar el primer y segundo caracter de string builder y preguntar si son .D
        // si es .D -> 0.D ...

        double number = Double.parseDouble(lexema.replace('D', 'E'));
        
        // como manejo de errores, se le da el valor minimo o maximo permitido (en funcion de como se paso)
        if ( (max < number) && (number != 0.0) ){
            lexema = "1.7976931348623157D+308";
            Mensajes.addError("(ERROR) El double es mayor que el maximo designado");
        }

        if ( (min > number) && (number != 0.0) ){
            lexema = "2.2250738585072014D-308";
            Mensajes.addError("(ERROR) El double es menor que el minimo designado");
        }
        if (!Tablas.tieneSimbolo(lexema))
            Tablas.addSimbolo(new Simbolo(lexema,"f64","constante"));
        return new Token(Tablas.getToken("CTE_F64"), lexema);
    }
}