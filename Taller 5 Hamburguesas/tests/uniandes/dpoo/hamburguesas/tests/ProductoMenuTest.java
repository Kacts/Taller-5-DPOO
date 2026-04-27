package uniandes.dpoo.hamburguesas.tests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import uniandes.dpoo.hamburguesas.mundo.ProductoMenu;

public class ProductoMenuTest
{
    private ProductoMenu producto1;
    private ProductoMenu producto2;

    @BeforeEach
    public void setUp( )
    {
        producto1 = new ProductoMenu( "Hamburgesa Sencilla", 14000 );
        producto2 = new ProductoMenu( "Papas Medianas", 5500 );
    }

    // Pruebas para getNombre()
    @Test
    public void testGetNombre( )
    {
        assertEquals( "Hamburgesa Sencilla", producto1.getNombre( ) );
        assertEquals( "Papas Medianas", producto2.getNombre( ) );
    }

    // Pruebas para getPrecio()
    @Test
    public void testGetPrecio( )
    {
        assertEquals( 14000, producto1.getPrecio( ) );
        assertEquals( 5500, producto2.getPrecio( ) );
    }

    // Pruebas para generarTextoFactura()
    @Test
    public void testGenerarTextoFactura( )
    {
        String factura1 = producto1.generarTextoFactura( );
        assertTrue( factura1.contains( "Hamburgesa Sencilla" ) );
        assertTrue( factura1.contains( "14000" ) );

        String factura2 = producto2.generarTextoFactura( );
        assertTrue( factura2.contains( "Papas Medianas" ) );
        assertTrue( factura2.contains( "5500" ) );
    }

    // Prueba con precio cero
    @Test
    public void testProductoConPrecioCero( )
    {
        ProductoMenu productoGratis = new ProductoMenu( "Agua", 0 );
        assertEquals( 0, productoGratis.getPrecio( ) );
        String factura = productoGratis.generarTextoFactura( );
        assertTrue( factura.contains( "0" ) );
    }

    // Prueba con nombre especial
    @Test
    public void testProductoConNombreEspecial( )
    {
        ProductoMenu producto = new ProductoMenu( "Combo Especial con Ñ y Caracteres!@#", 25000 );
        assertEquals( "Combo Especial con Ñ y Caracteres!@#", producto.getNombre( ) );
        assertEquals( 25000, producto.getPrecio( ) );
    }

}
