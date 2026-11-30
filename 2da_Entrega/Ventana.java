import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public class Ventana {
    public static void main(String[] args) {
        JFrame ventana = new JFrame("Compilador - Grupo 4");
        ventana.setSize(800, 600);
        ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JTextArea codigo = new JTextArea();
        JTextArea salida = new JTextArea();
        salida.setEditable(false);
        Font mono = new Font(Font.MONOSPACED, Font.PLAIN, 13);
        codigo.setFont(mono);
        salida.setFont(mono);

        JButton abrir = new JButton("Abrir archivo");
        JButton compilar = new JButton("Compilar");

        // Abrir archivo: carga el contenido en el area de codigo para poder editarlo
        abrir.addActionListener(e -> {
            JFileChooser selector = new JFileChooser(new File("."));
            if (selector.showOpenDialog(ventana) == JFileChooser.APPROVE_OPTION) {
                File archivo = selector.getSelectedFile();
                try {
                    codigo.setText(Files.readString(archivo.toPath(), StandardCharsets.UTF_8));
                } catch (IOException ex) {
                    salida.setText("No se pudo abrir el archivo: " + ex.getMessage());
                }
            }
        });

        // Compilar: el parser le va pidiendo los tokens al lexico.
        // Las reglas y los errores se acumulan en Salida y se muestran al final.
        compilar.addActionListener(e -> {
            Salida.limpiar();
            TablaSimbolos.limpiar();
            try {
                Lexico lexer = new Lexico(new StringReader(codigo.getText()));
                Parser parser = new Parser(lexer);
                parser.parse();
            } catch (Exception ex) {
                Salida.error("Error: " + ex.getMessage());
            }

            if (Salida.cantidadErrores() == 0) {
                Salida.println("\nCompilacion exitosa.");
            } else {
                Salida.println("\nSe encontraron " + Salida.cantidadErrores() + " error(es).");
            }

            try {
                TablaSimbolos.guardar("ts.txt");
                Salida.println("Tabla de simbolos guardada en ts.txt");
            } catch (IOException ex) {
                Salida.println("No se pudo guardar ts.txt: " + ex.getMessage());
            }

            salida.setText(Salida.texto());
            salida.setCaretPosition(0);
        });

        JPanel botones = new JPanel();
        botones.add(abrir);
        botones.add(compilar);

        JSplitPane centro = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(codigo), new JScrollPane(salida));
        centro.setDividerLocation(280);

        ventana.setLayout(new BorderLayout());
        ventana.add(botones, BorderLayout.NORTH);
        ventana.add(centro, BorderLayout.CENTER);

        ventana.setVisible(true);
    }
}
