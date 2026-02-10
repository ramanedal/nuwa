package com.nuwa.mesh.data.mesh

import java.security.PublicKey
import java.security.PrivateKey
import javax.crypto.Cipher

/**
 * ملف: MeshCrypto.kt
 * الوظيفة: تأمين محتوى الرسائل لضمان أن المستهدف فقط هو من يستطيع القراءة.
 * المبدأ: التشفير الموجه (Directed Encryption).
 */
object MeshCrypto {

    /**
     * اشتقاق مفتاح بسيط بناءً على الأطراف ونطاق الرسالة.
     */
    fun deriveKey(sourceId: String, targetId: String?, scope: MessageScope): ByteArray {
        val combined = "$sourceId:$targetId:${scope.name}"
        return combined.toByteArray()
    }

    /**
     * تعمية النص (String) وتحويله إلى ByteArray.
     */
    fun obfuscate(payload: String, key: ByteArray): ByteArray {
        val data = payload.toByteArray()
        return data.mapIndexed { index, byte ->
            (byte.toInt() xor key[index % key.size].toInt()).toByte()
        }.toByteArray()
    }

    /**
     * فك تعمية البيانات.
     */
    fun deobfuscate(data: ByteArray, key: ByteArray): ByteArray {
        return data.mapIndexed { index, byte ->
            (byte.toInt() xor key[index % key.size].toInt()).toByte()
        }.toByteArray()
    }

    /**
     * تشفير الرسالة باستخدام المفتاح العام للمستقبل.
     */
    fun encrypt(data: ByteArray, publicKey: PublicKey): ByteArray {
        val cipher = Cipher.getInstance("ECIES") // أو استخدام خوارزمية مناسبة للبلوتوث
        cipher.init(Cipher.ENCRYPT_MODE, publicKey)
        return cipher.doFinal(data)
    }

    /**
     * فك تشفير الرسالة باستخدام المفتاح الخاص للمستقبل.
     */
    fun decrypt(encryptedData: ByteArray, privateKey: PrivateKey): ByteArray {
        val cipher = Cipher.getInstance("ECIES")
        cipher.init(Cipher.DECRYPT_MODE, privateKey)
        return cipher.doFinal(encryptedData)
    }

    /**
     * للرسائل العامة (مثل SOS) نستخدم تشفيراً بسيطاً أو نتركها واضحة
     * لضمان إمكانية قراءتها من قبل أي نود قريب للمساعدة.
     */
    fun obfuscateForBroadcast(data: ByteArray): ByteArray {
        val seed = "NUWA_PUBLIC".toByteArray()
        return data.mapIndexed { index, byte ->
            (byte.toInt() xor seed[index % seed.size].toInt()).toByte()
        }.toByteArray()
    }
}
