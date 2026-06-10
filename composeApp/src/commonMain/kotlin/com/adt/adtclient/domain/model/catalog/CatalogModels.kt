package com.adt.adtclient.domain.model.catalog

data class Product(
    val id: Int,
    val name: String,
    val sku: String,
    val barcode: String?,
    val price: Double,
    val currency: String,
    val shortDescription: String?,
    val badge: String?,
    val imageUrl: String?,
    val hasImage: Boolean,
    val category: Category?,
    val vehicleModel: VehicleModel?
)

data class ProductDetail(
    val id: Int,
    val name: String,
    val sku: String,
    val barcode: String?,
    val price: Double,
    val currency: String,
    val shortDescription: String?,
    val badge: String?,
    val imageUrl: String?,
    val hasImage: Boolean,
    val category: Category?,
    val vehicleModel: VehicleModel?,
    val saleDescription: String?,
    val description: String?,
    val mobilePublished: Boolean,
    val sequence: Int,
    val canSell: Boolean,
    val qtyAvailable: Double,
    val uom: String?,
    val images: List<ProductImage>,
    val buyCta: BuyCta?
)

data class Category(val id: Int, val name: String)
data class VehicleModel(val id: Int, val name: String, val brand: String)
data class ProductImage(val id: String, val name: String, val url: String, val isMain: Boolean)

data class BuyCta(
    val enabled: Boolean,
    val phone: String?,
    val buttonText: String,
    val buttonColor: String,
    val buttonIcon: String?,
    val whatsappUrl: String?
)

data class ProductPage(
    val items: List<Product>,
    val hasNext: Boolean,
    val page: Int,
    val totalItems: Int
)
