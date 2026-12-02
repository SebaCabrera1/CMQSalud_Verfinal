package cl.cmqsalud.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Base de datos Room de la app (SQLite local). Es la "puerta de entrada":
 * agrupa las tablas (entities) y expone los DAO para acceder a ellas.
 *
 * Capa de datos en MVVM:  ViewModel -> Repository -> DAO -> Room/SQLite.
 */
@Database(
    entities = [DocumentoEntity::class, RegistroAuditoriaEntity::class, NotificacionEntity::class], // tablas: documentos, auditoria y notificaciones
    version = 5, // v2: propietario en documentos; v3: tabla de auditoría; v4: tabla de notificaciones; v5: comentario de revisión
    exportSchema = false // no exportamos el esquema a un archivo JSON (no usamos migraciones manuales)
)
abstract class CmqSaludDatabase : RoomDatabase() {

    // Room genera la implementación de este método; devuelve el DAO de documentos.
    abstract fun documentoDao(): DocumentoDao

    // DAO de la tabla de auditoría (RF06).
    abstract fun auditoriaDao(): RegistroAuditoriaDao

    // DAO de la tabla de notificaciones (RF08).
    abstract fun notificacionDao(): NotificacionDao

    companion object {
        // @Volatile: los cambios a esta variable son visibles de inmediato para todos los hilos.
        @Volatile
        private var instancia: CmqSaludDatabase? = null

        // Patrón singleton: toda la app usa la misma base de datos, nunca
        // se abren varias instancias de Room al mismo tiempo.
        // synchronized evita que dos hilos la creen a la vez (doble comprobación de `instancia`).
        fun getInstance(context: Context): CmqSaludDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext, // applicationContext evita filtrar una Activity en memoria
                    CmqSaludDatabase::class.java,
                    "cmqsalud.db" // nombre del archivo SQLite en el dispositivo
                ).fallbackToDestructiveMigration() // MVP con datos ficticios: al subir la versión se recrea la BD
                    .build().also { instancia = it }
            }
    }
}
