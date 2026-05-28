package es.etg.dam.psp.partida;

public class Contador {

     public static int partidasTotales = 0;

    public static synchronized void contar(){
        partidasTotales++;
    }

    public static int getPartidas(){
        return partidasTotales;
    }
}
