import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class ProgramaTransacciones {

    //Constantes
    private static final String RUTA_CLASE = "out/production/Transacciones";
    private static final String NOMBRE_CLASE = "ProcesarParte";
    private static final String ARCHIVO_ERROR = "erroresProcesos";
    private static final String ARCHIVO_FINAL = "transacciones_final.csv";

    public static void main(String[] args) throws IOException {
        //Pido el nombre del archivo CSV
        BufferedReader lector = new BufferedReader(new InputStreamReader(System.in));
        System.out.print("Introduce el nombre del fichero CSV: ");
        String nombreFichero = lector.readLine();

        //Obtengo el numero de lineas del archivo CSV
        Path path = Paths.get(nombreFichero);
        int numLineas = Files.readAllLines(path).size()-1; //Menos 1 para no contar el header

        //Pido el numero de Procesos a crear
        System.out.print("Introduce el número de procesos: ");
        int numProcesos = Integer.parseInt(lector.readLine());
        lector.close();

        //Calculo el numero de lineas para cada proceso
        int lineasProceso = numLineas / numProcesos;
        //Recojo el numero de lineas restantes que no se dividen equitativamente
        int lineasRestantes = numLineas % numProcesos;

        //Para el primer proceso, defino la linea de Inicio y la del Final
        int lineaInicio = 1;
        int lineaFin = lineasProceso;

        //Creo el numero de procesos
        for (int i = 0; i < numProcesos; i++) {

            //Si hay lineas restantes
            if (i < lineasRestantes) {
                //Asigno al proceso una linea mas para leer
                lineaFin++;
            }

            try {
                //Creo el proceso con ProcessBuilder
                ProcessBuilder pb = new ProcessBuilder("java", "-cp", RUTA_CLASE, NOMBRE_CLASE, String.valueOf(lineaInicio), String.valueOf(lineaFin), nombreFichero, String.valueOf(i));

                //Especifico que herede la salida del programa principal y redirijo la salida de error a un archivo
                pb.redirectOutput(ProcessBuilder.Redirect.INHERIT);
                pb.redirectError(ProcessBuilder.Redirect.appendTo(new File(ARCHIVO_ERROR+".txt")));

                //Inicio el proceso y espero a que termine
                Process proceso = pb.start();
                proceso.waitFor();

                //Actualizo el valor de las variables linea Inicio / linea Fin para la siguiente vuelta
                lineaInicio = lineaFin + 1;
                lineaFin = lineaFin + lineasProceso;

            } catch (IOException | InterruptedException e) {
                e.printStackTrace();
            }
        }

        //Construir transacciones_final.csv
        try (BufferedReader leerHeader = new BufferedReader(new FileReader(nombreFichero))) {

            //Almaceno la primera linea del CSV en una variable para escribirla mas tarde
            String header = leerHeader.readLine();
            leerHeader.close();

            //Escribo archivo final
            try (FileWriter escritura = new FileWriter(ARCHIVO_FINAL)) {
                boolean headerEscrito = false; //Por defecto, el header no esta escrito

                //Por cada proceso, leo su archivo temporal
                for (int i = 0; i < numProcesos; i++) {
                    File ficheroTemporal = new File("temporal"+(i+1)+".csv");

                    try (BufferedReader lectura = new BufferedReader(new FileReader(ficheroTemporal))) {
                        String linea;

                        while ((linea = lectura.readLine()) != null) {
                            //Si el header no esta escrito, lo escribo
                            if (!headerEscrito) {
                                escritura.write(header + "\n"); //Escribo el header
                                headerEscrito = true;
                                //Escribo la linea correspondiente a la primera vuelta del bucle en el fichero
                                escritura.write(linea + "\n");
                            } else {
                                //Escribo el resto del fichero
                                escritura.write(linea + "\n");
                            }
                        }
                    }
                    //Elimino ficheroTemporal
                    ficheroTemporal.delete();
                }
                //try-with-resources cierra automaticamente el BufferedReader y el FileWriter
            }
            System.out.println("Archivo \"transacciones_final.csv\" creado correctamente.");
        }
    }
}
