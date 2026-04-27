package uniandes.dpoo.hamburguesas.tests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;

import uniandes.dpoo.hamburguesas.mundo.Combo;
import uniandes.dpoo.hamburguesas.mundo.ProductoMenu;

public class ComboTest
{
    private ProductoMenu hamburguesa;
    private ProductoMenu papas;
    private ProductoMenu gaseosa;
    private Combo combo1;
    private Combo combo2;

    @BeforeEach
    public void setUp( )
    {
        hamburguesa = new ProductoMenu( "Hamburgesa Sencilla", 14000 );
        papas = new ProductoMenu( "Papas Medianas", 5500 );
        gaseosa = new ProductoMenu( "Gaseosa", 5000 );

        ArrayList<ProductoMenu> items1 = new ArrayList<>( );
        items1.add( hamburguesa );
        items1.add( papas );
        items1.add( gaseosa );
        combo1 = new Combo( "Combo Básico", 0.10, items1 ); // 10% descuento

        ArrayList<ProductoMenu> items2 = new ArrayList<>( );
        items2.add( hamburguesa );
        items2.add( papas );
        combo2 = new Combo( "Combo Económico", 0.07, items2 ); // 7% descuento
    }

    // Pruebas para getNombre()
    @Test
    public void testGetNombre( )
    {
        assertEquals( "Combo Básico", combo1.getNombre( ) );
        assertEquals( "Combo Económico", combo2.getNombre( ) );
    }

    // Pruebas para getPrecio()
    @Test
    public void testGetPrecioCombo1( )
    {
        // Precio sin descuento: 14000 + 5500 + 5000 = 24500
        // Precio con 10% descuento: 24500 * 0.90 = 22050
        int precioEsperado = (int) ( ( 14000 + 5500 + 5000 ) * 0.90 );
        assertEquals( precioEsperado, combo1.getPrecio( ) );
    }

    @Test
    public void testGetPrecioCombo2( )
    {
        // Precio sin descuento: 14000 + 5500 = 19500
        // Precio con 7% descuento: 19500 * 0.93 = 18135
        int precioEsperado = (int) ( ( 14000 + 5500 ) * 0.93 );
        assertEquals( precioEsperado, combo2.getPrecio( ) );
    }

    // Pruebas con descuento 0%
    @Test
    public void testComboSinDescuento( )
    {
        ArrayList<ProductoMenu> items = new ArrayList<>( );
        items.add( hamburguesa );
        items.add( papas );
        Combo comboSinDescuento = new Combo( "Combo Sin Descuento", 0.0, items );
        assertEquals( 14000 + 5500, comboSinDescuento.getPrecio( ) );
    }

    // Pruebas con descuento 100% (caso extremo)
    @Test
    public void testComboConDescuentoTotal( )
    {
        ArrayList<ProductoMenu> items = new ArrayList<>( );
        items.add( hamburguesa );
        items.add( papas );
        Combo comboGratis = new Combo( "Combo Gratis", 1.0, items );
        assertEquals( 0, comboGratis.getPrecio( ) );
    }

    // Pruebas para generarTextoFactura()
    @Test
    public void testGenerarTextoFactura( )
    {
        String factura = combo1.generarTextoFactura( );
        assertTrue( factura.contains( "Combo Básico" ) );
        assertTrue( factura.contains( "0.1" ) ); // El descuento
        String precioCombo = String.valueOf( combo1.getPrecio( ) );
        assertTrue( factura.contains( precioCombo ) );
    }

    @Test
    public void testGenerarTextoFacturaCombo2( )
    {
        String factura = combo2.generarTextoFactura( );
        assertTrue( factura.contains( "Combo Económico" ) );
        assertTrue( factura.contains( "0.07" ) ); // El descuento
        String precioCombo = String.valueOf( combo2.getPrecio( ) );
        assertTrue( factura.contains( precioCombo ) );
    }

    // Prueba con un solo producto en el combo
    @Test
    public void testComboConUnProducto( )
    {
        ArrayList<ProductoMenu> items = new ArrayList<>( );
        items.add( hamburguesa );
        Combo comboUnProducto = new Combo( "Combo Individual", 0.20, items );
        int precioEsperado = (int) ( 14000 * 0.80 );
        assertEquals( precioEsperado, comboUnProducto.getPrecio( ) );
    }

}
