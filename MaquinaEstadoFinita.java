/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.avanzada.parcial.maquinafinita;

/**
 *
 * @author HOME
 */

import java.util.*;
public class MaquinaEstadoFinita {
   private Set<String> estados;
    private Set<String> alfabeto;
    private String estadoInicial;
    private Map<String, String> delta;  // Transiciones
    private Map<String, String> omega;  // Salidas

    public MaquinaEstadoFinita(Set<String> estados, Set<String> alfabeto,
                                String estadoInicial,
                                Map<String, String> delta,
                                Map<String, String> omega) {
        this.estados = estados;
        this.alfabeto = alfabeto;
        this.estadoInicial = estadoInicial;
        this.delta = delta;
        this.omega = omega;
    }

    public String procesarCadena(String cadena) {
        String estadoActual = estadoInicial;
        StringBuilder salidaW = new StringBuilder();
        StringBuilder recorrido = new StringBuilder();

        recorrido.append("Procesamiento desde estado ").append(estadoActual).append(":\n");

        // ✅ Detectar longitud de los símbolos del alfabeto
        int longitudSimbolo = alfabeto.iterator().next().length();
        for (String simbolo : alfabeto) {
            if (simbolo.length() != longitudSimbolo) {
                return "❌ Error: los símbolos del alfabeto deben tener la misma longitud.";
            }
        }

        // ✅ Procesar la cadena en bloques
        for (int i = 0; i < cadena.length(); i += longitudSimbolo) {
            if (i + longitudSimbolo > cadena.length()) {
                recorrido.append("❌ Error: la cadena no se puede dividir en símbolos válidos del alfabeto.\n");
                return recorrido.toString();
            }

            String simbolo = cadena.substring(i, i + longitudSimbolo);

            if (!alfabeto.contains(simbolo)) {
                recorrido.append("❌ Símbolo inválido: ").append(simbolo).append("\n");
                return recorrido.append("Error: símbolo no pertenece al alfabeto.").toString();
            }

            String clave = estadoActual + "," + simbolo;

            if (!delta.containsKey(clave) || !omega.containsKey(clave)) {
                recorrido.append("❌ Transición o salida no definida para ").append(clave).append("\n");
                return recorrido.append("Error durante el procesamiento.").toString();
            }

            String salida = omega.get(clave);
            String siguienteEstado = delta.get(clave);

            recorrido.append(estadoActual)
                     .append(" --").append(simbolo).append("/").append(salida)
                     .append("--> ").append(siguienteEstado).append("\n");

            salidaW.append(salida);
            estadoActual = siguienteEstado;
        }

        recorrido.append("\n✅ Cadena de salida w: ").append(salidaW.toString());
        return recorrido.toString();
    }
}