package co.edu.icesi.pbl.tienda;

import java.math.BigDecimal;
import java.sql.*;
import java.util.Scanner;

public class TiendaApp {

    static final String URL = "jdbc:postgresql://localhost:5432/tienda";

    public static void main(String[] args) throws SQLException {
        Scanner in = new Scanner(System.in);
        try (Connection con = DriverManager.getConnection(URL, "pbl", "pbl")) {
            while (true) {
                System.out.print("\n1. Ver productos  2. Vender  0. Salir > ");
                String op = in.nextLine().trim();
                if (op.equals("0")) break;

                if (op.equals("1")) {
                    Statement st = con.createStatement();
                    ResultSet rs = st.executeQuery("SELECT * FROM producto ORDER BY id");
                    while (rs.next()) {
                        System.out.printf("%2d  %-30s $%10s  stock: %d%n",
                                rs.getLong("id"), rs.getString("nombre"),
                                rs.getBigDecimal("precio"), rs.getInt("stock"));
                    }
                } else if (op.equals("2")) {
                    System.out.print("Producto (id): ");
                    long productoId = Long.parseLong(in.nextLine().trim());
                    System.out.print("Cliente (documento): ");
                    String cliente = in.nextLine().trim();
                    System.out.print("Cantidad: ");
                    int cantidad = Integer.parseInt(in.nextLine().trim());

                    if (cantidad < 1) {
                        System.out.println("Rechazada: la cantidad debe ser al menos 1");
                        continue;
                    }
                    PreparedStatement ps = con.prepareStatement(
                            "SELECT nombre, precio, stock FROM producto WHERE id = ?");
                    ps.setLong(1, productoId);
                    ResultSet rs = ps.executeQuery();
                    if (!rs.next()) {
                        System.out.println("Rechazada: no existe el producto " + productoId);
                        continue;
                    }
                    BigDecimal precio = rs.getBigDecimal("precio");
                    int stock = rs.getInt("stock");
                    if (stock < cantidad) {
                        System.out.println("Rechazada: solo quedan " + stock);
                        continue;
                    }
                    PreparedStatement up = con.prepareStatement(
                            "UPDATE producto SET stock = ? WHERE id = ?");
                    up.setInt(1, stock - cantidad);
                    up.setLong(2, productoId);
                    up.executeUpdate();
                    PreparedStatement ins = con.prepareStatement(
                            "INSERT INTO pedido (producto_id, cliente_documento, cantidad) VALUES (?, ?, ?)");
                    ins.setLong(1, productoId);
                    ins.setString(2, cliente);
                    ins.setInt(3, cantidad);
                    ins.executeUpdate();
                    System.out.println("Venta aprobada. Total: $" + precio.multiply(BigDecimal.valueOf(cantidad)));
                }
            }
        }
    }
}
