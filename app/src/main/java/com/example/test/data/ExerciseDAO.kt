package com.example.test.data

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RawQuery
import androidx.room.Transaction
import androidx.sqlite.db.SupportSQLiteQuery
import com.example.test.data.ExerciseCardData
import kotlinx.coroutines.flow.Flow

@Dao
interface ExerciseDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(exercises: List<Exercise>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercise(exercise: Exercise)


    //
    @Query("SELECT EXISTS(SELECT * FROM exercises LIMIT 1)")
    suspend fun dbReady(): Boolean
    //

    @Query("SELECT * FROM exercises WHERE primaryMuscles LIKE '%' || :muscle || '%' ORDER BY name ASC")
    fun getExercisesPaged(muscle: String): PagingSource<Int, Exercise>

    @Query("SELECT DISTINCT primaryMuscles FROM exercises")
    fun getExercisesMuscles(): Flow<List<String>>



    @RawQuery
    suspend fun getExerciseColumn(query: SupportSQLiteQuery):List<String>

    @Query("SELECT * FROM exercises WHERE id = :id")
    fun getExerciseByID(id: String): Flow<Exercise>

    @Query("SELECT * FROM exercises WHERE name = :name")
    suspend fun getExerciseByName(name: String): Exercise


    @Query("SELECT * FROM exercises WHERE name LIKE '%' || :input || '%' AND primaryMuscles LIKE '%' || :muscle || '%' ORDER BY name")
    fun searchExerciseByNameMuscle(input: String, muscle: String): Flow<List<Exercise>>

    @Query("SELECT * FROM workoutSessions WHERE date = :date LIMIT 1")
    suspend fun getSessionByDate(date: String): workoutSessions?

    @Query("SELECT * FROM sessionExercises WHERE sessionId = :sessionId AND exerciseId = :exerciseId LIMIT 1")
    suspend fun getSessionExercise(sessionId: Long, exerciseId: String): sessionExercises?

    @Query("SELECT * FROM " +
            "sessionSets ss INNER JOIN sessionExercises se ON ss.sessionExerciseId = se.id " +
            "INNER JOIN workoutSessions ws ON se.sessionId = ws.id " +
            "INNER JOIN exercises e ON se.exerciseId = e.id " +
            "WHERE ws.date = :date and e.name = :exerciseName")
    fun getSessionSet(date: String, exerciseName: String): Flow<List<sessionSets>>

    @Query("SELECT e.name, ss.comment, ss.weight, ss.reps FROM " +
            "sessionSets ss INNER JOIN sessionExercises se ON ss.sessionExerciseId = se.id " +
            "INNER JOIN workoutSessions ws on se.sessionId = ws.id " +
            "INNER JOIN exercises e ON e.id = se.exerciseId " +
            "WHERE ws.date = :date " +
            "ORDER BY se.orderIndex ASC, ss.setNumber ASC")
    suspend fun getSessionExercises(date: String): List<dailyExerciseCard>
    @Query("SELECT COALESCE(MAX(setNumber), 0) FROM sessionSets WHERE sessionExerciseId = :workoutExerciseId")
    suspend fun getMaxSetNumber(workoutExerciseId: Long): Int

    @Query("UPDATE sessionSets " +
            "SET weight = :weight, reps = :reps " +
            "WHERE id = :id")
    suspend fun updateSessionSet(id: Long, weight: Float, reps: Int)

    @Query("UPDATE sessionSets " +
            "SET comment = :comment " +
            "WHERE id = :id")
    suspend fun updateSessionSetComment(id:Long, comment: String)
    @Query("DELETE FROM sessionSets WHERE id = :id")
    suspend fun deleteSessionSet(id: Long)
    @Insert
    suspend fun insertSession(session: workoutSessions): Long // Returns the auto-generated ID

    @Insert
    suspend fun insertSessionExercise(sessionExercises: sessionExercises): Long // Returns ID

    @Insert
    suspend fun insertSet(sets: sessionSets) // Inserts all the sets at once

    @Transaction // Ensures the two queries below run together safely
    @Query("""
        SELECT se.*, e.name as exerciseName 
        FROM sessionExercises se
        JOIN exercises e ON se.exerciseId = e.id
        WHERE se.sessionId = :sessionId
        ORDER BY se.orderIndex ASC
    """)
    suspend fun getExerciseCardsForSession(sessionId: Long): List<ExerciseCardData>

    @Query("SELECT * FROM exercises ORDER BY name ASC")
    suspend fun getAllExercises(): List<Exercise>


    @Query("SELECT ws.date, MAX(ss.weight) as weight FROM " +
            "sessionSets ss INNER JOIN sessionExercises se ON ss.sessionExerciseId = se.id " +
            "INNER JOIN workoutSessions ws on se.sessionId = ws.id " +
            "WHERE se.exerciseId = :exId " +
            "GROUP BY ws.date " +
            "ORDER BY ws.date ASC")
    suspend fun getMaxWeightPerDay(exId: String): List<MaxWeightPerDay>

    @Query("SELECT id FROM exercises where name = :name")
    suspend fun getExerciseIdByName(name: String): String


    @Query("DELETE FROM exercises WHERE isUserCreated = 1")
    suspend fun deleteAllUserCreated()   // optional, if you want to clear them


    @Query("""
    SELECT strftime('%Y-%W', ws.date) AS weekKey,
           MIN(ws.date)               AS weekStart,
           SUM(ss.weight * ss.reps)   AS volume
    FROM sessionSets ss
    INNER JOIN sessionExercises se ON ss.sessionExerciseId = se.id
    INNER JOIN workoutSessions  ws ON se.sessionId = ws.id
    WHERE ws.date >= :startDate
    GROUP BY weekKey
    ORDER BY weekKey ASC
""")
    fun getWeeklyVolume(startDate: String): Flow<List<WeeklyVolume>>

    /** Number of sets per primary muscle group since :startDate. */
    @Query("""
    SELECT e.primaryMuscles  AS muscle,
           COUNT(ss.id)      AS setCount
    FROM sessionSets ss
    INNER JOIN sessionExercises se ON ss.sessionExerciseId = se.id
    INNER JOIN workoutSessions  ws ON se.sessionId = ws.id
    INNER JOIN exercises         e ON se.exerciseId = e.id
    WHERE ws.date >= :startDate
    GROUP BY e.primaryMuscles
    ORDER BY setCount DESC
""")
    fun getSetsPerMuscle(startDate: String): Flow<List<MuscleSetCount>>


    @Query("SELECT DISTINCT date FROM workoutSessions ORDER BY date DESC")
    fun getDistinctWorkoutDates(): Flow<List<String>>

    @Query("SELECT COUNT(*) FROM sessionSets")
    fun getTotalSetsCount(): Flow<Int>

    @Query("SELECT EXISTS(SELECT * FROM workoutSessions WHERE date >= :start AND date <= :end)")
    suspend fun hasWeeklySession(start: String, end: String): Boolean

}

