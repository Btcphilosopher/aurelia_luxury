package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// ==========================================
// 1. ROOM ENTITIES
// ==========================================

@Entity(tableName = "jewellery_listings")
data class JewelleryListing(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val type: String, // Ring, Necklace, Bracelet, Earrings, Watch
    val material: String, // Platinum, 18k Yellow Gold, 18k Rose Gold, White Gold
    val gemstoneType: String, // Diamond, Sapphire, Ruby, Emerald, Paraiba Tourmaline
    val caratWeight: Double,
    val cut: String, // Round Brilliant, Emerald Cut, Oval, Pear, Cushioned
    val clarity: String, // FL (Flawless), IF, VVS1, VVS2, VS1, VS2
    val colorGrading: String, // D, E, F, G, H, Fancy Intense Blue, Fancy Vivid Pink
    val fluorescence: String, // None, Faint, Medium, Strong
    val GIA_Certificate: String, // Certificate Code, e.g., "GIA-1889201"
    val price: Double,
    val condition: String, // Investment Grade, Vintage (Unworn), Excellent, Pre-owned
    val brand: String, // Cartier, Tiffany & Co., Van Cleef & Arpels, Harry Winston, Bespoke Royal
    val description: String,
    val isPrivate: Boolean, // Exclusive invitation-only listing
    val rarityLevel: String, // Ultra Rare, Highly Limited, Curated, Standard
    val imageUrl: String, // High-quality display URL
    val authenticityScore: Int = 98, // Rating out of 100
    val verificationStatus: String = "VERIFIED", // VERIFIED, UNDER_REVIEW, UNVERIFIED
    val origin: String = "Colombia (Muzo Mine)" // Origin tracking if known
)

@Entity(tableName = "provenance_logs")
data class ProvenanceLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val itemId: String,
    val stepOrder: Int,
    val actor: String, // e.g., "GIA GenLab", "Sotheby's Auction", "Royal Vault", "Collector"
    val action: String, // "Gem Grading Certificate Issued", "Aquired via Private Sale"
    val dateString: String, // e.g., "Oct 12, 2018"
    val verifiedBy: String, // "Aurelia Registry", "Chubb Luxury Insurance"
    val transactionHash: String // Simulation blockchain proof (e.g. "0x7d28...f8a")
)

@Entity(tableName = "transaction_records")
data class TransactionRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val itemId: String,
    val itemTitle: String,
    val itemPrice: Double,
    val buyerEmail: String,
    val amountPaid: Double,
    val escrowStatus: String, // HOLDING, STAGED_RELEASE, COMPLETED, REFUNDED
    val verificationEscrowPassed: Boolean, // True when physical appraiser verifies item at vault hub
    val isInsuredTransit: Boolean,
    val isStoredInVault: Boolean,
    val transactionDate: Long = System.currentTimeMillis()
)

@Entity(tableName = "valuation_appraisals")
data class ValuationAppraisal(
    @PrimaryKey val id: String, // Ties with internal itemId (e.g., "JWL-8821")
    val itemTitle: String,
    val marketValueEstimate: Double,
    val insuranceReplacementValue: Double,
    val retailPriceTrendHistory: String, // Comma separated doubles e.g. "1.2,1.25,1.3,1.4" representing trends (million $)
    val resaleProjectionHigh: Double,
    val resaleProjectionLow: Double,
    val appraiserNotes: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "vault_inventory")
data class VaultInventory(
    @PrimaryKey(autoGenerate = false) val itemId: String,
    val itemTitle: String,
    val insuredAmount: Double,
    val insurancePolicyNumber: String,
    val vaultCountry: String, // "Switzerland (Zurich-Freeport)", "Singapore (Changi-Vault)", "London Secure"
    val lockerCode: String,
    val custodyStatus: String, // SECURED_IN_VAULT, RELEASED_FOR_INSPECTION, IN_TRANSIT
    val lastAuditedDate: String
)


// ==========================================
// 2. ROOM DAOS
// ==========================================

@Dao
interface LuxeDao {

    // Listings
    @Query("SELECT * FROM jewellery_listings ORDER BY id DESC")
    fun getAllListings(): Flow<List<JewelleryListing>>

    @Query("SELECT * FROM jewellery_listings WHERE isPrivate = 0 ORDER BY id DESC")
    fun getPublicListings(): Flow<List<JewelleryListing>>

    @Query("SELECT * FROM jewellery_listings WHERE isPrivate = 1 ORDER BY id DESC")
    fun getPrivateListings(): Flow<List<JewelleryListing>>

    @Query("SELECT * FROM jewellery_listings WHERE id = :id")
    suspend fun getListingById(id: Int): JewelleryListing?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertListing(listing: JewelleryListing): Long

    @Query("DELETE FROM jewellery_listings WHERE id = :id")
    suspend fun deleteListingById(id: Int)

    // Provenance
    @Query("SELECT * FROM provenance_logs WHERE itemId = :itemId ORDER BY stepOrder ASC")
    fun getProvenanceForItem(itemId: String): Flow<List<ProvenanceLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProvenanceLog(log: ProvenanceLog)

    // Transactions
    @Query("SELECT * FROM transaction_records ORDER BY transactionDate DESC")
    fun getAllTransactions(): Flow<List<TransactionRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(record: TransactionRecord): Long

    @Query("UPDATE transaction_records SET escrowStatus = :newStatus WHERE id = :id")
    suspend fun updateEscrowStatus(id: Int, newStatus: String)

    // Valuation Appraisals
    @Query("SELECT * FROM valuation_appraisals WHERE id = :itemId")
    suspend fun getAppraisalByItemId(itemId: String): ValuationAppraisal?

    @Query("SELECT * FROM valuation_appraisals ORDER BY timestamp DESC")
    fun getAllAppraisalsFlow(): Flow<List<ValuationAppraisal>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppraisal(appraisal: ValuationAppraisal)

    // Vault Inventory
    @Query("SELECT * FROM vault_inventory ORDER BY lastAuditedDate DESC")
    fun getVaultInventory(): Flow<List<VaultInventory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVaultItem(vaultItem: VaultInventory)

    @Query("DELETE FROM vault_inventory WHERE itemId = :itemId")
    suspend fun deleteVaultItem(itemId: String)
}


// ==========================================
// 3. DATABASE HOLDER
// ==========================================

@Database(
    entities = [
        JewelleryListing::class,
        ProvenanceLog::class,
        TransactionRecord::class,
        ValuationAppraisal::class,
        VaultInventory::class
    ],
    version = 1,
    exportSchema = false
)
abstract class LuxeDatabase : RoomDatabase() {
    abstract fun luxeDao(): LuxeDao
}
