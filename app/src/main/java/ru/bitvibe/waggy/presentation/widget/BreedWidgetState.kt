package ru.bitvibe.waggy.presentation.widget

import kotlinx.serialization.Serializable

@Serializable
sealed interface BreedWidgetState {
    @Serializable
    data object Loading : BreedWidgetState

    @Serializable
    data class Loaded(
        val breedName: String,
        val foregroundImage: ByteArray?,
        val backgroundImage: ByteArray,
        val subBreedName: String?,
        // Older widget states already had the semicircle mask baked into the image.
        val isFullPhoto: Boolean = false,
    ) : BreedWidgetState {
        val displayName: String
            get() = (subBreedName?.let { "$it $breedName" } ?: breedName)
                .replaceFirstChar { it.uppercase() }

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (javaClass != other?.javaClass) return false

            other as Loaded

            if (isFullPhoto != other.isFullPhoto) return false
            if (breedName != other.breedName) return false
            if (!foregroundImage.contentEquals(other.foregroundImage)) return false
            if (!backgroundImage.contentEquals(other.backgroundImage)) return false
            if (subBreedName != other.subBreedName) return false

            return true
        }

        override fun hashCode(): Int {
            var result = breedName.hashCode()
            result = 31 * result + (foregroundImage?.contentHashCode() ?: 0)
            result = 31 * result + backgroundImage.contentHashCode()
            result = 31 * result + (subBreedName?.hashCode() ?: 0)
            return 31 * result + isFullPhoto.hashCode()
        }
    }

    @Serializable
    data class Error(val message: String) : BreedWidgetState
}
