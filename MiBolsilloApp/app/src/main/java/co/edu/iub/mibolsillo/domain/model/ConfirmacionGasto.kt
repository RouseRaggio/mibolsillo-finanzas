package co.edu.iub.mibolsillo.domain.model

// Datos con los que el usuario confirma un gasto detectado
data class ConfirmacionGasto(
    val monto: Long,
    val descripcion: String,
    val categoriaId: Long?,
    val fecha: String,
    val guardarRegla: Boolean
)
