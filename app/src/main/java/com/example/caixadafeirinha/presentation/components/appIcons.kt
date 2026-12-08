package com.example.caixadafeirinha.presentation.components

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
// Quando for usar seus ícones, descomente estes imports:
// import androidx.compose.ui.graphics.Color
// import androidx.compose.ui.res.painterResource
// import com.example.caixadafeirinha.R
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Share
import com.example.caixadafeirinha.ui.theme.Gold

@Composable
fun ExpensesIcon(modifier: Modifier = Modifier) {
    Icon(
        Icons.Default.Receipt, null,
        modifier.size(24.dp),
        tint = MaterialTheme.colorScheme.primary
    )
}

@Composable
fun TagIcon(modifier: Modifier = Modifier) {
    Icon(
        Icons.Default.LocalOffer, null,
        modifier.size(22.dp),
        tint = MaterialTheme.colorScheme.primary
    )
}

@Composable
fun LayersIcon(modifier: Modifier = Modifier) {
    Icon(
        Icons.Default.Layers, null,
        modifier.size(24.dp),
        tint = MaterialTheme.colorScheme.primary
    )
}

@Composable
fun TrophyIcon(modifier: Modifier = Modifier) {
    Icon(
        Icons.Default.EmojiEvents, null,
        modifier.size(24.dp),
        tint = Gold
    )
}

@Composable
fun FlagIcon(modifier: Modifier = Modifier) {
    Icon(
        Icons.Default.Flag, null,
        modifier.size(24.dp),
        tint = MaterialTheme.colorScheme.primary
    )
}

@Composable
fun ShareIcon(modifier: Modifier = Modifier) {
    Icon(
        Icons.Default.Share, "Exportar",
        modifier.size(22.dp)
    )
}
/** Lixeira de excluir produto. */
@Composable
fun DeleteIcon(modifier: Modifier = Modifier) {
    // 🔧 TROQUE AQUI
    Icon(
        Icons.Default.Delete, "Excluir",
        modifier.size(24.dp),
        tint = MaterialTheme.colorScheme.error
    )
    // Icon(painterResource(R.drawable.ic_excluir), "Excluir", modifier.size(24.dp), tint = Color.Unspecified)
}

/** Câmera ao lado do botão "Escolher foto". */
@Composable
fun CameraIcon(modifier: Modifier = Modifier) {
    // 🔧 TROQUE AQUI
    Icon(
        Icons.Default.PhotoCamera, null,
        modifier.size(20.dp),
        tint = MaterialTheme.colorScheme.primary
    )
    // Icon(painterResource(R.drawable.ic_camera), null, modifier.size(20.dp), tint = Color.Unspecified)
}
/** Caixa ao lado do título "Produtos". */
@Composable
fun ProductsIcon(modifier: Modifier = Modifier) {
    // 🔧 TROQUE AQUI
    Icon(
        Icons.Default.Inventory2, null,
        modifier.size(24.dp),
        tint = MaterialTheme.colorScheme.primary
    )
    // Icon(painterResource(R.drawable.ic_produtos), null, modifier.size(24.dp), tint = Color.Unspecified)
}

/** Lápis de editar produto. */
@Composable
fun EditIcon(modifier: Modifier = Modifier) {
    // 🔧 TROQUE AQUI
    Icon(
        Icons.Default.Edit, "Editar produto",
        modifier.size(20.dp),
        tint = MaterialTheme.colorScheme.onSurfaceVariant
    )
    // Icon(painterResource(R.drawable.ic_editar), "Editar produto", modifier.size(20.dp), tint = Color.Unspecified)
}
/** Ícone do calendário (seletor da feira). */
@Composable
fun CalendarIcon(modifier: Modifier = Modifier) {
    // 🔧 TROQUE AQUI
    Icon(
        Icons.Default.CalendarMonth, null,
        modifier.size(20.dp),
        tint = MaterialTheme.colorScheme.onSurface
    )
    // Icon(painterResource(R.drawable.ic_calendario), null, modifier.size(20.dp), tint = Color.Unspecified)
}

/** Ícone do card Faturamento. */
@Composable
fun RevenueIcon(modifier: Modifier = Modifier) {
    // 🔧 TROQUE AQUI
    Icon(
        Icons.Default.BarChart, null,
        modifier.size(24.dp),
        tint = MaterialTheme.colorScheme.primary
    )
    // Icon(painterResource(R.drawable.ic_faturamento), null, modifier.size(24.dp), tint = Color.Unspecified)
}

/** Carrinho ao lado do título "Vender". */
@Composable
fun CartIcon(modifier: Modifier = Modifier) {
    // 🔧 TROQUE AQUI
    Icon(
        Icons.Default.ShoppingCart, null,
        modifier.size(24.dp),
        tint = MaterialTheme.colorScheme.primary
    )
    // Icon(painterResource(R.drawable.ic_vender), null, modifier.size(24.dp), tint = Color.Unspecified)
}

/** Sino de notificações (canto direito da barra). */
@Composable
fun BellIcon(modifier: Modifier = Modifier) {
    // 🔧 TROQUE AQUI
    Icon(
        Icons.Default.Notifications, "Notificações",
        modifier.size(24.dp)
    )
    // Icon(painterResource(R.drawable.ic_sino), "Notificações", modifier.size(24.dp), tint = Color.Unspecified)
}

/** Lupa da busca. */
@Composable
fun SearchIcon(modifier: Modifier = Modifier) {
    // 🔧 TROQUE AQUI
    Icon(
        Icons.Default.Search, null,
        modifier.size(22.dp),
        tint = MaterialTheme.colorScheme.onSurfaceVariant
    )
    // Icon(painterResource(R.drawable.ic_buscar), null, modifier.size(22.dp), tint = Color.Unspecified)
}

/** Botão "+" de vender 1 unidade. */
@Composable
fun AddIcon(modifier: Modifier = Modifier) {
    // 🔧 TROQUE AQUI
    Icon(
        Icons.Default.Add, "Vender 1",
        modifier.size(24.dp)
    )
    // Icon(painterResource(R.drawable.ic_adicionar), "Vender 1", modifier.size(24.dp), tint = Color.Unspecified)
}