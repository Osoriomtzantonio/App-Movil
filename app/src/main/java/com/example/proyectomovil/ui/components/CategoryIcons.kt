package com.example.proyectomovil.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Lista de iconos disponibles para categorías
 */
object CategoryIcons {
    val availableIcons = listOf(
        CategoryIconItem("home", Icons.Default.Home, "Casa"),
        CategoryIconItem("favorite", Icons.Default.Favorite, "Favoritos"),
        CategoryIconItem("star", Icons.Default.Star, "Regalos"),
        CategoryIconItem("shopping_cart", Icons.Default.ShoppingCart, "Compras"),
        CategoryIconItem("phone", Icons.Default.Phone, "Teléfono"),
        CategoryIconItem("email", Icons.Default.Email, "Comunicación"),
        CategoryIconItem("settings", Icons.Default.Settings, "Servicios"),
        CategoryIconItem("person", Icons.Default.Person, "Personal"),
        CategoryIconItem("account_circle", Icons.Default.AccountCircle, "Cuenta"),
        CategoryIconItem("place", Icons.Default.Place, "Ubicación"),
        CategoryIconItem("info", Icons.Default.Info, "Información"),
        CategoryIconItem("notifications", Icons.Default.Notifications, "Notificaciones"),
        CategoryIconItem("search", Icons.Default.Search, "Búsqueda"),
        CategoryIconItem("menu", Icons.Default.Menu, "Menú"),
        CategoryIconItem("add", Icons.Default.Add, "Agregar"),
        CategoryIconItem("edit", Icons.Default.Edit, "Editar"),
        CategoryIconItem("delete", Icons.Default.Delete, "Eliminar"),
        CategoryIconItem("check", Icons.Default.Check, "Verificado"),
        CategoryIconItem("close", Icons.Default.Close, "Cerrar"),
        CategoryIconItem("arrow_forward", Icons.Default.ArrowForward, "Siguiente"),
        CategoryIconItem("arrow_back", Icons.Default.ArrowBack, "Anterior"),
        CategoryIconItem("more_vert", Icons.Default.MoreVert, "Más opciones"),
        CategoryIconItem("warning", Icons.Default.Warning, "Advertencia"),
        CategoryIconItem("category", Icons.Default.Star, "General") // Usar Star como default
    )

    fun getIconByName(iconName: String): ImageVector {
        return availableIcons.find { it.name == iconName }?.icon ?: Icons.Default.Star
    }

    fun getDefaultIcon(): CategoryIconItem {
        return availableIcons.last() // "category" como default
    }
}

data class CategoryIconItem(
    val name: String,
    val icon: ImageVector,
    val label: String
)
