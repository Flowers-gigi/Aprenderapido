package com.tuplataforma.estudiafacil

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.room.Room
import coil.compose.AsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.tuplataforma.estudiafacil.database.AppDatabase
import com.tuplataforma.estudiafacil.model.Course
import com.tuplataforma.estudiafacil.model.User
import com.tuplataforma.estudiafacil.ui.screens.login.LoginScreen
import com.tuplataforma.estudiafacil.ui.screens.login.LoginViewModel
import com.tuplataforma.estudiafacil.ui.screens.login.RegisterScreen
import com.tuplataforma.estudiafacil.ui.screens.login.RegisterViewModel
import com.tuplataforma.estudiafacil.ui.screens.quiz.QuizViewModel
import com.tuplataforma.estudiafacil.ui.theme.EstudiaFacilTheme
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        val db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java, "estudia-facil-db"
        ).fallbackToDestructiveMigration(true).build()
        
        val dao = db.dao()
        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return when {
                    modelClass.isAssignableFrom(MainViewModel::class.java) -> MainViewModel(dao) as T
                    modelClass.isAssignableFrom(RegisterViewModel::class.java) -> RegisterViewModel(dao) as T
                    modelClass.isAssignableFrom(LoginViewModel::class.java) -> LoginViewModel() as T
                    else -> throw IllegalArgumentException("Unknown ViewModel class")
                }
            }
        }

        setContent {
            EstudiaFacilTheme {
                AppNavigation(db, factory)
            }
        }
    }
}

sealed class BottomNavItem(val route: String, val icon: ImageVector, val label: String) {
    object Courses : BottomNavItem("home", Icons.AutoMirrored.Filled.LibraryBooks, "Cursos")
    object Exams : BottomNavItem("exams", Icons.Default.Quiz, "Exámenes")
    object Profile : BottomNavItem("profile", Icons.Default.AccountCircle, "Perfil")
}

@Composable
fun AppNavigation(db: AppDatabase, factory: ViewModelProvider.Factory) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val auth = FirebaseAuth.getInstance()
    val currentUser = auth.currentUser
    
    val mainViewModel: MainViewModel = viewModel(factory = factory)

    val showBottomBar = currentDestination?.route in listOf("home", "exams", "profile")

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    val items = listOf(BottomNavItem.Courses, BottomNavItem.Exams, BottomNavItem.Profile)
                    items.forEach { item ->
                        NavigationBarItem(
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                            selected = currentDestination?.hierarchy?.any { it.route == item.route } == true,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = if (currentUser == null) "login" else "home",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("login") {
                val loginViewModel: LoginViewModel = viewModel(factory = factory)
                LoginScreen(
                    viewModel = loginViewModel,
                    onLoginSuccess = {
                        navController.navigate("home") {
                            popUpTo("login") { inclusive = true }
                        }
                    },
                    onNavigateToRegister = {
                        navController.navigate("register")
                    }
                )
            }
            composable("register") {
                val registerViewModel: RegisterViewModel = viewModel(factory = factory)
                RegisterScreen(
                    viewModel = registerViewModel,
                    onRegisterSuccess = {
                        navController.navigate("home") {
                            popUpTo("login") { inclusive = true }
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }
            composable("home") {
                HomeScreen(
                    viewModel = mainViewModel,
                    onCourseClick = { course ->
                        navController.navigate("course_detail/${course.id}")
                    }
                )
            }
            composable("exams") {
                ExamsScreen(onExamClick = { examType ->
                    navController.navigate("mock_quiz/$examType")
                })
            }
            composable("profile") {
                ProfileScreen(mainViewModel, onLogout = {
                    auth.signOut()
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                })
            }
            composable("course_detail/{courseId}") { backStackEntry ->
                val courseId = backStackEntry.arguments?.getString("courseId")?.toIntOrNull() ?: 0
                val courses by mainViewModel.courses.collectAsState()
                val course = courses.find { it.id == courseId }
                
                course?.let {
                    CourseDetailScreen(
                        course = it,
                        onBack = { navController.popBackStack() },
                        onStartQuiz = {
                            navController.navigate("quiz/${it.id}")
                        }
                    )
                }
            }
            composable("quiz/{courseId}") { backStackEntry ->
                val courseId = backStackEntry.arguments?.getString("courseId")?.toIntOrNull() ?: 0
                val quizViewModel: QuizViewModel = viewModel(
                    factory = object : ViewModelProvider.Factory {
                        @Suppress("UNCHECKED_CAST")
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            return QuizViewModel(db.dao(), courseId) as T
                        }
                    }
                )
                
                val courses by mainViewModel.courses.collectAsState()
                val courseTitle = courses.find { it.id == courseId }?.title ?: "Práctica"
                
                QuizScreen(
                    viewModel = quizViewModel,
                    courseTitle = courseTitle,
                    onQuizComplete = { score ->
                        mainViewModel.addPoints(score * 10)
                        navController.popBackStack("home", inclusive = false)
                    },
                    onBack = { navController.popBackStack() }
                )
            }
            composable("mock_quiz/{examType}") { backStackEntry ->
                val examType = backStackEntry.arguments?.getString("examType") ?: ""
                val quizViewModel: QuizViewModel = viewModel(
                    factory = object : ViewModelProvider.Factory {
                        @Suppress("UNCHECKED_CAST")
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            return QuizViewModel(db.dao(), -1, examTitle = examType) as T
                        }
                    }
                )
                
                QuizScreen(
                    viewModel = quizViewModel,
                    courseTitle = examType,
                    onQuizComplete = { score ->
                        mainViewModel.addPoints(score * 20)
                        navController.popBackStack("exams", inclusive = false)
                    },
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    onCourseClick: (Course) -> Unit
) {
    val user by viewModel.user.collectAsState()
    val courses by viewModel.courses.collectAsState()
    var selectedCategory by remember { mutableStateOf("Todos") }
    val categories = listOf("Todos", "Matemática", "Letras", "Ciencias")

    val filteredCourses = if (selectedCategory == "Todos") {
        courses
    } else {
        courses.filter { it.category == selectedCategory }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("ESTUDIA FACIL", fontWeight = FontWeight.Black, letterSpacing = 2.sp) },
                actions = {
                    IconButton(onClick = { }) {
                        BadgedBox(badge = { Badge { Text("3") } }) {
                            Icon(Icons.Default.Notifications, "Notificaciones")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                WelcomeHeader(user?.name ?: "Estudiante", user?.points ?: 0)
            }

            item {
                Text(
                    "Categorías",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                LazyRow(
                    modifier = Modifier.padding(top = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categories) { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { selectedCategory = category },
                            label = { Text(category) },
                            leadingIcon = if (selectedCategory == category) {
                                { Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp)) }
                            } else null
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Cursos para ti",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = { }) {
                        Text("Ver todos")
                    }
                }
            }

            items(filteredCourses) { course ->
                M3CourseItem(course) { onCourseClick(course) }
            }
        }
    }
}

@Composable
fun WelcomeHeader(name: String, points: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        shape = RoundedCornerShape(32.dp)
    ) {
        Row(
            modifier = Modifier.padding(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "¡Hola, $name! 👋",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Tienes $points puntos de sabiduría",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(16.dp))
                LinearProgressIndicator(
                    progress = { (points % 1000) / 1000f },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.1f)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Surface(
                modifier = Modifier.size(64.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        "${(points / 1000) + 1}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun M3CourseItem(course: Course, onClick: () -> Unit) {
    ElevatedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp)
    ) {
        ListItem(
            headlineContent = { Text(course.title, fontWeight = FontWeight.Bold) },
            supportingContent = { Text(course.description, maxLines = 2, overflow = TextOverflow.Ellipsis) },
            leadingContent = {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            getIconForCourse(course.icon),
                            null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            },
            trailingContent = {
                Icon(Icons.AutoMirrored.Filled.ArrowForwardIos, null, modifier = Modifier.size(16.dp))
            },
            colors = ListItemDefaults.colors(containerColor = Color.Transparent)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamsScreen(onExamClick: (String) -> Unit) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Simulacros", fontWeight = FontWeight.Black) }) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            Text("Prepárate para la Universidad", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            
            val exams = listOf("Examen Admisión UNMSM", "Simulacro UNI", "Prueba de Aptitud")
            
            exams.forEach { exam ->
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    onClick = { onExamClick(exam) }
                ) {
                    ListItem(
                        headlineContent = { Text(exam, fontWeight = FontWeight.Bold) },
                        supportingContent = { Text("20 preguntas • 40 minutos") },
                        leadingContent = { Icon(Icons.AutoMirrored.Filled.Assignment, null) },
                        trailingContent = { Button(onClick = { onExamClick(exam) }) { Text("Iniciar") } }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(viewModel: MainViewModel, onLogout: () -> Unit) {
    val user by viewModel.user.collectAsState()
    var isEditing by remember { mutableStateOf(false) }
    
    // Edit States
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var birthDate by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("") }

    LaunchedEffect(user, isEditing) {
        if (isEditing && user != null) {
            firstName = user?.firstName ?: ""
            lastName = user?.lastName ?: ""
            birthDate = user?.birthDate ?: ""
            gender = user?.gender ?: ""
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            uri?.let {
                user?.let { u ->
                    viewModel.updateUserData(u.copy(profilePictureUrl = it.toString()))
                }
            }
        }
    )

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.BottomEnd) {
            Surface(
                modifier = Modifier
                    .size(120.dp)
                    .clickable { 
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                if (user?.profilePictureUrl != null) {
                    AsyncImage(
                        model = user?.profilePictureUrl,
                        contentDescription = "Profile Picture",
                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Person, null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            Surface(
                modifier = Modifier.size(32.dp).clip(CircleShape),
                color = MaterialTheme.colorScheme.primary,
                tonalElevation = 4.dp
            ) {
                Icon(
                    Icons.Default.CameraAlt, 
                    null, 
                    modifier = Modifier.padding(6.dp), 
                    tint = Color.White
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                user?.name ?: "Estudiante", 
                style = MaterialTheme.typography.headlineMedium, 
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = { isEditing = !isEditing }) {
                Icon(if (isEditing) Icons.Default.Close else Icons.Default.Edit, "Editar", tint = MaterialTheme.colorScheme.primary)
            }
        }
        Text(user?.email ?: "", style = MaterialTheme.typography.bodyLarge, color = Color.Gray)
        
        Spacer(modifier = Modifier.height(32.dp))
        
        if (isEditing) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = firstName,
                        onValueChange = { firstName = it },
                        label = { Text("Nombre") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = lastName,
                        onValueChange = { lastName = it },
                        label = { Text("Apellido") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    var showDatePicker by remember { mutableStateOf(false) }
                    val datePickerState = rememberDatePickerState()
                    
                    if (showDatePicker) {
                        DatePickerDialog(
                            onDismissRequest = { showDatePicker = false },
                            confirmButton = {
                                TextButton(onClick = {
                                    datePickerState.selectedDateMillis?.let { millis ->
                                        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                                        birthDate = sdf.format(Date(millis))
                                    }
                                    showDatePicker = false
                                }) { Text("OK") }
                            }
                        ) { DatePicker(state = datePickerState) }
                    }

                    OutlinedTextField(
                        value = birthDate,
                        onValueChange = { },
                        label = { Text("Nacimiento") },
                        modifier = Modifier.fillMaxWidth().clickable { showDatePicker = true },
                        enabled = false,
                        readOnly = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            disabledTextColor = MaterialTheme.colorScheme.onSurface,
                            disabledBorderColor = MaterialTheme.colorScheme.outline,
                            disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        trailingIcon = {
                            IconButton(onClick = { showDatePicker = true }) {
                                Icon(Icons.Default.CalendarMonth, null)
                            }
                        }
                    )
                    
                    var expanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = gender,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Sexo") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            listOf("Masculino", "Femenino", "Otro").forEach { selection ->
                                DropdownMenuItem(
                                    text = { Text(selection) },
                                    onClick = {
                                        gender = selection
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                    
                    Button(
                        onClick = {
                            user?.let { u ->
                                viewModel.updateUserData(u.copy(
                                    firstName = firstName,
                                    lastName = lastName,
                                    birthDate = birthDate,
                                    gender = gender
                                ))
                            }
                            isEditing = false
                        },
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                    ) {
                        Text("Guardar Cambios")
                    }
                }
            }
        } else {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    ProfileItem(Icons.Default.Email, "Correo", user?.email ?: "-")
                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                    ProfileItem(Icons.Default.Cake, "Nacimiento", user?.birthDate ?: "-")
                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                    ProfileItem(Icons.Default.Wc, "Sexo", user?.gender ?: "-")
                }
            }
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        if (!isEditing) {
            Button(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Cerrar Sesión")
            }
        }
    }
}

@Composable
fun ProfileItem(icon: ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelMedium, color = Color.Gray)
            Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourseDetailScreen(course: Course, onBack: () -> Unit, onStartQuiz: () -> Unit) {
    val scrollState = rememberScrollState()
    
    Scaffold { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.secondary
                            )
                        )
                    )
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .padding(16.dp)
                        .align(Alignment.TopStart)
                        .background(Color.Black.copy(alpha = 0.2f), CircleShape)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White)
                }

                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Surface(
                        modifier = Modifier.size(120.dp),
                        shape = RoundedCornerShape(32.dp),
                        color = Color.White.copy(alpha = 0.9f),
                        tonalElevation = 12.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                getIconForCourse(course.icon),
                                null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(70.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        course.title.uppercase(),
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 2.sp
                        ),
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        course.category,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-30).dp)
                    .clip(RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(24.dp)
            ) {
                // Info Card: Cost & Schedule
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    DetailInfoCard(
                        icon = Icons.Default.Payments,
                        label = "Costo",
                        value = course.price,
                        modifier = Modifier.weight(1f)
                    )
                    DetailInfoCard(
                        icon = Icons.Default.Schedule,
                        label = "Horario",
                        value = course.schedule,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                Text(
                    "Acerca de este curso",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    course.fullInfo,
                    style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 28.sp),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    "Lo que aprenderás",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    course.content,
                    style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 28.sp),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )

                Spacer(modifier = Modifier.height(40.dp))

                Button(
                    onClick = onStartQuiz,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
                ) {
                    Icon(Icons.Default.School, null)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        "COMENZAR APRENDIZAJE",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun DetailInfoCard(icon: ImageVector, label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Text(
                value, 
                style = MaterialTheme.typography.bodyMedium, 
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
    viewModel: QuizViewModel,
    courseTitle: String,
    onQuizComplete: (Int) -> Unit,
    onBack: () -> Unit
) {
    val state = viewModel.uiState

    if (state.isFinished) {
        AlertDialog(
            onDismissRequest = { },
            title = { Text("¡Práctica Terminada!") },
            text = { Text("Has acertado ${state.score} de ${state.questions.size} preguntas.") },
            confirmButton = {
                Button(onClick = { onQuizComplete(state.score) }) {
                    Text("Finalizar")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(courseTitle) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                    }
                }
            )
        }
    ) { padding ->
        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (state.questions.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No hay preguntas disponibles.")
            }
        } else {
            val currentQuestion = state.questions[state.currentQuestionIndex]
            
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LinearProgressIndicator(
                    progress = { (state.currentQuestionIndex + 1).toFloat() / state.questions.size },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape)
                )
                
                Spacer(modifier = Modifier.height(40.dp))
                
                Text(
                    currentQuestion.text,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height(40.dp))
                
                val options = listOf(
                    "A" to currentQuestion.optionA,
                    "B" to currentQuestion.optionB,
                    "C" to currentQuestion.optionC,
                    "D" to currentQuestion.optionD
                )
                
                options.forEach { (key, value) ->
                    val isSelected = state.selectedOption == key
                    OutlinedButton(
                        onClick = { viewModel.onOptionSelected(key) },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
                        )
                    ) {
                        Text(
                            "$key) $value",
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Start,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                
                Spacer(modifier = Modifier.weight(1f))
                
                Button(
                    onClick = { viewModel.nextQuestion() },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    enabled = state.selectedOption != null,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(if (state.currentQuestionIndex == state.questions.size - 1) "FINALIZAR" else "SIGUIENTE")
                }
            }
        }
    }
}

fun getIconForCourse(iconName: String): ImageVector {
    return when (iconName) {
        "calculate" -> Icons.Default.Calculate
        "menu_book" -> Icons.AutoMirrored.Filled.MenuBook
        "language" -> Icons.Default.Language
        "science" -> Icons.Default.Science
        "public" -> Icons.Default.Public
        "history_edu" -> Icons.Default.HistoryEdu
        "groups" -> Icons.Default.Groups
        "fitness_center" -> Icons.Default.FitnessCenter
        "palette" -> Icons.Default.Palette
        "church" -> Icons.Default.Church
        "work" -> Icons.Default.Work
        else -> Icons.Default.Book
    }
}
