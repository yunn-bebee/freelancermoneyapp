package com.example.freelancermoneyapp

import android.app.Application
import com.example.freelancermoneyapp.data.local.AppDatabase
import com.example.freelancermoneyapp.data.repository.TransactionRepository

/**
 * Custom Application class — the app's composition root.
 *
 * DESIGN NOTE (manual dependency injection): Rather than pulling in Hilt or Dagger for
 * a project this size, we construct the dependency graph by hand. `by lazy` guarantees
 * the database and repository are created once, only when first needed. This keeps the
 * architecture testable (a test can construct its own Repository) without extra
 * libraries or build complexity.
 */
class FreelancerMoneyApp : Application() {

    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }

    val transactionRepository: TransactionRepository by lazy {
        TransactionRepository(database.transactionDao())
    }
}