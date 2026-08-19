package Componentes;

import java.util.ArrayList;

public class Mensajes {
// Esta clase cuenta las lineas y se utiliza para enviar mensajes por pantalla
// respecto a tokens, warnings, errores y estructuras semanticas encontradas

    private static int nroLinea = 1;
    private static ArrayList<String> errores = new ArrayList<String>();

    public static void sumaLinea(){
        nroLinea++;
    }

    public static int getLinea(){
        return nroLinea;
    }

    public static String getMensaje(String msje){
        return "Línea " + nroLinea + ": " + msje;
    }

    public static String getMensaje(String msje, int tabs){
        String res = "";
        for (int i = 0; i < tabs; i++){
            res += "\t";
        }
        return res + "Línea " + nroLinea + ": " + msje;
    }

    public static String getErrores(){
        String res = "";
        for (String error : errores){
            res += error + "\n";
        }
        return res;
    }
    
    public static void addError(String error){
        errores.add(getMensaje(error));
    }
    
}
