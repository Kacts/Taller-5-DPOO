package uniandes.dpoo.hamburguesas.tests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import uniandes.dpoo.hamburguesas.mundo.Ingrediente;
import uniandes.dpoo.hamburguesas.mundo.ProductoMenu;
import uniandes.dpoo.hamburguesas.mundo.ProductoAjustado;

public class ProductoAjustadoTest
{
    private ProductoMenu productoBase;
    private ProductoAjustado productoAjustado;
    private Ingrediente queso;
    private Ingrediente tomate;
    private Ingrediente lechuga;

    @BeforeEach
    public void setUp( )
    {
        productoBase = new ProductoMenu( "Hamburgesa Sencilla", 14000 );
        productoAjustado = new ProductoAjustado( productoBase );
        queso = new Ingrediente( "Queso Mozzarella", 2500 );
        tomate = new Ingrediente( "Tomate", 1000 );
        lechuga = new Ingrediente( "Lechuga", 1000 );
    }

    // Pruebas para getNombre()
    @Test
    public void testGetNombre( )
    {
        assertEquals( "Hamburgesa Sencilla", productoAjustado.getNombre( ) );
    }

    // Pruebas para getPrecio() sin ajustes
    @Test
    public void testGetPrecioSinAjustes( )
    {
        assertEquals( 14000, productoAjustado.getPrecio( ) );
    }

    // Pruebas para agregarIngrediente() y getPrecio()
    @Test
    public void testAgregarUnIngrediente( )
    {
        productoAjustado.agregarIngrediente( queso );
        assertEquals( 14000 + 2500, productoAjustado.getPrecio( ) );
    }

    @Test
    public void testAgregarMultiplesIngredientes( )
    {
        productoAjustado.agregarIngrediente( queso );
        productoAjustado.agregarIngrediente( tomate );
        productoAjustado.agregarIngrediente( lechuga );
        assertEquals( 14000 + 2500 + 1000 + 1000, productoAjustado.getPrecio( ) );
    }

    @Test
    public void testAgregarMismoIngredienteDosVeces( )
    {
        productoAjustado.agregarIngrediente( queso );
        productoAjustado.agregarIngrediente( queso );
        assertEquals( 14000 + 2500 + 2500, productoAjustado.getPrecio( ) );
    }

    // Pruebas para eliminarIngrediente()
    @Test
    public void testEliminarIngrediente( )
    {
        productoAjustado.eliminarIngrediente( tomate );
        // El precio no cambia al eliminar un ingrediente
        assertEquals( 14000, productoAjustado.getPrecio( ) );
    }

    @Test
    public void testEliminarMultiplesIngredientes( )
    {
        productoAjustado.eliminarIngrediente( tomate );
        productoAjustado.eliminarIngrediente( lechuga );
        assertEquals( 14000, productoAjustado.getPrecio( ) );
    }

    // Pruebas para generarTextoFactura()
    @Test
    public void testGenerarTextoFacturaSinAjustes( )
    {
        String factura = productoAjustado.generarTextoFactura( );
        assertTrue( factura.contains( "Hamburgesa Sencilla" ) );
        assertTrue( factura.contains( "14000" ) );
    }

    @Test
    public void testGenerarTextoFacturaConAgregados( )
    {
        productoAjustado.agregarIngrediente( queso );
        productoAjustado.agregarIngrediente( tomate );
        String factura = productoAjustado.generarTextoFactura( );
        assertTrue( factura.contains( "Hamburgesa Sencilla" ) );
        assertTrue( factura.contains( "Queso Mozzarella" ) );
        assertTrue( factura.contains( "Tomate" ) );
        assertTrue( factura.contains( "2500" ) );
        assertTrue( factura.contains( "1000" ) );
        assertTrue( factura.contains( String.valueOf( 14000 + 2500 + 1000 ) ) );
    }

    @Test
    public void testGenerarTextoFacturaConEliminados( )
    {
        productoAjustado.eliminarIngrediente( tomate );
        String factura = productoAjustado.generarTextoFactura( );
        assertTrue( factura.contains( "Hamburgesa Sencilla" ) );
        assertTrue( factura.contains( "Tomate" ) );
        assertTrue( factura.contains( "-" ) );
    }

    @Test
    public void testGenerarTextoFacturaConAgregadosYEliminados( )
    {
        productoAjustado.agregarIngrediente( queso );
        productoAjustado.eliminarIngrediente( tomate );
        String factura = productoAjustado.generarTextoFactura( );
        assertTrue( factura.contains( "Hamburgesa Sencilla" ) );
        assertTrue( factura.contains( "Queso Mozzarella" ) );
        assertTrue( factura.contains( "+" ) );
        assertTrue( factura.contains( "Tomate" ) );
        assertTrue( factura.contains( "-" ) );
        assertTrue( factura.contains( String.valueOf( 14000 + 2500 ) ) );
    }

}
