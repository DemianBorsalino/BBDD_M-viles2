package com.example.proyecto2110.repository

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.proyecto2110.database.ContactDbHelper
import com.example.proyecto2110.model.Contact
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object ContactRepositorySingleton {
    private var dbHelper: ContactDbHelper? = null
    private val _allContacts = MutableLiveData<List<Contact>>()
    val allContacts: LiveData<List<Contact>> = _allContacts

    fun initialize(context : Context) {
        if (dbHelper == null) {
            dbHelper = ContactDbHelper(context)
            loadContact()
        }
    }

    //verificar si el repository este inicializado
    private fun requireDbHelper(): ContactDbHelper {
        return dbHelper ?: throw IllegalStateException(
            "El repository no ha sido inicializado. Llama a initialize(context) primero"
        )
    }

    private fun loadContact() {
        _allContacts.value = requireDbHelper().getAllContacts()
    }

    suspend fun insertContact(nombre: String, telefono: String) {
        withContext(Dispatchers.IO) {
            requireDbHelper().insertContact(nombre,telefono)
            withContext(Dispatchers.Main){
                loadContact() }
        }
    }

    suspend fun updateContact(contact: Contact) {
        withContext(Dispatchers.IO) {
            requireDbHelper().updateContact(contact)
            withContext(Dispatchers.Main) {
                loadContact()
            }
        }
    }


    suspend fun deleteContact(id: Long) {
        withContext(Dispatchers.IO) {
            requireDbHelper().deleteContact(id)
            withContext(Dispatchers.Main) {
                loadContact()
            }
        }
    }

    suspend fun deleteAllContact() {
        withContext(Dispatchers.IO) {
            requireDbHelper().deleteAllContacts()
            withContext(Dispatchers.Main) {
                loadContact()
            }
        }
    }
}
