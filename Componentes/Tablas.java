package Componentes;
import java.util.ArrayList;
import java.util.HashMap;

public class Tablas {
    private static HashMap<String, Integer> tablaTokens = new HashMap<String, Integer>();
    private static HashMap<String,Integer> palabrasReservadas = new HashMap<String, Integer>();
    private static HashMap<String, Simbolo> tablaSimbolos = new HashMap<String, Simbolo>();
    
    // Constructor (inicializa los valores de las tablas)
    public Tablas(){
        tablaTokens.put("(",40);tablaTokens.put(")",41);tablaTokens.put(":",58);
        tablaTokens.put("<",60);tablaTokens.put("=",61);tablaTokens.put(">",62);
        int i = 257;
        String[] tokens = {"ID","CTE_UI32","CTE_F64","CADENA",">=","<=","=:","=!"};
        String[] pr = { "if", "then", "else", "end_if", "out", "fun", "return",
                        "break","when", "for", "ui32", "f64", "const", "defer"};
        for (String s : tokens){
            tablaTokens.put(s,i);
            i++;
        }
        for (String s : pr){
            palabrasReservadas.put(s,i);
            i++;
        }
    }

    // devuelve el token de una palabra reservada dada, o -1 si no es PR
    public static int tokenPR(String palabra){
        if (palabrasReservadas.containsKey(palabra)) 
            return palabrasReservadas.get(palabra);
        else return -1;
    }

// Tabla de simbolos
    public static boolean tieneSimbolo(String palabra){
        return tablaSimbolos.containsKey(palabra);
    }
    public static void addSimbolo(Simbolo s){ // agrega al simbolo a la tabla de simbolos
        tablaSimbolos.put(s.getNombre(),s);
    }

    public static void renameSimbolo(Simbolo s, String nuevoNombre){ // agrega al simbolo a la tabla de simbolos
        tablaSimbolos.remove(s.getNombre());
        s.setNombre(nuevoNombre);
        tablaSimbolos.put(s.getNombre(),s);
    }
    
    // Se utiliza para verificar si una palabra puede usarse dentro de un conjunto de ambitos determinado
    public static String estaDeclarada(String nombre, ArrayList<String> ambitos){ // si es valido su uso (ej. si esta declarada en otro ambito mayor debe devolver true)
        if (ambitos.isEmpty())
            return null; // no esta declarada en el ambito
        String nombreConcat = nombre + ambitosConcatenados(ambitos);
        if (tieneSimbolo(nombreConcat))
            return nombreConcat;
        else{
            ArrayList<String> ambitos2 = new ArrayList<String>(ambitos);
            ambitos2.remove(ambitos2.size()-1);
            return (estaDeclarada(nombre,ambitos2));
        }
    }
    
    public static String imprimirTS(){
        Simbolo s;
        String log = "---TABLA DE SIMBOLOS---\nLEXEMA - TIPO - USO (- VALOR, si es tipo CONST)\n";
        for (String name : tablaSimbolos.keySet()){
            s = tablaSimbolos.get(name);
            log += s.log();
            if (s.cantParametros() > 0){
                log += "\n\tParametro 1: " + s.getParametro(0).log();
                if (s.cantParametros() > 1)
                    log += "\n\tParametro 2: " + s.getParametro(1).log();
            }
            if(s.getValor() != null)
                log+= " - (VALOR: " + s.getValor() + ")";
            log += "\n"; //hacer tostring
        }
        return log;
    }

    public static String ambitosConcatenados(ArrayList<String> ambitos){
        String amb = "";
        for (String s : ambitos){
            amb += "@" + s;
        }
        return amb;
    }


// Tabla de tokens
    public static int getToken(String palabra){
        return tablaTokens.get(palabra);
    }

// Utilidad
    public static String getNombre(int token){
        if (token <= 256)
            return Character.toString((char) token);
        else if (token < 265){
            for (String s : tablaTokens.keySet()){ 
                if (tablaTokens.get(s)==token)
                    return s;
            }
        }
        else {
            for (String s : palabrasReservadas.keySet()){
                if (palabrasReservadas.get(s)==token)
                    return s;
            }
        }
        return null;
    }

    // Getters y setters
    public static HashMap<String, Simbolo> getTablaSimbolos(){
        return tablaSimbolos;
    }
    
    public static Simbolo getSimbolo(String s){
        return tablaSimbolos.get(s);
    }
}