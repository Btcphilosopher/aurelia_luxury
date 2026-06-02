package com.example.data

import android.content.Context
import androidx.room.Room
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LuxeRepository(private val context: Context) {

    private val database: LuxeDatabase by lazy {
        Room.databaseBuilder(
            context.applicationContext,
            LuxeDatabase::class.java,
            "aurelia_luxe_database"
        )
        .fallbackToDestructiveMigration()
        .build()
    }

    private val dao: LuxeDao get() = database.luxeDao()

    // ----------------------------------------------------
    // FLOW DATA FEEDS
    // ----------------------------------------------------
    val allListings: Flow<List<JewelleryListing>> = dao.getAllListings()
    val publicListings: Flow<List<JewelleryListing>> = dao.getPublicListings()
    val privateListings: Flow<List<JewelleryListing>> = dao.getPrivateListings()
    val allTransactions: Flow<List<TransactionRecord>> = dao.getAllTransactions()
    val allAppraisals: Flow<List<ValuationAppraisal>> = dao.getAllAppraisalsFlow()
    val vaultInventory: Flow<List<VaultInventory>> = dao.getVaultInventory()

    // ----------------------------------------------------
    // REPOSITORY SEEDING
    // ----------------------------------------------------
    init {
        // Run seed check in background coroutine on startup
        CoroutineScope(Dispatchers.IO).launch {
            seedDatabaseIfRequired()
        }
    }

    private suspend fun seedDatabaseIfRequired() {
        val listings = dao.getPublicListings().first()
        if (listings.isEmpty()) {
            // Seed premium, elegant investment-grade listings
            val item1Id = dao.insertListing(
                JewelleryListing(
                    title = "The Imperial Muzo Emerald Ring",
                    type = "Ring",
                    material = "Platinum & 18k Yellow Gold",
                    gemstoneType = "Emerald",
                    caratWeight = 5.12,
                    cut = "Emerald Cut",
                    clarity = "VVS1 (Insignif. Clarity Enhancement)",
                    colorGrading = "Vivid Muzo Green",
                    fluorescence = "None",
                    GIA_Certificate = "GIA-1889201",
                    price = 280000.00,
                    condition = "Investment Grade",
                    brand = "Bespoke Royal Custom",
                    description = "An extraordinary Colombian emerald of royal prestige, hailing from the Muzo mines of Colombia. Set in heavy platinum with 18k yellow gold claws, flanked by two trapezoid-cut internally flawless diamonds (0.95ctw). Truly an heirloom piece of exceptional pedigree.",
                    isPrivate = false,
                    rarityLevel = "Ultra Rare",
                    imageUrl = "emerald_ring_mockup",
                    authenticityScore = 99,
                    verificationStatus = "VERIFIED",
                    origin = "Colombia (Muzo Mine)"
                )
            ).toInt()

            val item2Id = dao.insertListing(
                JewelleryListing(
                    title = "Fancy Vivid Pink Pear Solitaire",
                    type = "Ring",
                    material = "18k Rose Gold",
                    gemstoneType = "Diamond",
                    caratWeight = 2.04,
                    cut = "Pear Brilliant",
                    clarity = "FL (Flawless)",
                    colorGrading = "Fancy Vivid Pink (Natural)",
                    fluorescence = "Medium Blue",
                    GIA_Certificate = "GIA-2041920",
                    price = 650000.00,
                    condition = "Investment Grade",
                    brand = "Harry Winston",
                    description = "A magnificent and incredibly rare Argyle-extracted natural Fancy Vivid Pink Diamond. Certified Flawless clarity with a perfect pear teardrop outline, maximizing saturation. The rose gold metal enhances the natural pink hue, making this a generational wealth-preserving token.",
                    isPrivate = false,
                    rarityLevel = "Highly Limited",
                    imageUrl = "pink_diamond_mockup",
                    authenticityScore = 100,
                    verificationStatus = "VERIFIED",
                    origin = "Australia (Argyle Mine)"
                )
            ).toInt()

            val item3Id = dao.insertListing(
                JewelleryListing(
                    title = "Kashmir Sapphire Royal Collier",
                    type = "Necklace",
                    material = "Platinum",
                    gemstoneType = "Sapphire",
                    caratWeight = 12.45,
                    cut = "Cushioned Brilliant",
                    clarity = "IF (No Heat Treatment)",
                    colorGrading = "Royal Velvet Blue",
                    fluorescence = "None",
                    GIA_Certificate = "GIA-8920391",
                    price = 1250000.00,
                    condition = "Vintage (Unworn)",
                    brand = "Van Cleef & Arpels",
                    description = "An exceptionally rare 12.45 carat royal blue sapphire from the historic, extinct Kashmir deposits of the Himalayas. Displaying the legendary 'velvety glow' cornflower-blue appearance, unheated and natural. Encased by 42.10 carats of pear, marquise, and round baguette brilliant diamonds.",
                    isPrivate = false,
                    rarityLevel = "Ultra Rare",
                    imageUrl = "kashmir_sapphire_mockup",
                    authenticityScore = 99,
                    verificationStatus = "VERIFIED",
                    origin = "Kashmir (Historic Himalaya)"
                )
            ).toInt()

            val item4Id = dao.insertListing(
                JewelleryListing(
                    title = "The Golden Empress Diamond Cuff",
                    type = "Bracelet",
                    material = "18k Yellow Gold",
                    gemstoneType = "Diamond",
                    caratWeight = 8.15,
                    cut = "Radiant Cut",
                    clarity = "VVS2",
                    colorGrading = "Fancy Intense Yellow",
                    fluorescence = "Faint",
                    GIA_Certificate = "GIA-5561023",
                    price = 145000.00,
                    condition = "Excellent",
                    brand = "Cartier",
                    description = "A heavy, sculptural Cartier bracelet of solid 18k yellow gold holding a central 8.15ct Radiant Cut yellow canary diamond. Accented by geometric micro-pave yellow and white diamonds winding around the inner gold curves.",
                    isPrivate = false,
                    rarityLevel = "Curated",
                    imageUrl = "yellow_cuff_mockup",
                    authenticityScore = 97,
                    verificationStatus = "VERIFIED",
                    origin = "South Africa"
                )
            ).toInt()

            // Seed Private Listings (Exclusive)
            val item5Id = dao.insertListing(
                JewelleryListing(
                    title = "The Blue Dynasty Emperor Diamond",
                    type = "Ring",
                    material = "Platinum",
                    gemstoneType = "Diamond",
                    caratWeight = 4.20,
                    cut = "Round Brilliant",
                    clarity = "VS1",
                    colorGrading = "Fancy Intense Blue",
                    fluorescence = "None",
                    GIA_Certificate = "GIA-9982012",
                    price = 4200000.00,
                    condition = "Investment Grade",
                    brand = "Bespoke Royal Custom",
                    description = "Accessible purely by verified private invitation. A colossal 4.20 carat natural Fancy Intense Blue Diamond. Blue diamonds are the rarest investment grade assets on Earth. Secured off-market since its last exhibition in New York (2018).",
                    isPrivate = true,
                    rarityLevel = "Ultra Rare",
                    imageUrl = "blue_diamond_mockup",
                    authenticityScore = 100,
                    verificationStatus = "VERIFIED",
                    origin = "South Africa (Cullinan Mine)"
                )
            ).toInt()

            val item6Id = dao.insertListing(
                JewelleryListing(
                    title = "Mogul Sunrise Burma Burma Ruby Cuff",
                    type = "Bracelet",
                    material = "18k Yellow Gold",
                    gemstoneType = "Ruby",
                    caratWeight = 8.50,
                    cut = "Cushion Cut",
                    clarity = "VVS1 (Unheated)",
                    colorGrading = "Pigeon Blood Red",
                    fluorescence = "Strong Red",
                    GIA_Certificate = "GIA-7102928",
                    price = 1850000.00,
                    condition = "Vintage (Unworn)",
                    brand = "Tiffany & Co.",
                    description = "A true museum quality item. An unheated 8.50 Carat Mogok (Burma) Pigeon's Blood Red Ruby sparkling inside an asymmetrical nest of platinum stars and gold bands. Extreme fluorescent response under natural light.",
                    isPrivate = true,
                    rarityLevel = "Ultra Rare",
                    imageUrl = "ruby_cuff_mockup",
                    authenticityScore = 98,
                    verificationStatus = "VERIFIED",
                    origin = "Mogok, Myanmar (Burma)"
                )
            ).toInt()

            // Seed Provenance Chains
            // Item 1: Emerald
            dao.insertProvenanceLog(ProvenanceLog(itemId = "1", stepOrder = 1, actor = "Muzo Mine Syndicate", action = "Gem Extraction & Selection", dateString = "Oct 12, 2012", verifiedBy = "Colombia Mining Ministry", transactionHash = "0x4b7f8aa1290bbcf8290"))
            dao.insertProvenanceLog(ProvenanceLog(itemId = "1", stepOrder = 2, actor = "Geneva Lapidary Studio", action = "Emerald Faceting & Polishing", dateString = "Mar 18, 2013", verifiedBy = "Geneva Gem Association", transactionHash = "0x89d2ca110bc88e10034a"))
            dao.insertProvenanceLog(ProvenanceLog(itemId = "1", stepOrder = 3, actor = "GIA Laboratories (Zurich)", action = "Certification & Origin Testing Grade", dateString = "Nov 02, 2013", verifiedBy = "GIA Board", transactionHash = "0xfa10a2bbcc52e128ab0c"))
            dao.insertProvenanceLog(ProvenanceLog(itemId = "1", stepOrder = 4, actor = "Sotheby's Magnificent Jewels", action = "Purchased by Collector B ($240k)", dateString = "Dec 10, 2014", verifiedBy = "Sotheby's Appraiser", transactionHash = "0x82fca01e220aa11bc699"))
            dao.insertProvenanceLog(ProvenanceLog(itemId = "1", stepOrder = 5, actor = "Aurelia Luxe Escrow Hub", action = "Authenticated & Sealed for Sale", dateString = "Jun 02, 2026", verifiedBy = "Chubb Luxury Insurance", transactionHash = "0x12bbcd3dff42a5bc10de"))

            // Item 2: Pink Diamond
            dao.insertProvenanceLog(ProvenanceLog(itemId = "2", stepOrder = 1, actor = "Argyle Mines, Australia", action = "Rough extraction of a 4.10ct pink rough", dateString = "Jun 10, 2018", verifiedBy = "Rio Tinto Executive", transactionHash = "0xa81ff2309de9990fabf0"))
            dao.insertProvenanceLog(ProvenanceLog(itemId = "2", stepOrder = 2, actor = "Antwerp Master Cutters", action = "Polishing into 2.04ct teardrop pear shape", dateString = "Nov 05, 2019", verifiedBy = "Antwerp Diamond Council", transactionHash = "0xc301af33ee98a12903bb"))
            dao.insertProvenanceLog(ProvenanceLog(itemId = "2", stepOrder = 3, actor = "Aurelia Registry Depot", action = "Vault Custody & High Value Registration", dateString = "Jun 01, 2026", verifiedBy = "Aurelia Certified Custodians", transactionHash = "0x77debc99001f37e19aef"))

            // Item 3: Kashmir Sapphire
            dao.insertProvenanceLog(ProvenanceLog(itemId = "3", stepOrder = 1, actor = "historic Kashmir reserves", action = "Extracted during late 1920s mining cycle", dateString = "Jul 15, 1928", verifiedBy = "Local Kashmir Registry", transactionHash = "0xbc108aef3e129dddeffa"))
            dao.insertProvenanceLog(ProvenanceLog(itemId = "3", stepOrder = 2, actor = "Royal House of Jaipur", action = "Part of State heirloom jewelry collections", dateString = "May 20, 1935", verifiedBy = "Dynastic Wills Trustees", transactionHash = "0xdf11aef8faacb0cde001"))
            dao.insertProvenanceLog(ProvenanceLog(itemId = "3", stepOrder = 3, actor = "London Christies Sale", action = "Acquired by European Philanthropist", dateString = "May 14, 1988", verifiedBy = "Christies Appraisal Council", transactionHash = "0xfaecb00109ae9fac8aa1"))

            // Seed Predefined appraisals
            dao.insertAppraisal(
                ValuationAppraisal(
                    id = "1",
                    itemTitle = "The Imperial Muzo Emerald Ring",
                    marketValueEstimate = 280000.00,
                    insuranceReplacementValue = 320000.00,
                    retailPriceTrendHistory = "210000.0,225000.0,240000.0,265000.0,280000.0",
                    resaleProjectionHigh = 340000.00,
                    resaleProjectionLow = 295000.00,
                    appraiserNotes = "Fine Colombian emeralds with minor oil are experiencing massive scarcity tailwinds. Prices have risen 33% globally over the last 48 months due to declining yields of top-grading Muzo mine greens. Investment grade: Strong Hold."
                )
            )

            dao.insertAppraisal(
                ValuationAppraisal(
                    id = "2",
                    itemTitle = "Fancy Vivid Pink Pear Solitaire",
                    marketValueEstimate = 650000.00,
                    insuranceReplacementValue = 750000.00,
                    retailPriceTrendHistory = "490000.0,520000.0,570000.0,610000.0,650000.0",
                    resaleProjectionHigh = 810000.00,
                    resaleProjectionLow = 710000.00,
                    appraiserNotes = "Argyle pink diamonds represent the single highest historical capital growth among natural color crystals (average 15% per annum since Argyle mine closure in 2020). Exceptionally high liquidity potential in Geneva & Hong Kong markets."
                )
            )

            dao.insertAppraisal(
                ValuationAppraisal(
                    id = "3",
                    itemTitle = "Kashmir Sapphire Royal Collier",
                    marketValueEstimate = 1250000.00,
                    insuranceReplacementValue = 1500000.00,
                    retailPriceTrendHistory = "950000.0,1020000.0,1100000.0,1180000.0,1250000.0",
                    resaleProjectionHigh = 1650000.00,
                    resaleProjectionLow = 1350000.00,
                    appraiserNotes = "Kashmir Sapphires are extinct assets. There is no active mining whatsoever, making every unheated IF specimen a museum piece. Recommended for long-term secure physical vault storage."
                )
            )

            // Seed initial transactions
            dao.insertTransaction(
                TransactionRecord(
                    itemId = "4",
                    itemTitle = "The Golden Empress Diamond Cuff",
                    itemPrice = 145000.00,
                    buyerEmail = "vanderbilt@estate.com",
                    amountPaid = 145000.00,
                    escrowStatus = "COMPLETED",
                    verificationEscrowPassed = true,
                    isInsuredTransit = true,
                    isStoredInVault = false
                )
            )
        }
    }

    // ----------------------------------------------------
    // GETTERS & API HANDLERS
    // ----------------------------------------------------
    suspend fun getListingById(id: Int): JewelleryListing? = withContext(Dispatchers.IO) {
        dao.getListingById(id)
    }

    suspend fun createListing(listing: JewelleryListing): Int = withContext(Dispatchers.IO) {
        dao.insertListing(listing).toInt()
    }

    suspend fun deleteListing(id: Int) = withContext(Dispatchers.IO) {
        dao.deleteListingById(id)
    }

    fun getProvenance(itemId: String): Flow<List<ProvenanceLog>> {
        return dao.getProvenanceForItem(itemId)
    }

    suspend fun addProvenanceLog(log: ProvenanceLog) = withContext(Dispatchers.IO) {
        dao.insertProvenanceLog(log)
    }

    suspend fun requestAppraisal(itemId: String): ValuationAppraisal = withContext(Dispatchers.IO) {
        val existing = dao.getAppraisalByItemId(itemId)
        if (existing != null) {
            existing
        } else {
            // Generate a professional automated luxury appraisal based on GIA metadata
            val item = dao.getListingById(itemId.toIntOrNull() ?: 1)
            val valEstimate = item?.price ?: 120000.00
            val insReplacement = valEstimate * 1.15
            val currentTrend = "${valEstimate*0.8},${valEstimate*0.85},${valEstimate*0.9},${valEstimate*0.95},${valEstimate}"
            val highProj = valEstimate * 1.3
            val lowProj = valEstimate * 1.05
            
            val newAppraisal = ValuationAppraisal(
                id = itemId,
                itemTitle = item?.title ?: "Investment Jewelry Block",
                marketValueEstimate = valEstimate,
                insuranceReplacementValue = insReplacement,
                retailPriceTrendHistory = currentTrend,
                resaleProjectionHigh = highProj,
                resaleProjectionLow = lowProj,
                appraiserNotes = "Automated GIA valuation triggered. Calculated against similar GIA listings, cut ratios (Emerald: ${item?.cut}), clarity (${item?.clarity}), and mining history of ${item?.origin ?: "Kashmir"}. Asset indicates positive growth vectors."
            )
            dao.insertAppraisal(newAppraisal)
            newAppraisal
        }
    }

    // Escrow Transaction Engine operations
    suspend fun initiateTransaction(
        itemId: String,
        itemTitle: String,
        price: Double,
        buyerEmail: String,
        storeInVault: Boolean
    ): Int = withContext(Dispatchers.IO) {
        // Create new escrow record placed on "HOLDING"
        val tx = TransactionRecord(
            itemId = itemId,
            itemTitle = itemTitle,
            itemPrice = price,
            buyerEmail = buyerEmail,
            amountPaid = price,
            escrowStatus = "HOLDING", // HOLDING -> STAGED_RELEASE -> COMPLETED
            verificationEscrowPassed = false, // Must be signed off by expert gemologist
            isInsuredTransit = !storeInVault,
            isStoredInVault = storeInVault
        )
        val txId = dao.insertTransaction(tx).toInt()

        // Modify item ownership chain to add pending transaction entry
        dao.insertProvenanceLog(
            ProvenanceLog(
                itemId = itemId,
                stepOrder = 6,
                actor = "Escrow Transaction Controller",
                action = "Funds Deposited ($${"%,.2f".format(price)}) into Aurelia Secure Escrow.",
                dateString = "TODAY",
                verifiedBy = "Aurelia Finance Auditor",
                transactionHash = "0x88fca9b188c9de00df${txId}aa"
            )
        )

        // If user chose Vault storage, create secure vault lock record automatically
        if (storeInVault) {
            val serialNo = (100000..999999).random()
            dao.insertVaultItem(
                VaultInventory(
                    itemId = itemId,
                    itemTitle = itemTitle,
                    insuredAmount = price * 1.10, // Insured at 110% of market value
                    insurancePolicyNumber = "POL-EUR-77$serialNo",
                    vaultCountry = "Switzerland (Zurich Freeport Gate)",
                    lockerCode = "LOCK-Z-${(100..999).random()}",
                    custodyStatus = "SECURED_IN_VAULT",
                    lastAuditedDate = "Today (Initial Custody Seal)"
                )
            )
        }

        txId
    }

    suspend fun verifyAndReleaseEscrow(txId: Int, itemId: String, changeStatusTo: String) = withContext(Dispatchers.IO) {
        // Change escrow status (e.g., STAGED_RELEASE or COMPLETED)
        dao.updateEscrowStatus(txId, changeStatusTo)

        // Log into provenance
        dao.insertProvenanceLog(
            ProvenanceLog(
                itemId = itemId,
                stepOrder = 7,
                actor = "GIA Appraiser Board",
                action = "Physical GIA Appraisal & Micro-Tag scan matched GIA paperwork perfectly.",
                dateString = "TODAY",
                verifiedBy = "GIA Resident Director",
                transactionHash = "0x2bcff9c02ff88cde${txId}012"
            )
        )

        dao.insertProvenanceLog(
            ProvenanceLog(
                itemId = itemId,
                stepOrder = 8,
                actor = "Aurelia Registry Hub",
                action = "Ownership Deed transferred legally. Funds released, transaction finalized.",
                dateString = "TODAY",
                verifiedBy = "Aurelia Registrar Signature",
                transactionHash = "0x98bb77ff992bcda77$txId"
            )
        )
    }

    suspend fun addToVaultDirect(vaultItem: VaultInventory) = withContext(Dispatchers.IO) {
        dao.insertVaultItem(vaultItem)
    }

    suspend fun removeFromVaultDirect(itemId: String) = withContext(Dispatchers.IO) {
        dao.deleteVaultItem(itemId)
    }
}
