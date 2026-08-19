import AS.AccionSemantica;
import Componentes.GeneradorMatriz;
import Componentes.Lexico;
//import Componentes.Tablas;
//import Componentes.Token;

import java.util.Scanner;

public class App {
    public static void main(String[] args) throws Exception {
        // Carga de las matrices de transicion de estados y AS
        GeneradorMatriz gm = new GeneradorMatriz();
        Integer[][] matriz = gm.getMatriz("Componentes\\matriz.txt",15,13);
        AccionSemantica[][] matrizAS = gm.getMatrizAS("Componentes\\matrizAS.txt",15,13);
        
        // Carga de archivo
        Scanner entrada = new Scanner(System.in);  // Creamos un scanner
        System.out.println("Ingrese el nombre del archivo de código fuente a leer (previamente colocado en la carpeta CodigosPrueba)");
        String archivo = "CodigosPrueba\\" + entrada.nextLine();  // Read user input
        
        
        Lexico lexico = new Lexico(matriz, matrizAS, archivo);

        // TP2 en adelante - Utilizando Parser generado mediante YACC
        Parser p = new Parser(lexico);
        p.yyparse();
        
        // TP1 - Lectura de tokens generados por el Lexico
        
        /* 
        Token token = new Token(0); // se inicializa así para entrar en primer loop
        while (token != null){
            token = lexico.generarToken();
            if (token != null){
                if (token.getLexema() != null)
                    System.out.println("LEXEMA: "+ token.getLexema()+"\t TOKEN: "+token.getNumeroToken());
                else
                    System.out.println("LEXEMA: '"+ (char) token.getNumeroToken()+"'\t TOKEN: "+token.getNumeroToken());
            }                
        }
        //*/

        Scanner out = new Scanner(System.in); 
        out.close();
        entrada.close();
    }
}