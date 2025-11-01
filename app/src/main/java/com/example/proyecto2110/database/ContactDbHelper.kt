package com.example.proyecto2110.database

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.proyecto2110.model.Contact

class ContactDbHelper(context: Context): SQLiteOpenHelper(
    context,
    DATABASE_NAME,
    null,
    DATABASE_VERSION
) {
    companion object {
        // Información de la base de datos
        private const val DATABASE_NAME = "contacts.db"
        private const val DATABASE_VERSION = 1

        // Información de la tabla
        const val TABLE_CONTACTS = "contacts"
        const val COLUMN_ID = "id"
        const val COLUMN_NOMBRE = "nombre"
        const val COLUMN_TELEFONO = "telefono"

        // SQL para crear la tabla
        private const val CREATE_TABLE_CONTACTS = """
           CREATE TABLE $TABLE_CONTACTS (
               $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
               $COLUMN_NOMBRE TEXT NOT NULL,
               $COLUMN_TELEFONO TEXT NOT NULL
           )
       """
    }

    override fun onCreate(db: SQLiteDatabase) {
        // Crear la tabla cuando se crea la base de datos por primera vez
        db.execSQL(CREATE_TABLE_CONTACTS)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Eliminar la tabla anterior si existe y crear una nueva
        db.execSQL("DROP TABLE IF EXISTS $TABLE_CONTACTS")
        onCreate(db)
    }

    /**
     * Inserta un nuevo contacto en la base de datos
     * @param nombre Nombre del contacto
     * @param telefono Teléfono del contacto
     * @return ID del contacto insertado
     */
    fun insertContact(nombre: String, telefono: String): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_NOMBRE, nombre)
            put(COLUMN_TELEFONO, telefono)
        }
        return db.insert(TABLE_CONTACTS, null, values)
    }

    /**
     * Obtiene todos los contactos de la base de datos
     * @return Lista de contactos
     */
    fun getAllContacts(): List<Contact> {
        val contacts = mutableListOf<Contact>()
        val db = readableDatabase
        val cursor: Cursor = db.query(
            TABLE_CONTACTS,
            arrayOf(COLUMN_ID, COLUMN_NOMBRE, COLUMN_TELEFONO),
            null,
            null,
            null,
            null,
            "$COLUMN_NOMBRE ASC"
        )

        cursor.use {
            while (it.moveToNext()) {
                val id = it.getLong(it.getColumnIndexOrThrow(COLUMN_ID))
                val nombre = it.getString(it.getColumnIndexOrThrow(COLUMN_NOMBRE))
                val telefono = it.getString(it.getColumnIndexOrThrow(COLUMN_TELEFONO))
                contacts.add(Contact(id, nombre, telefono))
            }
        }

        return contacts
    }

    /**
     * Actualiza un contacto existente
     * @param contact Contacto a actualizar
     * @return Número de filas afectadas
     */
    fun updateContact(contact: Contact): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_NOMBRE, contact.nombre)
            put(COLUMN_TELEFONO, contact.telefono)
        }
        return db.update(
            TABLE_CONTACTS,
            values,
            "$COLUMN_ID = ?",
            arrayOf(contact.id.toString())
        )
    }

    /**
     * Elimina un contacto por su ID
     * @param id ID del contacto a eliminar
     * @return Número de filas afectadas
     */
    fun deleteContact(id: Long): Int {
        val db = writableDatabase
        return db.delete(
            TABLE_CONTACTS,
            "$COLUMN_ID = ?",
            arrayOf(id.toString())
        )
    }

    /**
     * Elimina todos los contactos
     * @return Número de filas afectadas
     */
    fun deleteAllContacts(): Int {
        val db = writableDatabase
        return db.delete(TABLE_CONTACTS, null, null)
    }


}
