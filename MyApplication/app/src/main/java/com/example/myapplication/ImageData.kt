package com.example.myapplication

data class ImageData(
    val id: Int,
    val imageRes: Int,
    var description: String
)

object ImagesRepository {
    val images = mutableListOf(
        ImageData(
            id = 1,
            imageRes = android.R.drawable.ic_dialog_info,
            description = "Info Icon - This represents information and help"
        ),
        ImageData(
            id = 2,
            imageRes = android.R.drawable.ic_dialog_email,
            description = "Email Icon - Use this to send messages"
        ),
        ImageData(
            id = 3,
            imageRes = android.R.drawable.ic_dialog_map,
            description = "Map Icon - Navigate to different locations"
        ),
        ImageData(
            id = 4,
            imageRes = android.R.drawable.ic_menu_gallery,
            description = "Gallery Icon - Browse your photo collection"
        )
    )

    fun updateDescription(id: Int, newDescription: String) {
        images.find { it.id == id }?.description = newDescription
    }
}

