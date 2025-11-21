package cr.ac.utn.movil

import android.os.Bundle
import android.util.Patterns
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import cr.ac.utn.movil.controller.InventoryController
import cr.ac.utn.movil.databinding.ActivityInventoryBinding
import cr.ac.utn.movil.identities.InventoryEntity
import cr.ac.utn.movil.util.util
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class InventoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityInventoryBinding
    private val controller = InventoryController()
    private var selectedInventoryId: String? = null
    private lateinit var adapter: InventoryAdapter
    private lateinit var dateFormatter: DateTimeFormatter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInventoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dateFormatter = DateTimeFormatter.ofPattern(getString(R.string.inv_datetime_format))

        setupProviderSpinner()
        setupRecyclerView()
        setupButtons()
        setDefaultDateTime()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_crud, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.mnu_save -> {
                util.showDialogCondition(this, getString(R.string.TextSaveActionQuestion)) {
                    saveOrUpdate()
                }
                true
            }
            R.id.mnu_delete -> {
                util.showDialogCondition(this, getString(R.string.TextDeleteActionQuestion)) {
                    deleteInventory()
                }
                true
            }
            R.id.mnu_cancel -> {
                clearForm()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun setupProviderSpinner() {
        val providers = resources.getStringArray(R.array.inv_provider_options)
        val spinnerAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            providers
        )
        binding.invProviderSpinner.adapter = spinnerAdapter
    }

    private fun setupRecyclerView() {
        adapter = InventoryAdapter { entity ->
            fillForm(entity)
        }
        binding.invInventoryList.layoutManager = LinearLayoutManager(this)
        binding.invInventoryList.adapter = adapter
        refreshList()
    }

    private fun setupButtons() {
        binding.invBtnCreate.setOnClickListener { saveOrUpdate(forceCreate = true) }
        binding.invBtnUpdate.setOnClickListener { saveOrUpdate() }
        binding.invBtnDelete.setOnClickListener { deleteInventory() }
    }

    private fun setDefaultDateTime() {
        binding.invDateTimeInput.setText(LocalDateTime.now().format(dateFormatter))
    }

    private fun fillForm(entity: InventoryEntity) {
        selectedInventoryId = entity.ID
        binding.invPersonIdInput.setText(entity.personId)
        binding.invPersonNameInput.setText(entity.personName)
        binding.invPersonEmailInput.setText(entity.personEmail)
        binding.invProductCodeInput.setText(entity.productCode)
        binding.invProductNameInput.setText(entity.productName)
        binding.invQuantityInput.setText(entity.quantity.toString())
        binding.invCostPerUnitInput.setText(entity.costPerUnit.toString())
        binding.invDateTimeInput.setText(entity.dateTime)
        val providerPosition = resources.getStringArray(R.array.inv_provider_options).indexOf(entity.provider)
        if (providerPosition >= 0) {
            binding.invProviderSpinner.setSelection(providerPosition)
        }
    }

    private fun clearForm() {
        selectedInventoryId = null
        binding.invPersonIdInput.text?.clear()
        binding.invPersonNameInput.text?.clear()
        binding.invPersonEmailInput.text?.clear()
        binding.invProductCodeInput.text?.clear()
        binding.invProductNameInput.text?.clear()
        binding.invQuantityInput.text?.clear()
        binding.invCostPerUnitInput.text?.clear()
        setDefaultDateTime()
        binding.invProviderSpinner.setSelection(0)
        clearErrors()
    }

    private fun clearErrors() {
        binding.invPersonIdLayout.error = null
        binding.invPersonNameLayout.error = null
        binding.invPersonEmailLayout.error = null
        binding.invProductCodeLayout.error = null
        binding.invProductNameLayout.error = null
        binding.invQuantityLayout.error = null
        binding.invCostPerUnitLayout.error = null
        binding.invDateTimeLayout.error = null
    }

    private fun saveOrUpdate(forceCreate: Boolean = false) {
        clearErrors()
        val entity = validateAndBuildEntity() ?: return

        val isCreate = forceCreate || selectedInventoryId == null
        val success = if (isCreate) {
            controller.create(entity)
        } else {
            entity.ID = selectedInventoryId ?: ""
            controller.update(entity)
        }

        if (success) {
            Toast.makeText(this, getString(R.string.inv_message_save_success), Toast.LENGTH_SHORT).show()
            clearForm()
            refreshList()
        } else {
            Toast.makeText(this, getString(R.string.inv_message_duplicate_error), Toast.LENGTH_LONG).show()
        }
    }

    private fun deleteInventory() {
        val id = selectedInventoryId
        if (id.isNullOrEmpty()) {
            Toast.makeText(this, getString(R.string.inv_message_select_item), Toast.LENGTH_SHORT).show()
            return
        }
        controller.delete(id)
        Toast.makeText(this, getString(R.string.inv_message_delete_success), Toast.LENGTH_SHORT).show()
        clearForm()
        refreshList()
    }

    private fun refreshList() {
        adapter.submitList(controller.getAll())
    }

    private fun validateAndBuildEntity(): InventoryEntity? {
        val personId = binding.invPersonIdInput.text?.toString()?.trim().orEmpty()
        val personName = binding.invPersonNameInput.text?.toString()?.trim().orEmpty()
        val personEmail = binding.invPersonEmailInput.text?.toString()?.trim().orEmpty()
        val productCode = binding.invProductCodeInput.text?.toString()?.trim().orEmpty()
        val productName = binding.invProductNameInput.text?.toString()?.trim().orEmpty()
        val quantityText = binding.invQuantityInput.text?.toString()?.trim().orEmpty()
        val costText = binding.invCostPerUnitInput.text?.toString()?.trim().orEmpty()
        val dateTimeText = binding.invDateTimeInput.text?.toString()?.trim().orEmpty()
        val provider = binding.invProviderSpinner.selectedItem?.toString()?.trim().orEmpty()

        var hasError = false

        if (personId.isEmpty()) {
            binding.invPersonIdLayout.error = getString(R.string.inv_error_required)
            hasError = true
        }

        if (personName.isEmpty()) {
            binding.invPersonNameLayout.error = getString(R.string.inv_error_required)
            hasError = true
        }

        if (personEmail.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(personEmail).matches()) {
            binding.invPersonEmailLayout.error = getString(R.string.inv_error_email)
            hasError = true
        }

        if (productCode.isEmpty()) {
            binding.invProductCodeLayout.error = getString(R.string.inv_error_required)
            hasError = true
        }

        if (productName.isEmpty()) {
            binding.invProductNameLayout.error = getString(R.string.inv_error_required)
            hasError = true
        }

        val quantity = quantityText.toIntOrNull()
        if (quantity == null || quantity <= 0) {
            binding.invQuantityLayout.error = getString(R.string.inv_error_quantity)
            hasError = true
        }

        val cost = costText.toDoubleOrNull()
        if (cost == null || cost <= 0) {
            binding.invCostPerUnitLayout.error = getString(R.string.inv_error_cost)
            hasError = true
        }

        val dateTime: LocalDateTime? = try {
            LocalDateTime.parse(dateTimeText, dateFormatter)
        } catch (ex: Exception) {
            null
        }

        if (dateTime == null) {
            binding.invDateTimeLayout.error = getString(R.string.inv_error_datetime_format)
            hasError = true
        } else if (dateTime.isAfter(LocalDateTime.now())) {
            binding.invDateTimeLayout.error = getString(R.string.inv_error_datetime_future)
            hasError = true
        }

        if (hasError) {
            return null
        }

        val entity = InventoryEntity(
            personId = personId,
            personName = personName,
            personEmail = personEmail,
            productCode = productCode,
            productName = productName,
            quantity = quantity ?: 0,
            provider = provider,
            costPerUnit = cost ?: 0.0,
            dateTime = dateTimeText
        )

        if (!selectedInventoryId.isNullOrEmpty()) {
            entity.ID = selectedInventoryId!!
        }

        return entity
    }

    private class InventoryAdapter(
        private val onItemSelected: (InventoryEntity) -> Unit
    ) : RecyclerView.Adapter<InventoryViewHolder>() {

        private val items = mutableListOf<InventoryEntity>()

        override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): InventoryViewHolder {
            val view = android.view.LayoutInflater.from(parent.context)
                .inflate(R.layout.inventory_item, parent, false)
            return InventoryViewHolder(view, onItemSelected)
        }

        override fun getItemCount(): Int = items.size

        override fun onBindViewHolder(holder: InventoryViewHolder, position: Int) {
            holder.bind(items[position])
        }

        fun submitList(newItems: List<InventoryEntity>) {
            items.clear()
            items.addAll(newItems)
            notifyDataSetChanged()
        }
    }

    private class InventoryViewHolder(
        itemView: View,
        private val onItemSelected: (InventoryEntity) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {

        fun bind(entity: InventoryEntity) {
            itemView.findViewById<android.widget.TextView>(R.id.inv_item_product_code).text =
                entity.productCode
            itemView.findViewById<android.widget.TextView>(R.id.inv_item_product_name).text =
                entity.productName
            itemView.findViewById<android.widget.TextView>(R.id.inv_item_provider).text =
                entity.provider
            itemView.findViewById<android.widget.TextView>(R.id.inv_item_quantity).text =
                itemView.context.getString(R.string.inv_item_quantity_label, entity.quantity)
            itemView.findViewById<android.widget.TextView>(R.id.inv_item_cost).text =
                itemView.context.getString(R.string.inv_item_cost_label, entity.costPerUnit)
            itemView.findViewById<android.widget.TextView>(R.id.inv_item_datetime).text =
                entity.dateTime

            itemView.setOnClickListener {
                onItemSelected(entity)
            }
        }
    }
}
