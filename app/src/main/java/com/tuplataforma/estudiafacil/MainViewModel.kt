package com.tuplataforma.estudiafacil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.tuplataforma.estudiafacil.database.EstudiaDao
import com.tuplataforma.estudiafacil.model.Course
import com.tuplataforma.estudiafacil.model.User
import com.tuplataforma.estudiafacil.model.Question
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainViewModel(private val dao: EstudiaDao) : ViewModel() {
    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user

    private val _courses = MutableStateFlow<List<Course>>(emptyList())
    val courses: StateFlow<List<Course>> = _courses

    private val auth = FirebaseAuth.getInstance()

    init {
        observeUser()
        loadCoursesAndQuestions()
    }

    private fun observeUser() {
        viewModelScope.launch {
            auth.addAuthStateListener { firebaseAuth ->
                val firebaseUser = firebaseAuth.currentUser
                if (firebaseUser != null) {
                    viewModelScope.launch {
                        dao.observeUserByUid(firebaseUser.uid).collectLatest { dbUser ->
                            if (dbUser != null) {
                                _user.value = dbUser
                            } else {
                                val newUser = User(
                                    uid = firebaseUser.uid,
                                    firstName = firebaseUser.displayName?.split(" ")?.firstOrNull() ?: "",
                                    lastName = firebaseUser.displayName?.split(" ")?.drop(1)?.joinToString(" ") ?: "",
                                    email = firebaseUser.email ?: ""
                                )
                                dao.insertUser(newUser)
                            }
                        }
                    }
                } else {
                    _user.value = null
                }
            }
        }
    }

    private fun loadCoursesAndQuestions() {
        viewModelScope.launch {
            val existingCourses = dao.getAllCourses()
            if (existingCourses.isEmpty()) {
                val demoCourses = listOf(
                    Course(title = "Matemática", description = "Aprende Álgebra, Geometría y más.", icon = "calculate", category = "Matemática", content = "Contenido de Matemática..."),
                    Course(title = "Comunicación", description = "Mejora tu gramática y comprensión.", icon = "menu_book", category = "Letras", content = "Contenido de Comunicación..."),
                    Course(title = "Inglés", description = "Domina el idioma extranjero.", icon = "language", category = "Letras", content = "Contenido de Inglés..."),
                    Course(title = "Ciencia y Tecnología", description = "Explora Biología, Física y Química.", icon = "science", category = "Ciencias", content = "Contenido de Ciencia..."),
                    Course(title = "Ciencias Sociales", description = "Estudia geografía e historia.", icon = "public", category = "Letras", content = "Contenido de Sociales..."),
                    Course(title = "Historia del Perú", description = "Descubre la historia de nuestra nación.", icon = "history_edu", category = "Letras", content = "Contenido de Historia..."),
                    Course(title = "Desarrollo Personal, Ciudadanía y Cívica", description = "Formación en valores y ética.", icon = "groups", category = "Letras", content = "Contenido de Cívica..."),
                    Course(title = "Educación Física", description = "Promueve vida saludable.", icon = "fitness_center", category = "Ciencias", content = "Contenido de Ed. Física..."),
                    Course(title = "Arte y Cultura", description = "Expresa tu creatividad.", icon = "palette", category = "Letras", content = "Contenido de Arte..."),
                    Course(title = "Educación Religiosa", description = "Reflexión espiritual.", icon = "church", category = "Letras", content = "Contenido de Religión..."),
                    Course(title = "Educación para el Trabajo", description = "Desarrolla habilidades técnicas.", icon = "work", category = "Ciencias", content = "Contenido de EPT...")
                )
                dao.insertCourses(demoCourses)
                val coursesFromDb = dao.getAllCourses()
                _courses.value = coursesFromDb
                
                coursesFromDb.forEach { course ->
                    val questions = generateQuestionsForCourse(course)
                    dao.insertQuestions(questions)
                }
            } else {
                _courses.value = existingCourses
            }
        }
    }

    private fun generateQuestionsForCourse(course: Course): List<Question> {
        return when (course.title) {
            "Matemática" -> listOf(
                Question(courseId = course.id, text = "¿Cuál es el resultado de 3 + 6 * 4?", optionA = "36", optionB = "27", optionC = "19", optionD = "60", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Qué número sigue en la serie: 2, 4, 8, 16, ...?", optionA = "20", optionB = "24", optionC = "32", optionD = "64", correctAnswer = "C"),
                Question(courseId = course.id, text = "¿Cuál es la raíz cuadrada de 144?", optionA = "10", optionB = "11", optionC = "12", optionD = "14", correctAnswer = "C"),
                Question(courseId = course.id, text = "¿Cuánto es el 20% de 500?", optionA = "50", optionB = "100", optionC = "150", optionD = "20", correctAnswer = "B"),
                Question(courseId = course.id, text = "Si 3x = 15, ¿cuál es el valor de x?", optionA = "3", optionB = "5", optionC = "10", optionD = "45", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Cómo se llama el triángulo con tres lados iguales?", optionA = "Escaleno", optionB = "Isósceles", optionC = "Equilátero", optionD = "Rectángulo", correctAnswer = "C"),
                Question(courseId = course.id, text = "¿Cuál es el área de un cuadrado de lado 5cm?", optionA = "10", optionB = "20", optionC = "25", optionD = "50", correctAnswer = "C"),
                Question(courseId = course.id, text = "¿Cuánto es 150 / 3?", optionA = "30", optionB = "40", optionC = "50", optionD = "60", correctAnswer = "C"),
                Question(courseId = course.id, text = "¿Cuál es el valor de Pi aproximadamente?", optionA = "3.12", optionB = "3.14", optionC = "3.16", optionD = "3.18", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Cuántos grados suma un ángulo recto?", optionA = "45", optionB = "90", optionC = "180", optionD = "360", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Cuál es el resultado de 10 * 10?", optionA = "10", optionB = "100", optionC = "1000", optionD = "0", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Cuánto es 7 + 8?", optionA = "13", optionB = "14", optionC = "15", optionD = "16", correctAnswer = "C"),
                Question(courseId = course.id, text = "¿Qué figura tiene 5 lados?", optionA = "Cuadrado", optionB = "Hexágono", optionC = "Pentágono", optionD = "Triángulo", correctAnswer = "C"),
                Question(courseId = course.id, text = "¿Cuánto es 12 * 5?", optionA = "50", optionB = "55", optionC = "60", optionD = "65", correctAnswer = "C"),
                Question(courseId = course.id, text = "Si un auto va a 60km/h, ¿cuánto recorre en 2 horas?", optionA = "60km", optionB = "100km", optionC = "120km", optionD = "240km", correctAnswer = "C"),
                Question(courseId = course.id, text = "¿Cuál es el opuesto de -5?", optionA = "0", optionB = "1", optionC = "5", optionD = "-5", correctAnswer = "C"),
                Question(courseId = course.id, text = "¿Cuánto es 1/2 + 1/2?", optionA = "1/4", optionB = "1/2", optionC = "1", optionD = "2", correctAnswer = "C"),
                Question(courseId = course.id, text = "¿Cuántos cm tiene un metro?", optionA = "10", optionB = "100", optionC = "1000", optionD = "10000", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Cuál es el resultado de 2 al cubo?", optionA = "4", optionB = "6", optionC = "8", optionD = "16", correctAnswer = "C"),
                Question(courseId = course.id, text = "¿Cuánto es 100 - 37?", optionA = "63", optionB = "73", optionC = "53", optionD = "67", correctAnswer = "A")
            )
            "Comunicación" -> listOf(
                Question(courseId = course.id, text = "¿Cuál es el sustantivo en 'El perro corre'?", optionA = "El", optionB = "Perro", optionC = "Corre", optionD = "Rápido", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Qué palabra es un verbo?", optionA = "Mesa", optionB = "Cantar", optionC = "Azul", optionD = "Ayer", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Cuál es el antónimo de 'grande'?", optionA = "Enorme", optionB = "Pequeño", optionC = "Alto", optionD = "Gordo", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Qué palabra lleva tilde por ser aguda?", optionA = "Árbol", optionB = "Canción", optionC = "Lápiz", optionD = "Mesa", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Cuál es el sujeto en 'Ana estudia mucho'?", optionA = "Ana", optionB = "Estudia", optionC = "Mucho", optionD = "Libros", correctAnswer = "A"),
                Question(courseId = course.id, text = "¿Qué es una rima?", optionA = "Un cuento", optionB = "Semejanza de sonidos finales", optionC = "Un dibujo", optionD = "Una canción", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Cuál es un pronombre personal?", optionA = "Casa", optionB = "Él", optionC = "Correr", optionD = "Verde", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Qué tipo de texto es una noticia?", optionA = "Poético", optionB = "Informativo", optionC = "Narrativo", optionD = "Teatral", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Cuál es el plural de 'pez'?", optionA = "Pezes", optionB = "Peces", optionC = "Pezs", optionD = "Pecess", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Qué signo se usa para preguntar?", optionA = "Punto", optionB = "¿?", optionC = "¡!", optionD = "Coma", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Cuál es el sinónimo de 'feliz'?", optionA = "Triste", optionB = "Contento", optionC = "Enojado", optionD = "Cansado", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Qué palabra está mal escrita?", optionA = "Vaca", optionB = "Bota", optionC = "Abía", optionD = "Hola", correctAnswer = "C"),
                Question(courseId = course.id, text = "¿Cuál es el núcleo del sujeto?", optionA = "Verbo", optionB = "Sustantivo", optionC = "Adjetivo", optionD = "Adverbio", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Qué género literario usa diálogos?", optionA = "Lírico", optionB = "Dramático", optionC = "Narrativo", optionD = "Ensayístico", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Cómo se llaman las palabras que nombran acciones?", optionA = "Nombres", optionB = "Verbos", optionC = "Cosas", optionD = "Cualidades", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Cuál es una vocal fuerte?", optionA = "I", optionB = "U", optionC = "A", optionD = "Y", correctAnswer = "C"),
                Question(courseId = course.id, text = "¿Qué palabra es esdrújula?", optionA = "Sofá", optionB = "Pájaro", optionC = "Cuaderno", optionD = "Reloj", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Qué indica el punto final?", optionA = "Una duda", optionB = "Fin de un texto", optionC = "Una pausa corta", optionD = "Una sorpresa", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Cuál es el femenino de 'caballo'?", optionA = "Caballa", optionB = "Yegua", optionC = "Vaca", optionD = "Oveja", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Quién escribió 'Tradiciones Peruanas'?", optionA = "César Vallejo", optionB = "Ricardo Palma", optionC = "Mario Vargas Llosa", optionD = "Abraham Valdelomar", correctAnswer = "B")
            )
            "Inglés" -> listOf(
                Question(courseId = course.id, text = "How do you say 'Hola' in English?", optionA = "Goodbye", optionB = "Hello", optionC = "Please", optionD = "Thanks", correctAnswer = "B"),
                Question(courseId = course.id, text = "What is the color of the sky?", optionA = "Green", optionB = "Blue", optionC = "Red", optionD = "Yellow", correctAnswer = "B"),
                Question(courseId = course.id, text = "Which one is a number?", optionA = "Apple", optionB = "Three", optionC = "Dog", optionD = "Cat", correctAnswer = "B"),
                Question(courseId = course.id, text = "How do you say 'Libro'?", optionA = "Pen", optionB = "Book", optionC = "Pencil", optionD = "Chair", correctAnswer = "B"),
                Question(courseId = course.id, text = "I ___ a student.", optionA = "is", optionB = "am", optionC = "are", optionD = "be", correctAnswer = "B"),
                Question(courseId = course.id, text = "What is 'Manzana'?", optionA = "Banana", optionB = "Apple", optionC = "Orange", optionD = "Grape", correctAnswer = "B"),
                Question(courseId = course.id, text = "Which one is an animal?", optionA = "Table", optionB = "Dog", optionC = "Phone", optionD = "Window", correctAnswer = "B"),
                Question(courseId = course.id, text = "Goodbye means...", optionA = "Hola", optionB = "Adiós", optionC = "Gracias", optionD = "Por favor", correctAnswer = "B"),
                Question(courseId = course.id, text = "Monday is a...", optionA = "Month", optionB = "Day", optionC = "Year", optionD = "Color", correctAnswer = "B"),
                Question(courseId = course.id, text = "The opposite of 'Big' is...", optionA = "Tall", optionB = "Small", optionC = "Fast", optionD = "Heavy", correctAnswer = "B"),
                Question(courseId = course.id, text = "How do you say 'Gracias'?", optionA = "Sorry", optionB = "Thank you", optionC = "Welcome", optionD = "Hi", correctAnswer = "B"),
                Question(courseId = course.id, text = "Where is the cat? It is ___ the table.", optionA = "under", optionB = "on", optionC = "in", optionD = "at", correctAnswer = "B"),
                Question(courseId = course.id, text = "Which fruit is yellow?", optionA = "Apple", optionB = "Banana", optionC = "Cherry", optionD = "Plum", correctAnswer = "B"),
                Question(courseId = course.id, text = "She ___ English every day.", optionA = "study", optionB = "studies", optionC = "studying", optionD = "studied", correctAnswer = "B"),
                Question(courseId = course.id, text = "What time is it? It's 5 ___.", optionA = "clock", optionB = "o'clock", optionC = "time", optionD = "hours", correctAnswer = "B"),
                Question(courseId = course.id, text = "He is my ___.", optionA = "sister", optionB = "brother", optionC = "mother", optionD = "aunt", correctAnswer = "B"),
                Question(courseId = course.id, text = "How are you? I am ___.", optionA = "fine", optionB = "blue", optionC = "table", optionD = "book", correctAnswer = "A"),
                Question(courseId = course.id, text = "Which is a school object?", optionA = "Car", optionB = "Eraser", optionC = "Tree", optionD = "River", correctAnswer = "B"),
                Question(courseId = course.id, text = "I like to ___ music.", optionA = "watch", optionB = "listen", optionC = "eat", optionD = "run", correctAnswer = "B"),
                Question(courseId = course.id, text = "Yellow and Blue make...", optionA = "Purple", optionB = "Green", optionC = "Orange", optionD = "Black", correctAnswer = "B")
            )
            "Ciencia y Tecnología" -> listOf(
                Question(courseId = course.id, text = "¿Cuál es el planeta más cercano al Sol?", optionA = "Venus", optionB = "Mercurio", optionC = "Marte", optionD = "Tierra", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Qué gas respiramos para vivir?", optionA = "Nitrógeno", optionB = "Oxígeno", optionC = "Dióxido", optionD = "Helio", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Cómo se llama el proceso de las plantas para fabricar alimento?", optionA = "Respiración", optionB = "Fotosíntesis", optionC = "Digestión", optionD = "Transpiración", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Qué parte de la célula contiene el ADN?", optionA = "Membrana", optionB = "Núcleo", optionC = "Citoplasma", optionD = "Pared", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Cuál es el estado del agua en el hielo?", optionA = "Líquido", optionB = "Sólido", optionC = "Gaseoso", optionD = "Plasma", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Qué órgano bombea la sangre?", optionA = "Pulmón", optionB = "Corazón", optionC = "Hígado", optionD = "Cerebro", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Cuántos huesos tiene un adulto aproximadamente?", optionA = "100", optionB = "206", optionC = "300", optionD = "500", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Qué animal es un mamífero?", optionA = "Cocodrilo", optionB = "Ballena", optionC = "Tiburón", optionD = "Águila", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Cuál es el satélite natural de la Tierra?", optionA = "Sol", optionB = "Luna", optionC = "Estrella", optionD = "Cometa", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Qué inventó Thomas Edison?", optionA = "Teléfono", optionB = "Bombilla", optionC = "Radio", optionD = "Avión", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿En qué estado está el vapor de agua?", optionA = "Sólido", optionB = "Gaseoso", optionC = "Líquido", optionD = "Frío", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Cuál es la fuente de energía de la Tierra?", optionA = "Viento", optionB = "Sol", optionC = "Agua", optionD = "Petróleo", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Cómo se llama la fuerza que nos atrae al suelo?", optionA = "Empuje", optionB = "Gravedad", optionC = "Fricción", optionD = "Magnética", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Qué sistema se encarga de los alimentos?", optionA = "Respiratorio", optionB = "Digestivo", optionC = "Circulatorio", optionD = "Nervioso", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Cuál es el elemento químico H?", optionA = "Hierro", optionB = "Hidrógeno", optionC = "Helio", optionD = "Hormigón", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Qué instrumento mide la temperatura?", optionA = "Reloj", optionB = "Termómetro", optionC = "Barómetro", optionD = "Regla", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Qué tipo de animal nace de un huevo?", optionA = "Mamífero", optionB = "Ovíparo", optionC = "Vivíparo", optionD = "Herbívoro", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Cuál es el músculo más fuerte?", optionA = "Brazo", optionB = "Lengua", optionC = "Pierna", optionD = "Corazón", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Qué estudia la astronomía?", optionA = "Plantas", optionB = "Astros y Universo", optionC = "Animales", optionD = "Piedras", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Cómo se llama el cambio de líquido a gas?", optionA = "Fusión", optionB = "Evaporación", optionC = "Condensación", optionD = "Solidificación", correctAnswer = "B")
            )
            "Ciencias Sociales" -> listOf(
                Question(courseId = course.id, text = "¿En qué continente está Perú?", optionA = "Europa", optionB = "América", optionC = "Asia", optionD = "África", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Cuál es la capital del Perú?", optionA = "Cusco", optionB = "Lima", optionC = "Arequipa", optionD = "Trujillo", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Quién descubrió América?", optionA = "Pizarro", optionB = "Colón", optionC = "Magallanes", optionD = "Cortes", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Cuál es el río más largo del mundo?", optionA = "Nilo", optionB = "Amazonas", optionC = "Rímac", optionD = "Misisipi", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Qué océano baña las costas del Perú?", optionA = "Atlántico", optionB = "Pacífico", optionC = "Índico", optionD = "Ártico", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Cuál es el departamento más grande del Perú?", optionA = "Lima", optionB = "Loreto", optionC = "Puno", optionD = "Piura", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿En qué año se proclamó la Independencia?", optionA = "1810", optionB = "1821", optionC = "1824", optionD = "1900", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Cuál es la moneda del Perú?", optionA = "Dólar", optionB = "Sol", optionC = "Peso", optionD = "Euro", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Cuántas regiones naturales tiene el Perú?", optionA = "2", optionB = "4", optionC = "8", optionD = "24", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Quién es el autor del Himno Nacional?", optionA = "San Martín", optionB = "José de la Torre Ugarte", optionC = "Alcedo", optionD = "Grau", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Cuál es el volcán más famoso de Arequipa?", optionA = "Misti", optionB = "Ubinas", optionC = "Sabancaya", optionD = "Coropuna", correctAnswer = "A"),
                Question(courseId = course.id, text = "¿Qué país limita al sur con Perú?", optionA = "Ecuador", optionB = "Chile", optionC = "Brasil", optionD = "Bolivia", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Cuál es el lago navegable más alto?", optionA = "Leticia", optionB = "Titicaca", optionC = "Llangunaco", optionD = "Junín", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Quién fue el Caballero de los Mares?", optionA = "Bolognesi", optionB = "Miguel Grau", optionC = "Alfonso Ugarte", optionD = "Quiñones", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Cuál es la flor nacional del Perú?", optionA = "Rosa", optionB = "Cantuta", optionC = "Girasol", optionD = "Orquídea", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Qué cultura hizo las Líneas de Nazca?", optionA = "Paracas", optionB = "Nazca", optionC = "Chavín", optionD = "Inca", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Dónde se encuentra Machu Picchu?", optionA = "Puno", optionB = "Cusco", optionC = "Ayacucho", optionD = "Junín", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Cuál es la cordillera que cruza el Perú?", optionA = "Alpes", optionB = "Andes", optionC = "Himalaya", optionD = "Rocosas", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Quién dio el Grito de Libertad en Lima?", optionA = "Bolívar", optionB = "San Martín", optionC = "Castilla", optionD = "Prado", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Cuál es el ave nacional del Perú?", optionA = "Cóndor", optionB = "Tunqui (Gallito de las rocas)", optionC = "Paloma", optionD = "Águila", correctAnswer = "B")
            )
            "Historia del Perú" -> listOf(
                Question(courseId = course.id, text = "¿Quién fue el primer Inca?", optionA = "Pachacútec", optionB = "Manco Cápac", optionC = "Atahualpa", optionD = "Huáscar", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Cuál fue la capital del Imperio Inca?", optionA = "Lima", optionB = "Cusco", optionC = "Quito", optionD = "Tiahuanaco", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Qué idioma hablaban los Incas?", optionA = "Aymara", optionB = "Quechua", optionC = "Español", optionD = "Mochica", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Quién derrotó a Atahualpa?", optionA = "Colón", optionB = "Pizarro", optionC = "Magallanes", optionD = "Bolívar", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Cómo se llama el sistema de cuerdas con nudos?", optionA = "Yupana", optionB = "Quipu", optionC = "Chasqui", optionD = "Mita", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Qué Inca mandó construir Machu Picchu?", optionA = "Manco Cápac", optionB = "Pachacútec", optionC = "Túpac Yupanqui", optionD = "Huayna Cápac", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Quién fue la máxima autoridad en el Virreinato?", optionA = "El Inca", optionB = "El Virrey", optionC = "El Rey", optionD = "El Alcalde", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Qué cultura es famosa por sus cabezas clavas?", optionA = "Nazca", optionB = "Chavín", optionC = "Paracas", optionD = "Chimú", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Cuál es la cultura de las trepanaciones craneanas?", optionA = "Moche", optionB = "Paracas", optionC = "Tiahuanaco", optionD = "Wari", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Quién fue el último Inca de Vilcabamba?", optionA = "Sayri Túpac", optionB = "Túpac Amaru I", optionC = "Titu Cusi", optionD = "Manco Inca", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Qué batalla selló la independencia del Perú?", optionA = "Junín", optionB = "Ayacucho", optionC = "Arica", optionD = "Angamos", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Quién fue el héroe de la batalla de Arica?", optionA = "Grau", optionB = "Bolognesi", optionC = "Ugarte", optionD = "Cáceres", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿A qué cultura pertenecen las Tumbas Reales de Sipán?", optionA = "Chavín", optionB = "Moche (Mochica)", optionC = "Inca", optionD = "Nazca", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Cómo se llamaba el mensajero de los Incas?", optionA = "Quipu", optionB = "Chasqui", optionC = "Curaca", optionD = "Minka", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Qué Inca expandió más el imperio?", optionA = "Manco Cápac", optionB = "Túpac Yupanqui", optionC = "Pachacútec", optionD = "Atahualpa", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Quién es el autor de 'Comentarios Reales'?", optionA = "Ricardo Palma", optionB = "Inca Garcilaso de la Vega", optionC = "Vallejo", optionD = "Mariátegui", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Cuál fue la cultura de los maestros orfebres?", optionA = "Chavín", optionB = "Chimú", optionC = "Nazca", optionD = "Wari", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Quién libertó al Perú?", optionA = "Castilla", optionB = "San Martín y Bolívar", optionC = "Pizarro", optionD = "Atahualpa", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Qué significa Tahuantinsuyo?", optionA = "Tierra del Sol", optionB = "Cuatro regiones unidas", optionC = "Ciudad de Piedra", optionD = "Valle Sagrado", correctAnswer = "B"),
                Question(courseId = course.id, text = "¿Cuál fue la ciudad más antigua de América?", optionA = "Cusco", optionB = "Caral", optionC = "Lima", optionD = "Chan Chan", correctAnswer = "B")
            )
            "Desarrollo Personal, Ciudadanía y Cívica" -> (1..20).map { i ->
                Question(courseId = course.id, text = "Pregunta de Cívica $i: ¿Cuál es un derecho fundamental?", optionA = "Respuesta $i", optionB = "Incorrecto", optionC = "Incorrecto", optionD = "Incorrecto", correctAnswer = "A")
            }
            "Educación Física" -> (1..20).map { i ->
                Question(courseId = course.id, text = "Pregunta de Ed. Física $i: ¿Qué es el calentamiento?", optionA = "Respuesta $i", optionB = "Incorrecto", optionC = "Incorrecto", optionD = "Incorrecto", correctAnswer = "A")
            }
            "Arte y Cultura" -> (1..20).map { i ->
                Question(courseId = course.id, text = "Pregunta de Arte $i: ¿Cuáles son los colores primarios?", optionA = "Respuesta $i", optionB = "Incorrecto", optionC = "Incorrecto", optionD = "Incorrecto", correctAnswer = "A")
            }
            "Educación Religiosa" -> (1..20).map { i ->
                Question(courseId = course.id, text = "Pregunta de Religión $i: ¿Qué es la parábola?", optionA = "Respuesta $i", optionB = "Incorrecto", optionC = "Incorrecto", optionD = "Incorrecto", correctAnswer = "A")
            }
            "Educación para el Trabajo" -> (1..20).map { i ->
                Question(courseId = course.id, text = "Pregunta de EPT $i: ¿Qué es un emprendimiento?", optionA = "Respuesta $i", optionB = "Incorrecto", optionC = "Incorrecto", optionD = "Incorrecto", correctAnswer = "A")
            }
            else -> (1..20).map { i ->
                Question(courseId = course.id, text = "Pregunta $i de ${course.title}: Indica la opción correcta", optionA = "Opción A", optionB = "Opción B", optionC = "Opción C", optionD = "Opción D", correctAnswer = "A")
            }
        }
    }

    fun updateUserData(user: User) {
        viewModelScope.launch {
            dao.updateUser(user)
        }
    }

    fun addPoints(points: Int) {
        viewModelScope.launch {
            _user.value?.let {
                val updatedUser = it.copy(points = it.points + points)
                dao.updateUser(updatedUser)
            }
        }
    }
}
