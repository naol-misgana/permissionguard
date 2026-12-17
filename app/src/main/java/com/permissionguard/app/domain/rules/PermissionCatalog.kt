package com.permissionguard.app.domain.rules

import android.Manifest
import com.permissionguard.app.domain.model.PermissionCategory
import com.permissionguard.app.domain.model.PermissionDescriptor
import com.permissionguard.app.domain.model.PermissionSensitivity

/**
 * Modular, versioned catalog mapping Android permissions to plain-language explanations
 * and sensitivity categories (FR-04, FR-05, NFR-09).
 */
object PermissionCatalog {

    private val entries: Map<String, PermissionDescriptor> = listOf(
        PermissionDescriptor(
            androidName = Manifest.permission.CAMERA,
            shortTitle = "Camera",
            category = PermissionCategory.CAMERA,
            sensitivity = PermissionSensitivity.HIGH,
            plainExplanation = "Allows the app to take photos and record video using your device camera.",
            typicalUseCases = "Camera, video calling, QR scanning, or photo-editing apps."
        ),
        PermissionDescriptor(
            androidName = Manifest.permission.RECORD_AUDIO,
            shortTitle = "Microphone",
            category = PermissionCategory.MICROPHONE,
            sensitivity = PermissionSensitivity.HIGH,
            plainExplanation = "Allows the app to record audio through your microphone.",
            typicalUseCases = "Voice recorders, calling, messaging, or video apps."
        ),
        PermissionDescriptor(
            androidName = Manifest.permission.ACCESS_FINE_LOCATION,
            shortTitle = "Precise Location",
            category = PermissionCategory.LOCATION,
            sensitivity = PermissionSensitivity.HIGH,
            plainExplanation = "Allows the app to access your exact GPS location.",
            typicalUseCases = "Maps, navigation, ride-sharing, or local weather apps."
        ),
        PermissionDescriptor(
            androidName = Manifest.permission.ACCESS_COARSE_LOCATION,
            shortTitle = "Approximate Location",
            category = PermissionCategory.LOCATION,
            sensitivity = PermissionSensitivity.MODERATE,
            plainExplanation = "Allows the app to estimate your general area (city/neighborhood).",
            typicalUseCases = "Weather, store locators, or regional content apps."
        ),
        PermissionDescriptor(
            androidName = Manifest.permission.ACCESS_BACKGROUND_LOCATION,
            shortTitle = "Background Location",
            category = PermissionCategory.LOCATION,
            sensitivity = PermissionSensitivity.HIGH,
            plainExplanation = "Allows the app to access your location even when you are not actively using it.",
            typicalUseCases = "Turn-by-turn navigation, fitness trackers, or family-safety apps."
        ),
        PermissionDescriptor(
            androidName = Manifest.permission.READ_CONTACTS,
            shortTitle = "Read Contacts",
            category = PermissionCategory.CONTACTS,
            sensitivity = PermissionSensitivity.HIGH,
            plainExplanation = "Allows the app to read names, phone numbers, and emails from your address book.",
            typicalUseCases = "Dialers, messaging apps, or email clients."
        ),
        PermissionDescriptor(
            androidName = Manifest.permission.WRITE_CONTACTS,
            shortTitle = "Modify Contacts",
            category = PermissionCategory.CONTACTS,
            sensitivity = PermissionSensitivity.HIGH,
            plainExplanation = "Allows the app to add or edit entries in your address book.",
            typicalUseCases = "Contacts managers or sync utilities."
        ),
        PermissionDescriptor(
            androidName = Manifest.permission.READ_CALL_LOG,
            shortTitle = "Read Call Logs",
            category = PermissionCategory.CALL_LOGS,
            sensitivity = PermissionSensitivity.HIGH,
            plainExplanation = "Allows the app to see who you called and who called you.",
            typicalUseCases = "Default phone/dialer or caller-ID apps."
        ),
        PermissionDescriptor(
            androidName = Manifest.permission.READ_SMS,
            shortTitle = "Read SMS",
            category = PermissionCategory.SMS,
            sensitivity = PermissionSensitivity.HIGH,
            plainExplanation = "Allows the app to read your text messages, which may include one-time passcodes.",
            typicalUseCases = "Default SMS/messaging apps."
        ),
        PermissionDescriptor(
            androidName = Manifest.permission.SEND_SMS,
            shortTitle = "Send SMS",
            category = PermissionCategory.SMS,
            sensitivity = PermissionSensitivity.HIGH,
            plainExplanation = "Allows the app to send text messages, which may incur carrier charges.",
            typicalUseCases = "Default SMS/messaging apps."
        ),
        PermissionDescriptor(
            androidName = Manifest.permission.READ_CALENDAR,
            shortTitle = "Read Calendar",
            category = PermissionCategory.CALENDAR,
            sensitivity = PermissionSensitivity.MODERATE,
            plainExplanation = "Allows the app to view your calendar events and schedules.",
            typicalUseCases = "Calendar, scheduling, or meeting apps."
        ),
        PermissionDescriptor(
            androidName = "android.permission.READ_MEDIA_IMAGES",
            shortTitle = "Read Photos",
            category = PermissionCategory.PHOTOS_MEDIA,
            sensitivity = PermissionSensitivity.MODERATE,
            plainExplanation = "Allows the app to view photos saved on your device.",
            typicalUseCases = "Gallery, social media, or photo-editing apps."
        ),
        PermissionDescriptor(
            androidName = "android.permission.READ_MEDIA_VIDEO",
            shortTitle = "Read Videos",
            category = PermissionCategory.PHOTOS_MEDIA,
            sensitivity = PermissionSensitivity.MODERATE,
            plainExplanation = "Allows the app to view videos saved on your device.",
            typicalUseCases = "Video players, gallery, or social media apps."
        ),
        PermissionDescriptor(
            androidName = Manifest.permission.READ_EXTERNAL_STORAGE,
            shortTitle = "Read Storage",
            category = PermissionCategory.FILES,
            sensitivity = PermissionSensitivity.MODERATE,
            plainExplanation = "Allows the app to read files and media stored on your device.",
            typicalUseCases = "File managers, document viewers, or media players."
        ),
        PermissionDescriptor(
            androidName = "android.permission.MANAGE_EXTERNAL_STORAGE",
            shortTitle = "All Files Access",
            category = PermissionCategory.FILES,
            sensitivity = PermissionSensitivity.HIGH,
            plainExplanation = "Allows broad access to read and modify almost all files on shared storage.",
            typicalUseCases = "Dedicated file managers or backup tools."
        ),
        PermissionDescriptor(
            androidName = "android.permission.BLUETOOTH_CONNECT",
            shortTitle = "Nearby Bluetooth Devices",
            category = PermissionCategory.NEARBY_DEVICES,
            sensitivity = PermissionSensitivity.MODERATE,
            plainExplanation = "Allows the app to connect to paired Bluetooth devices nearby.",
            typicalUseCases = "Audio, smartwatch, or smart-home companion apps."
        )
    ).associateBy { it.androidName }

    fun describe(androidName: String): PermissionDescriptor? = entries[androidName]

    fun allDescriptors(): List<PermissionDescriptor> = entries.values.toList()
}
