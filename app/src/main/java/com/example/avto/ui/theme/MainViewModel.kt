package com.example.autosalon.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.autosalon.data.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = AppRepository(AppDatabase.get(app))
    private fun <T> Flow<T>.state(init: T) = stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), init)

    val messages = MutableSharedFlow<String>(extraBufferCapacity = 1)

    val brands = repo.allBrands.state(emptyList())
    val models = repo.modelsWithBrand.state(emptyList())
    val cars = repo.carItems.state(emptyList())
    val clients = repo.allClients.state(emptyList())
    val employees = repo.allEmployees.state(emptyList())
    val sales = repo.detailedSales.state(emptyList())

    suspend fun getBrand(id: Int) = repo.getBrand(id)
    suspend fun getModel(id: Int) = repo.getModel(id)
    suspend fun getComponent(id: Int) = repo.getComponent(id)
    suspend fun getClient(id: Int) = repo.getClient(id)
    suspend fun getEmployee(id: Int) = repo.getEmployee(id)
    suspend fun getSale(id: Int) = repo.getSale(id)

    private fun errorText(e: Exception): String {
        val m = e.message.orEmpty()
        return when {
            "Сумма продажи" in m -> "Сумма продажи должна быть больше нуля"
            "Дата продажи" in m -> "Дата продажи не может быть в будущем"
            "Такая марка" in m -> "Такая марка уже есть"
            "Такая модель" in m -> "Такая модель уже есть у этой марки"
            "Клиент с таким паспортом" in m -> "Клиент с таким паспортом уже есть"
            else -> "Операция невозможна: запись связана с другими данными"
        }
    }
    private fun safe(block: suspend () -> Unit) = viewModelScope.launch {
        try { block() } catch (e: Exception) { messages.emit(errorText(e)) }
    }
    private suspend fun attempt(block: suspend () -> Unit): Boolean =
        try { block(); true } catch (e: Exception) { messages.emit(errorText(e)); false }

    // операции, после которых форма закрывается только при успехе
    suspend fun saveSale(s: Sale) = attempt { repo.saveSale(s) }
    /** «Оформить продажу новому клиенту»: клиент и продажа одной транзакцией. */
    suspend fun sellToNewClient(c: Client, s: Sale) = attempt { repo.sellToNewClient(c, s) }
    suspend fun saveClient(c: Client) = attempt { repo.saveClient(c) }
    suspend fun saveBrand(b: Brand) = attempt { repo.saveBrand(b) }
    suspend fun saveModel(m: CarModel) = attempt { repo.saveModel(m) }

    fun deleteSale(id: Int) = safe { repo.deleteSale(id) }
    fun deleteClient(c: Client) = safe { repo.deleteClient(c) }
    fun saveEmployee(e: Employee) = safe { repo.saveEmployee(e) }
    fun deleteEmployee(e: Employee) = safe { repo.deleteEmployee(e) }
    fun deleteBrand(b: Brand) = safe { repo.deleteBrand(b) }
    fun deleteModel(m: CarModel) = safe { repo.deleteModel(m) }
    fun saveComponent(c: Component) = safe { repo.saveComponent(c) }
    fun deleteComponent(c: Component) = safe { repo.deleteComponent(c) }
}
