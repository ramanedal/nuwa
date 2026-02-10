/**
 * ملف: MeshGattClient.kt
 * الوظيفة: محرك الإرسال الموجه لشبكة NUWA عبر قنوات GATT.
 * طريقة العمل:
 * - يقوم بإنشاء اتصال GATT مع الجهاز المستهدف (Target Device).
 * - يكتشف الخدمات ويتأكد من وجود بروتوكول NUWA.
 * - يكتب الحزمة (Packet) في خاصية PACKET_CHAR.
 * - ينتظر نبضة التأكيد (ACK) من الطرف الآخر قبل إغلاق الاتصال لضمان نجاح العملية.
 * - يطبق سياسة "الاتصال القصير" (Connect, Send, Disconnect) للحفاظ على موارد البطارية.
 * الأدوات المستخدمة: BluetoothGatt, BluetoothGattCallback, Gson.
 */
package com.nuwa.mesh.data.ble

import android.annotation.SuppressLint
import android.bluetooth.*
import android.content.Context
import com.google.gson.Gson
import com.nuwa.mesh.data.mesh.MeshPacket

@SuppressLint("MissingPermission")
class MeshGattClient(
    private val context: Context,
    private val onSendSuccess: (String) -> Unit,
    private val onSendFailure: (String, String) -> Unit
) {

    private val gson = Gson()

    fun send(device: BluetoothDevice, packet: MeshPacket) {
        device.connectGatt(context, false, createGattCallback(packet), BluetoothDevice.TRANSPORT_LE)
    }

    private fun createGattCallback(packet: MeshPacket) = object : BluetoothGattCallback() {

        override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
            if (newState == BluetoothProfile.STATE_CONNECTED) {
                gatt.discoverServices()
            } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                gatt.close()
            }
        }

        override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
            if (status == BluetoothGatt.GATT_SUCCESS) {
                val service = gatt.getService(MeshGattProfile.SERVICE_UUID)
                val characteristic = service?.getCharacteristic(MeshGattProfile.PACKET_CHAR_UUID)

                if (characteristic != null) {
                    val payload = gson.toJson(packet).toByteArray()
                    characteristic.value = payload
                    gatt.writeCharacteristic(characteristic)
                } else {
                    onSendFailure(packet.packetId, "NUWA Service not found on device")
                    gatt.disconnect()
                }
            }
        }

        override fun onCharacteristicWrite(gatt: BluetoothGatt, characteristic: BluetoothGattCharacteristic, status: Int) {
            if (status == BluetoothGatt.GATT_SUCCESS) {
                // الانتظام لاستقبال ACK عبر Notify (أو الاستمرار إذا تم التوصيل بنجاح)
                // في هذا التصميم، نعتبر الكتابة الناجحة خطوة أولى، وسنراقب الـ onCharacteristicChanged للـ ACK
            } else {
                onSendFailure(packet.packetId, "Failed to write packet: status $status")
                gatt.disconnect()
            }
        }

        override fun onCharacteristicChanged(gatt: BluetoothGatt, characteristic: BluetoothGattCharacteristic) {
            if (characteristic.uuid == MeshGattProfile.ACK_CHAR_UUID) {
                val response = String(characteristic.value)
                if (response == "ACK") {
                    onSendSuccess(packet.packetId)
                }
                gatt.disconnect()
            }
        }
    }
}
