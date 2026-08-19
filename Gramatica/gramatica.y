%{
    import Componentes.*;
    import java.io.IOException;
    import java.util.ArrayList;
    import java.util.HashMap;
    import java.util.LinkedList;
    import java.util.Stack;
%}  

%token ID, CTE_UI32, CTE_F64, CADENA, COMP_MAYOR_IGUAL, COMP_MENOR_IGUAL, ASIGN, COMP_DISTINTO, IF, THEN, ELSE, END_IF, OUT, FUN, RETURN, BREAK, WHEN, FOR, UI32, F64, CONST, DEFER

%start programa

%%

programa: nombreProg bloqSent   {removerAmbito();}
        ;

nombreProg  : ID    {
                        nombrePrograma = $1.sval;
                        Tablas.addSimbolo(new Simbolo($1.sval, "id", "nombre de programa"));
                        ambitos.add($1.sval);
                    }
            | error {informarError("No cuenta con un nombre de programa valido");}
            ;

bloqSent: llaveInic conjSent llaveFin
        ;

conjSent: conjSent sentencia
        | sentencia
        ;

sentencia   : sentenciaDeclarativa
            | sentenciaEjecutable
            ;

finSentencia: ';'
            | error {informarError("Falta el punto y coma");}
            ;

sentenciaDeclarativa: declFunc
                    | declDato
                    | clausulaCompilacion
                    ;

declDato: tipo listaVariables {setearListaDatos($1.sval, "variable");}
        ;

listaVariables  : nombreVariable finSentencia
                | nombreVariable coma listaVariables
                | nombreVariable listaVariables {informarError("Falta la coma en la lista de variables");}
                ;

nombreVariable  : ID    {agregarAListaDatos($1.sval,"variable");}
                ;

coma: ','
    ;

tipo    : UI32
        | F64
        | error {informarError("No hay definido un tipo valido");}
        ;

declFunc: encabFunc listaParam ':' tipo llaveInic cuerpoFunc llaveFin   {
                                                                            removerAmbito();
                                                                            Tablas.getSimbolo(Polaca.getNombreActual()).setTipo($4.sval);
                                                                            Polaca.setAnterior();
                                                                        }
        | encabFunc parentFin ':' tipo llaveInic cuerpoFunc llaveFin    {
                                                                            removerAmbito();
                                                                            Tablas.getSimbolo(Polaca.getNombreActual()).setTipo($4.sval);
                                                                            Polaca.setAnterior();
                                                                        }
        ;

encabFunc   : FUN ID parentInic {
                                    String nombreConcat = $2.sval + ambitosConcatenados();
                                    if (!Tablas.tieneSimbolo(nombreConcat))
                                        Tablas.addSimbolo(new Simbolo(nombreConcat, "?", "nombre de funcion"));
                                    else
                                        informarError(nombreConcat + " ya fue declarada");
                                    Polaca.setFunc(nombreConcat);
                                    ambitos.add($2.sval);
                                }
            ;

cuerpoFunc  : sentencia cuerpoFunc
            | sentenciaRetorno
            ;

listaParam  : parametroFuncion parentFin
            | parametroFuncion coma parametroFuncion parentFin 
            | parametroFuncion parametroFuncion parentFin {informarError("Falta una coma entre constantes");}
            ;

parametroFuncion: tipo ID   {
                                String nombreConcat = $2.sval + ambitosConcatenados();
                                if (!Tablas.tieneSimbolo(nombreConcat)) {
                                        Simbolo s = new Simbolo(nombreConcat, $1.sval, "nombre de parametro");
                                        Tablas.addSimbolo(s);
                                        Tablas.getSimbolo(Polaca.getNombreActual()).addParametro(s);
                                    }
                                else
                                    informarError("El parametro " + nombreConcat + " ya fue declarado");
                            }
                ;

sentenciaRetorno    : RETURN parentInic expresion parentFin finSentencia {Polaca.add("RETURN");}
                    | RETURN expresion finSentencia {
                                                        Polaca.add("RETURN");
                                                        informarError("Faltan los parentesis en el retorno");
                                                    }
                    ;

sentenciaEjecutable : asignacion
                    | mensajePorPantalla
                    | clausulaSeleccion
                    | clausulaWhen
                    | sentenciaControl
                    | sentenciaBreak
                    ;

asignacion  : ID ASIGN expresion finSentencia   {
                                                    String nombreConcat = Tablas.estaDeclarada($1.sval,ambitos);
                                                    if (nombreConcat != null) {
                                                        if (Tablas.getSimbolo(nombreConcat).getTipo().equals("etiqueta"))
                                                            informarError("No se puede asignar valores a una etiqueta");
                                                        else{
                                                            pilaAuxFor.push(nombreConcat);
                                                            Polaca.add(nombreConcat, "=:");
                                                        }
                                                    }
                                                    else
                                                        informarError($1.sval + " no fue declarado en el ambito actual");
                                                }
            | tokenDefer ID ASIGN expresion finSentencia    {
                                                                String nombreConcat = Tablas.estaDeclarada($2.sval,ambitos);
                                                                if (nombreConcat != null) {
                                                                    if (Tablas.getSimbolo(nombreConcat).getTipo().equals("etiqueta"))
                                                                        informarError("No se puede asignar valores a una etiqueta");
                                                                    else{
                                                                        pilaAuxFor.push(nombreConcat);
                                                                        Polaca.add(nombreConcat, "=:");
                                                                    }
                                                                }
                                                                else
                                                                    informarError($2.sval + " no fue declarado en el ambito actual");
                                                                Polaca.setDefer(false,ambitosConcatenados());
                                                            }
            ;

tokenDefer  : DEFER {Polaca.setDefer(true,ambitosConcatenados());}
            ;

expresion   : termino
            | expresion '+' termino     {
                                            if (chequearConstantes)
                                                PolacaWhen.add($2.sval);
                                            else {
                                                Polaca.add($2.sval);
                                                operandosExpresion++;
                                            }
                                        }
            | expresion '-' termino {
                                        if (chequearConstantes)
                                            PolacaWhen.add($2.sval);
                                        else {
                                            Polaca.add($2.sval);
                                            operandosExpresion++;
                                        }
                                    }
            ;

termino : termino '*' factor    {
                                    if (chequearConstantes)
                                        PolacaWhen.add($2.sval);
                                    else {
                                        Polaca.add($2.sval);
                                        operandosExpresion++;
                                        }
                                }
        | termino '/' factor    {
                                    if (chequearConstantes)
                                        PolacaWhen.add($2.sval);
                                    else {
                                        Polaca.add($2.sval);
                                        operandosExpresion++;
                                    }
                                }
        | factor                
        ;

factor  : ID    {
                    String nombreConcat = Tablas.estaDeclarada($1.sval,ambitos);
                    if ((nombreConcat != null) && (chequearConstantes)) {
                        Simbolo s = Tablas.getSimbolo(nombreConcat);
                        if (s.getTipo().equals("CONST"))
                            PolacaWhen.add(s.getValor().toString());
                        else
                            informarError($1.sval + " no es una constante");
                    }
                    else{
                        if (nombreConcat != null){
                            Polaca.add(nombreConcat);
                            operandosExpresion++;
                        }
                        else
                            informarError($1.sval + " no fue declarado en el ambito actual");
                    }
                }

        | CTE_UI32  {
                        if (chequearConstantes)
                            PolacaWhen.add($1.sval);
                        else {
                            Polaca.add($1.sval);
                            if (!Tablas.tieneSimbolo($1.sval)){
                                Tablas.addSimbolo(new Simbolo($1.sval, "ui32","constante"));}
                            operandosExpresion++;
                        }
                    }
        | CTE_F64   {
                        if (chequearConstantes)
                            PolacaWhen.add($1.sval);
                        else {
                            Polaca.add($1.sval);
                            if (!Tablas.tieneSimbolo($1.sval))
                                Tablas.addSimbolo(new Simbolo($1.sval, "f64","constante"));
                            operandosExpresion++;
                        }
                    }
        | '-' CTE_F64   {
                            String negativo = '-' + $2.sval;
                            if (!Tablas.tieneSimbolo(negativo))
                                Tablas.addSimbolo(new Simbolo(negativo, "f64","constante"));
                            if (chequearConstantes)
                                PolacaWhen.add(negativo);
                            else{
                                Polaca.add(negativo);
                                operandosExpresion++;
                            }
                        }
        | invocFuncion
        ;

invocFuncion   : ID parentInic listaParamReales {
                                                    if (chequearConstantes){
                                                        informarError("Una invocacion a funcion no es constante");
                                                        break;
                                                    }
                                                    String nombreConcat = Tablas.estaDeclarada($1.sval,ambitos);
                                                    if (nombreConcat != null) {
                                                        Simbolo s = Tablas.getSimbolo(nombreConcat);
                                                        if (s.cantParametros() != filaAuxFun.size())
                                                            informarError(nombreConcat + " requiere de " + s.cantParametros() + " parametros y hay " + filaAuxFun.size());
                                                        else{
                                                            Polaca.add(nombreConcat, "[CALL]");
                                                            operandosExpresion++;
                                                        }
                                                    }
                                                    else{
                                                        informarError($1.sval + " no fue declarado en el ambito actual");
                                                        nombreConcat = $1.sval + ambitosConcatenados();
                                                        Simbolo s = new Simbolo(nombreConcat,"ui32","nombre de funcion"); // tipo placeholder
                                                        Tablas.addSimbolo(s);
                                                        if (filaAuxFun.size() > 0){
                                                            Simbolo param1 = new Simbolo("param1","ui32","parametro");
                                                            Tablas.addSimbolo(param1);
                                                            s.addParametro(param1);
                                                            if (filaAuxFun.size() > 1){
                                                                Simbolo param2 = new Simbolo("param2","ui32","parametro");
                                                                Tablas.addSimbolo(param2);
                                                                s.addParametro(param2);
                                                            }
                                                        }
                                                            Polaca.add(nombreConcat, "[CALL]");
                                                            operandosExpresion++;
                                                    }
                                                    filaAuxFun.clear();
                                                }   
                    | ID parentInic parentFin   {
                                                    if (chequearConstantes){
                                                        informarError("Una invocacion a funcion no es constante");
                                                        break;
                                                    }
                                                    String nombreConcat = Tablas.estaDeclarada($1.sval,ambitos);
                                                    if (nombreConcat != null) {
                                                        Simbolo s = Tablas.getSimbolo(nombreConcat);
                                                        if (s.cantParametros() != filaAuxFun.size()){
                                                            informarError(nombreConcat + " requiere de " + s.cantParametros() + " parametros y hay " + filaAuxFun.size());
                                                        }
                                                        else{
                                                            Polaca.add(nombreConcat, "[CALL]");
                                                            operandosExpresion++;
                                                        }
                                                    }
                                                    else{
                                                        informarError($1.sval + " no fue declarado en el ambito actual");
                                                        nombreConcat = $1.sval + ambitosConcatenados();
                                                        Simbolo s = new Simbolo(nombreConcat,"ui32","nombre de funcion"); // tipo placeholder
                                                        Tablas.addSimbolo(s);
                                                        if (filaAuxFun.size() > 0){
                                                            Simbolo param1 = new Simbolo("param1","ui32","parametro");
                                                            Tablas.addSimbolo(param1);
                                                            s.addParametro(param1);
                                                            if (filaAuxFun.size() > 1){
                                                                Simbolo param2 = new Simbolo("param2","ui32","parametro");
                                                                Tablas.addSimbolo(param2);
                                                                s.addParametro(param2);
                                                            }
                                                        }
                                                            Polaca.add(nombreConcat, "[CALL]");
                                                            operandosExpresion++;
                                                    }
                                                    filaAuxFun.clear();
                                                }
                    ;

listaParamReales: factor ')'    {filaAuxFun.add($1.sval);}
                | factor coma factor ')'    {
                                                filaAuxFun.add($1.sval);
                                                filaAuxFun.add($3.sval);
                                            }
                | factor factor ')' {
                                        informarError("Falta una coma entre los parametros reales");
                                        filaAuxFun.add($1.sval);
                                        filaAuxFun.add($2.sval);
                                    }
                ;


clausulaSeleccion   : IF condicion tokenTHEN bloqSentEjecutables tokenELSE bloqSentEjecutables tokenENDIF finSentencia
                    | IF condicion tokenTHEN bloqSentEjecutables tokenENDIF finSentencia
                    | IF condicion bloqSentEjecutables tokenELSE bloqSentEjecutables tokenENDIF finSentencia    {informarError("Falta la palabra reservada THEN");}
                    | IF condicion bloqSentEjecutables tokenENDIF finSentencia  {informarError("Falta la palabra reservada THEN");}
                    | tokenDefer IF condicion tokenTHEN bloqSentEjecutables tokenELSE bloqSentEjecutables tokenENDIF finSentencia {Polaca.setDefer(false,ambitosConcatenados());}
                    | tokenDefer IF condicion tokenTHEN bloqSentEjecutables tokenENDIF finSentencia {Polaca.setDefer(false,ambitosConcatenados());}
                    | tokenDefer IF condicion bloqSentEjecutables tokenELSE bloqSentEjecutables tokenENDIF finSentencia {
                                                                                                                            informarError("Falta la palabra reservada THEN");
                                                                                                                            Polaca.setDefer(false,ambitosConcatenados());
                                                                                                                        }
                    | tokenDefer IF condicion bloqSentEjecutables tokenENDIF finSentencia   {
                                                                                                informarError("Falta la palabra reservada THEN");
                                                                                                Polaca.setDefer(false,ambitosConcatenados());
                                                                                            }
                    ;

tokenTHEN   : THEN  {
                        pilaBifurcacion.push(Polaca.getTamActual());
                        Polaca.add("", "[BF]");
                    }
            ;

tokenELSE   : ELSE  {
                        String pos = ((Integer) (Polaca.getTamActual()+2)).toString();
                        Polaca.set(pilaBifurcacion.pop(),pos);
                        pilaBifurcacion.push(Polaca.getTamActual());
                        Polaca.add("","[BI]");
                    }
            ;

tokenENDIF  : END_IF    {
                            String pos = Polaca.getTamActual().toString();
                            Polaca.set(pilaBifurcacion.pop(),pos);
                        }
            ;

tokenWHEN   : WHEN  {chequearConstantes = true;}
            ;

clausulaWhen: tokenWHEN condicion THEN bloqSent finSentencia    {
                                                                    String polacaActual = Polaca.getNombreActual();
                                                                    if (polacaActual.contains("_basura")){
                                                                        Polaca.setAnterior();
                                                                        Polaca.deletePolaca(polacaActual);
                                                                    }
                                                                }
            | tokenDefer tokenWHEN condicion THEN bloqSent finSentencia {
                                                                            String polacaActual = Polaca.getNombreActual();
                                                                            if (polacaActual.contains("_basura")){
                                                                                Polaca.setAnterior();
                                                                                Polaca.deletePolaca(polacaActual);
                                                                            }
                                                                            Polaca.setDefer(false,ambitosConcatenados());
                                                                        }
            ;

condicion   : parentInic expresion comparador expresion parentFin   {
                                                                        if (chequearConstantes){
                                                                            if (!cumpleWhen())
                                                                                Polaca.setFunc("_basura" + ambitosConcatenados());
                                                                            PolacaWhen.clear();
                                                                        }
                                                                        else
                                                                            Polaca.add($3.sval);
                                                                        chequearConstantes = false;
                                                                    }
            | expresion comparador expresion    {
                                                    informarError("La condicion no se encuentra entre parentesis");
                                                    if (chequearConstantes){
                                                        if (!cumpleWhen())
                                                            Polaca.setFunc("_basura" + ambitosConcatenados());
                                                        PolacaWhen.clear();
                                                    }
                                                    else
                                                        Polaca.add($3.sval);
                                                    chequearConstantes = false;
                                                }
            ;

comparador  : COMP_DISTINTO {if (chequearConstantes) PolacaWhen.add("=!");}
            | COMP_MAYOR_IGUAL {if (chequearConstantes) PolacaWhen.add(">=");}
            | COMP_MENOR_IGUAL {if (chequearConstantes) PolacaWhen.add("<=");}
            | '<' {if (chequearConstantes) PolacaWhen.add("<");}
            | '>' {if (chequearConstantes) PolacaWhen.add(">");}
            | '=' {if (chequearConstantes) PolacaWhen.add("=");}
            | error {informarError("No hay comparador definido");}
            ;

bloqSentEjecutables : sentenciaEjecutable
                    | llaveInic conjSentEjecutables llaveFin
                    ;

conjSentEjecutables : sentenciaEjecutable
                    | sentenciaEjecutable conjSentEjecutables
                    ;

mensajePorPantalla  : OUT parentInic CADENA parentFin finSentencia  {Polaca.add($3.sval, "OUT");}
                    | tokenDefer OUT parentInic CADENA parentFin finSentencia   {
                                                                                    Polaca.add($4.sval, "OUT");
                                                                                    Polaca.setDefer(false,ambitosConcatenados());
                                                                                }
                    | OUT parentInic CADENA {
                                                Mensajes.addError("Falta parentesis de cierre y punto y coma (quizas no cerro la cadena?)");
                                                Polaca.add($3.sval, "OUT");
                                            }
                    | tokenDefer OUT parentInic CADENA  {
                                                            Mensajes.addError("Falta parentesis de cierre y punto y coma (quizas no cerro la cadena?)");
                                                            Polaca.add($4.sval, "OUT");
                                                            Polaca.setDefer(false,ambitosConcatenados());
                                                        }
                    | OUT parentInic '"' ID '"' parentFin finSentencia  {Mensajes.addError("Se utilizaron comillas dobles en lugar de simples");}
                    ;

clausulaCompilacion : CONST listaConstantes {setearListaDatos("CONST", "constante");}
                    ;

listaConstantes : declConst finSentencia
                | declConst coma listaConstantes
                | declConst listaConstantes {Mensajes.addError("Falta la coma en la lista de constantes");}
                ;

declConst   : ID ASIGN CTE_UI32 {
                                    agregarAListaDatos($1.sval, "constante");
                                    Tablas.getSimbolo($1.sval + ambitosConcatenados()).setValor($3.sval);
                                }
            ;

sentenciaControl: encabControl bloqSentEjecutables finSentencia {
                                                                    Polaca.addPila(pilaAsignFor);
                                                                    String sizeMas2 = ((Integer) (Polaca.getTamActual()+2)).toString();
                                                                    Polaca.set(pilaBifurcacion.pop(), sizeMas2);
                                                                    String posBif = ((Integer) (pilaBifurcacion.pop())).toString();
                                                                    Polaca.add(posBif, "[BI]");
                                                                    if (!pilaBreak.isEmpty()){
                                                                        String size = Polaca.getTamActual().toString();
                                                                        while (!pilaBreak.isEmpty())
                                                                            Polaca.set(pilaBreak.pop(),size);
                                                                    }
                                                                }
                | ID ':' encabControl bloqSentEjecutables finSentencia  {
                                                                            Polaca.addPila(pilaAsignFor);
                                                                            String sizeMas2 = ((Integer) (Polaca.getTamActual()+2)).toString();
                                                                            Polaca.set(pilaBifurcacion.pop(),sizeMas2);
                                                                            String posBif = ((Integer) (pilaBifurcacion.pop())).toString();
                                                                            Polaca.add(posBif, "[BI]");
                                                                            if (pilaBreakEtiquetado.containsKey($1.sval))
                                                                                pilaBreak.add(pilaBreakEtiquetado.get($1.sval));
                                                                            else
                                                                                informarError("No se utiliza la etiqueta declarada");
                                                                            if (!pilaBreak.isEmpty()){
                                                                                String size = Polaca.getTamActual().toString();
                                                                                while (!pilaBreak.isEmpty())
                                                                                    Polaca.set(pilaBreak.pop(),size);
                                                                            }
                                                                        }
                | tokenDefer encabControl bloqSentEjecutables finSentencia  {
                                                                                Polaca.addPila(pilaAsignFor);
                                                                                String sizeMas2 = ((Integer) (Polaca.getTamActual()+2)).toString();
                                                                                Polaca.set(pilaBifurcacion.pop(),sizeMas2);
                                                                                String posBif = ((Integer) (pilaBifurcacion.pop())).toString();
                                                                                Polaca.add(posBif, "[BI]");
                                                                                if (!pilaBreak.isEmpty()){
                                                                                    String size = Polaca.getTamActual().toString();
                                                                                    while (!pilaBreak.isEmpty())
                                                                                        Polaca.set(pilaBreak.pop(),size);
                                                                                }
                                                                                Polaca.setDefer(false,ambitosConcatenados());
                                                                            }
                | tokenDefer ID ':' encabControl bloqSentEjecutables finSentencia   {
                                                                                        Polaca.addPila(pilaAsignFor);
                                                                                        String sizeMas2 = ((Integer) (Polaca.getTamActual()+2)).toString();
                                                                                        Polaca.set(pilaBifurcacion.pop(),sizeMas2);
                                                                                        String posBif = ((Integer) (pilaBifurcacion.pop())).toString();
                                                                                        Polaca.add(posBif, "[BI]");
                                                                                        if (pilaBreakEtiquetado.containsKey($2.sval))
                                                                                            pilaBreak.add(pilaBreakEtiquetado.get($2.sval));
                                                                                        else
                                                                                            informarError("No se utiliza la etiqueta declarada");
                                                                                        if (!pilaBreak.isEmpty()){
                                                                                            String size = Polaca.getTamActual().toString();
                                                                                            while (!pilaBreak.isEmpty())
                                                                                                Polaca.set(pilaBreak.pop(),size);
                                                                                        }
                                                                                        Polaca.setDefer(false,ambitosConcatenados());
                                                                                    }

                | ID encabControl bloqSentEjecutables finSentencia  {
                                                                        Mensajes.addError("Faltan los dos puntos luego de la etiqueta");
                                                                        Polaca.addPila(pilaAsignFor);
                                                                        String sizeMas2 = ((Integer) (Polaca.getTamActual()+2)).toString();
                                                                        Polaca.set(pilaBifurcacion.pop(),sizeMas2);
                                                                        String posBif = ((Integer) (pilaBifurcacion.pop())).toString();
                                                                        Polaca.add(posBif, "[BI]");
                                                                        if (pilaBreakEtiquetado.containsKey($1.sval))
                                                                            pilaBreak.add(pilaBreakEtiquetado.get($1.sval));
                                                                        else
                                                                            informarError("No se utiliza la etiqueta declarada");
                                                                        if (!pilaBreak.isEmpty()){
                                                                            String size = Polaca.getTamActual().toString();
                                                                            while (!pilaBreak.isEmpty())
                                                                                Polaca.set(pilaBreak.pop(),size);
                                                                        }
                                                                    }
                | tokenDefer ID encabControl bloqSentEjecutables finSentencia   {
                                                                                    Mensajes.addError("Faltan los dos puntos luego de la etiqueta");
                                                                                    Polaca.addPila(pilaAsignFor);
                                                                                    String sizeMas2 = ((Integer) (Polaca.getTamActual()+2)).toString();
                                                                                    Polaca.set(pilaBifurcacion.pop(),sizeMas2);
                                                                                    String posBif = ((Integer) (pilaBifurcacion.pop())).toString();
                                                                                    Polaca.add(posBif, "[BI]");
                                                                                    if (pilaBreakEtiquetado.containsKey($2.sval))
                                                                                        pilaBreak.add(pilaBreakEtiquetado.get($2.sval));
                                                                                    else
                                                                                        informarError("No se utiliza la etiqueta declarada");
                                                                                    if (!pilaBreak.isEmpty()){
                                                                                        String size = Polaca.getTamActual().toString();
                                                                                        while (!pilaBreak.isEmpty())
                                                                                            Polaca.set(pilaBreak.pop(),size);
                                                                                    }
                                                                                    Polaca.setDefer(false,ambitosConcatenados());
                                                                                }
                ;

encabControl: FOR parentInic asignacion condicionFor finSentencia sumaResta CTE_UI32 parentFin  {
                                                                                                    operandosExpresion = 0;
                                                                                                    String i = pilaAuxFor.pop();
                                                                                                    pilaAsignFor.push("=:");
                                                                                                    pilaAsignFor.push(i);
                                                                                                    pilaAsignFor.push($6.sval);
                                                                                                    if (!Tablas.tieneSimbolo($7.sval))
                                                                                                        Tablas.addSimbolo(new Simbolo($7.sval,"ui32","constante"));
                                                                                                    pilaAsignFor.push($7.sval);
                                                                                                    pilaAsignFor.push(i);
                                                                                                    pilaBifurcacion.push(Polaca.getTamActual());
                                                                                                    Polaca.add("");
                                                                                                    Polaca.add("[BF]");
                                                                                                } 
            | FOR parentInic asignacion condicionFor finSentencia CTE_UI32 parentFin {
                                                                                    operandosExpresion = 0;
                                                                                    String i = pilaAuxFor.pop();
                                                                                    pilaAsignFor.push("=:");
                                                                                    pilaAsignFor.push(i);
                                                                                    pilaAsignFor.push("+");
                                                                                    if (!Tablas.tieneSimbolo($6.sval))
                                                                                        Tablas.addSimbolo(new Simbolo($6.sval,"ui32","constante"));
                                                                                    pilaAsignFor.push($6.sval);
                                                                                    pilaAsignFor.push(i);
                                                                                    pilaBifurcacion.push(Polaca.getTamActual());
                                                                                    Polaca.add("");
                                                                                    Polaca.add("[BF]");
                                                                                }                                                   
            ;

condicionFor: tokenID comparador expresion  {
                                                pilaBifurcacion.push(Polaca.getTamActual()-operandosExpresion);
                                                Polaca.add($2.sval);
                                            }
            ;

tokenID :   ID  {
                    String nombreConcat = Tablas.estaDeclarada($1.sval,ambitos);
                    if (nombreConcat != null)
                        Polaca.add(Tablas.getSimbolo(nombreConcat).getNombre());
                    else
                        informarError($1.sval + " no fue declarado en el ambito actual");
                }
        ;


sumaResta   : '+'
            | '-'
            ;

parentInic  : '('
            ;

parentFin   : ')'
            ;

llaveInic   : '{'
            | error {informarError("Falta una llave de apertura");}
            ;

llaveFin: '}'
        | error {informarError("Falta una llave de cierre");}
        ;

sentenciaBreak  : BREAK finSentencia    {
                                            pilaBreak.push(Polaca.getTamActual()); // guardamos la posicion
                                            Polaca.add("", "[BI]"); // agregamos espacio en blanco, bifurcacion incondicional
                                        }
                | BREAK ':' ID finSentencia {
                                                String nombreConcat = $3.sval + ambitosConcatenados();
                                                if (!Tablas.tieneSimbolo(nombreConcat))
                                                    Tablas.addSimbolo(new Simbolo(nombreConcat,"id","etiqueta"));
                                                else
                                                    informarError(nombreConcat + " ya fue declarada");
                                                pilaBreakEtiquetado.put($3.sval, Polaca.getTamActual()); // guardamos la posicion
                                                Polaca.add("", "[BI]"); // agregamos espacio en blanco, bifurcacion incondicional
                                            }
                | BREAK ID finSentencia {
                                            informarError("Falta ':' despues de BREAK");
                                            String nombreConcat = $2.sval + ambitosConcatenados();
                                            if (!Tablas.tieneSimbolo(nombreConcat))
                                                Tablas.addSimbolo(new Simbolo(nombreConcat,"id","etiqueta"));
                                            else
                                                informarError(nombreConcat + " ya fue declarada");
                                            pilaBreakEtiquetado.put($2.sval, Polaca.getTamActual()); // guardamos la posicion
                                            Polaca.add("", "[BI]"); // agregamos espacio en blanco, bifurcacion incondicional
                                        }
                ;

%%

    Lexico lexico;
    String nombrePrograma = "";
    ArrayList<String> listaSetear = new ArrayList<String>(); // usado cuando se agregan datos separados por coma
    ArrayList<String> ambitos = new ArrayList<String>(); // contiene los ambitos en los que se encuentra durante la lectura del programa
    Stack<Integer> pilaBifurcacion = new Stack<Integer>(); // usado para guardar posiciones de saltos para bifurcaciones
    Stack<String> pilaAuxFor = new Stack<String>();
    boolean chequearConstantes = false;
    LinkedList<String> filaAuxFun = new LinkedList<String>();
    Integer operandosExpresion = 0;
    Stack<String> pilaAsignFor = new Stack<String>();
    Stack<Integer> pilaBreak = new Stack<Integer>();
    HashMap<String,Integer> pilaBreakEtiquetado = new HashMap<String,Integer>();
    boolean generarCodigo = true;
    
    ArrayList<String> PolacaWhen = new ArrayList<String>();
    
    // op1 op2 + op1 op2 + op1 op2 + op1 op2 + op1 op2 + = op1 op2 +op1 op2 +op1 op2 +op1 op2 +
    //op1 < op2   when(x < 2)
    
    private boolean esComparador(String comp){
        return  comp.equals("=") ||
                comp.equals("<") ||
                comp.equals(">") ||
                comp.equals("=!")||
                comp.equals("<=")||
                comp.equals(">=");
    }
    
    private Integer resultadoOperacion(Integer op1, String operador, Integer op2){
        switch (operador){
            case "+":
                return op1 + op2;
            case "-":
                return op1 - op2;
            case "*":
                return op1 * op2;
            case "/":
                return op1 / op2;
            case ">":
                return (op1 > op2) ? 1 : 0;
            case "<":
                return (op1 < op2) ? 1 : 0;
            case ">=":
                return (op1 >= op2) ? 1 : 0;
            case "<=":
                return (op1 <= op2) ? 1 : 0;
            case "=":
                return (op1 == op2) ? 1 : 0;
            case "=!":
                return (op1 != op2) ? 1 : 0;
            default:
                return -1;
        }
    }

    public boolean cumpleWhen(){
        if (!generarCodigo){
            // no evaluamos condiciones when en casos que no se generaria codigo)
            informarError("No se reviso si se cumple la condicion de when, ya que hubieron errores en el codigo");
            return false;
        }   
            
        Integer i = 0;
        String op1 = PolacaWhen.get(i++);
        String op2 = PolacaWhen.get(i++);
        while (!esComparador(op2.toString())){
            String operador = PolacaWhen.get(i++);
            op1 = resultadoOperacion(Integer.parseInt(op1),operador,Integer.parseInt(op2)).toString();
            op2 = PolacaWhen.get(i++);
        }
        Integer res1 = Integer.parseInt(op1);
        String comparador = op2.toString();
        op1 = PolacaWhen.get(i++);
        if (i < PolacaWhen.size())
            op2 = PolacaWhen.get(i++);
        while (i < PolacaWhen.size()){
            String operador = PolacaWhen.get(i++);
            op1 = resultadoOperacion(Integer.parseInt(op1),operador,Integer.parseInt(op2)).toString();
            if (i < PolacaWhen.size())
                op2 = PolacaWhen.get(i++);
        }
        Integer res2 = Integer.parseInt(op1.toString());
        return (resultadoOperacion(res1,comparador,res2) == 1);
    }
    
    // Usado para agregar a la lista de datos, cuyos parametros luego se setean en setearListaDatos
    public void agregarAListaDatos(String nombre, String tipo){
        String nombreConcat = nombre + ambitosConcatenados();
        if (!Tablas.tieneSimbolo(nombreConcat)){
            Tablas.addSimbolo(new Simbolo(nombreConcat));
            listaSetear.add(nombreConcat);
        }
        else
            informarError("La " + tipo + " " + nombreConcat + " ya fue declarada");
    }

    // Usado para setear multiples datos que comparten el tipo y el uso
    public void setearListaDatos(String tipo, String uso){ 
        Simbolo s;
        for (String nombre : listaSetear){
            s = Tablas.getSimbolo(nombre);
            s.setDatos(tipo,uso);
        }
        listaSetear.clear();
    }

    // Agrega lo encontrado en diferimiento (si tiene algo) y se "reduce" el ambito actual
    private void removerAmbito(){
        Polaca.addDefer();
        ambitos.remove(ambitos.size()-1);
    }
    
    // Informa error pasado por parametro, e impide la generacion de assembler
    private void informarError(String s){
        Mensajes.addError("(ERROR) " + s);
        generarCodigo = false;
    }


    public String ambitosConcatenados(){
        String amb = "";
        for (String s : ambitos){
            amb += "@" + s;
        }
        return amb;
    }

    public Parser(Lexico lexico){
        this.lexico = lexico;
    }

    // mostramos toda la informacion luego de recorrer todo el programa
    public void imprimirInformacion(){
        // mostramos la tabla de simbolos
        System.out.println(Tablas.imprimirTS() + "\n--- POLACA PRINCIPAL ---");
        
        // mostramos la polaca por pantalla
        String value;
        for (int i = 0; i < Polaca.getActual().size(); i++){
            value = Polaca.get(i);
            System.out.println(i + "\t" + value);
        }
        
        for (String funcion : Polaca.getPolacasFuncion().keySet()){
            System.out.println("--- POLACA FUNCION " + funcion + " ---");
            ArrayList<String> aux = Polaca.getFunc(funcion);
            for (int i = 0; i < aux.size(); i++){
                value = aux.get(i);
                System.out.println(i + "\t" + value);
            }
        }

        // mostramos los errores encontrados
        System.out.println(Mensajes.getErrores());
    }
    
    private Token generarToken(){
        Token token = new Token();
        try {
            token = lexico.generarToken();
            if (token != null){
                yylval = new ParserVal(token.getLexema());
            }
        } catch (IOException e) {
            // Error: Token inexistente
            e.printStackTrace();
        }
        return token;
    }
    
    private void generarCodigo(){
        try {
            GeneradorCodigo gc = new GeneradorCodigo("CodigosGenerados\\" + nombrePrograma + ".asm");
            if (generarCodigo)
                gc.generarCodigoAssembler();
            else
                System.out.println("No se ha generado codigo assembler por los errores previamente listados.");
        } catch (IOException e) {
          // Error generando archivo assembler
          e.printStackTrace();
        }
    }

    private int yylex() {
        Token token = generarToken();
        if (token != null)
            return token.getNumeroToken();
        imprimirInformacion();
        generarCodigo();
        return 0;
    }
    
    public void yyerror(String error) {
        System.out.println(error);
    }