package com.adt.adtclient.data.dto

import com.adt.adtclient.domain.model.catalog.BuyCta
import com.adt.adtclient.domain.model.catalog.Category
import com.adt.adtclient.domain.model.catalog.Product
import com.adt.adtclient.domain.model.catalog.ProductDetail
import com.adt.adtclient.domain.model.catalog.ProductImage
import com.adt.adtclient.domain.model.catalog.VehicleModel
import kotlinx.serialization.Serializable

@Serializable
data class CatalogProductsDataDto(
    val items: List<ProductDto> = emptyList()
)

@Serializable
data class CatalogProductDetailDataDto(
    val product: ProductDetailDto? = null
)

@Serializable
data class ProductDto(
    val id: Int = 0,
    val name: String = "",
    val sku: String = "",
    val barcode: String? = null,
    val price: Double = 0.0,
    val currency: String = "S/",
    val shortDescription: String? = null,
    val badge: String? = null,
    val imageUrl: String? = null,
    val hasImage: Boolean = false,
    val category: CategoryDto? = null,
    val vehicleModel: VehicleModelDto? = null
)

@Serializable
data class ProductDetailDto(
    val id: Int = 0,
    val name: String = "",
    val sku: String = "",
    val barcode: String? = null,
    val price: Double = 0.0,
    val currency: String = "S/",
    val shortDescription: String? = null,
    val badge: String? = null,
    val imageUrl: String? = null,
    val hasImage: Boolean = false,
    val category: CategoryDto? = null,
    val vehicleModel: VehicleModelDto? = null,
    val saleDescription: String? = null,
    val description: String? = null,
    val mobilePublished: Boolean = true,
    val sequence: Int = 0,
    val canSell: Boolean = true,
    val qtyAvailable: Double = 0.0,
    val uom: String? = null,
    val images: List<ProductImageDto> = emptyList(),
    val buyCta: BuyCtaDto? = null
)

@Serializable
data class BuyCtaDto(
    val enabled: Boolean = false,
    val phone: String? = null,
    val buttonText: String = "Comprar",
    val buttonColor: String = "#6B3FA0",
    val buttonIcon: String? = null,
    val whatsappUrl: String? = null
)

@Serializable
data class CategoryDto(
    val id: Int = 0,
    val name: String = ""
)

@Serializable
data class VehicleModelDto(
    val id: Int = 0,
    val name: String = "",
    val brand: String = ""
)

@Serializable
data class ProductImageDto(
    val id: String = "",
    val name: String = "",
    val url: String = "",
    val isMain: Boolean = false
)

fun ProductDto.toDomain() = Product(
    id = id,
    name = name,
    sku = sku,
    barcode = barcode,
    price = price,
    currency = currency,
    shortDescription = shortDescription,
    badge = badge,
    imageUrl = imageUrl,
    hasImage = hasImage,
    category = category?.toDomain(),
    vehicleModel = vehicleModel?.toDomain()
)

fun ProductDetailDto.toDomain() = ProductDetail(
    id = id,
    name = name,
    sku = sku,
    barcode = barcode,
    price = price,
    currency = currency,
    shortDescription = shortDescription,
    badge = badge,
    imageUrl = imageUrl,
    hasImage = hasImage,
    category = category?.toDomain(),
    vehicleModel = vehicleModel?.toDomain(),
    saleDescription = saleDescription,
    description = description,
    mobilePublished = mobilePublished,
    sequence = sequence,
    canSell = canSell,
    qtyAvailable = qtyAvailable,
    uom = uom,
    images = images.map { it.toDomain() },
    buyCta = buyCta?.toDomain()
)

fun BuyCtaDto.toDomain() = BuyCta(
    enabled = enabled,
    phone = phone,
    buttonText = buttonText,
    buttonColor = buttonColor,
    buttonIcon = buttonIcon,
    whatsappUrl = whatsappUrl
)

fun CategoryDto.toDomain() = Category(id = id, name = name)
fun VehicleModelDto.toDomain() = VehicleModel(id = id, name = name, brand = brand)
fun ProductImageDto.toDomain() = ProductImage(id = id, name = name, url = url, isMain = isMain)
