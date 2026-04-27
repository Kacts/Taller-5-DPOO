package uniandes.dpoo.hamburguesas.tests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;

import uniandes.dpoo.hamburguesas.mundo.Combo;
import uniandes.dpoo.hamburguesas.mundo.Ingrediente;
import uniandes.dpoo.hamburguesas.mundo.Pedido;
import uniandes.dpoo.hamburguesas.mundo.ProductoMenu;
import uniandes.dpoo.hamburguesas.mundo.ProductoAjustado;

public class PedidoTest
{
    private Pedido pedido1;
    private Pedido pedido2;
    private ProductoMenu hamburguesa;
    private ProductoMenu papas;
    private ProductoMenu gaseosa;

    @BeforeEach
    public void setUp( )
    {
        pedido1 = new Pedido( "Juan García", "Calle 123 #45" );
        pedido2 = new Pedido( "María López", "Carrera 5 #67" );
        hamburguesa = new ProductoMenu( "Hamburgesa Sencilla", 14000 );
        papas = new ProductoMenu( "Papas Medianas", 5500 );
        gaseosa = new ProductoMenu( "Gaseosa", 5000 );
    }

    // Pruebas para getIdPedido()
    @Test
    public void testGetIdPedido( )
    {
        int id1 = pedido1.getIdPedido( );
        int id2 = pedido2.getIdPedido( );
        // Cada pedido debe tener un ID diferente
        assertNotEquals( id1, id2 );
        // El segundo pedido debe tener un ID mayor
        assertTrue( id2 > id1 );
    }

    // Pruebas para getNombreCliente()
    @Test
    public void testGetNombreCliente( )
    {
        assertEquals( "Juan García", pedido1.getNombreCliente( ) );
        assertEquals( "María López", pedido2.getNombreCliente( ) );
    }

    // Pruebas para agregarProducto()
    @Test
    public void testAgregarUnProducto( )
    {
        pedido1.agregarProducto( hamburguesa );
        // El precio total debe ser el del producto más IVA
        int precioEsperado = (int) ( 14000 * 1.19 );
        assertEquals( precioEsperado, pedido1.getPrecioTotalPedido( ) );
    }

    @Test
    public void testAgregarMultiplesProductos( )
    {
        pedido1.agregarProducto( hamburguesa );
        pedido1.agregarProducto( papas );
        pedido1.agregarProducto( gaseosa );
        // Precio neto: 14000 + 5500 + 5000 = 24500
        // IVA: 24500 * 0.19 = 4655
        // Total: 24500 + 4655 = 29155
        int precioNeto = 14000 + 5500 + 5000;
        int iva = (int) ( precioNeto * 0.19 );
        int precioTotal = precioNeto + iva;
        assertEquals( precioTotal, pedido1.getPrecioTotalPedido( ) );
    }

    // Pruebas con ProductoAjustado
    @Test
    public void testAgregarProductoAjustado( )
    {
        ProductoAjustado productoAjustado = new ProductoAjustado( hamburguesa );
        Ingrediente queso = new Ingrediente( "Queso Mozzarella", 2500 );
        productoAjustado.agregarIngrediente( queso );

        pedido1.agregarProducto( productoAjustado );

        // Precio neto: 14000 + 2500 = 16500
        // IVA: 16500 * 0.19 = 3135
        // Total: 16500 + 3135 = 19635
        int precioNeto = 16500;
        int iva = (int) ( precioNeto * 0.19 );
        int precioTotal = precioNeto + iva;
        assertEquals( precioTotal, pedido1.getPrecioTotalPedido( ) );
    }

    // Pruebas con Combo
    @Test
    public void testAgregarCombo( )
    {
        ArrayList<ProductoMenu> items = new ArrayList<>( );
        items.add( hamburguesa );
        items.add( papas );
        items.add( gaseosa );
        Combo combo = new Combo( "Combo Básico", 0.10, items );

        pedido1.agregarProducto( combo );

        // Precio del combo: 24500 * 0.90 = 22050
        // IVA: 22050 * 0.19 = 4189.5 ≈ 4189
        // Total: 22050 + 4189 = 26239
        int precioCombo = combo.getPrecio( );
        int iva = (int) ( precioCombo * 0.19 );
        int precioTotal = precioCombo + iva;
        assertEquals( precioTotal, pedido1.getPrecioTotalPedido( ) );
    }

    // Pruebas para getPrecioTotalPedido()
    @Test
    public void testGetPrecioTotalPedidoVacio( )
    {
        // Un pedido vacío debe tener precio 0
        assertEquals( 0, pedido1.getPrecioTotalPedido( ) );
    }

    @Test
    public void testGetPrecioTotalPedidoConUnProducto( )
    {
        pedido1.agregarProducto( hamburguesa );
        int precioNeto = 14000;
        int iva = (int) ( precioNeto * 0.19 );
        int precioTotal = precioNeto + iva;
        assertEquals( precioTotal, pedido1.getPrecioTotalPedido( ) );
    }

    // Pruebas para generarTextoFactura()
    @Test
    public void testGenerarTextoFacturaVacio( )
    {
        String factura = pedido1.generarTextoFactura( );
        assertTrue( factura.contains( "Juan García" ) );
        assertTrue( factura.contains( "Calle 123 #45" ) );
        assertTrue( factura.contains( "Precio Neto:  0" ) );
        assertTrue( factura.contains( "IVA:          0" ) );
        assertTrue( factura.contains( "Precio Total: 0" ) );
    }

    @Test
    public void testGenerarTextoFacturaConProductos( )
    {
        pedido1.agregarProducto( hamburguesa );
        pedido1.agregarProducto( papas );

        String factura = pedido1.generarTextoFactura( );
        assertTrue( factura.contains( "Juan García" ) );
        assertTrue( factura.contains( "Calle 123 #45" ) );
        assertTrue( factura.contains( "Hamburgesa Sencilla" ) );
        assertTrue( factura.contains( "Papas Medianas" ) );
        assertTrue( factura.contains( "Precio Neto:  " ) );
        assertTrue( factura.contains( "IVA:          " ) );
        assertTrue( factura.contains( "Precio Total: " ) );

        int precioNeto = 14000 + 5500;
        int iva = (int) ( precioNeto * 0.19 );
        int precioTotal = precioNeto + iva;

        assertTrue( factura.contains( String.valueOf( precioNeto ) ) );
        assertTrue( factura.contains( String.valueOf( precioTotal ) ) );
    }

    @Test
    public void testGenerarTextoFacturaConProductoAjustado( )
    {
        ProductoAjustado productoAjustado = new ProductoAjustado( hamburguesa );
        Ingrediente queso = new Ingrediente( "Queso Mozzarella", 2500 );
        productoAjustado.agregarIngrediente( queso );
        pedido1.agregarProducto( productoAjustado );

        String factura = pedido1.generarTextoFactura( );
        assertTrue( factura.contains( "Hamburgesa Sencilla" ) );
        assertTrue( factura.contains( "Queso Mozzarella" ) );
        assertTrue( factura.contains( "+" ) );
    }

    // Pruebas para guardarFactura()
    @Test
    public void testGuardarFactura( ) throws IOException
    {
        pedido1.agregarProducto( hamburguesa );
        pedido1.agregarProducto( papas );

        // Crear el directorio de facturas si no existe
        File carpetaFacturas = new File( "./facturas/" );
        if( !carpetaFacturas.exists( ) )
        {
            carpetaFacturas.mkdirs( );
        }

        // Guardar la factura
        File archivoFactura = new File( "./facturas/factura_test_" + System.currentTimeMillis( ) + ".txt" );
        pedido1.guardarFactura( archivoFactura );

        // Verificar que el archivo existe
        assertTrue( archivoFactura.exists( ) );

        // Leer el contenido del archivo
        String contenido = new String( Files.readAllBytes( archivoFactura.toPath( ) ) );

        // Verificar que el contenido es el esperado
        assertTrue( contenido.contains( "Juan García" ) );
        assertTrue( contenido.contains( "Calle 123 #45" ) );
        assertTrue( contenido.contains( "Hamburgesa Sencilla" ) );
        assertTrue( contenido.contains( "Papas Medianas" ) );

        // Limpiar: eliminar el archivo de prueba
        archivoFactura.delete( );
    }

    // Prueba de incremento de ID
    @Test
    public void testIDsIncrementales( )
    {
        Pedido p1 = new Pedido( "Cliente 1", "Dirección 1" );
        Pedido p2 = new Pedido( "Cliente 2", "Dirección 2" );
        Pedido p3 = new Pedido( "Cliente 3", "Dirección 3" );

        int id1 = p1.getIdPedido( );
        int id2 = p2.getIdPedido( );
        int id3 = p3.getIdPedido( );

        assertTrue( id2 > id1 );
        assertTrue( id3 > id2 );
    }

}
