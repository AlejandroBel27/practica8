package mx.edu.itson.practica8

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.database.*

class MainActivity : AppCompatActivity() {
    private val database = FirebaseDatabase.getInstance("https://practica8-952a3-default-rtdb.firebaseio.com/")
    private val userRef = database.getReference("Users")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val btnSave: Button = findViewById(R.id.save_button)
        btnSave.setOnClickListener { saveMarkFromForm() }

        userRef.addChildEventListener(object : ChildEventListener {
            override fun onChildAdded(dataSnapshot: DataSnapshot, p1: String?) {
                try {
                    // Verificamos si los datos tienen el formato correcto antes de convertirlos
                    val usuario = dataSnapshot.getValue(User::class.java)
                    if (usuario != null) {
                        writeMark(usuario)
                    }
                } catch (e: Exception) {
                    Log.e("Firebase", "Error al convertir datos: ${e.message}")
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("Firebase", "Error: ${error.message}")
            }
            override fun onChildMoved(snapshot: DataSnapshot, previousChildName: String?) {}
            override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) {}
            override fun onChildRemoved(snapshot: DataSnapshot) {}
        })

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun saveMarkFromForm() {
        val nameET: EditText = findViewById(R.id.et_name)
        val lastnameET: EditText = findViewById(R.id.et_lastname)
        val ageET: EditText = findViewById(R.id.et_age)

        val name = nameET.text.toString()
        val lastname = lastnameET.text.toString()
        val age = ageET.text.toString()

        if (name.isEmpty() || lastname.isEmpty() || age.isEmpty()) {
            Toast.makeText(this, "Por favor llena todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        val usuario = User(name, lastname, age)

        userRef.push().setValue(usuario)
            .addOnSuccessListener {
                Toast.makeText(this, "¡Usuario guardado!", Toast.LENGTH_SHORT).show()
                nameET.setText("")
                lastnameET.setText("")
                ageET.setText("")
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error al guardar: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }

    private fun writeMark(mark: User) {
        val listV: TextView = findViewById(R.id.textView)
        val text = listV.text.toString() + mark.toString() + "\n"
        listV.text = text
    }
}
