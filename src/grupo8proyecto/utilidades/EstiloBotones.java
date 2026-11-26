package grupo8proyecto.utilidades;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import javax.swing.JButton;
import javax.swing.JFrame;

/** Estilo visual común para botones del sistema DLM. */
public final class EstiloBotones {
    public static final Color TURQUESA = new Color(48, 164, 177);
    public static final Color VERDE = new Color(94, 177, 137);
    public static final Color TEXTO = new Color(20, 55, 65);

    private EstiloBotones() {}

    public static void aplicar(JFrame ventana) {
        aplicarRecursivo(ventana.getContentPane());
    }

    public static void aplicarRecursivo(Container contenedor) {
        for (Component componente : contenedor.getComponents()) {
            if (componente instanceof JButton boton) {
                estilizar(boton);
            }
            if (componente instanceof Container hijo) {
                aplicarRecursivo(hijo);
            }
        }
    }

    public static void estilizar(JButton boton) {
        boton.setOpaque(true);
        boton.setBackground(TURQUESA);
        boton.setForeground(Color.WHITE);
        boton.setFont(boton.getFont().deriveFont(Font.BOLD));
        boton.setBorder(javax.swing.BorderFactory.createEmptyBorder(9, 14, 9, 14));
        boton.setFocusPainted(false);
        boton.setContentAreaFilled(true);
        boton.setBorderPainted(false);
        boton.setRolloverEnabled(true);
        boton.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        boton.setMargin(new java.awt.Insets(8, 14, 8, 14));
        boton.setOpaque(true);
        boton.setRolloverIcon(null);
        boton.setPressedIcon(null);
        boton.setToolTipText(boton.getToolTipText());
    }
}
