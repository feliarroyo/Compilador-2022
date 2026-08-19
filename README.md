# Compilador-2022
Entrega para Diseño de Compiladores, Cursada 2022 en la carrera Ingeniería de Sistemas (UNICEN), realizada en conjunto con Lucas Mazzoni.

## Consigna

El trabajo fue separado en 4 instancias, cada una con un objetivo específico centrado en una de las etapas del compilador. Se recomienda leer las consignas e informes que se encuentran en la carpeta "Informes" del proyecto para comprender mejor sus contenidos, pero se dejan debajo resúmenes de los objetivos planteados en cada una de ellas:

### Objetivo del Trabajo Práctico Nro. 1

Desarrollar un Analizador Léxico que reconozca los siguientes tokens:

- Identificadores cuyos nombres pueden tener hasta 25 caracteres de longitud. El primer debe ser una letra, y el resto pueden ser letras, dígitos y “_”. Los identificadores con longitud mayor serán truncados y esto se informará como Warning. Las letras utilizadas en los nombres de identificador pueden ser minúsculas y/o mayúsculas.
- Constantes correspondientes al tema particular asignado a cada grupo.
  - Nota: Para aquellos tipos de datos que pueden llevar signo, la distinción del uso del símbolo „-„ como operador aritmético o signo de una constante, se postergará hasta el trabajo práctico Nro. 2.
- Operadores aritméticos: “+”, “-” , “*”, “/” agregando lo que corresponda al tema particular.
- Operador de asignación: “=:”
- Comparadores: “>=”, “<=”, “>”, “<”, “=”, “=!”
- “(”, “)”,“{”, “}”, “,” y “;”
- Cadenas de caracteres correspondientes al tema particular de cada grupo.
- Palabras reservadas (en minúsculas): if, then, else, end-if, out, fun, return, break
  - y demás símbolos / tokens indicados en los temas particulares asignados al grupo.

El Analizador Léxico debe eliminar de la entrada (reconocer, pero no informar como tokens al Analizador Sintáctico), los siguientes elementos:
- Comentarios correspondientes al tema particular de cada grupo.
- Caracteres en blanco, tabulaciones y saltos de línea, que pueden aparecer en cualquier lugar de una sentencia.

### Objetivo del Trabajo Práctico Nro. 2

Construir un Parser (Analizador Sintáctico) que invoque al Analizador Léxico creado en el Trabajo Práctico No 1, y que reconozca un lenguaje con las características asignadas. El programa deberá leer un código fuente escrito en el lenguaje descripto, y deberá generar como salida:
- Tokens detectados por el Analizador Léxico
- Estructuras sintácticas detectadas en el código fuente.
- Errores léxicos y sintácticos presentes en el código fuente, indicando: nro. de línea y descripción del error.
- Contenidos de la Tabla de símbolos

### Objetivo del Trabajo Práctico Nro. 3

Se deben incorporar al compilador, las siguientes funcionalidades:

#### Generación de código intermedio
Generación de código intermedio para las sentencias ejecutables. Es requisito para la aprobación del trabajo, que el código intermedio sea almacenado en una estructura dinámica. 

La representación para el grupo mostrado en este proyecto fue la Polaca Inversa. Se deberá generar código intermedio para todas las sentencias ejecutables, incluyendo:
- Asignaciones, Selecciones, Sentencias de control asignadas al grupo, invocaciones a funciones y Sentencias out.

#### Incorporación de información Semántica y chequeos

- Incorporación de información a la Tabla de Símbolos:
  - Tipo:
    - Para los Identificadores, se deberá registrar el tipo, a partir de las sentencias declarativas.
    - Para las constantes, se deberá registrar el tipo durante el Análisis Léxico.
  - Uso: Incorporar un atributo Uso en la Tabla de Símbolos, indicando el uso del identificador en el programa (variable, nombre de función, nombre de parámetro, etc.).
  - Otros Atributos: Se podrán Incorporar atributos adicionales a las entradas de la Tabla de Símbolos, de acuerdo a los temas particulares asignados

- Chequeos Semánticos: En esta etapa, se deberán efectuar los siguientes chequeos semánticos, informando errores cuando corresponda
  - Se deberán detectar, informando como error:
    - Variables no declaradas (según reglas de alcance del lenguaje).
    - Variables redeclaradas (según reglas de alcance del lenguaje).
    - funciones no declaradas (según reglas de alcance del lenguaje).
    - funciones redeclaradas (según reglas de alcance del lenguaje).
    - Toda otra situación que no cumpla con las siguientes reglas:
  - Reglas de alcance:
    - Cada variable o función será visible dentro del ámbito en el que fue declarada/o y por los ámbitos enidoss contenidos en el ámbito de la declaración.
    - Cada variable, o función será visible a partir de su declaración, con la restricción indicada en el ítem anterior.
    - Se permiten variables con el mismo nombre, siempre que sean declaradas en diferentes ámbitos.
    - Se permiten funciones con el mismo nombre, siempre que sean declarados en diferentes ámbitos.
    - Se permiten etiquetas con el mismo nombre, siempre que sean declaradas en diferentes ámbitos.
    - No se permiten variables, funciones y etiquetas con el mismo nombre dentro de un mismo ámbito.
  - Chequeo de compatibilidad de tipos:
    - Temas 21 y 22: Sólo se permitirán operaciones con operandos de distinto tipo, si se efectúa la conversión que corresponda (implícita o explícita según asignación al grupo).
    - Tema 23: Sólo se podrá efectuar una operación (asignación, expresión aritmética, comparación, etc.) entre operandos del mismo tipo. Otro caso debe ser informado como error.
Nota:
 Para Tercetos y Árbol Sintáctico, este chequeo se debe efectuar durante la generación de código intermedio
 Para Polaca Inversa, el chequeo de compatibilidad de tipos se debe efectuar en la última etapa (TP 4)
- Chequeos de tipo y número de parámetros en invocaciones a funciones
  - El número de los parámetros reales en una invocación a una función, deben coincidir con el número de los parámetros declarados para la función.
  - Para el tipo de los parámetros, se aplicará el chequeo de compatibilidad, indicado en el ítem anterior.
  - Otros chequeos relacionados con los temas particulares asignados.

#### Asociación de cada variable con el ámbito al que pertenece:
Para identificar las variables y funciones con el ámbito al que pertenecen, se utilizará "name mangling". Es decir, el nombre de una variable llevará, a continuación de su nombre original, la identificación del ámbito al que pertenece.

#### Salida del compilador

1) Código intermedio, de alguna forma que permita visualizarlo claramente. Para Polaca Inversa, mostrar la dirección (número) de cada elemento, de modo que sea posible hacer un seguimiento del código generado.

Polaca Inversa:
10 <
11 a
12 b
13 18
14 BF
15 c
16 10
17 =
18 ...

2) Si bien el código intermedio debe contener referencias a la Tabla de Símbolos, en la visualización del código se deberán mostrar los nombres de los símbolos (identificadores, constantes, cadenas de caracteres) correspondientes.

3) Los errores generados en cada una de las etapas (Análisis Léxico, Sintáctico y durante la Generación de Código Intermedio) se deberán mostrar todos juntos, indicando la descripción de cada error y la línea en la que fue detectado.

4) Contenido de la Tabla de Símbolos.

### Objetivo del Trabajo Práctico Nro. 4

Generar código Assembler, a partir del código intermedio generado en el Trabajo Práctico No 3. El mecanismo para generar código será el de variables auxiliares. 

El código Assembler generado debe poder ser ensamblado y ejecutado sin errores.

Los grupos podrán optar entre la generación de:
- Assembler para Pentium de 32 bits. El ensamblador a utilizar se puede descargar desde la sección Herramientas del Aula Virtual.
  - Para las operaciones entre datos de tipo entero se deberá generar código que utilice los registros del procesador (EAX, EBX, ECX Y EDX o AX, BX, CX y DX.
  - Para las operaciones entre datos de punto flotante se deberá utilizar el co-procesador 80X87.
- WebAssembly. https://webassembly.org/

#### Controles en Tiempo de Ejecución
Incorporar los chequeos en tiempo de ejecución que correspondan al tema particular asignado al grupo. Cada grupo deberá efectuar los chequeos indicados para situaciones de error que pueden producirse en tiempo de ejecución. El código generado por el compilador deberá, cada vez que se produzca la situación de error correspondiente, emitir un mensaje de error, y finalizar la ejecución.

#### Salidas del compilador

1) Los errores generados en tiempo de compilación (Errores Léxicos, Sintácticos y Semánticos) se deberán mostrar todos juntos, indicando la descripción de cada error y la línea en la que fue detectado.
2) Representación intermedia, según indicaciones del Trabajo Práctico 3.
3) Contenidos de la Tabla de Símbolos.
4) Archivo conteniendo el código Assembler.
  - Nota: No se deberán mostrar los tokens ni las estructuras sintácticas que se pidieron como salida de los Trabajos Prácticos 1 y 2, a menos que exista una reentrega pendiente que así lo requiera.
