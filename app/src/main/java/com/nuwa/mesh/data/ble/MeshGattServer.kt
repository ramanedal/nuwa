/**
 * ملف: MeshGattServer.kt
 * الوظيفة: تحويل الجهاز إلى خادم GATT لاستقبال الرسائل وتأكيد استلامها.
 * طريقة العمل:
 * - يفتح GATT Server ويضيف خدمة NUWA Mesh.
 * - يستمع لطلبات الكتابة (onCharacteristicWriteRequest) على خاصية PACKET.
 * - عند استلام حزمة، يقوم بتحويلها من JSON إلى MeshPacket ويبلغ النظام بها.
 * - يرسل تأكيد استلام (ACK) للمرسل عبر خاصية التنبيه (Notify) لضمان موثوقية النقل.
 * الأدوات المستخدمة: BluetoothGattServer, BluetoothGattServerCallback, Gson.
 */
package com.nuwa.mesh.data.ble

import android.annotation.SuppressLint
import android.bluetooth.*
import android.content.Context
import com.google.gson.Gson
import com.nuwa.mesh.data.mesh.MeshPacket

@SuppressLint("MissingPermission")
class MeshGattServer(
    private val context: Context,
    private val onPacketReceived: (MeshPacket) -> Unit
) {

    private val bluetoothManager =
        context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    
    private val gson = Gson()
    private var gattServer: BluetoothGattServer? = null

    private val gattCallback = object : BluetoothGattServerCallback() {

        override fun onCharacteristicWriteRequest(
            device: BluetoothDevice,
            requestId: Int,
            characteristic: BluetoothGattCharacteristic,
            preparedWrite: Boolean,
            responseNeeded: Boolean,
            offset: Int,
            value: ByteArray
        ) {
            if (characteristic.uuid == MeshGattProfile.PACKET_CHAR_UUID) {
                try {
                    val json = String(value)
                    val packet = gson.fromJson(json, MeshPacket::class.java)

                    onPacketReceived(packet)

                    // إرسال رد GATT بالنجاح
                    gattServer?.sendResponse(device, requestId, BluetoothGatt.GATT_SUCCESS, 0, null)
                    
                    // إرسال ACK عبر خاصية الـ Notify لضمان وصول التأكيد للمرسل
                    sendAck(device)
                } catch (e: Exception) {
                    gattServer?.sendResponse(device, requestId, BluetoothGatt.GATT_FAILURE, 0, null)
                }
            }
        }
    }

    init {
        startServer()
    }

    private fun startServer() {
        gattServer = bluetoothManager.openGattServer(context, gattCallback)

        val service = BluetoothGattService(
            MeshGattProfile.SERVICE_UUID,
            BluetoothGattService.SERVICE_TYPE_PRIMARY
        )

        // خاصية استقبال الرسائل (Write)
        val packetChar = BluetoothGattCharacteristic(
            MeshGattProfile.PACKET_CHAR_UUID,
            BluetoothGattCharacteristic.PROPERTY_WRITE,
            BluetoothGattCharacteristic.PERMISSION_WRITE
        )

        // خاصية إرسال التأكيد (Notify/Read)
        val ackChar = BluetoothGattCharacteristic(
            MeshGattProfile.ACK_CHAR_UUID,
            BluetoothGattCharacteristic.PROPERTY_NOTIFY or BluetoothGattCharacteristic.PROPERTY_READ,
            BluetoothGattCharacteristic.PERMISSION_READ
        )

        service.addCharacteristic(packetChar)
        service.addCharacteristic(ackChar)

        gattServer?.addService(service)
    }

    private fun sendAck(device: BluetoothDevice) {
        val service = gattServer?.getService(MeshGattProfile.SERVICE_UUID)
        val ackChar = service?.getCharacteristic(MeshGattProfile.ACK_CHAR_UUID)

        ackChar?.let {
            it.value = "ACK".toByteArray()
            gattServer?.notifyCharacteristicChanged(device, it, false)
        }
    }
    
    fun stop() {
        gattServer?.close()
        gattServer = null
    }
}
