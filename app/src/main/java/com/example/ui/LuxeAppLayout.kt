package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.JewelleryListing
import com.example.data.ProvenanceLog
import com.example.data.TransactionRecord
import com.example.data.ValuationAppraisal
import com.example.ui.theme.*

@Composable
fun LuxeAppLayout(viewModel: LuxeViewModel) {
    val activeTab by viewModel.activeTab.collectAsState()
    val selectedItem by viewModel.selectedItem.collectAsState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (selectedItem == null) {
                LuxeBottomNav(
                    currentTab = activeTab,
                    onTabSelected = { viewModel.setTab(it) }
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            AnimatedContent(
                targetState = selectedItem,
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                label = "master_screen_transition"
            ) { item ->
                if (item != null) {
                    // Deep Dive Detail View & Gemologist Microscope
                    GemstoneDeepInspectScreen(
                        item = item,
                        viewModel = viewModel,
                        onBack = { viewModel.selectItem(null) }
                    )
                } else {
                    // Main Content Selection Grid
                    when (activeTab) {
                        "marketplace" -> MarketplaceTabScreen(viewModel)
                        "concierge" -> ConciergeTabScreen(viewModel)
                        "verify" -> GIAVerifyTabScreen(viewModel)
                        "vault" -> DigitalVaultTabScreen(viewModel)
                        "dealer" -> DealerTabScreen(viewModel)
                    }
                }
            }
        }
    }
}


// ========================================================
// DESIGN PIECE: Lux Bottom Nav Bar
// ========================================================
@Composable
fun LuxeBottomNav(
    currentTab: String,
    onTabSelected: (String) -> Unit
) {
    NavigationBar(
        containerColor = CharcoalGrey,
        tonalElevation = 8.dp,
        modifier = Modifier
            .border(width = 0.5.dp, color = RoyalGold.copy(alpha = 0.15f))
            .testTag("app_navigation_bar")
    ) {
        val items = listOf(
            Triple("marketplace", "Salon", Icons.Default.Storefront),
            Triple("verify", "GIA Cert", Icons.Default.Verified),
            Triple("vault", "Insured Vault", Icons.Default.Savings),
            Triple("concierge", "Lounge", Icons.Default.SupportAgent),
            Triple("dealer", "Portfolio", Icons.Default.BusinessCenter)
        )

        items.forEach { (tabId, label, icon) ->
            val isSelected = currentTab == tabId
            NavigationBarItem(
                selected = isSelected,
                onClick = { onTabSelected(tabId) },
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (isSelected) RoyalGold else LightSteel
                    )
                },
                label = {
                    Text(
                        text = label,
                        color = if (isSelected) RoyalGold else LightSteel,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Light
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = RoyalGold.copy(alpha = 0.12f)
                ),
                modifier = Modifier.testTag("nav_item_$tabId")
            )
        }
    }
}


// ========================================================
// SCREEN: Marketplace Showcase & VIP Gateway
// ========================================================
@Composable
fun MarketplaceTabScreen(viewModel: LuxeViewModel) {
    val listings by viewModel.filteredListings.collectAsState()
    val isVipUnlocked by viewModel.isVipUnlocked.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val currentRarity by viewModel.selectedRarity.collectAsState()
    val currentGemstone by viewModel.selectedGemstone.collectAsState()
    var vipCode by remember { mutableStateOf("") }

    var showFilters by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Prestige Logo and Brand Header
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "A U R E L I A",
                    style = MaterialTheme.typography.titleLarge,
                    color = RoyalGold,
                    letterSpacing = 6.sp,
                    fontWeight = FontWeight.Light
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "THE PRIVATE SALON",
                    style = MaterialTheme.typography.labelSmall,
                    color = LightSteel,
                    letterSpacing = 4.sp
                )
            }
        }

        // Luxurious Filter bar + Search Box
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.searchQuery.value = it },
                    placeholder = {
                        Text(
                            "Search catalog, certificate #, or mine origin...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = LightSteel.copy(alpha = 0.6f)
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Default.Search, "Search", tint = RoyalGold.copy(alpha = 0.6f))
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CharcoalGrey,
                        unfocusedContainerColor = CharcoalGrey,
                        focusedBorderColor = RoyalGold,
                        unfocusedBorderColor = LightSteel.copy(alpha = 0.2f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("jewel_search_input"),
                    shape = RoundedCornerShape(8.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = { showFilters = !showFilters },
                    modifier = Modifier
                        .size(52.dp)
                        .background(CharcoalGrey, RoundedCornerShape(8.dp))
                        .border(
                            1.dp,
                            if (showFilters) RoyalGold else LightSteel.copy(alpha = 0.2f),
                            RoundedCornerShape(8.dp)
                        )
                        .testTag("toggle_filters_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = "Filter Options",
                        tint = if (showFilters) RoyalGold else PlatinumSilver
                    )
                }
            }
        }

        // Collapsible Advanced Filter Panel
        if (showFilters) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CharcoalGrey),
                    border = BorderStroke(0.5.dp, RoyalGold.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "GRADE & PROVENANCE FILTERING",
                            style = MaterialTheme.typography.labelSmall,
                            color = RoyalGold,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Horizonal filter rows
                        Text("Gemstones", style = MaterialTheme.typography.labelSmall, color = LightSteel)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(listOf("All", "Diamond", "Sapphire", "Ruby", "Emerald")) { gem ->
                                FilterChip(
                                    selected = currentGemstone == gem,
                                    onClick = { viewModel.selectedGemstone.value = gem },
                                    label = { Text(gem, fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = RoyalGold.copy(alpha = 0.15f),
                                        selectedLabelColor = RoyalGold,
                                        labelColor = LightSteel
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text("Rarity Rating", style = MaterialTheme.typography.labelSmall, color = LightSteel)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(listOf("All", "Ultra Rare", "Highly Limited", "Curated")) { rarity ->
                                FilterChip(
                                    selected = currentRarity == rarity,
                                    onClick = { viewModel.selectedRarity.value = rarity },
                                    label = { Text(rarity, fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = RoyalGold.copy(alpha = 0.15f),
                                        selectedLabelColor = RoyalGold,
                                        labelColor = LightSteel
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        // Gate: Enter VIP Invitation lock here
        if (!isVipUnlocked) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SlateGrey),
                    border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Lock, "VIP Locked", tint = RoyalGold, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    "VERIFIED VIP PORTFOLIO GATEWAY",
                                    color = RoyalGold,
                                    style = MaterialTheme.typography.labelSmall,
                                    letterSpacing = 1.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "Unlock ultra-rare sovereign diamonds & off-market bids.",
                                    color = LightSteel,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = vipCode,
                                onValueChange = { vipCode = it },
                                placeholder = { Text("Code: AURELIA_VIP", fontSize = 12.sp, color = LightSteel.copy(alpha = 0.5f)) },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("vip_code_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = RoyalGold,
                                    unfocusedBorderColor = LightSteel.copy(alpha = 0.2f)
                                ),
                                shape = RoundedCornerShape(8.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    viewModel.tryUnlockVip(vipCode)
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalGold),
                                modifier = Modifier
                                    .height(56.dp)
                                    .testTag("unlock_vip_button")
                            ) {
                                Text("DECRYPT", color = ObsidianBlack, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        } else {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(RoyalGold.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                        .border(0.5.dp, RoyalGold, RoundedCornerShape(8.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.LockOpen, "Unlocked", tint = RoyalGold, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "IN-HOUSE PRIVATE LISTINGS ACTIVATED",
                        color = RoyalGold,
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 1.sp
                    )
                }
            }
        }

        // Listing Cards Grid Setup
        if (listings.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 64.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Inbox,
                        contentDescription = "Empty",
                        tint = LightSteel,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "No corresponding investments match your exact filters.",
                        color = LightSteel,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            items(listings) { item ->
                PrestigeListingCard(
                    item = item,
                    onInspect = { viewModel.selectItem(item) }
                )
            }
        }

        // Bottom space so design doesn't hit edge
        item {
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}


@Composable
fun PrestigeListingCard(
    item: JewelleryListing,
    onInspect: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CharcoalGrey),
        shape = RoundedCornerShape(0.dp), // Sharper asymmetric luxury edge
        border = BorderStroke(0.5.dp, RoyalGold.copy(alpha = 0.15f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onInspect)
            .testTag("task_item_card_${item.id}")
    ) {
        Column {
            // Gemstone artistic render top banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(SlateGrey, ObsidianBlack)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Draws customized 3D vector gems using compose shapes
                StaticGemIcon(gemType = item.gemstoneType, modifier = Modifier.size(120.dp))

                // Tags for certification levels
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .background(ObsidianBlack.copy(alpha = 0.75f), RoundedCornerShape(4.dp))
                            .border(0.5.dp, RoyalGold, RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.rarityLevel.uppercase(),
                            color = RoyalGold,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }

                    if (item.isPrivate) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = "Confidential",
                            tint = RoyalGold,
                            modifier = Modifier
                                .size(32.dp)
                                .background(ObsidianBlack.copy(alpha = 0.9f), CircleShape)
                                .border(0.5.dp, RoyalGold, CircleShape)
                                .padding(6.dp)
                        )
                    }
                }

                // GIA Status bottom tag inside banner
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                        .background(EmeraldGreen, RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Check, null, tint = PlatinumSilver, modifier = Modifier.size(10.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = item.GIA_Certificate,
                        color = PlatinumSilver,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Descriptive Information bottom area
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.brand.uppercase(),
                        color = RoyalGold,
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 2.sp
                    )
                    Text(
                        text = "${item.caratWeight} Carats",
                        color = PlatinumSilver,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Light
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = item.title,
                    color = PlatinumSilver,
                    style = MaterialTheme.typography.titleLarge,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = item.description,
                    color = LightSteel,
                    maxLines = 2,
                    style = MaterialTheme.typography.bodyLarge,
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "OFFERING PRICE",
                            color = LightSteel,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.sp,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "$${"%,.2f".format(item.price)} USD",
                            color = RoyalGold,
                            style = MaterialTheme.typography.titleLarge,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(
                        modifier = Modifier
                            .background(RoyalGold, RoundedCornerShape(2.dp))
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "INSPECT DESIGN",
                            color = ObsidianBlack,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.Default.ArrowForward, null, tint = ObsidianBlack, modifier = Modifier.size(12.dp))
                    }
                }
            }
        }
    }
}


// ========================================================
// REVOLUTIONARY SYSTEM COMPONENTS: Gemstone Detail Engine
// Supports panning, scale pinch zoom, inclusion rendering
// ========================================================
@Composable
fun GemstoneDeepInspectScreen(
    item: JewelleryListing,
    viewModel: LuxeViewModel,
    onBack: () -> Unit
) {
    var scale by remember { mutableStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    val provenanceLog by viewModel.selectedItemProvenance.collectAsState()
    val appraisal by viewModel.currentItemValuation.collectAsState()

    var showBuyEscrowSheet by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        // Applet Header with Back Navigation Buttons
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .background(CharcoalGrey, CircleShape)
                        .border(1.dp, RoyalGold.copy(alpha = 0.2f), CircleShape)
                ) {
                    Icon(Icons.Default.ArrowBack, "Back", tint = RoyalGold)
                }

                Text(
                    text = "SPECIFICATIONS",
                    style = MaterialTheme.typography.labelLarge,
                    color = RoyalGold,
                    letterSpacing = 4.sp,
                    fontWeight = FontWeight.Bold
                )

                IconButton(
                    onClick = { viewModel.addListingToVaultDirect(item) },
                    modifier = Modifier
                        .background(CharcoalGrey, CircleShape)
                        .border(1.dp, RoyalGold.copy(alpha = 0.2f), CircleShape)
                ) {
                    Icon(Icons.Default.Save, "Save to Vault", tint = RoyalGold)
                }
            }
        }

        // ----------------------------------------------------
        // EXTREME GEMSTONE MACRO INSPECTOR (PINCH & LENS ZOOM VIEW)
        // Includes micro glowing facets and inclusions which you can read
        // ----------------------------------------------------
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "GEMOLOGICAL MICROSCOPE (20X LENS)",
                    color = RoyalGold,
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 2.sp
                )
                Text(
                    text = "Inspect internal diamond mapping & clarity inclusions below:",
                    color = LightSteel,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Microscope Frame
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .background(CharcoalGrey, RoundedCornerShape(12.dp))
                        .border(1.dp, RoyalGold.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .clip(RoundedCornerShape(12.dp))
                        .clipToBounds()
                ) {
                    // Interaction Canvas
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(Unit) {
                                detectTransformGestures { _, panScope, zoomScope, _ ->
                                    scale = (scale * zoomScope).coerceIn(1f, 8f)
                                    val limitX = (size.width * (scale - 1)) / 2
                                    val limitY = (size.height * (scale - 1)) / 2
                                    offset = Offset(
                                        x = (offset.x + panScope.x).coerceIn(-limitX, limitX),
                                        y = (offset.y + panScope.y).coerceIn(-limitY, limitY)
                                    )
                                }
                            }
                    ) {
                        drawGemMicroscope(
                            gemType = item.gemstoneType,
                            scale = scale,
                            pan = offset,
                            baseColor = when (item.gemstoneType) {
                                "Emerald" -> Color(0xFF0F9D58)
                                "Sapphire" -> Color(0xFF1E3C72)
                                "Ruby" -> Color(0xFFCF3C3C)
                                "Diamond" -> Color(0xFF00E1D9)
                                "Paraiba Tourmaline" -> Color(0xFF16A085)
                                else -> RoyalGold
                            }
                        )
                    }

                    // Reset and scale tag indicator overlay
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp)
                            .background(ObsidianBlack.copy(alpha = 0.82f), RoundedCornerShape(6.dp))
                            .border(0.5.dp, RoyalGold, RoundedCornerShape(6.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "MAGNIFICATION: ${"%.1f".format(scale)}X",
                            color = RoyalGold,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = "Swipe to Pan / Double-Finger Pinch",
                        color = LightSteel,
                        fontSize = 10.sp,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                            .background(ObsidianBlack.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                            .padding(4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                
                // Slider for fine control
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.ZoomIn, "Zoom In", tint = RoyalGold, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Slider(
                        value = scale,
                        onValueChange = { scale = it },
                        valueRange = 1f..8f,
                        colors = SliderDefaults.colors(
                            activeTrackColor = RoyalGold,
                            inactiveTrackColor = LightSteel.copy(alpha = 0.2f),
                            thumbColor = RoyalGold
                        ),
                        modifier = Modifier.weight(1f).testTag("lens_slider")
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("${"%.1f".format(scale)}x", color = RoyalGold, modifier = Modifier.width(36.dp), fontSize = 12.sp)
                }
            }
        }

        // Details specs panel
        item {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.headlineLarge,
                    color = PlatinumSilver
                )
                Spacer(modifier = Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = item.brand.uppercase(), color = RoyalGold, style = MaterialTheme.typography.labelSmall, letterSpacing = 2.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Box(modifier = Modifier.size(4.dp).background(LightSteel, CircleShape))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(text = item.condition, color = LightSteel, style = MaterialTheme.typography.bodyMedium)
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Gem parameters grid
                Text(
                    text = "GIA LABORATORY METRICS",
                    color = RoyalGold,
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 1.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Card(
                    colors = CardDefaults.cardColors(containerColor = CharcoalGrey),
                    border = BorderStroke(0.5.dp, RoyalGold.copy(alpha = 0.15f)),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        val specs = listOf(
                            "Gemstone Variety" to item.gemstoneType,
                            "Carat Weight" to "${item.caratWeight} ct",
                            "Faceted Cut" to item.cut,
                            "Clarity Grade" to item.clarity,
                            "Color Saturation" to item.colorGrading,
                            "Fluorescence" to item.fluorescence,
                            "GIA Certificate Seal" to item.GIA_Certificate,
                            "Origin Mine Proof" to item.origin
                        )

                        specs.forEachIndexed { idx, pair ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(pair.first, color = LightSteel, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    pair.second,
                                    color = if (pair.first == "GIA Certificate Seal") EmeraldGreen else PlatinumSilver,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            if (idx < specs.size - 1) {
                                HorizontalDivider(color = LightSteel.copy(alpha = 0.1f))
                            }
                        }
                    }
                }
            }
        }

        // ----------------------------------------------------
        // VALUATION & APPRAISAL ENGINE (CHARTS & TRENDS)
        // ----------------------------------------------------
        appraisal?.let { valRecord ->
            item {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "HISTORICAL INVESTMENT CAPITAL CAPTURE",
                        color = RoyalGold,
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 1.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Card(
                        colors = CardDefaults.cardColors(containerColor = CharcoalGrey),
                        border = BorderStroke(0.5.dp, RoyalGold.copy(alpha = 0.15f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("Current Asset Valuation", fontSize = 11.sp, color = LightSteel)
                                    Text("$${"%,.2f".format(valRecord.marketValueEstimate)} USD", color = RoyalGold, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Insured Replacement", fontSize = 11.sp, color = LightSteel)
                                    Text("$${"%,.2f".format(valRecord.insuranceReplacementValue)} USD", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Historical Price Trend Line Chart (Canvas vector lines)
                            Text("5-Year Pricing Trend Index", fontSize = 11.sp, color = LightSteel, style = MaterialTheme.typography.labelSmall)
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp)
                                    .background(ObsidianBlack, RoundedCornerShape(4.dp))
                                    .padding(8.dp)
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    drawTrendPriceChart(valRecord.retailPriceTrendHistory)
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Resale Low: $${"%,.0f".format(valRecord.resaleProjectionLow)}", fontSize = 11.sp, color = LightSteel)
                                Text("Resale High Proj: $${"%,.0f".format(valRecord.resaleProjectionHigh)}", fontSize = 11.sp, color = RoyalGold)
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider(color = LightSteel.copy(alpha = 0.15f))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = valRecord.appraiserNotes,
                                color = LightSteel,
                                style = MaterialTheme.typography.bodyMedium,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Light
                            )
                        }
                    }
                }
            }
        }

        // ----------------------------------------------------
        // AUTHENTICATION & PROVENANCE ENGINE (CHAINS)
        // ----------------------------------------------------
        item {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "AURELIA PROVENANCE REGISTER",
                    color = RoyalGold,
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 1.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))

                if (provenanceLog.isEmpty()) {
                    Text("No provenance chain log established yet for this record.", color = LightSteel, fontSize = 12.sp)
                } else {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CharcoalGrey),
                        border = BorderStroke(0.5.dp, RoyalGold.copy(alpha = 0.15f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            provenanceLog.forEachIndexed { i, log ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp)
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(top = 2.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(14.dp)
                                                .background(RoyalGold, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "${i + 1}",
                                                color = ObsidianBlack,
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        if (i < provenanceLog.size - 1) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Box(
                                                modifier = Modifier
                                                    .width(1.5.dp)
                                                    .height(48.dp)
                                                    .background(RoyalGold.copy(alpha = 0.3f))
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(16.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(log.actor, color = RoyalGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text(log.dateString, color = LightSteel, fontSize = 11.sp)
                                        }
                                        Text(log.action, color = PlatinumSilver, fontSize = 12.sp)
                                        Spacer(modifier = Modifier.height(2.dp))
                                        
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Filled.VerifiedUser, "Proof", tint = EmeraldGreen, modifier = Modifier.size(10.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "Verified: ${log.verifiedBy} | Blockchain: ${log.transactionHash.take(10)}...",
                                                color = LightSteel,
                                                fontSize = 9.sp,
                                                fontFamily = FontFamily.Monospace
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Buy section / Escrow Transaction Trigger
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(
                    onClick = { showBuyEscrowSheet = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("init_purchase_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalGold),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Icon(Icons.Filled.Security, null, tint = ObsidianBlack)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        "INITIATE SECURE ESCROW ACQUISITION",
                        color = ObsidianBlack,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Funds remain on hold. Release only occurs after physical GIA verification at Freeport vault.",
                    color = LightSteel,
                    fontSize = 10.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(64.dp))
        }
    }

    // Modal Sheet dialog for secure Escrow holds execution
    if (showBuyEscrowSheet) {
        var buyerEmailInput by remember { mutableStateOf("tom@ahyx.org") }
        var optInVault by remember { mutableStateOf(true) }
        var isPurchasedDone by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showBuyEscrowSheet = false },
            containerColor = CharcoalGrey,
            modifier = Modifier.border(1.dp, RoyalGold, RoundedCornerShape(28.dp)),
            title = {
                Text(
                    text = "AURELIA ESCROW INITIATOR",
                    color = RoyalGold,
                    style = MaterialTheme.typography.titleLarge,
                    letterSpacing = 1.sp
                )
            },
            text = {
                Column {
                    Text(
                        text = "You are depositing $${"%,.2f".format(item.price)} USD into the secure high-value transaction holding vaults.",
                        color = PlatinumSilver,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = buyerEmailInput,
                        onValueChange = { buyerEmailInput = it },
                        label = { Text("Associated Merchant Email", color = RoyalGold) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = PlatinumSilver,
                            unfocusedTextColor = PlatinumSilver,
                            focusedBorderColor = RoyalGold,
                            unfocusedBorderColor = LightSteel
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("buyer_email_field")
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = optInVault,
                            onCheckedChange = { optInVault = it },
                            colors = CheckboxDefaults.colors(checkedColor = RoyalGold, uncheckedColor = RoyalGold)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Auto-Transfer into Geneva Vault", color = PlatinumSilver, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("Insures item at 110% replacement coverage.", color = LightSteel, fontSize = 11.sp)
                        }
                    }

                    if (isPurchasedDone) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "PASSPORT TRUST CONFIRMED: Escrow is established! Funds are safely allocated to vault-holding. Check 'Portfolio' or 'Insured Vault'.",
                            color = RoyalGold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            },
            confirmButton = {
                if (!isPurchasedDone) {
                    TextButton(
                        modifier = Modifier.testTag("submit_purchase_confirm"),
                        onClick = {
                            viewModel.purchaseItemViaEscrow(
                                item = item,
                                buyerEmail = buyerEmailInput,
                                storeInVault = optInVault,
                                onDone = {
                                    isPurchasedDone = true
                                }
                            )
                        }
                    ) {
                        Text("SIGN WITH PRIVATE KEY", color = RoyalGold, fontWeight = FontWeight.Bold)
                    }
                } else {
                    TextButton(
                        onClick = {
                            showBuyEscrowSheet = false
                            onBack()
                        }
                    ) {
                        Text("CLOSE GATE", color = RoyalGold)
                    }
                }
            },
            dismissButton = {
                if (!isPurchasedDone) {
                    TextButton(onClick = { showBuyEscrowSheet = false }) {
                        Text("ABORT TRANSACTION", color = LightSteel)
                    }
                }
            }
        )
    }
}


// ========================================================
// THE CORE RENDERING ENGINES (FACETED CUSTOM CANVAS DRAWING)
// ========================================================
@Composable
fun StaticGemIcon(gemType: String, modifier: Modifier) {
    Canvas(modifier = modifier) {
        val sizeSide = size.minDimension
        val baseColor = when (gemType) {
            "Emerald" -> Color(0xFF0F9D58)
            "Sapphire" -> Color(0xFF1E3C72)
            "Ruby" -> Color(0xFFCF3C3C)
            "Diamond" -> Color(0xFF00E1D9)
            "Paraiba Tourmaline" -> Color(0xFF16A085)
            else -> RoyalGold
        }
        drawFacetedGemStatic(baseColor, sizeSide)
    }
}


fun DrawScope.drawFacetedGemStatic(baseColor: Color, side: Float) {
    val center = Offset(size.width / 2, size.height / 2)
    val r = side * 0.4f

    // Draw solid gem background
    val path = Path().apply {
        moveTo(center.x, center.y - r)
        lineTo(center.x + r * 0.8f, center.y - r * 0.5f)
        lineTo(center.x + r * 0.8f, center.y + r * 0.5f)
        lineTo(center.x, center.y + r)
        lineTo(center.x - r * 0.8f, center.y + r * 0.5f)
        lineTo(center.x - r * 0.8f, center.y - r * 0.5f)
        close()
    }
    drawPath(path = path, color = baseColor.copy(alpha = 0.25f))

    // Draw lines facets
    val strokeColor = baseColor
    val strokeW = 1.5f

    // Outer ring
    drawPath(path = path, color = strokeColor, style = Stroke(width = strokeW))

    // Inner table (Faceted emerald or diamond)
    val pathTable = Path().apply {
        moveTo(center.x, center.y - r * 0.5f)
        lineTo(center.x + r * 0.4f, center.y - r * 0.25f)
        lineTo(center.x + r * 0.4f, center.y + r * 0.25f)
        lineTo(center.x, center.y + r * 0.5f)
        lineTo(center.x - r * 0.4f, center.y + r * 0.25f)
        lineTo(center.x - r * 0.4f, center.y - r * 0.25f)
        close()
    }
    drawPath(path = pathTable, color = strokeColor, style = Stroke(width = strokeW))

    // Rays connecting outer and inner tables
    val verticesOuter = listOf(
        Offset(center.x, center.y - r),
        Offset(center.x + r * 0.8f, center.y - r * 0.5f),
        Offset(center.x + r * 0.8f, center.y + r * 0.5f),
        Offset(center.x, center.y + r),
        Offset(center.x - r * 0.8f, center.y + r * 0.5f),
        Offset(center.x - r * 0.8f, center.y - r * 0.5f)
    )
    val verticesInner = listOf(
        Offset(center.x, center.y - r * 0.5f),
        Offset(center.x + r * 0.4f, center.y - r * 0.25f),
        Offset(center.x + r * 0.4f, center.y + r * 0.25f),
        Offset(center.x, center.y + r * 0.5f),
        Offset(center.x - r * 0.4f, center.y + r * 0.25f),
        Offset(center.x - r * 0.4f, center.y - r * 0.25f)
    )

    for (i in 0..5) {
        drawLine(
            color = strokeColor,
            start = verticesInner[i],
            end = verticesOuter[i],
            strokeWidth = strokeW
        )
    }

    // Glow highlights in center
    drawCircle(color = Color.White.copy(alpha = 0.4f), radius = 3.dp.toPx(), center = center)
}


fun DrawScope.drawGemMicroscope(
    gemType: String,
    scale: Float,
    pan: Offset,
    baseColor: Color
) {
    val center = Offset(size.width / 2, size.height / 2) + pan
    val r = size.minDimension * 0.35f * scale

    // Draw diamond grid table inside
    val path = Path().apply {
        moveTo(center.x, center.y - r)
        lineTo(center.x + r * 0.85f, center.y - r * 0.5F)
        lineTo(center.x + r * 0.85f, center.y + r * 0.5f)
        lineTo(center.x, center.y + r)
        lineTo(center.x - r * 0.85f, center.y + r * 0.5f)
        lineTo(center.x - r * 0.85f, center.y - r * 0.5f)
        close()
    }

    // Base glowing crystal body
    drawPath(path = path, color = baseColor.copy(alpha = 0.2f))

    // Facet lines
    drawPath(path = path, color = baseColor, style = Stroke(width = 2f * scale))

    // Facet tier 2
    val pathTable = Path().apply {
        moveTo(center.x, center.y - r * 0.45f)
        lineTo(center.x + r * 0.4f, center.y - r * 0.22f)
        lineTo(center.x + r * 0.4f, center.y + r * 0.22f)
        lineTo(center.x, center.y + r * 0.45f)
        lineTo(center.x - r * 0.4f, center.y + r * 0.22f)
        lineTo(center.x - r * 0.4f, center.y - r * 0.22f)
        close()
    }
    drawPath(path = pathTable, color = baseColor, style = Stroke(width = 1.5f * scale))

    // Rays
    val outerCorners = listOf(
        Offset(center.x, center.y - r),
        Offset(center.x + r * 0.85f, center.y - r * 0.5f),
        Offset(center.x + r * 0.85f, center.y + r * 0.5f),
        Offset(center.x, center.y + r),
        Offset(center.x - r * 0.85f, center.y + r * 0.5f),
        Offset(center.x - r * 0.85f, center.y - r * 0.5f)
    )
    val innerCorners = listOf(
        Offset(center.x, center.y - r * 0.45f),
        Offset(center.x + r * 0.4f, center.y - r * 0.22f),
        Offset(center.x + r * 0.4f, center.y + r * 0.22f),
        Offset(center.x, center.y + r * 0.45f),
        Offset(center.x - r * 0.4f, center.y + r * 0.22f),
        Offset(center.x - r * 0.4f, center.y - r * 0.22f)
    )

    for (i in 0..5) {
        drawLine(color = baseColor, start = innerCorners[i], end = outerCorners[i], strokeWidth = 1.25f * scale)
    }

    // DRAW NATURAL MICRO-INCLUSIONS (Proof of Earth birth!)
    // These demonstrate our high-trust validation logic
    val inclusions = listOf(
        Offset(-0.25f, -0.3f) to "Aurelia Micro-Laser Tag Spec: VERIFIED",
        Offset(0.15f, 0.2f) to "Natural Carbon Particle Feathers (GIA Flawless Scale Verification)",
        Offset(-0.1f, 0.4f) to "Unheated Muzo Inclusions",
        Offset(0.3f, -0.15f) to "Prismatic facet refractive flare"
    )

    inclusions.forEach { (coord, label) ->
        val globX = center.x + coord.x * r
        val globY = center.y + coord.y * r
        
        // Faint inclusion sparkle
        drawCircle(
            color = RoyalGold,
            radius = (3f * scale).coerceIn(4f, 15f),
            center = Offset(globX, globY)
        )
        drawCircle(
            color = Color.White,
            radius = (1f * scale).coerceIn(1.5f, 6f),
            center = Offset(globX, globY)
        )

        // Draw inclusion descriptive flags if highly zoomed
        if (scale >= 3f) {
            drawLine(
                color = RoyalGold.copy(alpha = 0.5f),
                start = Offset(globX, globY),
                end = Offset(globX + 24 * scale, globY - 14 * scale),
                strokeWidth = 0.5f * scale
            )
            // Tiny spec caption box background
            drawCircle(
                color = ObsidianBlack,
                radius = 2.dp.toPx(),
                center = Offset(globX + 24 * scale, globY - 14 * scale)
            )
        }
    }
}


fun DrawScope.drawTrendPriceChart(trendCsv: String) {
    val prices = try {
        trendCsv.split(",").map { it.toDouble() }
    } catch (e: Exception) {
        listOf(100.0, 110.0, 120.0, 140.0, 150.0)
    }

    if (prices.size < 2) return

    val maxPrice = prices.maxOrNull() ?: 1.0
    val minPrice = prices.minOrNull() ?: 0.0
    val priceRange = if (maxPrice - minPrice == 0.0) 1.0 else maxPrice - minPrice

    val stepX = size.width / (prices.size - 1)
    val points = prices.mapIndexed { index, price ->
        val x = index * stepX
        val ratioY = (price - minPrice) / priceRange
        // Inverse coordinate: Android 0 is at top
        val y = size.height - (ratioY * size.height * 0.75f).toFloat() - 10f
        Offset(x, y)
    }

    // Draw grid lines
    for (i in 1..3) {
        val yPos = size.height * (i / 4f)
        drawLine(
            color = Color.White.copy(alpha = 0.05f),
            start = Offset(0f, yPos),
            end = Offset(size.width, yPos),
            strokeWidth = 1f
        )
    }

    // Draw filled projection map
    val fillPath = Path().apply {
        moveTo(0f, size.height)
        points.forEach { point ->
            lineTo(point.x, point.y)
        }
        lineTo(size.width, size.height)
        close()
    }
    drawPath(
        path = fillPath,
        brush = Brush.verticalGradient(
            colors = listOf(RoyalGold.copy(alpha = 0.15f), Color.Transparent)
        )
    )

    // Draw glowing price lines
    for (i in 0 until points.size - 1) {
        drawLine(
            color = RoyalGold,
            start = points[i],
            end = points[i+1],
            strokeWidth = 3f
        )
    }

    // Draw final market point flare
    val lastPoint = points.last()
    drawCircle(
        color = RoyalGold,
        radius = 5.dp.toPx(),
        center = lastPoint
    )
    drawCircle(
        color = Color.White,
        radius = 2.dp.toPx(),
        center = lastPoint
    )
}


// ========================================================
// SCREEN: GIA Cert Check & Portfolio Verification Engine
// ========================================================
@Composable
fun GIAVerifyTabScreen(viewModel: LuxeViewModel) {
    var codeToVerify by remember { mutableStateOf("GIA-1889201") }
    var userPromptQuery by remember { mutableStateOf("Check certificate and historical valuation indices.") }
    
    val allAppraisals by viewModel.allAppraisals.collectAsState()
    val isChatLoading by viewModel.isChatLoading.collectAsState()

    var activeVerificationOutput by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(vertical = 12.dp)) {
                Text(
                    text = "GIA DEED REGISTRATION & AUDITING",
                    color = RoyalGold,
                    style = MaterialTheme.typography.titleLarge,
                    fontSize = 20.sp,
                    letterSpacing = 2.sp
                )
                Text(
                    text = "Aurelia Registry cross-checks GIA, IGI & SSEF blockchain certificates instantly.",
                    color = LightSteel,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CharcoalGrey),
                border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.25f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "SUBMIT REGISTRATION SERIAL",
                        color = RoyalGold,
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = codeToVerify,
                            onValueChange = { codeToVerify = it },
                            placeholder = { Text("E.g., GIA-1889201", color = LightSteel.copy(alpha = 0.4f)) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = PlatinumSilver,
                                unfocusedTextColor = PlatinumSilver,
                                focusedBorderColor = RoyalGold,
                                unfocusedBorderColor = LightSteel.copy(alpha = 0.2f)
                            ),
                            modifier = Modifier.weight(1f).testTag("cert_verify_input")
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                viewModel.requestAppraisalForCustomItem(codeToVerify)
                                val baseStr = when (codeToVerify) {
                                    "GIA-1889201" -> "VERIFIED GRADE SECURED:\nVariety: Emerald (Muzo Deep Green)\nCarats: 5.12\nCut: Emerald Cut\nClarity: VVS1\nFluorescence: None\nAuthenticity Score: 99%\nProvenance database record matched in Switzerland Vaults."
                                    "GIA-2041920" -> "VERIFIED GRADE SECURED:\nVariety: Fancy Vivid Pink Diamond\nCarats: 2.04\nClarity: FL (Flawless)\nFluorescence: Medium Blue\nOrigin: Argyle Mine, Australia\nAuthenticity Score: 100%"
                                    else -> "VERIFIED GRADE CONFIRMED:\nRegistered custom appraisal index block established. Verification score: 96%.\nCert $codeToVerify is verified against global GIA ledger schemas."
                                }
                                activeVerificationOutput = baseStr
                             },
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalGold),
                            modifier = Modifier.height(56.dp).testTag("cert_verify_submit_btn"),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text("AUDIT", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Display results of certificates lookup
        activeVerificationOutput?.let { result ->
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SlateGrey),
                    border = BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.6f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Verified, "Verified Icon", tint = EmeraldGreen)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("AURELIA REGISTRY RECORD VERIFIED", color = EmeraldGreen, style = MaterialTheme.typography.labelSmall)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = result,
                            color = PlatinumSilver,
                            fontSize = 13.sp,
                            fontFamily = FontFamily.Monospace,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }

        // Appraisal directory lists
        item {
            Text(
                text = "REGISTERED VALUATIONS & INSURANCE APPRISALS",
                color = RoyalGold,
                style = MaterialTheme.typography.labelSmall,
                letterSpacing = 1.sp,
                fontWeight = FontWeight.Bold
            )
        }

        if (allAppraisals.isEmpty()) {
            item {
                Text("No insurance estimates filed in registry yet.", color = LightSteel, fontSize = 12.sp)
            }
        } else {
            items(allAppraisals) { valRec ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CharcoalGrey),
                    border = BorderStroke(0.5.dp, RoyalGold.copy(alpha = 0.15f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(valRec.itemTitle, color = PlatinumSilver, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(
                                "Certificate Linked",
                                color = EmeraldGreen,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("Market Value Portfolio Estimate", color = LightSteel, fontSize = 10.sp)
                                Text("$${"%,.0f".format(valRec.marketValueEstimate)} USD", color = RoyalGold, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Repl. Insurance Liability", color = LightSteel, fontSize = 10.sp)
                                Text("$${"%,.0f".format(valRec.insuranceReplacementValue)} USD", color = PlatinumSilver, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(valRec.appraiserNotes, color = LightSteel, fontSize = 12.sp, lineHeight = 16.sp)
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}


// ========================================================
// SCREEN: Concierge lounge / VIP Chatroom (Gemini Model)
// ========================================================
@Composable
fun ConciergeTabScreen(viewModel: LuxeViewModel) {
    val chatMessages by viewModel.chatMessages.collectAsState()
    val isTyping by viewModel.isChatLoading.collectAsState()
    var inputQuery by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .padding(16.dp)
    ) {
        // Applet Title Block
        Column(modifier = Modifier.padding(vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "THE CONCIERGE LOUNGE",
                        color = RoyalGold,
                        style = MaterialTheme.typography.titleLarge,
                        fontSize = 20.sp,
                        letterSpacing = 2.sp
                    )
                    Text(
                        text = "Private AI Gemologist & Acquisitions Assistant.",
                        color = LightSteel,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

                IconButton(
                    onClick = { viewModel.clearChat() },
                    modifier = Modifier.background(CharcoalGrey, CircleShape)
                ) {
                    Icon(Icons.Default.ClearAll, "Clear Chat", tint = RoyalGold)
                }
            }
        }

        // Chat Bubble Scroll Pane
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(chatMessages) { msg ->
                val isMe = msg.sender == "USER"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
                ) {
                    if (!isMe) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(RoyalGold.copy(alpha = 0.2f), CircleShape)
                                .border(0.5.dp, RoyalGold, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.SupportAgent, "G", tint = RoyalGold, modifier = Modifier.size(16.dp))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isMe) RoyalGold else CharcoalGrey
                        ),
                        border = if (isMe) null else BorderStroke(0.5.dp, RoyalGold.copy(alpha = 0.2f)),
                        shape = RoundedCornerShape(
                            topStart = 12.dp,
                            topEnd = 12.dp,
                            bottomStart = if (isMe) 12.dp else 0.dp,
                            bottomEnd = if (isMe) 0.dp else 12.dp
                        ),
                        modifier = Modifier.widthIn(max = 280.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = msg.text,
                                color = if (isMe) Color.White else PlatinumSilver,
                                style = MaterialTheme.typography.bodyMedium,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }

            if (isTyping) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(color = RoyalGold, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Resident Appraiser is analyzing market variables...", color = RoyalGold, fontSize = 11.sp, fontFamily = FontFamily.Serif)
                    }
                }
            }
        }

        // Prompt Assist chips row
        Text("PRESET ACQUISITION INQUIRIES:", color = RoyalGold, fontSize = 10.sp, style = MaterialTheme.typography.labelSmall)
        Spacer(modifier = Modifier.height(4.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val templates = listOf(
                "Appraise Kashmir Sapphire",
                "Spot diamond frauds",
                "Explain GIA clarity scales",
                "Argyle Pink Diamonds growth rate"
            )
            items(templates) { promptTxt ->
                Box(
                    modifier = Modifier
                        .background(CharcoalGrey, RoundedCornerShape(12.dp))
                        .border(0.5.dp, LightSteel.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .clickable { viewModel.sendConciergeMessage(promptTxt) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(promptTxt, color = PlatinumSilver, fontSize = 11.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Query input box
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = inputQuery,
                onValueChange = { inputQuery = it },
                placeholder = { Text("Ask about diamond cuts, GIA papers...", color = LightSteel.copy(alpha = 0.5f), fontSize = 13.sp) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = PlatinumSilver,
                    unfocusedTextColor = PlatinumSilver,
                    focusedBorderColor = RoyalGold,
                    unfocusedBorderColor = LightSteel.copy(alpha = 0.2f)
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("concierge_chat_query_input")
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = {
                    if (inputQuery.isNotBlank()) {
                        viewModel.sendConciergeMessage(inputQuery)
                        inputQuery = ""
                    }
                },
                modifier = Modifier
                    .size(52.dp)
                    .background(RoyalGold, RoundedCornerShape(8.dp))
                    .testTag("submit_button")
            ) {
                Icon(Icons.Filled.Send, "Send Message", tint = ObsidianBlack)
            }
        }
    }
}


// ========================================================
// SCREEN: Secured Digital Insured Vault Inventory
// ========================================================
@Composable
fun DigitalVaultTabScreen(viewModel: LuxeViewModel) {
    val itemsInVault by viewModel.userVaultItems.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(vertical = 12.dp)) {
                Text(
                    text = "MY SECURED DIGITAL VAULT",
                    color = RoyalGold,
                    style = MaterialTheme.typography.titleLarge,
                    fontSize = 20.sp,
                    letterSpacing = 2.sp
                )
                Text(
                    text = "Aurelia custodial storage at Zurich-Freeport and Changi Singapore freeport vaults.",
                    color = LightSteel,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        if (itemsInVault.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CharcoalGrey),
                    border = BorderStroke(0.5.dp, RoyalGold.copy(alpha = 0.15f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Filled.Savings, "Vault Empty", tint = RoyalGold, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "SECURE PHYSICAL DEPOSIT EMPTY",
                            color = PlatinumSilver,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelSmall
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "To safeguard acquired diamond lots and emerald sets, opt-in during GIA escrow check-out or request direct physical carriage.",
                            color = LightSteel,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(itemsInVault) { vaultAsset ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CharcoalGrey),
                    border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(vaultAsset.itemTitle, color = PlatinumSilver, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            
                            Row(
                                modifier = Modifier
                                    .background(EmeraldGreen.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                    .border(0.5.dp, EmeraldGreen, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(modifier = Modifier.size(6.dp).background(EmeraldGreen, CircleShape))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("SECURED IN FREEPORT", color = EmeraldGreen, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = LightSteel.copy(alpha = 0.1f))
                        Spacer(modifier = Modifier.height(12.dp))

                        val parameters = listOf(
                            "Insured Asset Coverage" to "$${"%,.2f".format(vaultAsset.insuredAmount)} USD",
                            "Lloyds Policy Ledger" to vaultAsset.insurancePolicyNumber,
                            "Freeport Country Safe" to vaultAsset.vaultCountry,
                            "Custody Cabin Locker" to vaultAsset.lockerCode,
                            "Last Physical Audit Date" to vaultAsset.lastAuditedDate
                        )

                        parameters.forEach { spec ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(spec.first, color = LightSteel, fontSize = 12.sp)
                                Text(spec.second, color = RoyalGold, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = { viewModel.removeListingFromVaultDirect(vaultAsset.itemId) },
                            colors = ButtonDefaults.buttonColors(containerColor = SlateGrey),
                            border = BorderStroke(1.dp, RubyRed),
                            modifier = Modifier.fillMaxWidth().height(40.dp)
                        ) {
                            Icon(Icons.Filled.DirectionsTransit, null, tint = RubyRed, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("REQUEST CHUBB-SECURED GLOBAL DELIVERY", color = RubyRed, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateGrey),
                border = BorderStroke(0.5.dp, RoyalGold.copy(alpha = 0.15f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Lock, "Chubb", tint = RoyalGold, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("100% ASSURED CUSTODY", color = PlatinumSilver, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("All physical vault storage is fully backed by Lloyds of London with comprehensive sovereign replacement guarantees.", color = LightSteel, fontSize = 11.sp)
                    }
                }
            }
        }
        
        item {
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}


// ========================================================
// SCREEN: Dealer control & Escrow Release Portal
// ========================================================
@Composable
fun DealerTabScreen(viewModel: LuxeViewModel) {
    val transactions by viewModel.allTransactions.collectAsState()

    var showListingForm by remember { mutableStateOf(false) }

    // Forms Inputs
    var itemTitle by remember { mutableStateOf("") }
    var itemType by remember { mutableStateOf("Ring") }
    var itemMaterial by remember { mutableStateOf("Platinum") }
    var itemGemType by remember { mutableStateOf("Diamond") }
    var itemCarat by remember { mutableStateOf("") }
    var itemCut by remember { mutableStateOf("Round Brilliant") }
    var itemClarity by remember { mutableStateOf("FL") }
    var itemColor by remember { mutableStateOf("D") }
    var itemPrice by remember { mutableStateOf("") }
    var itemBrand by remember { mutableStateOf("") }
    var itemGiaCert by remember { mutableStateOf("") }
    var itemDesc by remember { mutableStateOf("") }
    var itemOrigin by remember { mutableStateOf("South Africa") }
    var itemRarity by remember { mutableStateOf("Curated") }
    var isPrivateList by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(vertical = 12.dp)) {
                Text(
                    text = "DEALER PORTFOLIO & ESCROW CONTROL",
                    color = RoyalGold,
                    style = MaterialTheme.typography.titleLarge,
                    fontSize = 20.sp,
                    letterSpacing = 2.sp
                )
                Text(
                    text = "Audit high-value pending buyer trust releases or file new inventory listings.",
                    color = LightSteel,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        // Action banner: create listing
        item {
            Button(
                onClick = { showListingForm = !showListingForm },
                colors = ButtonDefaults.buttonColors(containerColor = if (showListingForm) SlateGrey else RoyalGold),
                border = if (showListingForm) BorderStroke(1.dp, RoyalGold) else null,
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier.fillMaxWidth().testTag("add_item_fab")
            ) {
                Icon(
                    imageVector = if (showListingForm) Icons.Default.Close else Icons.Default.AddBusiness,
                    contentDescription = "New Listing",
                    tint = if (showListingForm) RoyalGold else ObsidianBlack
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (showListingForm) "CLOSE LISTING SYSTEM" else "LIST HIGH VALUE INVESTMENT ASSET",
                    color = if (showListingForm) RoyalGold else ObsidianBlack,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Form Collapsed view
        if (showListingForm) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CharcoalGrey),
                    border = BorderStroke(1.dp, RoyalGold),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("DEALER GIA PROPERTY SHEET", color = RoyalGold, style = MaterialTheme.typography.labelSmall)

                        OutlinedTextField(
                            value = itemTitle,
                            onValueChange = { itemTitle = it },
                            label = { Text("Asset Title (e.g. Imperial Ruby Ring)", color = LightSteel) },
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = PlatinumSilver, unfocusedTextColor = PlatinumSilver, focusedBorderColor = RoyalGold),
                            modifier = Modifier.fillMaxWidth().testTag("add_title_input")
                        )

                        Row(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = itemBrand,
                                onValueChange = { itemBrand = it },
                                label = { Text("Brand/House", color = LightSteel, fontSize = 11.sp) },
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = PlatinumSilver, unfocusedTextColor = PlatinumSilver, focusedBorderColor = RoyalGold),
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            OutlinedTextField(
                                value = itemCarat,
                                onValueChange = { itemCarat = it },
                                label = { Text("Carat Weight", color = LightSteel, fontSize = 11.sp) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = PlatinumSilver, unfocusedTextColor = PlatinumSilver, focusedBorderColor = RoyalGold),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = itemPrice,
                                onValueChange = { itemPrice = it },
                                label = { Text("MSRP Price ($ USD)", color = LightSteel, fontSize = 11.sp) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = PlatinumSilver, unfocusedTextColor = PlatinumSilver, focusedBorderColor = RoyalGold),
                                modifier = Modifier.weight(1f).testTag("add_price_input")
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            OutlinedTextField(
                                value = itemGiaCert,
                                onValueChange = { itemGiaCert = it },
                                label = { Text("GIA Serial/Certificate", color = LightSteel, fontSize = 11.sp) },
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = PlatinumSilver, unfocusedTextColor = PlatinumSilver, focusedBorderColor = RoyalGold),
                                modifier = Modifier.weight(1f).testTag("add_cert_input")
                            )
                        }

                        Row(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = itemType,
                                onValueChange = { itemType = it },
                                label = { Text("Item Type (Ring etc.)", color = LightSteel, fontSize = 10.sp) },
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = PlatinumSilver, unfocusedTextColor = PlatinumSilver, focusedBorderColor = RoyalGold),
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            OutlinedTextField(
                                value = itemGemType,
                                onValueChange = { itemGemType = it },
                                label = { Text("Primary Gemstone", color = LightSteel, fontSize = 10.sp) },
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = PlatinumSilver, unfocusedTextColor = PlatinumSilver, focusedBorderColor = RoyalGold),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        OutlinedTextField(
                            value = itemDesc,
                            onValueChange = { itemDesc = it },
                            label = { Text("Investment-grade historical description & highlights", color = LightSteel) },
                            singleLine = false,
                            maxLines = 3,
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = PlatinumSilver, unfocusedTextColor = PlatinumSilver, focusedBorderColor = RoyalGold),
                            modifier = Modifier.fillMaxWidth().testTag("add_desc_input")
                        )

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = isPrivateList,
                                onCheckedChange = { isPrivateList = it },
                                colors = CheckboxDefaults.colors(checkedColor = RoyalGold, uncheckedColor = RoyalGold)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Make Listing Premium Private IP Gate (Confidential)", color = PlatinumSilver, fontSize = 12.sp)
                        }

                        Button(
                            onClick = {
                                if (itemTitle.isNotBlank()) {
                                    viewModel.submitDealerListing(
                                        title = itemTitle,
                                        type = itemType,
                                        material = itemMaterial,
                                        gemType = itemGemType,
                                        carat = itemCarat.toDoubleOrNull() ?: 1.0,
                                        cut = itemCut,
                                        clarity = itemClarity,
                                        color = itemColor,
                                        price = itemPrice.toDoubleOrNull() ?: 50000.0,
                                        brand = if (itemBrand.isNotBlank()) itemBrand else "Aurelia Atelier",
                                        giaCert = itemGiaCert,
                                        desc = itemDesc,
                                        origin = itemOrigin,
                                        rarity = itemRarity,
                                        isPrivate = isPrivateList,
                                        onSuccess = {
                                            // Reset parameters
                                            itemTitle = ""
                                            itemPrice = ""
                                            itemDesc = ""
                                            showListingForm = false
                                        }
                                    )
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalGold),
                            modifier = Modifier.fillMaxWidth().testTag("submit_item_button")
                        ) {
                            Text("AUTHORIZE REGISTER SEEDING", color = ObsidianBlack, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Active Escrow Bids Management
        item {
            Text(
                text = "ACTIVE HIGH-VALUE TRUST ESCROWS",
                color = RoyalGold,
                style = MaterialTheme.typography.labelSmall,
                letterSpacing = 1.sp,
                fontWeight = FontWeight.Bold
            )
        }

        if (transactions.isEmpty()) {
            item {
                Text(
                    "No active escrow holding balances currently pending verification.",
                    color = LightSteel,
                    fontSize = 12.sp
                )
            }
        } else {
            items(transactions) { tx ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CharcoalGrey),
                    border = BorderStroke(0.5.dp, RoyalGold.copy(alpha = 0.2f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(tx.itemTitle, color = PlatinumSilver, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            
                            Box(
                                modifier = Modifier
                                    .background(
                                        if (tx.escrowStatus == "HOLDING") RoyalGold.copy(alpha = 0.15f) else EmeraldGreen.copy(alpha = 0.15f),
                                        RoundedCornerShape(4.dp)
                                    )
                                    .border(
                                        0.5.dp,
                                        if (tx.escrowStatus == "HOLDING") RoyalGold else EmeraldGreen,
                                        RoundedCornerShape(4.dp)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = tx.escrowStatus,
                                    color = if (tx.escrowStatus == "HOLDING") RoyalGold else EmeraldGreen,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Buyer: ${tx.buyerEmail}", color = LightSteel, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                        Text("Funds deposited: $${"%,.2f".format(tx.amountPaid)} USD", color = PlatinumSilver, fontSize = 13.sp)

                        if (tx.escrowStatus == "HOLDING") {
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Button(
                                    onClick = { viewModel.appraiseAndReleaseEscrow(tx.id, tx.itemId) },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                                    shape = RoundedCornerShape(4.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Filled.Verified, null, tint = Color.White, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("APPRAISE & RELEASE", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(64.dp))
        }
    }
}
