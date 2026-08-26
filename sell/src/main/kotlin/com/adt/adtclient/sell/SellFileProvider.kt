package com.adt.adtclient.sell

import androidx.core.content.FileProvider

/**
 * Subclase vacía de FileProvider solo para tener un `android:name` propio en
 * el manifest. El manifest merger matchea <provider> por android:name, así
 * que dos <provider android:name="androidx.core.content.FileProvider"> (uno
 * del host, otro de este módulo) con distinta autoridad se ven como el MISMO
 * nodo en conflicto y el build falla. Con una subclase distinta, cada uno es
 * un componente separado y ambos coexisten sin choque.
 */
class SellFileProvider : FileProvider()
