package uniandes.dpoo.hamburguesas.tests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.io.IOException;

import uniandes.dpoo.hamburguesas.excepciones.NoHayPedidoEnCursoException;
import uniandes.dpoo.hamburguesas.excepciones.YaHayUnPedidoEnCursoException;
import uniandes.dpoo.hamburguesas.mundo.Restaurante;
import uniandes.dpoo.hamburguesas.mundo.ProductoMenu;
import uniandes.dpoo.hamburguesas.mundo.ProductoAjustado;
import uniandes.dpoo.hamburguesas.mundo.Ingrediente;
import uniandes.dpoo.hamburguesas.mundo.Pedido;
import uniandes.dpoo.hamburguesas.mundo.Combo;

public class RestauranteTest
{
    private Restaurante restaurante;
    private File archivoIngredientes;
    private File archivoMenu;
    private File archivoCombos;

    @BeforeEach
    public void setUp( )
    {
        restaurante = new Restaurante( );
        archivoIngredientes = new File( "./data/ingredientes.txt" );
        archivoMenu = new File( "./data/menu.txt" );
        archivoCombos = new File( "./data/combos.txt" );
    }

    // Pruebas para constructor
    @Test
    public void testConstructor( )
    {
        Restaurante r = new Restaurante( );
        assertNotNull( r );
        assertTrue( r.getMenuBase( ).isEmpty( ) );
        assertTrue( r.getMenuCombos( ).isEmpty( ) );
        assertTrue( r.getIngredientes( ).isEmpty( ) );
        assertTrue( r.getPedidos( ).isEmpty( ) );
        assertNull( r.getPedidoEnCurso( ) );
    }

    // Pruebas para cargarInformacionRestaurante()
    @Test
    public void testCargarInformacionRestaurante( ) throws Exception
    {
        restaurante.cargarInformacionRestaurante( archivoIngredientes, archivoMenu, archivoCombos );

        // Verificar que se cargaron los datos
        assertFalse( restaurante.getIngredientes( ).isEmpty( ) );
        assertFalse( restaurante.getMenuBase( ).isEmpty( ) );
        assertFalse( restaurante.getMenuCombos( ).isEmpty( ) );

        // Verificar algunos ingredientes específicos
        boolean tieneQueso = false;
        for( Ingrediente ing : restaurante.getIngredientes( ) )
        {
            if( ing.getNombre( ).equals( "queso mozzarella" ) )
            {
                tieneQueso = true;
                assertEquals( 2500, ing.getCostoAdicional( ) );
            }
        }
        assertTrue( tieneQueso );

        // Verificar algunos productos específicos
        boolean tieneCorral = false;
        for( ProductoMenu prod : restaurante.getMenuBase( ) )
        {
            if( prod.getNombre( ).equals( "corral" ) )
            {
                tieneCorral = true;
                assertEquals( 14000, prod.getPrecio( ) );
            }
        }
        assertTrue( tieneCorral );

        // Verificar algunos combos específicos
        boolean tieneComboCorral = false;
        for( Combo combo : restaurante.getMenuCombos( ) )
        {
            if( combo.getNombre( ).equals( "combo corral" ) )
            {
                tieneComboCorral = true;
            }
        }
        assertTrue( tieneComboCorral );
    }

    // Pruebas para iniciarPedido()
    @Test
    public void testIniciarPedidoNuevo( ) throws YaHayUnPedidoEnCursoException
    {
        assertNull( restaurante.getPedidoEnCurso( ) );
        restaurante.iniciarPedido( "Juan García", "Calle 123" );
        assertNotNull( restaurante.getPedidoEnCurso( ) );
        assertEquals( "Juan García", restaurante.getPedidoEnCurso( ).getNombreCliente( ) );
    }

    @Test
    public void testIniciarPedidoYaHayUnoPendiente( ) throws YaHayUnPedidoEnCursoException
    {
        restaurante.iniciarPedido( "Juan García", "Calle 123" );
        // Intentar iniciar otro pedido debe lanzar excepción
        assertThrows( YaHayUnPedidoEnCursoException.class, () -> {
            restaurante.iniciarPedido( "María López", "Carrera 5" );
        } );
    }

    // Pruebas para getPedidoEnCurso()
    @Test
    public void testGetPedidoEnCursoNull( )
    {
        assertNull( restaurante.getPedidoEnCurso( ) );
    }

    @Test
    public void testGetPedidoEnCursoValido( ) throws YaHayUnPedidoEnCursoException
    {
        restaurante.iniciarPedido( "Juan García", "Calle 123" );
        Pedido pedido = restaurante.getPedidoEnCurso( );
        assertNotNull( pedido );
        assertEquals( "Juan García", pedido.getNombreCliente( ) );
    }

    // Pruebas para cerrarYGuardarPedido()
    @Test
    public void testCerrarYGuardarPedidoSinPedidoEnCurso( )
    {
        assertThrows( NoHayPedidoEnCursoException.class, () -> {
            restaurante.cerrarYGuardarPedido( );
        } );
    }

    @Test
    public void testCerrarYGuardarPedidoConPedidoEnCurso( ) throws YaHayUnPedidoEnCursoException, IOException, NoHayPedidoEnCursoException
    {
        restaurante.iniciarPedido( "Juan García", "Calle 123" );
        Pedido pedido = restaurante.getPedidoEnCurso( );
        int idPedido = pedido.getIdPedido( );

        restaurante.cerrarYGuardarPedido( );

        // Verificar que el pedido fue guardado
        assertTrue( restaurante.getPedidos( ).contains( pedido ) );
        // Verificar que ya no hay pedido en curso
        assertNull( restaurante.getPedidoEnCurso( ) );

        // Verificar que se creó el archivo de factura
        File archivoFactura = new File( "./facturas/factura_" + idPedido + ".txt" );
        assertTrue( archivoFactura.exists( ) );
    }

    // Pruebas para getPedidos()
    @Test
    public void testGetPedidosVacio( )
    {
        assertTrue( restaurante.getPedidos( ).isEmpty( ) );
    }

    @Test
    public void testGetPedidosConPedidos( ) throws YaHayUnPedidoEnCursoException, IOException, NoHayPedidoEnCursoException
    {
        restaurante.iniciarPedido( "Juan García", "Calle 123" );
        restaurante.cerrarYGuardarPedido( );

        restaurante.iniciarPedido( "María López", "Carrera 5" );
        restaurante.cerrarYGuardarPedido( );

        assertEquals( 2, restaurante.getPedidos( ).size( ) );
    }

    // Pruebas para getMenuBase()
    @Test
    public void testGetMenuBaseVacio( )
    {
        assertTrue( restaurante.getMenuBase( ).isEmpty( ) );
    }

    @Test
    public void testGetMenuBaseConDatos( ) throws Exception
    {
        restaurante.cargarInformacionRestaurante( archivoIngredientes, archivoMenu, archivoCombos );
        assertFalse( restaurante.getMenuBase( ).isEmpty( ) );
        // Debe haber al menos 20 productos según el archivo
        assertTrue( restaurante.getMenuBase( ).size( ) >= 20 );
    }

    // Pruebas para getMenuCombos()
    @Test
    public void testGetMenuCombosVacio( )
    {
        assertTrue( restaurante.getMenuCombos( ).isEmpty( ) );
    }

    @Test
    public void testGetMenuCombosConDatos( ) throws Exception
    {
        restaurante.cargarInformacionRestaurante( archivoIngredientes, archivoMenu, archivoCombos );
        assertFalse( restaurante.getMenuCombos( ).isEmpty( ) );
        // Debe haber al menos 4 combos según el archivo
        assertTrue( restaurante.getMenuCombos( ).size( ) >= 4 );
    }

    // Pruebas para getIngredientes()
    @Test
    public void testGetIngredientesVacio( )
    {
        assertTrue( restaurante.getIngredientes( ).isEmpty( ) );
    }

    @Test
    public void testGetIngredientesConDatos( ) throws Exception
    {
        restaurante.cargarInformacionRestaurante( archivoIngredientes, archivoMenu, archivoCombos );
        assertFalse( restaurante.getIngredientes( ).isEmpty( ) );
        // Debe haber al menos 15 ingredientes según el archivo
        assertTrue( restaurante.getIngredientes( ).size( ) >= 15 );
    }

    // Pruebas de flujo completo
    @Test
    public void testFlujoCompletoRestaurante( ) throws Exception
    {
        // Cargar información
        restaurante.cargarInformacionRestaurante( archivoIngredientes, archivoMenu, archivoCombos );

        // Iniciar pedido
        restaurante.iniciarPedido( "Juan García", "Calle 123" );
        Pedido pedido = restaurante.getPedidoEnCurso( );
        assertNotNull( pedido );

        // Agregar productos al pedido
        ProductoMenu producto = restaurante.getMenuBase( ).get( 0 );
        pedido.agregarProducto( producto );

        Combo combo = restaurante.getMenuCombos( ).get( 0 );
        pedido.agregarProducto( combo );

        // Verificar que el pedido tiene productos
        assertTrue( pedido.getPrecioTotalPedido( ) > 0 );

        // Cerrar pedido
        int idPedido = pedido.getIdPedido( );
        restaurante.cerrarYGuardarPedido( );

        // Verificar que el pedido se cerró correctamente
        assertNull( restaurante.getPedidoEnCurso( ) );
        assertTrue( restaurante.getPedidos( ).contains( pedido ) );
        File archivoFactura = new File( "./facturas/factura_" + idPedido + ".txt" );
        assertTrue( archivoFactura.exists( ) );
    }

    // Pruebas de múltiples pedidos
    @Test
    public void testMultiplesPedidos( ) throws YaHayUnPedidoEnCursoException, IOException, NoHayPedidoEnCursoException
    {
        for( int i = 0; i < 5; i++ )
        {
            restaurante.iniciarPedido( "Cliente " + i, "Dirección " + i );
            restaurante.cerrarYGuardarPedido( );
        }

        assertEquals( 5, restaurante.getPedidos( ).size( ) );
    }

    // Pruebas con productos ajustados
    @Test
    public void testPedidoConProductoAjustado( ) throws Exception, YaHayUnPedidoEnCursoException, IOException, NoHayPedidoEnCursoException
    {
        restaurante.cargarInformacionRestaurante( archivoIngredientes, archivoMenu, archivoCombos );

        restaurante.iniciarPedido( "Juan García", "Calle 123" );
        Pedido pedido = restaurante.getPedidoEnCurso( );

        // Obtener un producto base y ajustarlo
        ProductoMenu productoBase = restaurante.getMenuBase( ).get( 0 );
        ProductoAjustado productoAjustado = new ProductoAjustado( productoBase );

        // Agregar un ingrediente
        Ingrediente ingrediente = restaurante.getIngredientes( ).get( 0 );
        productoAjustado.agregarIngrediente( ingrediente );

        // Agregar el producto ajustado al pedido
        pedido.agregarProducto( productoAjustado );

        // Verificar que el precio incluye el ingrediente adicional
        int precioEsperado = (int) ( ( productoBase.getPrecio( ) + ingrediente.getCostoAdicional( ) ) * 1.19 );
        assertEquals( precioEsperado, pedido.getPrecioTotalPedido( ) );

        // Cerrar el pedido
        restaurante.cerrarYGuardarPedido( );
        assertNull( restaurante.getPedidoEnCurso( ) );
    }

}
