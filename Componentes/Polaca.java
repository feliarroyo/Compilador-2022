package Componentes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Stack;

public class Polaca {
    // Representa la polaca principal
    private static ArrayList<String> polaca = new ArrayList<String>();
    // Utilizado para contener a la polaca actual durante la generacion de codigo intermedio
    private static ArrayList<String> actual = polaca;
    // Contiene las polacas de cada funcion declarada
    private static HashMap<String, ArrayList<String> > polacasFuncion = new HashMap<String, ArrayList<String> >();
    // Variable auxiliar que contiene el nombre de la polaca actual utilizada, o "polacaPrincipal" si se usa esta
    private static String nombreActual = "polacaPrincipal";
    // Contiene las polacas de operaciones diferidas para cada ambito
    private static HashMap<String, ArrayList<String> > polacasDefer = new HashMap<String, ArrayList<String> >();
    // Usado para controlar si estamos actualmente en diferimiento
    private static HashMap<String, Boolean> isDeferred = new HashMap<String, Boolean>();
    
    // Devuelve la cantidad de parametros en una funcion
    public static int parametrosFuncion(String funcion){
        if (!polacasFuncion.containsKey(funcion))
            return -1;
        else
            return (Tablas.getSimbolo(funcion).cantParametros());
    }
    
    // recorre la polacaDefer actual, acomodando las posiciones segun el size de la polaca principal
    private static void acomodarPosiciones(){
        if (polacasDefer.get(nombreActual) == null) // si no hubo diferimiento no recorremos
            return;
        int size = polacasDefer.get(nombreActual).size();
        ArrayList<String> defer = polacasDefer.get(nombreActual);
        for (int i = 0; i < size-1; i++){
            if ((defer.get(i+1).equals("[BI]")) || (defer.get(i+1).equals("[BF]"))){
                Integer oldValue = Integer.parseInt(defer.get(i));
                Integer newValue = oldValue + actual.size();
                defer.set(i,newValue.toString());
            }
        }
    }
    
    // Agrega lo de la polaca de diferimiento al ambito actual
    public static void addDefer(){
        acomodarPosiciones();
        if (polacasDefer.get(nombreActual) != null)
            actual.addAll(polacasDefer.get(nombreActual));
    }
    
    // setea valor de diferimiento para un ambito determinado
    public static void setDefer(boolean isDefer, String ambito){
        String[] ambitos = nombreActual.split("@"); // f1|program|f3|f4
        if (ambitos.length < 2){
            isDeferred.put("polacaPrincipal", isDefer);
            if (!polacasDefer.containsKey("polacaPrincipal"))
                polacasDefer.put("polacaPrincipal", new ArrayList<String>());
        }
        else{
            isDeferred.put(ambito, isDefer);
            if (!polacasDefer.containsKey(ambito))
                polacasDefer.put(ambito, new ArrayList<String>());
        }
    }

    // retorna el valor de diferimiento del ambito actual
    private static boolean isDeferred(){
        return ((isDeferred.get(nombreActual) != null) && isDeferred.get(nombreActual));
    }
    
    // Borra la polaca pasada por parametro
    // se usa exclusivamente para borrar polacas de when que no cumplen la condicion
    public static void deletePolaca(String s){
        polacasFuncion.remove(s);
    }
    
    // Busca las bifurcaciones, para obtener las etiquetas necesarias en el codigo assembler
    public static HashSet<Integer> etiquetasAColocar(ArrayList<String> polaca){
        HashSet<Integer> res = new HashSet<Integer>();
        int pos;
        for (int i = 0; i < polaca.size()-1; i++){
            if ((polaca.get(i+1).equals("[BI]")) || (polaca.get(i+1).equals("[BF]"))){
                pos = Integer.parseInt(polaca.get(i));
                res.add(pos);
            };
        }
        return res;
    }

    // Getters y setters
    // setea como polaca actual a la funcion pasada como parametro
    public static void setFunc(String funcion){
        polacasFuncion.put(funcion, new ArrayList<String>());
        actual = polacasFuncion.get(funcion);
        nombreActual = funcion;
    }
    // recorre el nombre del ambito para setear la polaca anterior al ambito actual
    public static void setAnterior(){               // Ejemplo: nombreActual = f1@program@f3@f4
        String[] ambitos = nombreActual.split("@"); // f1|program|f3|f4
        if (ambitos.length > 2){                    // ultimo al principio, (size > 2)
            String aux ="";                         // llevarse despues de ultimo @, colocar al principio y borrar antes de primer arroba
            ambitos[0] = ambitos[ambitos.length-1]; // f4@program@f3
            for (int i = 0; i < ambitos.length-1; i++){
                aux += ambitos[i] + "@";
            }
            aux = aux.substring(0,aux.length()-1);
            setFunc(aux);
        }
        else
            setMain();
            
    }
    public static String get(int i){
        return actual.get(i);
    }
    public static String set(int index, String s){
        if ((isDeferred.get(nombreActual) != null) && isDeferred.get(nombreActual))
            return polacasDefer.get(nombreActual).set(index,s);
        return actual.set(index, s);
    }
    public static String set(int index, Integer s){
        if ((isDeferred.get(nombreActual) != null) && isDeferred.get(nombreActual))
            return polacasDefer.get(nombreActual).set(index,s.toString());
        return actual.set(index, s.toString());
    }
    public static ArrayList<String> getActual(){
        return actual;
    }
    public static ArrayList<String> getDeferActual(){
        return polacasDefer.get(nombreActual);
    }
    public static void setMain(){
        actual = polaca;
        nombreActual = "polacaPrincipal";
    }
    public static ArrayList<String> getFunc(String name){
        return polacasFuncion.get(name);
    }
    public static HashMap<String, ArrayList<String> > getPolacasFuncion(){
        return polacasFuncion;
    }
    public static String getNombreActual(){
        return nombreActual;
    }

    // devuelve el tamaño de la polaca actualmente utilizada (con o sin diferimiento si corresponde)
    public static Integer getTamActual(){
        if (!isDeferred())
            return getActual().size();
        else
            return getDeferActual().size();
    }

    // adds
    public static boolean add(String s){
        if ((isDeferred.get(nombreActual) != null) && isDeferred.get(nombreActual))
            return polacasDefer.get(nombreActual).add(s);
        else
            return actual.add(s);
    }
    
    // add utilizado para los pop de pilaAsignFor, para reducir el codigo
    public static void addPila(Stack<String> stack){
        for (int i = 0; i < 5; i++){
            if (!stack.isEmpty())
                Polaca.add(stack.pop());
        }   
    }
    
    public static boolean add(Integer s){
        if ((isDeferred.get(nombreActual) != null) && isDeferred.get(nombreActual))
            return polacasDefer.get(nombreActual).add(s.toString());
        else
            return actual.add(s.toString());
    }
    public static boolean add(String s1, String s2){   
        return (add(s1) && add(s2));
    }    
    public static boolean add(Integer s1, String s2){
        return (add(s1) && add(s2));
    }
    public static boolean add(String s1, Integer s2){
        return (add(s1) && add(s2));
    }
    public static boolean add(Integer s1, Integer s2){
        return (add(s1) && add(s2));
    }
}