package br.edu.ufersa.cacaformas.ui.game

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import android.util.Size
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.SurfaceRequest
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.lifecycle.awaitInstance
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class CameraCaptura(private val contexto: Context) {
    private val _surfaceRequest = MutableStateFlow<SurfaceRequest?>(null)
    val surfaceRequest: StateFlow<SurfaceRequest?> = _surfaceRequest

    private val preview = Preview.Builder().build().apply {
        setSurfaceProvider { pedido -> _surfaceRequest.value = pedido }
    }

    private val captura = ImageCapture.Builder()
        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
        .setResolutionSelector(
            ResolutionSelector.Builder()
                .setResolutionStrategy(
                    ResolutionStrategy(
                        Size(LARGURA_FOTO, ALTURA_FOTO),
                        ResolutionStrategy.FALLBACK_RULE_CLOSEST_LOWER_THEN_HIGHER,
                    ),
                )
                .build(),
        )
        .build()

    suspend fun vincular(dono: LifecycleOwner) {
        val provedor = ProcessCameraProvider.awaitInstance(contexto)
        provedor.unbindAll()
        provedor.bindToLifecycle(dono, CameraSelector.DEFAULT_BACK_CAMERA, preview, captura)
        try {
            awaitCancellation()
        } finally {
            provedor.unbindAll()
        }
    }

    /**
     * Entrega a imagem como o sensor a produziu, que é o que o reconhecedor sempre recebeu, junto com
     * os graus de rotação que a deixariam na posição em que a pessoa segurava o celular.
     */
    fun capturar(aoCapturar: (foto: Bitmap, rotacao: Int) -> Unit, aoFalhar: () -> Unit) {
        captura.takePicture(
            ContextCompat.getMainExecutor(contexto),
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(imagem: ImageProxy) {
                    val bitmap = imagem.toBitmap()
                    val rotacao = imagem.imageInfo.rotationDegrees
                    imagem.close()
                    aoCapturar(bitmap, rotacao)
                }

                override fun onError(erro: ImageCaptureException) {
                    Log.e(TAG, "Falha ao capturar a foto", erro)
                    aoFalhar()
                }
            },
        )
    }

    private companion object {
        const val TAG = "CameraCaptura"
        const val LARGURA_FOTO = 1280
        const val ALTURA_FOTO = 960
    }
}
