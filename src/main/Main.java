package main;
import javax.swing.SwingUtilities;


public class Main {
    public static void main(String[] args) {
       
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                // Creamos la instancia de la ventana y la hacemos visible
                VistaCRUD ventana = new VistaCRUD();
                ventana.setVisible(true);
            }
        });
    }
}