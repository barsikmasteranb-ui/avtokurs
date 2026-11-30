package com.example.autosalon.data

import androidx.room.withTransaction

class AppRepository(private val db: AppDatabase) {
    private val brands = db.brandDao()
    private val models = db.modelDao()
    private val components = db.componentDao()
    private val clients = db.clientDao()
    private val employees = db.employeeDao()
    private val sales = db.saleDao()

    val allBrands = brands.getAll()
    val modelsWithBrand = models.getAllWithBrand()
    val carItems = components.getAllItems()
    val allClients = clients.getAll()
    val allEmployees = employees.getAll()
    val detailedSales = sales.getAllDetailed()

    suspend fun getBrand(id: Int) = brands.getById(id)
    suspend fun saveBrand(b: Brand) { if (b.id == 0) brands.insert(b) else brands.update(b) }
    suspend fun deleteBrand(b: Brand) = brands.delete(b)

    suspend fun getModel(id: Int) = models.getById(id)
    suspend fun saveModel(m: CarModel) { if (m.id == 0) models.insert(m) else models.update(m) }
    suspend fun deleteModel(m: CarModel) = models.delete(m)

    suspend fun getComponent(id: Int) = components.getById(id)
    suspend fun saveComponent(c: Component) { if (c.id == 0) components.insert(c) else components.update(c) }
    suspend fun deleteComponent(c: Component) = components.delete(c)

    suspend fun getClient(id: Int) = clients.getById(id)
    suspend fun saveClient(c: Client) { if (c.id == 0) clients.insert(c) else clients.update(c) }
    suspend fun deleteClient(c: Client) = clients.delete(c)

    suspend fun getEmployee(id: Int) = employees.getById(id)
    suspend fun saveEmployee(e: Employee) { if (e.id == 0) employees.insert(e) else employees.update(e) }
    suspend fun deleteEmployee(e: Employee) = employees.delete(e)

    suspend fun getSale(id: Int) = sales.getById(id)
    suspend fun saveSale(s: Sale) { if (s.id == 0) sales.insert(s) else sales.update(s) }
    suspend fun deleteSale(id: Int) = sales.deleteById(id)

    /**
     * Аналог хранимой процедуры «Оформить продажу новому клиенту».
     * Регистрация клиента и сама продажа выполняются ОДНОЙ транзакцией:
     * если триггер отклонит продажу (например, неверная сумма) или клиента (дубль паспорта),
     * откатывается всё и в базе не остаётся «лишнего» клиента.
     */
    suspend fun sellToNewClient(client: Client, sale: Sale): Int = db.withTransaction {
        val clientId = clients.insert(client.copy(id = 0)).toInt()
        sales.insert(sale.copy(id = 0, idClient = clientId)).toInt()
    }
}
