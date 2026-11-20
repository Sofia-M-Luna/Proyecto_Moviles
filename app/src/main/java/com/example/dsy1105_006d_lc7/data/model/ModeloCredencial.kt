package com.example.dsy1105_006d_lc7.data.model

data class ModeloCredencial (val username:String, val password:String){
    companion object{
        val Admin = ModeloCredencial(username="admin", password="123")
    }

}