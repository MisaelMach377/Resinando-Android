    package com.example.resinando

    import android.content.Context
    import androidx.room.Database
    import androidx.room.Room
    import androidx.room.RoomDatabase
    import androidx.sqlite.db.SupportSQLiteDatabase
    import kotlinx.coroutines.CoroutineScope
    import kotlinx.coroutines.Dispatchers
    import kotlinx.coroutines.launch

    // 📌 NOTA: Tu entidad de compras se llama 'Compra' (singular), no 'Compras'.
    //    Y al añadir 'CartItem', la versión debe ser 4.
    @Database(entities = [Usuario::class, Compras::class, Product::class, CartItem::class], version = 4)
    abstract class AppDatabase : RoomDatabase() {

        // --- DAOs ---
        abstract fun usuarioDao(): UsuarioDao
        abstract fun compraDao(): CompraDao
        abstract fun productDao(): ProductDao
        abstract fun cartDao(): CartDao // Necesitas añadir el DAO para el carrito

        companion object {
            @Volatile
            private var INSTANCE: AppDatabase? = null

            fun getOrCreateInstance(context: Context): AppDatabase {
                return INSTANCE ?: synchronized(this) {
                    val instance = Room.databaseBuilder(
                        context.applicationContext,
                        AppDatabase::class.java,
                        "resinando_database.db"
                    )
                        .fallbackToDestructiveMigration()
                        .addCallback(AppDatabaseCallback())
                        .build()
                    INSTANCE = instance
                    instance
                }
            }

            // =================================================================
            //  👇 AQUÍ ES DONDE DEBES PONER LA FUNCIÓN 👇
            // =================================================================
            fun getInitialProductList(): List<Product> {
                return listOf(
                    Product(name = "Llavero Único", price = 15.99, imageResId = R.drawable.llavero),
                    Product(name = "Brillo en la Oscuridad", price = 20.90, imageResId = R.drawable.brillan_en_la_oscuridad),
                    Product(name = "Cuadros Personalizados", price = 20.90, imageResId = R.drawable.cuadros_personalizados_resinando),
                    Product(name = "Para Papa", price = 20.90, imageResId = R.drawable.dia_de_papa_resinando),
                    Product(name = "Lampara Personalizadas", price = 20.90, imageResId = R.drawable.lamparas_con_letras),
                    Product(name = "Lapiceros", price = 20.90, imageResId = R.drawable.lapiceros_resinando),
                    Product(name = "Llavero para perros", price = 20.90, imageResId = R.drawable.llaveros_para_perros),
                    Product(name = "Llavero Personalizados", price = 20.90, imageResId = R.drawable.llaveros_personalizados),
                    Product(name = "Llavero con Ponpones", price = 20.90, imageResId = R.drawable.ponpones_verdes),
                    Product(name = "Primera Comunion", price = 20.90, imageResId = R.drawable.primera_comunion_resinando),
                    Product(name = "Recuerdo con ponpones", price = 20.90, imageResId = R.drawable.recuerdo_con_ponpon),
                    Product(name = "Recuerdos para recien nacidos", price = 20.90, imageResId = R.drawable.recuerdos_bebe_resinando)
                )
            }
        }

        // --- Callback opcional para insertar datos iniciales ---
        private class AppDatabaseCallback : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        // Ahora la función es accesible a través del companion object
                        database.productDao().insertAll(getInitialProductList())
                    }
                }
            }
        }
    }
