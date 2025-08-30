@@ .. @@
 import androidx.room.Room
 import androidx.room.RoomDatabase
 import com.example.gestionstock.data.dao.StockDao
+import com.example.gestionstock.data.dao.TransactionDao
 import com.example.gestionstock.data.entity.StockEntity
+import com.example.gestionstock.data.entity.TransactionEntity

 @Database(
-    entities = [StockEntity::class],
-    version = 1,
+    entities = [StockEntity::class, TransactionEntity::class],
+    version = 2,
     exportSchema = false
 )
 abstract class StockDatabase : RoomDatabase() {
     abstract fun stockDao(): StockDao
+    abstract fun transactionDao(): TransactionDao

     companion object {
@@ .. @@
                 context.applicationContext,
                 StockDatabase::class.java,
                 "stock_database"
-            ).build()
+            )
+                .fallbackToDestructiveMigration()
+                .build()
         }
     }
 }