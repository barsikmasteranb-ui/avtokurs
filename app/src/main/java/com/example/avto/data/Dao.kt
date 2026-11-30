package com.example.autosalon.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface BrandDao {
    @Query("SELECT * FROM brands ORDER BY brandName") fun getAll(): Flow<List<Brand>>
    @Query("SELECT * FROM brands WHERE id = :id") suspend fun getById(id: Int): Brand?
    @Insert suspend fun insert(b: Brand): Long
    @Update suspend fun update(b: Brand)
    @Delete suspend fun delete(b: Brand)
}

@Dao
interface ModelDao {
    @Query("""SELECT m.*, b.brandName AS brandName FROM car_models m
        INNER JOIN brands b ON b.id = m.idBrand ORDER BY b.brandName, m.modelName""")
    fun getAllWithBrand(): Flow<List<ModelWithBrand>>
    @Query("SELECT * FROM car_models WHERE id = :id") suspend fun getById(id: Int): CarModel?
    @Insert suspend fun insert(m: CarModel): Long
    @Update suspend fun update(m: CarModel)
    @Delete suspend fun delete(m: CarModel)
}

@Dao
interface ComponentDao {
    // JOIN: комплектация + модель + марка, плюс число продаж и средняя цена продаж (подзапросы)
    @Query("""
        SELECT c.id AS id, b.id AS idBrand, m.id AS idModel, b.brandName AS brandName, m.modelName AS modelName,
               c.trimName AS trimName, c.engineVolume AS engineVolume, c.transmission AS transmission,
               c.driveType AS driveType, c.standardFeatures AS standardFeatures,
               (SELECT COUNT(*) FROM sales s WHERE s.idComponent = c.id) AS salesCount,
               (SELECT AVG(s.summa) FROM sales s WHERE s.idComponent = c.id) AS avgPrice
        FROM components c
        INNER JOIN car_models m ON m.id = c.idModel
        INNER JOIN brands b ON b.id = m.idBrand
        ORDER BY b.brandName, m.modelName, c.trimName
    """)
    fun getAllItems(): Flow<List<CarItem>>
    @Query("SELECT * FROM components WHERE id = :id") suspend fun getById(id: Int): Component?
    @Insert suspend fun insert(c: Component): Long
    @Update suspend fun update(c: Component)
    @Delete suspend fun delete(c: Component)
}

@Dao
interface ClientDao {
    @Query("SELECT * FROM clients ORDER BY lastName") fun getAll(): Flow<List<Client>>
    @Query("SELECT * FROM clients WHERE id = :id") suspend fun getById(id: Int): Client?
    @Insert suspend fun insert(c: Client): Long
    @Update suspend fun update(c: Client)
    @Delete suspend fun delete(c: Client)
}

@Dao
interface EmployeeDao {
    @Query("SELECT * FROM employees ORDER BY lastName") fun getAll(): Flow<List<Employee>>
    @Query("SELECT * FROM employees WHERE id = :id") suspend fun getById(id: Int): Employee?
    @Insert suspend fun insert(e: Employee): Long
    @Update suspend fun update(e: Employee)
    @Delete suspend fun delete(e: Employee)
}

@Dao
interface SaleDao {
    // JOIN: клиент, сотрудник и автомобиль (комплектация -> модель -> марка) по названиям
    @Query("""
        SELECT s.id AS id, s.dateSale AS dateSale, s.summa AS summa, s.payment AS payment, s.additional AS additional,
               s.idComponent AS idComponent,
               (cl.lastName || ' ' || cl.firstName) AS clientName,
               (e.lastName || ' ' || e.firstName) AS employeeName,
               (b.brandName || ' ' || m.modelName) AS carName,
               c.trimName AS trimName
        FROM sales s
        INNER JOIN clients cl ON cl.id = s.idClient
        INNER JOIN employees e ON e.id = s.idEmployee
        INNER JOIN components c ON c.id = s.idComponent
        INNER JOIN car_models m ON m.id = c.idModel
        INNER JOIN brands b ON b.id = m.idBrand
        ORDER BY s.dateSale DESC
    """)
    fun getAllDetailed(): Flow<List<SaleDetails>>
    @Query("SELECT * FROM sales WHERE id = :id") suspend fun getById(id: Int): Sale?
    @Insert suspend fun insert(s: Sale): Long
    @Update suspend fun update(s: Sale)
    @Query("DELETE FROM sales WHERE id = :id") suspend fun deleteById(id: Int)
}
