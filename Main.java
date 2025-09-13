import java.util.Scanner;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.io.FileWriter;
import java.io.IOException;

public class Main {

    // ====== CLASES INTERNAS ======
    static class Producto {
        String nombre, categoria, codigo;
        double precio;
        int cantidad;
        public Producto(String nombre, String categoria, double precio, int cantidad, String codigo) {
            this.nombre = nombre;
            this.categoria = categoria;
            this.precio = precio;
            this.cantidad = cantidad;
            this.codigo = codigo;
        }
    }

    static class Venta {
        Producto producto;
        int cantidadVendida;
        LocalDateTime fechaHora;
        double total;
        public Venta(Producto producto, int cantidadVendida) {
            this.producto = producto;
            this.cantidadVendida = cantidadVendida;
            this.fechaHora = LocalDateTime.now();
            this.total = cantidadVendida * producto.precio;
        }
    }

    static class Bitacora {
        private String[] registros = new String[200];
        private int contador = 0;

        public void registrar(String accion, boolean correcta) {
            registros[contador++] = LocalDateTime.now() + " | " + accion + " | " + (correcta ? "Correcta" : "Errónea") + " | Usuario";
        }

        public void mostrar() {
            System.out.println("\n--- BITÁCORA ---");
            for (int i = 0; i < contador; i++) {
                System.out.println(registros[i]);
            }
        }
    }

    static class Inventario {
        private Producto[] productos = new Producto[100];
        private int contador = 0;

        public void agregarProducto(Scanner sc, Bitacora bitacora) {
            System.out.print("Ingrese código: ");
            String codigo = sc.nextLine();
            if (buscarPorCodigo(codigo) != null) {
                System.out.println("Error: Código ya existe.");
                bitacora.registrar("Agregar Producto", false);
                return;
            }
            System.out.print("Nombre: ");
            String nombre = sc.nextLine();
            System.out.print("Categoría: ");
            String categoria = sc.nextLine();
            System.out.print("Precio: ");
            double precio = sc.nextDouble();
            System.out.print("Cantidad: ");
            int cantidad = sc.nextInt();
            sc.nextLine();
            if (precio <= 0 || cantidad <= 0) {
                System.out.println("Error: Precio o cantidad inválidos.");
                bitacora.registrar("Agregar Producto", false);
                return;
            }
            productos[contador++] = new Producto(nombre, categoria, precio, cantidad, codigo);
            System.out.println("Producto agregado con éxito.");
            bitacora.registrar("Agregar Producto", true);
        }

        public void buscarProducto(Scanner sc, Bitacora bitacora) {
            System.out.print("Buscar por (nombre/categoría/código): ");
            String criterio = sc.nextLine();
            boolean encontrado = false;
            for (int i = 0; i < contador; i++) {
                Producto p = productos[i];
                if (p.nombre.equalsIgnoreCase(criterio) ||
                    p.categoria.equalsIgnoreCase(criterio) ||
                    p.codigo.equalsIgnoreCase(criterio)) {
                    System.out.println("Encontrado: " + p.nombre + " | " + p.categoria + " | " + p.precio + " | " + p.cantidad);
                    encontrado = true;
                }
            }
            if (!encontrado) {
                System.out.println("No se encontró el producto.");
                bitacora.registrar("Buscar Producto", false);
            } else {
                bitacora.registrar("Buscar Producto", true);
            }
        }

        public void eliminarProducto(Scanner sc, Bitacora bitacora) {
            System.out.print("Ingrese el código del producto a eliminar: ");
            String codigo = sc.nextLine();
            for (int i = 0; i < contador; i++) {
                if (productos[i].codigo.equalsIgnoreCase(codigo)) {
                    for (int j = i; j < contador - 1; j++) {
                        productos[j] = productos[j + 1];
                    }
                    productos[--contador] = null;
                    System.out.println("Producto eliminado.");
                    bitacora.registrar("Eliminar Producto", true);
                    return;
                }
            }
            System.out.println("Producto no encontrado.");
            bitacora.registrar("Eliminar Producto", false);
        }

        public Producto buscarPorCodigo(String codigo) {
            for (int i = 0; i < contador; i++) {
                if (productos[i].codigo.equalsIgnoreCase(codigo)) {
                    return productos[i];
                }
            }
            return null;
        }

        public Producto[] getProductos() {
            return productos;
        }

        public int getContador() {
            return contador;
        }
    }

    static class GestorVentas {
        private Venta[] ventas = new Venta[100];
        private int contador = 0;
        private Inventario inventario;

        public GestorVentas(Inventario inventario) {
            this.inventario = inventario;
        }

        public void registrarVenta(Scanner sc, Bitacora bitacora) {
            System.out.print("Código del producto: ");
            String codigo = sc.nextLine();
            Producto p = inventario.buscarPorCodigo(codigo);
            if (p == null) {
                System.out.println("Producto no encontrado.");
                bitacora.registrar("Registrar Venta", false);
                return;
            }
            System.out.print("Cantidad a vender: ");
            int cantidad = sc.nextInt();
            sc.nextLine();
            if (cantidad > p.cantidad) {
                System.out.println("Stock insuficiente.");
                bitacora.registrar("Registrar Venta", false);
                return;
            }
            p.cantidad -= cantidad;
            ventas[contador++] = new Venta(p, cantidad);
            System.out.println("Venta registrada.");
            bitacora.registrar("Registrar Venta", true);
        }

        public Venta[] getVentas() {
            return ventas;
        }

        public int getContador() {
            return contador;
        }
    }

    static class ReporteHTML {
        public static void generarReportes(Inventario inventario, GestorVentas ventas) {
            generarStock(inventario);
            generarVentas(ventas);
        }

        private static void generarStock(Inventario inventario) {
            String nombreArchivo = getNombreArchivo("Stock");
            try (FileWriter writer = new FileWriter(nombreArchivo)) {
                writer.write("<html><body><h1>Reporte de Stock</h1><table border='1'>");
                writer.write("<tr><th>Nombre</th><th>Código</th><th>Categoría</th><th>Precio</th><th>Cantidad</th></tr>");
                for (int i = 0; i < inventario.getContador(); i++) {
                    Producto p = inventario.getProductos()[i];
                    writer.write("<tr><td>" + p.nombre + "</td><td>" + p.codigo + "</td><td>" + p.categoria +
                            "</td><td>" + p.precio + "</td><td>" + p.cantidad + "</td></tr>");
                }
                writer.write("</table></body></html>");
            } catch (IOException e) {
                System.out.println("Error al generar reporte de stock.");
            }
        }

        private static void generarVentas(GestorVentas gestor) {
            String nombreArchivo = getNombreArchivo("Venta");
            try (FileWriter writer = new FileWriter(nombreArchivo)) {
                writer.write("<html><body><h1>Reporte de Ventas</h1><table border='1'>");
                writer.write("<tr><th>Producto</th><th>Cantidad</th><th>Total</th><th>Fecha</th></tr>");
                for (int i = 0; i < gestor.getContador(); i++) {
                    Venta v = gestor.getVentas()[i];
                    writer.write("<tr><td>" + v.producto.nombre + "</td><td>" + v.cantidadVendida +
                            "</td><td>" + v.total + "</td><td>" + v.fechaHora + "</td></tr>");
                }
                writer.write("</table></body></html>");
            } catch (IOException e) {
                System.out.println("Error al generar reporte de ventas.");
            }
        }

        private static String getNombreArchivo(String tipo) {
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd_MM_yyyy_HH_mm_ss");
            return dtf.format(LocalDateTime.now()) + "_" + tipo + ".html";
        }
    }

    // ====== MÉTODO PRINCIPAL ======
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Inventario inventario = new Inventario();
        GestorVentas gestorVentas = new GestorVentas(inventario);
        Bitacora bitacora = new Bitacora();

        int opcion;
        do {
            System.out.println("\n====== MENÚ PRINCIPAL ======");
            System.out.println("1. Agregar Producto");
            System.out.println("2. Buscar Producto");
            System.out.println("3. Eliminar Producto");
            System.out.println("4. Registrar Venta");
            System.out.println("5. Generar Reportes");
            System.out.println("6. Ver Datos del Estudiante");
            System.out.println("7. Ver Bitácora");
            System.out.println("8. Salir");
            System.out.print("Seleccione una opción: ");
            opcion = sc.nextInt();
            sc.nextLine();

            switch (opcion) {
                case 1 -> inventario.agregarProducto(sc, bitacora);
                case 2 -> inventario.buscarProducto(sc, bitacora);
                case 3 -> inventario.eliminarProducto(sc, bitacora);
                case 4 -> gestorVentas.registrarVenta(sc, bitacora);
                case 5 -> {
                    ReporteHTML.generarReportes(inventario, gestorVentas);
                    bitacora.registrar("Generación de Reportes", true);
                }
                case 6 -> {
                    System.out.println("\n--- DATOS DEL ESTUDIANTE ---");
                    System.out.println("Nombre: [Tu Nombre]");
                    System.out.println("ID: [Tu Carnet]");
                    System.out.println("Sección: [Tu Sección]");
                    bitacora.registrar("Ver Datos del Estudiante", true);
                }
                case 7 -> bitacora.mostrar();
                case 8 -> System.out.println("Saliendo...");
                default -> System.out.println("Opción inválida.");
            }
        } while (opcion != 8);
    }
}
