package com.example.fixmybike

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.media.RingtoneManager // <-- 1. IMPORT INI
import android.os.Build
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MyFirebaseMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        remoteMessage.notification?.let {
            val title = it.title
            val body = it.body
            showNotification(title, body)
        }
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // Anda harus mengirim token baru ini ke server/firestore
        // Tapi kita sudah menanganinya di LoginActivity, jadi ini bisa diabaikan
    }

    private fun showNotification(title: String?, body: String?) {
        val channelId = "default_channel_id"
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Ambil suara notifikasi default HP
        val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION) // <-- 2. TAMBAHKAN INI

        // Buat Channel (Saluran Notifikasi)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Notifikasi Laporan", // Nama channel yang akan dilihat user
                NotificationManager.IMPORTANCE_HIGH // <-- 3. UBAH KE HIGH
            )
            channel.description = "Notifikasi untuk update status laporan"
            notificationManager.createNotificationChannel(channel)
        }

        // Buat Notifikasinya
        val notificationBuilder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.mipmap.ic_launcher) // Ganti dengan ikon Anda
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setSound(defaultSoundUri) // <-- 4. SET SUARANYA
            .setPriority(NotificationCompat.PRIORITY_HIGH) // <-- 5. SET PRIORITASNYA

        notificationManager.notify(0, notificationBuilder.build())
    }
}