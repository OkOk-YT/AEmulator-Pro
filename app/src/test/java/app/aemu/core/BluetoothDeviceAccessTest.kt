package app.aemu.core

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BluetoothDeviceAccessTest {
    @Test fun unrestrictedAndEmptyPoliciesAreDifferent() {
        assertTrue(BluetoothDeviceAccess(null).allows("00:11:22:33:44:55"))
        assertFalse(BluetoothDeviceAccess(emptySet()).allows("00:11:22:33:44:55"))
    }

    @Test fun restrictedAccessNormalizesAddressesAndRejectsOtherDevices() {
        val access = BluetoothDeviceAccess(setOf(" aa:bb:cc:dd:ee:ff ", "invalid"))
        assertTrue(access.allows("AA:BB:CC:DD:EE:FF"))
        assertFalse(access.allows("00:11:22:33:44:55"))
        assertFalse(access.allows("invalid"))
    }
}
