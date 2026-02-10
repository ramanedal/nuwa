package com.nuwa.mesh.data.ble

import android.bluetooth.BluetoothAdapter
import android.bluetooth.le.AdvertiseCallback
import android.bluetooth.le.AdvertiseData
import android.bluetooth.le.AdvertiseSettings
import android.os.ParcelUuid
import android.util.Log
import java.util.UUID

class BleAdvertiser(
    private val bluetoothAdapter: BluetoothAdapter?
) {
    private val advertiser = bluetoothAdapter?.bluetoothLeAdvertiser
    private var isAdvertising = false

    fun startAdvertising(nodeId: String) {
        // نرسل الـ Node ID كبيانات أساسية للتعريف بالجهاز
        broadcast(nodeId.toByteArray())
    }

    fun broadcast(data: ByteArray) {
        if (advertiser == null) {
            Log.e("NUWA", "Bluetooth Advertiser not supported on this device")
            return
        }

        if (isAdvertising) {
            stopAdvertising()
        }

        val settings = AdvertiseSettings.Builder()
            .setAdvertiseMode(AdvertiseSettings.ADVERTISE_MODE_LOW_LATENCY)
            .setTxPowerLevel(AdvertiseSettings.ADVERTISE_TX_POWER_HIGH)
            .setConnectable(true) // جعل الجهاز قابلاً للاتصال لتبادل البيانات الأكبر
            .build()

        // في البلوتوث LE، نضع الـ Node ID في الـ Service Data
        val advertiseData = AdvertiseData.Builder()
            .addServiceUuid(ParcelUuid(UUID.fromString(SERVICE_UUID)))
            .addServiceData(ParcelUuid(UUID.fromString(SERVICE_UUID)), data)
            .setIncludeDeviceName(false)
            .setIncludeTxPowerLevel(true)
            .build()

        try {
            advertiser.startAdvertising(settings, advertiseData, callback)
        } catch (e: Exception) {
            Log.e("NUWA", "Failed to start advertising", e)
        }
    }

    fun stopAdvertising() {
        try {
            advertiser?.stopAdvertising(callback)
        } catch (e: Exception) {
            Log.e("NUWA", "Error stopping advertising", e)
        }
        isAdvertising = false
    }

    private val callback = object : AdvertiseCallback() {
        override fun onStartSuccess(settingsInEffect: AdvertiseSettings) {
            Log.d("NUWA", "Advertising started successfully")
            isAdvertising = true
        }

        override fun onStartFailure(errorCode: Int) {
            val errorMsg = when(errorCode) {
                ADVERTISE_FAILED_ALREADY_STARTED -> "Already started"
                ADVERTISE_FAILED_DATA_TOO_LARGE -> "Data too large"
                ADVERTISE_FAILED_FEATURE_UNSUPPORTED -> "Feature unsupported"
                ADVERTISE_FAILED_INTERNAL_ERROR -> "Internal error"
                ADVERTISE_FAILED_TOO_MANY_ADVERTISERS -> "Too many advertisers"
                else -> "Unknown error: $errorCode"
            }
            Log.e("NUWA", "Advertising failed: $errorMsg")
            isAdvertising = false
        }
    }

    companion object {
        // UUID فريد لتطبيق NUWA لتمييز أجهزتنا عن غيرها
        const val SERVICE_UUID = "000018FF-0000-1000-8000-00805f9b34fb"
    }
}
