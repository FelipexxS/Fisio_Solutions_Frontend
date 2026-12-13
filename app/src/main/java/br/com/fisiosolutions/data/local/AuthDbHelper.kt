package br.com.fisiosolutions.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import br.com.fisiosolutions.domain.model.Exercise
import br.com.fisiosolutions.domain.model.ExercisePlaylist
import br.com.fisiosolutions.domain.model.UserProfile
import java.security.MessageDigest
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AuthDbHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_NAME = "FisioSolutions.db"
        const val DATABASE_VERSION = 5

        // Table users
        const val TABLE_USERS = "users"
        const val COL_ID = "id"
        const val COL_FULL_NAME = "full_name"
        const val COL_BIRTH_DATE = "birth_date"
        const val COL_EMAIL = "email"
        const val COL_PROFESSION = "profession"
        const val COL_ROLE = "role"
        const val COL_PASSWORD_HASH = "password_hash"
        const val COL_PASSWORD_SALT = "password_salt"
        const val COL_CREATED_AT = "created_at"

        // Table session
        const val TABLE_SESSION = "session"
        const val COL_SESSION_ID = "id"
        const val COL_SESSION_USER_ID = "user_id"
        const val COL_SESSION_TOKEN = "jwt_token"
        const val COL_SESSION_EXPIRES = "expires_at"
        const val COL_SESSION_NAME = "full_name"
        const val COL_SESSION_EMAIL = "email"
        const val COL_SESSION_PROFESSION = "profession"
        const val COL_SESSION_BIRTH = "birth_date"
        const val COL_SESSION_ROLE = "role"

        // Table Exercicios
        const val TABLE_EXERCICIOS = "exercicios"
        const val COL_EX_ID = "id"
        const val COL_EX_TITULO = "titulo"
        const val COL_EX_REGIAO = "regiao_corpo"
        const val COL_EX_OBJETIVO = "objetivo"
        const val COL_EX_DESCRICAO = "descricao_passo_a_passo"
        const val COL_EX_IMAGEM_URL = "imagem_ilustracao_url"
        const val COL_EX_VIDEO_URL = "video_url"
        const val COL_EX_REPETICAO = "repeticao_sugerida"
        const val COL_EX_DURACAO = "duracao_segundos"
        const val COL_EX_ATIVO = "ativo"

        // Table Listas_Exercicios (Playlists)
        const val TABLE_LISTAS = "listas_exercicios"
        const val COL_LISTA_ID = "id"
        const val COL_LISTA_USUARIO_ID = "usuario_id"
        const val COL_LISTA_NOME = "nome_lista"
        const val COL_LISTA_CATEGORIA = "categoria"
        const val COL_LISTA_CREATED_AT = "created_at"

        // Table Lista_Exercicio_Itens
        const val TABLE_ITENS = "lista_exercicio_itens"
        const val COL_ITEM_ID = "id"
        const val COL_ITEM_LISTA_ID = "lista_id"
        const val COL_ITEM_EXERCICIO_ID = "exercicio_id"
        const val COL_ITEM_ORDEM = "ordem_posicao"

        // Table Dicas_Ergonomia
        const val TABLE_DICAS = "dicas_ergonomia"
        const val COL_DICA_ID = "id"
        const val COL_DICA_TITULO = "titulo"
        const val COL_DICA_CATEGORIA = "categoria"
        const val COL_DICA_CONTEUDO = "conteudo"
        const val COL_DICA_IMAGEM_URL = "imagem_ilustracao_url"
        const val COL_DICA_ATIVO = "ativo"
        const val COL_DICA_CREATED_AT = "created_at"

        @Volatile
        private var instance: AuthDbHelper? = null

        fun getInstance(context: Context): AuthDbHelper {
            return instance ?: synchronized(this) {
                instance ?: AuthDbHelper(context.applicationContext).also { instance = it }
            }
        }
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createUsersTable = """
            CREATE TABLE $TABLE_USERS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_FULL_NAME TEXT NOT NULL,
                $COL_BIRTH_DATE TEXT NOT NULL,
                $COL_EMAIL TEXT UNIQUE NOT NULL,
                $COL_PROFESSION TEXT NOT NULL,
                $COL_ROLE TEXT NOT NULL DEFAULT 'cliente',
                $COL_PASSWORD_HASH TEXT NOT NULL,
                $COL_PASSWORD_SALT TEXT NOT NULL,
                $COL_CREATED_AT TEXT NOT NULL
            )
        """.trimIndent()

        val createSessionTable = """
            CREATE TABLE $TABLE_SESSION (
                $COL_SESSION_ID INTEGER PRIMARY KEY,
                $COL_SESSION_USER_ID INTEGER NOT NULL,
                $COL_SESSION_TOKEN TEXT NOT NULL,
                $COL_SESSION_EXPIRES TEXT NOT NULL,
                $COL_SESSION_NAME TEXT NOT NULL,
                $COL_SESSION_EMAIL TEXT NOT NULL,
                $COL_SESSION_PROFESSION TEXT NOT NULL,
                $COL_SESSION_BIRTH TEXT NOT NULL,
                $COL_SESSION_ROLE TEXT NOT NULL DEFAULT 'cliente'
            )
        """.trimIndent()

        val createExerciciosTable = """
            CREATE TABLE $TABLE_EXERCICIOS (
                $COL_EX_ID INTEGER PRIMARY KEY,
                $COL_EX_TITULO TEXT NOT NULL,
                $COL_EX_REGIAO TEXT NOT NULL,
                $COL_EX_OBJETIVO TEXT,
                $COL_EX_DESCRICAO TEXT,
                $COL_EX_IMAGEM_URL TEXT,
                $COL_EX_VIDEO_URL TEXT,
                $COL_EX_REPETICAO TEXT,
                $COL_EX_DURACAO INTEGER DEFAULT 30,
                $COL_EX_ATIVO INTEGER DEFAULT 1
            )
        """.trimIndent()

        val createListasTable = """
            CREATE TABLE $TABLE_LISTAS (
                $COL_LISTA_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_LISTA_USUARIO_ID INTEGER NOT NULL,
                $COL_LISTA_NOME TEXT NOT NULL,
                $COL_LISTA_CATEGORIA TEXT,
                $COL_LISTA_CREATED_AT TEXT NOT NULL
            )
        """.trimIndent()

        val createItensTable = """
            CREATE TABLE $TABLE_ITENS (
                $COL_ITEM_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_ITEM_LISTA_ID INTEGER NOT NULL,
                $COL_ITEM_EXERCICIO_ID INTEGER NOT NULL,
                $COL_ITEM_ORDEM INTEGER NOT NULL
            )
        """.trimIndent()

        val createDicasTable = """
            CREATE TABLE IF NOT EXISTS $TABLE_DICAS (
                $COL_DICA_ID INTEGER PRIMARY KEY,
                $COL_DICA_TITULO TEXT NOT NULL,
                $COL_DICA_CATEGORIA TEXT DEFAULT 'Escritório',
                $COL_DICA_CONTEUDO TEXT NOT NULL,
                $COL_DICA_IMAGEM_URL TEXT,
                $COL_DICA_ATIVO INTEGER DEFAULT 1,
                $COL_DICA_CREATED_AT TEXT
            )
        """.trimIndent()

        db.execSQL(createUsersTable)
        db.execSQL(createSessionTable)
        db.execSQL(createExerciciosTable)
        db.execSQL(createListasTable)
        db.execSQL(createItensTable)
        db.execSQL(createDicasTable)

        seedDefaultAdminInternal(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            db.execSQL("""
                CREATE TABLE IF NOT EXISTS $TABLE_EXERCICIOS (
                    $COL_EX_ID INTEGER PRIMARY KEY,
                    $COL_EX_TITULO TEXT NOT NULL,
                    $COL_EX_REGIAO TEXT NOT NULL,
                    $COL_EX_OBJETIVO TEXT,
                    $COL_EX_DESCRICAO TEXT,
                    $COL_EX_IMAGEM_URL TEXT,
                    $COL_EX_REPETICAO TEXT,
                    $COL_EX_DURACAO INTEGER DEFAULT 30,
                    $COL_EX_ATIVO INTEGER DEFAULT 1
                )
            """.trimIndent())

            db.execSQL("""
                CREATE TABLE IF NOT EXISTS $TABLE_LISTAS (
                    $COL_LISTA_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                    $COL_LISTA_USUARIO_ID INTEGER NOT NULL,
                    $COL_LISTA_NOME TEXT NOT NULL,
                    $COL_LISTA_CATEGORIA TEXT,
                    $COL_LISTA_CREATED_AT TEXT NOT NULL
                )
            """.trimIndent())

            db.execSQL("""
                CREATE TABLE IF NOT EXISTS $TABLE_ITENS (
                    $COL_ITEM_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                    $COL_ITEM_LISTA_ID INTEGER NOT NULL,
                    $COL_ITEM_EXERCICIO_ID INTEGER NOT NULL,
                    $COL_ITEM_ORDEM INTEGER NOT NULL
                )
            """.trimIndent())
        }

        if (oldVersion < 3) {
            db.execSQL("""
                CREATE TABLE IF NOT EXISTS $TABLE_DICAS (
                    $COL_DICA_ID INTEGER PRIMARY KEY,
                    $COL_DICA_TITULO TEXT NOT NULL,
                    $COL_DICA_CATEGORIA TEXT DEFAULT 'Escritório',
                    $COL_DICA_CONTEUDO TEXT NOT NULL,
                    $COL_DICA_IMAGEM_URL TEXT,
                    $COL_DICA_ATIVO INTEGER DEFAULT 1,
                    $COL_DICA_CREATED_AT TEXT
                )
            """.trimIndent())
        }

        if (oldVersion < 4) {
            runCatching {
                db.execSQL("ALTER TABLE $TABLE_DICAS ADD COLUMN $COL_DICA_CATEGORIA TEXT DEFAULT 'Escritório'")
            }
        }

        if (oldVersion < 5) {
            runCatching {
                db.execSQL("ALTER TABLE $TABLE_USERS ADD COLUMN $COL_ROLE TEXT NOT NULL DEFAULT 'cliente'")
            }
            runCatching {
                db.execSQL("ALTER TABLE $TABLE_SESSION ADD COLUMN $COL_SESSION_ROLE TEXT NOT NULL DEFAULT 'cliente'")
            }
            runCatching {
                db.execSQL("ALTER TABLE $TABLE_EXERCICIOS ADD COLUMN $COL_EX_VIDEO_URL TEXT")
            }
            seedDefaultAdminInternal(db)
        }
    }

    private fun seedDefaultAdminInternal(db: SQLiteDatabase) {
        val adminEmail = "admin@fisiosolutions.com"
        val cursor = db.query(
            TABLE_USERS,
            arrayOf(COL_ID),
            "LOWER($COL_EMAIL) = ?",
            arrayOf(adminEmail),
            null,
            null,
            null
        )
        val exists = cursor.use { it.moveToFirst() }
        if (!exists) {
            val saltBytes = ByteArray(16)
            SecureRandom().nextBytes(saltBytes)
            val salt = bytesToHex(saltBytes)
            val hash = hashPasswordWithSalt("Admin@123", salt)
            val currentDate = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

            val values = ContentValues().apply {
                put(COL_FULL_NAME, "Administrador Fisio Solutions")
                put(COL_BIRTH_DATE, "01/01/1990")
                put(COL_EMAIL, adminEmail)
                put(COL_PROFESSION, "Administrador")
                put(COL_ROLE, "admin")
                put(COL_PASSWORD_HASH, hash)
                put(COL_PASSWORD_SALT, salt)
                put(COL_CREATED_AT, currentDate)
            }
            db.insert(TABLE_USERS, null, values)
        } else {
            val updateValues = ContentValues().apply {
                put(COL_ROLE, "admin")
            }
            db.update(TABLE_USERS, updateValues, "LOWER($COL_EMAIL) = ?", arrayOf(adminEmail))
        }
    }

    // ==========================================
    // MÉTODOS CRUD PLAYLISTS E ITENS (0..N)
    // ==========================================

    fun getUserPlaylists(userId: Int): List<ExercisePlaylist> {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_LISTAS,
            null,
            "$COL_LISTA_USUARIO_ID = ?",
            arrayOf(userId.toString()),
            null,
            null,
            "$COL_LISTA_ID ASC"
        )

        val rawPlaylists = mutableListOf<ExercisePlaylist>()
        cursor.use {
            while (it.moveToNext()) {
                val id = it.getInt(it.getColumnIndexOrThrow(COL_LISTA_ID))
                val nome = it.getString(it.getColumnIndexOrThrow(COL_LISTA_NOME))
                val catIdx = it.getColumnIndex(COL_LISTA_CATEGORIA)
                val cat = if (catIdx >= 0) it.getString(catIdx) else null
                val createdIdx = it.getColumnIndex(COL_LISTA_CREATED_AT)
                val created = if (createdIdx >= 0) it.getString(createdIdx) ?: "" else ""
                rawPlaylists.add(
                    ExercisePlaylist(
                        id = id,
                        usuarioId = userId,
                        name = nome,
                        category = cat,
                        createdAt = created
                    )
                )
            }
        }

        return rawPlaylists.map { pl ->
            val itemsCursor = db.query(
                TABLE_ITENS,
                arrayOf(COL_ITEM_EXERCICIO_ID),
                "$COL_ITEM_LISTA_ID = ?",
                arrayOf(pl.id.toString()),
                null,
                null,
                "$COL_ITEM_ORDEM ASC"
            )
            val exerciseIds = mutableListOf<Int>()
            itemsCursor.use { ic ->
                while (ic.moveToNext()) {
                    exerciseIds.add(ic.getInt(ic.getColumnIndexOrThrow(COL_ITEM_EXERCICIO_ID)))
                }
            }
            pl.copy(exerciseNumericIds = exerciseIds)
        }
    }

    fun createPlaylist(
        userId: Int,
        name: String,
        category: String? = null,
        initialExerciseIds: List<Int> = emptyList(),
        forcedId: Int? = null
    ): ExercisePlaylist {
        val db = writableDatabase
        val now = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
        val values = ContentValues().apply {
            if (forcedId != null && forcedId > 0) {
                put(COL_LISTA_ID, forcedId)
            }
            put(COL_LISTA_USUARIO_ID, userId)
            put(COL_LISTA_NOME, name.trim())
            if (!category.isNullOrBlank()) {
                put(COL_LISTA_CATEGORIA, category.trim())
            }
            put(COL_LISTA_CREATED_AT, now)
        }

        val insertedId = db.insertWithOnConflict(TABLE_LISTAS, null, values, SQLiteDatabase.CONFLICT_REPLACE)
        val finalId = if (forcedId != null && forcedId > 0) forcedId else insertedId.toInt()

        initialExerciseIds.distinct().forEachIndexed { index, exId ->
            if (exId > 0) {
                val itemVal = ContentValues().apply {
                    put(COL_ITEM_LISTA_ID, finalId)
                    put(COL_ITEM_EXERCICIO_ID, exId)
                    put(COL_ITEM_ORDEM, index + 1)
                }
                db.insert(TABLE_ITENS, null, itemVal)
            }
        }

        return ExercisePlaylist(
            id = finalId,
            usuarioId = userId,
            name = name.trim(),
            category = category,
            createdAt = now,
            exerciseNumericIds = initialExerciseIds.distinct().filter { it > 0 }
        )
    }

    fun updatePlaylistName(playlistId: Int, newName: String): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_LISTA_NOME, newName.trim())
        }
        return db.update(TABLE_LISTAS, values, "$COL_LISTA_ID = ?", arrayOf(playlistId.toString())) > 0
    }

    fun deletePlaylist(playlistId: Int): Boolean {
        val db = writableDatabase
        db.delete(TABLE_ITENS, "$COL_ITEM_LISTA_ID = ?", arrayOf(playlistId.toString()))
        return db.delete(TABLE_LISTAS, "$COL_LISTA_ID = ?", arrayOf(playlistId.toString())) > 0
    }

    fun addExerciseToPlaylist(playlistId: Int, exercicioId: Int): Boolean {
        val db = writableDatabase
        val checkCursor = db.query(
            TABLE_ITENS,
            arrayOf(COL_ITEM_ID),
            "$COL_ITEM_LISTA_ID = ? AND $COL_ITEM_EXERCICIO_ID = ?",
            arrayOf(playlistId.toString(), exercicioId.toString()),
            null,
            null,
            null
        )
        if (checkCursor.use { it.moveToFirst() }) return true

        val countCursor = db.rawQuery(
            "SELECT COUNT(*) FROM $TABLE_ITENS WHERE $COL_ITEM_LISTA_ID = ?",
            arrayOf(playlistId.toString())
        )
        val count = countCursor.use { if (it.moveToFirst()) it.getInt(0) else 0 }

        val values = ContentValues().apply {
            put(COL_ITEM_LISTA_ID, playlistId)
            put(COL_ITEM_EXERCICIO_ID, exercicioId)
            put(COL_ITEM_ORDEM, count + 1)
        }
        return db.insert(TABLE_ITENS, null, values) != -1L
    }

    fun removeExerciseFromPlaylist(playlistId: Int, exercicioId: Int): Boolean {
        val db = writableDatabase
        val deleted = db.delete(
            TABLE_ITENS,
            "$COL_ITEM_LISTA_ID = ? AND $COL_ITEM_EXERCICIO_ID = ?",
            arrayOf(playlistId.toString(), exercicioId.toString())
        )
        return deleted > 0
    }

    fun replaceUserPlaylists(userId: Int, playlists: List<ExercisePlaylist>) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            val existingCursor = db.query(
                TABLE_LISTAS,
                arrayOf(COL_LISTA_ID),
                "$COL_LISTA_USUARIO_ID = ?",
                arrayOf(userId.toString()),
                null,
                null,
                null
            )
            val existingIds = mutableListOf<Int>()
            existingCursor.use {
                while (it.moveToNext()) {
                    existingIds.add(it.getInt(0))
                }
            }
            for (oldId in existingIds) {
                db.delete(TABLE_ITENS, "$COL_ITEM_LISTA_ID = ?", arrayOf(oldId.toString()))
            }
            db.delete(TABLE_LISTAS, "$COL_LISTA_USUARIO_ID = ?", arrayOf(userId.toString()))

            for (pl in playlists) {
                val listVal = ContentValues().apply {
                    put(COL_LISTA_ID, pl.id)
                    put(COL_LISTA_USUARIO_ID, userId)
                    put(COL_LISTA_NOME, pl.name)
                    put(COL_LISTA_CATEGORIA, pl.category)
                    put(COL_LISTA_CREATED_AT, pl.createdAt.ifBlank {
                        SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
                    })
                }
                db.insertWithOnConflict(TABLE_LISTAS, null, listVal, SQLiteDatabase.CONFLICT_REPLACE)

                pl.exerciseNumericIds.forEachIndexed { idx, exId ->
                    val itemVal = ContentValues().apply {
                        put(COL_ITEM_LISTA_ID, pl.id)
                        put(COL_ITEM_EXERCICIO_ID, exId)
                        put(COL_ITEM_ORDEM, idx + 1)
                    }
                    db.insert(TABLE_ITENS, null, itemVal)
                }
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    // ==========================================
    // MÉTODOS CRUD CATÁLOGO DE EXERCÍCIOS
    // ==========================================

    fun getAllExercicios(): List<Exercise> {
        val db = readableDatabase
        val cursor = db.query(TABLE_EXERCICIOS, null, "$COL_EX_ATIVO = 1", null, null, null, "$COL_EX_ID ASC")
        val list = mutableListOf<Exercise>()
        cursor.use {
            while (it.moveToNext()) {
                val id = it.getInt(it.getColumnIndexOrThrow(COL_EX_ID))
                val titulo = it.getString(it.getColumnIndexOrThrow(COL_EX_TITULO))
                val regiao = it.getString(it.getColumnIndexOrThrow(COL_EX_REGIAO))
                val objetivo = it.getString(it.getColumnIndexOrThrow(COL_EX_OBJETIVO)) ?: "alongamento"
                val desc = it.getString(it.getColumnIndexOrThrow(COL_EX_DESCRICAO)) ?: ""
                val img = it.getString(it.getColumnIndexOrThrow(COL_EX_IMAGEM_URL))
                val vidIdx = it.getColumnIndex(COL_EX_VIDEO_URL)
                val vid = if (vidIdx >= 0) it.getString(vidIdx) else null
                val rep = it.getString(it.getColumnIndexOrThrow(COL_EX_REPETICAO)) ?: "10 a 12 repetições"
                val dur = it.getInt(it.getColumnIndexOrThrow(COL_EX_DURACAO))

                val tutorialTitle = if (objetivo.isNotBlank() && regiao.isNotBlank()) {
                    "${objetivo.uppercase()} DE ${regiao.uppercase()}"
                } else {
                    titulo.uppercase()
                }

                list.add(
                    Exercise(
                        id = "${regiao.lowercase()}_$id",
                        numericId = id,
                        title = titulo,
                        category = regiao,
                        imagemIlustracaoUrl = img,
                        videoUrl = vid?.ifBlank { null },
                        tutorialTitle = tutorialTitle,
                        instructions = desc,
                        objetivo = objetivo,
                        repeticaoSugerida = rep,
                        duracaoSegundos = if (dur > 0) dur else 30
                    )
                )
            }
        }
        return list
    }

    fun insertOrUpdateExercicio(ex: Exercise): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_EX_ID, ex.numericId)
            put(COL_EX_TITULO, ex.title)
            put(COL_EX_REGIAO, ex.category)
            put(COL_EX_OBJETIVO, ex.objetivo)
            put(COL_EX_DESCRICAO, ex.instructions)
            put(COL_EX_IMAGEM_URL, ex.imagemIlustracaoUrl)
            put(COL_EX_VIDEO_URL, ex.videoUrl)
            put(COL_EX_REPETICAO, ex.repeticaoSugerida)
            put(COL_EX_DURACAO, ex.duracaoSegundos)
            put(COL_EX_ATIVO, 1)
        }
        return db.insertWithOnConflict(TABLE_EXERCICIOS, null, values, SQLiteDatabase.CONFLICT_REPLACE) != -1L
    }

    fun deleteExercicio(numericId: Int): Boolean {
        val db = writableDatabase
        db.delete(TABLE_ITENS, "$COL_ITEM_EXERCICIO_ID = ?", arrayOf(numericId.toString()))
        return db.delete(TABLE_EXERCICIOS, "$COL_EX_ID = ?", arrayOf(numericId.toString())) > 0
    }

    fun saveAllExercicios(exercises: List<Exercise>) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete(TABLE_EXERCICIOS, null, null)
            for (ex in exercises) {
                val values = ContentValues().apply {
                    put(COL_EX_ID, ex.numericId)
                    put(COL_EX_TITULO, ex.title)
                    put(COL_EX_REGIAO, ex.category)
                    put(COL_EX_OBJETIVO, ex.objetivo)
                    put(COL_EX_DESCRICAO, ex.instructions)
                    put(COL_EX_IMAGEM_URL, ex.imagemIlustracaoUrl)
                    put(COL_EX_VIDEO_URL, ex.videoUrl)
                    put(COL_EX_REPETICAO, ex.repeticaoSugerida)
                    put(COL_EX_DURACAO, ex.duracaoSegundos)
                    put(COL_EX_ATIVO, 1)
                }
                db.insertWithOnConflict(TABLE_EXERCICIOS, null, values, SQLiteDatabase.CONFLICT_REPLACE)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    // ==========================================
    // MÉTODOS DE AUTENTICAÇÃO E SESSÃO
    // ==========================================

    fun userExists(email: String): Boolean {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            arrayOf(COL_ID),
            "LOWER($COL_EMAIL) = ?",
            arrayOf(email.trim().lowercase(Locale.ROOT)),
            null,
            null,
            null
        )
        return cursor.use { it.moveToFirst() }
    }

    fun registerUser(
        fullName: String,
        birthDate: String,
        email: String,
        profession: String,
        password: String,
        role: String = "cliente",
        forcedId: Int? = null,
        matricula: String? = null
    ): UserProfile? {
        val normalizedEmail = email.trim().lowercase(Locale.ROOT)
        val saltBytes = ByteArray(16)
        SecureRandom().nextBytes(saltBytes)
        val salt = bytesToHex(saltBytes)
        val hash = hashPasswordWithSalt(password, salt)
        val currentDate = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
        val normalizedRole = if (role.equals("admin", ignoreCase = true)) "admin" else "cliente"

        val db = writableDatabase
        if (userExists(normalizedEmail)) {
            val updateValues = ContentValues().apply {
                put(COL_FULL_NAME, fullName.trim())
                put(COL_BIRTH_DATE, birthDate.trim())
                put(COL_PROFESSION, profession.trim())
                put(COL_ROLE, normalizedRole)
            }
            db.update(TABLE_USERS, updateValues, "LOWER($COL_EMAIL) = ?", arrayOf(normalizedEmail))
            return UserProfile(
                id = forcedId ?: 0,
                fullName = fullName.trim(),
                birthDate = birthDate.trim(),
                email = normalizedEmail,
                profession = profession.trim(),
                role = normalizedRole,
                matricula = matricula
            )
        }

        val values = ContentValues().apply {
            if (forcedId != null && forcedId > 0) {
                put(COL_ID, forcedId)
            }
            put(COL_FULL_NAME, fullName.trim())
            put(COL_BIRTH_DATE, birthDate.trim())
            put(COL_EMAIL, normalizedEmail)
            put(COL_PROFESSION, profession.trim())
            put(COL_ROLE, normalizedRole)
            put(COL_PASSWORD_HASH, hash)
            put(COL_PASSWORD_SALT, salt)
            put(COL_CREATED_AT, currentDate)
        }

        val id = db.insertWithOnConflict(TABLE_USERS, null, values, SQLiteDatabase.CONFLICT_IGNORE)
        return if (id != -1L) {
            UserProfile(
                id = forcedId ?: id.toInt(),
                fullName = fullName.trim(),
                birthDate = birthDate.trim(),
                email = normalizedEmail,
                profession = profession.trim(),
                role = normalizedRole,
                matricula = matricula
            )
        } else {
            null
        }
    }

    fun authenticate(email: String, password: String): UserProfile? {
        val normalizedEmail = email.trim().lowercase(Locale.ROOT)
        val db = readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            null,
            "LOWER($COL_EMAIL) = ?",
            arrayOf(normalizedEmail),
            null,
            null,
            null
        )

        return cursor.use {
            if (it.moveToFirst()) {
                val storedHash = it.getString(it.getColumnIndexOrThrow(COL_PASSWORD_HASH))
                val storedSalt = it.getString(it.getColumnIndexOrThrow(COL_PASSWORD_SALT))
                val computedHash = hashPasswordWithSalt(password, storedSalt)

                if (storedHash == computedHash) {
                    val roleIdx = it.getColumnIndex(COL_ROLE)
                    val role = if (roleIdx >= 0) it.getString(roleIdx) ?: "cliente" else "cliente"
                    UserProfile(
                        id = it.getInt(it.getColumnIndexOrThrow(COL_ID)),
                        fullName = it.getString(it.getColumnIndexOrThrow(COL_FULL_NAME)),
                        birthDate = it.getString(it.getColumnIndexOrThrow(COL_BIRTH_DATE)),
                        email = it.getString(it.getColumnIndexOrThrow(COL_EMAIL)),
                        profession = it.getString(it.getColumnIndexOrThrow(COL_PROFESSION)),
                        role = role
                    )
                } else {
                    null
                }
            } else {
                null
            }
        }
    }

    fun saveSession(user: UserProfile, token: String, expiresAt: String) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_SESSION_ID, 1)
            put(COL_SESSION_USER_ID, user.id)
            put(COL_SESSION_TOKEN, token)
            put(COL_SESSION_EXPIRES, expiresAt)
            put(COL_SESSION_NAME, user.fullName)
            put(COL_SESSION_EMAIL, user.email)
            put(COL_SESSION_PROFESSION, user.profession)
            put(COL_SESSION_BIRTH, user.birthDate)
            put(COL_SESSION_ROLE, user.role.ifBlank { "cliente" })
        }
        db.insertWithOnConflict(TABLE_SESSION, null, values, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun getActiveSession(): Pair<UserProfile, String>? {
        val db = readableDatabase
        val cursor = db.query(TABLE_SESSION, null, "$COL_SESSION_ID = 1", null, null, null, null)
        return cursor.use {
            if (it.moveToFirst()) {
                val roleIdx = it.getColumnIndex(COL_SESSION_ROLE)
                val role = if (roleIdx >= 0) it.getString(roleIdx) ?: "cliente" else "cliente"
                val user = UserProfile(
                    id = it.getInt(it.getColumnIndexOrThrow(COL_SESSION_USER_ID)),
                    fullName = it.getString(it.getColumnIndexOrThrow(COL_SESSION_NAME)),
                    birthDate = it.getString(it.getColumnIndexOrThrow(COL_SESSION_BIRTH)),
                    email = it.getString(it.getColumnIndexOrThrow(COL_SESSION_EMAIL)),
                    profession = it.getString(it.getColumnIndexOrThrow(COL_SESSION_PROFESSION)),
                    role = role
                )
                val token = it.getString(it.getColumnIndexOrThrow(COL_SESSION_TOKEN))
                Pair(user, token)
            } else {
                null
            }
        }
    }

    fun clearSession() {
        val db = writableDatabase
        db.delete(TABLE_SESSION, null, null)
    }

    private fun hashPasswordWithSalt(password: String, salt: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        md.update(salt.toByteArray(Charsets.UTF_8))
        val digest = md.digest(password.toByteArray(Charsets.UTF_8))
        return bytesToHex(digest)
    }

    private fun bytesToHex(bytes: ByteArray): String {
        val sb = StringBuilder()
        for (b in bytes) {
            sb.append(String.format("%02x", b))
        }
        return sb.toString()
    }

    // ==========================================
    // MÉTODOS CRUD DICAS DE ERGONOMIA
    // ==========================================

    fun getAllDicas(): List<br.com.fisiosolutions.data.ErgonomicsTip> {
        val db = readableDatabase
        val cursor = db.query(TABLE_DICAS, null, "$COL_DICA_ATIVO = 1", null, null, null, "$COL_DICA_ID ASC")
        val list = mutableListOf<br.com.fisiosolutions.data.ErgonomicsTip>()
        cursor.use {
            while (it.moveToNext()) {
                val id = it.getInt(it.getColumnIndexOrThrow(COL_DICA_ID))
                val titulo = it.getString(it.getColumnIndexOrThrow(COL_DICA_TITULO))
                val catIdx = it.getColumnIndex(COL_DICA_CATEGORIA)
                val categoria = if (catIdx >= 0) it.getString(catIdx) ?: "Escritório" else "Escritório"
                val conteudo = it.getString(it.getColumnIndexOrThrow(COL_DICA_CONTEUDO))
                val defaultImg = if (categoria.equals("Trabalho Pesado", ignoreCase = true)) {
                    "ergonomia_trabalho_pesado.jpeg"
                } else {
                    "ergonomia_escritorio.jpeg"
                }
                val imagem = it.getString(it.getColumnIndexOrThrow(COL_DICA_IMAGEM_URL))?.ifBlank { defaultImg } ?: defaultImg
                val resId = if (categoria.equals("Trabalho Pesado", ignoreCase = true)) {
                    br.com.fisiosolutions.R.drawable.ergonomia_trabalho_pesado
                } else {
                    br.com.fisiosolutions.R.drawable.ergonomia_escritorio
                }
                list.add(
                    br.com.fisiosolutions.data.ErgonomicsTip(
                        id = "tip_$id",
                        numericId = id,
                        title = titulo,
                        category = categoria,
                        imageResId = resId,
                        content = conteudo,
                        imageUrl = imagem
                    )
                )
            }
        }
        return list
    }

    fun insertOrUpdateDica(id: Int, titulo: String, categoria: String = "Escritório", conteudo: String, imagemUrl: String): Boolean {
        val db = writableDatabase
        val now = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
        val values = ContentValues().apply {
            put(COL_DICA_ID, id)
            put(COL_DICA_TITULO, titulo)
            put(COL_DICA_CATEGORIA, categoria)
            put(COL_DICA_CONTEUDO, conteudo)
            put(COL_DICA_IMAGEM_URL, imagemUrl)
            put(COL_DICA_ATIVO, 1)
            put(COL_DICA_CREATED_AT, now)
        }
        val result = db.insertWithOnConflict(TABLE_DICAS, null, values, SQLiteDatabase.CONFLICT_REPLACE)
        return result != -1L
    }

    fun deleteDica(id: Int): Boolean {
        val db = writableDatabase
        return db.delete(TABLE_DICAS, "$COL_DICA_ID = ?", arrayOf(id.toString())) > 0
    }

    fun saveAllDicas(dicas: List<br.com.fisiosolutions.data.ErgonomicsTip>) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete(TABLE_DICAS, null, null)
            for (dica in dicas) {
                val now = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
                val values = ContentValues().apply {
                    put(COL_DICA_ID, dica.numericId)
                    put(COL_DICA_TITULO, dica.title)
                    put(COL_DICA_CATEGORIA, dica.category)
                    put(COL_DICA_CONTEUDO, dica.content)
                    put(COL_DICA_IMAGEM_URL, dica.imageUrl ?: "ergonomics_banner")
                    put(COL_DICA_ATIVO, 1)
                    put(COL_DICA_CREATED_AT, now)
                }
                db.insertWithOnConflict(TABLE_DICAS, null, values, SQLiteDatabase.CONFLICT_REPLACE)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }
}
