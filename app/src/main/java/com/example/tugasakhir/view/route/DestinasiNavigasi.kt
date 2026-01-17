package com.example.tugasakhir.view.route

/**
 * Interface untuk destinasi navigasi
 * 
 * Setiap screen harus implement interface ini
 */
interface DestinasiNavigasi {
    val route: String // route untuk navigasi
    val title: String // title untuk topbar
}

/**
 * Destinasi untuk Login
 */
object DestinasiLogin : DestinasiNavigasi {
    override val route = "login"
    override val title = "Login"
}

/**
 * Destinasi untuk Register
 */
object DestinasiRegister : DestinasiNavigasi {
    override val route = "register"
    override val title = "Daftar Akun"
}

/**
 * Destinasi untuk Home User
 */
object DestinasiUserHome : DestinasiNavigasi {
    override val route = "user_home"
    override val title = "Alorent Camera"
}

/**
 * Destinasi untuk Katalog Kamera
 */
object DestinasiKatalog : DestinasiNavigasi {
    override val route = "katalog"
    override val title = "Katalog Kamera"
}

/**
 * Destinasi untuk Detail Kamera
 */
object DestinasiDetailKamera : DestinasiNavigasi {
    override val route = "detail_kamera"
    override val title = "Detail Kamera"
    const val CAMERA_ID = "cameraId"
    val routeWithArgs = "$route/{$CAMERA_ID}"
}

/**
 * Destinasi untuk Keranjang
 */
object DestinasiKeranjang : DestinasiNavigasi {
    override val route = "keranjang"
    override val title = "Keranjang"
}

/**
 * Destinasi untuk Checkout
 */
object DestinasiCheckout : DestinasiNavigasi {
    override val route = "checkout"
    override val title = "Checkout"
}

/**
 * Destinasi untuk Riwayat Transaksi
 */
object DestinasiRiwayat : DestinasiNavigasi {
    override val route = "riwayat"
    override val title = "Riwayat Transaksi"
}

/**
 * Destinasi untuk Profil
 */
object DestinasiProfil : DestinasiNavigasi {
    override val route = "profil"
    override val title = "Profil Saya"
}

/**
 * Destinasi untuk Admin Dashboard
 */
object DestinasiAdminDashboard : DestinasiNavigasi {
    override val route = "admin_dashboard"
    override val title = "Dashboard Admin"
}

/**
 * Destinasi untuk Admin Kamera List
 */
object DestinasiAdminKameraList : DestinasiNavigasi {
    override val route = "admin_kamera_list"
    override val title = "Kelola Kamera"
}

/**
 * Destinasi untuk Admin Kamera Form (Tambah/Edit)
 */
object DestinasiAdminKameraForm : DestinasiNavigasi {
    override val route = "admin_kamera_form"
    override val title = "Form Kamera"
    const val CAMERA_ID = "cameraId"
    val routeWithArgs = "$route?$CAMERA_ID={$CAMERA_ID}"
}

/**
 * Destinasi untuk Admin Transaksi
 */
object DestinasiAdminTransaksi : DestinasiNavigasi {
    override val route = "admin_transaksi"
    override val title = "Verifikasi Pembayaran"
}
