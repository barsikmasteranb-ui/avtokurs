@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.autosalon.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.autosalon.data.*

// ======================= ЗАСТАВКА =======================
@Composable
fun WelcomeScreen(onStart: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(Bg).statusBarsPadding().navigationBarsPadding().padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(Modifier.padding(top = 56.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Автосалон", fontFamily = Mono, fontSize = 36.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(10.dp))
            Text("каталог, продажи, клиенты и сотрудники в одном приложении", color = Muted, fontFamily = Mono, fontSize = 13.sp, textAlign = TextAlign.Center)
        }
        CarArt(Modifier.fillMaxWidth().height(210.dp), Indigo)
        PrimaryPill("Начать", onStart, Modifier.fillMaxWidth())
    }
}

// ======================= КАТАЛОГ (главная) =======================
@Composable
fun CatalogScreen(vm: MainViewModel, nav: NavController) {
    val cars by vm.cars.collectAsState()
    val brands by vm.brands.collectAsState()
    val sales by vm.sales.collectAsState()
    var q by remember { mutableStateOf("") }
    var brandId by remember { mutableStateOf<Int?>(null) }
    var drive by remember { mutableStateOf<String?>(null) }
    var showFilter by remember { mutableStateOf(false) }
    val weekAgo = remember { dayStart(System.currentTimeMillis()) - 7 * 86_400_000L }
    val recent = remember(sales) { sales.count { it.dateSale >= weekAgo } }
    val list = remember(cars, q, brandId, drive) {
        cars.filter { c ->
            (brandId == null || c.idBrand == brandId) && (drive == null || c.driveType == drive) &&
                (q.isBlank() || "${c.brandName} ${c.modelName} ${c.trimName} ${c.transmission} ${c.driveType}".contains(q.trim(), ignoreCase = true))
        }
    }
    Box(Modifier.fillMaxSize().background(Bg)) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            Row(Modifier.fillMaxWidth().padding(20.dp, 12.dp, 20.dp, 4.dp), verticalAlignment = Alignment.CenterVertically) {
                SquareIcon(Icons.Default.GridView, "Справочники") { nav.navigate("dictionaries") }
                Spacer(Modifier.weight(1f))
                Box {
                    SquareIcon(Icons.Default.Notifications, "Продажи") { nav.navigate("sales") }
                    if (recent > 0) Box(Modifier.align(Alignment.TopEnd).padding(9.dp).size(10.dp).clip(CircleShape).background(Indigo))
                }
            }
            SearchLine(q, { q = it }, "Поиск авто")
            LazyRow(contentPadding = PaddingValues(20.dp, 16.dp, 20.dp, 8.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                item { BrandCircle("Все", brandId == null, 68.dp) { brandId = null } }
                items(brands, key = { it.id }) { b ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        BrandCircle(b.brandName.take(1).uppercase(), brandId == b.id, 68.dp) { brandId = b.id }
                        Spacer(Modifier.height(4.dp))
                        Text(b.brandName, color = Muted, fontFamily = Mono, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center, modifier = Modifier.width(68.dp))
                    }
                }
            }
            Row(Modifier.fillMaxWidth().padding(24.dp, 8.dp, 24.dp, 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Все авто", fontFamily = Mono, fontSize = 16.sp, modifier = Modifier.weight(1f))
                Icon(Icons.Default.FilterList, "Фильтр", tint = if (showFilter || drive != null) Indigo else Ink, modifier = Modifier.clickable { showFilter = !showFilter })
            }
            if (showFilter) Row(Modifier.horizontalScroll(rememberScrollState()).padding(20.dp, 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterPill("Любой привод", drive == null) { drive = null }
                DriveTypes.forEach { d -> FilterPill(d, drive == d) { drive = d } }
            }
            ListBody(list, { it.id }, if (cars.isEmpty()) "Комплектаций пока нет" else "Ничего не найдено") { c ->
                CarCard(c, Modifier.animateItem()) { nav.navigate("car/${c.id}") }
            }
        }
        PillFab("Новая комплектация", { nav.navigate("component_edit/0") }, Modifier.align(Alignment.BottomEnd).padding(20.dp))
    }
}

// ======================= КАРТОЧКА АВТОМОБИЛЯ =======================
@Composable
fun CarDetailScreen(vm: MainViewModel, nav: NavController, id: Int) {
    val cars by vm.cars.collectAsState()
    val car = cars.firstOrNull { it.id == id }
    var confirm by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().background(Bg)) {
        Row(Modifier.fillMaxWidth().statusBarsPadding().padding(24.dp, 12.dp, 20.dp, 0.dp), verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Text(car?.let { "${it.brandName} ${it.modelName}" } ?: "", fontFamily = Mono, fontSize = 26.sp, fontWeight = FontWeight.Medium)
                Text(car?.trimName ?: "", color = Muted, fontFamily = Mono, fontSize = 14.sp)
            }
            SquareIcon(Icons.Default.Close, "Закрыть") { nav.popBackStack() }
        }
        Box(Modifier.weight(1f).fillMaxWidth(), Alignment.Center) {
            CarArt(Modifier.fillMaxWidth(0.92f).height(210.dp), carColor(id))
            Row(
                Modifier.align(Alignment.BottomCenter).padding(bottom = 14.dp).clip(CircleShape).background(Color.White).padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) { Icon(Icons.Default.ChevronLeft, null, tint = Ink); Icon(Icons.Default.ChevronRight, null, tint = Ink) }
        }
        if (car != null) Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)).background(Navy).navigationBarsPadding().padding(24.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Обзор", color = Color.White, fontFamily = Mono, fontSize = 16.sp, modifier = Modifier.weight(1f))
                Column(horizontalAlignment = Alignment.End) {
                    Text(car.avgPrice?.let { money(it) } ?: "нет продаж", color = Color.White, fontFamily = Mono, fontSize = 20.sp)
                    Text("средняя цена продаж", color = Color.White.copy(alpha = 0.55f), fontFamily = Mono, fontSize = 10.sp)
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OverviewChip(Icons.Default.LocalGasStation, car.engineVolume, Modifier.weight(1f))
                OverviewChip(Icons.Default.Settings, car.transmission, Modifier.weight(1f))
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OverviewChip(Icons.Default.Tune, car.driveType, Modifier.weight(1f))
                OverviewChip(Icons.Default.Receipt, "Продаж: ${car.salesCount}", Modifier.weight(1f))
            }
            Spacer(Modifier.height(12.dp))
            Text(car.standardFeatures, color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp, lineHeight = 18.sp)
            Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.End) {
                TextButton({ nav.navigate("component_edit/${car.id}") }) { Text("Изменить", color = Color.White.copy(alpha = 0.8f), fontFamily = Mono) }
                TextButton({ confirm = true }) { Text("Удалить", color = Coral, fontFamily = Mono) }
            }
            PrimaryPill("Оформить продажу", { nav.navigate("sale_edit/0?component=${car.id}") }, Modifier.fillMaxWidth())
        }
    }
    if (confirm && car != null) ConfirmDialog(
        "Удалить комплектацию? Если по ней есть продажи, удаление будет отклонено.",
        { vm.deleteComponent(Component(car.id, car.idModel, car.trimName, car.engineVolume, car.transmission, car.driveType, car.standardFeatures)); confirm = false; nav.popBackStack() },
        { confirm = false }
    )
}

@Composable
private fun OverviewChip(icon: ImageVector, text: String, modifier: Modifier) {
    val shape = RoundedCornerShape(14.dp)
    Row(modifier.clip(shape).border(1.dp, Color.White.copy(alpha = 0.22f), shape).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Violet, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(10.dp))
        Text(text, color = Color.White.copy(alpha = 0.8f), fontFamily = Mono, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

// ======================= ПРОДАЖИ =======================
@Composable
fun SalesScreen(vm: MainViewModel, nav: NavController) {
    val all by vm.sales.collectAsState()
    var q by remember { mutableStateOf("") }
    var pay by remember { mutableStateOf<String?>(null) }
    var pending by remember { mutableStateOf<(() -> Unit)?>(null) }
    val list = remember(all, q, pay) {
        all.filter { s ->
            (pay == null || s.payment == pay) &&
                (q.isBlank() || "${s.carName} ${s.trimName} ${s.clientName} ${s.employeeName}".contains(q.trim(), ignoreCase = true))
        }
    }
    val total = list.sumOf { it.summa }
    AppScreen("Продажи", "${all.size} в базе", null, "Новая продажа" to { nav.navigate("sale_edit/0?component=0") }) {
        Column(
            Modifier.padding(horizontal = 20.dp, vertical = 8.dp).fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(CardGradient).padding(20.dp)
        ) {
            Text("ВЫРУЧКА", color = Color.White.copy(alpha = 0.75f), fontFamily = Mono, fontSize = 12.sp)
            Text(money(total), color = Color.White, fontFamily = Mono, fontSize = 28.sp, fontWeight = FontWeight.Medium)
            Text("${list.size} продаж, средний чек ${money(if (list.isEmpty()) 0.0 else total / list.size)}", color = Color.White.copy(alpha = 0.85f), fontFamily = Mono, fontSize = 12.sp)
        }
        SearchLine(q, { q = it }, "Авто, клиент или сотрудник")
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(20.dp, 10.dp, 20.dp, 0.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterPill("Все", pay == null) { pay = null }
            Payments.forEach { p -> FilterPill(p, pay == p) { pay = p } }
        }
        ListBody(list, { it.id }, if (all.isEmpty()) "Продаж пока нет" else "Ничего не найдено") { s ->
            AppCard(Modifier.animateItem(), onClick = { nav.navigate("sale_edit/${s.id}?component=0") }, padding = PaddingValues(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CarArt(Modifier.width(84.dp).height(52.dp), carColor(s.idComponent))
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(s.carName, fontFamily = Mono, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(s.clientName, color = Muted, fontFamily = Mono, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${fmtDate(s.dateSale)}", color = Muted, fontFamily = Mono, fontSize = 11.sp)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(money(s.summa), color = Indigo, fontFamily = Mono, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Tag(s.payment, Violet)
                        IconButton({ pending = { vm.deleteSale(s.id) } }, Modifier.size(30.dp)) { Icon(Icons.Default.Delete, "Удалить", tint = Coral, modifier = Modifier.size(20.dp)) }
                    }
                }
            }
        }
    }
    pending?.let { action -> ConfirmDialog("Удалить продажу?", { action(); pending = null }, { pending = null }) }
}

// ======================= КЛИЕНТЫ =======================
@Composable
fun ClientsScreen(vm: MainViewModel, nav: NavController) {
    val all by vm.clients.collectAsState()
    var q by remember { mutableStateOf("") }
    var pending by remember { mutableStateOf<(() -> Unit)?>(null) }
    val list = remember(all, q) {
        all.filter { q.isBlank() || "${it.lastName} ${it.firstName} ${it.middleName} ${it.phone} ${it.passport}".contains(q.trim(), ignoreCase = true) }
    }
    AppScreen("Клиенты", "${all.size} в базе", null, "Новый клиент" to { nav.navigate("client_edit/0") }) {
        SearchLine(q, { q = it }, "ФИО, телефон или паспорт")
        ListBody(list, { it.id }, if (all.isEmpty()) "Клиентов пока нет" else "Ничего не найдено") { c ->
            AppCard(Modifier.animateItem(), onClick = { nav.navigate("client_edit/${c.id}") }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AvatarCircle("${c.lastName} ${c.firstName}", Indigo, 52.dp)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text("${c.lastName} ${c.firstName} ${c.middleName}", fontFamily = Mono, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Text(c.phone, color = Indigo, fontFamily = Mono, fontSize = 12.sp)
                        Text("Паспорт: ${c.passport}", color = Muted, fontFamily = Mono, fontSize = 11.sp)
                    }
                    IconButton({ pending = { vm.deleteClient(c) } }) { Icon(Icons.Default.Delete, "Удалить", tint = Coral) }
                }
            }
        }
    }
    pending?.let { action -> ConfirmDialog("Удалить клиента? Если у него есть покупки, удаление будет отклонено.", { action(); pending = null }, { pending = null }) }
}

// ======================= СОТРУДНИКИ =======================
@Composable
fun EmployeesScreen(vm: MainViewModel, nav: NavController) {
    val all by vm.employees.collectAsState()
    var q by remember { mutableStateOf("") }
    var pending by remember { mutableStateOf<(() -> Unit)?>(null) }
    val list = remember(all, q) {
        all.filter { q.isBlank() || "${it.lastName} ${it.firstName} ${it.middleName} ${it.phone} ${it.position}".contains(q.trim(), ignoreCase = true) }
    }
    AppScreen("Сотрудники", "${all.size} в штате", null, "Новый сотрудник" to { nav.navigate("employee_edit/0") }) {
        SearchLine(q, { q = it }, "ФИО, телефон или должность")
        ListBody(list, { it.id }, if (all.isEmpty()) "Сотрудников пока нет" else "Ничего не найдено") { e ->
            AppCard(Modifier.animateItem(), onClick = { nav.navigate("employee_edit/${e.id}") }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AvatarCircle("${e.lastName} ${e.firstName}", Violet, 52.dp)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text("${e.lastName} ${e.firstName} ${e.middleName}", fontFamily = Mono, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Text(e.phone, color = Muted, fontFamily = Mono, fontSize = 12.sp)
                        Spacer(Modifier.height(4.dp))
                        Tag(e.position)
                    }
                    IconButton({ pending = { vm.deleteEmployee(e) } }) { Icon(Icons.Default.Delete, "Удалить", tint = Coral) }
                }
            }
        }
    }
    pending?.let { action -> ConfirmDialog("Удалить сотрудника? Если у него есть продажи, удаление будет отклонено.", { action(); pending = null }, { pending = null }) }
}

// ======================= СПРАВОЧНИКИ: МАРКИ И МОДЕЛИ =======================
@Composable
fun DictionariesScreen(vm: MainViewModel, nav: NavController) {
    val brands by vm.brands.collectAsState()
    val models by vm.models.collectAsState()
    val cars by vm.cars.collectAsState()
    var tab by remember { mutableIntStateOf(0) }
    var q by remember { mutableStateOf("") }
    var pending by remember { mutableStateOf<(() -> Unit)?>(null) }
    val fab = if (tab == 0) "Новая марка" to { nav.navigate("brand_edit/0") } else "Новая модель" to { nav.navigate("model_edit/0") }
    AppScreen("Справочники", "марки и модели", null, fab) {
        PillTabs(listOf("Марки", "Модели"), tab) { tab = it; q = "" }
        SearchLine(q, { q = it }, if (tab == 0) "Название марки" else "Марка или модель")
        if (tab == 0) {
            val list = remember(brands, q) { brands.filter { q.isBlank() || it.brandName.contains(q.trim(), ignoreCase = true) } }
            ListBody(list, { it.id }, if (brands.isEmpty()) "Марок пока нет" else "Ничего не найдено") { b ->
                val count = models.count { it.model.idBrand == b.id }
                AppCard(Modifier.animateItem(), onClick = { nav.navigate("brand_edit/${b.id}") }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BrandCircle(b.brandName.take(1).uppercase(), false, 48.dp) { nav.navigate("brand_edit/${b.id}") }
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(b.brandName, fontFamily = Mono, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                            Text("Моделей: $count", color = Muted, fontFamily = Mono, fontSize = 12.sp)
                        }
                        IconButton({ pending = { vm.deleteBrand(b) } }) { Icon(Icons.Default.Delete, "Удалить", tint = Coral) }
                    }
                }
            }
        } else {
            val list = remember(models, q) { models.filter { q.isBlank() || "${it.brandName} ${it.model.modelName}".contains(q.trim(), ignoreCase = true) } }
            ListBody(list, { it.model.id }, if (models.isEmpty()) "Моделей пока нет" else "Ничего не найдено") { item ->
                val m = item.model
                val count = cars.count { it.idModel == m.id }
                AppCard(Modifier.animateItem(), onClick = { nav.navigate("model_edit/${m.id}") }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("${item.brandName} ${m.modelName}", fontFamily = Mono, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                            Text("Комплектаций: $count", color = Muted, fontFamily = Mono, fontSize = 12.sp)
                        }
                        IconButton({ pending = { vm.deleteModel(m) } }) { Icon(Icons.Default.Delete, "Удалить", tint = Coral) }
                    }
                }
            }
        }
    }
    pending?.let { action -> ConfirmDialog("Удалить запись? Если к ней относятся модели или комплектации, удаление будет отклонено.", { action(); pending = null }, { pending = null }) }
}
