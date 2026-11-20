package com.example.dsy1105_006d_lc7.data.model

class RepositorioAutenticacionSimple (
    private val validCredential: ModeloCredencial = ModeloCredencial.Admin
){
    fun login(username:String,password:String): Boolean{
        return username== validCredential.username && password ==validCredential.password
    }


}