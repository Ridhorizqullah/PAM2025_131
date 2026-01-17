package com.example.tugasakhir.repositori

import androidx.lifecycle.LiveData
import com.example.tugasakhir.room.dao.*
import com.example.tugasakhir.room.entity.*

/**
 * Repository untuk Alorent Camera
 * 
 * Repository adalah perantara antara ViewModel dan DAO
 * Semua operasi database harus melalui repository
 */
class RepositoriRental(
    private val userDao: UserDao,
    private val cameraDao: CameraDao,
    private val transactionDao: TransactionDao,
    private val cartDao: CartDao,
    private val transactionDetailDao: TransactionDetailDao
) {
    
    // ==================== USER ====================
    
    /**
     * Register user baru
     */
    suspend fun registerUser(user: User) {
        userDao.insert(user)
    }
    
    /**
     * Login - cari user berdasarkan email
     */
    suspend fun getUserByEmail(email: String): User? {
        return userDao.getUserByEmail(email)
    }
    
    /**
     * Ambil data user berdasarkan ID
     */
    fun getUserById(userId: Int): LiveData<User> {
        return userDao.getUserById(userId)
    }
    
    /**
     * Update profil user
     */
    suspend fun updateUser(user: User) {
        userDao.updateUser(user)
    }
    
    // ==================== CAMERA ====================
    
    /**
     * Tambah kamera baru (admin)
     */
    suspend fun insertCamera(camera: Camera) {
        cameraDao.insert(camera)
    }
    
    /**
     * Update kamera (admin)
     */
    suspend fun updateCamera(camera: Camera) {
        cameraDao.update(camera)
    }
    
    /**
     * Hapus kamera (admin)
     */
    suspend fun deleteCamera(camera: Camera) {
        cameraDao.delete(camera)
    }
    
    /**
     * Ambil semua kamera (admin)
     */
    fun getAllCamera(): LiveData<List<Camera>> {
        return cameraDao.getAllCamera()
    }
    
    /**
     * Ambil kamera tersedia (user)
     */
    fun getAvailableCamera(): LiveData<List<Camera>> {
        return cameraDao.getAvailableCamera()
    }
    
    /**
     * Ambil kamera berdasarkan ID
     */
    fun getCameraById(cameraId: Int): LiveData<Camera> {
        return cameraDao.getCameraById(cameraId)
    }
    
    /**
     * Ambil kamera berdasarkan ID (direct)
     */
    suspend fun getCameraByIdDirect(cameraId: Int): Camera? {
        return cameraDao.getCameraByIdDirect(cameraId)
    }
    
    // ==================== CART ====================
    
    /**
     * Tambah item ke keranjang
     */
    suspend fun addToCart(cart: Cart) {
        cartDao.insert(cart)
    }
    
    /**
     * Hapus item dari keranjang
     */
    suspend fun removeFromCart(cart: Cart) {
        cartDao.delete(cart)
    }
    
    /**
     * Ambil keranjang user
     */
    fun getCartByUserId(userId: Int): LiveData<List<CartWithCamera>> {
        return cartDao.getCartByUserId(userId)
    }
    
    /**
     * Kosongkan keranjang user
     */
    suspend fun clearCart(userId: Int) {
        cartDao.clearCartByUserId(userId)
    }
    
    /**
     * Cek apakah kamera sudah ada di keranjang
     */
    suspend fun checkCameraInCart(userId: Int, cameraId: Int): Cart? {
        return cartDao.checkCameraInCart(userId, cameraId)
    }
    
    // ==================== TRANSACTION ====================
    
    /**
     * Buat transaksi baru
     */
    suspend fun createTransaction(transaction: Transaction): Long {
        return transactionDao.insert(transaction)
    }
    
    /**
     * Update transaksi (verifikasi)
     */
    suspend fun updateTransaction(transaction: Transaction) {
        transactionDao.update(transaction)
    }
    
    /**
     * Ambil semua transaksi (admin)
     */
    fun getAllTransaction(): LiveData<List<Transaction>> {
        return transactionDao.getAllTransaction()
    }
    
    /**
     * Ambil transaksi user
     */
    fun getTransactionByUserId(userId: Int): LiveData<List<Transaction>> {
        return transactionDao.getTransactionByUserId(userId)
    }
    
    /**
     * Ambil transaksi berdasarkan ID
     */
    fun getTransactionById(transactionId: Int): LiveData<Transaction> {
        return transactionDao.getTransactionById(transactionId)
    }
    
    /**
     * Ambil transaksi berdasarkan ID (direct)
     */
    suspend fun getTransactionByIdDirect(transactionId: Int): Transaction? {
        return transactionDao.getTransactionByIdDirect(transactionId)
    }
    
    /**
     * Ambil transaksi pending (admin)
     */
    fun getPendingTransactions(): LiveData<List<Transaction>> {
        return transactionDao.getPendingTransactions()
    }
    
    // ==================== TRANSACTION DETAIL ====================
    
    /**
     * Tambah detail transaksi
     */
    suspend fun addTransactionDetail(detail: TransactionDetail) {
        transactionDetailDao.insert(detail)
    }
    
    /**
     * Ambil detail transaksi
     */
    fun getTransactionDetail(transactionId: Int): LiveData<List<TransactionDetailWithCamera>> {
        return transactionDetailDao.getDetailByTransactionId(transactionId)
    }
}
