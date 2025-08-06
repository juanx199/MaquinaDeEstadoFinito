/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.avanzada.parcial.maquinafinita;

import java.awt.*;
import java.util.*;
import javax.swing.*;
import java.util.List;
import java.util.ArrayList;

/**
 *
 * @author HOME
 */
public class Grafo extends JPanel{
    
    private Set<String> estados;
    private Map<String, String> transiciones;
    private String estadoInicial;
    private Set<String> estadosAceptacion;

    private Map<String, Point> posiciones;

    public Grafo(Set<String> estados, Map<String, String> transiciones,
                    String estadoInicial, Set<String> estadosAceptacion) {
        this.estados = estados;
        this.transiciones = transiciones;
        this.estadoInicial = estadoInicial;
        this.estadosAceptacion = estadosAceptacion;
        this.posiciones = new HashMap<>();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        setBackground(Color.WHITE);

        Graphics2D g2 = (Graphics2D) g;
        g2.setStroke(new BasicStroke(2));

        int width = getWidth();
        int height = getHeight();
        int radio = 40;

        // Posicionar los estados en un círculo
        int n = estados.size();
        int cx = width / 2;
        int cy = height / 2;
        int r = Math.min(cx, cy) - 100;

        List<String> listaEstados = new ArrayList<>(estados);
        for (int i = 0; i < listaEstados.size(); i++) {
            double angle = 2 * Math.PI * i / n;
            int x = (int) (cx + r * Math.cos(angle));
            int y = (int) (cy + r * Math.sin(angle));
            posiciones.put(listaEstados.get(i), new Point(x, y));
        }

        // Dibujar transiciones
        for (String clave : transiciones.keySet()) {
            String[] partes = clave.split(",");
            String origen = partes[0];
            String simbolo = partes[1];
            String destino = transiciones.get(clave);

            Point p1 = posiciones.get(origen);
            Point p2 = posiciones.get(destino);

            g2.setColor(Color.BLACK);

            if (origen.equals(destino)) {
                // Dibujar un lazo sobre el mismo nodo
                int x = p1.x;
                int y = p1.y;
                int loopSize = 30;

                // Dibuja un pequeño círculo encima del nodo como lazo
                g2.setColor(Color.MAGENTA);
                g2.drawArc(x - loopSize / 2, y - loopSize - 10, loopSize, loopSize, 0, 360);
                g2.drawString(simbolo, x - loopSize / 2, y - loopSize - 15); // etiqueta
            } else {
                // Dibujar flecha normal
                drawArrow(g2, p1.x, p1.y, p2.x, p2.y, simbolo);
            }
        }

        // Dibujar estados
        for (String estado : estados) {
            Point p = posiciones.get(estado);

            // Si es estado de aceptación, dibujar doble círculo
            if (estadosAceptacion.contains(estado)) {
                g2.setColor(Color.GREEN);
                g2.drawOval(p.x - radio / 2 - 5, p.y - radio / 2 - 5, radio + 10, radio + 10);
            }

            // Dibujar círculo del estado
            g2.setColor(Color.BLACK);
            g2.drawOval(p.x - radio / 2, p.y - radio / 2, radio, radio);

            // Estado inicial: flecha entrante
            if (estado.equals(estadoInicial)) {
                g2.drawLine(p.x - 60, p.y, p.x - radio / 2, p.y);
                g2.drawString("→", p.x - 70, p.y + 5);
            }

            // Nombre del estado
            g2.drawString(estado, p.x - 10, p.y + 5);
        }
    }

    private void drawArrow(Graphics2D g2, int x1, int y1, int x2, int y2, String label) {
        double dx = x2 - x1, dy = y2 - y1;
        double angle = Math.atan2(dy, dx);
        int len = (int) Math.sqrt(dx * dx + dy * dy);
        int arrowSize = 10;

        // Crear una transformación para rotar la flecha
        Graphics2D g = (Graphics2D) g2.create();
        g.translate(x1, y1);
        g.rotate(angle);

        // Dibujar línea
        g.drawLine(0, 0, len - arrowSize, 0);

        // Dibujar flecha
        g.fillPolygon(new int[]{len, len - arrowSize, len - arrowSize},
                      new int[]{0, -arrowSize, arrowSize}, 3);

        // Etiqueta (símbolo del alfabeto)
        g.drawString(label, len / 2, -5);

        g.dispose();
    }

    public void actualizarDatos(Set<String> estados, Map<String, String> transiciones,
                                 String estadoInicial, Set<String> estadosAceptacion) {
        this.estados = estados;
        this.transiciones = transiciones;
        this.estadoInicial = estadoInicial;
        this.estadosAceptacion = estadosAceptacion;
        repaint();
    }
}
