package cr.ac.utn.movil.controller

import cr.ac.utn.movil.data.MemoryDataManager
import cr.ac.utn.movil.identities.InventoryEntity
import cr.ac.utn.movil.interfaces.IDataManager

class InventoryController(
    private val dataManager: IDataManager = MemoryDataManager
) {

    fun create(entity: InventoryEntity): Boolean {
        if (isDuplicate(entity)) {
            return false
        }
        entity.ID = generateId(entity)
        dataManager.add(entity)
        return true
    }

    fun update(entity: InventoryEntity): Boolean {
        if (isDuplicate(entity)) {
            return false
        }
        entity.ID = generateId(entity)
        dataManager.update(entity)
        return true
    }

    fun delete(id: String) {
        dataManager.remove(id)
    }

    fun getAll(): List<InventoryEntity> =
        dataManager.getAll().filterIsInstance<InventoryEntity>()

    fun getById(id: String): InventoryEntity? =
        dataManager.getById(id) as? InventoryEntity

    private fun isDuplicate(entity: InventoryEntity): Boolean {
        return getAll().any {
            it.productCode.trim().equals(entity.productCode.trim(), ignoreCase = true) &&
                    it.dateTime.trim() == entity.dateTime.trim() &&
                    it.ID != entity.ID
        }
    }

    private fun generateId(entity: InventoryEntity): String {
        return "${entity.productCode.trim()}_${entity.dateTime.trim()}"
    }
}
