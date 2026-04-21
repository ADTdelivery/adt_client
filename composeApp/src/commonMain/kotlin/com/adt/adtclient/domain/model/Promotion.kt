package com.adt.adtclient.domain.model

data class Promotion(
    val id: String,
    val title: String,
    val body: String,
    val imageUrl: String,
    val deepLink: String?,
    val externalUrl: String?,
    val linkType: LinkType,
    val activeFrom: String,
    val activeTo: String,
    val priority: Int
)
