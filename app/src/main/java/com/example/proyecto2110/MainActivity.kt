package com.example.proyecto2110

import android.os.Bundle
import android.os.Message
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.proyecto2110.adapter.ContactAdapter
import com.example.proyecto2110.databinding.ActivityMainBinding
import com.example.proyecto2110.repository.ContactRepositorySingleton
import com.example.proyecto2110.viewmodel.ContactViewModel

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private lateinit var contactViewModel: ContactViewModel

    private lateinit var contactAdapter : ContactAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ContactRepositorySingleton.initialize(this)

        contactViewModel = ViewModelProvider(this)[ContactViewModel::class.java]

        //settear recycler
        setupRecyclerView()


        //setear observers para VM
        setupOberservers()

        //settear listeners para boton eliminar
        setupListeners()
    }

    private fun setupRecyclerView() {
        contactAdapter = ContactAdapter{ contact ->
            contactViewModel.deleteContact(contact)
        }

        binding.rvContactos.apply {
            adapter = contactAdapter
            layoutManager = LinearLayoutManager(this@MainActivity)
        }
    }

    private fun setupOberservers() {
        contactViewModel.allContacts.observe(this) { contacts ->
            contactAdapter.submitList(contacts)
        }

        //oberservar los mensajes de estado
        contactViewModel.message.observe(this) { message ->
            if (message.isNotEmpty()) {
                showMessage(message)
                contactViewModel.clearMessage()
            }
        }
    }

    private fun setupListeners() {
        binding.btnAgregar.setOnClickListener {
            addContact()
        }
    }

    private fun addContact() {
        val nombre = binding.etNombre.text.toString().trim()
        val telefono = binding.etTelefono.text.toString().trim()

        contactViewModel.insertContact(nombre, telefono)
        clearFields()
    }

    private fun showMessage(message: String) {
        binding.tvMensaje.text = ""
        binding.tvMensaje.apply {
            text = message
            visibility = View.VISIBLE
        }

        binding.root.postDelayed({ binding.tvMensaje.visibility = View.GONE }, 3000)
    }

    private fun clearFields() {
        binding.etNombre.text?.clear()
        binding.etTelefono.text?.clear()
    }
}