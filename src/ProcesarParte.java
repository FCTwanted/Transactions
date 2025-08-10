import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;

public class ProcesarParte {

    public static void main(String[] args) {
        //Verifico que recibo los parametros correctamente
        if (args.length < 1) {
            System.err.println("Error: No se han recibido parametros.");
        }

        //Recojo los parametros en variables
        String lineaInicio = args[0];
        String lineaFin = args[1];
        String nombreFichero = args[2];
        int i = Integer.parseInt(args[3]);

        //Defino el nombre del archivo temporal y variables para leer el archivo
        String nuevoFichero = "temporal" +(i+1)+ ".csv";
        String linea;
        int numLinea = 1;
        int lineasEscritas = 0;

        try (
                BufferedReader lector = new BufferedReader(new FileReader(nombreFichero));
                FileWriter escritor = new FileWriter(nuevoFichero)
        ) {
            //Almaceno la primera linea del CSV en una variable para escribirla mas tarde
            String header = lector.readLine();

            //Leo el archivo CSV con un bucle while
            while((linea = lector.readLine()) != null){

                //Filtro para que el proceso trabaje entre las líneas Inicio y Fin que le correspondan
                if ((Integer.parseInt(lineaInicio) <= numLinea)&&(numLinea <= Integer.parseInt(lineaFin))) {

                    //Separo el contenido de la línea por comas y guardo los valores de dinero y divisa
                    String[] partesLinea = linea.split(",");
                    String dinero = partesLinea[3];
                    String divisa = partesLinea[4];

                    //Parseo el String dinero a Double monto para hacer la conversion
                    double monto = Double.parseDouble(dinero);
                    if (divisa.equals("USD")) {
                        monto = monto*0.85;
                        partesLinea[3] = String.valueOf(monto);
                    } else if (divisa.equals("GBP")) {
                        monto = monto*1.17;
                        partesLinea[3] = String.valueOf(monto);
                    }

                    //Filtro para el fraude
                    if (monto>50000) {
                        partesLinea[4] = "EUR,ALERTA";
                        System.err.println("[ERROR] Fraude detectado en la transaccion ID: "+partesLinea[0]+". Monto: "+monto+"EUR");
                    } else {
                        partesLinea[4] = "EUR";
                    }

                    //Escribo la linea con las modificaciones
                    linea = String.join(",", partesLinea);
                    escritor.write(linea + "\n");
                    lineasEscritas++;
                }
                //Aumento el numero de lineas leidas
                numLinea++;
            }
            System.out.println("El Proceso "+(i+1)+" ha leido "+lineasEscritas+" lineas.");
            System.out.println("Desde la linea "+lineaInicio+" hasta la linea "+lineaFin+".");
            //Mensaje de éxito
            System.out.println(" ");

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
