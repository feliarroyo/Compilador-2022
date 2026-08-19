package Componentes;

import java.util.ArrayList;

public class Simbolo {
    // Atributos
    private String nombre;
    private String tipo = "indefinido"; // segun declaracion
    private String uso = "indefinido"; // segun donde fue observado
    private Integer valor = null;
    private ArrayList<Simbolo> parametros = new ArrayList<Simbolo>(); // utilizado para vincular parametros de funciones

    // Constructores

    public Simbolo(String nombre){
        this.nombre = nombre;
        tipo = "indefinido";
        uso = "indefinido";
    }

    public Simbolo(String nombre, String tipo){
        this.nombre = nombre;
        this.tipo = tipo;
        uso = "indefinido";
    }

    public void setValor(String valor){
        this.valor = Integer.parseInt(valor);
    }

    public Simbolo(String nombre, String tipo, String uso){
        this.nombre = nombre;
        this.tipo = tipo;
        this.uso = uso;
    }
    
    public Simbolo(Simbolo s){
        nombre = s.getNombre();
        tipo = s.getTipo();
        uso = s.getUso();
    }
    
    // Metodos para parametros
    public int cantParametros(){
        return parametros.size();
    }

    public boolean addParametro(Simbolo parametro){
        return parametros.add(parametro);
    } 

    public Simbolo getParametro(int num){
        return parametros.get(num);
    }
    
    public String getNombreParametro(int num){
        return parametros.get(num).getNombre();
    }
   
    // Getters y setters
    public String log(){
        return getNombre() + " - " + getTipo() + " - " + getUso();
    }
    
    public Integer getValor(){
        return valor;
    }

    public void setDatos(String tipo, String uso){
        setTipo(tipo);
        setUso(uso);
    }
    
    public String getNombre(){
        return nombre;
    }
    public void setNombre(String nombre){
        this.nombre = nombre;
    }

    public String getTipo(){
        return tipo;
    }
    public void setTipo(String tipo){
        this.tipo = tipo;
    }

    public String getUso(){
        return this.uso;
    }
    public void setUso( String uso){
        this.uso = uso;
    }
}
