package Componentes;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Stack;

public class GeneradorCodigo {
    public String pathArchivo;
    public FileWriter fw;
    public BufferedWriter bw;
    public StringBuilder sb, sbAux;
    public Stack<String> pilaOperandos = new Stack<String>();
    
    public ArrayList<String> funcionesRecursion = new ArrayList<String>();
    public boolean cortarGeneracion = false;
    
    // Atributos auxiliares
    public static int nroAuxiliar = 1;      
    public static int nroPolaca = 0;
    public static String funcionActual = "No hay funcion";
    ArrayList<String> operadores = new ArrayList<String>(){{add("+"); add("-"); add("*");add("/");add("OUT");add("RETURN");add("break");add("=:");add("<");add(">");add(">=");add("<=");add("=");add("=!");add("[BF]");add("[BI]");add("[CALL]");}};
    
    

    private String generarNombreSimbolo(Simbolo s){
        switch (s.getUso()){
            case "constante":
            case "mensaje":
                switch (s.getTipo()){
                    case "cadena":
                    case "f64":
                        return s.getNombre().replace(' ', '_').replace('\'', '_').replace('.', '_').replace(',', '_').replace('-','L').replace('+','M');
                    default:
                        return s.getNombre();
                }
            default:
                return (s.getNombre());
        }
    }
    
    public GeneradorCodigo(String pathArchivo) throws IOException{
        this.pathArchivo = pathArchivo;
        fw = new FileWriter(pathArchivo);
        sb = new StringBuilder();
        sbAux = new StringBuilder();
    }
    private void generarCabecera(StringBuilder sb){
        sb.append(".386\n");
        sb.append(".model flat, stdcall\n");
        sb.append("option casemap :none\n");
        sb.append("include \\masm32\\include\\windows.inc\n");
        sb.append("include \\masm32\\include\\kernel32.inc\n");
        sb.append("include \\masm32\\include\\user32.inc\n");
        sb.append("includelib \\masm32\\lib\\kernel32.lib\n");
        sb.append("includelib \\masm32\\lib\\user32.lib\n");
    }

    private void generarAuxFunciones(){
        HashMap<String, Simbolo> tablaSimbolos = Tablas.getTablaSimbolos();
        ArrayList<Simbolo> simbolosAuxiliares = new ArrayList<Simbolo>();
        for (String name : tablaSimbolos.keySet()){
            Simbolo s = tablaSimbolos.get(name);
            if (s.getUso().equals("nombre de funcion"))
                simbolosAuxiliares.add(new Simbolo("@aux" + s.getNombre(), s.getTipo()));
        }
        for (Simbolo s : simbolosAuxiliares)
            Tablas.addSimbolo(s);
    }
    
    private void generarDatos(StringBuilder sb){
        sb.append(".data\n");
        HashMap<String, Simbolo> tablaSimbolos = Tablas.getTablaSimbolos();
        for (String name : tablaSimbolos.keySet()){
            Simbolo s = tablaSimbolos.get(name);
            if (s.getUso().equals("nombre de funcion")){
                sb.append("@aux");
            }
            else {
                sb.append("_");
            }
            sb.append(generarNombreSimbolo(s));
            switch (s.getTipo()) {
                case "ui32":
                case "CONST":
                    sb.append(" dd ");
                    break;
                case "f64":
                    sb.append(" dq ");
                    break;
                case "cadena":
                case "id":
                    sb.append(" db \"" + s.getNombre() + "\",");
                    break;
                default:
                    cortarGeneracion = true;
                    System.out.println("(ERROR) Tipo " + s.getTipo() + " desconocido para " + s.getNombre());
                    break;
            }
            if (s.getUso().equals("constante"))
                if (s.getValor() != null)
                    sb.append(s.getValor() + "\n");
                else
                    sb.append(s.getNombre() + "\n");
            else
                sb.append(" 0\n");
        }
        // Auxiliares en caso de errores
        sb.append("@auxErrorOverflow db \"(ERROR) Una suma de dobles genera overflow\", 0\n");
        sb.append("@auxErrorNegativoSinSigno db \"(ERROR) Una resta de ui32 da negativo\", 0\n");
        sb.append("@auxErrorRecursionFuncion db \"(ERROR) Una funcion se invoca a si misma \", 0\n");
        sb.append("@auxErrorConversionAsignacion db \"(ERROR) Se intento asignar un valor doble a un ui32 \", 0\n");
        sb.append("@auxComparador dw 0 \n");
        sb.append("@MaxDoubles dq 1.7976931348623157D+308\n");
        // HelloWorld db "Hello World!", 0 (ni idea el 0)
    }

    private void generarFunciones(){
        sb.append(".code\n");
        HashMap<String, ArrayList<String> > polacasFuncion = Polaca.getPolacasFuncion();
        HashSet<Integer> pilaEtiquetas;
        for(String funcion : polacasFuncion.keySet()){
            funcionActual = funcion;
            sb.append(funcion + ": \n");
            pilaEtiquetas = Polaca.etiquetasAColocar(polacasFuncion.get(funcion));
            generarInstrucciones(polacasFuncion.get(funcion),funcion,pilaEtiquetas);
            if (pilaEtiquetas.contains(polacasFuncion.get(funcion).size())) // agregamos label de salto al final para casos de Bifurcacion al final
                sb.append("Label" + Polaca.getActual().size() + funcion + ":\n");
            sb.append("ret\n");
        }
    }

    private boolean esOperador(String o){
        if (operadores.contains(o))
            return true;
        return false;
    }
    
    private String chequearTipos(String op1, String op2, String operador){
        if (operador.equals("[BF]") || operador.equals("[BI]")) // caso bifurcaciones
            return "ui32";
        
        String aux1, aux2;
        if (esOperador(op1) || Tablas.getSimbolo(op1).getTipo().equals("ui32"))
            aux1 = "ui32";
        else
            aux1 = Tablas.getSimbolo(op1).getTipo();
        if (op2 == null || esOperador(op2) || Tablas.getSimbolo(op2).getTipo().equals("ui32"))
            aux2 = "ui32";
        else
            aux2 = Tablas.getSimbolo(op2).getTipo();
        
        // Errores
        if ((aux1.equals("ui32") && !aux2.equals("ui32")) && operador.equals("=:")) {
            cortarGeneracion = true;
            System.out.println("(ERROR) La asignacion a variables de tipo entero debe ser de tipo entero");
            return null;
        }
        if (aux1.equals("CONST") && operador.equals("=:")) {
            cortarGeneracion = true;
            System.out.println("(ERROR) No se puede asignar un nuevo valor a una constante");
            return null;
        }

        // Retorno
        if ((aux1.equals("f64") || aux2.equals("f64")))
            return "f64";
        else return "ui32";
    }
    
    private void realizarOperacion(Stack<String> operandos, String operador, String funcion){
        String operando1 = null, operando2 = null, operando3 = null;
        if (operandos.size() != 0)
            operando1 = operandos.pop();
        if (operandos.size() != 0)
            operando2 = operandos.pop();
        if (operandos.size() != 0)
            operando3 = operandos.pop();
        if (operador.equals("[CALL]")){
            Stack<String> aux = new Stack<String>();
            // op1 = funcion, op2 = parametro1, op3 = parametro2
            if (operando2 != null){
                aux.push(operando2);
                aux.push(Tablas.getSimbolo(operando1).getNombreParametro(0));
                realizarOperacion(aux,"=:",funcion);
            }
            if (operando3 != null){
                aux.empty();
                aux.push(operando3);
                aux.push(Tablas.getSimbolo(operando1).getNombreParametro(1));
                realizarOperacion(aux,"=:",funcion);
            }
            operando2 = null;
        }
        String tipoOperacion = chequearTipos(operando1,operando2,operador);
        if (tipoOperacion != null){
            if (tipoOperacion.equals("f64"))
                realizarOperacionFlotantes(operando1, operando2, operador, funcion);
            else
                realizarOperacionEnteros(operando1, operando2, operador, funcion);
        }
    }   
        



    private void realizarOperacionEnteros(String operando1, String operando2, String operador, String funcion){
        switch (operador) {
        case "+":
            String nombreSimbolo = generarNombreSimbolo(Tablas.getSimbolo(operando1));
            String nombreSimbolo2 = generarNombreSimbolo(Tablas.getSimbolo(operando2));
            sb.append("MOV EBX, _").append(nombreSimbolo).append("\n");
            String aux = ocuparAuxiliar("ui32");
            sb.append("ADD EBX, _").append(nombreSimbolo2).append("\n");
            sb.append("MOV _").append(aux).append(", EBX\n");
            pilaOperandos.push(aux);
            break;
        case "-":
            nombreSimbolo = generarNombreSimbolo(Tablas.getSimbolo(operando1));
            nombreSimbolo2 = generarNombreSimbolo(Tablas.getSimbolo(operando2));
            sb.append("MOV EBX, _").append(nombreSimbolo2).append("\n");
            aux = ocuparAuxiliar("ui32");
            sb.append("SUB EBX, _").append(nombreSimbolo).append("\n");
            sb.append("JS LabelNegativoSinSigno\n");
            sb.append("MOV _").append(aux).append(", EBX\n");
            pilaOperandos.push(aux);
            break;
        case "*":
            nombreSimbolo = generarNombreSimbolo(Tablas.getSimbolo(operando1));
            nombreSimbolo2 = generarNombreSimbolo(Tablas.getSimbolo(operando2));
            sb.append("MOV EAX, _").append(nombreSimbolo).append("\n");
            aux = ocuparAuxiliar("ui32");
            sb.append("MUL _").append(nombreSimbolo2).append("\n");
            sb.append("MOV _").append(aux).append(", EAX\n");
            pilaOperandos.push(aux);
            break;
        case "/":
            nombreSimbolo = generarNombreSimbolo(Tablas.getSimbolo(operando1));
            nombreSimbolo2 = generarNombreSimbolo(Tablas.getSimbolo(operando2));
            sb.append("MOV EDX, 00h\n"); // colocamos ceros para evitar resultados erroneos
            sb.append("MOV EAX, _").append(nombreSimbolo2).append("\n");
            aux = ocuparAuxiliar("ui32");
            sb.append("DIV _").append(nombreSimbolo).append("\n");
            sb.append("MOV _").append(aux).append(", EAX\n");
            pilaOperandos.push(aux);
            break;
        case "OUT":
            nombreSimbolo = generarNombreSimbolo(Tablas.getSimbolo(operando1));
            sb.append("invoke MessageBox, NULL, addr _" + nombreSimbolo + ", addr _" + nombreSimbolo + ", MB_OK\n");
            break;
        case "RETURN":
            nombreSimbolo = generarNombreSimbolo(Tablas.getSimbolo(operando1));
            sb.append("MOV EBX, _").append(nombreSimbolo).append("\n");
            sb.append("MOV _@aux" + funcionActual + ", EBX\n");
            break;
        case "break":
            // ??
            break;
        case "=:": 
            nombreSimbolo = generarNombreSimbolo(Tablas.getSimbolo(operando1));
            nombreSimbolo2 = generarNombreSimbolo(Tablas.getSimbolo(operando2));
            sb.append("MOV EBX, _").append(nombreSimbolo2).append("\n"); 
            sb.append("MOV _").append(nombreSimbolo).append(", EBX\n");
            break;
        case "<": // (SF xOR OF) = 1
        case ">": // (SF XOR OF) OR ZF) = 0
        case ">=": // (SF xOR OF) = 0
        case "<=": // (SF XOR OF) OR ZF) = 1
        case "=": // ZF = 1
        case "=!": // ZF = 0
            nombreSimbolo = generarNombreSimbolo(Tablas.getSimbolo(operando1));
            nombreSimbolo2 = generarNombreSimbolo(Tablas.getSimbolo(operando2));
            sb.append("MOV EBX, _").append(nombreSimbolo2).append("\n");
            sb.append("CMP EBX, _").append(nombreSimbolo).append("\n"); 

            pilaOperandos.add(operador.toString());
            break;
        case "[BF]":
            switch ((String) operando2){
                case "<": // (SF xOR OF) = 1
                    sb.append("JAE Label").append(operando1).append(funcion + "\n"); 
                    break;
                case ">": // (SF XOR OF) OR ZF) = 0
                    sb.append("JBE Label").append(operando1).append(funcion +"\n"); 
                    break;
                case ">=": // (SF xOR OF) = 0
                    sb.append("JB Label").append(operando1).append(funcion + "\n"); 
                    break;
                case "<=": // (SF XOR OF) OR ZF) = 1
                    sb.append("JA Label").append(operando1).append(funcion + "\n"); 
                    break;
                case "=": // ZF = 1
                    sb.append("JNE Label").append(operando1).append(funcion +"\n"); 
                    break;
                case "=!": // ZF = 0
                    sb.append("JE Label").append(operando1).append(funcion + "\n"); 
                    break;
                default:
                    break;
                }
            break;
        case "[BI]":
            sb.append("JMP Label").append(operando1).append(funcion + "\n");
            break;
        case "[CALL]":
            if (funcionesRecursion.contains(operando1))
                sb.append("JMP LabelRecursionFuncion\n");
            sb.append("CALL " + operando1 + "\n");
            pilaOperandos.push("@aux" + operando1);
            break;
        default:
            cortarGeneracion = true;
            System.out.println("(ERROR) Operacion invalida");
            break;
        }
    
        
        
            
    }

    private void realizarOperacionFlotantes(String operando1, String operando2, String operador, String funcion){
        switch (operador) {
        case "+":
            String nombreSimbolo = generarNombreSimbolo(Tablas.getSimbolo(operando1));
            String nombreSimbolo2 = generarNombreSimbolo(Tablas.getSimbolo(operando2));
            if (Tablas.getSimbolo(operando2).getTipo().equals("ui32"))
                sb.append("FILD _").append(nombreSimbolo2).append("\n");
            else
                sb.append("FLD _").append(nombreSimbolo2).append("\n");
            if (Tablas.getSimbolo(operando1).getTipo().equals("ui32"))
                sb.append("FILD _").append(nombreSimbolo).append("\n");
            else
                sb.append("FLD _").append(nombreSimbolo).append("\n");
            sb.append("FADD\n");
            String aux = ocuparAuxiliar("f64");
            sb.append("FSTP _").append(aux).append("\n");
            sb.append("FLD _").append(aux).append("\n");
            sb.append("FCOM @MaxDoubles\n");
            sb.append("FSTSW @auxComparador\n");
            sb.append("MOV AX, @auxComparador\n");
            sb.append("SAHF\n");
            sb.append("JAE LabelErrorOverflow\n");
            pilaOperandos.push(aux);
            break;
        case "-":
            nombreSimbolo = generarNombreSimbolo(Tablas.getSimbolo(operando1));
            nombreSimbolo2 = generarNombreSimbolo(Tablas.getSimbolo(operando2));
            if (Tablas.getSimbolo(operando2).getTipo().equals("ui32"))
                sb.append("FILD _").append(nombreSimbolo2).append("\n");
            else
                sb.append("FLD _").append(nombreSimbolo2).append("\n");
            if (Tablas.getSimbolo(operando1).getTipo().equals("ui32"))
                sb.append("FILD _").append(nombreSimbolo).append("\n");
            else
                sb.append("FLD _").append(nombreSimbolo).append("\n");
            sb.append("FSUB\n");
            aux = ocuparAuxiliar("f64");
            sb.append("FSTP _").append(aux).append("\n");
            pilaOperandos.push(aux.toString());
            break;        
        case "*":
            nombreSimbolo = generarNombreSimbolo(Tablas.getSimbolo(operando1));
            nombreSimbolo2 = generarNombreSimbolo(Tablas.getSimbolo(operando2));
            if (Tablas.getSimbolo(operando2.toString()).getTipo().equals("ui32"))
                sb.append("FILD _").append(nombreSimbolo2).append("\n");
            else
                sb.append("FLD _").append(nombreSimbolo2).append("\n");
            if (Tablas.getSimbolo(operando1).getTipo().equals("ui32"))
                sb.append("FILD _").append(nombreSimbolo).append("\n");
            else
                sb.append("FLD _").append(nombreSimbolo).append("\n");
            sb.append("FMUL\n");
            aux = ocuparAuxiliar("f64");
            sb.append("FSTP _").append(aux).append("\n");
            pilaOperandos.push(aux.toString());
            break;
        case "/": 
            nombreSimbolo = generarNombreSimbolo(Tablas.getSimbolo(operando1));
            nombreSimbolo2 = generarNombreSimbolo(Tablas.getSimbolo(operando2));
            if (Tablas.getSimbolo(operando2).getTipo().equals("ui32"))
                sb.append("FILD _").append(nombreSimbolo2).append("\n");
            else
                sb.append("FLD _").append(nombreSimbolo2).append("\n");
            if (Tablas.getSimbolo(operando1).getTipo().equals("ui32"))
                sb.append("FILD _").append(nombreSimbolo).append("\n");
            else
                sb.append("FLD _").append(nombreSimbolo).append("\n");
            sb.append("FDIV\n");
            aux = ocuparAuxiliar("f64");
            sb.append("FSTP _").append(aux).append("\n");
            pilaOperandos.push(aux);
            break;
        case "OUT":
            sb.append("FLD _").append(operando1).append("\n");
            break;
        case "RETURN":
            nombreSimbolo = generarNombreSimbolo(Tablas.getSimbolo(operando1));
            sb.append("FLD _").append(nombreSimbolo).append("\n");
            sb.append("FSTP _@aux" + funcionActual + "\n");
            break;
        case "break":
            break;
        case "=:":
            nombreSimbolo = generarNombreSimbolo(Tablas.getSimbolo(operando1));
            nombreSimbolo2 = generarNombreSimbolo(Tablas.getSimbolo(operando2));
            if (Tablas.getSimbolo(operando2).getTipo().equals("ui32"))
                sb.append("FILD _").append(nombreSimbolo2).append("\n");
            else
                sb.append("FLD _").append(nombreSimbolo2).append("\n");
            if (Tablas.getSimbolo(operando1).getTipo().equals("ui32"))
                sb.append("JMP LabelAsignacionConversion\n");
            else
                sb.append("FSTP _").append(nombreSimbolo).append("\n");
            break;
        case "<": // (SF xOR OF) = 1
        case ">": // (SF XOR OF) OR ZF) = 0
        case ">=": // (SF xOR OF) = 0
        case "<=": // (SF XOR OF) OR ZF) = 1
        case "=": // ZF = 1
        case "=!": // ZF = 0
            nombreSimbolo = generarNombreSimbolo(Tablas.getSimbolo(operando1));    
            nombreSimbolo2 = generarNombreSimbolo(Tablas.getSimbolo(operando2)); 
            if (Tablas.getSimbolo(operando2).getTipo().equals("ui32"))
                sb.append("FILD _").append(nombreSimbolo2).append("\n");
            else
                sb.append("FLD _").append(nombreSimbolo2).append("\n");
            if (Tablas.getSimbolo(operando1).getTipo().equals("ui32"))
                sb.append("FILD _").append(nombreSimbolo).append("\n");
            else
                sb.append("FLD _").append(nombreSimbolo).append("\n");
            sb.append("FCOM\n");
            sb.append("FSTSW @auxComparador\n");
            sb.append("MOV AX, @auxComparador\n");
            sb.append("SAHF\n");
            pilaOperandos.push(operador);
        break;
        case "[CALL]":
            if (funcionesRecursion.contains(operando1))
                sb.append("JMP LabelRecursionFuncion\n");
            sb.append("CALL " + operando1 + "\n");
            pilaOperandos.push("@aux" + operando1);
            break;
        case "[BF]": // no deberian entrar con tipo doble
        case "[BI]": // no deberian entrar con tipo doble
        default:
            cortarGeneracion = true;
            System.out.println("(ERROR) Operacion invalida");
            break;
        }
    }

    private void generarInstrucciones(ArrayList<String> polacaActual, String nombrefun, HashSet<Integer> pilaEtiquetas){
        String o = null;
        for (int i = 0; i < polacaActual.size(); i++){
            if (cortarGeneracion)
                return;
            o = polacaActual.get(i);
            if (o.equals(nombrefun))
                funcionesRecursion.add(nombrefun);
            if (pilaEtiquetas.contains(i))
                sb.append("Label" + i + nombrefun + ":\n");
            if (esOperador(o))
                realizarOperacion(pilaOperandos, o, nombrefun);
            else
                pilaOperandos.add(o);
            nroPolaca++;
        }
    }

    private void escribirArchivo() throws IOException{
        if (!cortarGeneracion){
            bw = new BufferedWriter(fw);
            bw.append(sbAux);
            bw.close();
            System.out.println("El archivo .asm fue generado en la carpeta CodigosGenerados.");
        }
        else
            System.out.println("No se ha generado codigo assembler por los errores previamente listados.");
    }

    private void generarErrores(){
        sb.append("LabelErrorOverflow:\n");
        sb.append("invoke MessageBox, NULL, addr @auxErrorOverflow, addr @auxErrorOverflow, MB_OK\n");
        sb.append("JMP LabelEnd\n");
        sb.append("LabelNegativoSinSigno:\n");
        sb.append("invoke MessageBox, NULL, addr @auxErrorNegativoSinSigno, addr @auxErrorNegativoSinSigno, MB_OK\n");
        sb.append("JMP LabelEnd\n");
        sb.append("LabelRecursionFuncion:\n");
        sb.append("invoke MessageBox, NULL, addr @auxErrorRecursionFuncion, addr @auxErrorRecursionFuncion, MB_OK\n");
        sb.append("JMP LabelEnd\n");
        sb.append("LabelAsignacionConversion:\n");
        sb.append("invoke MessageBox, NULL, addr @auxErrorConversionAsignacion, addr @auxErrorConversionAsignacion, MB_OK\n");
        sb.append("JMP LabelEnd\n");
    }
    
    public void generarCodigoAssembler() throws IOException{
        generarAuxFunciones();
        generarFunciones();
        sb.append("start:\n");
        HashSet<Integer> pilaEtiquetas = Polaca.etiquetasAColocar(Polaca.getActual());
        generarInstrucciones(Polaca.getActual(), "", pilaEtiquetas);
        sb.append("JMP LabelEnd\n");
        generarCabecera(sbAux);
        generarDatos(sbAux);
        generarErrores();
        if (pilaEtiquetas.contains(Polaca.getActual().size())) // agregamos label de salto al final para casos de Bifurcacion al final
            sb.append("Label" + Polaca.getActual().size() + ":\n");
        sb.append("LabelEnd:\n");
        sb.append("end start\n");
        sbAux.append(sb);
        escribirArchivo();
    }

    private static String ocuparAuxiliar(String tipo) {
        // Armo el auxiliar segun cuales estan ocupados
        String nombreAux = "@aux" + nroAuxiliar;
        nroAuxiliar++;
        Simbolo s = new Simbolo(nombreAux, tipo);
        Tablas.addSimbolo(s);
        return nombreAux;
    }

}