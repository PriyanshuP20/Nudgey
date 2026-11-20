package com.littlebridge.nudgey

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.littlebridge.nudgey.device.AndroidDeviceInfoProvider
import java.util.UUID
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith

/** The real Android ID must yield a stable, well-formed device uid. */
@RunWith(AndroidJUnit4::class)
class DeviceIdentityTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun stableDeviceIdIsAValidDeterministicUuid() {
        val provider = AndroidDeviceInfoProvider(context)
        val first = provider.stableDeviceId
        assertNotNull("Android ID should be readable on this device", first)
        val second = AndroidDeviceInfoProvider(context).stableDeviceId
        assertEquals(first, second)
        assertEquals(5, UUID.fromString(first).version())
        assertEquals(2, UUID.fromString(first).variant())
    }
}
