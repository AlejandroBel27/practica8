package mx.edu.itson.practica8

data class User(
    var name: String? = null,
    var lastname: String? = null,
    var age: String? = null
){
    override fun toString(): String {
        return "$name $lastname ($age)"
    }
}
