package com.pixle9.phoneblocker.util

import android.content.Context
import android.provider.ContactsContract
import android.telephony.PhoneNumberUtils

object ContactsHelper {

    fun isInContacts(context: Context, phoneNumber: String): Boolean {
        val uri = ContactsContract.CommonDataKinds.Phone.CONTENT_URI
        val projection = arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER)
        val cursor = context.contentResolver.query(uri, projection, null, null, null)
            ?: return false

        cursor.use {
            while (it.moveToNext()) {
                val contact = it.getString(0) ?: continue
                if (PhoneNumberUtils.compare(phoneNumber, contact)) return true
            }
        }
        return false
    }

    fun getContactName(context: Context, phoneNumber: String): String? {
        val uri = android.net.Uri.withAppendedPath(
            ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
            android.net.Uri.encode(phoneNumber)
        )
        val projection = arrayOf(ContactsContract.PhoneLookup.DISPLAY_NAME)
        val cursor = context.contentResolver.query(uri, projection, null, null, null)
            ?: return null

        return cursor.use {
            if (it.moveToFirst()) it.getString(0) else null
        }
    }
}
