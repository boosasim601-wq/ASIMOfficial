package com.asimofficial.gameutility.data

import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.MutableData
import com.google.firebase.database.Transaction
import kotlinx.coroutines.tasks.await

sealed class LicenseResult {

    data object Success : LicenseResult()

    data object InvalidCode : LicenseResult()

    data object AlreadyBound : LicenseResult()

    data object Expired : LicenseResult()

    data object Disabled : LicenseResult()

    data class Error(
        val message: String
    ) : LicenseResult()
}

class LicenseRepository {

    private val database: DatabaseReference =
        FirebaseDatabase
            .getInstance()
            .reference
            .child("redeemCodes")

    suspend fun redeemCode(
        code: String,
        deviceId: String
    ): LicenseResult {

        val normalizedCode =
            code.trim().uppercase()

        if (normalizedCode.isBlank()) {
            return LicenseResult.InvalidCode
        }

        return try {

            val result =
                database
                    .child(normalizedCode)
                    .runTransaction(
                        object :
                            Transaction.Handler {

                            override fun doTransaction(
                                currentData: MutableData
                            ): Transaction.Result {

                                if (!currentData.exists()) {
                                    return Transaction.abort()
                                }

                                val value =
                                    currentData.value
                                        as? Map<*, *>
                                        ?: return Transaction.abort()

                                val enabled =
                                    value["enabled"]
                                        as? Boolean
                                        ?: false

                                if (!enabled) {
                                    return Transaction.abort()
                                }

                                val expiresAt =
                                    when (
                                        val raw =
                                            value["expiresAt"]
                                    ) {
                                        is Long -> raw
                                        is Double ->
                                            raw.toLong()
                                        is Int ->
                                            raw.toLong()
                                        else -> 0L
                                    }

                                if (
                                    expiresAt > 0L &&
                                    System.currentTimeMillis() >
                                    expiresAt
                                ) {
                                    return Transaction.abort()
                                }

                                val existingDevice =
                                    value["deviceId"]
                                        as? String

                                if (
                                    !existingDevice.isNullOrBlank() &&
                                    existingDevice != deviceId
                                ) {
                                    return Transaction.abort()
                                }

                                if (
                                    existingDevice ==
                                    deviceId
                                ) {
                                    return Transaction.abort()
                                }

                                val updated =
                                    HashMap(
                                        value
                                    )

                                updated["deviceId"] =
                                    deviceId

                                updated["redeemed"] =
                                    true

                                updated["redeemedAt"] =
                                    System.currentTimeMillis()

                                currentData.value =
                                    updated

                                return Transaction.success(
                                    currentData
                                )
                            }

                            override fun onComplete(
                                error: com.google.firebase.database.DatabaseError?,
                                committed: Boolean,
                                currentData: com.google.firebase.database.DataSnapshot?
                            ) {
                            }
                        }
                    )
                    .await()

            if (!result.committed) {

                val snapshot =
                    database
                        .child(normalizedCode)
                        .get()
                        .await()

                if (!snapshot.exists()) {
                    LicenseResult.InvalidCode
                } else {

                    val existingDevice =
                        snapshot
                            .child("deviceId")
                            .getValue(String::class.java)

                    val redeemed =
                        snapshot
                            .child("redeemed")
                            .getValue(Boolean::class.java)
                            ?: false

                    val enabled =
                        snapshot
                            .child("enabled")
                            .getValue(Boolean::class.java)
                            ?: false

                    val expiresAt =
                        snapshot
                            .child("expiresAt")
                            .getValue(Long::class.java)
                            ?: 0L

                    when {

                        !enabled ->
                            LicenseResult.Disabled

                        expiresAt > 0L &&
                            System.currentTimeMillis() >
                            expiresAt ->
                            LicenseResult.Expired

                        redeemed &&
                            existingDevice != deviceId ->
                            LicenseResult.AlreadyBound

                        redeemed &&
                            existingDevice == deviceId ->
                            LicenseResult.AlreadyBound

                        else ->
                            LicenseResult.InvalidCode
                    }
                }

            } else {
                LicenseResult.Success
            }

        } catch (exception: Exception) {

            LicenseResult.Error(
                exception.message
                    ?: "Unable to contact license server"
            )
        }
    }
}