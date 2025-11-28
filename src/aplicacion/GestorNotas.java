package aplicacion;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.io.File;
import dominio.Alumno;
import excepcion.ErrorFicheroNotasException;
import excepcion.NotaInvalidaRuntimeException;

public class GestorNotas {

    //  MÉTODO A: guardarAlumnos — Escritura en fichero (Writer)
    public void guardarAlumnos(List<Alumno> alumnos, String nombreFichero)
            throws ErrorFicheroNotasException {

        // Uso de try-with-resources para PrintWriter y FileWriter
        // Garantiza el cierre automático del recurso (AutoCloseable)
        try (PrintWriter pw = new PrintWriter(new FileWriter(nombreFichero))) {

            for (Alumno a : alumnos) {
                // Formato de salida: "Nombre,Nota"
                pw.println(a.getNombre() + "," + a.getNota());
            }

        } catch (IOException e) {

            // Encapsulación de la IOException dentro de una excepción personalizada verificada
            throw new ErrorFicheroNotasException(
                    "Error de I/O al guardar el fichero: " + nombreFichero, e);
        }
    }


    //  MÉTODO B: cargarAlumnos — Lectura de fichero (Reader)
    public List<Alumno> cargarAlumnos(String nombreFichero)
            throws ErrorFicheroNotasException {

        List<Alumno> alumnos = new ArrayList<>();
        String linea = null;

        // Uso de try-with-resources para BufferedReader y FileReader
        try (BufferedReader br = new BufferedReader(new FileReader(nombreFichero))) {

            while ((linea = br.readLine()) != null) {

                // Bloque interno para manejar errores de formato (excepciones NO verificadas)
                try {

                    String[] partes = linea.split(",");

                    // Comprobación mínima de formato
                    if (partes.length < 2) {
                        throw new IllegalArgumentException("Línea sin separador de datos ','.");
                    }

                    String nombre = partes[0].trim();
                    double nota = Double.parseDouble(partes[1].trim());

                 //Tarea 1
                    if (nota < 0.0 || nota > 10.0) {
                        throw new NotaInvalidaRuntimeException("Nota fuera de rango [0-10]: " + nota);
                    }
                    alumnos.add(new Alumno(nombre, nota));

                } catch (Exception e) {
                    System.err.println("ERROR en línea '" + linea + "'. Se ignorará. Motivo: " + e.getMessage());
                }
            }
            //Tarea 2
            if (alumnos.isEmpty()) {
                throw new ErrorFicheroNotasException("El fichero está vacío o no contiene alumnos válidos.");
            }
            return alumnos;
        } catch (IOException e) {
            throw new ErrorFicheroNotasException("Error de I/O al cargar el fichero: " + nombreFichero, e);
        }
    }

    //  MÉTODO C: eliminarFichero — Eliminación segura del fichero
    public void eliminarFichero(String nombreFichero)
            throws ErrorFicheroNotasException {

        File archivo = new File(nombreFichero);
        //Tarea 3
        if (!archivo.delete()) {
            throw new ErrorFicheroNotasException("No se pudo eliminar el fichero: " + nombreFichero);
        }
    }
}
