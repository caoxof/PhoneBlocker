package com.pixle9.phoneblocker.util

import android.content.Context
import android.net.Uri
import android.provider.ContactsContract

object ContactsHelper {

    /**
     * 单次索引查询：命中通讯录返回联系人姓名，否则返回 null。
     *
     * 使用 PhoneLookup.CONTENT_FILTER_URI —— 系统对其做了号码归一化与索引，
     * 比遍历全部联系人逐一 PhoneNumberUtils.compare 快一个数量级，
     * 且来电拦截是热路径（每通来电都会执行），必须走索引查询。
     */
    fun lookupContactName(context: Context, phoneNumber: String): String? {
        if (phoneNumber.isBlank()) return null

        val uri = Uri.withAppendedPath(
            ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
            Uri.encode(phoneNumber)
        )
        val projection = arrayOf(ContactsContract.PhoneLookup.DISPLAY_NAME)

        return context.contentResolver.query(uri, projection, null, null, null)?.use {
            if (it.moveToFirst()) it.getString(0) else null
        }
    }

    /** 是否在通讯录中。内部复用 lookupContactName，避免重复查询。 */
    fun isInContacts(context: Context, phoneNumber: String): Boolean =
        lookupContactName(context, phoneNumber) != null
}
