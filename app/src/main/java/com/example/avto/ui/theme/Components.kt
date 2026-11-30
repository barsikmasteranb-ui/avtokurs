@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.autosalon.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.autosalon.data.CarItem
import java.text.SimpleDateFormat
import java.util.*

// ---------- форматирование и даты ----------
private val ru = Locale("ru")
fun fmtDate(ms: Long): String = SimpleDateFormat("d MMM yyyy", ru).format(Date(ms))
fun money(v: Double): String = String.format(ru, "%,.0f ₽", v)
fun initialsOf(fullName: String): String {
    val p = fullName.trim().split(" ")
    return "${p.getOrNull(0)?.firstOrNull() ?: ' '}${p.getOrNull(1)?.firstOrNull() ?: ' '}".uppercase()
}
fun dayStart(ms: Long): Long = Calendar.getInstance().apply {
    timeInMillis = ms; set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
}.timeInMillis
/** DatePicker работает в UTC, а в БД даты хранятся по локальному времени. */
fun pickerToLocal(utcMs: Long): Long {
    val u = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = utcMs }
    return Calendar.getInstance().apply { clear(); set(u.get(Calendar.YEAR), u.get(Calendar.MONTH), u.get(Calendar.DAY_OF_MONTH)) }.timeInMillis
}
fun localToPicker(ms: Long): Long {
    val l = Calendar.getInstance().apply { timeInMillis = ms }
    return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { clear(); set(l.get(Calendar.YEAR), l.get(Calendar.MONTH), l.get(Calendar.DAY_OF_MONTH)) }.timeInMillis
}

val Payments = listOf("Наличные", "Карта", "Кредит", "Лизинг")
val Transmissions = listOf("Механика", "Автомат", "Робот", "Вариатор")
val DriveTypes = listOf("Передний", "Задний", "Полный")

// ---------- «фото» автомобиля, нарисованное программно ----------
private val carColors = listOf(Color(0xFFF4F6FB), Color(0xFF2B303D), Color(0xFFC9CFDA), Color(0xFF4F6BFF), Color(0xFFD6323F))
fun carColor(id: Int): Color = carColors[id % carColors.size]

@Composable
fun CarArt(modifier: Modifier = Modifier, body: Color = Color.White) = Canvas(modifier) {
    val w = size.width; val h = size.height
    drawOval(Color.Black.copy(alpha = 0.10f), Offset(w * 0.06f, h * 0.80f), Size(w * 0.88f, h * 0.12f))
    val bodyPath = Path().apply {
        moveTo(w * 0.05f, h * 0.74f)
        lineTo(w * 0.05f, h * 0.58f)
        quadraticBezierTo(w * 0.06f, h * 0.52f, w * 0.15f, h * 0.50f)
        lineTo(w * 0.27f, h * 0.46f)
        quadraticBezierTo(w * 0.33f, h * 0.24f, w * 0.52f, h * 0.24f)
        quadraticBezierTo(w * 0.66f, h * 0.24f, w * 0.74f, h * 0.44f)
        lineTo(w * 0.90f, h * 0.50f)
        quadraticBezierTo(w * 0.97f, h * 0.54f, w * 0.96f, h * 0.64f)
        lineTo(w * 0.95f, h * 0.74f)
        close()
    }
    drawPath(bodyPath, body)
    drawPath(bodyPath, Color(0xFF1D2342).copy(alpha = 0.35f), style = Stroke(width = 1.5.dp.toPx()))
    val glass = Path().apply {
        moveTo(w * 0.31f, h * 0.45f)
        quadraticBezierTo(w * 0.36f, h * 0.29f, w * 0.51f, h * 0.29f)
        lineTo(w * 0.52f, h * 0.45f)
        close()
        moveTo(w * 0.55f, h * 0.29f)
        quadraticBezierTo(w * 0.64f, h * 0.30f, w * 0.70f, h * 0.45f)
        lineTo(w * 0.55f, h * 0.45f)
        close()
    }
    drawPath(glass, Color(0xFF2B3550).copy(alpha = 0.85f))
    drawRoundRect(Color(0xFFFFD66B), Offset(w * 0.91f, h * 0.54f), Size(w * 0.04f, h * 0.05f), CornerRadius(4f))
    drawRoundRect(Color(0xFFE5484D), Offset(w * 0.045f, h * 0.56f), Size(w * 0.025f, h * 0.05f), CornerRadius(3f))
    listOf(0.26f, 0.76f).forEach { cx ->
        val c = Offset(w * cx, h * 0.74f); val r = h * 0.15f
        drawCircle(Color(0xFF1B1F2B), r, c)
        drawCircle(Color(0xFFC9CFDA), r * 0.6f, c)
        drawCircle(Color(0xFF1B1F2B), r * 0.22f, c)
    }
}

// ---------- элементы ----------
@Composable
fun SquareIcon(icon: ImageVector, desc: String, onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Box(Modifier.size(48.dp).clip(shape).background(Color.White).border(1.dp, Line, shape).clickable(onClick = onClick), Alignment.Center) {
        Icon(icon, desc, tint = Ink)
    }
}

@Composable
fun AppCard(
    modifier: Modifier = Modifier, color: Color = Surface, onClick: (() -> Unit)? = null,
    padding: PaddingValues = PaddingValues(16.dp), content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier.fillMaxWidth().shadow(4.dp, shape, ambientColor = Indigo.copy(alpha = 0.18f), spotColor = Indigo.copy(alpha = 0.18f))
            .clip(shape).background(color).let { if (onClick != null) it.clickable(onClick = onClick) else it }.padding(padding),
        content = content
    )
}

@Composable
fun BrandCircle(label: String, selected: Boolean, size: Dp = 64.dp, onClick: () -> Unit) {
    Box(
        Modifier.size(size).shadow(if (selected) 8.dp else 4.dp, CircleShape, ambientColor = Indigo.copy(alpha = 0.3f), spotColor = Indigo.copy(alpha = 0.3f))
            .clip(CircleShape).background(if (selected) Indigo else Color.White).clickable(onClick = onClick),
        Alignment.Center
    ) { Text(label, color = if (selected) Color.White else Ink, fontFamily = Mono, fontSize = (size.value * 0.30f).sp, fontWeight = FontWeight.Medium) }
}

@Composable
fun Tag(text: String, color: Color = Indigo) =
    Text(text, color = color, fontSize = 11.sp, fontFamily = Mono, fontWeight = FontWeight.Medium,
        modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(color.copy(alpha = 0.12f)).padding(horizontal = 10.dp, vertical = 4.dp))

@Composable
fun FilterPill(text: String, selected: Boolean, onClick: () -> Unit) = Text(
    text, color = if (selected) Color.White else Ink, fontSize = 13.sp, fontFamily = Mono,
    modifier = Modifier.clip(CircleShape).background(if (selected) Indigo else Color.White).border(1.dp, if (selected) Indigo else Line, CircleShape)
        .clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 9.dp)
)

@Composable
fun PillTabs(options: List<String>, selected: Int, onSelect: (Int) -> Unit) = Row(
    Modifier.padding(20.dp, 6.dp).fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color.White).border(1.dp, Line, RoundedCornerShape(16.dp)).padding(4.dp)
) {
    options.forEachIndexed { i, t ->
        Box(
            Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(if (i == selected) Indigo else Color.Transparent)
                .clickable { onSelect(i) }.padding(vertical = 10.dp), Alignment.Center
        ) { Text(t, color = if (i == selected) Color.White else Muted, fontFamily = Mono, fontSize = 13.sp) }
    }
}

@Composable
fun PrimaryPill(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) = Box(
    modifier.height(52.dp).clip(CircleShape).background(Violet).clickable(onClick = onClick).padding(horizontal = 28.dp), Alignment.Center
) { Text(label, color = Color.White, fontFamily = Mono, fontSize = 15.sp, fontWeight = FontWeight.Medium) }

@Composable
fun LightPill(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) = Box(
    modifier.height(52.dp).clip(CircleShape).background(Color.White).clickable(onClick = onClick).padding(horizontal = 28.dp), Alignment.Center
) { Text(label, color = Ink, fontFamily = Mono, fontSize = 15.sp) }

@Composable
fun PillFab(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) = Row(
    modifier.shadow(10.dp, CircleShape, ambientColor = Indigo, spotColor = Indigo).clip(CircleShape)
        .background(Indigo).clickable(onClick = onClick).padding(horizontal = 20.dp, vertical = 14.dp),
    verticalAlignment = Alignment.CenterVertically
) {
    Icon(Icons.Default.Add, null, tint = Color.White); Spacer(Modifier.width(8.dp))
    Text(label, color = Color.White, fontFamily = Mono, fontWeight = FontWeight.Medium)
}

@Composable
fun AvatarCircle(fullName: String, color: Color = Indigo, size: Dp = 48.dp) =
    Box(Modifier.size(size).clip(CircleShape).background(color.copy(alpha = 0.14f)), Alignment.Center) {
        Text(initialsOf(fullName), color = color, fontFamily = Mono, fontWeight = FontWeight.Bold, fontSize = (size.value * 0.34f).sp)
    }

@Composable
fun CarCard(item: CarItem, modifier: Modifier = Modifier, onClick: () -> Unit) =
    AppCard(modifier, onClick = onClick, padding = PaddingValues(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CarArt(Modifier.width(118.dp).height(70.dp), carColor(item.id))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("${item.brandName} ${item.modelName}", fontFamily = Mono, fontSize = 15.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(item.trimName, color = Muted, fontFamily = Mono, fontSize = 12.sp)
                Text("${item.engineVolume}, ${item.transmission}", color = Muted, fontFamily = Mono, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(4.dp))
                Text(item.avgPrice?.let { money(it) } ?: "нет продаж", color = Indigo, fontFamily = Mono, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            }
        }
    }

// ---------- каркас экрана и нижняя панель ----------
@Composable
fun AppScreen(
    title: String, subtitle: String? = null, onBack: (() -> Unit)? = null,
    fab: Pair<String, () -> Unit>? = null, content: @Composable ColumnScope.() -> Unit
) = Box(Modifier.fillMaxSize().background(Bg)) {
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().statusBarsPadding().padding(20.dp, 12.dp, 20.dp, 8.dp), verticalAlignment = Alignment.CenterVertically) {
            if (onBack != null) { SquareIcon(Icons.AutoMirrored.Filled.ArrowBack, "Назад", onBack); Spacer(Modifier.width(14.dp)) }
            Column {
                Text(title, fontFamily = Mono, fontSize = 22.sp, fontWeight = FontWeight.Medium)
                if (subtitle != null) Text(subtitle, color = Muted, fontFamily = Mono, fontSize = 12.sp)
            }
        }
        content()
    }
    if (fab != null) PillFab(fab.first, fab.second, Modifier.align(Alignment.BottomEnd).padding(20.dp))
}

@Composable
fun BottomNav(current: String?, onSelect: (String) -> Unit) {
    val items = listOf(
        "home" to Icons.Default.Home, "sales" to Icons.Default.Receipt, "clients" to Icons.Default.Groups,
        "employees" to Icons.Default.Badge, "dictionaries" to Icons.Default.Category
    )
    Box(Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp, 4.dp, 16.dp, 12.dp)) {
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(30.dp)).background(Navy).padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { (route, icon) ->
                val sel = route == current
                Box(Modifier.size(46.dp).clip(CircleShape).background(if (sel) Violet.copy(alpha = 0.35f) else Color.Transparent).clickable { onSelect(route) }, Alignment.Center) {
                    Icon(icon, route, tint = if (sel) Color.White else Color.White.copy(alpha = 0.5f), modifier = Modifier.size(24.dp))
                }
            }
        }
    }
}

// ---------- поля ввода ----------
@Composable
fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Indigo, unfocusedBorderColor = Line,
    focusedContainerColor = Color.White, unfocusedContainerColor = Color.White,
    focusedLabelColor = Indigo, unfocusedLabelColor = Muted, cursorColor = Indigo,
    errorBorderColor = Coral, errorLabelColor = Coral, errorSupportingTextColor = Coral, errorContainerColor = Color.White
)

@Composable
fun SearchLine(value: String, onChange: (String) -> Unit, hint: String) = TextField(
    value, onChange, placeholder = { Text(hint, color = Muted, fontFamily = Mono) }, singleLine = true,
    trailingIcon = { Icon(Icons.Default.Search, null, tint = Ink) },
    colors = TextFieldDefaults.colors(
        focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent,
        focusedIndicatorColor = Indigo, unfocusedIndicatorColor = Line, cursorColor = Indigo
    ),
    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)
)

@Composable
fun Field(value: String, onChange: (String) -> Unit, label: String, error: String?, keyboard: KeyboardType = KeyboardType.Text, singleLine: Boolean = true) =
    OutlinedTextField(
        value, onChange, label = { Text(label) }, isError = error != null, singleLine = singleLine, minLines = if (singleLine) 1 else 3,
        supportingText = { error?.let { Text(it) } }, keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        shape = RoundedCornerShape(14.dp), colors = fieldColors(), modifier = Modifier.fillMaxWidth()
    )

@Composable
fun Dropdown(label: String, options: List<Pair<Int, String>>, selectedId: Int?, error: String?, onSelect: (Int) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded, { expanded = it }) {
        OutlinedTextField(
            value = options.firstOrNull { it.first == selectedId }?.second ?: "", onValueChange = {}, readOnly = true,
            label = { Text(label) }, isError = error != null, supportingText = { error?.let { Text(it) } },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            shape = RoundedCornerShape(14.dp), colors = fieldColors(), modifier = Modifier.menuAnchor().fillMaxWidth()
        )
        ExposedDropdownMenu(expanded, { expanded = false }) {
            options.forEach { DropdownMenuItem({ Text(it.second) }, { onSelect(it.first); expanded = false }) }
        }
    }
}

@Composable
fun DateField(label: String, millis: Long?, error: String?, onPick: (Long) -> Unit) {
    var show by remember { mutableStateOf(false) }
    Box {
        OutlinedTextField(
            value = millis?.let { fmtDate(it) } ?: "", onValueChange = {}, readOnly = true, label = { Text(label) },
            isError = error != null, supportingText = { error?.let { Text(it) } },
            trailingIcon = { Icon(Icons.Default.CalendarMonth, null, tint = Indigo) },
            shape = RoundedCornerShape(14.dp), colors = fieldColors(), modifier = Modifier.fillMaxWidth()
        )
        Box(Modifier.matchParentSize().clickable { show = true })
    }
    if (show) {
        val st = rememberDatePickerState(initialSelectedDateMillis = millis?.let(::localToPicker))
        DatePickerDialog(
            onDismissRequest = { show = false },
            confirmButton = { TextButton({ st.selectedDateMillis?.let { onPick(pickerToLocal(it)) }; show = false }) { Text("Готово") } },
            dismissButton = { TextButton({ show = false }) { Text("Отмена") } }
        ) { DatePicker(st) }
    }
}

@Composable
fun ConfirmDialog(text: String, onConfirm: () -> Unit, onDismiss: () -> Unit) = AlertDialog(
    onDismissRequest = onDismiss, shape = RoundedCornerShape(24.dp), containerColor = Color.White,
    title = { Text("Удаление", fontFamily = Mono, fontWeight = FontWeight.Medium) }, text = { Text(text, color = Muted) },
    confirmButton = { TextButton(onConfirm) { Text("Удалить", color = Coral, fontWeight = FontWeight.Bold) } },
    dismissButton = { TextButton(onDismiss) { Text("Отмена") } }
)

@Composable
fun <T> ListBody(data: List<T>, key: (T) -> Any, empty: String, row: @Composable LazyItemScope.(T) -> Unit) {
    if (data.isEmpty()) Box(Modifier.fillMaxSize().padding(32.dp), Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(empty, fontFamily = Mono, fontSize = 16.sp)
            Spacer(Modifier.height(6.dp))
            Text("Измените запрос или добавьте запись кнопкой внизу", color = Muted, fontSize = 13.sp)
        }
    } else LazyColumn(
        contentPadding = PaddingValues(20.dp, 12.dp, 20.dp, 110.dp), verticalArrangement = Arrangement.spacedBy(12.dp)
    ) { items(data, key = key) { row(this, it) } }
}
