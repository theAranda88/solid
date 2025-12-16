// ============================================================================
// PRINCIPIOS SOLID EN JAVA - EJEMPLOS PRÁCTICOS CON ERRORES Y SOLUCIONES
// ============================================================================

package solid.principles;

// ============================================================================
// 1. PRINCIPIO DE RESPONSABILIDAD ÚNICA (SRP - Single Responsibility Principle)
// Una clase debe tener una sola razón para cambiar
// ============================================================================

// ❌ MAL - La clase tiene múltiples responsabilidades
class EmpleadoMal {
    private String nombre;
    private double salario;

    public EmpleadoMal(String nombre, double salario) {
        this.nombre = nombre;
        this.salario = salario;
    }

    // Responsabilidad 1: Calcular salario
    public double calcularSalarioAnual() {
        return salario * 12;
    }

    // Responsabilidad 2: Guardar en base de datos (no debería estar aquí)
    public void guardarEnBaseDatos() {
        System.out.println("Guardando empleado en BD...");
        // Lógica de persistencia
    }

    // Responsabilidad 3: Generar reporte (no debería estar aquí)
    public String generarReporte() {
        return "Reporte de: " + nombre + " - Salario anual: " + calcularSalarioAnual();
    }
}

// ✅ BIEN - Cada clase tiene una única responsabilidad
class Empleado {
    private String nombre;
    private double salario;

    public Empleado(String nombre, double salario) {
        this.nombre = nombre;
        this.salario = salario;
    }

    // Solo responsabilidad: gestionar datos del empleado
    public double calcularSalarioAnual() {
        return salario * 12;
    }

    public String getNombre() { return nombre; }
    public double getSalario() { return salario; }
}

// Clase separada para persistencia
class EmpleadoRepositorio {
    public void guardar(Empleado empleado) {
        System.out.println("Guardando empleado: " + empleado.getNombre());
    }
}

// Clase separada para reportes
class EmpleadoReporte {
    public String generar(Empleado empleado) {
        return "Reporte de: " + empleado.getNombre() +
                " - Salario anual: " + empleado.calcularSalarioAnual();
    }
}

// ============================================================================
// 2. PRINCIPIO ABIERTO/CERRADO (OCP - Open/Closed Principle)
// Abierto para extensión, cerrado para modificación
// ============================================================================

// ❌ MAL - Necesitamos modificar la clase cada vez que agregamos un tipo
class CalculadoraDescuentoMal {
    public double calcularDescuento(String tipoCliente, double monto) {
        // Cada nuevo tipo requiere modificar este método
        if (tipoCliente.equals("Regular")) {
            return monto * 0.05;
        } else if (tipoCliente.equals("Premium")) {
            return monto * 0.10;
        } else if (tipoCliente.equals("VIP")) {
            return monto * 0.20;
        }
        return 0;
    }
}

// ✅ BIEN - Podemos extender sin modificar el código existente
interface EstrategiaDescuento {
    double calcular(double monto);
}

class DescuentoRegular implements EstrategiaDescuento {
    public double calcular(double monto) {
        return monto * 0.05;
    }
}

class DescuentoPremium implements EstrategiaDescuento {
    public double calcular(double monto) {
        return monto * 0.10;
    }
}

class DescuentoVIP implements EstrategiaDescuento {
    public double calcular(double monto) {
        return monto * 0.20;
    }
}

// Podemos agregar nuevos descuentos sin modificar código existente
class DescuentoEspecial implements EstrategiaDescuento {
    public double calcular(double monto) {
        return monto * 0.30;
    }
}

class CalculadoraDescuento {
    private EstrategiaDescuento estrategia;

    public CalculadoraDescuento(EstrategiaDescuento estrategia) {
        this.estrategia = estrategia;
    }

    public double calcular(double monto) {
        return estrategia.calcular(monto);
    }
}

// ============================================================================
// 3. PRINCIPIO DE SUSTITUCIÓN DE LISKOV (LSP - Liskov Substitution Principle)
// Los objetos de una subclase deben poder sustituir a los de su superclase
// ============================================================================

// ❌ MAL - El Pinguino no puede volar, rompe el contrato de Ave
class Ave {
    public void volar() {
        System.out.println("Estoy volando");
    }
}

class Aguila extends Ave {
    // Funciona correctamente
}

class PinguinoMal extends Ave {
    @Override
    public void volar() {
        // Rompe el principio: un pingüino no puede volar
        throw new UnsupportedOperationException("Los pingüinos no vuelan");
    }
}

// ✅ BIEN - Separamos las capacidades correctamente
abstract class AveBase {
    protected String nombre;
    public abstract void moverse();
}

interface Volador {
    void volar();
}

class AguilaBien extends AveBase implements Volador {
    public void moverse() {
        volar();
    }

    public void volar() {
        System.out.println("El águila vuela");
    }
}

class Pinguino extends AveBase {
    public void moverse() {
        nadar();
    }

    public void nadar() {
        System.out.println("El pingüino nada");
    }
}

// ============================================================================
// 4. PRINCIPIO DE SEGREGACIÓN DE INTERFACES (ISP)
// Los clientes no deben depender de interfaces que no utilizan
// ============================================================================

// ❌ MAL - Interfaz muy grande que obliga a implementar métodos innecesarios
interface TrabajadorMal {
    void trabajar();
    void comer();
    void dormir();
    void cobrarSalario();
}

class EmpleadoHumano implements TrabajadorMal {
    public void trabajar() { System.out.println("Trabajando"); }
    public void comer() { System.out.println("Comiendo"); }
    public void dormir() { System.out.println("Durmiendo"); }
    public void cobrarSalario() { System.out.println("Cobrando"); }
}

class RobotTrabajador implements TrabajadorMal {
    public void trabajar() { System.out.println("Robot trabajando"); }

    // ❌ Los robots no comen, duermen ni cobran salario
    public void comer() {
        throw new UnsupportedOperationException("Los robots no comen");
    }
    public void dormir() {
        throw new UnsupportedOperationException("Los robots no duermen");
    }
    public void cobrarSalario() {
        throw new UnsupportedOperationException("Los robots no cobran");
    }
}

// ✅ BIEN - Interfaces pequeñas y específicas
interface Trabajable {
    void trabajar();
}

interface Alimentable {
    void comer();
}

interface Descansable {
    void dormir();
}

interface Pagable {
    void cobrarSalario();
}

class EmpleadoHumanoBien implements Trabajable, Alimentable, Descansable, Pagable {
    public void trabajar() { System.out.println("Trabajando"); }
    public void comer() { System.out.println("Comiendo"); }
    public void dormir() { System.out.println("Durmiendo"); }
    public void cobrarSalario() { System.out.println("Cobrando"); }
}

class RobotTrabajadorBien implements Trabajable {
    // Solo implementa lo que necesita
    public void trabajar() { System.out.println("Robot trabajando"); }
}

// ============================================================================
// 5. PRINCIPIO DE INVERSIÓN DE DEPENDENCIAS (DIP)
// Depender de abstracciones, no de implementaciones concretas
// ============================================================================

// ❌ MAL - Dependemos de implementaciones concretas
class MySQLDatabase {
    public void guardar(String datos) {
        System.out.println("Guardando en MySQL: " + datos);
    }
}

class UsuarioServiceMal {
    // Dependencia directa de una implementación específica
    private MySQLDatabase db = new MySQLDatabase();

    public void guardarUsuario(String usuario) {
        // Si queremos cambiar a otra BD, debemos modificar esta clase
        db.guardar(usuario);
    }
}

// ✅ BIEN - Dependemos de abstracciones
interface BaseDatos {
    void guardar(String datos);
}

class MySQLDatabaseBien implements BaseDatos {
    public void guardar(String datos) {
        System.out.println("Guardando en MySQL: " + datos);
    }
}

class PostgreSQLDatabase implements BaseDatos {
    public void guardar(String datos) {
        System.out.println("Guardando en PostgreSQL: " + datos);
    }
}

class MongoDBDatabase implements BaseDatos {
    public void guardar(String datos) {
        System.out.println("Guardando en MongoDB: " + datos);
    }
}

class UsuarioService {
    // Dependemos de la abstracción, no de la implementación
    private BaseDatos db;

    // Inyección de dependencias - podemos cambiar la BD sin modificar código
    public UsuarioService(BaseDatos db) {
        this.db = db;
    }

    public void guardarUsuario(String usuario) {
        db.guardar(usuario);
    }
}

// ============================================================================
// CLASE PRINCIPAL CON EJEMPLOS DE USO
// ============================================================================
public class SOLIDPrinciples {
    public static void main(String[] args) {
        System.out.println("=== DEMOSTRACIÓN DE PRINCIPIOS SOLID ===\n");

        // 1. SRP - Responsabilidad Única
        System.out.println("1. PRINCIPIO DE RESPONSABILIDAD ÚNICA:");
        Empleado emp = new Empleado("Juan", 5000);
        EmpleadoRepositorio repo = new EmpleadoRepositorio();
        EmpleadoReporte reporte = new EmpleadoReporte();

        repo.guardar(emp);
        System.out.println(reporte.generar(emp));
        System.out.println();

        // 2. OCP - Abierto/Cerrado
        System.out.println("2. PRINCIPIO ABIERTO/CERRADO:");
        CalculadoraDescuento calcVIP = new CalculadoraDescuento(new DescuentoVIP());
        System.out.println("Descuento VIP: $" + calcVIP.calcular(1000));

        CalculadoraDescuento calcEspecial = new CalculadoraDescuento(new DescuentoEspecial());
        System.out.println("Descuento Especial: $" + calcEspecial.calcular(1000));
        System.out.println();

        // 3. LSP - Sustitución de Liskov
        System.out.println("3. PRINCIPIO DE SUSTITUCIÓN DE LISKOV:");
        AguilaBien aguila = new AguilaBien();
        Pinguino pinguino = new Pinguino();
        aguila.moverse();
        pinguino.moverse();
        System.out.println();

        // 4. ISP - Segregación de Interfaces
        System.out.println("4. PRINCIPIO DE SEGREGACIÓN DE INTERFACES:");
        EmpleadoHumanoBien humano = new EmpleadoHumanoBien();
        RobotTrabajadorBien robot = new RobotTrabajadorBien();
        humano.trabajar();
        robot.trabajar();
        System.out.println();

        // 5. DIP - Inversión de Dependencias
        System.out.println("5. PRINCIPIO DE INVERSIÓN DE DEPENDENCIAS:");
        UsuarioService serviceMySQL = new UsuarioService(new MySQLDatabaseBien());
        serviceMySQL.guardarUsuario("usuario1");

        UsuarioService servicePostgre = new UsuarioService(new PostgreSQLDatabase());
        servicePostgre.guardarUsuario("usuario2");

        UsuarioService serviceMongo = new UsuarioService(new MongoDBDatabase());
        serviceMongo.guardarUsuario("usuario3");
    }
}