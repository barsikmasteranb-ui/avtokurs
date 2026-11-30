package com.example.autosalon.data

import androidx.room.*

@Entity(tableName = "brands")
data class Brand(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val brandName: String
)

@Entity(
    tableName = "car_models",
    foreignKeys = [ForeignKey(Brand::class, ["id"], ["idBrand"], onDelete = ForeignKey.RESTRICT)],
    indices = [Index("idBrand")]
)
data class CarModel(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val idBrand: Int,
    val modelName: String
)

// Комплектация конкретной модели (таблица Components на схеме)
@Entity(
    tableName = "components",
    foreignKeys = [ForeignKey(CarModel::class, ["id"], ["idModel"], onDelete = ForeignKey.RESTRICT)],
    indices = [Index("idModel")]
)
data class Component(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val idModel: Int,
    val trimName: String,
    val engineVolume: String,
    val transmission: String,
    val driveType: String,
    val standardFeatures: String
)

@Entity(tableName = "clients")
data class Client(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val lastName: String,
    val firstName: String,
    val middleName: String,
    val phone: String,
    val passport: String
)

// Сотрудники (Sotrudniki на схеме)
@Entity(tableName = "employees")
data class Employee(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val lastName: String,
    val firstName: String,
    val middleName: String,
    val phone: String,
    val position: String
)

@Entity(
    tableName = "sales",
    foreignKeys = [
        ForeignKey(Client::class, ["id"], ["idClient"], onDelete = ForeignKey.RESTRICT),
        ForeignKey(Component::class, ["id"], ["idComponent"], onDelete = ForeignKey.RESTRICT),
        ForeignKey(Employee::class, ["id"], ["idEmployee"], onDelete = ForeignKey.RESTRICT)
    ],
    indices = [Index("idClient"), Index("idComponent"), Index("idEmployee")]
)
data class Sale(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val idClient: Int,
    val idComponent: Int,
    val idEmployee: Int,
    val dateSale: Long,         // начало дня, epoch millis
    val summa: Double,          // на схеме text; хранится числом для расчётов
    val payment: String,        // способ оплаты
    val additional: String      // дополнительное оборудование, примечания
)

// ---- результаты JOIN-запросов ----
data class ModelWithBrand(@Embedded val model: CarModel, val brandName: String)

data class CarItem(
    val id: Int,
    val idBrand: Int,
    val idModel: Int,
    val brandName: String,
    val modelName: String,
    val trimName: String,
    val engineVolume: String,
    val transmission: String,
    val driveType: String,
    val standardFeatures: String,
    val salesCount: Int,
    val avgPrice: Double?
)

data class SaleDetails(
    val id: Int,
    val dateSale: Long,
    val summa: Double,
    val payment: String,
    val additional: String,
    val idComponent: Int,
    val clientName: String,
    val employeeName: String,
    val carName: String,
    val trimName: String
)
