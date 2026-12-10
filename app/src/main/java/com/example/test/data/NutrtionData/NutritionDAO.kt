package com.example.test.data.NutrtionData

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import androidx.room3.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface NutritionDAO{

    @Insert
    suspend fun insertLoggedFood(loggedFoods: logged_foods)
//
//    @Query("SELECT * FROM foods ORDER BY name ASC")
//    suspend fun getAllFood(): List<Food>
//
//    @Query("SELECT * FROM foods WHERE name LIKE '%' || :input || '%' ORDER BY name LIMIT :limit")
//    fun searchFoodByName(input: String, limit: Int = 100): Flow<List<Food>>
//
//    @Query("SELECT * FROM foods WHERE id = :foodId")
//    suspend fun getFoodById(foodId: Long): Food
//
//    @Query("SELECT grams FROM food_servings WHERE food_id = :foodId")
//    suspend fun getFoodServingSize(foodId: Long): Float

    @Query("SELECT * FROM logged_foods WHERE date = :date")
    suspend fun getLoggedFoodsByDate(date: String): List<logged_foods>

    @Query("""
    SELECT IFNULL(SUM(kcal), 0)    AS cal,
           IFNULL(SUM(protein), 0) AS protein,
           IFNULL(SUM(carbs), 0)   AS carb,
           IFNULL(SUM(fat), 0)     AS fat
    FROM logged_foods
    WHERE date = :date
""")
    fun getDailyMacrosFlow(date: String): Flow<DailyMacros>

    @Query("SELECT * FROM logged_foods WHERE id = :id")
    suspend fun getLoggedFoodsById(id: Long): logged_foods

    @Query("UPDATE logged_foods SET weight = :weight, category = :category, " +
            "servingSize = :ss, kcal = :kcal, carbs = :carbs, " +
            "protein = :protein, fat = :fat WHERE id = :id")
    suspend fun updateLoggedFood(
        weight: Float,
        category: String,
        ss: String,
        kcal: Float,
        id: Long,
        carbs: Float,
        protein: Float,
        fat: Float
    )

    @Query("DELETE FROM logged_foods WHERE id = :id")
    suspend fun deleteLoggedFood(id: Long)

//    @Query("SELECT IFNULL(SUM(lf.kcal), 0) as cal, " +
//            "IFNULL(SUM(f.protein_100g/100*lf.weight), 0)as protein, " +
//            "IFNULL(SUM(f.carbs_100g/100*lf.weight), 0) as carb, " +
//            "IFNULL(SUM(f.fat_100g/100*lf.weight), 0) as fat " +
//            "FROM logged_foods lf INNER JOIN foods f " +
//            "ON lf.foodId = f.id WHERE date = :date")
//    suspend fun getDailyMacros(date: String): DailyMacros



    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(food: CachedFoods)

    @Query("UPDATE CachedFoods SET lastUsed = :lastUsed WHERE id = :cacheFoodId")
    suspend fun updateCacheTouch(
        cacheFoodId: Long,
        lastUsed: Long = System.currentTimeMillis())

    @Query("SELECT COUNT(*) FROM CachedFoods")
    suspend fun count(): Int

    @Query("""
        DELETE FROM CachedFoods
        WHERE id IN (
            SELECT id FROM CachedFoods
            ORDER BY lastUsed ASC
            LIMIT :n
        )
    """)
    suspend fun deleteOldest(n: Int)

    @Transaction
    suspend fun insertWithEviction(food: CachedFoods, max: Int = 10) {
        insert(food)
        updateCacheTouch(food.id)

        val n = count()

        if (n > max) {
            deleteOldest(n - max)
        }
    }

    @Query("""
        SELECT * FROM cachedfoods 
        WHERE description LIKE '%' || :query || '%' 
        ORDER BY lastUsed DESC
    """)
    fun getCachedPaginated(query: String): PagingSource<Int, CachedFoods>

    @Query("""
        SELECT * FROM UserCreatedFoods 
        WHERE description LIKE '%' || :query || '%' 
        ORDER BY lastUsed DESC
    """)
    fun getUserCreatedPaginated(query: String): PagingSource<Int, UserCreatedFoods>


    @Query("SELECT * FROM CachedFoods WHERE id = :id")
    suspend fun getCachedFoodById(id: Long): CachedFoods?

    @Query("SELECT * FROM UserCreatedFoods WHERE id = :id")
    suspend fun getUserCreatedById(id: Long): UserCreatedFoods?

    @Query("DELETE FROM CachedFoods WHERE id = :id")
    suspend fun deleteFromCache(id: Long)

    @Query("DELETE FROM UserCreatedFoods WHERE id = :id")
    suspend fun deleteUserCreated(id: Long)


    @Insert
    suspend fun insertUserCreatedFood(USF: UserCreatedFoods)


    @Query("SELECT * FROM weightLog ORDER BY date DESC LIMIT :limit")
    fun getRecentWeights(limit: Int = 30): Flow<List<WeightLog>>

    @Query("SELECT * FROM weightLog WHERE date = :date LIMIT 1")
    suspend fun getWeightByDate(date: String): WeightLog?

    @Query("SELECT * FROM weightLog ORDER BY date DESC LIMIT 1")
    fun getLatestWeight(): Flow<WeightLog?>

    @Upsert
    suspend fun upsertWeight(log: WeightLog)

    @Query("DELETE FROM weightLog WHERE date = :date")
    suspend fun deleteWeightByDate(date: String)

    @Query("SELECT * FROM userGoal ORDER BY date DESC, createdAt Desc LIMIT 1")
    fun getActiveGoal(): Flow<UserGoal?>

    @Query("SELECT * FROM userProfile WHERE id = 1")
    fun getProfile(): Flow<UserProfile?>

    @Upsert
    suspend fun upsertGoal(goal: UserGoal)
    @Upsert
    suspend fun upsertProfile(profile: UserProfile)

    @Transaction
    suspend fun saveGoalAndProfile(goal: UserGoal, profile: UserProfile) {
        upsertGoal(goal)
        upsertProfile(profile)
    }


    @Query("SELECT DISTINCT date FROM logged_foods ORDER BY date DESC")
    fun getDistinctFoodLogDates(): Flow<List<String>>

    @Query("SELECT COUNT(*) FROM logged_foods")
    fun getTotalFoodLogsCount(): Flow<Int>




}




data class DailyMacros(
    val cal: Float = 0F,
    val protein: Float = 0F,
    val carb: Float = 0F,
    val fat: Float = 0F
)