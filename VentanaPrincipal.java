/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.avanzada.parcial.maquinafinita;

/**
 *
 * @author HOME
 */

import javax.swing.*;
import java.awt.*;
import java.awt.image.*;
import java.io.File;
import java.util.*;
public class VentanaPrincipal extends JFrame {
    
    private JTextField estadosField;
    private JTextField alfabetoField;
    private JTextField estadoInicialField;
    private JTextField estadosAceptacionField;
    private JTextArea transicionesArea;
    private JTextArea salidasArea;
    private JTextField cadenaField;
    private JLabel resultadoLabel;
    private Grafo panelDibujo; // Aquí se dibujará el grafo
    
    public VentanaPrincipal(){
        setTitle("Simulador de Máquina de Estados Finitos");
        setSize(900, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Panel superior con los campos de entrada
        JPanel panelSuperior = new JPanel(new GridLayout(7, 2));

        panelSuperior.add(new JLabel("Estados / conjunto S (s0,s1):"));
        estadosField = new JTextField("q0,q1,q2");
        panelSuperior.add(estadosField);

        panelSuperior.add(new JLabel("Alfabeto / p (a,b,c):"));
        alfabetoField = new JTextField("a,b");
        panelSuperior.add(alfabetoField);

        panelSuperior.add(new JLabel("Estado inicial:"));
        estadoInicialField = new JTextField("q0");
        panelSuperior.add(estadoInicialField);

        panelSuperior.add(new JLabel("Estados de aceptación (s0,s1):"));
        estadosAceptacionField = new JTextField("q2");
        panelSuperior.add(estadosAceptacionField);

        panelSuperior.add(new JLabel("Transiciones / V (una por línea: q0,a,q1):"));
        transicionesArea = new JTextArea(5, 20);
        transicionesArea.setLineWrap(true);
        JScrollPane scroll = new JScrollPane(transicionesArea);
        panelSuperior.add(scroll);
        
        panelSuperior.add(new JLabel("Salidas / W (una por línea: q0,a,1):"));
        salidasArea = new JTextArea(5, 20);
        salidasArea.setLineWrap(true);
        JScrollPane scrollSalida = new JScrollPane(salidasArea);
        panelSuperior.add(scrollSalida);

        panelSuperior.add(new JLabel("Cadena a evaluar:"));
        cadenaField = new JTextField("abba");
        panelSuperior.add(cadenaField);

        JScrollPane scrollPanelSuperior = new JScrollPane(panelSuperior);
        scrollPanelSuperior.setPreferredSize(new Dimension(700, 220)); // Ajusta altura aquí
        add(scrollPanelSuperior, BorderLayout.NORTH);
        
        // Panel de dibujo (grafo) - al menos con datos vacíos para que aparezca
        panelDibujo = new Grafo(new HashSet<>(), new HashMap<>(), "", new HashSet<>());
        panelDibujo.setBackground(Color.WHITE);
        add(panelDibujo, BorderLayout.CENTER);

        // Botón y resultado
        JPanel panelInferior = new JPanel();
        JButton procesarBtn = new JButton("Procesar cadena");
        resultadoLabel = new JLabel("Resultado: ");
        JButton exportarBtn = new JButton("Guardar grafo como PNG");
        panelInferior.add(exportarBtn);
        panelInferior.add(procesarBtn);
        panelInferior.add(resultadoLabel);
        add(panelInferior, BorderLayout.SOUTH);
        

        // Panel de dibujo (grafo)
        
        panelDibujo.setBackground(Color.WHITE);
        add(panelDibujo, BorderLayout.CENTER);

        // Listener para el botón
        procesarBtn.addActionListener(e -> {
             try {
        // Validar campos vacíos
        if (estadosField.getText().isEmpty() || alfabetoField.getText().isEmpty() ||
            estadoInicialField.getText().isEmpty() || estadosAceptacionField.getText().isEmpty() ||
            transicionesArea.getText().isEmpty() || cadenaField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor, completa todos los campos.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Parsear entradas
        Set<String> estados = new HashSet<>(Arrays.asList(estadosField.getText().split(",")));
        Set<String> alfabeto = new HashSet<>(Arrays.asList(alfabetoField.getText().split(",")));
        String estadoInicial = estadoInicialField.getText().trim();
        Set<String> estadosAceptacion = new HashSet<>(Arrays.asList(estadosAceptacionField.getText().split(",")));

        // Validar estado inicial
        if (!estados.contains(estadoInicial)) {
            JOptionPane.showMessageDialog(this, "El estado inicial no pertenece al conjunto de estados.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Validar estados de aceptación
        for (String ea : estadosAceptacion) {
            if (!estados.contains(ea)) {
                JOptionPane.showMessageDialog(this, "El estado de aceptación " + ea + " no es válido.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        // Parsear y validar transiciones
        Map<String, String> transiciones = new HashMap<>();
        String[] lineas = transicionesArea.getText().split("\n");
        for (String linea : lineas) {
            String[] partes = linea.trim().split(",");
            if (partes.length != 3) {
                JOptionPane.showMessageDialog(this, "Transición mal formada: " + linea, "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String origen = partes[0].trim();
            String simbolo = partes[1].trim();
            String destino = partes[2].trim();

            if (!estados.contains(origen) || !estados.contains(destino)) {
                JOptionPane.showMessageDialog(this, "Estado inválido en transición: " + linea, "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!alfabeto.contains(simbolo)) {
                JOptionPane.showMessageDialog(this, "Símbolo inválido en transición: " + linea, "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            transiciones.put(origen + "," + simbolo, destino);
        }

        // ✅ Parsear y validar salidas (omega) — FUERA del bucle anterior
        Map<String, String> salidas = new HashMap<>();
        String[] lineasSalidas = salidasArea.getText().split("\n");
        for (String linea : lineasSalidas) {
            String[] partes = linea.trim().split(",");
            if (partes.length != 3) {
                JOptionPane.showMessageDialog(this, "Salida mal formada: " + linea, "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String origen = partes[0].trim();
            String simbolo = partes[1].trim();
            String salida = partes[2].trim();

            if (!estados.contains(origen)) {
                JOptionPane.showMessageDialog(this, "Estado inválido en salida: " + linea, "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!alfabeto.contains(simbolo)) {
                JOptionPane.showMessageDialog(this, "Símbolo inválido en salida: " + linea, "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            salidas.put(origen + "," + simbolo, salida);
            
        }

        // Crear MEF
        MaquinaEstadoFinita fsm = new MaquinaEstadoFinita(estados, alfabeto, estadoInicial, transiciones, salidas);
        String resultado = fsm.procesarCadena(cadenaField.getText().trim());

        JOptionPane.showMessageDialog(this, resultado, "Resultado del procesamiento", JOptionPane.INFORMATION_MESSAGE);
        resultadoLabel.setText("Resultado: " + (resultado.contains("aceptada") ? "Cadena aceptada ✅" : "Cadena no aceptada ❌"));


        // Dibujar grafo
        panelDibujo.actualizarDatos(estados, transiciones, estadoInicial, estadosAceptacion);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Ocurrió un error inesperado: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        });
        exportarBtn.addActionListener(e -> {
            BufferedImage imagen = new BufferedImage(panelDibujo.getWidth(), panelDibujo.getHeight(), BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = imagen.createGraphics();
            panelDibujo.paint(g2);
            g2.dispose();

            try {
                File outputfile = new File("grafo.png");
                javax.imageio.ImageIO.write(imagen, "png", outputfile);
                JOptionPane.showMessageDialog(this, "Grafo guardado como grafo.png", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error al guardar la imagen: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        setVisible(true);
    }
    
    
}
