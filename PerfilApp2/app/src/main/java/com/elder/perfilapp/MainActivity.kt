package com.elder.perfilapp

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import coil.compose.rememberAsyncImagePainter
import com.elder.perfilapp.vm.AuthViewModel
import com.elder.perfilapp.vm.ProfileViewModel

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val nav = rememberNavController()
            MaterialTheme(colorScheme = lightColorScheme()) {
                NavHost(navController = nav, startDestination = "login") {
                    composable("login") { LoginScreen(nav) }
                    composable("register") { RegisterScreen(nav) }
                    composable("profile") { ProfileScreen() }
                }
            }
        }
    }
}

@Composable
fun GradientBox(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF15162C), Color(0xFF3B1C32), Color(0xFF6E44FF))))) {
        content()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(nav: NavHostController, vm: AuthViewModel = viewModel()) {
    val loading by vm.loading.collectAsState()
    val error by vm.error.collectAsState()
    var email by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }

    val textColors = TextFieldDefaults.outlinedTextFieldColors(
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedLabelColor = Color.White,
        unfocusedLabelColor = Color.White.copy(alpha = 0.7f),
        cursorColor = Color.White,
        focusedBorderColor = Color.White,
        unfocusedBorderColor = Color.White.copy(alpha = 0.7f),
    )

    GradientBox {
        Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text("Bienvenido", color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Correo") }, colors = textColors)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = pass, onValueChange = { pass = it }, label = { Text("Contraseña") }, colors = textColors)
            Spacer(Modifier.height(16.dp))
            Button(onClick = {
                vm.login(email, pass) { nav.navigate("profile") { popUpTo("login") { inclusive = true } } }
            }, enabled = !loading) { Text("Ingresar") }
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = { nav.navigate("register") }) { Text("Crear cuenta") }
            if (error != null) Text(error ?: "", color = Color.Yellow)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(nav: NavHostController, vm: AuthViewModel = viewModel()) {
    val loading by vm.loading.collectAsState()
    val error by vm.error.collectAsState()
    var name by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }

    val textColors = TextFieldDefaults.outlinedTextFieldColors(
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedLabelColor = Color.White,
        unfocusedLabelColor = Color.White.copy(alpha = 0.7f),
        cursorColor = Color.White,
        focusedBorderColor = Color.White,
        unfocusedBorderColor = Color.White.copy(alpha = 0.7f),
    )

    GradientBox {
        Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text("Registro", color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre") }, colors = textColors)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = age, onValueChange = { age = it }, label = { Text("Edad") }, colors = textColors)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Correo") }, colors = textColors)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = pass, onValueChange = { pass = it }, label = { Text("Contraseña") }, colors = textColors)
            Spacer(Modifier.height(16.dp))
            Button(onClick = {
                val n = name.trim()
                val a = age.toIntOrNull() ?: 0
                val e = email.trim()
                val p = pass
                vm.register(n, a, e, p) { nav.navigate("login") { popUpTo("register") { inclusive = true } } }
            }, enabled = !loading) { Text("Registrarme") }
            if (error != null) Text(error ?: "", color = Color.Yellow)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(vm: ProfileViewModel = viewModel()) {
    val ctx = LocalContext.current
    val user by vm.user.collectAsState()
    val saving by vm.saving.collectAsState()
    var localImage by remember { mutableStateOf<Any?>(null) }

    LaunchedEffect(Unit) { vm.load() }

    val takePhoto = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success && localImage is Uri) {
            val b64 = ctx.contentResolver.openInputStream(localImage as Uri)?.use { it.readBytes() }?.let { java.util.Base64.getEncoder().encodeToString(it) }
            if (b64 != null) vm.updatePhoto(b64)
        }
    }

    val pickMedia = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            localImage = uri
            val b64 = ctx.contentResolver.openInputStream(uri)?.use { it.readBytes() }?.let { java.util.Base64.getEncoder().encodeToString(it) }
            if (b64 != null) vm.updatePhoto(b64)
        }
    }

    val requestPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            val uri = createImageUri(ctx)
            if (uri != null) {
                localImage = uri
                takePhoto.launch(uri)
            }
        } else {
            //Mostrar un mensaje al usuario si el permiso fue denegado
        }
    }

    val textColors = TextFieldDefaults.outlinedTextFieldColors(
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedLabelColor = Color.White,
        unfocusedLabelColor = Color.White.copy(alpha = 0.7f),
        cursorColor = Color.White,
        focusedBorderColor = Color.White,
        unfocusedBorderColor = Color.White.copy(alpha = 0.7f),
    )


    GradientBox {
        Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(24.dp))
            Text("Mi Perfil", color = Color.White, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
            Spacer(Modifier.height(24.dp))
            val photoSource: Any? = when {
                localImage != null -> localImage
                user?.photoBase64 != null -> android.util.Base64.decode(user?.photoBase64, android.util.Base64.DEFAULT).let { android.graphics.BitmapFactory.decodeByteArray(it,0,it.size) }
                else -> null
            }
            if (photoSource != null) {
                Image(painter = rememberAsyncImagePainter(photoSource), contentDescription = null, modifier = Modifier.size(140.dp).clip(CircleShape), contentScale = ContentScale.Crop)
            } else {
                Box(Modifier.size(140.dp).clip(CircleShape).background(Color.White.copy(0.2f)), contentAlignment = Alignment.Center) { Text("Sin foto", color = Color.White) }
            }
            Spacer(Modifier.height(16.dp))
            var name by remember(user) { mutableStateOf(user?.name ?: "") }
            var age by remember(user) { mutableStateOf(user?.age?.toString() ?: "") }
            var email by remember(user) { mutableStateOf(user?.email ?: "") }

            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre") }, colors = textColors)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = age, onValueChange = { age = it }, label = { Text("Edad") }, colors = textColors)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Correo") }, colors = textColors)

            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = {
                    when (ContextCompat.checkSelfPermission(ctx, Manifest.permission.CAMERA)) {
                        PackageManager.PERMISSION_GRANTED -> {
                            val uri = createImageUri(ctx)
                            if (uri != null) {
                                localImage = uri
                                takePhoto.launch(uri)
                            }
                        }
                        else -> {
                            requestPermissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    }
                }) { Text("Cámara") }
                Button(onClick = {
                    pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }) { Text("Galería") }
            }
            Spacer(Modifier.height(16.dp))
            Button(onClick = {
                val a = age.toIntOrNull() ?: 0
                vm.update(name, a, email)
            }, enabled = !saving) { Text("Guardar") }
            Spacer(Modifier.height(8.dp))
            if (saving) Text("Guardando...", color = Color.White)
        }
    }
}

fun createImageUri(ctx: Context): Uri? {
    val resolver = ctx.contentResolver
    val contentValues = ContentValues().apply {
        put(MediaStore.MediaColumns.DISPLAY_NAME, "perfil_${System.currentTimeMillis()}.jpg")
        put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) put(MediaStore.Images.Media.IS_PENDING, 1)
    }
    val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
    return uri
}