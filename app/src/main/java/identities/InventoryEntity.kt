package cr.ac.utn.movil.identities

data class InventoryEntity(
    var personId: String = "",
    var personName: String = "",
    var personEmail: String = "",
    var productCode: String = "",
    var productName: String = "",
    var quantity: Int = 0,
    var provider: String = "",
    var costPerUnit: Double = 0.0,
    var dateTime: String = ""
) : Identifier() {
    override val FullDescription: String
        get() = "$productName ($productCode) - $provider"

    override val FullName: String
        get() = "$personName - $productName"
}
