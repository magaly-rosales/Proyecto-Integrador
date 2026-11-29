package com.tecsup.usuario_kotlin.ui.auth

import android.content.Context
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tecsup.usuario_kotlin.ui.viewmodel.AuthViewModel
import kotlinx.coroutines.delay

// Mismos colores que el acceso de la web (acceso.css)
private val Navy = Color(0xFF031A27)
private val Cyan = Color(0xFF2BBCC9)
private val LinkTeal = Color(0xFF02707A)
private val DetailGray = Color(0xFFB9CDD4)
private val LabelDark = Color(0xFF3A4B53)
private val SubGray = Color(0xFF4C5E66)
private val FieldBg = Color(0xFFF2F5F4)
private val FieldBorder = Color(0xFFD5DEDB)
private val PlaceholderGray = Color(0xFF8E9AA0)
private val ErrorBg = Color(0xFFFDE8E8)
private val ErrorText = Color(0xFFB3261E)
private val AvisoBg = Color(0xFFE3F6F8)

private const val PREFS_NAME = "senasapp_preferences"
private const val KEY_REMEMBERED_EMAIL = "remembered_email"

private const val TITULO_LOGIN = "Bienvenido\na SeñasApp."
private const val DETALLE_LOGIN = "Ingresa a tu cuenta y sigue conversando sin barreras."
private const val TITULO_RECUPERAR = "¿Olvidaste\ntu clave?"
private const val TITULO_REGISTRO = "Regístrate y empieza\na traducir hoy."
private const val DETALLE_REGISTRO =
    "Crea tu cuenta y entiende la lengua de señas peruana en texto y voz, al instante."

// Login y registro en una sola pantalla: al cambiar, los formularios y la foto
// se deslizan hacia los costados, como en la web
@Composable
fun AuthScreen(
    authViewModel: AuthViewModel,
    onLoginSuccess: () -> Unit,
    onForgotPasswordClick: () -> Unit
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current

    val preferences = remember(context, isPreview) {
        if (isPreview) null
        else context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    var modoRegistro by rememberSaveable { mutableStateOf(false) }
    var aviso by rememberSaveable { mutableStateOf<String?>(null) }
    var passwordVisible by remember { mutableStateOf(false) }

    // Estado del inicio de sesión
    var loginEmail by rememberSaveable {
        mutableStateOf(preferences?.getString(KEY_REMEMBERED_EMAIL, "") ?: "")
    }
    var loginPassword by remember { mutableStateOf("") }
    var rememberMe by rememberSaveable {
        mutableStateOf(preferences?.contains(KEY_REMEMBERED_EMAIL) == true)
    }
    var rememberOnLogin by rememberSaveable { mutableStateOf<Boolean?>(null) }

    // Estado del registro
    var nombre by rememberSaveable { mutableStateOf("") }
    var regEmail by rememberSaveable { mutableStateOf("") }
    var regPassword by remember { mutableStateOf("") }
    var acepto by rememberSaveable { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    // Pantalla de términos / privacidad ("terminos", "privacidad" o null si está cerrada)
    var verLegal by rememberSaveable { mutableStateOf<String?>(null) }

    // Recuperar contraseña (código de 6 dígitos): misma tarjeta, como en la web
    var recuperando by rememberSaveable { mutableStateOf(false) }
    var codigo by rememberSaveable { mutableStateOf("") }
    var nuevaPassword by remember { mutableStateOf("") }
    var recError by remember { mutableStateOf<String?>(null) }

    fun salirRecuperar() {
        recuperando = false
        codigo = ""
        nuevaPassword = ""
        recError = null
        passwordVisible = false
        authViewModel.resetForgotPasswordSuccess()
    }

    fun cambiarModo(registro: Boolean) {
        modoRegistro = registro
        aviso = null
        localError = null
        passwordVisible = false
        authViewModel.clearError()
        salirRecuperar()
    }

    // Guardar el correo solo después de un login exitoso
    LaunchedEffect(authViewModel.loginSuccess) {
        if (authViewModel.loginSuccess) {
            rememberOnLogin?.let { recordar ->
                preferences?.edit()?.apply {
                    if (recordar) putString(KEY_REMEMBERED_EMAIL, authViewModel.loggedUserEmail)
                    else remove(KEY_REMEMBERED_EMAIL)
                }?.apply()
            }
            rememberOnLogin = null
            loginPassword = ""
            onLoginSuccess()
        }
    }

    // Registro correcto: pasar al inicio de sesión
    LaunchedEffect(authViewModel.registerSuccess) {
        if (authViewModel.registerSuccess) {
            authViewModel.resetRegisterSuccess()
            loginEmail = regEmail
            regPassword = ""
            modoRegistro = false
            passwordVisible = false
            aviso = "Cuenta creada. Ahora inicia sesión."
        }
    }

    // Contraseña cambiada: volver al inicio de sesión con el aviso
    LaunchedEffect(authViewModel.recuperacionExitosa) {
        if (authViewModel.recuperacionExitosa) {
            val mensaje = authViewModel.forgotPasswordMessage
                ?: "Contraseña actualizada. Ya puedes iniciar sesión."
            salirRecuperar()
            loginPassword = ""
            aviso = mensaje
        }
    }

    val progreso by animateFloatAsState(
        targetValue = if (modoRegistro) 1f else 0f,
        animationSpec = tween(600, easing = CubicBezierEasing(0.65f, 0f, 0.35f, 1f)),
        label = "panel"
    )

    BoxWithConstraints(
        // Tarjeta centrada con margen alrededor, como en la web (fondo oscuro y borde cian)
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050505))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 20.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Color.White)
            .border(3.dp, Cyan, RoundedCornerShape(22.dp))
    ) {
        // Proporción como en la web: foto arriba (42%) y formulario abajo (58%)
        val panelH = maxHeight * 0.42f
        val formH = maxHeight - panelH

        // El formulario se escala para caber siempre completo
        val base = LocalDensity.current
        fun escala(natural: Dp): Density =
            Density(base.density * (formH / natural).coerceIn(0.7f, 1f), base.fontScale)

        // ---------- Formulario de inicio de sesión ----------
        if (progreso < 0.99f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(formH)
                    .offset(x = -maxWidth * progreso, y = panelH)
            ) {
                CompositionLocalProvider(
                    LocalDensity provides escala(
                        if (recuperando && authViewModel.forgotPasswordSuccess) 470.dp else 400.dp
                    )
                ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .imePadding()
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically)
                ) {
                  if (recuperando) {
                    val paso2 = authViewModel.forgotPasswordSuccess

                    Text(
                        "Recupera tu acceso",
                        style = TextStyle(color = Navy, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                    )
                    Text(
                        if (paso2) "Escribe el código que llegó a tu correo."
                        else "Escribe el correo de tu cuenta.",
                        style = TextStyle(color = SubGray, fontSize = 14.sp)
                    )

                    CampoAcceso(
                        label = "Correo",
                        value = loginEmail,
                        onValueChange = { if (!paso2) loginEmail = it },
                        placeholder = "nombre@correo.com",
                        keyboardType = KeyboardType.Email
                    )

                    if (paso2) {
                        CampoAcceso(
                            label = "Código de 6 dígitos",
                            value = codigo,
                            onValueChange = {
                                codigo = it.filter { c -> c.isDigit() }.take(6)
                                recError = null
                            },
                            placeholder = "123456",
                            keyboardType = KeyboardType.NumberPassword
                        )
                        CampoAcceso(
                            label = "Nueva contraseña",
                            value = nuevaPassword,
                            onValueChange = {
                                nuevaPassword = it.take(30)
                                recError = null
                            },
                            placeholder = "Entre 6 y 30 caracteres",
                            keyboardType = KeyboardType.Password,
                            esPassword = true,
                            visible = passwordVisible,
                            onToggle = { passwordVisible = !passwordVisible }
                        )
                        authViewModel.forgotPasswordMessage?.let { CajaMensaje(it, AvisoBg, LinkTeal) }
                    }

                    (recError ?: authViewModel.errorMessage)?.let { CajaMensaje(it, ErrorBg, ErrorText) }

                    BotonAcceso(
                        texto = if (paso2) "Cambiar contraseña" else "Enviar código",
                        cargando = authViewModel.isLoading
                    ) {
                        authViewModel.clearError()
                        if (!paso2) {
                            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(loginEmail.trim()).matches()) {
                                recError = "Escribe un correo válido."
                            } else {
                                recError = null
                                authViewModel.solicitarCodigo(loginEmail.trim())
                            }
                        } else {
                            when {
                                codigo.length != 6 -> recError = "El código debe tener 6 dígitos."
                                nuevaPassword.length < 6 || nuevaPassword.length > 30 ->
                                    recError = "La contraseña debe tener entre 6 y 30 caracteres."
                                else -> {
                                    recError = null
                                    authViewModel.confirmarRecuperacion(
                                        loginEmail.trim(), codigo, nuevaPassword
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (paso2) {
                            Text(
                                "Reenviar código",
                                style = TextStyle(
                                    color = LinkTeal,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    textDecoration = TextDecoration.Underline
                                ),
                                modifier = Modifier.clickable(enabled = !authViewModel.isLoading) {
                                    authViewModel.clearError()
                                    recError = null
                                    codigo = ""
                                    authViewModel.solicitarCodigo(loginEmail.trim())
                                }
                            )
                            Text(" · ", style = TextStyle(color = SubGray, fontSize = 14.sp))
                        }
                        Text(
                            "Volver a iniciar sesión",
                            style = TextStyle(
                                color = LinkTeal,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                textDecoration = TextDecoration.Underline
                            ),
                            modifier = Modifier.clickable {
                                authViewModel.clearError()
                                salirRecuperar()
                            }
                        )
                    }
                  } else {
                    Text(
                        "Iniciar sesión",
                        style = TextStyle(color = Navy, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                    )
                    Text("Ingresa con tu cuenta.", style = TextStyle(color = SubGray, fontSize = 14.sp))

                    aviso?.let { CajaMensaje(it, AvisoBg, LinkTeal) }

                    CampoAcceso(
                        label = "Correo",
                        value = loginEmail,
                        onValueChange = { loginEmail = it },
                        placeholder = "nombre@correo.com",
                        keyboardType = KeyboardType.Email
                    )
                    CampoAcceso(
                        label = "Contraseña",
                        value = loginPassword,
                        onValueChange = { loginPassword = it },
                        placeholder = "••••••••",
                        keyboardType = KeyboardType.Password,
                        esPassword = true,
                        visible = passwordVisible,
                        onToggle = { passwordVisible = !passwordVisible }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CasillaCheck(rememberMe) { rememberMe = it }
                            Spacer(Modifier.width(8.dp))
                            Text("Recordarme", style = TextStyle(color = LabelDark, fontSize = 14.sp))
                        }
                        Text(
                            "¿Olvidaste tu contraseña?",
                            style = TextStyle(
                                color = LinkTeal,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.clickable {
                                authViewModel.clearError()
                                authViewModel.resetForgotPasswordSuccess()
                                aviso = null
                                recError = null
                                recuperando = true
                            }
                        )
                    }

                    if (!modoRegistro) {
                        authViewModel.errorMessage?.let { CajaMensaje(it, ErrorBg, ErrorText) }
                    }

                    BotonAcceso(
                        texto = "Iniciar sesión",
                        cargando = authViewModel.isLoading
                    ) {
                        rememberOnLogin = rememberMe
                        authViewModel.login(loginEmail.trim(), loginPassword)
                    }

                    PieAcceso("¿No tienes cuenta? ", "Regístrate") { cambiarModo(true) }
                  }
                }
                }
            }
        }

        // ---------- Formulario de registro ----------
        if (progreso > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(formH)
                    .offset(x = maxWidth * (1f - progreso), y = panelH)
            ) {
                CompositionLocalProvider(LocalDensity provides escala(470.dp)) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .imePadding()
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)
                ) {
                    Text(
                        "Crea tu cuenta",
                        style = TextStyle(color = Navy, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                    )
                    Text("Completa tus datos para empezar.", style = TextStyle(color = SubGray, fontSize = 14.sp))

                    CampoAcceso(
                        label = "Nombre",
                        value = nombre,
                        onValueChange = { nombre = it.take(50) },
                        placeholder = "Tu nombre"
                    )
                    CampoAcceso(
                        label = "Correo",
                        value = regEmail,
                        onValueChange = { regEmail = it },
                        placeholder = "nombre@correo.com",
                        keyboardType = KeyboardType.Email
                    )
                    CampoAcceso(
                        label = "Contraseña",
                        value = regPassword,
                        onValueChange = { regPassword = it.take(30) },
                        placeholder = "Entre 6 y 30 caracteres",
                        keyboardType = KeyboardType.Password,
                        esPassword = true,
                        visible = passwordVisible,
                        onToggle = { passwordVisible = !passwordVisible }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CasillaCheck(acepto) { acepto = it }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = LabelDark, fontSize = 13.sp)) { append("Acepto los ") }
                                withLink(
                                    LinkAnnotation.Clickable(
                                        tag = "terminos",
                                        styles = TextLinkStyles(
                                            SpanStyle(
                                                color = LinkTeal, fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                textDecoration = TextDecoration.Underline
                                            )
                                        ),
                                        linkInteractionListener = { verLegal = "terminos" }
                                    )
                                ) { append("términos y condiciones") }
                                withStyle(SpanStyle(color = LabelDark, fontSize = 13.sp)) { append(" y la ") }
                                withLink(
                                    LinkAnnotation.Clickable(
                                        tag = "privacidad",
                                        styles = TextLinkStyles(
                                            SpanStyle(
                                                color = LinkTeal, fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                textDecoration = TextDecoration.Underline
                                            )
                                        ),
                                        linkInteractionListener = { verLegal = "privacidad" }
                                    )
                                ) { append("política de privacidad") }
                            }
                        )
                    }

                    if (modoRegistro) {
                        (localError ?: authViewModel.errorMessage)?.let {
                            CajaMensaje(it, ErrorBg, ErrorText)
                        }
                    }

                    BotonAcceso(
                        texto = "Registrarse",
                        cargando = authViewModel.isLoading
                    ) {
                        // Mismas reglas que la web
                        localError = when {
                            nombre.isBlank() -> "Escribe tu nombre."
                            regEmail.isBlank() ||
                                    !android.util.Patterns.EMAIL_ADDRESS.matcher(regEmail.trim()).matches() ->
                                "Escribe un correo válido."
                            regPassword.length < 6 || regPassword.length > 30 ->
                                "La contraseña debe tener entre 6 y 30 caracteres."
                            !acepto -> "Debes aceptar los términos y condiciones."
                            else -> null
                        }
                        if (localError == null) {
                            authViewModel.register(nombre.trim(), regEmail.trim(), regPassword, acepto)
                        }
                    }

                    PieAcceso("¿Ya tienes cuenta? ", "Iniciar sesión") { cambiarModo(false) }
                }
                }
            }
        }

        verLegal?.let { TerminosDialog(inicial = it, onCerrar = { verLegal = null }) }

        // ---------- Panel deslizante con la foto ----------
        PanelAcceso(
            modoRegistro = modoRegistro,
            recuperando = recuperando,
            progreso = progreso,
            modifier = Modifier
                .fillMaxWidth()
                .height(panelH)
        )
    }
}

@Composable
private fun PanelAcceso(
    modoRegistro: Boolean,
    recuperando: Boolean,
    progreso: Float,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val fotoId = remember { context.resources.getIdentifier("acceso_foto", "drawable", context.packageName) }
    val logoId = remember { context.resources.getIdentifier("logo", "drawable", context.packageName) }

    val titulo = when {
        recuperando && !modoRegistro -> TITULO_RECUPERAR
        modoRegistro -> TITULO_REGISTRO
        else -> TITULO_LOGIN
    }

    // Efecto de escritura del título (igual que en la web)
    var escrito by remember { mutableStateOf(titulo) }
    LaunchedEffect(titulo) {
        escrito = ""
        for (i in 1..titulo.length) {
            escrito = titulo.take(i)
            delay(45)
        }
    }

    Box(modifier = modifier.clipToBounds().background(Navy)) {

        if (fotoId != 0) {
            Image(
                painter = painterResource(fotoId),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        // La foto se desliza hacia el costado al cambiar de formulario
                        scaleX = 1.1f
                        scaleY = 1.1f
                        transformOrigin = TransformOrigin(0.5f, 0.5f)
                        translationX = (0.5f - progreso) * 90f
                    },
                contentScale = ContentScale.Crop,
                // Mostrar la parte de arriba para que se vean las cabezas
                alignment = BiasAlignment(0f, -0.3f)
            )
        } else {
            // Sin foto en el proyecto: se muestra la mano de puntos
            SkeletonHandGraphic(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 12.dp, end = 16.dp)
                    .size(width = 90.dp, height = 100.dp)
                    .graphicsLayer { translationX = -progreso * 40f }
            )
        }

        // Velo de la web: azul arriba y oscuro abajo
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Navy.copy(alpha = 0.5f),
                        0.28f to Color.Transparent,
                        0.6f to Color.Transparent,
                        1f to Color.Black.copy(alpha = 0.55f)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 24.dp, vertical = 14.dp)
        ) {
            // Marca
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (logoId != 0) {
                    Image(
                        painter = painterResource(logoId),
                        contentDescription = null,
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                    )
                } else {
                    LogoIcon(modifier = Modifier.size(52.dp))
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp)) {
                            append("Señas")
                        }
                        withStyle(SpanStyle(color = Cyan, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp)) {
                            append("App")
                        }
                    }
                )
            }

            Spacer(Modifier.weight(1f))

            // Mensaje
            Box(
                modifier = Modifier
                    .width(44.dp)
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(Cyan)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = escrito,
                minLines = 2,
                style = TextStyle(
                    color = Color.White,
                    fontSize = 22.sp,
                    lineHeight = 26.sp,
                    fontWeight = FontWeight.Black
                )
            )
        }
    }
}

@Composable
private fun CampoAcceso(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    esPassword: Boolean = false,
    visible: Boolean = false,
    onToggle: () -> Unit = {}
) {
    Column {
        Text(label, style = TextStyle(color = LabelDark, fontSize = 14.sp, fontWeight = FontWeight.Medium))
        Spacer(Modifier.height(4.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = PlaceholderGray, fontSize = 15.sp) },
            singleLine = true,
            visualTransformation = if (esPassword && !visible) PasswordVisualTransformation()
            else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            trailingIcon = if (esPassword) {
                {
                    IconButton(onClick = onToggle) {
                        EyeToggleIcon(
                            isVisible = visible,
                            tint = SubGray,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            } else null,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            textStyle = TextStyle(fontSize = 15.sp),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = FieldBg,
                unfocusedContainerColor = FieldBg,
                focusedBorderColor = Cyan,
                unfocusedBorderColor = FieldBorder,
                focusedTextColor = Navy,
                unfocusedTextColor = Navy,
                cursorColor = Cyan
            )
        )
    }
}

// Casilla con borde y marca ✓ (no se rellena de color)
@Composable
private fun CasillaCheck(marcada: Boolean, onCambio: (Boolean) -> Unit) {
    Box(
        modifier = Modifier
            .size(22.dp)
            .border(2.dp, if (marcada) Navy else PlaceholderGray, RoundedCornerShape(5.dp))
            .clip(RoundedCornerShape(5.dp))
            .clickable { onCambio(!marcada) },
        contentAlignment = Alignment.Center
    ) {
        if (marcada) {
            Text("✓", style = TextStyle(color = Navy, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold))
        }
    }
}

@Composable
private fun BotonAcceso(texto: String, cargando: Boolean, onClick: () -> Unit) {
    // El botón mide lo que su texto (con un poco de aire) y va centrado
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Button(
            onClick = onClick,
            enabled = !cargando,
            contentPadding = PaddingValues(horizontal = 28.dp, vertical = 10.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Navy,
                contentColor = Cyan,
                disabledContainerColor = Navy.copy(alpha = 0.7f),
                disabledContentColor = Cyan.copy(alpha = 0.5f)
            )
        ) {
            if (cargando) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Cyan, strokeWidth = 2.dp)
            } else {
                Text(texto, style = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Cyan))
            }
        }
    }
}

@Composable
private fun CajaMensaje(texto: String, fondo: Color, color: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(fondo)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(texto, style = TextStyle(color = color, fontSize = 14.sp))
    }
}

@Composable
private fun PieAcceso(pregunta: String, accion: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(pregunta, style = TextStyle(color = SubGray, fontSize = 14.sp))
        Text(
            accion,
            style = TextStyle(
                color = LinkTeal,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                textDecoration = TextDecoration.Underline
            ),
            modifier = Modifier.clickable { onClick() }
        )
    }
}
