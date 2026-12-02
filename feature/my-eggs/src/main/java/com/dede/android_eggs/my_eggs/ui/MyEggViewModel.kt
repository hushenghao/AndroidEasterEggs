package com.dede.android_eggs.my_eggs.ui

import android.net.Uri
import androidx.lifecycle.ViewModel
import com.dede.android_eggs.composable.egg_stage.EggBackgroundMode
import com.dede.android_eggs.composable.egg_stage.EggImageCropMode
import com.dede.android_eggs.composable.egg_stage.EggRevealEffect
import com.dede.android_eggs.my_eggs.data.MyEggRepository
import com.dede.android_eggs.my_eggs.model.MyEgg
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.File
import javax.inject.Inject

@HiltViewModel
class MyEggViewModel @Inject constructor(
    private val repository: MyEggRepository,
) : ViewModel() {

    val eggs = repository.eggs

    suspend fun getById(id: String): MyEgg? = repository.getById(id)

    fun imageFile(fileName: String): File = repository.imageFile(fileName)

    suspend fun save(
        eggId: String?,
        name: String,
        message: String,
        pickedImageUri: Uri?,
        presetSource: String?,
        effect: EggRevealEffect,
        backgroundMode: EggBackgroundMode,
        backgroundColor: Int?,
        cropMode: EggImageCropMode,
    ): MyEgg? {
        return if (eggId == null) {
            repository.create(
                name = name,
                message = message,
                pickedImageUri = pickedImageUri,
                presetSource = presetSource,
                effect = effect,
                backgroundMode = backgroundMode,
                backgroundColor = backgroundColor,
                cropMode = cropMode,
            )
        } else {
            repository.update(
                id = eggId,
                name = name,
                message = message,
                pickedImageUri = pickedImageUri,
                presetSource = presetSource,
                effect = effect,
                backgroundMode = backgroundMode,
                backgroundColor = backgroundColor,
                cropMode = cropMode,
            )
        }
    }

    suspend fun delete(id: String) {
        repository.delete(id)
    }
}
