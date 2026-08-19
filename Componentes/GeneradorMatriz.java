package Componentes;
import java.io.*;

import AS.*;

public class GeneradorMatriz {
// Clase que genera las matrices de transicion de estados y de acciones semanticas en
// funcion al archivo pasado por parametro y el numero de filas y columnas ingresado

    public Integer[][] getMatriz(String archivo, int filas, int columnas) throws IOException{
        FileReader fr = new FileReader(archivo);
        BufferedReader br = new BufferedReader(fr);
        Integer[][] matriz = new Integer[filas][columnas];
        int cont = 0;
        while (cont < filas){
            String array[] = br.readLine().split("\t");
            for (int i = 0; i < columnas; i++){
                matriz[cont][i] = Integer.valueOf(array[i]);
            }
            cont++;
        }
        br.close();
        return matriz;
    }

    public AccionSemantica[][] getMatrizAS(String archivo, int filas, int columnas) throws IOException{
        AccionSemantica[] arrayAS = new AccionSemantica[] {new AS0(), new AS1(), new AS2(), new AS3(), new AS4(), new AS5(), new AS6(), new AS7(), new AS8(), new AS9(), new AS10()};
        FileReader fr = new FileReader(archivo);
        BufferedReader br = new BufferedReader(fr);
        AccionSemantica[][] matriz = new AccionSemantica[filas][columnas];
        int cont = 0;
        while (cont < filas){
            String array[] = br.readLine().split("\t");
            for (int i = 0; i < columnas; i++){
                if (Integer.valueOf(array[i]) != -1) // tiene AS definida para su casilla
                    matriz[cont][i] = arrayAS[Integer.valueOf(array[i])];
                else
                    matriz[cont][i] = null;
            }
            cont++;
        }
        br.close();
        return matriz;
    }
    
}