package Componentes;
import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;

import AS.AccionSemantica;

public class Lexico {
    // Atributos para manejo de archivos
    String archivo;
    FileReader archivoReader;
    BufferedReader reader;

    private Integer[][] matrizTransicion;
    private AccionSemantica[][] matrizAS;
    private int estadoFinal = 15;

    public Lexico(Integer[][] matriz, AccionSemantica[][] matrizAS, String archivo) throws FileNotFoundException{
        matrizTransicion = matriz;
        this.matrizAS = matrizAS;
        this.archivo = archivo;
        new Tablas();
        archivoReader = new FileReader(archivo);
        reader = new BufferedReader(archivoReader);
    }

    public int nuevoCodigo(char entrada, int estado){
        int codigo = 0;
        if ((entrada != 'D') && (Character.isLetter(entrada))) {
            codigo = 0;
        }
        else if (Character.isDigit(entrada)) {
            codigo = 2;
        }
        else switch (entrada){
            case 'D':
                codigo = 1;
                break;
            case '<':
                codigo = 3;
                break;
            case '>':
                codigo = 4;
                break;
            case '=':
                codigo = 5;
                break;
            case '\'':
                codigo = 6;
                break;
            case '.':
                codigo = 7;
                break;
            case '+':
                codigo = 8;
                break;
            case '-':
                codigo = 8;
                break;
            case '(':
                codigo = 9;
                break;
            case ')':
                codigo = 9;
                break;
            case '{':
                codigo = 9;
                break;
            case '}':
                codigo = 9;
                break;
            case ',':
                codigo = 9;
                break;
            case ';':
                codigo = 9;
                break;
            case '/':
                codigo = 9;
                break;
            case '*':
                codigo = 9;
                break;
            case ':':
                codigo = 9;
                break;
            case '_':
                codigo = 10;
                break;
            case '\n':
                codigo = 11;
                break;
            default:
                codigo = 12;
                break;
            }
        return codigo;
    }

    public int nuevoEstado(int caracter, int estadoAnterior){
        int nuevo = matrizTransicion[estadoAnterior][nuevoCodigo((char) caracter, estadoAnterior)];
        if (nuevo != -1)
            return nuevo;
        else
            return matrizTransicion[estadoAnterior][12];
    }

    public Token ejecutarAS(int caracter, int estadoAnterior) throws IOException{   
        int nuevo = nuevoCodigo((char) caracter, estadoAnterior);
        AccionSemantica AS = matrizAS[estadoAnterior][nuevo];
        if (AS != null)
            return matrizAS[estadoAnterior][nuevo].ejecutar((char) caracter);
        else
            return matrizAS[estadoAnterior][12].ejecutar((char) caracter);
    }

    boolean volverUnoAtras(int estado, char c){
        List<Character> volverMenosEnInicio = new ArrayList<Character>() {{ add('+'); add('-'); add('('); add(')'); add('{'); add('}'); add(','); add(';'); add('/'); add('*'); add(':');}};
        // No se resetea el stream si:
        // - Entra algunos de los caracteres volverMenosEnInicio en el inicio
        //          (ya que estos se reconocen por si solo como token, no es necesario releer)
        // - Si estoy cerrando una cadena con ' o un comentario con >
        //          (ya se reconocio la cadena/comentario)
        // - Si viene un : luego de un =
        //          (ya que ya se leyo el token '=:')
             
        if (( volverMenosEnInicio.contains(c) && (estado == 0))
            || ((c == '=') && (estado == 4))
            || ((c == '=') && (estado == 3))
            || ((c == '!') && (estado == 5))
            || ((c == '>') && (estado == 13))
            || ((c == '\'') && (estado == 6))
            || ((c == '"') && (estado == 6))
            || ((c == '\n') && (estado == 6))
            || ((c == ':') && (estado == 5)) )
                return false;
        return true;
    }
    
    public int leerCaracter(Reader reader) throws IOException{ 
        int s = reader.read(); // leo un caracter
        if (s > 127) {
            s = reader.read();
            s = (int) '_';
            Mensajes.addError("(WARNING) El caracter no es aceptado, fue reemplazado por '_'");
        }
        if ((char) s == '\n')
            Mensajes.sumaLinea();
        return s;
    }

    public void borrarStringBuilder(){
        AccionSemantica.string.delete(0, AccionSemantica.string.length());
    }

    public Token generarToken() throws IOException{
        int estado = 0, nuevoEstado;
        int c = leerCaracter(reader);
        Token token = new Token();
        while (c != -1) {
            token = ejecutarAS(c, estado); // generar una accion semantica dado ese caracter y ese estado;
            nuevoEstado = nuevoEstado(c, estado); // defino el estado al que me lleva ese caracter
            if (nuevoEstado == estadoFinal){
                if (volverUnoAtras(estado,(char) c))
                    reader.reset(); //RESET
                borrarStringBuilder();
                return token;
            }
            reader.mark(1); // se marca por si hay que resetear el stream dadas ciertas condiciones, asi podemos volver uno atras de ser necesario
            estado = nuevoEstado;
            c = leerCaracter(reader);
        }
        token = ejecutarAS(' ', estado) ; // generar una accion semantica dado ese caracter y ese estado;
        borrarStringBuilder();
        return token;
    }
  
    public ArrayList<Token> generarTodosLosTokens() throws IOException{ // funcion que genera tira de tokens de un archivo
        ArrayList<Token> array = new ArrayList<Token>();
        Token token = new Token(0);
        while (token != null){
            token = generarToken();
            if (token != null)
                array.add(token);
        }
        return array;
    }
} 
