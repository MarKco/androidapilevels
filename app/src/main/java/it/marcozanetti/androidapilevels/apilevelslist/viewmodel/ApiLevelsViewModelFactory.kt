package it.marcozanetti.androidapilevels.apilevelslist.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import it.marcozanetti.androidapilevels.apilevelslist.model.APILevelsRepositoryImpl
import it.marcozanetti.androidapilevels.apilevelslist.model.ApiLevelsCache
import java.io.File

class ApiLevelsViewModelFactory(private val filesDir: File) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ApiLevelsViewModel::class.java)) {
            return ApiLevelsViewModel(APILevelsRepositoryImpl(ApiLevelsCache(File(filesDir, "api-levels.tsv")))) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        if (modelClass.isAssignableFrom(ApiLevelsViewModel::class.java)) {
            return ApiLevelsViewModel(APILevelsRepositoryImpl(ApiLevelsCache(File(filesDir, "api-levels.tsv")))) as T
        }
        return super.create(modelClass, extras)
    }
}
