package com.example.autosalon.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import java.util.Calendar

@Database(
    entities = [Brand::class, CarModel::class, Component::class, Client::class, Employee::class, Sale::class],
    version = 1, exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun brandDao(): BrandDao
    abstract fun modelDao(): ModelDao
    abstract fun componentDao(): ComponentDao
    abstract fun clientDao(): ClientDao
    abstract fun employeeDao(): EmployeeDao
    abstract fun saleDao(): SaleDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null
        fun get(context: Context): AppDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "autosalon.db")
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) { super.onCreate(db); seed(db) }              // тестовые данные
                    override fun onOpen(db: SupportSQLiteDatabase) { super.onOpen(db); TRIGGERS.forEach { db.execSQL(it) } } // триггеры
                })
                .build().also { INSTANCE = it }
        }
    }
}

/** Триггеры целостности данных. */
private val TRIGGERS = listOf(
    // 1-2. Сумма продажи должна быть положительной
    """CREATE TRIGGER IF NOT EXISTS trg_sale_summa_insert BEFORE INSERT ON sales
    BEGIN
        SELECT RAISE(ABORT, 'Сумма продажи должна быть больше нуля') WHERE NEW.summa <= 0;
    END""",
    """CREATE TRIGGER IF NOT EXISTS trg_sale_summa_update BEFORE UPDATE ON sales
    BEGIN
        SELECT RAISE(ABORT, 'Сумма продажи должна быть больше нуля') WHERE NEW.summa <= 0;
    END""",
    // 3-4. Дата продажи не может быть в будущем (допускается сегодняшний день)
    """CREATE TRIGGER IF NOT EXISTS trg_sale_date_insert BEFORE INSERT ON sales
    BEGIN
        SELECT RAISE(ABORT, 'Дата продажи не может быть в будущем')
        WHERE NEW.dateSale > (CAST(strftime('%s', 'now') AS INTEGER) * 1000 + 86400000);
    END""",
    """CREATE TRIGGER IF NOT EXISTS trg_sale_date_update BEFORE UPDATE ON sales
    BEGIN
        SELECT RAISE(ABORT, 'Дата продажи не может быть в будущем')
        WHERE NEW.dateSale > (CAST(strftime('%s', 'now') AS INTEGER) * 1000 + 86400000);
    END""",
    // 5-6. Марка уникальна
    """CREATE TRIGGER IF NOT EXISTS trg_brand_unique_insert BEFORE INSERT ON brands
    BEGIN
        SELECT RAISE(ABORT, 'Такая марка уже есть') WHERE EXISTS (SELECT 1 FROM brands WHERE brandName = NEW.brandName);
    END""",
    """CREATE TRIGGER IF NOT EXISTS trg_brand_unique_update BEFORE UPDATE ON brands
    BEGIN
        SELECT RAISE(ABORT, 'Такая марка уже есть') WHERE EXISTS (SELECT 1 FROM brands WHERE id <> NEW.id AND brandName = NEW.brandName);
    END""",
    // 7-8. Модель уникальна в пределах марки
    """CREATE TRIGGER IF NOT EXISTS trg_model_unique_insert BEFORE INSERT ON car_models
    BEGIN
        SELECT RAISE(ABORT, 'Такая модель уже есть у этой марки')
        WHERE EXISTS (SELECT 1 FROM car_models WHERE idBrand = NEW.idBrand AND modelName = NEW.modelName);
    END""",
    """CREATE TRIGGER IF NOT EXISTS trg_model_unique_update BEFORE UPDATE ON car_models
    BEGIN
        SELECT RAISE(ABORT, 'Такая модель уже есть у этой марки')
        WHERE EXISTS (SELECT 1 FROM car_models WHERE id <> NEW.id AND idBrand = NEW.idBrand AND modelName = NEW.modelName);
    END""",
    // 9-10. Паспорт клиента уникален
    """CREATE TRIGGER IF NOT EXISTS trg_client_passport_insert BEFORE INSERT ON clients
    BEGIN
        SELECT RAISE(ABORT, 'Клиент с таким паспортом уже есть') WHERE EXISTS (SELECT 1 FROM clients WHERE passport = NEW.passport);
    END""",
    """CREATE TRIGGER IF NOT EXISTS trg_client_passport_update BEFORE UPDATE ON clients
    BEGIN
        SELECT RAISE(ABORT, 'Клиент с таким паспортом уже есть') WHERE EXISTS (SELECT 1 FROM clients WHERE id <> NEW.id AND passport = NEW.passport);
    END"""
)

private fun seed(db: SupportSQLiteDatabase) {
    val day = 24L * 60 * 60 * 1000
    val today = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    val brands = listOf("Toyota", "BMW", "Mercedes-Benz", "Audi", "Volkswagen", "Skoda", "Kia", "Hyundai", "Lexus", "Tesla")
    brands.forEachIndexed { i, n -> db.execSQL("INSERT INTO brands(id, brandName) VALUES (?,?)", arrayOf(i + 1, n)) }

    // марка, модель
    val models = listOf(
        1 to "Camry", 1 to "RAV4", 2 to "3 Series", 2 to "X5", 3 to "E-Class", 4 to "A6",
        5 to "Tiguan", 6 to "Octavia", 7 to "Sportage", 8 to "Tucson", 9 to "RX", 10 to "Model S"
    )
    models.forEachIndexed { i, m -> db.execSQL("INSERT INTO car_models(id, idBrand, modelName) VALUES (?,?,?)", arrayOf(i + 1, m.first, m.second)) }

    // модель, комплектация, объём двигателя, коробка, привод, стандартное оснащение
    val comps = listOf(
        listOf(1, "Comfort", "2.0 л", "Автомат", "Передний", "Климат-контроль, камера заднего вида, мультимедиа 8 дюймов"),
        listOf(1, "Luxe", "2.5 л", "Автомат", "Передний", "Кожаный салон, подогрев сидений, адаптивный круиз-контроль"),
        listOf(2, "Style", "2.0 л", "Вариатор", "Полный", "Светодиодные фары, камера, разъёмы USB-C"),
        listOf(3, "320i", "2.0 л", "Автомат", "Задний", "Спортивные сиденья, M-руль, навигация"),
        listOf(4, "xDrive40i", "3.0 л", "Автомат", "Полный", "Пневмоподвеска, панорамная крыша, камеры 360 градусов"),
        listOf(5, "E200", "2.0 л", "Автомат", "Задний", "Мультимедиа MBUX, светодиодные фары, кожаный салон"),
        listOf(6, "45 TFSI", "2.0 л", "Робот", "Полный", "Виртуальная панель, матричные фары, премиальная аудиосистема"),
        listOf(7, "Comfortline", "1.4 л", "Робот", "Передний", "Адаптивный круиз-контроль, камера заднего вида, климат-контроль"),
        listOf(8, "Ambition", "1.6 л", "Механика", "Передний", "Кондиционер, система стабилизации, мультируль"),
        listOf(9, "Prestige", "2.0 л", "Автомат", "Полный", "Кожаный салон, панорамная крыша, камера 360 градусов"),
        listOf(10, "Active", "2.0 л", "Автомат", "Передний", "Подогрев сидений, камера, круиз-контроль"),
        listOf(11, "350", "3.5 л", "Автомат", "Полный", "Мультимедиа Lexus, адаптивные фары, кожаный салон"),
        listOf(12, "Long Range", "Электро", "Автомат", "Полный", "Автопилот, 17-дюймовый экран, стеклянная крыша"),
        listOf(12, "Plaid", "Электро", "Автомат", "Полный", "Разгон до сотни за 2,1 с, штурвал, премиальная аудиосистема")
    )
    comps.forEachIndexed { i, c ->
        db.execSQL(
            "INSERT INTO components(id, idModel, trimName, engineVolume, transmission, driveType, standardFeatures) VALUES (?,?,?,?,?,?,?)",
            arrayOf(i + 1, c[0], c[1], c[2], c[3], c[4], c[5])
        )
    }

    val clients = listOf(
        listOf("Смирнов", "Алексей", "Петрович", "+79106000001", "4510 123401"),
        listOf("Кузнецова", "Мария", "Ивановна", "+79106000002", "4511 123402"),
        listOf("Попов", "Дмитрий", "Сергеевич", "+79106000003", "4512 123403"),
        listOf("Соколова", "Анна", "Викторовна", "+79106000004", "4513 123404"),
        listOf("Михайлов", "Игорь", "Олегович", "+79106000005", "4514 123405"),
        listOf("Новикова", "Екатерина", "Андреевна", "+79106000006", "4515 123406"),
        listOf("Фёдоров", "Павел", "Николаевич", "+79106000007", "4516 123407"),
        listOf("Морозова", "Ольга", "Дмитриевна", "+79106000008", "4517 123408"),
        listOf("Волков", "Артём", "Александрович", "+79106000009", "4518 123409"),
        listOf("Алексеева", "Дарья", "Сергеевна", "+79106000010", "4519 123410")
    )
    clients.forEachIndexed { i, c ->
        db.execSQL("INSERT INTO clients(id, lastName, firstName, middleName, phone, passport) VALUES (?,?,?,?,?,?)", arrayOf(i + 1, c[0], c[1], c[2], c[3], c[4]))
    }

    val employees = listOf(
        listOf("Андреев", "Сергей", "Викторович", "+79107000001", "Менеджер по продажам"),
        listOf("Белоусова", "Ирина", "Павловна", "+79107000002", "Менеджер по продажам"),
        listOf("Васильев", "Дмитрий", "Олегович", "+79107000003", "Старший менеджер"),
        listOf("Григорьева", "Анна", "Михайловна", "+79107000004", "Менеджер по продажам"),
        listOf("Дмитриев", "Максим", "Сергеевич", "+79107000005", "Консультант"),
        listOf("Егорова", "Елена", "Андреевна", "+79107000006", "Менеджер по кредитованию"),
        listOf("Зайцев", "Артём", "Николаевич", "+79107000007", "Специалист trade-in"),
        listOf("Ильина", "Ольга", "Валерьевна", "+79107000008", "Менеджер по продажам"),
        listOf("Козлов", "Михаил", "Александрович", "+79107000009", "Руководитель отдела продаж"),
        listOf("Лебедева", "Наталья", "Игоревна", "+79107000010", "Консультант")
    )
    employees.forEachIndexed { i, e ->
        db.execSQL("INSERT INTO employees(id, lastName, firstName, middleName, phone, position) VALUES (?,?,?,?,?,?)", arrayOf(i + 1, e[0], e[1], e[2], e[3], e[4]))
    }

    // клиент, комплектация, сотрудник, дней назад, сумма, оплата, дополнительно
    val sales = listOf(
        listOf(1, 1, 1, 60, 2450000.0, "Наличные", "Коврики, сигнализация"),
        listOf(2, 5, 2, 55, 9850000.0, "Кредит", "Тонировка, защита кузова"),
        listOf(3, 3, 1, 48, 3100000.0, "Карта", "Зимние шины"),
        listOf(4, 8, 3, 41, 2650000.0, "Лизинг", "Без дополнительного оборудования"),
        listOf(5, 10, 2, 35, 3300000.0, "Кредит", "Набор автомобилиста"),
        listOf(6, 2, 4, 29, 3050000.0, "Карта", "Ковры, подогрев руля"),
        listOf(7, 14, 5, 22, 12900000.0, "Наличные", "Домашняя зарядная станция"),
        listOf(8, 9, 3, 17, 1850000.0, "Кредит", "Защита картера"),
        listOf(9, 6, 6, 11, 5200000.0, "Лизинг", "Расширенная гарантия"),
        listOf(10, 12, 1, 6, 7450000.0, "Карта", "Тонировка"),
        listOf(1, 11, 2, 3, 3050000.0, "Наличные", "Без дополнительного оборудования"),
        listOf(3, 13, 4, 1, 9600000.0, "Кредит", "Зарядный кабель")
    )
    sales.forEachIndexed { i, s ->
        db.execSQL(
            "INSERT INTO sales(id, idClient, idComponent, idEmployee, dateSale, summa, payment, additional) VALUES (?,?,?,?,?,?,?,?)",
            arrayOf(i + 1, s[0], s[1], s[2], today - (s[3] as Int) * day, s[4], s[5], s[6])
        )
    }
}
