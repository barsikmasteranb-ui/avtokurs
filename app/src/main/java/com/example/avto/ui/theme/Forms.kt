@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.autosalon.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.autosalon.data.*
import kotlinx.coroutines.launch

private const val REQ = "Обязательное поле"
private val Positions = listOf("Менеджер по продажам", "Старший менеджер", "Консультант", "Менеджер по кредитованию", "Специалист trade-in", "Руководитель отдела продаж")
private fun String.phoneOk() = count { it.isDigit() } >= 10
private fun String.passportOk() = count { it.isDigit() } == 10

@Composable
private fun FormScreen(title: String, nav: NavController, content: @Composable ColumnScope.() -> Unit) =
    AppScreen(title, onBack = { nav.popBackStack() }) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).imePadding().navigationBarsPadding().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp), content = content
        )
    }

@Composable
private fun SaveRow(label: String, nav: NavController, onSave: () -> Unit) = Row(
    Modifier.fillMaxWidth().padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)
) {
    LightPill("Отмена", { nav.popBackStack() }, Modifier.weight(1f))
    PrimaryPill(label, onSave, Modifier.weight(1f))
}

// ======================= КЛИЕНТ =======================
@Composable
fun ClientFormScreen(vm: MainViewModel, nav: NavController, id: Int) {
    val scope = rememberCoroutineScope()
    var last by remember { mutableStateOf("") }; var first by remember { mutableStateOf("") }
    var middle by remember { mutableStateOf("") }; var phone by remember { mutableStateOf("") }
    var passport by remember { mutableStateOf("") }; var tried by remember { mutableStateOf(false) }
    LaunchedEffect(id) {
        if (id != 0) vm.getClient(id)?.let { last = it.lastName; first = it.firstName; middle = it.middleName; phone = it.phone; passport = it.passport }
    }
    FormScreen(if (id == 0) "Новый клиент" else "Клиент", nav) {
        Field(last, { last = it }, "Фамилия", if (tried && last.isBlank()) REQ else null)
        Field(first, { first = it }, "Имя", if (tried && first.isBlank()) REQ else null)
        Field(middle, { middle = it }, "Отчество", null)
        Field(phone, { phone = it }, "Телефон", if (tried && !phone.phoneOk()) "Минимум 10 цифр" else null, KeyboardType.Phone)
        Field(passport, { passport = it }, "Паспорт (серия и номер)", if (tried && !passport.passportOk()) "Ровно 10 цифр" else null, KeyboardType.Number)
        SaveRow("Сохранить", nav) {
            tried = true
            if (last.isNotBlank() && first.isNotBlank() && phone.phoneOk() && passport.passportOk()) {
                scope.launch { if (vm.saveClient(Client(id, last.trim(), first.trim(), middle.trim(), phone.trim(), passport.trim()))) nav.popBackStack() }
            }
        }
    }
}

// ======================= СОТРУДНИК =======================
@Composable
fun EmployeeFormScreen(vm: MainViewModel, nav: NavController, id: Int) {
    var last by remember { mutableStateOf("") }; var first by remember { mutableStateOf("") }
    var middle by remember { mutableStateOf("") }; var phone by remember { mutableStateOf("") }
    var pos by remember { mutableStateOf<Int?>(null) }; var tried by remember { mutableStateOf(false) }
    LaunchedEffect(id) {
        if (id != 0) vm.getEmployee(id)?.let {
            last = it.lastName; first = it.firstName; middle = it.middleName; phone = it.phone; pos = Positions.indexOf(it.position).takeIf { i -> i >= 0 }
        }
    }
    FormScreen(if (id == 0) "Новый сотрудник" else "Сотрудник", nav) {
        Field(last, { last = it }, "Фамилия", if (tried && last.isBlank()) REQ else null)
        Field(first, { first = it }, "Имя", if (tried && first.isBlank()) REQ else null)
        Field(middle, { middle = it }, "Отчество", null)
        Field(phone, { phone = it }, "Телефон", if (tried && !phone.phoneOk()) "Минимум 10 цифр" else null, KeyboardType.Phone)
        Dropdown("Должность", Positions.mapIndexed { i, p -> i to p }, pos, if (tried && pos == null) "Выберите должность" else null) { pos = it }
        SaveRow("Сохранить", nav) {
            tried = true
            if (last.isNotBlank() && first.isNotBlank() && phone.phoneOk() && pos != null) {
                vm.saveEmployee(Employee(id, last.trim(), first.trim(), middle.trim(), phone.trim(), Positions[pos!!]))
                nav.popBackStack()
            }
        }
    }
}

// ======================= МАРКА =======================
@Composable
fun BrandFormScreen(vm: MainViewModel, nav: NavController, id: Int) {
    val scope = rememberCoroutineScope()
    var name by remember { mutableStateOf("") }; var tried by remember { mutableStateOf(false) }
    LaunchedEffect(id) { if (id != 0) vm.getBrand(id)?.let { name = it.brandName } }
    FormScreen(if (id == 0) "Новая марка" else "Марка", nav) {
        Field(name, { name = it }, "Название марки", if (tried && name.isBlank()) REQ else null)
        SaveRow("Сохранить", nav) {
            tried = true
            if (name.isNotBlank()) scope.launch { if (vm.saveBrand(Brand(id, name.trim()))) nav.popBackStack() }
        }
    }
}

// ======================= МОДЕЛЬ =======================
@Composable
fun ModelFormScreen(vm: MainViewModel, nav: NavController, id: Int) {
    val scope = rememberCoroutineScope()
    val brands by vm.brands.collectAsState()
    var brandId by remember { mutableStateOf<Int?>(null) }; var name by remember { mutableStateOf("") }
    var tried by remember { mutableStateOf(false) }
    LaunchedEffect(id) { if (id != 0) vm.getModel(id)?.let { brandId = it.idBrand; name = it.modelName } }
    FormScreen(if (id == 0) "Новая модель" else "Модель", nav) {
        Dropdown("Марка", brands.map { it.id to it.brandName }, brandId, if (tried && brandId == null) "Выберите марку" else null) { brandId = it }
        Field(name, { name = it }, "Название модели", if (tried && name.isBlank()) REQ else null)
        SaveRow("Сохранить", nav) {
            tried = true
            if (brandId != null && name.isNotBlank()) scope.launch { if (vm.saveModel(CarModel(id, brandId!!, name.trim()))) nav.popBackStack() }
        }
    }
}

// ======================= КОМПЛЕКТАЦИЯ =======================
@Composable
fun ComponentFormScreen(vm: MainViewModel, nav: NavController, id: Int) {
    val models by vm.models.collectAsState()
    var modelId by remember { mutableStateOf<Int?>(null) }; var trim by remember { mutableStateOf("") }
    var engine by remember { mutableStateOf("") }; var trans by remember { mutableStateOf<Int?>(null) }
    var drive by remember { mutableStateOf<Int?>(null) }; var features by remember { mutableStateOf("") }
    var tried by remember { mutableStateOf(false) }
    LaunchedEffect(id) {
        if (id != 0) vm.getComponent(id)?.let {
            modelId = it.idModel; trim = it.trimName; engine = it.engineVolume
            trans = Transmissions.indexOf(it.transmission).takeIf { i -> i >= 0 }; drive = DriveTypes.indexOf(it.driveType).takeIf { i -> i >= 0 }
            features = it.standardFeatures
        }
    }
    FormScreen(if (id == 0) "Новая комплектация" else "Комплектация", nav) {
        Dropdown("Модель", models.map { it.model.id to "${it.brandName} ${it.model.modelName}" }, modelId, if (tried && modelId == null) "Выберите модель" else null) { modelId = it }
        Field(trim, { trim = it }, "Название комплектации", if (tried && trim.isBlank()) REQ else null)
        Field(engine, { engine = it }, "Объём двигателя (например, 2.0 л)", if (tried && engine.isBlank()) REQ else null)
        Dropdown("Коробка передач", Transmissions.mapIndexed { i, t -> i to t }, trans, if (tried && trans == null) "Выберите коробку" else null) { trans = it }
        Dropdown("Тип привода", DriveTypes.mapIndexed { i, t -> i to t }, drive, if (tried && drive == null) "Выберите привод" else null) { drive = it }
        Field(features, { features = it }, "Стандартное оснащение", null, singleLine = false)
        SaveRow("Сохранить", nav) {
            tried = true
            if (modelId != null && trim.isNotBlank() && engine.isNotBlank() && trans != null && drive != null) {
                vm.saveComponent(Component(id, modelId!!, trim.trim(), engine.trim(), Transmissions[trans!!], DriveTypes[drive!!], features.trim()))
                nav.popBackStack()
            }
        }
    }
}

// ======================= ПРОДАЖА =======================
@Composable
fun SaleFormScreen(vm: MainViewModel, nav: NavController, id: Int, preset: Int) {
    val scope = rememberCoroutineScope()
    val clients by vm.clients.collectAsState()
    val employees by vm.employees.collectAsState()
    val cars by vm.cars.collectAsState()
    var clientId by remember { mutableStateOf<Int?>(null) }
    var employeeId by remember { mutableStateOf<Int?>(null) }
    var componentId by remember { mutableStateOf<Int?>(preset.takeIf { it != 0 }) }
    var date by remember { mutableStateOf<Long?>(null) }
    var summa by remember { mutableStateOf("") }
    var payment by remember { mutableStateOf<Int?>(null) }
    var additional by remember { mutableStateOf("") }
    var newClient by remember { mutableStateOf(false) }
    var last by remember { mutableStateOf("") }; var first by remember { mutableStateOf("") }
    var middle by remember { mutableStateOf("") }; var phone by remember { mutableStateOf("") }
    var passport by remember { mutableStateOf("") }
    var tried by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }

    LaunchedEffect(id) {
        if (id != 0) vm.getSale(id)?.let {
            clientId = it.idClient; employeeId = it.idEmployee; componentId = it.idComponent; date = it.dateSale
            summa = it.summa.toString().removeSuffix(".0"); payment = Payments.indexOf(it.payment).takeIf { i -> i >= 0 }; additional = it.additional
        } else date = dayStart(System.currentTimeMillis())
    }
    val car = cars.firstOrNull { it.id == componentId }
    val summaVal = summa.replace(',', '.').toDoubleOrNull()?.takeIf { it > 0 }
    val today = dayStart(System.currentTimeMillis())
    val dateOk = date != null && date!! <= today
    val isNew = newClient && id == 0

    FormScreen(if (id == 0) "Новая продажа" else "Продажа", nav) {
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(CardGradient).padding(20.dp)) {
            Text(car?.let { "${it.brandName} ${it.modelName}" } ?: "Выберите автомобиль", color = Color.White, fontFamily = Mono, fontSize = 20.sp, fontWeight = FontWeight.Medium)
            Text(car?.let { "${it.trimName}, ${it.engineVolume}, ${it.transmission}" } ?: "", color = Color.White.copy(alpha = 0.8f), fontFamily = Mono, fontSize = 12.sp)
            Spacer(Modifier.height(18.dp))
            Text("СУММА", color = Color.White.copy(alpha = 0.7f), fontFamily = Mono, fontSize = 12.sp)
            Text(money(summaVal ?: 0.0), color = Color.White, fontFamily = Mono, fontSize = 28.sp, fontWeight = FontWeight.Medium)
        }
        Spacer(Modifier.height(10.dp))
        Dropdown("Автомобиль (комплектация)", cars.map { it.id to "${it.brandName} ${it.modelName}, ${it.trimName}" }, componentId, if (tried && componentId == null) "Выберите автомобиль" else null) { componentId = it }

        if (id == 0) Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterPill("Существующий клиент", !newClient) { newClient = false }
            FilterPill("Новый клиент", newClient) { newClient = true }
        }
        if (!isNew) {
            Dropdown("Клиент", clients.map { it.id to "${it.lastName} ${it.firstName}" }, clientId, if (tried && clientId == null) "Выберите клиента" else null) { clientId = it }
        } else {
            Field(last, { last = it }, "Фамилия", if (tried && last.isBlank()) REQ else null)
            Field(first, { first = it }, "Имя", if (tried && first.isBlank()) REQ else null)
            Field(middle, { middle = it }, "Отчество", null)
            Field(phone, { phone = it }, "Телефон", if (tried && !phone.phoneOk()) "Минимум 10 цифр" else null, KeyboardType.Phone)
            Field(passport, { passport = it }, "Паспорт (серия и номер)", if (tried && !passport.passportOk()) "Ровно 10 цифр" else null, KeyboardType.Number)
        }
        Dropdown("Сотрудник", employees.map { it.id to "${it.lastName} ${it.firstName}, ${it.position}" }, employeeId, if (tried && employeeId == null) "Выберите сотрудника" else null) { employeeId = it }
        DateField("Дата продажи", date, if (tried && !dateOk) "Укажите дату не позже сегодняшней" else null) { date = it }
        Field(summa, { summa = it }, "Сумма, ₽", if (tried && summaVal == null) "Число больше 0" else null, KeyboardType.Decimal)
        Dropdown("Способ оплаты", Payments.mapIndexed { i, p -> i to p }, payment, if (tried && payment == null) "Выберите способ оплаты" else null) { payment = it }
        Field(additional, { additional = it }, "Дополнительное оборудование, примечания", null, singleLine = false)
        Text(
            if (isNew) "Клиент и продажа сохранятся одной транзакцией: при ошибке не сохранится ничего." else "Сумму, дату и уникальность паспорта проверяют триггеры базы данных.",
            color = Muted, fontSize = 12.sp
        )

        SaveRow(if (id == 0) "Оформить" else "Сохранить", nav) {
            tried = true
            val clientOk = if (isNew) last.isNotBlank() && first.isNotBlank() && phone.phoneOk() && passport.passportOk() else clientId != null
            if (clientOk && employeeId != null && componentId != null && dateOk && summaVal != null && payment != null && !saving) {
                val sale = Sale(id, clientId ?: 0, componentId!!, employeeId!!, date!!, summaVal, Payments[payment!!], additional.trim().ifBlank { "Без дополнительного оборудования" })
                saving = true
                scope.launch {
                    val ok = if (isNew) vm.sellToNewClient(Client(0, last.trim(), first.trim(), middle.trim(), phone.trim(), passport.trim()), sale) else vm.saveSale(sale)
                    saving = false
                    if (ok) nav.popBackStack()
                }
            }
        }
    }
}
