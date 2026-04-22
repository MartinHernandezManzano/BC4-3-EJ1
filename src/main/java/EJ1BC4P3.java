import java.sql.*;
import java.util.*;

public class EJ1BC4P3 {
    /*
    Este ejercicio implementa el registro completo de una nueva etapa con sus participaciones.
    Funciona así:
        -Solicita los datos de la etapa por Scanner
        -Inicia una transacción con setAutoCommit(false)
        -Inserta la etapa en ETAPA con un PreparedStatement
        -Obtiene el número total de ciclistas con SELECT COUNT(*) para generar un ArrayList
         de posiciones del 1 al total, que se mezcla aleatoriamente con Collections.shuffle()
        -Consulta todos los ciclistas con SELECT y los recorre con while(rs.next())
        -Por cada ciclista, asigna la posición que corresponde del ArrayList y calcula los
         puntos con un switch (100, 90, 80, 70, 60, 0) e inserta en PARTICIPACION
        -Si todo va bien: commit() y resumen por consola
        -Si algo falla: rollback() y mensaje de error
    */
    public static void main(String[] args) throws SQLException {
        try (Connection conn = org.example.Conexion.getConnection()) {
            Scanner sc = new Scanner(System.in);
            /*
            Bloque de input de usuario
             */
            System.out.print("Número de etapa: ");
            int numero = sc.nextInt();
            sc.nextLine();
            System.out.print("Origen: ");
            String origen = sc.nextLine();
            System.out.print("Destino: ");
            String destino = sc.nextLine();
            System.out.print("Distancia (km): ");
            double distancia = sc.nextDouble();
            sc.nextLine();
            System.out.print("Fecha (YYYY-MM-DD): ");
            String fechaStr = sc.nextLine();
            java.sql.Date fecha = java.sql.Date.valueOf(fechaStr);

            /*
            Bloque de transacción con el INSERT
             */
            conn.setAutoCommit(false);
            try {
                String sqlEtapa = "INSERT INTO ETAPA (NUMERO, ORIGEN, DESTINO, DISTANCIA_KM, FECHA) " +
                        "VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sqlEtapa)) {
                    ps.setInt(1, numero);
                    ps.setString(2, origen);
                    ps.setString(3, destino);
                    ps.setDouble(4, distancia);
                    ps.setDate(5, fecha);
                    ps.executeUpdate();
                }


            /*
            Bloque que genera posiciones aleatorias
             */

                int totalCiclistas;
                String sqlCount = "SELECT COUNT(*) FROM CICLISTA";
                try (PreparedStatement ps = conn.prepareStatement(sqlCount);
                     ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    totalCiclistas = rs.getInt(1);
                }

                ArrayList<Integer> posiciones = new ArrayList<>();
                for (int i = 1; i <= totalCiclistas; i++) {
                    posiciones.add(i);
                }
                Collections.shuffle(posiciones);

            /*
            Bloque que recorre los ciclistas y hace INSERT
             */

                String sqlCiclistas = "SELECT ID_CICLISTA FROM CICLISTA";
                try (PreparedStatement ps = conn.prepareStatement(sqlCiclistas);
                     ResultSet rs = ps.executeQuery()) {

                    int indice = 0;
                    String sqlParticipacion = "INSERT INTO PARTICIPACION (NUMERO_ETAPA, ID_CICLISTA, POSICION, PUNTOS) " +
                            "VALUES (?, ?, ?, ?)";

                    try (PreparedStatement psP = conn.prepareStatement(sqlParticipacion)) {
                        while (rs.next()) {
                            int idCiclista = rs.getInt("ID_CICLISTA");
                            int posicion = posiciones.get(indice);
                            indice++;

                            int puntos = switch (posicion) {
                                case 1 -> 100;
                                case 2 -> 90;
                                case 3 -> 80;
                                case 4 -> 70;
                                case 5 -> 60;
                                default -> 0;
                            };

                            psP.setInt(1, numero);
                            psP.setInt(2, idCiclista);
                            psP.setInt(3, posicion);
                            psP.setInt(4, puntos);
                            psP.executeUpdate();
                        }
                    }
                }

                /*
                Bloque de commit o rollback en caso de error
                 */
                conn.commit();
                System.out.println("Etapa " + numero + " registrada correctamente. " +
                        "Ciclistas añadidos: " + totalCiclistas + ". Fecha: " + fecha);

            } catch (SQLException e) {
                conn.rollback();
                System.out.println("Etapa cancelada por error. No se guardaron los datos.");
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
