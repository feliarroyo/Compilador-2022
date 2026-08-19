//### This file created by BYACC 1.8(/Java extension  1.15)
//### Java capabilities added 7 Jan 97, Bob Jamison
//### Updated : 27 Nov 97  -- Bob Jamison, Joe Nieten
//###           01 Jan 98  -- Bob Jamison -- fixed generic semantic constructor
//###           01 Jun 99  -- Bob Jamison -- added Runnable support
//###           06 Aug 00  -- Bob Jamison -- made state variables class-global
//###           03 Jan 01  -- Bob Jamison -- improved flags, tracing
//###           16 May 01  -- Bob Jamison -- added custom stack sizing
//###           04 Mar 02  -- Yuval Oren  -- improved java performance, added options
//###           14 Mar 02  -- Tomas Hurka -- -d support, static initializer workaround
//### Please send bug reports to tom@hukatronic.cz
//### static char yysccsid[] = "@(#)yaccpar	1.8 (Berkeley) 01/20/90";






//#line 2 "gramatica.y"
    import Componentes.*;
    import java.io.IOException;
    import java.util.ArrayList;
    import java.util.HashMap;
    import java.util.LinkedList;
    import java.util.Stack;
//#line 24 "Parser.java"




public class Parser
{

boolean yydebug;        //do I want debug output?
int yynerrs;            //number of errors so far
int yyerrflag;          //was there an error?
int yychar;             //the current working character

//########## MESSAGES ##########
//###############################################################
// method: debug
//###############################################################
void debug(String msg)
{
  if (yydebug)
    System.out.println(msg);
}

//########## STATE STACK ##########
final static int YYSTACKSIZE = 500;  //maximum stack size
int statestk[] = new int[YYSTACKSIZE]; //state stack
int stateptr;
int stateptrmax;                     //highest index of stackptr
int statemax;                        //state when highest index reached
//###############################################################
// methods: state stack push,pop,drop,peek
//###############################################################
final void state_push(int state)
{
  try {
		stateptr++;
		statestk[stateptr]=state;
	 }
	 catch (ArrayIndexOutOfBoundsException e) {
     int oldsize = statestk.length;
     int newsize = oldsize * 2;
     int[] newstack = new int[newsize];
     System.arraycopy(statestk,0,newstack,0,oldsize);
     statestk = newstack;
     statestk[stateptr]=state;
  }
}
final int state_pop()
{
  return statestk[stateptr--];
}
final void state_drop(int cnt)
{
  stateptr -= cnt; 
}
final int state_peek(int relative)
{
  return statestk[stateptr-relative];
}
//###############################################################
// method: init_stacks : allocate and prepare stacks
//###############################################################
final boolean init_stacks()
{
  stateptr = -1;
  val_init();
  return true;
}
//###############################################################
// method: dump_stacks : show n levels of the stacks
//###############################################################
void dump_stacks(int count)
{
int i;
  System.out.println("=index==state====value=     s:"+stateptr+"  v:"+valptr);
  for (i=0;i<count;i++)
    System.out.println(" "+i+"    "+statestk[i]+"      "+valstk[i]);
  System.out.println("======================");
}


//########## SEMANTIC VALUES ##########
//public class ParserVal is defined in ParserVal.java


String   yytext;//user variable to return contextual strings
ParserVal yyval; //used to return semantic vals from action routines
ParserVal yylval;//the 'lval' (result) I got from yylex()
ParserVal valstk[];
int valptr;
//###############################################################
// methods: value stack push,pop,drop,peek.
//###############################################################
void val_init()
{
  valstk=new ParserVal[YYSTACKSIZE];
  yyval=new ParserVal();
  yylval=new ParserVal();
  valptr=-1;
}
void val_push(ParserVal val)
{
  if (valptr>=YYSTACKSIZE)
    return;
  valstk[++valptr]=val;
}
ParserVal val_pop()
{
  if (valptr<0)
    return new ParserVal();
  return valstk[valptr--];
}
void val_drop(int cnt)
{
int ptr;
  ptr=valptr-cnt;
  if (ptr<0)
    return;
  valptr = ptr;
}
ParserVal val_peek(int relative)
{
int ptr;
  ptr=valptr-relative;
  if (ptr<0)
    return new ParserVal();
  return valstk[ptr];
}
final ParserVal dup_yyval(ParserVal val)
{
  ParserVal dup = new ParserVal();
  dup.ival = val.ival;
  dup.dval = val.dval;
  dup.sval = val.sval;
  dup.obj = val.obj;
  return dup;
}
//#### end semantic value section ####
public final static short ID=257;
public final static short CTE_UI32=258;
public final static short CTE_F64=259;
public final static short CADENA=260;
public final static short COMP_MAYOR_IGUAL=261;
public final static short COMP_MENOR_IGUAL=262;
public final static short ASIGN=263;
public final static short COMP_DISTINTO=264;
public final static short IF=265;
public final static short THEN=266;
public final static short ELSE=267;
public final static short END_IF=268;
public final static short OUT=269;
public final static short FUN=270;
public final static short RETURN=271;
public final static short BREAK=272;
public final static short WHEN=273;
public final static short FOR=274;
public final static short UI32=275;
public final static short F64=276;
public final static short CONST=277;
public final static short DEFER=278;
public final static short YYERRCODE=256;
final static short yylhs[] = {                           -1,
    0,    1,    1,    2,    4,    4,    6,    6,    9,    9,
    7,    7,    7,   11,   14,   14,   14,   15,   16,   13,
   13,   13,   10,   10,   17,   19,   19,   18,   18,   18,
   23,   22,   22,    8,    8,    8,    8,    8,    8,   25,
   25,   31,   24,   24,   24,   32,   32,   32,   33,   33,
   33,   33,   33,   34,   34,   35,   35,   35,   27,   27,
   27,   27,   27,   27,   27,   27,   37,   39,   40,   41,
   28,   28,   36,   36,   42,   42,   42,   42,   42,   42,
   42,   38,   38,   43,   43,   26,   26,   26,   26,   26,
   12,   44,   44,   44,   45,   29,   29,   29,   29,   29,
   29,   46,   46,   47,   49,   48,   48,   21,   20,    3,
    3,    5,    5,   30,   30,   30,
};
final static short yylen[] = {                            2,
    2,    1,    1,    3,    2,    1,    1,    1,    1,    1,
    1,    1,    1,    2,    2,    3,    2,    1,    1,    1,
    1,    1,    7,    7,    3,    2,    1,    2,    4,    3,
    2,    5,    3,    1,    1,    1,    1,    1,    1,    4,
    5,    1,    1,    3,    3,    3,    3,    1,    1,    1,
    1,    2,    1,    3,    3,    2,    4,    3,    8,    6,
    7,    5,    9,    7,    8,    6,    1,    1,    1,    1,
    5,    6,    5,    3,    1,    1,    1,    1,    1,    1,
    1,    1,    3,    1,    2,    5,    6,    3,    4,    7,
    2,    2,    3,    2,    3,    3,    5,    4,    6,    4,
    5,    8,    7,    3,    1,    1,    1,    1,    1,    1,
    1,    1,    1,    2,    4,    3,
};
final static short yydefred[] = {                         0,
    3,    2,    0,    0,  111,  110,    1,    0,   22,    0,
    0,    0,    0,    0,   70,    0,   20,   21,    0,   42,
    0,    6,    7,    8,   11,   12,   13,    0,    0,   34,
   35,   36,   37,   38,   39,    0,    0,    0,    0,    0,
    0,    0,   50,   51,    0,  108,    0,    0,    0,   48,
   53,    0,    0,    0,   10,    0,    9,    0,  114,    0,
    0,   91,    0,    0,  112,    4,    5,   18,   14,    0,
  109,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,   82,    0,    0,    0,    0,    0,   52,    0,
   81,   76,   77,   75,    0,    0,   78,   79,   80,    0,
    0,    0,   67,    0,    0,    0,    0,   25,  116,    0,
    0,    0,    0,    0,   19,   92,    0,   94,   15,   17,
    0,   31,    0,    0,    0,   28,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,   96,   40,    0,
  100,   55,    0,   54,    0,    0,    0,    0,   46,   47,
    0,   68,   69,    0,    0,    0,    0,  115,  105,    0,
    0,    0,   95,   93,   16,    0,    0,    0,   30,    0,
    0,    0,    0,    0,    0,    0,   98,    0,   85,  113,
   83,   97,   56,    0,    0,    0,    0,    0,    0,   62,
   86,    0,    0,    0,    0,    0,   29,   41,    0,  101,
    0,    0,    0,    0,    0,   71,    0,   58,   73,    0,
   60,    0,    0,    0,  106,  107,    0,    0,    0,    0,
    0,   27,    0,   99,    0,    0,    0,   66,   87,   72,
   57,    0,   61,   90,  103,    0,    0,    0,   26,   23,
   24,    0,   64,    0,   59,  102,    0,   33,    0,   65,
    0,   63,   32,
};
final static short yydgoto[] = {                          3,
    4,    7,   82,   21,   66,  220,   23,   83,   59,   25,
   26,   27,   28,   69,   70,  117,   29,   73,  221,   74,
   47,  222,   75,   48,   30,   31,   32,   33,   34,   35,
   36,   49,   50,   51,  144,   52,  104,   84,  154,  155,
   37,  100,  137,   62,   63,   38,  160,  217,  161,
};
final static short yysindex[] = {                      -126,
    0,    0,    0, -105,    0,    0,    0,  325,    0,  -58,
    5,   23, -205,  -45,    0,   23,    0,    0, -190,    0,
  153,    0,    0,    0,    0,    0,    0, -151,   17,    0,
    0,    0,    0,    0,    0, -111,    5,  -79,   28, -163,
  -79,   23,    0,    0, -141,    0,   28,   53,   55,    0,
    0,  256,  -24,   23,    0,  -52,    0, -134,    0, -177,
 -129,    0,  -19,    0,    0,    0,    0,    0,    0,   -2,
    0,  -93,   84,  107,   -6,  -42,    5,   23,    5,  -79,
 -121,  134,    0,  -52,  -28,  -79,  -52,  -12,    0,   53,
    0,    0,    0,    0,   28,   28,    0,    0,    0,   28,
   28,   28,    0,  -79, -115,  125,  -88,    0,    0,  -52,
  -92,  -87,  -85,  -84,    0,    0, -190,    0,    0,    0,
 -151,    0, -147, -147, -147,    0,  125,   28, -163,  -79,
  256,  -80,  -90,  -52, -105,  134, -101,    0,    0,  -52,
    0,    0,   63,    0,   28,   55,   55,   74,    0,    0,
 -115,    0,    0,  -79,  -52,  -52,  139,    0,    0,  -52,
   87,  -75,    0,    0,    0, -105, -105,  125,    0,  -28,
  -79,  -52,  -79, -115,  125, -105,    0,  -52,    0,    0,
    0,    0,    0,   28,  142,   98,  -79,  -52,  -76,    0,
    0,  125,  -34,   28,  302,  302,    0,    0,  -52,    0,
 -115,  -79,  -52,  -52,  -52,    0,  143,    0,    0,  -76,
    0,  -52,  -52,  125,    0,    0,  -69,   74,    5,  302,
 -101,    0, -101,    0,  -79,  -52,  -76,    0,    0,    0,
    0,  -52,    0,    0,    0,  125,   28,  -28,    0,    0,
    0,  -76,    0,  -52,    0,    0,   98,    0,  -52,    0,
  -52,    0,    0,
};
final static short yyrindex[] = {                         0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,  -39,    0,    0,    0,    0,    0,    0,  -13,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    1,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,   62,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,  -99,    0,    0,    0,    0,
    0,    0,    0,    0,    0,   10,   33,  279,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,   85,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,  -47,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,
};
final static short yygindex[] = {                         0,
    0,  -60,   15,    0,  -83,   58,    0,  283,  311,    0,
    0,    0,   12,  -33,    0,  -11,    0,    0,  -96,   -7,
   49,    0,  -48,  269,  136,    0,    0,    0,    0,    0,
  137,   64,   24,    0,    0,    6,   67,  331, -112,  231,
  164,  -56,   65,  -27,    0,   46,    0,    0,    0,
};
final static int YYTABLESIZE=603;
static short yytable[];
static { yytable();}
static void yytable(){
yytable = new short[]{                         40,
  113,   49,   49,   49,   49,   49,   57,   49,  215,  107,
  216,  104,   58,   57,   95,  129,   96,    6,    8,   49,
   49,   49,   49,   65,  115,   84,  127,   43,   71,   43,
   57,   43,   45,  145,   71,  118,  120,  115,  187,   57,
   72,  115,   81,    6,   46,   43,   43,   43,   43,   45,
   44,   54,   44,  181,   44,   41,   57,   71,  121,  113,
   53,  202,   46,  125,   60,   22,   61,  126,   44,   44,
   44,   44,   45,   45,  178,   45,  168,   45,   67,  111,
  142,   80,  131,   49,  133,   86,   72,  165,  225,  164,
   88,   45,   45,   45,   45,   95,  101,   96,  156,  223,
   20,  102,  108,  183,  194,   68,  115,   45,    9,   43,
   16,  143,   97,   99,   98,  205,   95,   89,   96,  169,
   88,  130,  110,  239,  149,  150,  132,   17,   18,    1,
    2,  184,   44,  114,  166,  167,   72,  240,   71,  241,
   95,  123,   96,   89,  135,   76,   97,   99,   98,    8,
    5,  152,  153,   77,  180,   45,   84,   78,  146,  147,
  197,   15,   16,  122,  124,   71,  185,  204,  157,  159,
   39,  162,  192,  163,  171,  176,    5,   10,  209,  175,
  195,  196,  208,  231,  213,   11,   88,  128,  236,   12,
    8,  153,   14,   15,   16,  112,  113,  173,   20,   79,
  179,    0,    0,   55,   39,    0,  235,  207,  104,   89,
   55,   56,    0,    0,    0,   16,   49,   49,   49,   49,
  128,   49,   49,  214,   49,   49,   49,   55,  246,   49,
    0,   16,   49,   49,   49,  106,   55,   61,   49,  251,
    0,    0,   43,   43,   42,   43,   44,   43,   43,    9,
   43,   43,   43,   55,   68,   43,  113,   22,   43,   43,
   43,   42,   43,   44,   43,   44,   44,  237,   17,   18,
   44,   44,    9,   44,   44,   44,    0,   65,   44,    0,
    0,   44,   44,   44,   42,   43,   44,   44,   45,   45,
   24,   17,   18,   45,   45,    0,   45,   45,   45,    0,
    0,   45,    0,   24,   45,   45,   45,   85,   91,    0,
   45,    0,    0,   92,   93,   90,   94,   88,   88,   42,
   43,   44,    0,    0,    0,    0,   88,    0,   88,   88,
   88,   88,   88,   88,   88,   88,   88,   88,   88,   88,
   89,   89,   91,    0,    0,    0,    0,   92,   93,   89,
   94,   89,   89,   89,   89,   89,   89,   89,   89,   89,
   89,   89,   89,    0,  136,    0,  109,    0,  148,    0,
    0,   87,    0,  116,    0,    0,    0,    0,    6,    0,
  119,  188,  105,    0,    0,    0,    0,    0,    0,    0,
   10,    0,    0,    0,  138,  139,  170,  141,   11,    0,
    0,   74,   12,    0,  203,   14,   15,   16,   64,   10,
  134,   20,    0,  186,    0,    0,  140,   11,  136,  212,
  158,   12,   13,    0,   14,   15,   16,   17,   18,   19,
   20,  226,    0,    0,  151,    0,    0,    0,    0,    0,
  232,    0,    0,    0,  177,    0,    0,    0,    0,    0,
  182,    0,    0,    0,    0,    0,    0,  244,    0,    0,
  172,  174,  218,    0,    0,  190,  191,    0,    0,    0,
  193,    0,  249,    0,    0,    0,    0,   24,   24,    0,
  198,    0,  200,    0,  189,    0,    0,  238,  206,    0,
    0,    0,    0,    0,    0,    0,    0,    0,  211,    0,
    0,  199,   24,  201,    0,  247,    0,    0,    0,  224,
    0,    5,   10,  228,  229,  230,    0,  210,    0,    0,
   11,  103,  233,  234,   12,    0,    0,   14,   15,   16,
    0,    0,  227,   20,   74,   74,  243,    0,    0,    0,
    0,    0,  245,   74,   74,    0,    0,   74,  248,    0,
   74,   74,   74,    0,  250,  242,   74,    9,   10,  252,
    0,  253,    0,    0,    0,    0,   11,    0,    0,    0,
   12,   13,  219,   14,   15,   16,   17,   18,   19,   20,
    9,   10,    0,    0,    0,    0,    0,    0,    0,   11,
    0,    0,    0,   12,   13,    0,   14,   15,   16,   17,
   18,   19,   20,
};
}
static short yycheck[];
static { yycheck(); }
static void yycheck() {
yycheck = new short[] {                         58,
    0,   41,   42,   43,   44,   45,   59,   47,   43,   34,
   45,   59,   58,   59,   43,   58,   45,  123,    4,   59,
   60,   61,   62,  125,   44,  125,   75,   41,   41,   43,
   59,   45,   45,   90,   41,   63,   70,   44,  151,   59,
   29,   44,   37,  123,   40,   59,   60,   61,   62,   45,
   41,  257,   43,  137,   45,   10,   59,   41,   70,   59,
   12,  174,   40,   75,   16,    8,  257,   75,   59,   60,
   61,   62,   45,   41,  135,   43,  125,   45,   21,  257,
   88,   36,   77,  123,   79,   40,   75,  121,  201,  117,
   42,   59,   60,   61,   62,   43,   42,   45,  106,  196,
  278,   47,   54,   41,  161,  257,   44,   45,  256,  123,
  274,   88,   60,   61,   62,  176,   43,  259,   45,  127,
   59,   76,  257,  220,  101,  102,   78,  275,  276,  256,
  257,  143,  123,  263,  123,  124,  125,  221,   41,  223,
   43,   58,   45,   59,  266,  257,   60,   61,   62,  135,
  256,  267,  268,  265,  256,  123,  256,  269,   95,   96,
  168,  273,  274,  257,   58,   41,  143,  175,  257,  257,
  263,  257,   34,  258,  129,  266,  256,  257,  186,  260,
  166,  167,   41,   41,  192,  265,  125,  263,  258,  269,
  176,  268,  272,  273,  274,   60,   60,  131,  278,   36,
  136,   -1,   -1,  256,  263,   -1,  214,  184,  256,  125,
  256,  257,   -1,   -1,   -1,  274,  256,  257,  258,  259,
  263,  261,  262,  258,  264,  265,  266,  256,  236,  269,
   -1,  274,  272,  273,  274,  260,  256,  257,  278,  247,
   -1,   -1,  256,  257,  257,  258,  259,  261,  262,  256,
  264,  265,  266,  256,  257,  269,  256,  257,  272,  273,
  274,  257,  258,  259,  278,  256,  257,  219,  275,  276,
  261,  262,  256,  264,  265,  266,   -1,  125,  269,   -1,
   -1,  272,  273,  274,  257,  258,  259,  278,  256,  257,
    8,  275,  276,  261,  262,   -1,  264,  265,  266,   -1,
   -1,  269,   -1,   21,  272,  273,  274,   39,  256,   -1,
  278,   -1,   -1,  261,  262,   47,  264,  256,  257,  257,
  258,  259,   -1,   -1,   -1,   -1,  265,   -1,  267,  268,
  269,  270,  271,  272,  273,  274,  275,  276,  277,  278,
  256,  257,  256,   -1,   -1,   -1,   -1,  261,  262,  265,
  264,  267,  268,  269,  270,  271,  272,  273,  274,  275,
  276,  277,  278,   -1,   82,   -1,   56,   -1,  100,   -1,
   -1,   41,   -1,   63,   -1,   -1,   -1,   -1,  123,   -1,
   70,  151,   52,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
  257,   -1,   -1,   -1,   84,   85,  128,   87,  265,   -1,
   -1,  123,  269,   -1,  174,  272,  273,  274,  256,  257,
   80,  278,   -1,  145,   -1,   -1,   86,  265,  136,  189,
  110,  269,  270,   -1,  272,  273,  274,  275,  276,  277,
  278,  201,   -1,   -1,  104,   -1,   -1,   -1,   -1,   -1,
  210,   -1,   -1,   -1,  134,   -1,   -1,   -1,   -1,   -1,
  140,   -1,   -1,   -1,   -1,   -1,   -1,  227,   -1,   -1,
  130,  131,  194,   -1,   -1,  155,  156,   -1,   -1,   -1,
  160,   -1,  242,   -1,   -1,   -1,   -1,  195,  196,   -1,
  170,   -1,  172,   -1,  154,   -1,   -1,  219,  178,   -1,
   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,  188,   -1,
   -1,  171,  220,  173,   -1,  237,   -1,   -1,   -1,  199,
   -1,  256,  257,  203,  204,  205,   -1,  187,   -1,   -1,
  265,  266,  212,  213,  269,   -1,   -1,  272,  273,  274,
   -1,   -1,  202,  278,  256,  257,  226,   -1,   -1,   -1,
   -1,   -1,  232,  265,  266,   -1,   -1,  269,  238,   -1,
  272,  273,  274,   -1,  244,  225,  278,  256,  257,  249,
   -1,  251,   -1,   -1,   -1,   -1,  265,   -1,   -1,   -1,
  269,  270,  271,  272,  273,  274,  275,  276,  277,  278,
  256,  257,   -1,   -1,   -1,   -1,   -1,   -1,   -1,  265,
   -1,   -1,   -1,  269,  270,   -1,  272,  273,  274,  275,
  276,  277,  278,
};
}
final static short YYFINAL=3;
final static short YYMAXTOKEN=278;
final static String yyname[] = {
"end-of-file",null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,"'\"'",null,null,null,null,null,"'('","')'","'*'","'+'",
"','","'-'",null,"'/'",null,null,null,null,null,null,null,null,null,null,"':'",
"';'","'<'","'='","'>'",null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,"'{'",null,"'}'",null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,"ID","CTE_UI32","CTE_F64","CADENA",
"COMP_MAYOR_IGUAL","COMP_MENOR_IGUAL","ASIGN","COMP_DISTINTO","IF","THEN",
"ELSE","END_IF","OUT","FUN","RETURN","BREAK","WHEN","FOR","UI32","F64","CONST",
"DEFER",
};
final static String yyrule[] = {
"$accept : programa",
"programa : nombreProg bloqSent",
"nombreProg : ID",
"nombreProg : error",
"bloqSent : llaveInic conjSent llaveFin",
"conjSent : conjSent sentencia",
"conjSent : sentencia",
"sentencia : sentenciaDeclarativa",
"sentencia : sentenciaEjecutable",
"finSentencia : ';'",
"finSentencia : error",
"sentenciaDeclarativa : declFunc",
"sentenciaDeclarativa : declDato",
"sentenciaDeclarativa : clausulaCompilacion",
"declDato : tipo listaVariables",
"listaVariables : nombreVariable finSentencia",
"listaVariables : nombreVariable coma listaVariables",
"listaVariables : nombreVariable listaVariables",
"nombreVariable : ID",
"coma : ','",
"tipo : UI32",
"tipo : F64",
"tipo : error",
"declFunc : encabFunc listaParam ':' tipo llaveInic cuerpoFunc llaveFin",
"declFunc : encabFunc parentFin ':' tipo llaveInic cuerpoFunc llaveFin",
"encabFunc : FUN ID parentInic",
"cuerpoFunc : sentencia cuerpoFunc",
"cuerpoFunc : sentenciaRetorno",
"listaParam : parametroFuncion parentFin",
"listaParam : parametroFuncion coma parametroFuncion parentFin",
"listaParam : parametroFuncion parametroFuncion parentFin",
"parametroFuncion : tipo ID",
"sentenciaRetorno : RETURN parentInic expresion parentFin finSentencia",
"sentenciaRetorno : RETURN expresion finSentencia",
"sentenciaEjecutable : asignacion",
"sentenciaEjecutable : mensajePorPantalla",
"sentenciaEjecutable : clausulaSeleccion",
"sentenciaEjecutable : clausulaWhen",
"sentenciaEjecutable : sentenciaControl",
"sentenciaEjecutable : sentenciaBreak",
"asignacion : ID ASIGN expresion finSentencia",
"asignacion : tokenDefer ID ASIGN expresion finSentencia",
"tokenDefer : DEFER",
"expresion : termino",
"expresion : expresion '+' termino",
"expresion : expresion '-' termino",
"termino : termino '*' factor",
"termino : termino '/' factor",
"termino : factor",
"factor : ID",
"factor : CTE_UI32",
"factor : CTE_F64",
"factor : '-' CTE_F64",
"factor : invocFuncion",
"invocFuncion : ID parentInic listaParamReales",
"invocFuncion : ID parentInic parentFin",
"listaParamReales : factor ')'",
"listaParamReales : factor coma factor ')'",
"listaParamReales : factor factor ')'",
"clausulaSeleccion : IF condicion tokenTHEN bloqSentEjecutables tokenELSE bloqSentEjecutables tokenENDIF finSentencia",
"clausulaSeleccion : IF condicion tokenTHEN bloqSentEjecutables tokenENDIF finSentencia",
"clausulaSeleccion : IF condicion bloqSentEjecutables tokenELSE bloqSentEjecutables tokenENDIF finSentencia",
"clausulaSeleccion : IF condicion bloqSentEjecutables tokenENDIF finSentencia",
"clausulaSeleccion : tokenDefer IF condicion tokenTHEN bloqSentEjecutables tokenELSE bloqSentEjecutables tokenENDIF finSentencia",
"clausulaSeleccion : tokenDefer IF condicion tokenTHEN bloqSentEjecutables tokenENDIF finSentencia",
"clausulaSeleccion : tokenDefer IF condicion bloqSentEjecutables tokenELSE bloqSentEjecutables tokenENDIF finSentencia",
"clausulaSeleccion : tokenDefer IF condicion bloqSentEjecutables tokenENDIF finSentencia",
"tokenTHEN : THEN",
"tokenELSE : ELSE",
"tokenENDIF : END_IF",
"tokenWHEN : WHEN",
"clausulaWhen : tokenWHEN condicion THEN bloqSent finSentencia",
"clausulaWhen : tokenDefer tokenWHEN condicion THEN bloqSent finSentencia",
"condicion : parentInic expresion comparador expresion parentFin",
"condicion : expresion comparador expresion",
"comparador : COMP_DISTINTO",
"comparador : COMP_MAYOR_IGUAL",
"comparador : COMP_MENOR_IGUAL",
"comparador : '<'",
"comparador : '>'",
"comparador : '='",
"comparador : error",
"bloqSentEjecutables : sentenciaEjecutable",
"bloqSentEjecutables : llaveInic conjSentEjecutables llaveFin",
"conjSentEjecutables : sentenciaEjecutable",
"conjSentEjecutables : sentenciaEjecutable conjSentEjecutables",
"mensajePorPantalla : OUT parentInic CADENA parentFin finSentencia",
"mensajePorPantalla : tokenDefer OUT parentInic CADENA parentFin finSentencia",
"mensajePorPantalla : OUT parentInic CADENA",
"mensajePorPantalla : tokenDefer OUT parentInic CADENA",
"mensajePorPantalla : OUT parentInic '\"' ID '\"' parentFin finSentencia",
"clausulaCompilacion : CONST listaConstantes",
"listaConstantes : declConst finSentencia",
"listaConstantes : declConst coma listaConstantes",
"listaConstantes : declConst listaConstantes",
"declConst : ID ASIGN CTE_UI32",
"sentenciaControl : encabControl bloqSentEjecutables finSentencia",
"sentenciaControl : ID ':' encabControl bloqSentEjecutables finSentencia",
"sentenciaControl : tokenDefer encabControl bloqSentEjecutables finSentencia",
"sentenciaControl : tokenDefer ID ':' encabControl bloqSentEjecutables finSentencia",
"sentenciaControl : ID encabControl bloqSentEjecutables finSentencia",
"sentenciaControl : tokenDefer ID encabControl bloqSentEjecutables finSentencia",
"encabControl : FOR parentInic asignacion condicionFor finSentencia sumaResta CTE_UI32 parentFin",
"encabControl : FOR parentInic asignacion condicionFor finSentencia CTE_UI32 parentFin",
"condicionFor : tokenID comparador expresion",
"tokenID : ID",
"sumaResta : '+'",
"sumaResta : '-'",
"parentInic : '('",
"parentFin : ')'",
"llaveInic : '{'",
"llaveInic : error",
"llaveFin : '}'",
"llaveFin : error",
"sentenciaBreak : BREAK finSentencia",
"sentenciaBreak : BREAK ':' ID finSentencia",
"sentenciaBreak : BREAK ID finSentencia",
};

//#line 647 "gramatica.y"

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
//#line 718 "Parser.java"
//###############################################################
// method: yylexdebug : check lexer state
//###############################################################
void yylexdebug(int state,int ch)
{
String s=null;
  if (ch < 0) ch=0;
  if (ch <= YYMAXTOKEN) //check index bounds
     s = yyname[ch];    //now get it
  if (s==null)
    s = "illegal-symbol";
  debug("state "+state+", reading "+ch+" ("+s+")");
}





//The following are now global, to aid in error reporting
int yyn;       //next next thing to do
int yym;       //
int yystate;   //current parsing state from state table
String yys;    //current token string


//###############################################################
// method: yyparse : parse input and execute indicated items
//###############################################################
int yyparse()
{
boolean doaction;
  init_stacks();
  yynerrs = 0;
  yyerrflag = 0;
  yychar = -1;          //impossible char forces a read
  yystate=0;            //initial state
  state_push(yystate);  //save it
  val_push(yylval);     //save empty value
  while (true) //until parsing is done, either correctly, or w/error
    {
    doaction=true;
    if (yydebug) debug("loop"); 
    //#### NEXT ACTION (from reduction table)
    for (yyn=yydefred[yystate];yyn==0;yyn=yydefred[yystate])
      {
      if (yydebug) debug("yyn:"+yyn+"  state:"+yystate+"  yychar:"+yychar);
      if (yychar < 0)      //we want a char?
        {
        yychar = yylex();  //get next token
        if (yydebug) debug(" next yychar:"+yychar);
        //#### ERROR CHECK ####
        if (yychar < 0)    //it it didn't work/error
          {
          yychar = 0;      //change it to default string (no -1!)
          if (yydebug)
            yylexdebug(yystate,yychar);
          }
        }//yychar<0
      yyn = yysindex[yystate];  //get amount to shift by (shift index)
      if ((yyn != 0) && (yyn += yychar) >= 0 &&
          yyn <= YYTABLESIZE && yycheck[yyn] == yychar)
        {
        if (yydebug)
          debug("state "+yystate+", shifting to state "+yytable[yyn]);
        //#### NEXT STATE ####
        yystate = yytable[yyn];//we are in a new state
        state_push(yystate);   //save it
        val_push(yylval);      //push our lval as the input for next rule
        yychar = -1;           //since we have 'eaten' a token, say we need another
        if (yyerrflag > 0)     //have we recovered an error?
           --yyerrflag;        //give ourselves credit
        doaction=false;        //but don't process yet
        break;   //quit the yyn=0 loop
        }

    yyn = yyrindex[yystate];  //reduce
    if ((yyn !=0 ) && (yyn += yychar) >= 0 &&
            yyn <= YYTABLESIZE && yycheck[yyn] == yychar)
      {   //we reduced!
      if (yydebug) debug("reduce");
      yyn = yytable[yyn];
      doaction=true; //get ready to execute
      break;         //drop down to actions
      }
    else //ERROR RECOVERY
      {
      if (yyerrflag==0)
        {
        yyerror("syntax error");
        yynerrs++;
        }
      if (yyerrflag < 3) //low error count?
        {
        yyerrflag = 3;
        while (true)   //do until break
          {
          if (stateptr<0)   //check for under & overflow here
            {
            yyerror("stack underflow. aborting...");  //note lower case 's'
            return 1;
            }
          yyn = yysindex[state_peek(0)];
          if ((yyn != 0) && (yyn += YYERRCODE) >= 0 &&
                    yyn <= YYTABLESIZE && yycheck[yyn] == YYERRCODE)
            {
            if (yydebug)
              debug("state "+state_peek(0)+", error recovery shifting to state "+yytable[yyn]+" ");
            yystate = yytable[yyn];
            state_push(yystate);
            val_push(yylval);
            doaction=false;
            break;
            }
          else
            {
            if (yydebug)
              debug("error recovery discarding state "+state_peek(0)+" ");
            if (stateptr<0)   //check for under & overflow here
              {
              yyerror("Stack underflow. aborting...");  //capital 'S'
              return 1;
              }
            state_pop();
            val_pop();
            }
          }
        }
      else            //discard this token
        {
        if (yychar == 0)
          return 1; //yyabort
        if (yydebug)
          {
          yys = null;
          if (yychar <= YYMAXTOKEN) yys = yyname[yychar];
          if (yys == null) yys = "illegal-symbol";
          debug("state "+yystate+", error recovery discards token "+yychar+" ("+yys+")");
          }
        yychar = -1;  //read another
        }
      }//end error recovery
    }//yyn=0 loop
    if (!doaction)   //any reason not to proceed?
      continue;      //skip action
    yym = yylen[yyn];          //get count of terminals on rhs
    if (yydebug)
      debug("state "+yystate+", reducing "+yym+" by rule "+yyn+" ("+yyrule[yyn]+")");
    if (yym>0)                 //if count of rhs not 'nil'
      yyval = val_peek(yym-1); //get current semantic value
    yyval = dup_yyval(yyval); //duplicate yyval if ParserVal is used as semantic value
    switch(yyn)
      {
//########## USER-SUPPLIED ACTIONS ##########
case 1:
//#line 16 "gramatica.y"
{removerAmbito();}
break;
case 2:
//#line 19 "gramatica.y"
{
                        nombrePrograma = val_peek(0).sval;
                        Tablas.addSimbolo(new Simbolo(val_peek(0).sval, "id", "nombre de programa"));
                        ambitos.add(val_peek(0).sval);
                    }
break;
case 3:
//#line 24 "gramatica.y"
{informarError("No cuenta con un nombre de programa valido");}
break;
case 10:
//#line 39 "gramatica.y"
{informarError("Falta el punto y coma");}
break;
case 14:
//#line 47 "gramatica.y"
{setearListaDatos(val_peek(1).sval, "variable");}
break;
case 17:
//#line 52 "gramatica.y"
{informarError("Falta la coma en la lista de variables");}
break;
case 18:
//#line 55 "gramatica.y"
{agregarAListaDatos(val_peek(0).sval,"variable");}
break;
case 22:
//#line 63 "gramatica.y"
{informarError("No hay definido un tipo valido");}
break;
case 23:
//#line 66 "gramatica.y"
{
                                                                            removerAmbito();
                                                                            Tablas.getSimbolo(Polaca.getNombreActual()).setTipo(val_peek(3).sval);
                                                                            Polaca.setAnterior();
                                                                        }
break;
case 24:
//#line 71 "gramatica.y"
{
                                                                            removerAmbito();
                                                                            Tablas.getSimbolo(Polaca.getNombreActual()).setTipo(val_peek(3).sval);
                                                                            Polaca.setAnterior();
                                                                        }
break;
case 25:
//#line 78 "gramatica.y"
{
                                    String nombreConcat = val_peek(1).sval + ambitosConcatenados();
                                    if (!Tablas.tieneSimbolo(nombreConcat))
                                        Tablas.addSimbolo(new Simbolo(nombreConcat, "?", "nombre de funcion"));
                                    else
                                        informarError(nombreConcat + " ya fue declarada");
                                    Polaca.setFunc(nombreConcat);
                                    ambitos.add(val_peek(1).sval);
                                }
break;
case 30:
//#line 95 "gramatica.y"
{informarError("Falta una coma entre constantes");}
break;
case 31:
//#line 98 "gramatica.y"
{
                                String nombreConcat = val_peek(0).sval + ambitosConcatenados();
                                if (!Tablas.tieneSimbolo(nombreConcat)) {
                                        Simbolo s = new Simbolo(nombreConcat, val_peek(1).sval, "nombre de parametro");
                                        Tablas.addSimbolo(s);
                                        Tablas.getSimbolo(Polaca.getNombreActual()).addParametro(s);
                                    }
                                else
                                    informarError("El parametro " + nombreConcat + " ya fue declarado");
                            }
break;
case 32:
//#line 110 "gramatica.y"
{Polaca.add("RETURN");}
break;
case 33:
//#line 111 "gramatica.y"
{
                                                        Polaca.add("RETURN");
                                                        informarError("Faltan los parentesis en el retorno");
                                                    }
break;
case 40:
//#line 125 "gramatica.y"
{
                                                    String nombreConcat = Tablas.estaDeclarada(val_peek(3).sval,ambitos);
                                                    if (nombreConcat != null) {
                                                        if (Tablas.getSimbolo(nombreConcat).getTipo().equals("etiqueta"))
                                                            informarError("No se puede asignar valores a una etiqueta");
                                                        else{
                                                            pilaAuxFor.push(nombreConcat);
                                                            Polaca.add(nombreConcat, "=:");
                                                        }
                                                    }
                                                    else
                                                        informarError(val_peek(3).sval + " no fue declarado en el ambito actual");
                                                }
break;
case 41:
//#line 138 "gramatica.y"
{
                                                                String nombreConcat = Tablas.estaDeclarada(val_peek(3).sval,ambitos);
                                                                if (nombreConcat != null) {
                                                                    if (Tablas.getSimbolo(nombreConcat).getTipo().equals("etiqueta"))
                                                                        informarError("No se puede asignar valores a una etiqueta");
                                                                    else{
                                                                        pilaAuxFor.push(nombreConcat);
                                                                        Polaca.add(nombreConcat, "=:");
                                                                    }
                                                                }
                                                                else
                                                                    informarError(val_peek(3).sval + " no fue declarado en el ambito actual");
                                                                Polaca.setDefer(false,ambitosConcatenados());
                                                            }
break;
case 42:
//#line 154 "gramatica.y"
{Polaca.setDefer(true,ambitosConcatenados());}
break;
case 44:
//#line 158 "gramatica.y"
{
                                            if (chequearConstantes)
                                                PolacaWhen.add(val_peek(1).sval);
                                            else {
                                                Polaca.add(val_peek(1).sval);
                                                operandosExpresion++;
                                            }
                                        }
break;
case 45:
//#line 166 "gramatica.y"
{
                                        if (chequearConstantes)
                                            PolacaWhen.add(val_peek(1).sval);
                                        else {
                                            Polaca.add(val_peek(1).sval);
                                            operandosExpresion++;
                                        }
                                    }
break;
case 46:
//#line 176 "gramatica.y"
{
                                    if (chequearConstantes)
                                        PolacaWhen.add(val_peek(1).sval);
                                    else {
                                        Polaca.add(val_peek(1).sval);
                                        operandosExpresion++;
                                        }
                                }
break;
case 47:
//#line 184 "gramatica.y"
{
                                    if (chequearConstantes)
                                        PolacaWhen.add(val_peek(1).sval);
                                    else {
                                        Polaca.add(val_peek(1).sval);
                                        operandosExpresion++;
                                    }
                                }
break;
case 49:
//#line 195 "gramatica.y"
{
                    String nombreConcat = Tablas.estaDeclarada(val_peek(0).sval,ambitos);
                    if ((nombreConcat != null) && (chequearConstantes)) {
                        Simbolo s = Tablas.getSimbolo(nombreConcat);
                        if (s.getTipo().equals("CONST"))
                            PolacaWhen.add(s.getValor().toString());
                        else
                            informarError(val_peek(0).sval + " no es una constante");
                    }
                    else{
                        if (nombreConcat != null){
                            Polaca.add(nombreConcat);
                            operandosExpresion++;
                        }
                        else
                            informarError(val_peek(0).sval + " no fue declarado en el ambito actual");
                    }
                }
break;
case 50:
//#line 214 "gramatica.y"
{
                        if (chequearConstantes)
                            PolacaWhen.add(val_peek(0).sval);
                        else {
                            Polaca.add(val_peek(0).sval);
                            if (!Tablas.tieneSimbolo(val_peek(0).sval)){
                                Tablas.addSimbolo(new Simbolo(val_peek(0).sval, "ui32","constante"));}
                            operandosExpresion++;
                        }
                    }
break;
case 51:
//#line 224 "gramatica.y"
{
                        if (chequearConstantes)
                            PolacaWhen.add(val_peek(0).sval);
                        else {
                            Polaca.add(val_peek(0).sval);
                            if (!Tablas.tieneSimbolo(val_peek(0).sval))
                                Tablas.addSimbolo(new Simbolo(val_peek(0).sval, "f64","constante"));
                            operandosExpresion++;
                        }
                    }
break;
case 52:
//#line 234 "gramatica.y"
{
                            String negativo = '-' + val_peek(0).sval;
                            if (!Tablas.tieneSimbolo(negativo))
                                Tablas.addSimbolo(new Simbolo(negativo, "f64","constante"));
                            if (chequearConstantes)
                                PolacaWhen.add(negativo);
                            else{
                                Polaca.add(negativo);
                                operandosExpresion++;
                            }
                        }
break;
case 54:
//#line 248 "gramatica.y"
{
                                                    if (chequearConstantes){
                                                        informarError("Una invocacion a funcion no es constante");
                                                        break;
                                                    }
                                                    String nombreConcat = Tablas.estaDeclarada(val_peek(2).sval,ambitos);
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
                                                        informarError(val_peek(2).sval + " no fue declarado en el ambito actual");
                                                        nombreConcat = val_peek(2).sval + ambitosConcatenados();
                                                        Simbolo s = new Simbolo(nombreConcat,"ui32","nombre de funcion"); /* tipo placeholder*/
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
break;
case 55:
//#line 283 "gramatica.y"
{
                                                    if (chequearConstantes){
                                                        informarError("Una invocacion a funcion no es constante");
                                                        break;
                                                    }
                                                    String nombreConcat = Tablas.estaDeclarada(val_peek(2).sval,ambitos);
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
                                                        informarError(val_peek(2).sval + " no fue declarado en el ambito actual");
                                                        nombreConcat = val_peek(2).sval + ambitosConcatenados();
                                                        Simbolo s = new Simbolo(nombreConcat,"ui32","nombre de funcion"); /* tipo placeholder*/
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
break;
case 56:
//#line 321 "gramatica.y"
{filaAuxFun.add(val_peek(1).sval);}
break;
case 57:
//#line 322 "gramatica.y"
{
                                                filaAuxFun.add(val_peek(3).sval);
                                                filaAuxFun.add(val_peek(1).sval);
                                            }
break;
case 58:
//#line 326 "gramatica.y"
{
                                        informarError("Falta una coma entre los parametros reales");
                                        filaAuxFun.add(val_peek(2).sval);
                                        filaAuxFun.add(val_peek(1).sval);
                                    }
break;
case 61:
//#line 336 "gramatica.y"
{informarError("Falta la palabra reservada THEN");}
break;
case 62:
//#line 337 "gramatica.y"
{informarError("Falta la palabra reservada THEN");}
break;
case 63:
//#line 338 "gramatica.y"
{Polaca.setDefer(false,ambitosConcatenados());}
break;
case 64:
//#line 339 "gramatica.y"
{Polaca.setDefer(false,ambitosConcatenados());}
break;
case 65:
//#line 340 "gramatica.y"
{
                                                                                                                            informarError("Falta la palabra reservada THEN");
                                                                                                                            Polaca.setDefer(false,ambitosConcatenados());
                                                                                                                        }
break;
case 66:
//#line 344 "gramatica.y"
{
                                                                                                informarError("Falta la palabra reservada THEN");
                                                                                                Polaca.setDefer(false,ambitosConcatenados());
                                                                                            }
break;
case 67:
//#line 350 "gramatica.y"
{
                        pilaBifurcacion.push(Polaca.getTamActual());
                        Polaca.add("", "[BF]");
                    }
break;
case 68:
//#line 356 "gramatica.y"
{
                        String pos = ((Integer) (Polaca.getTamActual()+2)).toString();
                        Polaca.set(pilaBifurcacion.pop(),pos);
                        pilaBifurcacion.push(Polaca.getTamActual());
                        Polaca.add("","[BI]");
                    }
break;
case 69:
//#line 364 "gramatica.y"
{
                            String pos = Polaca.getTamActual().toString();
                            Polaca.set(pilaBifurcacion.pop(),pos);
                        }
break;
case 70:
//#line 370 "gramatica.y"
{chequearConstantes = true;}
break;
case 71:
//#line 373 "gramatica.y"
{
                                                                    String polacaActual = Polaca.getNombreActual();
                                                                    if (polacaActual.contains("_basura")){
                                                                        Polaca.setAnterior();
                                                                        Polaca.deletePolaca(polacaActual);
                                                                    }
                                                                }
break;
case 72:
//#line 380 "gramatica.y"
{
                                                                            String polacaActual = Polaca.getNombreActual();
                                                                            if (polacaActual.contains("_basura")){
                                                                                Polaca.setAnterior();
                                                                                Polaca.deletePolaca(polacaActual);
                                                                            }
                                                                            Polaca.setDefer(false,ambitosConcatenados());
                                                                        }
break;
case 73:
//#line 390 "gramatica.y"
{
                                                                        if (chequearConstantes){
                                                                            if (!cumpleWhen())
                                                                                Polaca.setFunc("_basura" + ambitosConcatenados());
                                                                            PolacaWhen.clear();
                                                                        }
                                                                        else
                                                                            Polaca.add(val_peek(2).sval);
                                                                        chequearConstantes = false;
                                                                    }
break;
case 74:
//#line 400 "gramatica.y"
{
                                                    informarError("La condicion no se encuentra entre parentesis");
                                                    if (chequearConstantes){
                                                        if (!cumpleWhen())
                                                            Polaca.setFunc("_basura" + ambitosConcatenados());
                                                        PolacaWhen.clear();
                                                    }
                                                    else
                                                        Polaca.add(val_peek(0).sval);
                                                    chequearConstantes = false;
                                                }
break;
case 75:
//#line 413 "gramatica.y"
{if (chequearConstantes) PolacaWhen.add("=!");}
break;
case 76:
//#line 414 "gramatica.y"
{if (chequearConstantes) PolacaWhen.add(">=");}
break;
case 77:
//#line 415 "gramatica.y"
{if (chequearConstantes) PolacaWhen.add("<=");}
break;
case 78:
//#line 416 "gramatica.y"
{if (chequearConstantes) PolacaWhen.add("<");}
break;
case 79:
//#line 417 "gramatica.y"
{if (chequearConstantes) PolacaWhen.add(">");}
break;
case 80:
//#line 418 "gramatica.y"
{if (chequearConstantes) PolacaWhen.add("=");}
break;
case 81:
//#line 419 "gramatica.y"
{informarError("No hay comparador definido");}
break;
case 86:
//#line 430 "gramatica.y"
{Polaca.add(val_peek(2).sval, "OUT");}
break;
case 87:
//#line 431 "gramatica.y"
{
                                                                                    Polaca.add(val_peek(2).sval, "OUT");
                                                                                    Polaca.setDefer(false,ambitosConcatenados());
                                                                                }
break;
case 88:
//#line 435 "gramatica.y"
{
                                                Mensajes.addError("Falta parentesis de cierre y punto y coma (quizas no cerro la cadena?)");
                                                Polaca.add(val_peek(0).sval, "OUT");
                                            }
break;
case 89:
//#line 439 "gramatica.y"
{
                                                            Mensajes.addError("Falta parentesis de cierre y punto y coma (quizas no cerro la cadena?)");
                                                            Polaca.add(val_peek(0).sval, "OUT");
                                                            Polaca.setDefer(false,ambitosConcatenados());
                                                        }
break;
case 90:
//#line 444 "gramatica.y"
{Mensajes.addError("Se utilizaron comillas dobles en lugar de simples");}
break;
case 91:
//#line 447 "gramatica.y"
{setearListaDatos("CONST", "constante");}
break;
case 94:
//#line 452 "gramatica.y"
{Mensajes.addError("Falta la coma en la lista de constantes");}
break;
case 95:
//#line 455 "gramatica.y"
{
                                    agregarAListaDatos(val_peek(2).sval, "constante");
                                    Tablas.getSimbolo(val_peek(2).sval + ambitosConcatenados()).setValor(val_peek(0).sval);
                                }
break;
case 96:
//#line 461 "gramatica.y"
{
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
break;
case 97:
//#line 473 "gramatica.y"
{
                                                                            Polaca.addPila(pilaAsignFor);
                                                                            String sizeMas2 = ((Integer) (Polaca.getTamActual()+2)).toString();
                                                                            Polaca.set(pilaBifurcacion.pop(),sizeMas2);
                                                                            String posBif = ((Integer) (pilaBifurcacion.pop())).toString();
                                                                            Polaca.add(posBif, "[BI]");
                                                                            if (pilaBreakEtiquetado.containsKey(val_peek(4).sval))
                                                                                pilaBreak.add(pilaBreakEtiquetado.get(val_peek(4).sval));
                                                                            else
                                                                                informarError("No se utiliza la etiqueta declarada");
                                                                            if (!pilaBreak.isEmpty()){
                                                                                String size = Polaca.getTamActual().toString();
                                                                                while (!pilaBreak.isEmpty())
                                                                                    Polaca.set(pilaBreak.pop(),size);
                                                                            }
                                                                        }
break;
case 98:
//#line 489 "gramatica.y"
{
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
break;
case 99:
//#line 502 "gramatica.y"
{
                                                                                        Polaca.addPila(pilaAsignFor);
                                                                                        String sizeMas2 = ((Integer) (Polaca.getTamActual()+2)).toString();
                                                                                        Polaca.set(pilaBifurcacion.pop(),sizeMas2);
                                                                                        String posBif = ((Integer) (pilaBifurcacion.pop())).toString();
                                                                                        Polaca.add(posBif, "[BI]");
                                                                                        if (pilaBreakEtiquetado.containsKey(val_peek(4).sval))
                                                                                            pilaBreak.add(pilaBreakEtiquetado.get(val_peek(4).sval));
                                                                                        else
                                                                                            informarError("No se utiliza la etiqueta declarada");
                                                                                        if (!pilaBreak.isEmpty()){
                                                                                            String size = Polaca.getTamActual().toString();
                                                                                            while (!pilaBreak.isEmpty())
                                                                                                Polaca.set(pilaBreak.pop(),size);
                                                                                        }
                                                                                        Polaca.setDefer(false,ambitosConcatenados());
                                                                                    }
break;
case 100:
//#line 520 "gramatica.y"
{
                                                                        Mensajes.addError("Faltan los dos puntos luego de la etiqueta");
                                                                        Polaca.addPila(pilaAsignFor);
                                                                        String sizeMas2 = ((Integer) (Polaca.getTamActual()+2)).toString();
                                                                        Polaca.set(pilaBifurcacion.pop(),sizeMas2);
                                                                        String posBif = ((Integer) (pilaBifurcacion.pop())).toString();
                                                                        Polaca.add(posBif, "[BI]");
                                                                        if (pilaBreakEtiquetado.containsKey(val_peek(3).sval))
                                                                            pilaBreak.add(pilaBreakEtiquetado.get(val_peek(3).sval));
                                                                        else
                                                                            informarError("No se utiliza la etiqueta declarada");
                                                                        if (!pilaBreak.isEmpty()){
                                                                            String size = Polaca.getTamActual().toString();
                                                                            while (!pilaBreak.isEmpty())
                                                                                Polaca.set(pilaBreak.pop(),size);
                                                                        }
                                                                    }
break;
case 101:
//#line 537 "gramatica.y"
{
                                                                                    Mensajes.addError("Faltan los dos puntos luego de la etiqueta");
                                                                                    Polaca.addPila(pilaAsignFor);
                                                                                    String sizeMas2 = ((Integer) (Polaca.getTamActual()+2)).toString();
                                                                                    Polaca.set(pilaBifurcacion.pop(),sizeMas2);
                                                                                    String posBif = ((Integer) (pilaBifurcacion.pop())).toString();
                                                                                    Polaca.add(posBif, "[BI]");
                                                                                    if (pilaBreakEtiquetado.containsKey(val_peek(3).sval))
                                                                                        pilaBreak.add(pilaBreakEtiquetado.get(val_peek(3).sval));
                                                                                    else
                                                                                        informarError("No se utiliza la etiqueta declarada");
                                                                                    if (!pilaBreak.isEmpty()){
                                                                                        String size = Polaca.getTamActual().toString();
                                                                                        while (!pilaBreak.isEmpty())
                                                                                            Polaca.set(pilaBreak.pop(),size);
                                                                                    }
                                                                                    Polaca.setDefer(false,ambitosConcatenados());
                                                                                }
break;
case 102:
//#line 557 "gramatica.y"
{
                                                                                                    operandosExpresion = 0;
                                                                                                    String i = pilaAuxFor.pop();
                                                                                                    pilaAsignFor.push("=:");
                                                                                                    pilaAsignFor.push(i);
                                                                                                    pilaAsignFor.push(val_peek(2).sval);
                                                                                                    if (!Tablas.tieneSimbolo(val_peek(1).sval))
                                                                                                        Tablas.addSimbolo(new Simbolo(val_peek(1).sval,"ui32","constante"));
                                                                                                    pilaAsignFor.push(val_peek(1).sval);
                                                                                                    pilaAsignFor.push(i);
                                                                                                    pilaBifurcacion.push(Polaca.getTamActual());
                                                                                                    Polaca.add("");
                                                                                                    Polaca.add("[BF]");
                                                                                                }
break;
case 103:
//#line 571 "gramatica.y"
{
                                                                                    operandosExpresion = 0;
                                                                                    String i = pilaAuxFor.pop();
                                                                                    pilaAsignFor.push("=:");
                                                                                    pilaAsignFor.push(i);
                                                                                    pilaAsignFor.push("+");
                                                                                    if (!Tablas.tieneSimbolo(val_peek(1).sval))
                                                                                        Tablas.addSimbolo(new Simbolo(val_peek(1).sval,"ui32","constante"));
                                                                                    pilaAsignFor.push(val_peek(1).sval);
                                                                                    pilaAsignFor.push(i);
                                                                                    pilaBifurcacion.push(Polaca.getTamActual());
                                                                                    Polaca.add("");
                                                                                    Polaca.add("[BF]");
                                                                                }
break;
case 104:
//#line 587 "gramatica.y"
{
                                                pilaBifurcacion.push(Polaca.getTamActual()-operandosExpresion);
                                                Polaca.add(val_peek(1).sval);
                                            }
break;
case 105:
//#line 593 "gramatica.y"
{
                    String nombreConcat = Tablas.estaDeclarada(val_peek(0).sval,ambitos);
                    if (nombreConcat != null)
                        Polaca.add(Tablas.getSimbolo(nombreConcat).getNombre());
                    else
                        informarError(val_peek(0).sval + " no fue declarado en el ambito actual");
                }
break;
case 111:
//#line 614 "gramatica.y"
{informarError("Falta una llave de apertura");}
break;
case 113:
//#line 618 "gramatica.y"
{informarError("Falta una llave de cierre");}
break;
case 114:
//#line 621 "gramatica.y"
{
                                            pilaBreak.push(Polaca.getTamActual()); /* guardamos la posicion*/
                                            Polaca.add("", "[BI]"); /* agregamos espacio en blanco, bifurcacion incondicional*/
                                        }
break;
case 115:
//#line 625 "gramatica.y"
{
                                                String nombreConcat = val_peek(1).sval + ambitosConcatenados();
                                                if (!Tablas.tieneSimbolo(nombreConcat))
                                                    Tablas.addSimbolo(new Simbolo(nombreConcat,"id","etiqueta"));
                                                else
                                                    informarError(nombreConcat + " ya fue declarada");
                                                pilaBreakEtiquetado.put(val_peek(1).sval, Polaca.getTamActual()); /* guardamos la posicion*/
                                                Polaca.add("", "[BI]"); /* agregamos espacio en blanco, bifurcacion incondicional*/
                                            }
break;
case 116:
//#line 634 "gramatica.y"
{
                                            informarError("Falta ':' despues de BREAK");
                                            String nombreConcat = val_peek(1).sval + ambitosConcatenados();
                                            if (!Tablas.tieneSimbolo(nombreConcat))
                                                Tablas.addSimbolo(new Simbolo(nombreConcat,"id","etiqueta"));
                                            else
                                                informarError(nombreConcat + " ya fue declarada");
                                            pilaBreakEtiquetado.put(val_peek(1).sval, Polaca.getTamActual()); /* guardamos la posicion*/
                                            Polaca.add("", "[BI]"); /* agregamos espacio en blanco, bifurcacion incondicional*/
                                        }
break;
//#line 1577 "Parser.java"
//########## END OF USER-SUPPLIED ACTIONS ##########
    }//switch
    //#### Now let's reduce... ####
    if (yydebug) debug("reduce");
    state_drop(yym);             //we just reduced yylen states
    yystate = state_peek(0);     //get new state
    val_drop(yym);               //corresponding value drop
    yym = yylhs[yyn];            //select next TERMINAL(on lhs)
    if (yystate == 0 && yym == 0)//done? 'rest' state and at first TERMINAL
      {
      if (yydebug) debug("After reduction, shifting from state 0 to state "+YYFINAL+"");
      yystate = YYFINAL;         //explicitly say we're done
      state_push(YYFINAL);       //and save it
      val_push(yyval);           //also save the semantic value of parsing
      if (yychar < 0)            //we want another character?
        {
        yychar = yylex();        //get next character
        if (yychar<0) yychar=0;  //clean, if necessary
        if (yydebug)
          yylexdebug(yystate,yychar);
        }
      if (yychar == 0)          //Good exit (if lex returns 0 ;-)
         break;                 //quit the loop--all DONE
      }//if yystate
    else                        //else not done yet
      {                         //get next state and push, for next yydefred[]
      yyn = yygindex[yym];      //find out where to go
      if ((yyn != 0) && (yyn += yystate) >= 0 &&
            yyn <= YYTABLESIZE && yycheck[yyn] == yystate)
        yystate = yytable[yyn]; //get new state
      else
        yystate = yydgoto[yym]; //else go to new defred
      if (yydebug) debug("after reduction, shifting from state "+state_peek(0)+" to state "+yystate+"");
      state_push(yystate);     //going again, so push state & val...
      val_push(yyval);         //for next action
      }
    }//main loop
  return 0;//yyaccept!!
}
//## end of method parse() ######################################



//## run() --- for Thread #######################################
/**
 * A default run method, used for operating this parser
 * object in the background.  It is intended for extending Thread
 * or implementing Runnable.  Turn off with -Jnorun .
 */
public void run()
{
  yyparse();
}
//## end of method run() ########################################



//## Constructors ###############################################
/**
 * Default constructor.  Turn off with -Jnoconstruct .

 */
public Parser()
{
  //nothing to do
}


/**
 * Create a parser, setting the debug to true or false.
 * @param debugMe true for debugging, false for no debug.
 */
public Parser(boolean debugMe)
{
  yydebug=debugMe;
}
//###############################################################



}
//################### END OF CLASS ##############################
