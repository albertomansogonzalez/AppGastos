package com.example.appgastos.ui.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.SendToMobile
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddCard
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Chair
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Commute
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Euro
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalBar
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material.icons.filled.LocalTaxi
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.Train
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.Work
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.appgastos.data.model.TipoTransaccion

data class IconoCatalogo(
    val id: String,
    val nombre: String,
    val grupo: String,
    val tags: List<String>,
    val icon: ImageVector,
    val color: Color,
    val tipo: TipoTransaccion
)

object CatalogoIconos {

    val LISTA_ICONOS: List<IconoCatalogo> = listOf(
        // ===========================
        // ICONOS DE GASTOS
        // ===========================

        // Comida y Bebida
        IconoCatalogo("manzana", "Alimentación", "Comida", listOf("alimentacion", "comida", "fruta", "manzana", "mercado"), ManzanaIcon, Color(0xFFE53935), TipoTransaccion.GASTO),
        IconoCatalogo("restaurant", "Restaurante", "Comida", listOf("restaurante", "bar", "cenar", "comida", "plato"), Icons.Default.Restaurant, Color(0xFFE11D48), TipoTransaccion.GASTO),
        IconoCatalogo("fastfood", "Comida rápida", "Comida", listOf("fastfood", "hamburguesa", "pizza", "burger"), Icons.Default.Fastfood, Color(0xFFF59E0B), TipoTransaccion.GASTO),
        IconoCatalogo("cafe", "Café", "Comida", listOf("cafe", "cafeteria", "desayuno", "bar"), Icons.Default.LocalCafe, Color(0xFF8D6E63), TipoTransaccion.GASTO),
        IconoCatalogo("bar", "Bar / Copas", "Comida", listOf("bar", "copas", "cerveza", "vino", "fiesta"), Icons.Default.LocalBar, Color(0xFF8B5CF6), TipoTransaccion.GASTO),
        IconoCatalogo("supermercado", "Supermercado", "Comida", listOf("supermercado", "compra", "carrito", "tienda"), Icons.Default.ShoppingCart, Color(0xFF10B981), TipoTransaccion.GASTO),
        IconoCatalogo("cocina", "Cocina", "Comida", listOf("cocina", "nevera", "electrodomestico"), Icons.Default.Kitchen, Color(0xFF06B6D4), TipoTransaccion.GASTO),

        // Transporte y Vehículos
        IconoCatalogo("coche", "Coche", "Transporte", listOf("coche", "auto", "vehiculo", "conducir", "transporte"), Icons.Default.DirectionsCar, Color(0xFF0284C7), TipoTransaccion.GASTO),
        IconoCatalogo("gasolina", "Gasolina", "Transporte", listOf("gasolina", "combustible", "gasoil", "diesel", "surtidor"), Icons.Default.LocalGasStation, Color(0xFFEA580C), TipoTransaccion.GASTO),
        IconoCatalogo("autobus", "Autobús", "Transporte", listOf("autobus", "bus", "transporte", "viaje"), Icons.Default.DirectionsBus, Color(0xFF3B82F6), TipoTransaccion.GASTO),
        IconoCatalogo("tren", "Tren / Metro", "Transporte", listOf("tren", "metro", "renfe", "cercanias"), Icons.Default.Train, Color(0xFF6366F1), TipoTransaccion.GASTO),
        IconoCatalogo("avion", "Avión", "Transporte", listOf("avion", "vuelo", "viaje", "vacaciones"), Icons.Default.Flight, Color(0xFF0EA5E9), TipoTransaccion.GASTO),
        IconoCatalogo("moto", "Moto / Bici", "Transporte", listOf("moto", "motocicleta", "bici", "bicicleta"), Icons.Default.TwoWheeler, Color(0xFF14B8A6), TipoTransaccion.GASTO),
        IconoCatalogo("commute", "Desplazamiento", "Transporte", listOf("trayecto", "desplazamiento", "movilidad"), Icons.Default.Commute, Color(0xFF475569), TipoTransaccion.GASTO),
        IconoCatalogo("parking", "Parking", "Transporte", listOf("parking", "aparcamiento", "garaje", "estacionamiento", "ora", "zona azul"), Icons.Default.LocalParking, Color(0xFF1D4ED8), TipoTransaccion.GASTO),
        IconoCatalogo("taxi", "Taxi / VTC", "Transporte", listOf("taxi", "vtc", "uber", "cabify", "bolt", "transporte"), Icons.Default.LocalTaxi, Color(0xFFEAB308), TipoTransaccion.GASTO),

        // Hogar y Servicios
        IconoCatalogo("hogar", "Hogar", "Hogar", listOf("hogar", "casa", "piso", "alquiler", "hipoteca"), Icons.Default.Home, Color(0xFFD97706), TipoTransaccion.GASTO),
        IconoCatalogo("muebles", "Muebles", "Hogar", listOf("muebles", "mueble", "sofa", "silla", "ikea", "decoracion", "mesa", "casa"), Icons.Default.Chair, Color(0xFFB45309), TipoTransaccion.GASTO),
        IconoCatalogo("herramientas", "Bricolaje", "Hogar", listOf("herramientas", "reparacion", "bricolaje", "taller"), Icons.Default.Build, Color(0xFF78716C), TipoTransaccion.GASTO),
        IconoCatalogo("electricidad", "Luz", "Hogar", listOf("luz", "electricidad", "energia", "bombilla", "factura"), Icons.Default.Lightbulb, Color(0xFFEAB308), TipoTransaccion.GASTO),
        IconoCatalogo("agua", "Agua", "Hogar", listOf("agua", "factura", "consumo"), Icons.Default.WaterDrop, Color(0xFF0284C7), TipoTransaccion.GASTO),
        IconoCatalogo("energia", "Energía / Gas", "Hogar", listOf("gas", "energia", "potencia", "luz"), Icons.Default.Bolt, Color(0xFFF97316), TipoTransaccion.GASTO),
        IconoCatalogo("wifi", "Internet / Wifi", "Hogar", listOf("internet", "wifi", "fibra", "red", "datos"), Icons.Default.Wifi, Color(0xFF2563EB), TipoTransaccion.GASTO),
        IconoCatalogo("planta", "Plantas / Jardín", "Hogar", listOf("planta", "plantas", "jardin", "flores", "flor", "botanica", "terraza"), Icons.Default.LocalFlorist, Color(0xFF16A34A), TipoTransaccion.GASTO),

        // Ocio y Deporte
        IconoCatalogo("cine", "Cine / Series", "Ocio", listOf("cine", "pelicula", "serie", "netflix", "hbo"), Icons.Default.Movie, Color(0xFF7C3AED), TipoTransaccion.GASTO),
        IconoCatalogo("videojuegos", "Videojuegos", "Ocio", listOf("videojuegos", "juegos", "consola", "play", "steam"), Icons.Default.SportsEsports, Color(0xFFEC4899), TipoTransaccion.GASTO),
        IconoCatalogo("musica", "Música", "Ocio", listOf("musica", "concierto", "cancion", "spotify"), Icons.Default.MusicNote, Color(0xFFF43F5E), TipoTransaccion.GASTO),
        IconoCatalogo("gym", "Gimnasio", "Ocio", listOf("gimnasio", "gym", "pesas", "fitness", "deporte"), Icons.Default.FitnessCenter, Color(0xFFD97706), TipoTransaccion.GASTO),
        IconoCatalogo("deporte", "Deporte", "Ocio", listOf("deporte", "futbol", "partido", "balon"), Icons.Default.SportsSoccer, Color(0xFF16A34A), TipoTransaccion.GASTO),

        // Compras y Ropa
        IconoCatalogo("compras", "Compras", "Compras", listOf("compras", "bolsa", "tienda", "centro comercial"), Icons.Default.ShoppingBag, Color(0xFF059669), TipoTransaccion.GASTO),
        IconoCatalogo("ropa", "Ropa / Moda", "Compras", listOf("ropa", "moda", "vestir", "zapatos", "calzado"), Icons.Default.Checkroom, Color(0xFFC026D3), TipoTransaccion.GASTO),
        IconoCatalogo("regalo", "Regalo", "Compras", listOf("regalo", "cumpleaños", "fiesta", "detalle"), Icons.Default.CardGiftcard, Color(0xFFEC4899), TipoTransaccion.GASTO),
        IconoCatalogo("tecnologia", "Tecnología", "Compras", listOf("tecnologia", "ordenador", "movil", "electronica", "gadget"), Icons.Default.Devices, Color(0xFF2563EB), TipoTransaccion.GASTO),
        IconoCatalogo("movil", "Móvil / Teléfono", "Compras", listOf("movil", "telefono", "smartphone", "linea", "tarifa", "llamadas", "celular"), Icons.Default.Smartphone, Color(0xFF3B82F6), TipoTransaccion.GASTO),
        IconoCatalogo("tienda", "Tienda", "Compras", listOf("tienda", "comercio", "negocio", "local"), Icons.Default.Store, Color(0xFF0891B2), TipoTransaccion.GASTO),
        IconoCatalogo("diamante", "Lujo / Joya", "Compras", listOf("joya", "diamante", "lujo", "joyeria"), Icons.Default.Diamond, Color(0xFF38BDF8), TipoTransaccion.GASTO),

        // Finanzas (Gasto)
        IconoCatalogo("ahorro", "Ahorro", "Finanzas", listOf("ahorro", "cerdito", "hucha", "guardar", "banco"), Icons.Default.Savings, Color(0xFF0D9488), TipoTransaccion.GASTO),
        IconoCatalogo("recibo", "Recibo", "Finanzas", listOf("recibo", "factura", "ticket", "cuenta"), Icons.Default.Receipt, Color(0xFF64748B), TipoTransaccion.GASTO),
        IconoCatalogo("factura_larga", "Factura", "Finanzas", listOf("factura", "extracto", "recibo"), Icons.AutoMirrored.Filled.ReceiptLong, Color(0xFF475569), TipoTransaccion.GASTO),
        IconoCatalogo("bajada", "Gasto", "Finanzas", listOf("gasto", "bajada", "descenso", "perdida"), Icons.AutoMirrored.Filled.TrendingDown, Color(0xFFDC2626), TipoTransaccion.GASTO),

        // Salud y Cuidado
        IconoCatalogo("salud", "Salud / Farmacia", "Salud", listOf("salud", "medico", "farmacia", "medicina"), Icons.Default.MedicalServices, Color(0xFFDC2626), TipoTransaccion.GASTO),
        IconoCatalogo("hospital", "Hospital", "Salud", listOf("hospital", "clinica", "urgencias", "doctor"), Icons.Default.LocalHospital, Color(0xFFEF4444), TipoTransaccion.GASTO),
        IconoCatalogo("spa", "Spa / Belleza", "Salud", listOf("spa", "belleza", "peluqueria", "relax", "masaje"), Icons.Default.Spa, Color(0xFFDB2777), TipoTransaccion.GASTO),
        IconoCatalogo("peluqueria", "Peluquería", "Salud", listOf("peluqueria", "barberia", "corte", "pelo", "barba", "peinado", "estetica"), Icons.Default.ContentCut, Color(0xFF8B5CF6), TipoTransaccion.GASTO),

        // Educación y Familia
        IconoCatalogo("educacion", "Educación", "Familia", listOf("educacion", "universidad", "colegio", "estudios", "curso"), Icons.Default.School, Color(0xFF1D4ED8), TipoTransaccion.GASTO),
        IconoCatalogo("bebe", "Bebé / Niños", "Familia", listOf("bebe", "niño", "niña", "hijo", "infantil", "guarderia", "maternidad"), Icons.Default.ChildCare, Color(0xFFF472B6), TipoTransaccion.GASTO),
        IconoCatalogo("libro", "Libros", "Familia", listOf("libro", "lectura", "biblioteca", "estudio"), Icons.Default.Book, Color(0xFF9333EA), TipoTransaccion.GASTO),
        IconoCatalogo("mascotas", "Mascotas", "Familia", listOf("mascotas", "perro", "gato", "veterinario", "animales"), Icons.Default.Pets, Color(0xFFD97706), TipoTransaccion.GASTO),
        IconoCatalogo("donaciones", "Donaciones / ONG", "Familia", listOf("donaciones", "ong", "caridad", "ayuda", "corazon"), Icons.Default.VolunteerActivism, Color(0xFF14B8A6), TipoTransaccion.GASTO),

        // Varios y Otros
        IconoCatalogo("estrella", "Favorito", "Otros", listOf("estrella", "favorito", "especial", "destacado"), Icons.Default.Star, Color(0xFFEAB308), TipoTransaccion.GASTO),
        IconoCatalogo("corazon", "Interés", "Otros", listOf("corazon", "amor", "salud", "gusto"), Icons.Default.Favorite, Color(0xFFE11D48), TipoTransaccion.GASTO),
        IconoCatalogo("celebracion", "Celebración", "Otros", listOf("celebracion", "fiesta", "evento", "aniversario"), Icons.Default.Celebration, Color(0xFFF59E0B), TipoTransaccion.GASTO),
        IconoCatalogo("etiqueta", "Etiqueta", "Otros", listOf("etiqueta", "tag", "categoria"), Icons.Default.Tag, Color(0xFF6B7280), TipoTransaccion.GASTO),
        IconoCatalogo("brujula", "Explorar", "Otros", listOf("brujula", "viaje", "explorar", "aventura"), Icons.Default.Explore, Color(0xFF0284C7), TipoTransaccion.GASTO),
        IconoCatalogo("bandera", "Meta", "Otros", listOf("bandera", "meta", "objetivo"), Icons.Default.Flag, Color(0xFFDC2626), TipoTransaccion.GASTO),
        IconoCatalogo("otros", "Otros", "Otros", listOf("otros", "puntos", "general", "varios"), Icons.Default.MoreHoriz, Color(0xFF64748B), TipoTransaccion.GASTO),

        // ===========================
        // ICONOS DE INGRESOS
        // ===========================

        // Trabajo
        IconoCatalogo("nomina", "Nómina / Sueldo", "Trabajo", listOf("nomina", "sueldo", "salario", "pago", "ingreso"), Icons.Default.Payments, Color(0xFF047857), TipoTransaccion.INGRESO),
        IconoCatalogo("trabajo", "Trabajo / Freelance", "Trabajo", listOf("trabajo", "oficina", "empleo", "negocios", "freelance"), Icons.Default.Work, Color(0xFF4F46E5), TipoTransaccion.INGRESO),
        IconoCatalogo("venta", "Ventas", "Trabajo", listOf("venta", "ventas", "wallapop", "vinted", "segunda mano", "ingreso"), Icons.Default.Sell, Color(0xFF059669), TipoTransaccion.INGRESO),

        // Finanzas (Ingreso)
        IconoCatalogo("banco", "Banco", "Finanzas", listOf("banco", "transferencia", "gobierno", "cajero"), Icons.Default.AccountBalance, Color(0xFF1E40AF), TipoTransaccion.INGRESO),
        IconoCatalogo("transferencia", "Transferencia", "Finanzas", listOf("transferencia", "traspaso", "banco", "envio", "abono"), Icons.Default.SwapHoriz, Color(0xFF0284C7), TipoTransaccion.INGRESO),
        IconoCatalogo("bizum", "Bizum", "Finanzas", listOf("bizum", "movil", "pago", "envio", "cobro"), Icons.AutoMirrored.Filled.SendToMobile, Color(0xFF06B6D4), TipoTransaccion.INGRESO),
        IconoCatalogo("devolucion", "Devolución", "Finanzas", listOf("devolucion", "reembolso", "retorno", "abono", "cambio"), Icons.Default.CurrencyExchange, Color(0xFF0EA5E9), TipoTransaccion.INGRESO),
        IconoCatalogo("intereses", "Intereses", "Finanzas", listOf("intereses", "interes", "rendimiento", "inversion", "deposito", "dividendo", "porcentaje"), Icons.Default.Percent, Color(0xFF0D9488), TipoTransaccion.INGRESO),
        IconoCatalogo("inversion", "Inversión", "Finanzas", listOf("inversion", "bolsa", "acciones", "ganancia", "dividendo", "cripto"), Icons.Default.MonetizationOn, Color(0xFF15803D), TipoTransaccion.INGRESO),
        IconoCatalogo("ingreso", "Ingreso", "Finanzas", listOf("ingreso", "subida", "beneficio", "crecimiento"), Icons.AutoMirrored.Filled.TrendingUp, Color(0xFF16A34A), TipoTransaccion.INGRESO),
        IconoCatalogo("abono", "Abono / Tarjeta", "Finanzas", listOf("abono", "tarjeta", "cashback", "recarga", "ingreso"), Icons.Default.AddCard, Color(0xFF2563EB), TipoTransaccion.INGRESO),

        // Efectivo
        IconoCatalogo("dinero", "Dinero", "Efectivo", listOf("dinero", "moneda", "euro", "efectivo", "cash"), Icons.Default.Paid, Color(0xFF15803D), TipoTransaccion.INGRESO),
        IconoCatalogo("euro", "Euros", "Efectivo", listOf("euro", "euros", "efectivo", "moneda", "cash", "dinero"), Icons.Default.Euro, Color(0xFF10B981), TipoTransaccion.INGRESO),
        IconoCatalogo("cartera", "Cartera", "Efectivo", listOf("cartera", "billetera", "dinero", "efectivo"), Icons.Default.AccountBalanceWallet, Color(0xFF92400E), TipoTransaccion.INGRESO),

        // Extras
        IconoCatalogo("premio", "Premio / Bonus", "Extras", listOf("premio", "bonus", "extra", "loteria", "paga extra", "logro"), Icons.Default.EmojiEvents, Color(0xFFEAB308), TipoTransaccion.INGRESO),
        IconoCatalogo("recompensa", "Recompensa", "Extras", listOf("recompensa", "bono", "cupon", "cashback", "regalo recibido"), Icons.Default.Redeem, Color(0xFFEC4899), TipoTransaccion.INGRESO),
        IconoCatalogo("otros_ingreso", "Otros ingresos", "Extras", listOf("otros", "general", "varios", "ingreso"), Icons.Default.MoreHoriz, Color(0xFF64748B), TipoTransaccion.INGRESO)
    )

    val LISTA_ICONOS_GASTO: List<IconoCatalogo> = LISTA_ICONOS.filter { it.tipo == TipoTransaccion.GASTO }
    val LISTA_ICONOS_INGRESO: List<IconoCatalogo> = LISTA_ICONOS.filter { it.tipo == TipoTransaccion.INGRESO }

    val MAPA_CATALOGO: Map<String, IconoCatalogo> = LISTA_ICONOS.associateBy { it.id }
    val MAPA_ICONOS: Map<String, ImageVector> = LISTA_ICONOS.associate { it.id to it.icon }

    fun iconosParaTipo(esGasto: Boolean): List<IconoCatalogo> =
        if (esGasto) LISTA_ICONOS_GASTO else LISTA_ICONOS_INGRESO

    fun gruposParaTipo(esGasto: Boolean): List<String> =
        listOf("Todos") + iconosParaTipo(esGasto).map { it.grupo }.distinct()

    fun esIconoValidoParaTipo(id: String?, esGasto: Boolean): Boolean {
        if (id.isNullOrBlank()) return false
        val item = MAPA_CATALOGO[id.lowercase().trim()] ?: return false
        val tipoEsperado = if (esGasto) TipoTransaccion.GASTO else TipoTransaccion.INGRESO
        return item.tipo == tipoEsperado
    }

    fun buscarVector(id: String?): ImageVector? {
        if (id == null) return null
        return MAPA_ICONOS[id.lowercase().trim()]
    }

    fun buscarVector(id: String?, esGasto: Boolean): ImageVector? {
        if (id == null) return null
        val item = MAPA_CATALOGO[id.lowercase().trim()] ?: return null
        val tipoEsperado = if (esGasto) TipoTransaccion.GASTO else TipoTransaccion.INGRESO
        return if (item.tipo == tipoEsperado) item.icon else null
    }

    val GRUPOS: List<String> = listOf("Todos") + LISTA_ICONOS.map { it.grupo }.distinct()
}
