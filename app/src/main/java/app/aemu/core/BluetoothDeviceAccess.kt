package app.aemu.core

internal class BluetoothDeviceAccess(addresses: Set<String>?) {
    private val allowed = addresses?.mapNotNull(::normalize)?.toSet()

    fun allows(address: String): Boolean = allowed == null || normalize(address)?.let { it in allowed } == true

    companion object {
        private val addressPattern = Regex("(?:[0-9A-F]{2}:){5}[0-9A-F]{2}")
        fun normalize(address: String): String? = address.trim().uppercase().takeIf(addressPattern::matches)
    }
}
