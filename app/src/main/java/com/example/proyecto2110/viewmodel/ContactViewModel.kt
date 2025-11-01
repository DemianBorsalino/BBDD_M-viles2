package com.example.proyecto2110.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto2110.model.Contact
import com.example.proyecto2110.repository.ContactRepositorySingleton
import kotlinx.coroutines.launch

class ContactViewModel: ViewModel() {

    val allContacts: LiveData<List<Contact>> = ContactRepositorySingleton.allContacts

    private val _message = MutableLiveData<String>()
    val message : LiveData<String> = _message

    fun insertContact(nombre: String, telefono: String) {

        if (nombre.isBlank() || telefono.isBlank()) {
            _message.value = "Por favor complete todos los campos"
            return
        }

        viewModelScope.launch {
            try {
                ContactRepositorySingleton.insertContact(nombre.trim(), telefono.trim())
                _message.value = "Contato agregado correctamente"
            }catch (e: Exception) {
                _message.value = "No se logro agregar contacto"
            }
        }
    }

    fun deleteContact(contact : Contact) {
       viewModelScope.launch {
           try {
               ContactRepositorySingleton.deleteContact(contact.id)
               _message.value = "Contacto actualizado correctamente"
           } catch (e : Exception) {
               _message.value = "No se logró eliminar contacto"
           }
       }
    }

    fun updateContact(contact: Contact) {
        viewModelScope.launch {

            try {
                ContactRepositorySingleton.updateContact(contact)
                _message.value = "Contacto actualizado correctamente"
            } catch (e : Exception) {
                _message.value = "No se logró actualizar contacto"
            }
        }
    }

    fun clearMessage() { _message.value = "" }
}