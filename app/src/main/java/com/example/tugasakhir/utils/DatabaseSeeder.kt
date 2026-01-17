package com.example.tugasakhir.utils

import com.example.tugasakhir.repositori.RepositoriRental
import com.example.tugasakhir.room.entity.Camera
import com.example.tugasakhir.room.entity.User
import com.example.tugasakhir.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Database Seeder untuk menambahkan data awal
 * 
 * Berisi data kamera, lensa, drone, dan aksesori rental
 */

class DatabaseSeeder(private val repositori: RepositoriRental) {
    
    /**
     * Seed data admin dan kamera
     */
    fun seedData() {
        CoroutineScope(Dispatchers.IO).launch {
            // Cek apakah sudah ada data
            val existingUser = repositori.getUserByEmail("admin@alorent.com")
            
            if (existingUser == null) {
                // Tambah admin default
                val adminPassword = PasswordHelper.hashPassword("admin123")
                val admin = User(
                    name = "Admin Alorent",
                    email = "admin@alorent.com",
                    passwordHash = adminPassword,
                    role = "ADMIN"
                )
                repositori.registerUser(admin)
                
                // Tambah semua kamera dari inventory
                seedCameras()
            }
        }
    }
    
    /**
     * Seed data kamera dari inventory
     */
    private suspend fun seedCameras() {
        val cameras = listOf(
            // KAMERA
            Camera(cameraName = "Nikon D5300 + Kit", dailyPrice = 80000.0, status = "TERSEDIA", quantity = 3, imageResId = R.drawable.nikon_d5300),
            Camera(cameraName = "Sony A6700 ILCE-6700 (Body Only)", dailyPrice = 250000.0, status = "TERSEDIA", quantity = 2, imageResId = R.drawable.sony_a6700),
            Camera(cameraName = "Sony A6500 ILCE-6500 (Body Only)", dailyPrice = 170000.0, status = "TERSEDIA", quantity = 3, imageResId = R.drawable.sony_a6500),
            Camera(cameraName = "Sony A6000 ILCE-6000 Kit", dailyPrice = 125000.0, status = "TERSEDIA", quantity = 4, imageResId = R.drawable.sony_6000),
            
            // LENSA
            Camera(cameraName = "Sony Lens E PZ 18-105mm F4.0 OSS", dailyPrice = 70000.0, status = "TERSEDIA", quantity = 2, imageResId = R.drawable.sony_lens_e_pz_18_105mm_f4_0_oss),
            Camera(cameraName = "Sony Lens E PZ 16-50mm F3.5-5.6 OSS", dailyPrice = 30000.0, status = "TERSEDIA", quantity = 3, imageResId = R.drawable.sony_lens_e_pz_16_50mm_f3_5_5_6_oss),
            Camera(cameraName = "TT Artisan 35mm F1.4 APS-C For Sony E Mount", dailyPrice = 40000.0, status = "TERSEDIA", quantity = 2, imageResId = R.drawable.tt_artisan_35mm_f1_4_aps_c_for_sony_e_mount),
            Camera(cameraName = "Meike Lens 35mm F1.4 Lens for Sony E Mount", dailyPrice = 40000.0, status = "TERSEDIA", quantity = 2, imageResId = R.drawable.meike_lens_35mm_f1_4_lens_for_sony_e_mount),
            Camera(cameraName = "Nikon AF 70-300mm F4-5.6G Nikkor", dailyPrice = 75000.0, status = "TERSEDIA", quantity = 1, imageResId = R.drawable.nikon_af_70_300mm_f4_5_6g_nikkor),
            
            // DRONE
            Camera(cameraName = "DJI Mavic Mini Fly More Combo", dailyPrice = 400000.0, status = "TERSEDIA", quantity = 1, imageResId = R.drawable.dji_mavic_mini_fly_more_combo),
            
            // CAMERA SUPPORT - BATTERY
            Camera(cameraName = "K&F Concept Battery Sony NP-FZ100", dailyPrice = 20000.0, status = "TERSEDIA", quantity = 5, imageResId = R.drawable.k_f_concept_battery_sony_np_fz100),
            Camera(cameraName = "Sony Battery NP-FZ100", dailyPrice = 80000.0, status = "TERSEDIA", quantity = 3, imageResId = R.drawable.sony_battery_np_fz100),
            Camera(cameraName = "Sony Battery NP-FW50", dailyPrice = 15000.0, status = "TERSEDIA", quantity = 4, imageResId = R.drawable.sony_battery_np_fw50),
            Camera(cameraName = "Kingma Battery NP-FW50", dailyPrice = 15000.0, status = "TERSEDIA", quantity = 4, imageResId = R.drawable.kingma_battery_np_fw50),
            
            // CAMERA SUPPORT - CHARGER
            Camera(cameraName = "KINGMA Battery Dock Charger For Sony (2 Slot)", dailyPrice = 16000.0, status = "TERSEDIA", quantity = 2, imageResId = R.drawable.kingma_battery_dock_charger_for_sony_2_slot),
            Camera(cameraName = "K&F Concept Dock Charger Sony NP-FZ100 (3 Slot)", dailyPrice = 16000.0, status = "TERSEDIA", quantity = 2, imageResId = R.drawable.k_f_concept_dock_charger_sony_np_fz100_3_slot),
            Camera(cameraName = "KINGMA Battery Dock Charger For Nikon", dailyPrice = 16000.0, status = "TERSEDIA", quantity = 2, imageResId = R.drawable.kingma_battery_dock_charger_for_nikon),
            
            // CAMERA SUPPORT - ACCESSORIES
            Camera(cameraName = "Magic Arm Articulating Friction 7 Inch", dailyPrice = 12000.0, status = "TERSEDIA", quantity = 3, imageResId = R.drawable.magic_arm_articulating_friction_7_inch),
            Camera(cameraName = "Mini Ball Head 1/4 Inch with Hot Shoe", dailyPrice = 12000.0, status = "TERSEDIA", quantity = 3, imageResId = R.drawable.mini_ball_head),
            Camera(cameraName = "Clapper", dailyPrice = 20000.0, status = "TERSEDIA", quantity = 2, imageResId = R.drawable.clapper),
            
            // RIG & STABILIZER
            Camera(cameraName = "DJI RS 4 Basic Gimbal Stabilizer", dailyPrice = 275000.0, status = "TERSEDIA", quantity = 1, imageResId = R.drawable.dji_rs_4_11),
            
            // MEMORY CARD
            Camera(cameraName = "Sandisk Ultra SDHC Class 10 100 Mbps 32GB", dailyPrice = 20000.0, status = "TERSEDIA", quantity = 5, imageResId = R.drawable.sandisk_ultra_sdhc_100mbps_32gb),
            Camera(cameraName = "Sandisk Ultra SDHC Class 10 80 Mbps 16GB", dailyPrice = 20000.0, status = "TERSEDIA", quantity = 5, imageResId = R.drawable.sandisk_ultra_sdhc_16gb_80_mbs),
            Camera(cameraName = "Sandisk Ultra SDXC Class 10 140 Mbps 64 GB", dailyPrice = 20000.0, status = "TERSEDIA", quantity = 4, imageResId = R.drawable.sandisk_ultra_sdxc_class_10_140_mbps_64gb),
            Camera(cameraName = "Sandisk 64gb Extreme PRO V30", dailyPrice = 45000.0, status = "TERSEDIA", quantity = 3, imageResId = R.drawable.sandisk_64gb_extreme_pro_v30),
            Camera(cameraName = "Sandisk Extreme Micro SDXC UHS-I 32GB", dailyPrice = 45000.0, status = "TERSEDIA", quantity = 3, imageResId = R.drawable.sandisk_extreme_micro_sdxc_uhs_i_32gb),
            Camera(cameraName = "Lexar Professional Silver Plus SDXC UHS-I V30 128GB", dailyPrice = 60000.0, status = "TERSEDIA", quantity = 2, imageResId = R.drawable.lexar_professional_silver_plus_sdxc_uhs_i_v30_128gb),
            
            // LIGHTING & FLASH
            Camera(cameraName = "INBEX RGB 6 Inch Panel", dailyPrice = 15000.0, status = "TERSEDIA", quantity = 3, imageResId = R.drawable.nbex_rgb_6_inch_panel),
            Camera(cameraName = "Ulanzi VL119 RGB Handheld Sticklight (2 Light Kit)", dailyPrice = 35000.0, status = "TERSEDIA", quantity = 2, imageResId = R.drawable.ulanzi_vl119_rgb_handheld_sticklight_2_light_kit),
            Camera(cameraName = "GODOX SL150W II LED Light", dailyPrice = 120000.0, status = "TERSEDIA", quantity = 2, imageResId = R.drawable.godox_sl150w_ii_led_light),
            Camera(cameraName = "Godox TL60 RGB Tube Light (2 Light Kit)", dailyPrice = 125000.0, status = "TERSEDIA", quantity = 2, imageResId = R.drawable.godox_tl60_rgb_tube_light_2_light_kit),
            Camera(cameraName = "Godox TT600 Thinklite Camera Flash", dailyPrice = 50000.0, status = "TERSEDIA", quantity = 3, imageResId = R.drawable.godox_tt600_thinklite_camera_flash),
            
            // LIGHTING SUPPORT
            Camera(cameraName = "Battery ENELOOP (4 Battery Kit)", dailyPrice = 20000.0, status = "TERSEDIA", quantity = 5, imageResId = R.drawable.battery_eneloop_4_battery_kit),
            Camera(cameraName = "Smoke Gun 900W (include liquid)", dailyPrice = 275000.0, status = "TERSEDIA", quantity = 1, imageResId = R.drawable.smoke_gun_900w_include_liquid),
            Camera(cameraName = "Lightstand 2 Meter", dailyPrice = 8000.0, status = "TERSEDIA", quantity = 4, imageResId = R.drawable.lightstand_2_meter),
            Camera(cameraName = "Lightstand Jumbo 3,5 Meter", dailyPrice = 8000.0, status = "TERSEDIA", quantity = 3, imageResId = R.drawable.lightstand_jumbo_3_5_meter),
            Camera(cameraName = "Lightstand Matvel Steel S28", dailyPrice = 20000.0, status = "TERSEDIA", quantity = 2, imageResId = R.drawable.lightstand_matvel_steel_s28),
            
            // TRIPOD
            Camera(cameraName = "Tripod BEIKE QZSD-666", dailyPrice = 40000.0, status = "TERSEDIA", quantity = 2, imageResId = R.drawable.tripod_beike_qzsd_666),
            Camera(cameraName = "Tripod BEIKE Videography BKV900", dailyPrice = 250000.0, status = "TERSEDIA", quantity = 1, imageResId = R.drawable.tripod_beike_videography_bkv900),
            
            // COMMUNICATION SUPPORT
            Camera(cameraName = "HT WLAN Frek UHF 400-475", dailyPrice = 15000.0, status = "TERSEDIA", quantity = 3, imageResId = R.drawable.ht_wlan_frek_uhf_400_475)
        )
        
        // Insert semua kamera
        cameras.forEach { camera ->
            repositori.insertCamera(camera)
        }
    }
}
