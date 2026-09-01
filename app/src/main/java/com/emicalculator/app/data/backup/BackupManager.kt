package com.emicalculator.app.data.backup

import android.content.Context
import com.emicalculator.app.data.local.dao.CalculationDao
import com.emicalculator.app.data.local.dao.LoanDao
import com.emicalculator.app.data.local.entity.CalculationEntity
import com.emicalculator.app.data.local.entity.LoanEntity
import com.google.gson.Gson
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/** Serializable backup payload. */
data class BackupData(
    val version: Int = 1,
    val loans: List<LoanEntity> = emptyList(),
    val calculations: List<CalculationEntity> = emptyList()
)

/**
 * Offline backup/restore. Exports all loans + calculations to a local JSON
 * file and can import it back. No server required.
 */
@Singleton
class BackupManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val loanDao: LoanDao,
    private val calculationDao: CalculationDao,
    private val gson: Gson
) {

    private val backupDir: File
        get() = File(context.getExternalFilesDir(null), "backups").apply { mkdirs() }

    /** Serializes the current data to JSON and returns the written file. */
    suspend fun export(): File {
        val loans = loanDao.getAll()
        val calcs = calculationDao.getAll()
        val data = BackupData(loans = loans, calculations = calcs)
        val file = File(backupDir, "emi_calculator_backup_${System.currentTimeMillis()}.json")
        file.writeText(gson.toJson(data))
        return file
    }

    /** Reads a backup JSON file and merges its data into the database. */
    suspend fun import(file: File): Int {
        val json = file.readText()
        val data = gson.fromJson(json, BackupData::class.java) ?: return 0
        var count = 0
        data.loans.forEach { loanDao.insert(it.copy(id = 0)); count++ }
        data.calculations.forEach { calculationDao.insert(it.copy(id = 0)); count++ }
        return count
    }
}
