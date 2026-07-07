package com.flavia.megaahorro.data.repository

import com.flavia.megaahorro.data.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.firestore.FirebaseFirestore

class RegisterRepository {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    private val database = FirebaseDatabase.getInstance().reference

    fun registrarAdmin(
        nombre:String,
        apellido:String,
        correo:String,
        password:String,
        onSuccess:()->Unit,
        onError:(String)->Unit
    ){
        auth.createUserWithEmailAndPassword(correo,password)
            .addOnSuccessListener{
                val firebaseUser=auth.currentUser
                firebaseUser?.sendEmailVerification()
                val usuario= User(
                    uid=firebaseUser!!.uid,
                    nombre=nombre,
                    apellido=apellido,
                    correo=correo,
                    rol="admin",
                    avatar="default",
                    estado="activo"
                )

                firestore.collection("usuarios")
                    .document(firebaseUser.uid)
                    .set(usuario)
                    .addOnSuccessListener{
                        database.child("usuarios").child(firebaseUser.uid).setValue(usuario)
                            .addOnSuccessListener { onSuccess() }
                            .addOnFailureListener { onError(it.message ?: "Error en Realtime Database") }
                    }
                    .addOnFailureListener{
                        onError(it.message?:"Error en Firestore")
                    }
            }
            .addOnFailureListener{
                onError(it.message?:"Error en Auth")
            }
    }
}