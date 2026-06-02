package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.network.GeminiChatRunner
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

// Simple chat message model
data class ChatMessage(
    val sender: String, // "USER" or "CONCIERGE"
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

class LuxeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = LuxeRepository(application)
    private val chatRunner = GeminiChatRunner()

    // ----------------------------------------------------
    // SEARCH & FILTER STATE
    // ----------------------------------------------------
    val searchQuery = MutableStateFlow("")
    val selectedBrand = MutableStateFlow("All")
    val selectedGemstone = MutableStateFlow("All")
    val selectedMaterial = MutableStateFlow("All")
    val selectedRarity = MutableStateFlow("All")
    val priceRangeMax = MutableStateFlow(5000000.0) // Up to 5 Million USD

    // Active Tab Navigation
    val activeTab = MutableStateFlow("marketplace") // marketplace, concierge, verify, vault, dealer

    // Selected listing for deep dive details
    val selectedItem = MutableStateFlow<JewelleryListing?>(null)
    
    // Detailed Item Inspection (Macro Zoom Lens)
    val macroZoomScale = MutableStateFlow(1f)
    val panX = MutableStateFlow(0f)
    val panY = MutableStateFlow(0f)

    // VIP/Invitation verified code state (to unlock Private listings)
    val vipCode = MutableStateFlow("")
    val isVipUnlocked = MutableStateFlow(false)

    // Live Flow updates from Room Databases
    val allListings: StateFlow<List<JewelleryListing>> = repository.allListings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userVaultItems: StateFlow<List<VaultInventory>> = repository.vaultInventory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTransactions: StateFlow<List<TransactionRecord>> = repository.allTransactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAppraisals: StateFlow<List<ValuationAppraisal>> = repository.allAppraisals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())


    // ----------------------------------------------------
    // COMPASS FILTERED RESULTS
    // ----------------------------------------------------
    val filteredListings: StateFlow<List<JewelleryListing>> = combine(
        allListings,
        searchQuery,
        selectedGemstone,
        selectedRarity,
        isVipUnlocked
    ) { listings, query, gem, rarity, vipUnlocked ->
        listings.filter { item ->
            val matchQuery = item.title.contains(query, ignoreCase = true) || 
                             item.description.contains(query, ignoreCase = true) ||
                             item.GIA_Certificate.contains(query, ignoreCase = true)
            val matchGem = gem == "All" || item.gemstoneType.equals(gem, ignoreCase = true)
            val matchRarity = rarity == "All" || item.rarityLevel.equals(rarity, ignoreCase = true)
            
            // Filter out private listings unless VIP is unlocked
            val isAccessible = !item.isPrivate || vipUnlocked

            matchQuery && matchGem && matchRarity && isAccessible
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())


    // Provenance history for selected item
    private val _selectedItemProvenance = MutableStateFlow<List<ProvenanceLog>>(emptyList())
    val selectedItemProvenance: StateFlow<List<ProvenanceLog>> = _selectedItemProvenance.asStateFlow()

    // Active selected item valuation estimate
    val currentItemValuation = MutableStateFlow<ValuationAppraisal?>(null)

    // Chat states
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(listOf(
        ChatMessage("CONCIERGE", "Welcome, Distinguished Guest. I am the Aurelia Resident Gemologist concierge. How may I consult on your acquisition, portfolio valuation, or authenticate a specific GIA diamond today?")
    ))
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()
    val isChatLoading = MutableStateFlow(false)


    // ----------------------------------------------------
    // ACTIONS & TRIGGER MUTATIONS
    // ----------------------------------------------------
    fun setTab(tab: String) {
        activeTab.value = tab
        // Reset Zoom parameters on tab changes or items
        macroZoomScale.value = 1f
        panX.value = 0f
        panY.value = 0f
    }

    fun selectItem(item: JewelleryListing?) {
        selectedItem.value = item
        macroZoomScale.value = 1f
        panX.value = 0f
        panY.value = 0f
        currentItemValuation.value = null
        
        if (item != null) {
            viewModelScope.launch {
                // Fetch live provenance logs from database
                repository.getProvenance(item.id.toString()).collect { logs ->
                    _selectedItemProvenance.value = logs
                }
            }
            // Fetch live valuation appraisal from DB
            viewModelScope.launch {
                val appraisal = repository.requestAppraisal(item.id.toString())
                currentItemValuation.value = appraisal
            }
        }
    }

    fun tryUnlockVip(code: String): Boolean {
        return if (code.trim().equals("AURELIA_VIP", ignoreCase = true) || code.trim().equals("ROYAL_GEMS", ignoreCase = true)) {
            isVipUnlocked.value = true
            true
        } else {
            false
        }
    }

    // Direct Escrow Purchase Handler
    fun purchaseItemViaEscrow(item: JewelleryListing, buyerEmail: String, storeInVault: Boolean, onDone: (Int) -> Unit) {
        viewModelScope.launch {
            val txId = repository.initiateTransaction(
                itemId = item.id.toString(),
                itemTitle = item.title,
                price = item.price,
                buyerEmail = buyerEmail,
                storeInVault = storeInVault
            )
            onDone(txId)
        }
    }

    // Physical Appraiser Verifies item in Transit/Vault & releases escrow funds to the dealer
    fun appraiseAndReleaseEscrow(txId: Int, itemId: String) {
        viewModelScope.launch {
            repository.verifyAndReleaseEscrow(txId, itemId, "COMPLETED")
        }
    }

    // Concierge chat delivery
    fun sendConciergeMessage(text: String) {
        if (text.isBlank()) return
        
        val userMsg = ChatMessage("USER", text)
        _chatMessages.value = _chatMessages.value + userMsg
        isChatLoading.value = true

        viewModelScope.launch {
            val reply = chatRunner.sendChatMessage(text)
            _chatMessages.value = _chatMessages.value + ChatMessage("CONCIERGE", reply)
            isChatLoading.value = false
        }
    }

    fun clearChat() {
        chatRunner.clearHistory()
        _chatMessages.value = listOf(
            ChatMessage("CONCIERGE", "History cleared. Consult as you wish regarding fine gemstone investments.")
        )
    }

    // Direct Dealer Upload of fine Jewellery listing
    fun submitDealerListing(
        title: String,
        type: String,
        material: String,
        gemType: String,
        carat: Double,
        cut: String,
        clarity: String,
        color: String,
        price: Double,
        brand: String,
        giaCert: String,
        desc: String,
        origin: String,
        rarity: String,
        isPrivate: Boolean,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val score = (95..100).random()
            val certCode = if (giaCert.isNotBlank()) giaCert else "GIA-${(1000000..9999999).random()}"
            val newJewel = JewelleryListing(
                title = title,
                type = type,
                material = material,
                gemstoneType = gemType,
                caratWeight = carat,
                cut = cut,
                clarity = clarity,
                colorGrading = color,
                fluorescence = listOf("None", "Faint", "Strong Blue").random(),
                GIA_Certificate = certCode,
                price = price,
                condition = "Investment Grade",
                brand = brand,
                description = desc,
                isPrivate = isPrivate,
                rarityLevel = rarity,
                imageUrl = "dealer_uploaded_mockup",
                authenticityScore = score,
                verificationStatus = "UNDER_REVIEW",
                origin = origin
            )
            val listId = repository.createListing(newJewel)

            // Seed initial provenance for the newly created item
            repository.addProvenanceLog(
                ProvenanceLog(
                    itemId = listId.toString(),
                    stepOrder = 1,
                    actor = "Dealer Registered Platform Service",
                    action = "Item listed at price of $${"%,.2f".format(price)} under brand: $brand.",
                    dateString = "TODAY",
                    verifiedBy = "Aurelia Registry",
                    transactionHash = "0xde5109bbcc99ff88add${listId}"
                )
            )

            onSuccess()
        }
    }

    // Digital Appraisal Creator for arbitrary user items
    fun requestAppraisalForCustomItem(itemId: String) {
        viewModelScope.launch {
            repository.requestAppraisal(itemId)
        }
    }

    // Vault actions
    fun addListingToVaultDirect(item: JewelleryListing) {
        viewModelScope.launch {
            val policyNo = "POL-INS-${(100000..999999).random()}"
            val itemVault = VaultInventory(
                itemId = item.id.toString(),
                itemTitle = item.title,
                insuredAmount = item.price * 1.15,
                insurancePolicyNumber = policyNo,
                vaultCountry = "Switzerland (Geneva Freeport Vault)",
                lockerCode = "CAB-G-${(10..99).random()}",
                custodyStatus = "SECURED_IN_VAULT",
                lastAuditedDate = "Today (Initial Custody Seal)"
            )
            repository.addToVaultDirect(itemVault)
        }
    }

    fun removeListingFromVaultDirect(itemId: String) {
        viewModelScope.launch {
            repository.removeFromVaultDirect(itemId)
        }
    }
}
