package com.tecsup.usuario_kotlin.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items as itemsFila
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.PanTool
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel as composeViewModel
import coil.compose.AsyncImage
import com.tecsup.usuario_kotlin.data.model.CategoriaCatalogoDto
import com.tecsup.usuario_kotlin.data.model.SenaCatalogoDto
import com.tecsup.usuario_kotlin.data.remote.RetrofitClient
import com.tecsup.usuario_kotlin.data.repository.PracticeProgressRepository
import com.tecsup.usuario_kotlin.ui.home.components.SenaGridCard
import com.tecsup.usuario_kotlin.ui.home.components.colorDeCategoria
import com.tecsup.usuario_kotlin.ui.theme.ProfileColors
import com.tecsup.usuario_kotlin.ui.translation.components.SenasBottomBar
import com.tecsup.usuario_kotlin.ui.translation.components.SenasTopBar
import com.tecsup.usuario_kotlin.utils.CatalogMediaUtils
import com.tecsup.usuario_kotlin.utils.NetworkErrorUtils
import com.tecsup.usuario_kotlin.viewmodel.PracticeViewModel
import com.tecsup.usuario_kotlin.viewmodel.TranslationViewModel
import kotlinx.coroutines.CancellationException
import java.text.Normalizer

// Búsqueda sin distinguir tildes ni mayúsculas, como en la web
private fun sinTildes(texto: String?): String =
    Normalizer.normalize(texto.orEmpty(), Normalizer.Form.NFD)
        .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
        .lowercase()

@Composable
fun HomeScreen(
    username: String,
    userPhoto: String? = null,
    userId: Int,
    onNavigateToTranslator: () -> Unit,
    onNavigateToPerfil: () -> Unit = {},
    viewModel: TranslationViewModel,
    onPracticeCompleted: (String) -> Unit = {},
    onNewSigns: (List<SenaCatalogoDto>) -> Unit = {}
) {
    val context = LocalContext.current

    // Callback actualizado de notificaciones
    val notificarPractica by rememberUpdatedState(
        onPracticeCompleted
    )

    val avisarSenasNuevas by rememberUpdatedState(onNewSigns)

    // Repositorio de progreso
    val progressRepository = remember(
        context.applicationContext,
        userId
    ) {
        PracticeProgressRepository(
            context.applicationContext,
            userId
        )
    }

    val progress by progressRepository.progress
        .collectAsStateWithLifecycle()

    // Navegación hacia el progreso
    var showProgress by rememberSaveable(userId) {
        mutableStateOf(false)
    }

    // Estados del catálogo
    var isLoading by remember {
        mutableStateOf(true)
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    var categorias by remember {
        mutableStateOf<List<CategoriaCatalogoDto>>(
            emptyList()
        )
    }

    var senas by remember {
        mutableStateOf<List<SenaCatalogoDto>>(
            emptyList()
        )
    }

    // Búsqueda y filtrado
    var selectedCategoryId by rememberSaveable {
        mutableStateOf<Int?>(null)
    }

    var searchQuery by rememberSaveable {
        mutableStateOf("")
    }

    var selectedSenaId by rememberSaveable {
        mutableStateOf<Int?>(null)
    }

    // Navegación hacia la práctica
    var showPractice by rememberSaveable {
        mutableStateOf(false)
    }

    val gridState = rememberLazyGridState()
    val categoryListState = rememberLazyListState()

    // Dirección del servidor
    var apiUrl by remember {
        mutableStateOf<String?>(null)
    }

    // Actualización del catálogo
    var refreshVersion by remember {
        mutableIntStateOf(0)
    }

    val cargarCatalogo: () -> Unit = {
        if (!isLoading) {
            isLoading = true
            errorMessage = null
            refreshVersion++
        }
    }

    // Cargar catálogo real desde Spring Boot
    LaunchedEffect(refreshVersion) {
        isLoading = true
        errorMessage = null

        try {
            val response =
                RetrofitClient.apiService.obtenerCatalogo()

            response.errorBody()?.close()

            val body = response.body()

            when {
                !response.isSuccessful -> {
                    errorMessage =
                        NetworkErrorUtils.mensajeHttp(
                            code = response.code(),
                            predeterminado =
                                "No se pudo cargar el catálogo"
                        )
                }

                body == null -> {
                    errorMessage =
                        "El servidor devolvió un catálogo " +
                                "incompleto. Inténtalo nuevamente."
                }

                else -> {
                    categorias = body.categorias
                    senas = body.senas

                    // Avisar de las señas nuevas (si el usuario lo permite)
                    avisarSenasNuevas(body.senas.filter { it.nueva })

                    // Obtener dirección real de la petición
                    apiUrl = response.raw()
                        .request
                        .url
                        .toString()

                    // Verificar categoría seleccionada
                    if (
                        selectedCategoryId != null &&
                        categorias.none {
                            it.id == selectedCategoryId
                        }
                    ) {
                        selectedCategoryId = null
                    }

                    // Verificar seña seleccionada
                    if (
                        selectedSenaId != null &&
                        senas.none {
                            it.id == selectedSenaId
                        }
                    ) {
                        selectedSenaId = null
                        showPractice = false
                    }

                    if (selectedSenaId == null) {
                        showPractice = false
                    }
                }
            }

        } catch (e: CancellationException) {
            throw e

        } catch (e: Exception) {
            errorMessage =
                NetworkErrorUtils.mensaje(
                    error = e,
                    predeterminado =
                        "No se pudo cargar el catálogo"
                )

        } finally {
            isLoading = false
        }
    }

    // Pantalla de progreso
    if (showProgress) {
        val catalogIds = if (
            !isLoading && errorMessage == null
        ) {
            senas.map { it.id }.toSet()
        } else {
            null
        }

        TrainingProgressScreen(
            progress = progress,
            catalogIds = catalogIds,
            onBackClick = {
                showProgress = false
            }
        )

        return
    }

    // Obtener la seña seleccionada
    val selectedSena = remember(
        senas,
        selectedSenaId
    ) {
        senas.firstOrNull {
            it.id == selectedSenaId
        }
    }

    // Navegación interna del catálogo
    if (
        selectedSena != null &&
        !isLoading &&
        errorMessage == null
    ) {
        if (showPractice) {
            val practiceViewModel: PracticeViewModel =
                composeViewModel()

            // Registrar progreso y notificación
            DisposableEffect(
                practiceViewModel,
                progressRepository,
                selectedSena.id,
                selectedSena.nombre
            ) {
                practiceViewModel.setOnPracticeCompleted {
                        nombreReconocido ->

                    if (
                        nombreReconocido ==
                        selectedSena.nombre.trim()
                    ) {
                        progressRepository.registrarExito(
                            senaId = selectedSena.id,
                            nombreSena = selectedSena.nombre
                        )

                        notificarPractica(
                            selectedSena.nombre
                        )
                    }
                }

                onDispose {
                    practiceViewModel.setOnPracticeCompleted(
                        null
                    )
                }
            }

            SenaPracticeScreen(
                sena = selectedSena,
                apiUrl = apiUrl,
                practiceViewModel = practiceViewModel,
                onBackClick = {
                    showPractice = false
                }
            )

        } else {
            // Detalles de la seña
            SenaDetailScreen(
                sena = selectedSena,
                apiUrl = apiUrl,

                onBackClick = {
                    showPractice = false
                    selectedSenaId = null
                },

                onPracticeClick = {
                    showPractice = true
                }
            )
        }

        return
    }

    // Filtrar señas por categoría y búsqueda
    val senasFiltradas = remember(
        senas,
        selectedCategoryId,
        searchQuery
    ) {
        val consulta = sinTildes(searchQuery.trim())

        senas.filter { sena ->
            val coincideCategoria =
                selectedCategoryId == null ||
                        sena.idCategoria == selectedCategoryId

            val coincideTexto =
                consulta.isEmpty() ||
                        sinTildes(sena.nombre).contains(consulta)

            coincideCategoria && coincideTexto
        }
    }

    val tituloLista = categorias
        .firstOrNull { it.id == selectedCategoryId }
        ?.nombre ?: "Todas las señas"

    Scaffold(
        containerColor = ProfileColors.BgDark,
        topBar = {
            SenasTopBar(
                userInitial = username.trim()
                    .firstOrNull()?.uppercase() ?: "U",
                notificationCount = 0,
                onNotificationsClick = null,
                userPhoto = userPhoto
            )
        },
        bottomBar = {
            SenasBottomBar(
                selectedTab = 1,
                onSelectTraducir = onNavigateToTranslator,
                onSelectSenas = {},
                onSelectPerfil = onNavigateToPerfil
            )
        }
    ) { innerPadding ->

        LazyVerticalGrid(
            state = gridState,
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 14.dp,
                bottom = 24.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Buscador
            item(
                key = "buscador",
                span = { GridItemSpan(maxLineSpan) }
            ) {
                CatalogSearchField(
                    searchQuery = searchQuery,
                    onSearchChange = { searchQuery = it }
                )
            }

            // Categorías reales, con su color e imagen
            if (categorias.isNotEmpty()) {
                item(
                    key = "categorias",
                    span = { GridItemSpan(maxLineSpan) }
                ) {
                    LazyRow(
                        state = categoryListState,
                        horizontalArrangement =
                            Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            CategoryChip(
                                nombre = "Todas",
                                color = ProfileColors.AccentCyan,
                                imagenUrl = null,
                                esTodas = true,
                                hayNuevas = false,
                                selected = selectedCategoryId == null,
                                onClick = {
                                    selectedCategoryId = null
                                }
                            )
                        }

                        itemsFila(categorias) { categoria ->
                            CategoryChip(
                                nombre = categoria.nombre,
                                color = colorDeCategoria(
                                    categoria.color,
                                    ProfileColors.AccentCyan
                                ),
                                imagenUrl = apiUrl?.let {
                                    CatalogMediaUtils.resolverUrlMedia(
                                        categoria.imagen,
                                        it
                                    )
                                },
                                esTodas = false,
                                hayNuevas = categoria.hayNuevas,
                                selected =
                                    selectedCategoryId == categoria.id,
                                onClick = {
                                    selectedCategoryId = categoria.id
                                }
                            )
                        }
                    }
                }
            }

            // Título y cantidad de señas
            item(
                key = "titulo",
                span = { GridItemSpan(maxLineSpan) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = tituloLista,
                        color = ProfileColors.TextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )

                    Spacer(Modifier.width(12.dp))

                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = ProfileColors.WebBorder
                    )

                    Spacer(Modifier.width(12.dp))

                    Text(
                        text = if (senasFiltradas.size == 1) "1 seña"
                        else "${senasFiltradas.size} señas",
                        color = ProfileColors.TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )

                    IconButton(
                        onClick = cargarCatalogo,
                        enabled = !isLoading,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Actualizar catálogo",
                            tint = ProfileColors.AccentCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Acceso al progreso del usuario
            item(
                key = "progreso",
                span = { GridItemSpan(maxLineSpan) }
            ) {
                OutlinedButton(
                    onClick = { showProgress = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        1.dp,
                        ProfileColors.AccentCyan.copy(alpha = 0.6f)
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = ProfileColors.CardDark,
                        contentColor = ProfileColors.AccentCyan
                    )
                ) {
                    Icon(
                        imageVector = Icons.Outlined.EmojiEvents,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )

                    Spacer(Modifier.width(8.dp))

                    Text(
                        text = "Mi progreso",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )

                    Text(
                        text = "${progress.size} señas",
                        color = ProfileColors.TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }

            // Contenido principal
            when {
                isLoading -> {
                    item(
                        key = "cargando",
                        span = { GridItemSpan(maxLineSpan) }
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment =
                                    Alignment.CenterHorizontally,
                                verticalArrangement =
                                    Arrangement.spacedBy(12.dp)
                            ) {
                                CircularProgressIndicator(
                                    color = ProfileColors.AccentCyan
                                )

                                Text(
                                    text = "Cargando señas…",
                                    color = ProfileColors.TextSecondary,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }

                errorMessage != null -> {
                    item(
                        key = "error",
                        span = { GridItemSpan(maxLineSpan) }
                    ) {
                        CatalogError(
                            message = errorMessage
                                ?: "No se pudo cargar el catálogo",
                            onRetry = cargarCatalogo
                        )
                    }
                }

                senasFiltradas.isEmpty() -> {
                    item(
                        key = "vacio",
                        span = { GridItemSpan(maxLineSpan) }
                    ) {
                        Text(
                            text = if (senas.isEmpty()) {
                                "Todavía no hay señas entrenadas."
                            } else {
                                "No se encontraron señas con ese filtro."
                            },
                            color = ProfileColors.TextSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 40.dp)
                        )
                    }
                }

                else -> {
                    items(
                        items = senasFiltradas,
                        key = { sena -> sena.id }
                    ) { sena ->
                        SenaGridCard(
                            sena = sena,
                            apiUrl = apiUrl,
                            onClick = {
                                showPractice = false
                                selectedSenaId = sena.id
                            }
                        )
                    }
                }
            }
        }
    }
}

// Campo de búsqueda
@Composable
private fun CatalogSearchField(
    searchQuery: String,
    onSearchChange: (String) -> Unit
) {
    OutlinedTextField(
        value = searchQuery,
        onValueChange = onSearchChange,
        modifier = Modifier.fillMaxWidth(),

        placeholder = {
            Text(
                text = "Buscar seña... ej. gracias",
                color = ProfileColors.TextSecondary
            )
        },

        leadingIcon = {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null,
                tint = ProfileColors.AccentCyan
            )
        },

        singleLine = true,
        shape = RoundedCornerShape(16.dp),

        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = ProfileColors.CardDark,
            unfocusedContainerColor = ProfileColors.CardDark,
            focusedBorderColor = ProfileColors.AccentCyan,
            unfocusedBorderColor = ProfileColors.WebBorder,
            focusedTextColor = ProfileColors.TextPrimary,
            unfocusedTextColor = ProfileColors.TextPrimary
        )
    )
}

// Categoría: cuadro con su color e imagen, como en la web.
// La seleccionada va en azul oscuro con texto blanco.
@Composable
private fun CategoryChip(
    nombre: String,
    color: Color,
    imagenUrl: String?,
    esTodas: Boolean,
    hayNuevas: Boolean,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = if (selected) ProfileColors.Navy
        else ProfileColors.CardDark,
        border = BorderStroke(
            1.dp,
            if (selected) ProfileColors.Navy
            else ProfileColors.WebBorder
        )
    ) {
        Row(
            modifier = Modifier.padding(
                start = 6.dp,
                end = 14.dp,
                top = 6.dp,
                bottom = 6.dp
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(color),
                contentAlignment = Alignment.Center
            ) {
                when {
                    esTodas -> Icon(
                        imageVector = Icons.Outlined.GridView,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )

                    imagenUrl != null -> AsyncImage(
                        model = imagenUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    else -> Icon(
                        imageVector = Icons.Rounded.PanTool,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(Modifier.width(8.dp))

            Text(
                text = nombre,
                color = if (selected) Color.White
                else ProfileColors.TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )

            if (hayNuevas) {
                Spacer(Modifier.width(6.dp))

                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(ProfileColors.OrangeNew)
                )
            }
        }
    }
}

// Estado de error del catálogo
@Composable
private fun CatalogError(
    message: String,
    onRetry: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment =
                Alignment.CenterHorizontally,
            verticalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.CloudOff,
                contentDescription = null,
                tint = ProfileColors.TextSecondary,
                modifier = Modifier.size(48.dp)
            )

            Text(
                text = "No se pudo cargar el catálogo",
                color = ProfileColors.TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                textAlign = TextAlign.Center
            )

            Text(
                text = message,
                color = ProfileColors.TextSecondary,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center
            )

            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ProfileColors.Navy,
                    contentColor = ProfileColors.NavyLine
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    text = "Reintentar",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
