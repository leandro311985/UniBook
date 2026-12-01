package com.leandro.unibook.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.leandro.unibook.attendance.data.local.AttendanceEntity
import com.leandro.unibook.home.data.remote.dto.IncomingShareDto
import com.leandro.unibook.attendance.domain.model.AttendanceItem
import com.leandro.unibook.attendance.domain.model.toAttendanceDisplayDate
import com.leandro.unibook.attendance.presentation.ui.AttendancePhoto
import com.leandro.unibook.attendance.presentation.ui.CameraPhotoPicker
import com.leandro.unibook.home.presentation.FundoAzulComCurva
import com.leandro.unibook.home.presentation.HomeUiState
import com.leandro.unibook.home.presentation.HomeViewModel
import com.leandro.unibook.ui.theme.AppColors
import org.koin.compose.viewmodel.koinViewModel

private val Gold = AppColors.Accent
private val LightBlue = AppColors.SurfaceSecondary
private val TextDark = AppColors.TextPrimary
private val TextMuted = AppColors.TextSecondary
private const val PRIVACY_POLICY_URL = "https://leandro311985.github.io/UniBook/privacy-policy.html"

@Composable
fun HomeScreen(
    onAttendanceClick: () -> Unit = {},
    onViewAttendance: (AttendanceItem, List<AttendanceItem>) -> Unit = { _, _ -> },
    onEditAttendance: (AttendanceItem) -> Unit = {}
) {
    val viewModel: HomeViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsState()

    // Recarrega a lista ao abrir a tela Home
    LaunchedEffect(Unit) {
        viewModel.loadAttendances()
        viewModel.loadIncomingShares()
    }

    HomeScreenContent(
        uiState = uiState,
        churchName = viewModel.churchName,
        churchPhotoBase64 = viewModel.churchPhotoBase64,
        userNickname = viewModel.userNickname,
        userPhone = viewModel.userPhone,
        userMinistry = viewModel.userMinistry,
        incomingShares = viewModel.incomingShares,
        onAcceptShare = { id -> viewModel.acceptShare(id) { _, _ -> } },
        onDeclineShare = { id -> viewModel.declineShare(id) { _, _ -> } },
        onSaveChurch = { name, photo -> viewModel.updateChurchProfile(name, photo) },
        onSaveUserProfile = { nickname, phone, ministry ->
            viewModel.updateUserProfile(nickname, phone, ministry)
        },
        onAttendanceClick = onAttendanceClick,
        onViewAttendance = { item ->
            val attendances = (uiState as? HomeUiState.Success)?.attendances ?: listOf(item)
            onViewAttendance(item, attendances)
        },
        onEditAttendance = onEditAttendance,
        onRefresh = { 
            viewModel.loadAttendances()
            viewModel.loadIncomingShares()
        }
    )
}

@Composable
fun HomeScreenContent(
    uiState: HomeUiState = HomeUiState.Loading,
    churchName: String = "Igreja Central - Sede",
    churchPhotoBase64: String = "",
    userNickname: String = "",
    userPhone: String = "",
    userMinistry: String = "",
    incomingShares: List<IncomingShareDto> = emptyList(),
    onAcceptShare: (String) -> Unit = {},
    onDeclineShare: (String) -> Unit = {},
    onSaveChurch: (name: String, photoBase64: String) -> Unit = { _, _ -> },
    onSaveUserProfile: (nickname: String, phone: String, ministry: String) -> Unit = { _, _, _ -> },
    onAttendanceClick: () -> Unit = {},
    onViewAttendance: (AttendanceItem) -> Unit = {},
    onEditAttendance: (AttendanceItem) -> Unit = {},
    onRefresh: () -> Unit = {}
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedSituationFilter by remember { mutableStateOf<String?>(null) }

    // Estados para o modal de personalização da igreja
    var showChurchModal by remember { mutableStateOf(false) }

    // Modal de Personalização da Igreja
    if (showChurchModal) {
        var tempName by remember(churchName) { mutableStateOf(churchName) }
        var tempPhoto by remember(churchPhotoBase64) { mutableStateOf(churchPhotoBase64) }

        AlertDialog(
            onDismissRequest = { showChurchModal = false },
            title = {
                Text(
                    "Personalizar Sua Congregação",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = AppColors.Primary
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        "Foto / Logo da Igreja:",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextDark
                    )
                    Spacer(Modifier.height(8.dp))

                    CameraPhotoPicker(
                        photoBase64 = tempPhoto,
                        onPhotoCaptured = { tempPhoto = it }
                    )

                    Spacer(Modifier.height(16.dp))

                    Text(
                        "Nome da Igreja / Congregação:",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextDark
                    )
                    Spacer(Modifier.height(6.dp))

                    OutlinedTextField(
                        value = tempName,
                        onValueChange = { tempName = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Ex: Igreja Batista Central") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val finalName = if (tempName.isNotBlank()) tempName.trim() else churchName
                        onSaveChurch(finalName, tempPhoto)
                        showChurchModal = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Salvar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showChurchModal = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                val items = listOf(
                    "Início" to Icons.Default.Home,
                    "Atendimentos" to Icons.Default.VolunteerActivism,
                    "Perfil" to Icons.Outlined.Person
                )

                items.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = {
                            selectedTab = index
                            if (index == 1) {
                                onAttendanceClick()
                            }
                        },
                        icon = {
                            Icon(item.second, contentDescription = item.first)
                        },
                        label = { Text(item.first, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = AppColors.Primary,
                            selectedTextColor = AppColors.Primary,
                            indicatorColor = LightBlue,
                            unselectedIconColor = Color.Gray
                        )
                    )
                }
            }
        }
    ) { padding ->
        FundoAzulComCurva{
            if (selectedTab == 2) {
                UserProfileScreen(
                    nickname = userNickname,
                    phone = userPhone,
                    ministry = userMinistry,
                    onSave = onSaveUserProfile,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                ) {

                    // Top Bar (Notificação, Local da Igreja Personalizável, Perfil do Servo)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 22.dp, vertical = 18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White)
                                .padding(4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            IconButton(onClick = {}) {
                                Icon(
                                    Icons.Outlined.Notifications,
                                    contentDescription = "Notificações",
                                    tint = TextDark
                                )
                            }
                        }

                        // Nome da Congregação (Clicável para personalizar)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 14.dp)
                                .clickable { showChurchModal = true }
                        ) {
                            Text(
                                "Sua congregação",
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.8f),
                                fontWeight = FontWeight.Medium
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    churchName,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Spacer(Modifier.width(4.dp))
                                Icon(
                                    Icons.Default.KeyboardArrowDown,
                                    contentDescription = "Personalizar igreja",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        // Foto / Logo da Igreja (Clicável para personalizar)
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(AppColors.Primary)
                                .clickable { showChurchModal = true },
                            contentAlignment = Alignment.Center
                        ) {
                            if (churchPhotoBase64.isNotBlank()) {
                                AttendancePhoto(
                                    photoBase64 = churchPhotoBase64,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Text("✝", color = Gold, fontSize = 24.sp)
                            }
                        }
                    }

                    Text(
                        text = "Olá, ${userNickname.trim().ifBlank { "usuário" }}!",
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 8.dp),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    if (incomingShares.isNotEmpty()) {
                        var showIncomingDialog by remember { mutableStateOf(false) }

                        Spacer(Modifier.height(4.dp))
                        Card(
                            onClick = { showIncomingDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 22.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1)),
                            elevation = CardDefaults.cardElevation(2.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.NotificationsActive,
                                    contentDescription = null,
                                    tint = Color(0xFFF57F17),
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "📬 ${incomingShares.size} solicitação(ões) de contatos pendente(s)",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = Color(0xFFF57F17)
                                    )
                                    Text(
                                        "Toque para gerenciar e aceitar",
                                        fontSize = 11.sp,
                                        color = TextMuted
                                    )
                                }
                            }
                        }

                        if (showIncomingDialog) {
                            AlertDialog(
                                onDismissRequest = { showIncomingDialog = false },
                                title = { Text("Solicitações de Contatos Recebidas") },
                                text = {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(max = 400.dp)
                                            .verticalScroll(rememberScrollState())
                                    ) {
                                        incomingShares.forEach { share ->
                                            Card(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 4.dp),
                                                shape = RoundedCornerShape(10.dp),
                                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
                                            ) {
                                                Column(modifier = Modifier.padding(12.dp)) {
                                                    Text("ID: ${share.id.take(8)}...", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                    Text("Remetente (Device): ${share.senderDeviceId.take(12)}...", fontSize = 11.sp, color = TextMuted)
                                                    Text("Contatos: ${share.contactCount}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AppColors.Primary)
                                                    Text("Data: ${share.createdAt}", fontSize = 10.sp, color = TextMuted)

                                                    Spacer(Modifier.height(8.dp))
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.End
                                                    ) {
                                                        TextButton(onClick = { onDeclineShare(share.id) }) {
                                                            Text("Recusar", color = MaterialTheme.colorScheme.error)
                                                        }
                                                        Spacer(Modifier.width(8.dp))
                                                        Button(
                                                            onClick = { 
                                                                onAcceptShare(share.id)
                                                                showIncomingDialog = false
                                                            },
                                                            colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary)
                                                        ) {
                                                            Text("Aceitar")
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                },
                                confirmButton = {
                                    TextButton(onClick = { showIncomingDialog = false }) {
                                        Text("Fechar")
                                    }
                                }
                            )
                        }
                    }

                    // Headline
                    Column(
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 8.dp)
                    ) {
                        Text(
                            "“Levai as cargas uns dos outros e assim cumprireis a lei de Cristo.”",
                            fontSize = 20.sp,
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            lineHeight = 24.sp
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Gálatas 6:2",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    // Campo de Busca
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        placeholder = {
                            Text("Buscar atendimento, fiel ou visita...", color = Color.Gray, fontSize = 14.sp)
                        },
                        leadingIcon = {
                            Icon(Icons.Outlined.Search, contentDescription = null, tint = Color.Gray)
                        },
                        shape = RoundedCornerShape(30.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = Color.White,
                            focusedContainerColor = Color.White,
                            unfocusedBorderColor = Color(0xFFE2E8F0),
                            focusedBorderColor = AppColors.Primary
                        )
                    )

                    Spacer(Modifier.height(24.dp))

                    // Seção: Tipos de Atendimento (Top Categories)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 22.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Tipos de Atendimento",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        TextTextButton(text = "Ver Todos") { selectedSituationFilter = null }
                    }

                    Spacer(Modifier.height(12.dp))

                    val categories = listOf(
                        CategoryItem("Primeira Vez", Icons.Default.Favorite, AppColors.Primary, "PRIMEIRA_VEZ"),
                        CategoryItem("Afastado(a)", Icons.Default.PersonSearch, Gold, "AFASTADO"),
                        CategoryItem("Membro", Icons.Default.Groups, AppColors.Primary, "MEMBRO"),
                        CategoryItem("Grupo", Icons.Default.GroupWork, Gold, "GRUPO")
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        categories.chunked(2).forEach { rowCategories ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowCategories.forEach { category ->
                                    val isSelected = category.situationFilter != null &&
                                            selectedSituationFilter == category.situationFilter
                                    Card(
                                        onClick = {
                                            val filter = category.situationFilter
                                            if (filter == null) {
                                                onAttendanceClick()
                                            } else {
                                                selectedSituationFilter =
                                                    if (isSelected) null else filter
                                            }
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(86.dp),
                                        shape = RoundedCornerShape(18.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isSelected) category.color.copy(alpha = 0.1f) else Color.White
                                        ),
                                        elevation = CardDefaults.cardElevation(2.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(8.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                category.icon,
                                                contentDescription = null,
                                                tint = category.color,
                                                modifier = Modifier.size(26.dp)
                                            )
                                            Spacer(Modifier.height(6.dp))
                                            Text(
                                                category.title,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = TextDark,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                                if (rowCategories.size < 2) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(26.dp))

                    // Seção: Atendimentos Recentes (Buscados da API GET /api/atendimentos)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 22.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Atendimentos Recentes",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        TextTextButton(text = "Atualizar", onClick = onRefresh)
                    }

                    Spacer(Modifier.height(12.dp))

                    when (uiState) {
                        HomeUiState.Loading -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                        is HomeUiState.Error -> {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp),
                                colors = CardDefaults.cardColors(containerColor = AppColors.ErrorContainer),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text(
                                    text = uiState.message,
                                    color = AppColors.Error,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                        is HomeUiState.Success -> {
                            val attendances = uiState.attendances.filter { item ->
                                val matchesSearch = searchQuery.isBlank() ||
                                        item.nome.contains(searchQuery, ignoreCase = true) ||
                                        item.maiorProblema.contains(searchQuery, ignoreCase = true)
                                val matchesSituation = selectedSituationFilter?.let { filter ->
                                    item.situacaoNaIgreja.any { it.matchesSituation(filter) }
                                } ?: true

                                matchesSearch && matchesSituation
                            }

                            if (attendances.isEmpty()) {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    shape = RoundedCornerShape(18.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(20.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            "Nenhum atendimento registrado.",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = TextMuted
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        Button(
                                            onClick = onAttendanceClick,
                                            colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary)
                                        ) {
                                            Text("Cadastrar Atendimento", fontSize = 12.sp)
                                        }
                                    }
                                }
                            } else {
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 20.dp),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    items(attendances) { item ->
                                        AttendanceCard(
                                            item = item,
                                            onView = { onViewAttendance(item) },
                                            onEdit = { onEditAttendance(item) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(24.dp))

                    // Banner de Ação de Registro de Atendimento
                    Card(
                        onClick = onAttendanceClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = AppColors.Primary)
                    ) {
                        Row(
                            modifier = Modifier.padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Gold),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Add,
                                    contentDescription = null,
                                    tint = AppColors.Primary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }

                            Spacer(Modifier.width(16.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Novo Atendimento",
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "Registre pessoas, orações e acolhimentos pastorais.",
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(28.dp))
                }
            }
        }

    }
}

@Composable
private fun UserProfileScreen(
    nickname: String,
    phone: String,
    ministry: String,
    onSave: (nickname: String, phone: String, ministry: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val uriHandler = LocalUriHandler.current
    var editedNickname by remember(nickname) { mutableStateOf(nickname) }
    var editedPhone by remember(phone) { mutableStateOf(phone) }
    var editedMinistry by remember(ministry) { mutableStateOf(ministry) }
    var nicknameError by remember { mutableStateOf(false) }
    var profileSaved by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(22.dp)
    ) {
        Text(
            "Meu perfil",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "Informe como você deseja ser identificado no aplicativo.",
            fontSize = 14.sp,
            color = Color.White.copy(alpha = 0.85f)
        )
        Spacer(Modifier.height(22.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                OutlinedTextField(
                    value = editedNickname,
                    onValueChange = {
                        editedNickname = it
                        nicknameError = false
                        profileSaved = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Nickname *") },
                    placeholder = { Text("Como devemos chamar você?") },
                    singleLine = true,
                    isError = nicknameError,
                    supportingText = if (nicknameError) {
                        { Text("Informe seu nickname.") }
                    } else {
                        null
                    },
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = editedPhone,
                    onValueChange = {
                        editedPhone = it
                        profileSaved = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Telefone / Celular") },
                    placeholder = { Text("Ex.: 11999999999") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = editedMinistry,
                    onValueChange = {
                        editedMinistry = it
                        profileSaved = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Função ou ministério") },
                    placeholder = { Text("Ex.: Pastor, louvor, recepção") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = {
                        val cleanNickname = editedNickname.trim()
                        if (cleanNickname.isEmpty()) {
                            nicknameError = true
                            profileSaved = false
                        } else {
                            onSave(cleanNickname, editedPhone.trim(), editedMinistry.trim())
                            editedNickname = cleanNickname
                            editedPhone = editedPhone.trim()
                            editedMinistry = editedMinistry.trim()
                            profileSaved = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Salvar perfil")
                }
                if (profileSaved) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "Perfil salvo neste dispositivo.",
                        color = AppColors.Primary,
                        fontSize = 13.sp
                    )
                }
                TextButton(
                    onClick = { uriHandler.openUri(PRIVACY_POLICY_URL) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Política de Privacidade")
                }
            }
        }
    }
}

@Composable
private fun AttendanceCard(
    item: AttendanceItem,
    onView: () -> Unit,
    onEdit: () -> Unit
) {
    val uriHandler = LocalUriHandler.current
    val whatsAppNumber = item.telefone.toWhatsAppNumber()
    val mainTag = if (item.nomeDoGrupo.isNotBlank()) {
        "GRUPO: ${item.nomeDoGrupo.uppercase()}"
    } else {
        item.situacaoNaIgreja.firstOrNull() ?: "ATENDIMENTO"
    }
    val locationDetail = listOf(item.bairro, item.endereco).filter { it.isNotBlank() }.joinToString(" - ")
        .ifEmpty { item.maiorProblema.ifEmpty { "Sem detalhes" } }

    Card(
        onClick = onView,
        modifier = Modifier
            .width(280.dp)
            .wrapContentHeight(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            if (item.fotoBase64.isNotBlank()) {
                AttendancePhoto(
                    photoBase64 = item.fotoBase64,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
                Spacer(Modifier.height(12.dp))
            }else{
                Icon(
                    Icons.Default.Person,
                    contentDescription = "Foto da Pessoa",
                    tint = PaperBlue.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
                Spacer(Modifier.height(12.dp))

            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = LightBlue,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = mainTag,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.Primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.dataAtendimento.toAttendanceDisplayDate(),
                        fontSize = 12.sp,
                        color = TextMuted
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = if (item.isSynced) Icons.Default.CloudDone else Icons.Default.CloudSync,
                        contentDescription = if (item.isSynced) "Sincronizado" else "Sincronização pendente",
                        tint = if (item.isSynced) Color(0xFF2E7D32) else Color(0xFFED6C02),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = item.nome,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark
            )

            Text(
                text = locationDetail,
                fontSize = 13.sp,
                color = TextMuted,
                maxLines = 1
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Call,
                    contentDescription = "Telefone",
                    tint = TextMuted,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = item.telefone,
                    fontSize = 13.sp,
                    color = TextMuted,
                    modifier = Modifier.weight(1f)
                )
                if (whatsAppNumber.isNotBlank()) {
                    IconButton(
                        onClick = { uriHandler.openUri("https://wa.me/$whatsAppNumber") },
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF25D366)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Call,
                                contentDescription = "Abrir WhatsApp para ${item.nome}",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (item.responsavelAcompanhamento.isNotBlank()) "Resp: ${item.responsavelAcompanhamento}" else "Pastor: ${item.vistoDoPastor}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextDark
                )

                TextButton(onClick = onView) {
                    Text("Ver Ficha", fontSize = 12.sp)
                }
                IconButton(onClick = onEdit) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Editar ${item.nome}",
                        tint = AppColors.Primary
                    )
                }
            }
        }
    }
}

private fun String.toWhatsAppNumber(): String {
    val digits = filter(Char::isDigit)
    return if (digits.length == 10 || digits.length == 11) "55$digits" else digits
}


@Composable
@Preview(showBackground = true)
fun HomePreviewTest(){
    HomeScreenContent(
        uiState = HomeUiState.Success(listOf(
            AttendanceItem(
                id = "1",
                nome = "João da Silva",
                telefone = "(11) 91234-5678",
                bairro = "Centro",
                endereco = "Rua das Flores, 123",
                maiorProblema = "Problema de saúde",
                situacaoNaIgreja = listOf("MEMBRO"),
                dataAtendimento = "2024-06-15",
                fotoBase64 = "",
                responsavelAcompanhamento = "Pastor José",
                vistoDoPastor = "Visto",
                email = "l",
                cultosAFrequentar = ""
            ),
            AttendanceItem(
                id = "2",
                nome = "Maria Oliveira",
                telefone = "(21) 98765-4321",
                bairro = "Jardim América",
                endereco = "Av. Brasil, 456",
                maiorProblema = "Afastamento espiritual",
                situacaoNaIgreja = listOf("AFASTADO"),
                dataAtendimento = "2024-06-14",
                fotoBase64 = "",
                responsavelAcompanhamento = "",
                vistoDoPastor = "Visto",
                email = "l",
                cultosAFrequentar = ""
            )
        )),

    )
}

@Composable
private fun TextTextButton(text: String, onClick: () -> Unit) {
    Text(
        text = text,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = Color.White,
        modifier = Modifier.clickable { onClick() }
    )
}

private data class CategoryItem(
    val title: String,
    val icon: ImageVector,
    val color: Color,
    val situationFilter: String? = null
)

private fun String.matchesSituation(filter: String): Boolean {
    fun normalize(value: String) = value.trim()
        .replace(" ", "_")
        .replace("-", "_")
        .uppercase()

    return normalize(this) == normalize(filter)
}
