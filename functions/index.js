const functions = require("firebase-functions");
const admin = require("firebase-admin");

admin.initializeApp();

/**
 * Pemicu ini berjalan di server setiap kali ada dokumen
 * di koleksi 'laporan' yang di-UPDATE.
 */
exports.kirimNotifikasiStatus = functions.firestore
  .document("laporan/{laporanId}")
  .onUpdate(async (change, context) => {
    
    // Ambil data sebelum dan sesudah update
    const dataBaru = change.after.data();
    const dataLama = change.before.data();

    // Cek apakah statusnya benar-benar berubah
    if (dataBaru.status === dataLama.status) {
      console.log("Status tidak berubah, tidak ada notifikasi.");
      return null;
    }

    // Ambil user token dari dokumen yang di-update
    const userToken = dataBaru.userToken;

    // Jika tidak ada token, jangan lakukan apa-apa
    if (!userToken || userToken === "") {
      console.log("Tidak ada userToken, tidak ada notifikasi.");
      return null;
    }

    // Siapkan isi notifikasi
    const payload = {
      notification: {
        title: "Status Laporan Diperbarui",
        body: `Laporan untuk motor ${dataBaru.motor} sekarang: ${dataBaru.status}`,
      },
    };

    try {
      // Kirim notifikasi menggunakan Admin SDK (FCM v1 yang aman)
      console.log(`Mengirim notifikasi ke token: ${userToken}`);
      await admin.messaging().sendToDevice(userToken, payload);
      console.log("Notifikasi berhasil dikirim.");
    } catch (error) {
      console.error("Gagal mengirim notifikasi:", error);
    }

    return null;
  });