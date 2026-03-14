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
            // LIMPIEZA TOTAL: Si detectamos CUALQUIER texto con "Pregunta" o si falta el curso de Simulacros, reseteamos.
            val hasOldQuestions = existingCourses.any { course ->
                dao.getQuestionsForCourse(course.id).any { it.text.contains("Pregunta") || it.text.contains("#") }
            }
            val hasMockCourse = existingCourses.any { it.category == "MOCK" }

            if (hasOldQuestions || !hasMockCourse) {
                dao.deleteAllQuestions()
                dao.deleteAllCourses()
            }

            val coursesAfterCheck = dao.getAllCourses()
            if (coursesAfterCheck.isEmpty()) {
                val demoCourses = listOf(
                    Course(title = "Matemática", description = "Álgebra y Geometría.", icon = "calculate", category = "Matemática", content = "Lógica matemática.", schedule = "Lun-Mie-Vie 4-6 PM", price = "S/ 120", fullInfo = "Cálculo y razonamiento."),
                    Course(title = "Comunicación", description = "Gramática y textos.", icon = "menu_book", category = "Letras", content = "Comprensión lectora.", schedule = "Mar-Jue 3-5 PM", price = "S/ 100", fullInfo = "Ortografía y literatura."),
                    Course(title = "Inglés", description = "Idioma extranjero.", icon = "language", category = "Letras", content = "Inglés interactivo.", schedule = "Sáb 9 AM-1 PM", price = "S/ 150", fullInfo = "Niveles A1 a B2."),
                    Course(title = "Ciencia y Tecnología", description = "Biología y Física.", icon = "science", category = "Ciencias", content = "Método científico.", schedule = "Lun-Jue 5-7 PM", price = "S/ 130", fullInfo = "Estudio de la vida y materia."),
                    Course(title = "Ciencias Sociales", description = "Geografía e Historia.", icon = "public", category = "Letras", content = "Geografía mundial.", schedule = "Mie-Vie 3-5 PM", price = "Gratis", fullInfo = "Sistemas económicos y sociales."),
                    Course(title = "Historia del Perú", description = "Historia nacional.", icon = "history_edu", category = "Letras", content = "Culturas pre-incas.", schedule = "Mar 4-7 PM", price = "S/ 90", fullInfo = "Hitos históricos peruanos."),
                    Course(title = "SIMULACRO_OFICIAL", description = "Preguntas exclusivas de admisión.", icon = "quiz", category = "MOCK", content = "Simulacro completo.", schedule = "Todo el día", price = "Gratis", fullInfo = "Preguntas de nivel avanzado tipo examen de admisión.")
                )
                dao.insertCourses(demoCourses)
                val newCourses = dao.getAllCourses()
                _courses.value = newCourses.filter { it.category != "MOCK" }
                
                newCourses.forEach { course ->
                    dao.insertQuestions(generateQuestionsForCourse(course))
                }
            } else {
                _courses.value = coursesAfterCheck.filter { it.category != "MOCK" }
            }
        }
    }

    private fun generateQuestionsForCourse(course: Course): List<Question> {
        val q = mutableListOf<Question>()
        if (course.category == "MOCK") {
            // 20 Preguntas totalmente DIFERENTES y SIN NÚMEROS en el texto
            q.add(Question(courseId = course.id, text = "¿Cuál es la función principal de la mitocondria?", optionA = "Energía", optionB = "Digestión", optionC = "Soporte", optionD = "Excreción", correctAnswer = "A"))
            q.add(Question(courseId = course.id, text = "¿En qué año se firmó la capitulación de Ayacucho?", optionA = "1821", optionB = "1824", optionC = "1879", optionD = "1929", correctAnswer = "B"))
            q.add(Question(courseId = course.id, text = "Calcula el valor de 'x' si 2x + 10 = 40", optionA = "10", optionB = "15", optionC = "20", optionD = "25", correctAnswer = "B"))
            q.add(Question(courseId = course.id, text = "¿Cuál es el antónimo de 'Efemérito'?", optionA = "Breve", optionB = "Duradero", optionC = "Rápido", optionD = "Pequeño", correctAnswer = "B"))
            q.add(Question(courseId = course.id, text = "¿Qué elemento químico tiene el símbolo Au?", optionA = "Plata", optionB = "Oro", optionC = "Cobre", optionD = "Hierro", correctAnswer = "B"))
            q.add(Question(courseId = course.id, text = "¿Quién es el autor de 'Los Heraldos Negros'?", optionA = "Ricardo Palma", optionB = "César Vallejo", optionC = "Ciro Alegría", optionD = "Vargas Llosa", correctAnswer = "B"))
            q.add(Question(courseId = course.id, text = "Si un triángulo tiene ángulos de 90° y 45°, ¿cuánto mide el tercero?", optionA = "30°", optionB = "45°", optionC = "60°", optionD = "90°", correctAnswer = "B"))
            q.add(Question(courseId = course.id, text = "¿Cuál es el hueso más largo del cuerpo humano?", optionA = "Radio", optionB = "Fémur", optionC = "Tibia", optionD = "Húmero", correctAnswer = "B"))
            q.add(Question(courseId = course.id, text = "¿Qué corriente libertadora independizó al Perú por el Sur?", optionA = "Bolívar", optionB = "San Martín", optionC = "Sucre", optionD = "Castilla", correctAnswer = "B"))
            q.add(Question(courseId = course.id, text = "Translate: 'The cat is on the table'", optionA = "El gato corre", optionB = "El gato está en la mesa", optionC = "La mesa es roja", optionD = "Mesa de gato", correctAnswer = "B"))
            q.add(Question(courseId = course.id, text = "¿Cuál es la capital de Francia?", optionA = "Londres", optionB = "París", optionC = "Madrid", optionD = "Roma", correctAnswer = "B"))
            q.add(Question(courseId = course.id, text = "¿Qué planeta es conocido como el planeta rojo?", optionA = "Venus", optionB = "Marte", optionC = "Saturno", optionD = "Neptuno", correctAnswer = "B"))
            q.add(Question(courseId = course.id, text = "¿Cuántos continentes existen?", optionA = "4", optionB = "5", optionC = "6", optionD = "7", correctAnswer = "C"))
            q.add(Question(courseId = course.id, text = "¿Cuál es el océano más grande?", optionA = "Atlántico", optionB = "Pacífico", optionC = "Índico", optionD = "Ártico", correctAnswer = "B"))
            q.add(Question(courseId = course.id, text = "¿Quién pintó la Mona Lisa?", optionA = "Picasso", optionB = "Da Vinci", optionC = "Dalí", optionD = "Botero", correctAnswer = "B"))
            q.add(Question(courseId = course.id, text = "¿Cuál es la moneda de Japón?", optionA = "Dólar", optionB = "Yen", optionC = "Euro", optionD = "Sol", correctAnswer = "B"))
            q.add(Question(courseId = course.id, text = "¿En qué país se encuentran las pirámides de Giza?", optionA = "México", optionB = "Egipto", optionC = "China", optionD = "Perú", correctAnswer = "B"))
            q.add(Question(courseId = course.id, text = "¿Cuál es el metal más caro del mundo?", optionA = "Oro", optionB = "Rodio", optionC = "Platino", optionD = "Plata", correctAnswer = "B"))
            q.add(Question(courseId = course.id, text = "¿Qué idioma se habla en Brasil?", optionA = "Español", optionB = "Portugués", optionC = "Francés", optionD = "Inglés", correctAnswer = "B"))
            q.add(Question(courseId = course.id, text = "¿Quién escribió 'Cien años de soledad'?", optionA = "Neruda", optionB = "García Márquez", optionC = "Borges", optionD = "Mistral", correctAnswer = "B"))
            return q
        }

        when (course.title) {
            "Matemática" -> {
                q.add(Question(courseId = course.id, text = "¿Cuál es el resultado de 3 + 6 * 4?", optionA = "36", optionB = "27", optionC = "19", optionD = "60", correctAnswer = "B"))
                q.add(Question(courseId = course.id, text = "¿Qué número sigue en la serie: 2, 4, 8, 16...?", optionA = "20", optionB = "24", optionC = "32", optionD = "64", correctAnswer = "C"))
                q.add(Question(courseId = course.id, text = "¿Cuál es la raíz cuadrada de 144?", optionA = "10", optionB = "11", optionC = "12", optionD = "14", correctAnswer = "C"))
                q.add(Question(courseId = course.id, text = "¿Cuánto es el 20% de 500?", optionA = "50", optionB = "100", optionC = "150", optionD = "200", correctAnswer = "B"))
                q.add(Question(courseId = course.id, text = "Si 3x = 15, ¿cuánto vale x?", optionA = "3", optionB = "5", optionC = "10", optionD = "45", correctAnswer = "B"))
                q.add(Question(courseId = course.id, text = "¿Cómo se llama el triángulo de 3 lados iguales?", optionA = "Isósceles", optionB = "Equilátero", optionC = "Escaleno", optionD = "Rectángulo", correctAnswer = "B"))
                q.add(Question(courseId = course.id, text = "¿Cuántos grados suma un ángulo recto?", optionA = "45", optionB = "90", optionC = "180", optionD = "360", correctAnswer = "B"))
                q.add(Question(courseId = course.id, text = "¿Cuál es el área de un cuadrado de lado 4?", optionA = "8", optionB = "12", optionC = "16", optionD = "20", correctAnswer = "C"))
                q.add(Question(courseId = course.id, text = "¿Cuál es el valor de Pi aproximadamente?", optionA = "3.12", optionB = "3.14", optionC = "3.16", optionD = "3.18", correctAnswer = "B"))
                q.add(Question(courseId = course.id, text = "Resultado de 100 / 4:", optionA = "20", optionB = "25", optionC = "30", optionD = "50", correctAnswer = "B"))
            }
            "Ciencia y Tecnología" -> {
                q.add(Question(courseId = course.id, text = "¿Qué gas es esencial para la respiración humana?", optionA = "Nitrógeno", optionB = "Oxígeno", optionC = "Helio", optionD = "Hidrógeno", correctAnswer = "B"))
                q.add(Question(courseId = course.id, text = "¿Cuál es el planeta más grande del sistema solar?", optionA = "Marte", optionB = "Júpiter", optionC = "Saturno", optionD = "Tierra", correctAnswer = "B"))
                q.add(Question(courseId = course.id, text = "¿Qué órgano bombea la sangre al cuerpo?", optionA = "Pulmón", optionB = "Corazón", optionC = "Cerebro", optionD = "Hígado", correctAnswer = "B"))
                q.add(Question(courseId = course.id, text = "¿Cuál es el estado del agua a 0 grados Celsius?", optionA = "Líquido", optionB = "Sólido", optionC = "Gaseoso", optionD = "Plasma", correctAnswer = "B"))
                q.add(Question(courseId = course.id, text = "¿Cómo se llama el proceso de las plantas para alimentarse?", optionA = "Digestión", optionB = "Fotosíntesis", optionC = "Respiración", optionD = "Transpiración", correctAnswer = "B"))
                q.add(Question(courseId = course.id, text = "¿Qué fuerza nos mantiene unidos a la Tierra?", optionA = "Fricción", optionB = "Gravedad", optionC = "Magnética", optionD = "Inercia", correctAnswer = "B"))
                q.add(Question(courseId = course.id, text = "¿Cuál es el componente principal del sol?", optionA = "Oxígeno", optionB = "Hidrógeno", optionC = "Hierro", optionD = "Carbono", correctAnswer = "B"))
                q.add(Question(courseId = course.id, text = "¿Cuántos huesos tiene un adulto aproximadamente?", optionA = "100", optionB = "206", optionC = "300", optionD = "400", correctAnswer = "B"))
                q.add(Question(courseId = course.id, text = "¿Qué mide un termómetro?", optionA = "Peso", optionB = "Temperatura", optionC = "Presión", optionD = "Velocidad", correctAnswer = "B"))
                q.add(Question(courseId = course.id, text = "¿Cuál es la unidad básica de la vida?", optionA = "Tejido", optionB = "Célula", optionC = "Órgano", optionD = "Sistema", correctAnswer = "B"))
            }
            "Comunicación" -> {
                q.add(Question(courseId = course.id, text = "¿Cuál es el sustantivo en la frase 'La niña canta'?", optionA = "La", optionB = "Niña", optionC = "Canta", optionD = "Bien", correctAnswer = "B"))
                q.add(Question(courseId = course.id, text = "¿Qué palabra es un antónimo de 'Oscuro'?", optionA = "Negro", optionB = "Claro", optionC = "Sombra", optionD = "Opaco", correctAnswer = "B"))
                q.add(Question(courseId = course.id, text = "¿Cuál de estas palabras lleva tilde siempre por ser esdrújula?", optionA = "Música", optionB = "Sofá", optionC = "Papel", optionD = "Árbol", correctAnswer = "A"))
                q.add(Question(courseId = course.id, text = "¿Qué parte del libro contiene el nombre de la obra?", optionA = "Índice", optionB = "Portada", optionC = "Prólogo", optionD = "Lomo", correctAnswer = "B"))
                q.add(Question(courseId = course.id, text = "¿Cuál es el sujeto en 'El gato duerme'?", optionA = "El", optionB = "Gato", optionC = "Duerme", optionD = "Mucho", correctAnswer = "B"))
                q.add(Question(courseId = course.id, text = "¿Qué es un sinónimo de 'Rápido'?", optionA = "Lento", optionB = "Veloz", optionC = "Pausado", optionD = "Calmado", correctAnswer = "B"))
                q.add(Question(courseId = course.id, text = "¿Cuál es una vocal fuerte?", optionA = "I", optionB = "U", optionC = "A", optionD = "Y", correctAnswer = "C"))
                q.add(Question(courseId = course.id, text = "¿Cuál es el plural de 'Pez'?", optionA = "Pezes", optionB = "Peces", optionC = "Pezs", optionD = "Pecess", correctAnswer = "B"))
                q.add(Question(courseId = course.id, text = "¿Qué signo se usa para exclamar?", optionA = "¿?", optionB = "¡!", optionC = "()", optionD = "\"\"", correctAnswer = "B"))
                q.add(Question(courseId = course.id, text = "Es el autor de 'Tradiciones Peruanas':", optionA = "Vallejo", optionB = "Ricardo Palma", optionC = "Arguedas", optionD = "Neruda", correctAnswer = "B"))
            }
            "Inglés" -> {
                q.add(Question(courseId = course.id, text = "How do you say 'Libro' in English?", optionA = "Pen", optionB = "Book", optionC = "Table", optionD = "Chair", correctAnswer = "B"))
                q.add(Question(courseId = course.id, text = "What is the opposite of 'Big'?", optionA = "Tall", optionB = "Small", optionC = "Large", optionD = "Heavy", correctAnswer = "B"))
                q.add(Question(courseId = course.id, text = "I ____ a teacher.", optionA = "is", optionB = "am", optionC = "are", optionD = "be", correctAnswer = "B"))
                q.add(Question(courseId = course.id, text = "Color of the sun:", optionA = "Blue", optionB = "Yellow", optionC = "Red", optionD = "Green", correctAnswer = "B"))
                q.add(Question(courseId = course.id, text = "How many days in a week?", optionA = "Six", optionB = "Seven", optionC = "Eight", optionD = "Five", correctAnswer = "B"))
                q.add(Question(courseId = course.id, text = "Goodbye means:", optionA = "Hola", optionB = "Adiós", optionC = "Gracias", optionD = "Perdón", correctAnswer = "B"))
                q.add(Question(courseId = course.id, text = "Apple is a...", optionA = "Animal", optionB = "Fruit", optionC = "Color", optionD = "Country", correctAnswer = "B"))
                q.add(Question(courseId = course.id, text = "They ____ my parents.", optionA = "is", optionB = "are", optionC = "am", optionD = "was", correctAnswer = "B"))
                q.add(Question(courseId = course.id, text = "What is 'Dog' in Spanish?", optionA = "Gato", optionB = "Perro", optionC = "Vaca", optionD = "Pájaro", correctAnswer = "B"))
                q.add(Question(courseId = course.id, text = "Thank you means:", optionA = "Hola", optionB = "Gracias", optionC = "De nada", optionD = "Adiós", correctAnswer = "B"))
            }
            "Ciencias Sociales" -> {
                q.add(Question(courseId = course.id, text = "¿Cuál es la capital del Perú?", optionA = "Cusco", optionB = "Lima", optionC = "Arequipa", optionD = "Puno", correctAnswer = "B"))
                q.add(Question(courseId = course.id, text = "¿Cuál es el río más largo del mundo?", optionA = "Nilo", optionB = "Amazonas", optionC = "Rímac", optionD = "Misisipi", correctAnswer = "B"))
                q.add(Question(courseId = course.id, text = "¿En qué continente se encuentra Perú?", optionA = "Europa", optionB = "América", optionC = "Asia", optionD = "África", correctAnswer = "B"))
                q.add(Question(courseId = course.id, text = "¿Qué océano baña las costas peruanas?", optionA = "Atlántico", optionB = "Pacífico", optionC = "Índico", optionD = "Ártico", correctAnswer = "B"))
                q.add(Question(courseId = course.id, text = "¿Cuál es el departamento más grande del Perú?", optionA = "Lima", optionB = "Loreto", optionC = "Puno", optionD = "Piura", correctAnswer = "B"))
                q.add(Question(courseId = course.id, text = "¿Quién descubrió América?", optionA = "Pizarro", optionB = "Cristóbal Colón", optionC = "Magallanes", optionD = "Cortés", correctAnswer = "B"))
                q.add(Question(courseId = course.id, text = "¿Cuál es la moneda oficial del Perú?", optionA = "Dólar", optionB = "Sol", optionC = "Peso", optionD = "Euro", correctAnswer = "B"))
                q.add(Question(courseId = course.id, text = "¿Qué país limita al sur con Perú?", optionA = "Ecuador", optionB = "Chile", optionC = "Brasil", optionD = "Bolivia", correctAnswer = "B"))
                q.add(Question(courseId = course.id, text = "¿Cuál es el lago navegable más alto?", optionA = "Junín", optionB = "Titicaca", optionC = "Llangunaco", optionD = "Leticia", correctAnswer = "B"))
                q.add(Question(courseId = course.id, text = "¿Cuál es la montaña más alta del Perú?", optionA = "Misti", optionB = "Huascarán", optionC = "Sabancaya", optionD = "Alpamayo", correctAnswer = "B"))
            }
            "Historia del Perú" -> {
                q.add(Question(courseId = course.id, text = "¿Quién fue el primer Inca?", optionA = "Pachacútec", optionB = "Manco Cápac", optionC = "Atahualpa", optionD = "Huáscar", correctAnswer = "B"))
                q.add(Question(courseId = course.id, text = "¿Cuál fue la capital del Imperio Inca?", optionA = "Lima", optionB = "Cusco", optionC = "Trujillo", optionD = "Quito", correctAnswer = "B"))
                q.add(Question(courseId = course.id, text = "¿En qué año se proclamó la Independencia?", optionA = "1810", optionB = "1821", optionC = "1824", optionD = "1900", correctAnswer = "B"))
                q.add(Question(courseId = course.id, text = "¿Quién fue el Caballero de los Mares?", optionA = "Bolognesi", optionB = "Miguel Grau", optionC = "Ugarte", optionD = "Quiñones", correctAnswer = "B"))
                q.add(Question(courseId = course.id, text = "¿Qué cultura hizo las Líneas de Nazca?", optionA = "Paracas", optionB = "Nazca", optionC = "Chavín", optionD = "Inca", correctAnswer = "B"))
                q.add(Question(courseId = course.id, text = "¿Dónde se encuentra Machu Picchu?", optionA = "Puno", optionB = "Cusco", optionC = "Ayacucho", optionD = "Ancash", correctAnswer = "B"))
                q.add(Question(courseId = course.id, text = "¿Quién derrotó a Atahualpa?", optionA = "Colón", optionB = "Pizarro", optionC = "Magallanes", optionD = "Bolívar", correctAnswer = "B"))
                q.add(Question(courseId = course.id, text = "¿Cómo se llamaba el mensajero de los Incas?", optionA = "Quipu", optionB = "Chasqui", optionC = "Curaca", optionD = "Minka", correctAnswer = "B"))
                q.add(Question(courseId = course.id, text = "¿Cuál fue la ciudad más antigua de América?", optionA = "Cusco", optionB = "Caral", optionC = "Lima", optionD = "Trujillo", correctAnswer = "B"))
                q.add(Question(courseId = course.id, text = "¿Quién es el autor del Himno Nacional?", optionA = "San Martín", optionB = "José de la Torre Ugarte", optionC = "Alcedo", optionD = "Grau", correctAnswer = "B"))
            }
            else -> {
                for (i in 1..10) {
                    q.add(Question(courseId = course.id, text = "Conocimiento de ${course.title}: Indica la opción correcta.", optionA = "Opción A", optionB = "Opción B", optionC = "Opción C", optionD = "Opción D", correctAnswer = "A"))
                }
            }
        }
        return q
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
